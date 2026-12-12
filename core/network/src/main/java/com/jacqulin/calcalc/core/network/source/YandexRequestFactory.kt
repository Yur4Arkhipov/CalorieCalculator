package com.jacqulin.calcalc.core.network.source

import com.jacqulin.calcalc.core.network.dto.yandex.request.YandexChatRequestDto
import com.jacqulin.calcalc.core.network.dto.yandex.request.YandexContentDto
import com.jacqulin.calcalc.core.network.dto.yandex.request.YandexJsonSchemaDto
import com.jacqulin.calcalc.core.network.dto.yandex.request.YandexMessageDto
import com.jacqulin.calcalc.core.network.dto.yandex.request.YandexResponseFormatDto
import javax.inject.Inject
import com.jacqulin.taskmanager.core.model.YandexModel

internal class YandexRequestFactory @Inject constructor() {

    fun createMealTextAnalysisRequest(
        description: String,
        folderId: String,
        model: YandexModel
    ): YandexChatRequestDto =
        YandexChatRequestDto(
            model = YandexPromptProvider.modelUri(folderId, model),
            reasoningEffort = when (model) {
                YandexModel.GLM_5_4 -> "low"
                YandexModel.DEEPSEEK_V4_1, YandexModel.QWEN_3_6 -> "none"
            },
            maxCompletionTokens = 1200,
            messages = listOf(
                YandexMessageDto(
                    role = "system",
                    content = listOf(
                        YandexContentDto(
                            type = "text",
                            text = YandexPromptProvider.textSystemInstructions
                        )
                    )
                ),
                YandexMessageDto(
                    role = "user",
                    content = listOf(
                        YandexContentDto(
                            type = "text",
                            text = description
                        )
                    ),
                )
            ),
            responseFormat = YandexResponseFormatDto(
                type = "json_schema",
                jsonSchema = YandexJsonSchemaDto(
                    name = "nutrition",
                    schema = YandexPromptProvider.nutritionSchema
                )
            )
        )
}
