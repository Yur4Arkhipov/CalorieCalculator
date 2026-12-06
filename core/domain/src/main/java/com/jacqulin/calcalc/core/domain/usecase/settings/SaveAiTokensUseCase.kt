package com.jacqulin.calcalc.core.domain.usecase.settings

import com.jacqulin.calcalc.core.util.Result
import com.jacqulin.calcalc.core.util.errors.AppError
import com.jacqulin.taskmanager.core.model.AiData

interface SaveAiTokensUseCase {
    suspend operator fun invoke(aiData: AiData): Result<Unit, AppError>
}
