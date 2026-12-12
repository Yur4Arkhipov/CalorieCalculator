package com.jacqulin.calcalc.feature.home.ui.aitext

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jacqulin.calcalc.core.domain.model.Meal
import com.jacqulin.calcalc.core.domain.model.MealType
import com.jacqulin.calcalc.core.domain.usecase.AnalyzeMealUseCase
import com.jacqulin.calcalc.core.domain.usecase.ObserveSelectedDateUseCase
import com.jacqulin.calcalc.core.domain.usecase.SaveManualAddMealDBUseCase
import com.jacqulin.calcalc.core.util.Result
import com.jacqulin.calcalc.core.util.effects.SnackbarMessageCode
import com.jacqulin.calcalc.core.util.effects.UiEffect
import com.jacqulin.calcalc.core.util.errors.ErrorUiMapper
import com.jacqulin.taskmanager.core.model.Nutrition
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

data class AiMealDescriptionUiState(
    val description: String = "",
    val selectedMealType: MealType = MealType.BREAKFAST,
    val isProcessing: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val result: Nutrition? = null
)

@HiltViewModel
class AiMealDescriptionViewModel @Inject constructor(
    private val analyzeMealUseCase: AnalyzeMealUseCase,
    private val saveManualAddMealDBUseCase: SaveManualAddMealDBUseCase,
    observeSelectedDate: ObserveSelectedDateUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AiMealDescriptionUiState())
    val uiState: StateFlow<AiMealDescriptionUiState> = _uiState.asStateFlow()

    private val selectedDate = observeSelectedDate()

    private val _effect = Channel<UiEffect>()
    val effect = _effect.receiveAsFlow()


    fun onDescriptionChange(description: String) {
        _uiState.value = _uiState.value.copy(description = description, result = null)
    }

    fun onMealTypeSelected(type: MealType) {
        _uiState.value = _uiState.value.copy(selectedMealType = type)
    }

    fun onAnalyze() {
        if (_uiState.value.isProcessing || _uiState.value.isSaving) return
        _uiState.value = _uiState.value.copy(isProcessing = true, error = null, result = null)
        viewModelScope.launch {
            when(val result = analyzeMealUseCase(_uiState.value.description)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(isProcessing = false, result = result.data)
                }
                is Result.Error -> {
                    val message = ErrorUiMapper.toMessage(result.error)
                    _uiState.value = _uiState.value.copy(
                        isProcessing = false,
                        error = message
                    )
                }
            }
        }
    }

    fun updateResult(nutrition: Nutrition) {
        val state = _uiState.value
        if (state.result != null && !state.isSaving) {
            _uiState.value = state.copy(result = nutrition)
        }
    }

    fun onSave() {
        val state = _uiState.value
        val nutrition = state.result ?: return
        if (state.isSaving) return
        _uiState.value = state.copy(isSaving = true)
        viewModelScope.launch {
            try {
                val calories = state.result.calories
                val proteins = state.result.protein
                val fats = state.result.fat
                val carbs = state.result.carb

                val meal = Meal(
                    name = nutrition.name,
                    weight = nutrition.weight,
                    ingredient = nutrition.ingredient,
                    calories = calories,
                    proteins = proteins,
                    fats = fats,
                    carbs = carbs,
                    time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
                    type = state.selectedMealType
                )

                saveManualAddMealDBUseCase(selectedDate.value, meal)
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(isSaving = false)
                _effect.send(
                    element = UiEffect.ShowSnackbar(
                        messageCode = SnackbarMessageCode.MEAL_SAVE_ERROR,
                        isError = true
                    )
                )
                return@launch
            }

            _effect.send(UiEffect.ShowSnackbar(SnackbarMessageCode.MEAL_SAVED, isError = false))
            delay(2_000.milliseconds)
            _effect.send(UiEffect.CloseScreen)
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
