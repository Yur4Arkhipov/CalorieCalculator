package com.jacqulin.calcalc.core.network.dto.yandex.request

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

//@Serializable
data class YandexContentDto(
//    @SerializedName("type")
    val type: String,
//    @SerializedName("text")
    val text: String? = null,
//    @SerializedName("image_url")
    val image_url: YandexImageUrlDto? = null
)
