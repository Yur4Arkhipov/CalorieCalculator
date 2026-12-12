package com.jacqulin.calcalc.core.domain.usecase

import com.jacqulin.calcalc.core.util.Result
import com.jacqulin.calcalc.core.util.errors.AppError
import com.jacqulin.taskmanager.core.model.Nutrition

interface AnalyzeMealUseCase {
    suspend operator fun invoke(description: String): Result<Nutrition, AppError>
}