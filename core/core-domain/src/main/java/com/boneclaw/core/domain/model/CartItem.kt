package com.boneclaw.core.domain.model

data class CartItem(
    val id: String,
    val productId: Long,
    val productName: String,
    val productPrice: Double,
    val productImageUrl: String?,
    val quantity: Int
) {
    val totalPrice: Double
        get() = productPrice * quantity
}

data class Cart(
    val items: List<CartItem>
) {
    val totalItems: Int
        get() = items.sumOf { it.quantity }

    val totalPrice: Double
        get() = items.sumOf { it.totalPrice }

    val isEmpty: Boolean
        get() = items.isEmpty()
}
