package com.jacqulin.calcalc.core.datastore.model

import com.jacqulin.taskmanager.core.model.AiData
import kotlinx.serialization.Serializable

@Serializable
data class AiTokens(
    val token: String,
    val url: String
)

internal fun AiTokens.toAiData() = AiData(
    token = token,
    url = url
)
