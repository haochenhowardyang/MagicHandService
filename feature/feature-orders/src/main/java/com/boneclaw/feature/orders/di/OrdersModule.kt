package com.boneclaw.feature.orders.di

import com.boneclaw.feature.orders.data.OrderRepository
import com.boneclaw.feature.orders.data.OrderRepositoryImpl
import com.boneclaw.feature.orders.data.PickupRepository
import com.boneclaw.feature.orders.data.PickupRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class OrdersModule {

    @Binds
    @Singleton
    abstract fun bindOrderRepository(
        impl: OrderRepositoryImpl
    ): OrderRepository

    @Binds
    @Singleton
    abstract fun bindPickupRepository(
        impl: PickupRepositoryImpl
    ): PickupRepository
}
