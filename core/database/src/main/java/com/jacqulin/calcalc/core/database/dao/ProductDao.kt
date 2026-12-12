package com.jacqulin.calcalc.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.jacqulin.taskmanager.core.model.CatalogProduct

@Dao
interface ProductDao {
    @Query(
        """
        SELECT barcode, name, brand, quantity, kcal100, protein100, fat100, carbs100
        FROM products
        WHERE barcode = :query OR instr(searchText, :query) > 0
        ORDER BY barcode = :query DESC, instr(searchText, :query), length(name), barcode
        LIMIT 50
        """
    )
    suspend fun search(query: String): List<CatalogProduct>
}
