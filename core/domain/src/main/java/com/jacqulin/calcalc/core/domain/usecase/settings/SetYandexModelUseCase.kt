package com.jacqulin.calcalc.core.domain.usecase.settings

import com.jacqulin.calcalc.core.domain.repository.AiTokensRepository
import com.jacqulin.taskmanager.core.model.YandexModel

class SetYandexModelUseCase(private val repository: AiTokensRepository) {
    suspend operator fun invoke(model: YandexModel) = repository.setSelectedModel(model)
}
