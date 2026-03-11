package com.boneclaw.core.network.dto

import com.boneclaw.core.domain.model.DispenseItem
import com.boneclaw.core.domain.model.PickupResponse
import kotlinx.serialization.Serializable

@Serializable
data class PickupRequestDto(
    val pickupCode: String
)

@Serializable
data class PickupResponseDto(
    val success: Boolean,
    val orderId: Long? = null,
    val message: String,
    val items: List<DispenseItemDto>? = null,
    val error: String? = null
)

@Serializable
data class DispenseItemDto(
    val productId: Long,
    val productName: String,
    val imageUrl: String,
    val vendingMachines: List<VendingMachineDispenseDto>
)

@Serializable
data class VendingMachineDispenseDto(
    val vendingMachineId: Long,
    val tracks: List<TrackDispenseDto>
)

@Serializable
data class TrackDispenseDto(
    val trackNumber: Int,
    val quantity: Int
)

fun PickupResponseDto.toDomain(): PickupResponse = PickupResponse(
    success = success,
    orderId = orderId,
    message = message,
    items = items?.map { it.toDomain() },
    error = error
)

fun DispenseItemDto.toDomain(): DispenseItem = DispenseItem(
    productId = productId,
    productName = productName,
    imageUrl = imageUrl,
    totalQuantity = vendingMachines.flatMap { it.tracks }.sumOf { it.quantity }
)
