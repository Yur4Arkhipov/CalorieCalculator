package com.jacqulin.calcalc.core.domain.usecase.settings

interface IsProfileHintDismissedUseCase {
    suspend operator fun invoke(): Boolean
}
