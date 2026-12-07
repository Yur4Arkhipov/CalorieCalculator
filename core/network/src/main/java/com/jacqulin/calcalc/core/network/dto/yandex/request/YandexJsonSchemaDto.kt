package com.jacqulin.calcalc.core.network.dto.yandex.request

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

//@Serializable
data class YandexJsonSchemaDto(
//    @SerializedName("name")
    val name: String,
//    @SerializedName("schema")
    val schema: Map<String, Any>
)
