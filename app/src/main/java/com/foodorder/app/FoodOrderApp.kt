package com.foodorder.app

import android.app.Application
import android.content.Context
import com.foodorder.app.data.local.AppDatabase
import com.foodorder.app.data.repository.AddressRepository
import com.foodorder.app.data.repository.CartRepository
import com.foodorder.app.data.repository.FoodRepository
import com.foodorder.app.data.repository.OrderRepository
import com.foodorder.app.data.repository.UserRepository
import com.foodorder.app.data.repository.WishlistRepository
import com.foodorder.app.data.session.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
    private val database = AppDatabase.get(context)

    val session = SessionManager(context)
    val userRepository = UserRepository(database.userDao())
    val foodRepository = FoodRepository(database.foodDao())
    val cartRepository = CartRepository(database.cartDao())
    val wishlistRepository = WishlistRepository(database.wishlistDao())
    val addressRepository = AddressRepository(database.addressDao())
    val orderRepository = OrderRepository(database)

    init {
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch { foodRepository.seedIfEmpty() }
    }
}

class FoodOrderApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
