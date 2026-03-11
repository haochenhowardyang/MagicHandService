package com.boneclaw.core.network.dto

import com.boneclaw.core.domain.model.Product
import com.boneclaw.core.domain.model.ProductSummary
import kotlinx.serialization.Serializable

@Serializable
data class ProductListResponse(
    val products: List<ProductSummaryDto>
)

@Serializable
data class ProductSummaryDto(
    val id: Long,
    val name: String,
    val price: Double,
    val imageUrl: String? = null
)

@Serializable
data class VendingMachineProductListResponse(
    val products: List<VendingMachineProductDto>
)

@Serializable
data class VendingMachineProductDto(
    val id: Long,
    val name: String,
    val price: Double,
    val imageUrl: String? = null,
    val availableQuantity: Int
)

@Serializable
data class ProductDto(
    val id: Long,
    val name: String,
    val description: String? = null,
    val price: Double,
    val imageUrls: List<String>,
    val storeId: Long,
    val itemsInStock: Int,
    val itemsSold: Int
)

fun ProductSummaryDto.toDomain(): ProductSummary = ProductSummary(
    id = id,
    name = name,
    price = price,
    imageUrl = imageUrl
)

fun ProductListResponse.toDomain(): List<ProductSummary> = products.map { it.toDomain() }

fun VendingMachineProductDto.toDomain(): ProductSummary = ProductSummary(
    id = id,
    name = name,
    price = price,
    imageUrl = imageUrl,
    availableQuantity = availableQuantity
)

fun VendingMachineProductListResponse.toDomain(): List<ProductSummary> = products.map { it.toDomain() }

fun ProductDto.toDomain(): Product = Product(
    id = id,
    name = name,
    description = description,
    price = price,
    imageUrls = imageUrls,
    storeId = storeId,
    itemsInStock = itemsInStock,
    itemsSold = itemsSold
)
