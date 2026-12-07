package com.jacqulin.calcalc.core.data.repository

import com.jacqulin.calcalc.core.datastore.AiTokensDataStore
import com.jacqulin.calcalc.core.domain.repository.AiTokensRepository
import com.jacqulin.calcalc.core.util.Result
import com.jacqulin.calcalc.core.util.errors.AppError
import com.jacqulin.taskmanager.core.model.AiData
import com.jacqulin.taskmanager.core.model.YandexModel
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiTokensRepositoryImpl @Inject constructor(
    private val aiTokensDataStore: AiTokensDataStore
) : AiTokensRepository {
    override fun observeSelectedModel() = aiTokensDataStore.observeSelectedModel()

    override suspend fun setSelectedModel(model: YandexModel) = aiTokensDataStore.setSelectedModel(model)

    override suspend fun getAiTokens(): AiData =
        aiTokensDataStore.getAiTokens()

    override suspend fun saveAiTokens(aiData: AiData): Result<Unit, AppError> =
        aiTokensDataStore.saveAiTokens(aiData)

    override suspend fun checkAiTokensSaved(): Result<Boolean, AppError> =
        aiTokensDataStore.checkAiTokensSaved()

    override suspend fun clearAiTokens() =
        aiTokensDataStore.clearAiTokens()
}
