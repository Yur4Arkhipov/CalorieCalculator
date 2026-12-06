package com.jacqulin.calcalc.core.domain.usecase.settings

import com.jacqulin.calcalc.core.util.Result
import com.jacqulin.calcalc.core.util.errors.AppError

interface CheckAiTokensSavedUseCase {
    suspend operator fun invoke(): Result<Boolean, AppError>
}
