package com.boneclaw.core.common.store

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StoreManager @Inject constructor() {
    private val _currentStoreId = MutableStateFlow<Long?>(null)
    val currentStoreId: StateFlow<Long?> = _currentStoreId.asStateFlow()

    fun setStoreId(storeId: Long) {
        _currentStoreId.value = storeId
    }

    fun getStoreId(): Long {
        return _currentStoreId.value ?: throw IllegalStateException("Store ID not set")
    }

    fun hasStoreId(): Boolean {
        return _currentStoreId.value != null
    }

    fun clearStoreId() {
        _currentStoreId.value = null
    }
}
