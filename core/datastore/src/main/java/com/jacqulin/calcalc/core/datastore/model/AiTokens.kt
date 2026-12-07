package com.jacqulin.calcalc.core.datastore.model

import com.jacqulin.taskmanager.core.model.AiData
import com.jacqulin.taskmanager.core.model.YandexModel
import kotlinx.serialization.Serializable

@Serializable
data class AiTokens(
    val token: String,
    val folderId: String,
    val selectedModel: YandexModel = YandexModel.QWEN_3_6
)

internal fun AiTokens.toAiData() = AiData(
    token = token,
    folderId = folderId,
    selectedModel = selectedModel
)
