package com.jacqulin.calcalc.core.domain.usecase.settings

interface IsAiSettingsHintDismissedUseCase {
    suspend operator fun invoke(): Boolean
}
