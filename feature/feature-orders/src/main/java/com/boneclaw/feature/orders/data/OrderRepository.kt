package com.boneclaw.feature.orders.data

import com.boneclaw.core.domain.model.VendingMachineOrder
import com.boneclaw.core.domain.model.VendingMachineOrderRequest
import com.boneclaw.core.network.api.BoneClawApiService
import com.boneclaw.core.network.dto.toDomain
import com.boneclaw.core.network.dto.toDto
import javax.inject.Inject
import javax.inject.Singleton

interface OrderRepository {
    suspend fun createOrder(request: VendingMachineOrderRequest): VendingMachineOrder
}

@Singleton
class OrderRepositoryImpl @Inject constructor(
    private val apiService: BoneClawApiService
) : OrderRepository {

    override suspend fun createOrder(request: VendingMachineOrderRequest): VendingMachineOrder {
        return apiService.createVendingMachineOrder(
            storeId = request.storeId,
            request = request.toDto()
        ).toDomain()
    }
}
