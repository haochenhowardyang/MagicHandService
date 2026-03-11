package com.boneclaw.feature.products.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boneclaw.core.common.result.AppException
import com.boneclaw.core.common.result.toUserMessage
import com.boneclaw.core.common.store.StoreManager
import com.boneclaw.core.domain.model.MenuCategory
import com.boneclaw.core.domain.model.ProductSummary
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

data class ProductListUiState(
    val categories: List<MenuCategory> = emptyList(),
    val products: List<ProductSummary> = emptyList(),
    val allProducts: List<ProductSummary> = emptyList(),
    val selectedCategory: MenuCategory? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed class ProductListEvent {
    data class NavigateToDetail(val productId: Long) : ProductListEvent()
    data class ShowAddedToCart(val productName: String) : ProductListEvent()
    data class ShowError(val message: String) : ProductListEvent()
}

sealed class ProductListAction {
    data class SelectCategory(val category: MenuCategory?) : ProductListAction()
    data class ViewProduct(val productId: Long) : ProductListAction()
    data class AddToCart(val product: ProductSummary) : ProductListAction()
    data object Retry : ProductListAction()
}

@HiltViewModel
class ProductListViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val addToCartUseCase: AddToCartUseCase,
    private val storeManager: StoreManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductListUiState())
    val uiState: StateFlow<ProductListUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<ProductListEvent>()
    val events: SharedFlow<ProductListEvent> = _events.asSharedFlow()

    private var storeId: Long = 0L
    private var isInitialized = false

    fun setStoreId(storeId: Long) {
        if (!isInitialized || this.storeId != storeId) {
            this.storeId = storeId
            storeManager.setStoreId(storeId)
            isInitialized = true
            loadMenu()
        }
    }

    fun onAction(action: ProductListAction) {
        when (action) {
            is ProductListAction.SelectCategory -> selectCategory(action.category)
            is ProductListAction.ViewProduct -> viewProduct(action.productId)
            is ProductListAction.AddToCart -> addToCart(action.product)
            ProductListAction.Retry -> retry()
        }
    }

    private fun loadMenu() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val menu = productRepository.getStoreMenu(storeId)
                _uiState.update {
                    it.copy(
                        categories = menu.categories,
                        products = menu.allProducts,
                        allProducts = menu.allProducts,
                        isLoading = false
                    )
                }
            } catch (e: AppException) {
                _uiState.update { it.copy(isLoading = false, error = e.toUserMessage()) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    private fun selectCategory(category: MenuCategory?) {
        _uiState.update { state ->
            val filteredProducts = if (category == null) {
                state.allProducts
            } else {
                state.allProducts.filter { it.id in category.productIds }
            }
            state.copy(selectedCategory = category, products = filteredProducts)
        }
    }

    private fun viewProduct(productId: Long) {
        viewModelScope.launch {
            _events.emit(ProductListEvent.NavigateToDetail(productId))
        }
    }

    private fun addToCart(product: ProductSummary) {
        viewModelScope.launch {
            try {
                addToCartUseCase(product)
                _events.emit(ProductListEvent.ShowAddedToCart(product.name))
            } catch (e: Exception) {
                _events.emit(ProductListEvent.ShowError(e.message ?: "Failed to add to cart"))
            }
        }
    }

    private fun retry() {
        _uiState.update { it.copy(error = null) }
        loadMenu()
    }
}
