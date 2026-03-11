package com.boneclaw.feature.orders.data

import com.boneclaw.core.domain.model.PickupResponse
import com.boneclaw.core.network.api.BoneClawApiService
import com.boneclaw.core.network.dto.PickupRequestDto
import com.boneclaw.core.network.dto.toDomain
import javax.inject.Inject
import javax.inject.Singleton

interface PickupRepository {
    suspend fun verifyPickupCode(code: String): PickupResponse
}

@Singleton
class PickupRepositoryImpl @Inject constructor(
    private val apiService: BoneClawApiService
) : PickupRepository {

    override suspend fun verifyPickupCode(code: String): PickupResponse {
        return apiService.verifyPickupCode(PickupRequestDto(pickupCode = code)).toDomain()
    }
}
