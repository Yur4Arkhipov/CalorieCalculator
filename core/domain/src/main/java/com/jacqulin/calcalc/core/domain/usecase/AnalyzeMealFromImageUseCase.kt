package com.jacqulin.calcalc.core.domain.usecase

import com.jacqulin.calcalc.core.util.Result
import com.jacqulin.calcalc.core.util.errors.AppError
import com.jacqulin.taskmanager.core.model.Nutrition

interface AnalyzeMealFromImageUseCase {
    suspend operator fun invoke(imageBytes: ByteArray): Result<Nutrition, AppError>
}