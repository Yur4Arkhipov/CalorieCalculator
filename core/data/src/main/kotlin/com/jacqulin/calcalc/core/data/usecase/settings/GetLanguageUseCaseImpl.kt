package com.jacqulin.calcalc.core.data.usecase.settings

import com.jacqulin.calcalc.core.domain.repository.LanguageRepository
import com.jacqulin.calcalc.core.domain.usecase.settings.GetLanguageUseCase
import javax.inject.Inject

class GetLanguageUseCaseImpl @Inject constructor(
    private val repository: LanguageRepository
): GetLanguageUseCase {
    override suspend operator fun invoke() = repository.getLanguage()
}