package com.jacqulin.calcalc.core.network.dto.yandex.request

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class YandexContentDto(
    val type: String,
    val text: String? = null,
    @SerialName("image_url")
    val imageUrl: YandexImageUrlDto? = null
)
