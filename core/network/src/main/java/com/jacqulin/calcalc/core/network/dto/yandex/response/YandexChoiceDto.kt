package com.jacqulin.calcalc.core.network.dto.yandex.response

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class YandexChoiceDto(
    @SerializedName("index")
    val index: Int,
    @SerializedName("message")
    val message: YandexAssistantMessageDto,
    @SerializedName("finish_reason")
    val finish_reason: String
)
