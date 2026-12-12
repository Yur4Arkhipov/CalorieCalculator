package com.jacqulin.calcalc.core.data.repository

import com.jacqulin.calcalc.core.domain.repository.AiRepository
import com.jacqulin.calcalc.core.domain.repository.AiTokensRepository
import com.jacqulin.calcalc.core.network.source.YandexNetworkDataSource
import com.jacqulin.calcalc.core.util.Result
import com.jacqulin.calcalc.core.util.errors.AppError
import com.jacqulin.taskmanager.core.model.Nutrition
import javax.inject.Inject

class AiRepositoryImpl @Inject constructor(
    private val network: YandexNetworkDataSource,
    private val aiTokensRepository: AiTokensRepository
) : AiRepository {

    override suspend fun analyzeMeal(description: String): Result<Nutrition, AppError> {
        val tokens = aiTokensRepository.getAiTokens()

        return network.analyzeText(
            description = description,
            authorization = tokens.token,
            model = tokens.selectedModel,
            folderId = tokens.folderId
        )
    }

    override suspend fun analyzeMealFromImage(imageBase64: String): Result <Nutrition, AppError> {
/*        return try {
            val request = AnalyzeImageRequest(imageBase64)
            val response = aiApi.analyzeImage(request)

            if (response.name?.trim()?.lowercase() == "not_food") {
                return Result.Error(AppError.NotFood)
            }
            Result.Success(response.toDomain())
        } catch (e: Throwable) {
            Result.Error(ErrorHandler.mapError(e))
        }*/
        TODO()
    }

    override suspend fun refineMeal(
        currentMeal: Nutrition,
        userPrompt: String
    ): Result<Nutrition, AppError> {
/*        return try {
            val request = RefineMealRequest(
                currentMeal = currentMeal.toDto(),
                userPrompt = userPrompt
            )
            val response = aiApi.refineMeal(request)

            if (response.name?.trim()?.lowercase() == "not_food") {
                return Result.Error(AppError.NotFood)
            }
            Result.Success(response.toDomain())
        } catch (e: Throwable) {
            Result.Error(ErrorHandler.mapError(e))
        }*/
        TODO()
    }
}
