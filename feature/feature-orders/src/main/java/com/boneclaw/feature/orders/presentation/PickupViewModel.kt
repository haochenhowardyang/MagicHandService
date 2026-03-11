package com.boneclaw.feature.orders.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boneclaw.core.domain.model.PickupResponse
import com.boneclaw.feature.orders.data.PickupRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PickupUiState(
    val pickupCode: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val pickupResult: PickupResponse? = null,
    val isSuccess: Boolean = false
)

@HiltViewModel
class PickupViewModel @Inject constructor(
    private val pickupRepository: PickupRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PickupUiState())
    val uiState: StateFlow<PickupUiState> = _uiState.asStateFlow()

    fun updatePickupCode(code: String) {
        val sanitized = code.uppercase().filter { it.isLetterOrDigit() }.take(6)
        _uiState.update { it.copy(pickupCode = sanitized, error = null) }
    }

    fun submitPickupCode() {
        val code = _uiState.value.pickupCode

        if (code.length != 6) {
            _uiState.update { it.copy(error = "Pickup code must be 6 characters") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                val response = pickupRepository.verifyPickupCode(code)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        pickupResult = response,
                        isSuccess = response.success,
                        error = if (!response.success) (response.error ?: response.message) else null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to verify pickup code"
                    )
                }
            }
        }
    }

    fun reset() {
        _uiState.value = PickupUiState()
    }
}
