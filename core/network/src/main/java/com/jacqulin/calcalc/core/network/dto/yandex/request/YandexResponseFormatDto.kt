package com.jacqulin.calcalc.core.network.dto.yandex.request

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

//@Serializable
data class YandexResponseFormatDto(
//    @SerializedName("type")
    val type: String,
//    @SerializedName("json_schema")
    val json_schema: YandexJsonSchemaDto? = null
)
