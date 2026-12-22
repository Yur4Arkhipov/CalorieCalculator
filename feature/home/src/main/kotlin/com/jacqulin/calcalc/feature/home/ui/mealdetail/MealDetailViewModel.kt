package com.jacqulin.calcalc.feature.home.ui.mealdetail

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.jacqulin.calcalc.core.domain.model.Meal
import com.jacqulin.calcalc.core.domain.model.MealType
import com.jacqulin.calcalc.core.domain.repository.ImageRepository
import com.jacqulin.calcalc.core.domain.usecase.GetMealDetailUseCase
import com.jacqulin.calcalc.core.domain.usecase.UpdateMealUseCase
import com.jacqulin.calcalc.core.util.effects.SnackbarMessageCode
import com.jacqulin.calcalc.core.util.funtions.filterNumericInput
import com.jacqulin.calcalc.feature.home.navigation.MealDetailRoute
import com.jacqulin.calcalc.feature.home.ui.mealdetail.model.MealDetailEffect
import com.jacqulin.calcalc.feature.home.ui.mealdetail.model.MealDetailEvent
import com.jacqulin.calcalc.feature.home.ui.review.IngredientUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

private const val NAME_SAVE_DELAY_MS = 500L

@HiltViewModel
class MealDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val updateMealUseCase: UpdateMealUseCase,
    private val imageRepository: ImageRepository,
    private val getMealDetailUseCase: GetMealDetailUseCase
) : ViewModel() {

    private val route = savedStateHandle.toRoute<MealDetailRoute>()

    private val saveMutex = Mutex()
    private var nameSaveDelay: Job? = null
    private var closing = false

    private val _uiState = MutableStateFlow(MealDetailUiState())
    val uiState: StateFlow<MealDetailUiState> = _uiState.asStateFlow()

    private val _effect = Channel<MealDetailEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        viewModelScope.launch {
            val meal = getMealDetailUseCase(route.mealId)

            _uiState.update { it ->
                it.copy(
                    meal = meal,
                    name = meal.name,
                    calories = meal.calories.toString(),
                    carbs = meal.carbs.toString(),
                    fats = meal.fats.toString(),
                    proteins = meal.proteins.toString(),
                    weight = meal.weight.toString(),
                    ingredients = meal.ingredient.map {
                        IngredientUi(
                            name = it.name,
                            weight = it.weight.toString(),
                            calories = it.calories.toString(),
                            protein = it.protein.toString(),
                            fat = it.fat.toString(),
                            carb = it.carb.toString()
                        )
                    },
                    selectedMealType = meal.type,
                    isFavoriteMeal = meal.isFavorite
                )
            }
        }
    }

    fun onEvent(event: MealDetailEvent) {
        when (event) {
            is MealDetailEvent.MealTypeSelected -> onMealTypeSelected(event.type)
            MealDetailEvent.OnBackClick -> closeAfterSaving()

            is MealDetailEvent.OnPhotoSelected -> onPhotoSelected(event.uri)

            MealDetailEvent.OnPhotoClicked -> {
                viewModelScope.launch {
                    _effect.send(MealDetailEffect.LaunchGallery)
                }
            }

            MealDetailEvent.OnFavoriteChanged -> onFavoriteChanged()

            is MealDetailEvent.OnNameChanged -> onNameChange(event.field)

//            is MealDetailEvent.PortionWeightChanged -> TODO()
        }
    }

    private fun onPhotoSelected(uri: Uri) {
        updatePhoto(uri)
    }

    fun onRemovePhoto() {
        updatePhoto(null)
    }

    private suspend fun savePhoto(uri: Uri): String {
        val temp = imageRepository.copyUriToTemp(uri)
        try {
            val bytes = checkNotNull(imageRepository.readImageBytesFromFile(temp.file.absolutePath))
            return checkNotNull(imageRepository.saveImage(bytes))
        } finally {
            withContext(NonCancellable) { imageRepository.deleteTempImage(temp.file.absolutePath) }
        }
    }

    private fun updatePhoto(uri: Uri?) {
        if (closing || uiState.value.isSavingPhoto) return
        _uiState.update { it.copy(isSavingPhoto = true) }
        enqueueSave {
            try {
                // Other meals added from favorites may still reference the old file.
                val path = uri?.let { savePhoto(it) }
                // Save only the photo, keeping other edits in the form.
                persistMeal(getMealDetailUseCase(route.mealId).copy(imageUri = path))
            } finally {
                _uiState.update { it.copy(isSavingPhoto = false) }
            }
        }
    }

    private fun onNameChange(newValue: String) {
        if (closing || uiState.value.meal == null || newValue.length > 50 || newValue == uiState.value.name) return
        _uiState.update { it.copy(name = newValue) }
        nameSaveDelay?.cancel()
        if (newValue.isBlank()) return

        // Cancel only the delay, never a database write already in progress.
        nameSaveDelay = viewModelScope.launch {
            delay(NAME_SAVE_DELAY_MS.milliseconds)
            enqueueSave {
                if (uiState.value.name == newValue) savePendingName()
            }
        }
    }

    private suspend fun savePendingName() {
        val state = uiState.value
        val saved = state.meal ?: return
        if (state.name == saved.name) return
        val name = state.name.trim()
        if (name.isNotEmpty() && name != saved.name) {
            persistMeal(saved.copy(name = name))
        }
    }

    fun onWeightChanged(newValue: String) {
        val filtered = filterNumericInput(
            input = newValue,
            maxLength = 4,
            maxValue = 2000
        )
        _uiState.update {
            it.copy(
                weight = filtered,
            )
        }
    }

    fun onCaloriesChanged(newValue: String) {
        val filtered = filterNumericInput(
            input = newValue,
            maxLength = 4,
            maxValue = 2500
        )
        _uiState.update {
            it.copy(
                calories = filtered,
            )
        }
    }

    fun onCarbsChanged(newValue: String) {
        val filtered = filterNumericInput(
            input = newValue,
            maxLength = 3,
            maxValue = 300
        )
        _uiState.update {
            it.copy(
                carbs = filtered,
            )
        }
    }

    fun onProteinsChanged(newValue: String) {
        val filtered = filterNumericInput(
            input = newValue,
            maxLength = 3,
            maxValue = 150
        )
        _uiState.update {
            it.copy(
                proteins = filtered,
            )
        }
    }

    fun onFatsChanged(newValue: String) {
        val filtered = filterNumericInput(
            input = newValue,
            maxLength = 3,
            maxValue = 150
        )
        _uiState.update {
            it.copy(
                fats = filtered,
            )
        }
    }

    fun onMealTypeSelected(type: MealType) {
        if (uiState.value.selectedMealType == type) return
        updateSelection { it.copy(selectedMealType = type) }
    }

    private fun onFavoriteChanged() {
        updateSelection { it.copy(isFavoriteMeal = !it.isFavoriteMeal) }
    }

    private fun updateSelection(change: (MealDetailUiState) -> MealDetailUiState) {
        if (closing || uiState.value.meal == null) return
        _uiState.update(change)
        enqueueSave {
            // Use the last saved meal so text drafts stay local.
            val state = uiState.value
            val saved = checkNotNull(state.meal)
            val updated = saved.copy(isFavorite = state.isFavoriteMeal, type = state.selectedMealType)
            if (updated == saved) return@enqueueSave
            try {
                persistMeal(updated)
            } catch (e: Exception) {
                // Preserve newer taps that are still queued.
                _uiState.update {
                    if (it.isFavoriteMeal == updated.isFavorite && it.selectedMealType == updated.type) {
                        it.copy(isFavoriteMeal = saved.isFavorite, selectedMealType = saved.type)
                    } else it
                }
                throw e
            }
        }
    }

    private suspend fun persistMeal(meal: Meal) {
        updateMealUseCase(meal)
        val savedAt = System.currentTimeMillis()
        _uiState.update { it.copy(meal = meal, lastSavedAtMillis = savedAt) }
    }

    private fun enqueueSave(save: suspend () -> Unit) {
        viewModelScope.launch {
            saveMutex.withLock {
                try {
                    save()
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    closing = false
                    _effect.send(MealDetailEffect.ShowSnackbar(SnackbarMessageCode.MEAL_SAVE_ERROR, isError = true))
                }
            }
        }
    }

    private fun closeAfterSaving() {
        if (closing) return
        closing = true
        nameSaveDelay?.cancel()
        enqueueSave {
            if (!closing) return@enqueueSave
            savePendingName()
            _effect.send(MealDetailEffect.CloseScreen)
        }
    }
}
