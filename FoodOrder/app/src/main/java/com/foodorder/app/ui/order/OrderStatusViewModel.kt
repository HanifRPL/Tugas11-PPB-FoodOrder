package com.foodorder.app.ui.order

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foodorder.app.data.local.entity.Order
import com.foodorder.app.data.repository.OrderRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class OrderStatusViewModel(
    savedStateHandle: SavedStateHandle,
    orderRepository: OrderRepository
) : ViewModel() {
    private val orderId: Long = checkNotNull(savedStateHandle.get<Long>("orderId"))

    val order: StateFlow<Order?> = orderRepository.observeOrder(orderId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
