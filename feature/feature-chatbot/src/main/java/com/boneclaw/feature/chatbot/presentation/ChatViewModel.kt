package com.boneclaw.feature.chatbot.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boneclaw.core.database.dao.CartDao
import com.boneclaw.core.database.entity.CartItemEntity
import com.boneclaw.core.database.entity.toDomain
import com.boneclaw.core.domain.model.ChatMessage
import com.boneclaw.core.domain.model.MessageSender
import com.boneclaw.core.domain.model.ProductSummary
import com.boneclaw.core.network.api.ChatStreamHandler
import com.boneclaw.core.network.dto.CartItemContextDto
import com.boneclaw.core.network.dto.ChatContextDto
import com.boneclaw.core.network.dto.ChatRequestDto
import com.boneclaw.core.network.dto.toDomain
import com.boneclaw.core.common.store.StoreManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isStreaming: Boolean = false,
    val inputText: String = "",
    val error: String? = null,
    val sessionId: String = UUID.randomUUID().toString(),
    val viewedProductIds: List<Long> = emptyList()
)

sealed class ChatEvent {
    data class NavigateToProduct(val productId: Long) : ChatEvent()
    data class ShowAddedToCart(val productName: String) : ChatEvent()
    data class ShowError(val message: String) : ChatEvent()
}

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatStreamHandler: ChatStreamHandler,
    private val cartDao: CartDao,
    private val storeManager: StoreManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<ChatEvent>()
    val events: SharedFlow<ChatEvent> = _events.asSharedFlow()

    private val storeId: Long
        get() = storeManager.getStoreId()

    fun updateInputText(text: String) {
        _uiState.update { it.copy(inputText = text) }
    }

    fun sendMessage() {
        val message = _uiState.value.inputText.trim()
        if (message.isBlank() || _uiState.value.isStreaming) return

        val userMessage = ChatMessage(
            id = UUID.randomUUID().toString(),
            content = message,
            sender = MessageSender.USER,
            timestamp = System.currentTimeMillis()
        )

        _uiState.update { state ->
            state.copy(
                messages = state.messages + userMessage,
                inputText = "",
                isStreaming = true,
                error = null
            )
        }

        viewModelScope.launch {
            val cart = cartDao.getCartItems()
            val request = ChatRequestDto(
                sessionId = _uiState.value.sessionId,
                message = message,
                storeId = storeId,
                context = ChatContextDto(
                    cartItems = cart.map { CartItemContextDto(it.productId, it.quantity) },
                    viewedProductIds = _uiState.value.viewedProductIds
                )
            )

            val aiMessageContent = StringBuilder()
            var recommendations: List<ProductSummary> = emptyList()
            val aiMessageId = UUID.randomUUID().toString()

            // Add initial AI message (streaming)
            _uiState.update { state ->
                state.copy(
                    messages = state.messages + ChatMessage(
                        id = aiMessageId,
                        content = "",
                        sender = MessageSender.AI,
                        timestamp = System.currentTimeMillis(),
                        isStreaming = true
                    )
                )
            }

            chatStreamHandler.streamChat(request)
                .catch { e ->
                    _uiState.update { state ->
                        state.copy(
                            isStreaming = false,
                            error = e.message,
                            messages = state.messages.filter { it.id != aiMessageId }
                        )
                    }
                    _events.emit(ChatEvent.ShowError(e.message ?: "Chat error"))
                }
                .collect { event ->
                    when (event.type) {
                        "text" -> {
                            event.content?.let { content ->
                                aiMessageContent.append(content)
                                updateStreamingMessage(aiMessageId, aiMessageContent.toString(), recommendations)
                            }
                        }
                        "products" -> {
                            recommendations = event.products?.map { it.toDomain() } ?: emptyList()
                            updateStreamingMessage(aiMessageId, aiMessageContent.toString(), recommendations)
                        }
                        "done" -> {
                            finalizeMessage(aiMessageId, aiMessageContent.toString(), recommendations)
                        }
                        "error" -> {
                            _uiState.update { state ->
                                state.copy(
                                    isStreaming = false,
                                    error = event.error,
                                    messages = state.messages.filter { it.id != aiMessageId }
                                )
                            }
                        }
                    }
                }
        }
    }

    private fun updateStreamingMessage(
        messageId: String,
        content: String,
        recommendations: List<ProductSummary>
    ) {
        _uiState.update { state ->
            state.copy(
                messages = state.messages.map { msg ->
                    if (msg.id == messageId) {
                        msg.copy(
                            content = content,
                            recommendations = recommendations
                        )
                    } else msg
                }
            )
        }
    }

    private fun finalizeMessage(
        messageId: String,
        content: String,
        recommendations: List<ProductSummary>
    ) {
        _uiState.update { state ->
            state.copy(
                isStreaming = false,
                messages = state.messages.map { msg ->
                    if (msg.id == messageId) {
                        msg.copy(
                            content = content,
                            recommendations = recommendations,
                            isStreaming = false
                        )
                    } else msg
                }
            )
        }
    }

    fun onProductClick(productId: Long) {
        _uiState.update { state ->
            state.copy(viewedProductIds = state.viewedProductIds + productId)
        }
        viewModelScope.launch {
            _events.emit(ChatEvent.NavigateToProduct(productId))
        }
    }

    fun addToCart(product: ProductSummary) {
        viewModelScope.launch {
            val existingItem = cartDao.getByProductId(product.id)
            val currentQuantity = existingItem?.quantity ?: 0
            val newQuantity = currentQuantity + 1

            if (newQuantity > product.availableQuantity) {
                val message = if (product.availableQuantity == 0) {
                    "${product.name} is out of stock"
                } else {
                    "Only ${product.availableQuantity} ${product.name} available"
                }
                _events.emit(ChatEvent.ShowError(message))
                return@launch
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
            _events.emit(ChatEvent.ShowAddedToCart(product.name))
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
