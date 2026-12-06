package com.jacqulin.calcalc.core.data.usecase.settings

import com.jacqulin.calcalc.core.domain.repository.UiPreferencesRepository
import com.jacqulin.calcalc.core.domain.usecase.settings.DismissAiSettingsHintUseCase

class DismissAiSettingsHintUseCaseImpl(
    private val repository: UiPreferencesRepository
): DismissAiSettingsHintUseCase {
    override suspend fun invoke() = repository.dismissAiSettingsHint()
}
