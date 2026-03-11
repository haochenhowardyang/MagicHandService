package com.boneclaw.feature.orders.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boneclaw.core.database.dao.CartDao
import com.boneclaw.core.database.entity.toDomain
import com.boneclaw.core.domain.model.CartItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import javax.inject.Inject

data class CheckoutUiState(
    val items: List<CartItem> = emptyList(),
    val customerName: String = "",
    val customerPhone: String = "",
    val error: String? = null
) {
    val totalPrice: Double = items.sumOf { it.totalPrice }
    val formattedTotalPrice: String = NumberFormat.getCurrencyInstance(Locale.US).format(totalPrice)
    val canSubmit: Boolean = items.isNotEmpty()
}

sealed class CheckoutEvent {
    data class ShowError(val message: String) : CheckoutEvent()
}

@HiltViewModel
class CheckoutViewModel @Inject constructor(
    private val cartDao: CartDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(CheckoutUiState())
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<CheckoutEvent>()
    val events: SharedFlow<CheckoutEvent> = _events.asSharedFlow()

    init {
        loadCart()
    }

    private fun loadCart() {
        viewModelScope.launch {
            val items = cartDao.getCartItems().map { it.toDomain() }
            _uiState.update { it.copy(items = items) }
        }
    }

    fun updateCustomerName(name: String) {
        _uiState.update { it.copy(customerName = name) }
    }

    fun updateCustomerPhone(phone: String) {
        _uiState.update { it.copy(customerPhone = phone) }
    }
}
