package com.boneclaw.core.network.dto

import com.boneclaw.core.domain.model.ProductSummary
import kotlinx.serialization.Serializable

@Serializable
data class MenuResponse(
    val categories: List<MenuCategoryDto>,
    val items: List<MenuItemDto>
)

@Serializable
data class MenuCategoryDto(
    val id: Long,
    val name: String,
    val items: List<MenuCategoryItemDto>
)

@Serializable
data class MenuCategoryItemDto(
    val id: Long,
    val type: String
)

@Serializable
data class MenuItemDto(
    val id: Long,
    val name: String,
    val description: String? = null,
    val price: Double,
    val imageUrl: String? = null,
    val availableQuantity: Int
)

fun MenuItemDto.toDomain(): ProductSummary = ProductSummary(
    id = id,
    name = name,
    price = price,
    imageUrl = imageUrl,
    availableQuantity = availableQuantity
)
