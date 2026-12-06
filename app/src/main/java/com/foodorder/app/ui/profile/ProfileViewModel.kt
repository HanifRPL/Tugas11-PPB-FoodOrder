package com.foodorder.app.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foodorder.app.data.local.entity.Order
import com.foodorder.app.data.local.entity.User
import com.foodorder.app.data.repository.OrderRepository
import com.foodorder.app.data.repository.UserRepository
import com.foodorder.app.data.session.SessionManager
import com.foodorder.app.domain.ThemeMode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModel(
    userRepository: UserRepository,
    orderRepository: OrderRepository,
    private val session: SessionManager
) : ViewModel() {

    val user: StateFlow<User?> = session.userId
        .flatMapLatest { userRepository.observeUser(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val orders: StateFlow<List<Order>> = session.userId
        .flatMapLatest { orderRepository.observeOrders(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val themeMode: StateFlow<ThemeMode> = session.themeMode

    fun setThemeMode(mode: ThemeMode) = session.setThemeMode(mode)

    fun logout() = session.logout()
}
