package com.jacqulin.calcalc.core.network.dto.yandex.response

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class YandexAssistantMessageDto(
    @SerializedName("role")
    val role: String,
    @SerializedName("content")
    val content: String
)
