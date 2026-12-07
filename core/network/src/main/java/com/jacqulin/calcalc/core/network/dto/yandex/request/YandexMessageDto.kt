package com.jacqulin.calcalc.core.network.dto.yandex.request

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

//@Serializable
data class YandexMessageDto(
//    @SerializedName("role")
    val role: String,
//    @SerializedName("content")
    val content: List<YandexContentDto>
)
