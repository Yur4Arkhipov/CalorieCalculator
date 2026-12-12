package com.jacqulin.calcalc.core.domain.repository

import com.jacqulin.calcalc.core.util.Result
import com.jacqulin.calcalc.core.util.errors.AppError
import com.jacqulin.taskmanager.core.model.CatalogProduct

interface ProductRepository {
    suspend fun search(query: String): Result<List<CatalogProduct>, AppError>
}
