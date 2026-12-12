package com.jacqulin.calcalc.core.data.usecase.settings

import com.jacqulin.calcalc.core.domain.repository.AiTokensRepository
import com.jacqulin.calcalc.core.domain.usecase.settings.ClearAiTokensUseCase

class ClearAiTokensUseCaseImpl(
    private val repository: AiTokensRepository
) : ClearAiTokensUseCase {
    override suspend fun invoke() = repository.clearAiTokens()
}
