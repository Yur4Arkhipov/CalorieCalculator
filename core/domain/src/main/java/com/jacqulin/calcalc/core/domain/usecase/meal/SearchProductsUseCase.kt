package com.jacqulin.calcalc.core.domain.usecase.meal

import com.jacqulin.calcalc.core.domain.repository.ProductRepository
import com.jacqulin.calcalc.core.util.Result
import com.jacqulin.calcalc.core.util.errors.AppError
import com.jacqulin.taskmanager.core.model.CatalogProduct

class SearchProductsUseCase(private val repository: ProductRepository) {
    suspend operator fun invoke(query: String): Result<List<CatalogProduct>, AppError> =
        repository.search(query.trim())
}
