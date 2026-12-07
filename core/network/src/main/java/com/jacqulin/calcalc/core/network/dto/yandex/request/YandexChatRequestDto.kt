package com.jacqulin.calcalc.core.network.dto.yandex.request

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class YandexChatRequestDto(
    val model: String,
    val messages: List<YandexMessageDto>,
    @SerialName("response_format")
    val responseFormat: YandexResponseFormatDto,
    @SerialName("max_completion_tokens")
    val maxCompletionTokens: Int = 1200,
    val temperature: Double = 0.2,
    @SerialName("reasoning_effort")
    val reasoningEffort: String = "none",
)
