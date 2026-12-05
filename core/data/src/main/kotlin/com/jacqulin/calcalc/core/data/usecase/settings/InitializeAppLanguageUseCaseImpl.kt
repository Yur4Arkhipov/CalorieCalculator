package com.jacqulin.calcalc.core.data.usecase.settings

import com.jacqulin.calcalc.core.domain.repository.LanguageRepository
import com.jacqulin.calcalc.core.domain.usecase.settings.InitializeAppLanguageUseCase
import javax.inject.Inject

class InitializeAppLanguageUseCaseImpl @Inject constructor(
    private val repository: LanguageRepository
): InitializeAppLanguageUseCase {
    override operator fun invoke() = repository.initialize()
}
