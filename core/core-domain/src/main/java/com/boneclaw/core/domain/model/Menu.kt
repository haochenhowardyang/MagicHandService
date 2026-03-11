package com.boneclaw.core.domain.model

data class Menu(
    val categories: List<MenuCategory>,
    val allProducts: List<ProductSummary>
)

data class MenuCategory(
    val id: Long,
    val name: String,
    val productIds: List<Long>
)
