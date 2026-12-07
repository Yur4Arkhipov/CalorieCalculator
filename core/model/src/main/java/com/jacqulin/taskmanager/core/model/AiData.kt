package com.jacqulin.taskmanager.core.model

data class AiData(
    val token: String,
    val folderId: String,
    val selectedModel: YandexModel = YandexModel.QWEN_3_6
)
