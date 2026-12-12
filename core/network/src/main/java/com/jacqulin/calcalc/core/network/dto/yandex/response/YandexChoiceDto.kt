package com.jacqulin.calcalc.core.network.dto.yandex.response

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class YandexChoiceDto(
    val index: Int = 0,
    val message: YandexAssistantMessageDto,
    @SerialName("finish_reason")
    val finishReason: String? = null
)
