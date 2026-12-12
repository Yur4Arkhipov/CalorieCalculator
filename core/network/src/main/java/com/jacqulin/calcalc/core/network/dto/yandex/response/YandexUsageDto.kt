package com.jacqulin.calcalc.core.network.dto.yandex.response

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class YandexUsageDto(
    @SerialName("prompt_tokens")
    val promptTokens: Int,
    @SerialName("total_tokens")
    val totalTokens: Int,
    @SerialName("completion_tokens")
    val completionTokens: Int
)
