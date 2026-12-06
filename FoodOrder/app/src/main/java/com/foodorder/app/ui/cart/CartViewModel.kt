package com.foodorder.app.ui.cart

import androidx.lifecycle.viewModelScope
import com.foodorder.app.data.local.entity.CartWithFood
import com.foodorder.app.data.repository.CartRepository
import com.foodorder.app.domain.Pricing
import com.foodorder.app.ui.common.BaseViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CartUiState(
    val items: List<CartWithFood> = emptyList(),
    val subtotal: Int = 0,
    val shippingFee: Int = 0,
    val total: Int = 0,
    val isLoading: Boolean = true
)

class CartViewModel(private val cartRepository: CartRepository) : BaseViewModel() {

    val uiState: StateFlow<CartUiState> = cartRepository.observeCart()
        .map { items ->
            val subtotal = Pricing.subtotal(items)
            CartUiState(
                items = items,
                subtotal = subtotal,
                shippingFee = Pricing.shippingFee(subtotal),
                total = Pricing.total(subtotal),
                isLoading = false
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CartUiState())

    fun increase(item: CartWithFood) = setQuantity(item, item.cart.quantity + 1)

    fun decrease(item: CartWithFood) = setQuantity(item, item.cart.quantity - 1)

    private fun setQuantity(item: CartWithFood, quantity: Int) {
        viewModelScope.launch { cartRepository.setQuantity(item.food.id, quantity.coerceAtLeast(1)) }
    }

    fun remove(item: CartWithFood) {
        viewModelScope.launch {
            cartRepository.remove(item.food.id)
            showMessage("${item.food.name} removed from cart")
        }
    }
}
