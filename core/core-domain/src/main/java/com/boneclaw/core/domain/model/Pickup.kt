package com.boneclaw.core.domain.model

data class PickupResponse(
    val success: Boolean,
    val orderId: Long?,
    val message: String,
    val items: List<DispenseItem>?,
    val error: String?
)

data class DispenseItem(
    val productId: Long,
    val productName: String,
    val imageUrl: String,
    val totalQuantity: Int
)
