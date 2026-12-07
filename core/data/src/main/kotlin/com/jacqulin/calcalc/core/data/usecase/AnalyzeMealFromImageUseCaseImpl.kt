package com.jacqulin.calcalc.core.data.usecase

import com.jacqulin.calcalc.core.domain.repository.AiRepository
import com.jacqulin.calcalc.core.domain.repository.ImageRepository
import com.jacqulin.calcalc.core.domain.usecase.AnalyzeMealFromImageUseCase
import com.jacqulin.calcalc.core.util.Result
import com.jacqulin.calcalc.core.util.errors.AppError
import com.jacqulin.taskmanager.core.model.Nutrition

class AnalyzeMealFromImageUseCaseImpl(
    private val aiRepository: AiRepository,
    private val imageRepository: ImageRepository,
) : AnalyzeMealFromImageUseCase {
    override suspend fun invoke(imageBytes: ByteArray): Result<Nutrition, AppError> {
        val base64 = imageRepository.encodeForAi(imageBytes)
        val nutrition = aiRepository.analyzeMealFromImage(base64)

        return nutrition
    }
}