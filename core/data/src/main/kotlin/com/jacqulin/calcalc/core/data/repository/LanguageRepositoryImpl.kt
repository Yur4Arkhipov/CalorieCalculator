package com.jacqulin.calcalc.core.data.repository

import com.jacqulin.calcalc.core.domain.repository.LanguageRepository
import com.jacqulin.calcalc.core.platform.language.AppLanguageManager
import com.jacqulin.taskmanager.core.model.AppLanguage
import javax.inject.Inject

class LanguageRepositoryImpl @Inject constructor(
    private val manager: AppLanguageManager
): LanguageRepository {

    override fun initialize() =
        manager.initialize()

    override fun getLanguage(): AppLanguage =
        manager.getLanguage()

    override fun setLanguage(language: AppLanguage) =
        manager.setLanguage(language)
}
