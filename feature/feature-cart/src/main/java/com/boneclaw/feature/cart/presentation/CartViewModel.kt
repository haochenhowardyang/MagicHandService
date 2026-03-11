package com.boneclaw.feature.cart.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boneclaw.core.database.dao.CartDao
import com.boneclaw.core.database.entity.toDomain
import com.boneclaw.core.domain.model.CartItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import javax.inject.Inject

data class CartUiState(
    val items: List<CartItem> = emptyList(),
    val isLoading: Boolean = false
) {
    val isEmpty: Boolean = items.isEmpty()

    val totalItems: Int = items.sumOf { it.quantity }

    val totalPrice: Double = items.sumOf { it.totalPrice }

    val formattedTotalPrice: String = NumberFormat.getCurrencyInstance(Locale.US).format(totalPrice)
}

sealed class CartEvent {
    data object NavigateToCheckout : CartEvent()
    data class ShowError(val message: String) : CartEvent()
}

@HiltViewModel
class CartViewModel @Inject constructor(
    private val cartDao: CartDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<CartEvent>()
    val events: SharedFlow<CartEvent> = _events.asSharedFlow()

    val cartItemCount: StateFlow<Int> = cartDao.observeTotalQuantity()
        .map { it ?: 0 }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    init {
        observeCart()
    }

    private fun observeCart() {
        viewModelScope.launch {
            cartDao.observeCartItems().collect { entities ->
                _uiState.update { state ->
                    state.copy(
                        items = entities.map { it.toDomain() },
                        isLoading = false
                    )
                }
            }
        }
    }

    fun updateQuantity(itemId: String, newQuantity: Int) {
        viewModelScope.launch {
            if (newQuantity <= 0) {
                cartDao.delete(itemId)
            } else {
                cartDao.updateQuantity(itemId, newQuantity)
            }
        }
    }

    fun removeItem(itemId: String) {
        viewModelScope.launch {
            cartDao.delete(itemId)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            cartDao.clearAll()
        }
    }

    fun proceedToCheckout() {
        viewModelScope.launch {
            if (_uiState.value.isEmpty) {
                _events.emit(CartEvent.ShowError("Cart is empty"))
            } else {
                _events.emit(CartEvent.NavigateToCheckout)
            }
        }
    }
}
