package com.jacqulin.calcalc.core.network.dto.yandex.response

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

@Serializable
data class YandexUsageDto(
    @SerializedName("prompt_tokens")
    val prompt_tokens: Int,
    @SerializedName("total_tokens")
    val total_tokens: Int,
    @SerializedName("completion_tokens")
    val completion_tokens: Int
)
