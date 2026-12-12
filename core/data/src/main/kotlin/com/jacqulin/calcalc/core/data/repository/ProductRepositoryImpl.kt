package com.jacqulin.calcalc.core.data.repository

import com.jacqulin.calcalc.core.database.dao.ProductDao
import com.jacqulin.calcalc.core.domain.repository.ProductRepository
import com.jacqulin.calcalc.core.util.Result
import com.jacqulin.calcalc.core.util.errors.AppError
import com.jacqulin.calcalc.core.util.errors.ErrorHandler
import com.jacqulin.taskmanager.core.model.CatalogProduct
import javax.inject.Inject

class ProductRepositoryImpl @Inject constructor(
    private val dao: ProductDao
) : ProductRepository {
    override suspend fun search(query: String): Result<List<CatalogProduct>, AppError> {
        return try {
            // Match the normalization used by catalog/build_catalog.py.
            val normalized = query.lowercase().replace('ё', 'е').replace(',', '.')
            val result = dao.search(normalized)
            Result.Success(result)
        } catch (e: Exception) {
            Result.Error(ErrorHandler.mapError(e))
        }
    }
}
