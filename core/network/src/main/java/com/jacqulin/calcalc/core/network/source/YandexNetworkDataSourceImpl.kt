package com.jacqulin.calcalc.core.network.source

import com.jacqulin.calcalc.core.network.dto.yandex.NutritionDto
import com.jacqulin.calcalc.core.network.dto.yandex.toDomain
import com.jacqulin.calcalc.core.network.service.YandexAiApiService
import com.jacqulin.calcalc.core.util.Result
import com.jacqulin.calcalc.core.util.errors.AppError
import com.jacqulin.calcalc.core.util.errors.ErrorHandler
import com.jacqulin.taskmanager.core.model.Nutrition
import com.jacqulin.taskmanager.core.model.YandexModel
import kotlinx.serialization.json.Json
import javax.inject.Inject

internal class YandexNetworkDataSourceImpl @Inject constructor(
    private val api: YandexAiApiService,
    private val requestFactory: YandexRequestFactory,
    private val networkJson: Json,
): YandexNetworkDataSource {

    override suspend fun analyzeText(
        authorization: String,
        folderId: String,
        model: YandexModel,
        description: String
    ): Result<Nutrition, AppError> {
        return try {
            val request = requestFactory.createMealTextAnalysisRequest(description, folderId, model)
            val response = api.chat(
                authorization = "Api-Key $authorization",
                folderId = folderId,
                request = request
            )

            val content = response.choices
                .firstOrNull()
                ?.message
                ?.content
                ?: error("AI returned empty response")

            val dto = networkJson.decodeFromString<NutritionDto>(content)
            if (dto.name?.trim()?.lowercase() == "not_food") {
                return Result.Error(AppError.NotFood)
            }

            Result.Success(dto.toDomain())
        } catch (e: Exception) {
            Result.Error(ErrorHandler.mapError(e))
        }
    }
}
