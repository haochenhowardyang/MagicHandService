package com.boneclaw.core.network.api

import com.boneclaw.core.network.dto.CategoryListResponse
import com.boneclaw.core.network.dto.MenuResponse
import com.boneclaw.core.network.dto.PickupRequestDto
import com.boneclaw.core.network.dto.PickupResponseDto
import com.boneclaw.core.network.dto.VendingMachineOrderRequestDto
import com.boneclaw.core.network.dto.VendingMachineOrderResponseDto
import com.boneclaw.core.network.dto.ProductDto
import com.boneclaw.core.network.dto.ProductListResponse
import com.boneclaw.core.network.dto.VendingMachineProductListResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface BoneClawApiService {

    // ===== Categories =====

    @GET("categories")
    suspend fun getCategoriesByStore(
        @Query("storeId") storeId: Long
    ): CategoryListResponse

    @GET("category/{categoryId}/product")
    suspend fun getProductsByCategory(
        @Path("categoryId") categoryId: Long,
        @Query("onlyShowAvailable") onlyShowAvailable: Boolean = false
    ): ProductListResponse

    // ===== Menu =====

    @GET("store/{storeId}/menu")
    suspend fun getStoreMenu(
        @Path("storeId") storeId: Long
    ): MenuResponse

    // ===== Products =====

    @GET("product/store/{storeId}")
    suspend fun getAllProductsByStore(
        @Path("storeId") storeId: Long
    ): ProductListResponse

    @GET("product/vendingmachine/store/{storeId}")
    suspend fun getVendingMachineProducts(
        @Path("storeId") storeId: Long
    ): VendingMachineProductListResponse

    @GET("product/{productId}")
    suspend fun getProductById(
        @Path("productId") productId: Long
    ): ProductDto

    // ===== Orders =====

    @POST("store/{storeId}/order")
    suspend fun createVendingMachineOrder(
        @Path("storeId") storeId: Long,
        @Body request: VendingMachineOrderRequestDto
    ): VendingMachineOrderResponseDto

    // ===== Pickup =====

    @POST("pickup")
    suspend fun verifyPickupCode(
        @Body request: PickupRequestDto
    ): PickupResponseDto
}
