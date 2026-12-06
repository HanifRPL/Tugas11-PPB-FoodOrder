package com.foodorder.app.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.foodorder.app.data.local.entity.Food
import com.foodorder.app.data.repository.CartRepository
import com.foodorder.app.data.repository.FoodRepository
import com.foodorder.app.data.repository.WishlistRepository
import com.foodorder.app.domain.Pricing
import com.foodorder.app.ui.common.BaseViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FoodDetailUiState(
    val food: Food? = null,
    val quantity: Int = 1,
    val isWishlisted: Boolean = false
) {
    val totalPrice: Int get() = Pricing.lineTotal(food?.price ?: 0, quantity)
}

class FoodDetailViewModel(
    savedStateHandle: SavedStateHandle,
    foodRepository: FoodRepository,
    private val cartRepository: CartRepository,
    private val wishlistRepository: WishlistRepository
) : BaseViewModel() {

    private val foodId: Long = checkNotNull(savedStateHandle.get<Long>("foodId"))
    private val quantity = MutableStateFlow(1)

    val uiState: StateFlow<FoodDetailUiState> = combine(
        foodRepository.observeFood(foodId),
        quantity,
        wishlistRepository.observeIds()
    ) { food, qty, ids ->
        FoodDetailUiState(food = food, quantity = qty, isWishlisted = foodId in ids)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FoodDetailUiState())

    fun increase() = quantity.update { (it + 1).coerceAtMost(Pricing.MAX_QUANTITY) }

    fun decrease() = quantity.update { (it - 1).coerceAtLeast(1) }

    fun toggleWishlist() {
        viewModelScope.launch { wishlistRepository.toggle(foodId) }
    }

    fun addToCart() {
        val food = uiState.value.food ?: return
        viewModelScope.launch {
            cartRepository.addToCart(foodId, quantity.value)
            showMessage("${quantity.value}x ${food.name} added to cart")
            quantity.value = 1
        }
    }
}
