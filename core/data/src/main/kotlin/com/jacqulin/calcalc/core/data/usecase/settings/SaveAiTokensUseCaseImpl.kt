package com.jacqulin.calcalc.core.data.usecase.settings

import com.jacqulin.calcalc.core.domain.repository.AiTokensRepository
import com.jacqulin.calcalc.core.domain.usecase.settings.SaveAiTokensUseCase
import com.jacqulin.calcalc.core.util.Result
import com.jacqulin.calcalc.core.util.errors.AppError
import com.jacqulin.taskmanager.core.model.AiData
import javax.inject.Inject

class SaveAiTokensUseCaseImpl @Inject constructor(
    private val repository: AiTokensRepository
) : SaveAiTokensUseCase {
    override suspend fun invoke(aiData: AiData): Result<Unit, AppError> =
        repository.saveAiTokens(aiData)
}
