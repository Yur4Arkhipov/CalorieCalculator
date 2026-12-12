package com.jacqulin.calcalc.core.network.source

import com.jacqulin.calcalc.core.util.Result
import com.jacqulin.calcalc.core.util.errors.AppError
import com.jacqulin.taskmanager.core.model.Nutrition
import com.jacqulin.taskmanager.core.model.YandexModel

interface YandexNetworkDataSource {

    suspend fun analyzeText(
        authorization: String,
        folderId: String,
        model: YandexModel,
        description: String
    ): Result<Nutrition, AppError>

}
