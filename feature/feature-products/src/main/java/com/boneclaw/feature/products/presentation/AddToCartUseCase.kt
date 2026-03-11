package com.boneclaw.feature.products.presentation

import com.boneclaw.core.database.dao.CartDao
import com.boneclaw.core.database.entity.CartItemEntity
import com.boneclaw.core.domain.model.Product
import com.boneclaw.core.domain.model.ProductSummary
import java.util.UUID
import javax.inject.Inject

class OutOfStockException(message: String) : Exception(message)

class AddToCartUseCase @Inject constructor(
    private val cartDao: CartDao
) {
    suspend operator fun invoke(product: ProductSummary) {
        val existingItem = cartDao.getByProductId(product.id)
        val currentQuantity = existingItem?.quantity ?: 0
        val newQuantity = currentQuantity + 1

        if (newQuantity > product.availableQuantity) {
            throw OutOfStockException(
                if (product.availableQuantity == 0) {
                    "${product.name} is out of stock"
                } else {
                    "Only ${product.availableQuantity} ${product.name} available"
                }
            )
        }

        if (existingItem != null) {
            cartDao.updateQuantity(existingItem.id, newQuantity)
        } else {
            val newItem = CartItemEntity(
                id = UUID.randomUUID().toString(),
                productId = product.id,
                productName = product.name,
                productPrice = product.price,
                productImageUrl = product.imageUrl,
                quantity = 1,
                addedAt = System.currentTimeMillis()
            )
            cartDao.upsert(newItem)
        }
    }

    suspend operator fun invoke(product: Product) {
        val existingItem = cartDao.getByProductId(product.id)
        val currentQuantity = existingItem?.quantity ?: 0
        val newQuantity = currentQuantity + 1

        if (newQuantity > product.itemsInStock) {
            throw OutOfStockException(
                if (product.itemsInStock == 0) {
                    "${product.name} is out of stock"
                } else {
                    "Only ${product.itemsInStock} ${product.name} available"
                }
            )
        }

        if (existingItem != null) {
            cartDao.updateQuantity(existingItem.id, newQuantity)
        } else {
            val newItem = CartItemEntity(
                id = UUID.randomUUID().toString(),
                productId = product.id,
                productName = product.name,
                productPrice = product.price,
                productImageUrl = product.primaryImageUrl,
                quantity = 1,
                addedAt = System.currentTimeMillis()
            )
            cartDao.upsert(newItem)
        }
    }
}
