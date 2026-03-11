package com.boneclaw.core.network.dto

import com.boneclaw.core.domain.model.OrderDispensedItem
import com.boneclaw.core.domain.model.VendingMachineOrder
import com.boneclaw.core.domain.model.VendingMachineOrderRequest
import kotlinx.serialization.Serializable

@Serializable
data class VendingMachineOrderRequestDto(
    val items: List<OrderItemRequestDto>
)

@Serializable
data class OrderItemRequestDto(
    val productId: Long,
    val quantity: Int
)

@Serializable
data class VendingMachineOrderResponseDto(
    val success: Boolean,
    val orderId: Long,
    val message: String,
    val totalAmount: Double,
    val items: List<OrderDispensedItemDto>
)

@Serializable
data class OrderDispensedItemDto(
    val productId: Long,
    val productName: String,
    val quantity: Int,
    val unitPrice: Double,
    val subtotal: Double,
    val channelNumber: Int
)

fun VendingMachineOrderRequest.toDto(): VendingMachineOrderRequestDto = VendingMachineOrderRequestDto(
    items = items.map { OrderItemRequestDto(productId = it.productId, quantity = it.quantity) }
)

fun VendingMachineOrderResponseDto.toDomain(): VendingMachineOrder = VendingMachineOrder(
    success = success,
    orderId = orderId,
    message = message,
    totalAmount = totalAmount,
    items = items.map { it.toDomain() }
)

fun OrderDispensedItemDto.toDomain(): OrderDispensedItem = OrderDispensedItem(
    productId = productId,
    productName = productName,
    quantity = quantity,
    unitPrice = unitPrice,
    subtotal = subtotal,
    channelNumber = channelNumber
)
