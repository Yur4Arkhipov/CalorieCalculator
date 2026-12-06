package com.jacqulin.calcalc.core.domain.usecase.settings

import com.jacqulin.taskmanager.core.model.AppLanguage

interface SetLanguageUseCase {
    operator fun invoke(language: AppLanguage)
}
