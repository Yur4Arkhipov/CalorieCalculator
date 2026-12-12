package com.jacqulin.calcalc.core.data.usecase.settings

import com.jacqulin.calcalc.core.domain.repository.UiPreferencesRepository
import com.jacqulin.calcalc.core.domain.usecase.settings.IsProfileHintDismissedUseCase

class IsProfileHintDismissedUseCaseImpl(
    private val repository: UiPreferencesRepository
) : IsProfileHintDismissedUseCase {
    override suspend operator fun invoke(): Boolean = repository.isProfileHintDismissed()
}
