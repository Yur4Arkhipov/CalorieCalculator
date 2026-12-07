package com.jacqulin.calcalc.core.network.dto.yandex.response

import kotlinx.serialization.Serializable

@Serializable
data class YandexChatResponseDto(
    val id: String,
    val model: String,
    val choices: List<YandexChoiceDto>,
)
