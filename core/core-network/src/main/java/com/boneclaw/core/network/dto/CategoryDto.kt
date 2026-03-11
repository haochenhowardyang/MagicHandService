package com.boneclaw.core.network.dto

import com.boneclaw.core.domain.model.Category
import kotlinx.serialization.Serializable

@Serializable
data class CategoryListResponse(
    val categories: List<CategoryDto>
)

@Serializable
data class CategoryDto(
    val id: Long,
    val name: String
)

fun CategoryDto.toDomain(): Category = Category(
    id = id,
    name = name
)

fun CategoryListResponse.toDomain(): List<Category> = categories.map { it.toDomain() }
