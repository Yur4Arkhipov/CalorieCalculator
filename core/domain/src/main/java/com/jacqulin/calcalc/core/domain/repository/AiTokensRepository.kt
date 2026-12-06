package com.jacqulin.calcalc.core.domain.repository

import com.jacqulin.calcalc.core.util.Result
import com.jacqulin.calcalc.core.util.errors.AppError
import com.jacqulin.taskmanager.core.model.AiData

interface AiTokensRepository {
    suspend fun getAiTokens(): AiData
    suspend fun saveAiTokens(aiData: AiData): Result<Unit, AppError>
    suspend fun checkAiTokensSaved(): Result<Boolean, AppError>
    suspend fun clearAiTokens()
}
