package com.boneclaw.feature.products.data

import com.boneclaw.core.domain.model.Category
import com.boneclaw.core.domain.model.Menu
import com.boneclaw.core.domain.model.MenuCategory
import com.boneclaw.core.domain.model.Product
import com.boneclaw.core.domain.model.ProductSummary
import com.boneclaw.core.network.api.BoneClawApiService
import com.boneclaw.core.network.dto.toDomain
import com.boneclaw.core.network.dto.MenuItemDto
import javax.inject.Inject
import javax.inject.Singleton

interface ProductRepository {
    suspend fun getStoreMenu(storeId: Long): Menu
    suspend fun getCategories(storeId: Long): List<Category>
    suspend fun getProductsByCategory(categoryId: Long): List<ProductSummary>
    suspend fun getAllProducts(storeId: Long): List<ProductSummary>
    suspend fun getVendingMachineProducts(storeId: Long): List<ProductSummary>
    suspend fun getProductById(productId: Long): Product
}

@Singleton
class ProductRepositoryImpl @Inject constructor(
    private val apiService: BoneClawApiService
) : ProductRepository {

    override suspend fun getStoreMenu(storeId: Long): Menu {
        val response = apiService.getStoreMenu(storeId)
        val allProducts = response.items.map { it.toDomain() }
        val categories = response.categories.map { cat ->
            MenuCategory(
                id = cat.id,
                name = cat.name,
                productIds = cat.items.map { it.id }
            )
        }
        return Menu(categories = categories, allProducts = allProducts)
    }

    override suspend fun getCategories(storeId: Long): List<Category> {
        return apiService.getCategoriesByStore(storeId).toDomain()
    }

    override suspend fun getProductsByCategory(categoryId: Long): List<ProductSummary> {
        return apiService.getProductsByCategory(categoryId, onlyShowAvailable = true).toDomain()
    }

    override suspend fun getAllProducts(storeId: Long): List<ProductSummary> {
        return apiService.getAllProductsByStore(storeId).toDomain()
    }

    override suspend fun getVendingMachineProducts(storeId: Long): List<ProductSummary> {
        return apiService.getVendingMachineProducts(storeId).toDomain()
    }

    override suspend fun getProductById(productId: Long): Product {
        return apiService.getProductById(productId).toDomain()
    }
}
