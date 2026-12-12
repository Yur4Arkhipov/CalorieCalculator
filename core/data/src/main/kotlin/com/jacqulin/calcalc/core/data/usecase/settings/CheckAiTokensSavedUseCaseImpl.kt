package com.jacqulin.calcalc.core.data.usecase.settings

import com.jacqulin.calcalc.core.domain.repository.AiTokensRepository
import com.jacqulin.calcalc.core.domain.usecase.settings.CheckAiTokensSavedUseCase
import com.jacqulin.calcalc.core.util.Result
import com.jacqulin.calcalc.core.util.errors.AppError

class CheckAiTokensSavedUseCaseImpl(
    private val repository: AiTokensRepository
): CheckAiTokensSavedUseCase {
    override suspend fun invoke(): Result<Boolean, AppError> =
        repository.checkAiTokensSaved()
}