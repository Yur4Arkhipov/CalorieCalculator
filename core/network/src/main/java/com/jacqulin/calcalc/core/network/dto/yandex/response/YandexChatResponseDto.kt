package com.jacqulin.calcalc.core.network.dto.yandex.response

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class YandexChatResponseDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("object")
    val `object`: String,
    @SerializedName("created")
    val created: String,
    @SerializedName("model")
    val model: String,
    @SerializedName("choices")
    val choices: List<YandexChoiceDto>,
    @SerializedName("usage")
    val usage: YandexUsageDto?
)
