package com.jacqulin.calcalc.core.network.dto.yandex.request

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class YandexResponseFormatDto(
    val type: String,
    @SerialName("json_schema")
    val jsonSchema: YandexJsonSchemaDto? = null
)
