package com.foodorder.app.ui.common

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.createSavedStateHandle
import com.foodorder.app.AppContainer
import com.foodorder.app.FoodOrderApp
import com.foodorder.app.ui.auth.AuthViewModel
import com.foodorder.app.ui.cart.CartViewModel
import com.foodorder.app.ui.checkout.CheckoutViewModel
import com.foodorder.app.ui.detail.FoodDetailViewModel
import com.foodorder.app.ui.home.HomeViewModel
import com.foodorder.app.ui.order.OrderStatusViewModel
import com.foodorder.app.ui.profile.ProfileViewModel
import com.foodorder.app.ui.search.SearchViewModel
import com.foodorder.app.ui.wishlist.WishlistViewModel

private fun CreationExtras.container(): AppContainer =
    (this[APPLICATION_KEY] as FoodOrderApp).container

/** Creates every ViewModel with its dependencies (manual DI, no Hilt needed). */
object AppViewModelProvider {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer { MainViewModel(container().cartRepository) }
        initializer { AuthViewModel(container().userRepository, container().session) }
        initializer {
            val c = container()
            HomeViewModel(c.foodRepository, c.cartRepository, c.wishlistRepository, c.userRepository, c.session)
        }
        initializer {
            val c = container()
            SearchViewModel(c.foodRepository, c.cartRepository, c.wishlistRepository)
        }
        initializer {
            val c = container()
            FoodDetailViewModel(createSavedStateHandle(), c.foodRepository, c.cartRepository, c.wishlistRepository)
        }
        initializer { CartViewModel(container().cartRepository) }
        initializer {
            val c = container()
            WishlistViewModel(c.cartRepository, c.wishlistRepository)
        }
        initializer {
            val c = container()
            CheckoutViewModel(c.cartRepository, c.addressRepository, c.orderRepository, c.session)
        }
        initializer { OrderStatusViewModel(createSavedStateHandle(), container().orderRepository) }
        initializer {
            val c = container()
            ProfileViewModel(c.userRepository, c.orderRepository, c.session)
        }
    }
}
