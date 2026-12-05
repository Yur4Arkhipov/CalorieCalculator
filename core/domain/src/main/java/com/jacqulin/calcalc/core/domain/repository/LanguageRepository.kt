package com.jacqulin.calcalc.core.domain.repository

import com.jacqulin.taskmanager.core.model.AppLanguage

interface LanguageRepository {
    fun initialize()
    fun getLanguage(): AppLanguage
    fun setLanguage(language: AppLanguage)
}
