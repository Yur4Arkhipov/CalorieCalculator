package com.jacqulin.calcalc.core.data.usecase.settings

import com.jacqulin.calcalc.core.domain.repository.LanguageRepository
import com.jacqulin.calcalc.core.domain.usecase.settings.SetLanguageUseCase
import com.jacqulin.taskmanager.core.model.AppLanguage
import javax.inject.Inject

class SetLanguageUseCaseImpl @Inject constructor(
    private val repository: LanguageRepository
): SetLanguageUseCase {
    override operator fun invoke(language: AppLanguage) = repository.setLanguage(language)
}