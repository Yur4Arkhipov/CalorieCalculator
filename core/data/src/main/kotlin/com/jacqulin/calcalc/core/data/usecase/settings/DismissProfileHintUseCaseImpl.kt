package com.jacqulin.calcalc.core.data.usecase.settings

import com.jacqulin.calcalc.core.domain.repository.UiPreferencesRepository
import com.jacqulin.calcalc.core.domain.usecase.settings.DismissProfileHintUseCase

class DismissProfileHintUseCaseImpl(
    private val repository: UiPreferencesRepository
): DismissProfileHintUseCase {
    override suspend fun invoke() = repository.dismissProfileHint()
}
