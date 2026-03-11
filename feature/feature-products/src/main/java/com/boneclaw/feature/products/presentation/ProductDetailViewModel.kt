package com.boneclaw.feature.products.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boneclaw.core.common.result.AppException
import com.boneclaw.core.common.result.toUserMessage
import com.boneclaw.core.domain.model.Product
import com.boneclaw.feature.products.data.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProductDetailUiState(
    val product: Product? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedImageIndex: Int = 0
)

sealed class ProductDetailEvent {
    data object AddedToCart : ProductDetailEvent()
    data class ShowError(val message: String) : ProductDetailEvent()
}

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val productRepository: ProductRepository,
    private val addToCartUseCase: AddToCartUseCase
) : ViewModel() {

    private val productId: Long = checkNotNull(savedStateHandle["productId"])

    private val _uiState = MutableStateFlow(ProductDetailUiState())
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<ProductDetailEvent>()
    val events: SharedFlow<ProductDetailEvent> = _events.asSharedFlow()

    init {
        loadProduct()
    }

    fun loadProduct() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val product = productRepository.getProductById(productId)
                _uiState.update { it.copy(product = product, isLoading = false) }
            } catch (e: AppException) {
                _uiState.update { it.copy(isLoading = false, error = e.toUserMessage()) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun selectImage(index: Int) {
        _uiState.update { it.copy(selectedImageIndex = index) }
    }

    fun addToCart() {
        val product = _uiState.value.product ?: return
        viewModelScope.launch {
            try {
                addToCartUseCase(product)
                _events.emit(ProductDetailEvent.AddedToCart)
            } catch (e: Exception) {
                _events.emit(ProductDetailEvent.ShowError(e.message ?: "Failed to add to cart"))
            }
        }
    }
}
