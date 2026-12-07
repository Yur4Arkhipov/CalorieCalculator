package com.jacqulin.calcalc.core.network.dto.yandex.request

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

//@Serializable
data class YandexChatRequestDto(
//    @SerializedName("model")
    val model: String,
//    @SerializedName("messages")
    val messages: List<YandexMessageDto>,
//    @SerializedName("response_format")
    val response_format: YandexResponseFormatDto? = null,
//    @SerializedName("max_completion_tokens")
    val max_completion_tokens: Int = 1200,
    val temperature: Double = 0.2,
    val reasoning_effort: String = "none",
)
