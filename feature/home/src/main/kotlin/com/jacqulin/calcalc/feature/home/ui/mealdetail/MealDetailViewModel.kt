package com.jacqulin.calcalc.feature.home.ui.mealdetail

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
import com.jacqulin.calcalc.feature.home.navigation.MealDetailRoute
import com.jacqulin.calcalc.feature.home.ui.mealdetail.model.MealDetailEffect
import com.jacqulin.calcalc.feature.home.ui.mealdetail.model.MealDetailEvent
import com.jacqulin.calcalc.feature.home.ui.mealdetail.model.forPortion
import com.jacqulin.calcalc.feature.home.ui.mealdetail.model.toNutrition
import com.jacqulin.calcalc.feature.home.ui.mealdetail.model.withNutrition
import com.jacqulin.taskmanager.core.model.Nutrition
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
private const val CAMERA_PATH = "mealDetailCameraPath"

@HiltViewModel
class MealDetailViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val updateMealUseCase: UpdateMealUseCase,
    private val imageRepository: ImageRepository,
    private val getMealDetailUseCase: GetMealDetailUseCase
) : ViewModel() {

    private val route = savedStateHandle.toRoute<MealDetailRoute>()

    private val saveMutex = Mutex()
    private var nameSaveDelay: Job? = null
    // Keep the unrounded starting values across successive portion changes.
    private var portionBase: Nutrition? = null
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
                    nutrition = meal.toNutrition(),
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

            is MealDetailEvent.OnPhotoSelected -> updatePhoto {
                savePhoto(imageRepository.copyUriToTemp(event.uri).file.absolutePath)
            }
            MealDetailEvent.OnCameraPermissionGranted -> prepareCamera()
            is MealDetailEvent.OnCameraResult -> onCameraResult(event.success)

            MealDetailEvent.OnFavoriteChanged -> onFavoriteChanged()

            is MealDetailEvent.OnNameChanged -> onNameChange(event.field)

            is MealDetailEvent.PortionWeightChanged -> changePortion(event.grams)
            is MealDetailEvent.NutritionChanged -> updateNutrition(event.nutrition)
        }
    }

    private fun prepareCamera() {
        if (closing || uiState.value.isSavingPhoto || savedStateHandle.contains(CAMERA_PATH)) return
        viewModelScope.launch {
            try {
                val temp = imageRepository.createTempImage()
                savedStateHandle[CAMERA_PATH] = temp.file.absolutePath
                _effect.send(MealDetailEffect.LaunchCamera(temp.uri))
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _effect.send(MealDetailEffect.ShowSnackbar(SnackbarMessageCode.MEAL_SAVE_ERROR, isError = true))
            }
        }
    }

    private fun onCameraResult(success: Boolean) {
        val path = savedStateHandle.remove<String>(CAMERA_PATH) ?: return
        if (success && !closing && !uiState.value.isSavingPhoto) {
            updatePhoto { savePhoto(path) }
        } else {
            viewModelScope.launch { imageRepository.deleteTempImage(path) }
        }
    }

    fun onRemovePhoto() {
        updatePhoto { null }
    }

    private suspend fun savePhoto(tempPath: String): String {
        try {
            val bytes = checkNotNull(imageRepository.readImageBytesFromFile(tempPath))
            return checkNotNull(imageRepository.saveImage(bytes))
        } finally {
            withContext(NonCancellable) { imageRepository.deleteTempImage(tempPath) }
        }
    }

    private fun updatePhoto(newPath: suspend () -> String?) {
        if (closing || uiState.value.isSavingPhoto) return
        _uiState.update { it.copy(isSavingPhoto = true) }
        enqueueSave {
            try {
                // Other meals added from favorites may still reference the old file.
                val path = newPath()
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

    private fun changePortion(grams: Int) {
        val current = uiState.value.nutrition ?: return
        if (closing || grams <= 0 || grams == current.weight) return
        val base = portionBase ?: current.also { portionBase = it }
        updateNutrition(base.forPortion(grams), keepBase = true)
    }

    private fun updateNutrition(value: Nutrition, keepBase: Boolean = false) {
        if (closing || uiState.value.meal == null || uiState.value.nutrition == value) return
        if (!keepBase) portionBase = null
        _uiState.update { it.copy(nutrition = value) }
        enqueueSave {
            val state = uiState.value
            if (state.nutrition != value) return@enqueueSave
            val saved = checkNotNull(state.meal)
            val updated = saved.withNutrition(value)
            if (updated == saved) return@enqueueSave
            try {
                persistMeal(updated)
            } catch (e: Exception) {
                if (uiState.value.nutrition == value) {
                    portionBase = null
                    _uiState.update { it.copy(nutrition = saved.toNutrition()) }
                }
                throw e
            }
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
        updateMealUseCase(meal, replaceIngredients = meal.ingredient != uiState.value.meal?.ingredient)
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
