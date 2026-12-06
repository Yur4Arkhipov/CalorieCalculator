package com.jacqulin.calcalc.core.data.usecase.settings

import com.jacqulin.calcalc.core.domain.repository.UiPreferencesRepository
import com.jacqulin.calcalc.core.domain.usecase.settings.IsAiSettingsHintDismissedUseCase

class IsAiSettingsHintDismissedUseCaseImpl(
    private val repository: UiPreferencesRepository
): IsAiSettingsHintDismissedUseCase {
    override suspend operator fun invoke(): Boolean = repository.isAiSettingsHintDismissed()
}
