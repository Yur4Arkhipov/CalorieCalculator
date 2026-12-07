package com.jacqulin.calcalc.core.domain.usecase.settings

import com.jacqulin.calcalc.core.domain.repository.AiTokensRepository

class ObserveYandexModelUseCase(private val repository: AiTokensRepository) {
    operator fun invoke() = repository.observeSelectedModel()
}
