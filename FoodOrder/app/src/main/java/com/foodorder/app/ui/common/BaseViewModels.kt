package com.foodorder.app.ui.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foodorder.app.data.local.entity.Food
import com.foodorder.app.data.repository.CartRepository
import com.foodorder.app.data.repository.WishlistRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/** Gives a ViewModel a one-shot stream of messages (shown as snackbars). */
abstract class BaseViewModel : ViewModel() {
    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages: Flow<String> = _messages.receiveAsFlow()

    protected fun showMessage(message: String) {
        _messages.trySend(message)
    }
}

/** Shared quick actions available on every screen that lists Food Cards. */
abstract class FoodActionsViewModel(
    private val cartRepository: CartRepository,
    private val wishlistRepository: WishlistRepository
) : BaseViewModel() {

    fun toggleWishlist(foodId: Long) {
        viewModelScope.launch {
            val added = wishlistRepository.toggle(foodId)
            showMessage(if (added) "Added to wishlist" else "Removed from wishlist")
        }
    }

    fun addToCart(food: Food) {
        viewModelScope.launch {
            cartRepository.addToCart(food.id, 1)
            showMessage("${food.name} added to cart")
        }
    }
}
