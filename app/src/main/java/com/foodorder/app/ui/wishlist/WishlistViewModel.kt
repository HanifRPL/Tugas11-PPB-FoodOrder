package com.foodorder.app.ui.wishlist

import androidx.lifecycle.viewModelScope
import com.foodorder.app.data.local.entity.Food
import com.foodorder.app.data.repository.CartRepository
import com.foodorder.app.data.repository.WishlistRepository
import com.foodorder.app.ui.common.FoodActionsViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class WishlistUiState(
    val foods: List<Food> = emptyList(),
    val isLoading: Boolean = true
)

class WishlistViewModel(
    cartRepository: CartRepository,
    wishlistRepository: WishlistRepository
) : FoodActionsViewModel(cartRepository, wishlistRepository) {

    val uiState: StateFlow<WishlistUiState> = wishlistRepository.observeWishlist()
        .map { list -> WishlistUiState(foods = list.map { it.food }, isLoading = false) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WishlistUiState())
}
