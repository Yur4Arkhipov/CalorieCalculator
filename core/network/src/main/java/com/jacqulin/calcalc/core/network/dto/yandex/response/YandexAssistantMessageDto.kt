package com.jacqulin.calcalc.core.network.dto.yandex.response

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class YandexAssistantMessageDto(
    val role: String,
    val content: String? = null,
    @SerialName("reasoning_content")
    val reasoningContent: String? = null
)
