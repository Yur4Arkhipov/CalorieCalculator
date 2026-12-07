package com.jacqulin.calcalc.core.network.dto.yandex.request

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.Serializable

@Serializable
data class YandexJsonSchemaDto(
    val name: String,
    val schema: JsonObject
)
