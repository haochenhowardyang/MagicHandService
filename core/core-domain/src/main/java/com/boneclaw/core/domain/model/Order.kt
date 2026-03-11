package com.boneclaw.core.domain.model

data class VendingMachineOrder(
    val success: Boolean,
    val orderId: Long,
    val message: String,
    val totalAmount: Double,
    val items: List<OrderDispensedItem>
)

data class OrderDispensedItem(
    val productId: Long,
    val productName: String,
    val quantity: Int,
    val unitPrice: Double,
    val subtotal: Double,
    val channelNumber: Int
)

data class VendingMachineOrderRequest(
    val storeId: Long,
    val items: List<OrderItemRequest>
)

data class OrderItemRequest(
    val productId: Long,
    val quantity: Int
)
