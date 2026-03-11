package com.boneclaw.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class ChatRequestDto(
    val sessionId: String,
    val message: String,
    val storeId: Long,
    val context: ChatContextDto? = null
)

@Serializable
data class ChatContextDto(
    val cartItems: List<CartItemContextDto>,
    val viewedProductIds: List<Long>
)

@Serializable
data class CartItemContextDto(
    val productId: Long,
    val quantity: Int
)

@Serializable
data class ChatStreamEventDto(
    val type: String,
    val content: String? = null,
    val products: List<ProductSummaryDto>? = null,
    val error: String? = null
)
