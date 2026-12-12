package com.jacqulin.calcalc.core.network.dto.yandex.request

import kotlinx.serialization.Serializable

@Serializable
data class YandexMessageDto(
    val role: String,
    val content: List<YandexContentDto>
)
