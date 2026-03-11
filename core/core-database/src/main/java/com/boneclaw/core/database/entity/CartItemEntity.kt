package com.boneclaw.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.boneclaw.core.domain.model.CartItem

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val id: String,
    val productId: Long,
    val productName: String,
    val productPrice: Double,
    val productImageUrl: String?,
    val quantity: Int,
    val addedAt: Long
)

fun CartItemEntity.toDomain(): CartItem = CartItem(
    id = id,
    productId = productId,
    productName = productName,
    productPrice = productPrice,
    productImageUrl = productImageUrl,
    quantity = quantity
)

fun CartItem.toEntity(addedAt: Long = System.currentTimeMillis()): CartItemEntity = CartItemEntity(
    id = id,
    productId = productId,
    productName = productName,
    productPrice = productPrice,
    productImageUrl = productImageUrl,
    quantity = quantity,
    addedAt = addedAt
)
