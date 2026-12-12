package com.jacqulin.calcalc.feature.home.ui.manual

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jacqulin.calcalc.core.domain.model.Meal
import com.jacqulin.calcalc.core.domain.usecase.ObserveSelectedDateUseCase
import com.jacqulin.calcalc.core.domain.usecase.SaveManualAddMealDBUseCase
import com.jacqulin.calcalc.core.domain.usecase.meal.SearchProductsUseCase
import com.jacqulin.calcalc.core.util.Result
import com.jacqulin.calcalc.core.util.effects.SnackbarMessageCode
import com.jacqulin.calcalc.feature.home.ui.manual.model.ManualAddMealEffect
import com.jacqulin.calcalc.feature.home.ui.manual.model.ManualAddMealEvent
import com.jacqulin.calcalc.feature.home.ui.manual.model.ManualAddMealUiState
import com.jacqulin.calcalc.feature.home.ui.manual.model.MealPortion
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class ManualAddMealScreenViewModel @Inject constructor(
    private val searchProducts: SearchProductsUseCase,
    private val saveManualAddMealDBUseCase: SaveManualAddMealDBUseCase,
    observeSelectedDate: ObserveSelectedDateUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ManualAddMealUiState())
    val uiState: StateFlow<ManualAddMealUiState> = _uiState.asStateFlow()

    private val selectedDate = observeSelectedDate()
    private var searchJob: Job? = null

    private val _effect = Channel<ManualAddMealEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onEvent(event: ManualAddMealEvent) {
        when (event) {
            is ManualAddMealEvent.ProductQueryChanged -> searchCatalog(event.query)
            is ManualAddMealEvent.AddIngredient -> _uiState.update { state ->
                if (state.portions.any { it.barcode == event.product.barcode }) return@update state
                state.copy(portions = listOf(MealPortion(event.product)) + state.portions)
            }
            is ManualAddMealEvent.SavePortion -> _uiState.update { state ->
                val portion = event.portion
                val remaining = state.portions.filterNot { it.barcode == portion.barcode }
                state.copy(portions = listOf(portion) + remaining)
            }
            is ManualAddMealEvent.RemoveIngredient -> _uiState.update { state ->
                state.copy(portions = state.portions.filterNot { it.barcode == event.barcode })
            }
            is ManualAddMealEvent.MealNameChanged -> {
                _uiState.update {
                    it.copy(mealName = event.name)
                }
            }
            is ManualAddMealEvent.MealWeightChanged -> {
                _uiState.update {
                    it.copy(weight = event.weight)
                }
            }
            is ManualAddMealEvent.MealTypeSelected -> {
                _uiState.update {
                    it.copy(selectedMealType = event.type)
                }
            }
            is ManualAddMealEvent.CaloriesChanged -> {
                _uiState.update {
                    it.copy(calories = event.calories)
                }
            }
            is ManualAddMealEvent.ProteinsChanged -> {
                _uiState.update {
                    it.copy(proteins = event.proteins)
                }
            }
            is ManualAddMealEvent.FatsChanged -> {
                _uiState.update {
                    it.copy(fats = event.fats)
                }
            }
            is ManualAddMealEvent.CarbsChanged -> {
                _uiState.update {
                    it.copy(carbs = event.carbs)
                }
            }
            ManualAddMealEvent.OnSaveClick -> {
                saveMeal()
            }
            ManualAddMealEvent.OnBackClick -> {
                viewModelScope.launch {
                    _effect.send(ManualAddMealEffect.CloseScreen)
                }
            }
            ManualAddMealEvent.OnSearchClick -> {
                viewModelScope.launch {
                    _effect.send(ManualAddMealEffect.NavigateToSearch)
                }
            }
        }
    }

    private fun searchCatalog(query: String) {
        searchJob?.cancel()
        _uiState.update { it.copy(productQuery = query, products = null, searchFailed = false) }
        searchJob = viewModelScope.launch {
            if (query.isNotBlank()) delay(250.milliseconds)
            val result = searchProducts(query)
            ensureActive()
            _uiState.update { state ->
                when (result) {
                    is Result.Success -> state.copy(products = result.data)
                    is Result.Error -> state.copy(searchFailed = true)
                }
            }
        }
    }

    private fun saveMeal() {
        val state = _uiState.value
        if (!state.canSave) return
        _uiState.update { it.copy(isSaving = true) }

        viewModelScope.launch {
            try {
                val totals = state.nutrition
                val meal = Meal(
                    name = state.mealName.trim(),
                    weight = totals.weight,
                    calories = totals.calories,
                    proteins = totals.protein,
                    fats = totals.fat,
                    carbs = totals.carb,
                    time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
                    type = state.selectedMealType,
                    ingredient = state.ingredients
                )

                saveManualAddMealDBUseCase(selectedDate.value, meal)
            } catch (e: CancellationException) {
                _uiState.update { it.copy(isSaving = false) }
                throw e
            } catch (_: Exception) {
                _uiState.update { it.copy(isSaving = false) }
                _effect.send(
                    element = ManualAddMealEffect.ShowSnackbar(
                        messageCode = SnackbarMessageCode.MEAL_SAVE_ERROR,
                        isError = true
                    )
                )
                return@launch
            }

            _uiState.update { it.copy(isSaving = false, isSaved = true) }
            _effect.send(ManualAddMealEffect.ShowSnackbar(SnackbarMessageCode.MEAL_SAVED, isError = false))
            delay(2_000.milliseconds)
            _effect.send(ManualAddMealEffect.CloseScreen)
        }
    }
}
