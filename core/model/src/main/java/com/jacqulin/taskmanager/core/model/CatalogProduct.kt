package com.jacqulin.taskmanager.core.model

/**
 * Nutrients per 100 g or 100 ml as reported by Open Food Facts. Quantity is the package label.
 */
data class CatalogProduct(
    val barcode: String,
    val name: String,
    val brand: String,
    val quantity: String,
    val kcal100: Double,
    val protein100: Double,
    val fat100: Double,
    val carbs100: Double
)
