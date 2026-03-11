package com.boneclaw.feature.orders.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boneclaw.core.common.result.AppException
import com.boneclaw.core.common.result.toUserMessage
import com.boneclaw.core.database.dao.CartDao
import com.boneclaw.core.database.entity.toDomain
import com.boneclaw.core.domain.model.CartItem
import com.boneclaw.core.domain.model.OrderItemRequest
import com.boneclaw.core.domain.model.VendingMachineOrderRequest
import com.boneclaw.core.common.store.StoreManager
import com.boneclaw.feature.orders.data.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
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

enum class PaymentStatus {
    PROCESSING_PAYMENT,
    CREATING_ORDER,
    SUCCESS,
    FAILED
}

data class PaymentProcessingUiState(
    val items: List<CartItem> = emptyList(),
    val status: PaymentStatus = PaymentStatus.PROCESSING_PAYMENT,
    val error: String? = null
) {
    val totalPrice: Double = items.sumOf { it.totalPrice }
    val formattedTotalPrice: String = NumberFormat.getCurrencyInstance(Locale.US).format(totalPrice)
}

sealed class PaymentEvent {
    data class PaymentSuccess(val orderId: Long) : PaymentEvent()
    data class PaymentFailed(val message: String) : PaymentEvent()
}

@HiltViewModel
class PaymentProcessingViewModel @Inject constructor(
    private val cartDao: CartDao,
    private val orderRepository: OrderRepository,
    private val storeManager: StoreManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(PaymentProcessingUiState())
    val uiState: StateFlow<PaymentProcessingUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<PaymentEvent>()
    val events: SharedFlow<PaymentEvent> = _events.asSharedFlow()

    private val storeId: Long
        get() = storeManager.getStoreId()

    private var hasStarted = false

    init {
        loadCartData()
    }

    private fun loadCartData() {
        viewModelScope.launch {
            val items = cartDao.getCartItems().map { it.toDomain() }
            _uiState.update { it.copy(items = items) }
        }
    }

    fun startPaymentProcess() {
        if (hasStarted) return
        hasStarted = true

        viewModelScope.launch {
            // Step 1: Simulate payment processing (2 seconds)
            _uiState.update { it.copy(status = PaymentStatus.PROCESSING_PAYMENT) }
            delay(2000)

            // Step 2: Create order via vending machine API
            _uiState.update { it.copy(status = PaymentStatus.CREATING_ORDER) }

            try {
                val state = _uiState.value
                val request = VendingMachineOrderRequest(
                    storeId = storeId,
                    items = state.items.map { cartItem ->
                        OrderItemRequest(
                            productId = cartItem.productId,
                            quantity = cartItem.quantity
                        )
                    }
                )

                val order = orderRepository.createOrder(request)

                if (order.success) {
                    // Clear cart after successful order
                    cartDao.clearAll()

                    _uiState.update { it.copy(status = PaymentStatus.SUCCESS) }
                    _events.emit(PaymentEvent.PaymentSuccess(order.orderId))
                } else {
                    _uiState.update { it.copy(status = PaymentStatus.FAILED, error = order.message) }
                    _events.emit(PaymentEvent.PaymentFailed(order.message))
                }
            } catch (e: AppException) {
                val message = e.toUserMessage()
                _uiState.update { it.copy(status = PaymentStatus.FAILED, error = message) }
                _events.emit(PaymentEvent.PaymentFailed(message))
            } catch (e: Exception) {
                val message = e.message ?: "Payment processing failed"
                _uiState.update { it.copy(status = PaymentStatus.FAILED, error = message) }
                _events.emit(PaymentEvent.PaymentFailed(message))
            }
        }
    }
}
