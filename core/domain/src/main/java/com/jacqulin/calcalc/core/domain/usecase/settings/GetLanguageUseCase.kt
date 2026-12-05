package com.jacqulin.calcalc.core.domain.usecase.settings

import com.jacqulin.taskmanager.core.model.AppLanguage

interface GetLanguageUseCase {
    suspend operator fun invoke(): AppLanguage
}
