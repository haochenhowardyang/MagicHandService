package com.boneclaw.core.domain.model

data class ProductSummary(
    val id: Long,
    val name: String,
    val price: Double,
    val imageUrl: String?,
    val availableQuantity: Int = Int.MAX_VALUE
)

data class Product(
    val id: Long,
    val name: String,
    val description: String?,
    val price: Double,
    val imageUrls: List<String>,
    val storeId: Long,
    val itemsInStock: Int,
    val itemsSold: Int
) {
    val primaryImageUrl: String
        get() = imageUrls.firstOrNull() ?: ""

    val isInStock: Boolean
        get() = itemsInStock > 0

    fun toSummary(): ProductSummary = ProductSummary(
        id = id,
        name = name,
        price = price,
        imageUrl = primaryImageUrl
    )
}
