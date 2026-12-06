package com.foodorder.app.data.repository

import androidx.room.withTransaction
import com.foodorder.app.data.local.AppDatabase
import com.foodorder.app.data.local.entity.CartWithFood
import com.foodorder.app.data.local.entity.Order
import com.foodorder.app.data.local.entity.OrderDetail
import com.foodorder.app.domain.OrderStatus
import com.foodorder.app.domain.Pricing
import kotlinx.coroutines.flow.Flow

class OrderRepository(private val db: AppDatabase) {
    private val orderDao = db.orderDao()
    private val cartDao = db.cartDao()

    fun observeOrders(userId: Long): Flow<List<Order>> = orderDao.observeByUser(userId)

    fun observeOrder(id: Long): Flow<Order?> = orderDao.observeById(id)

    /** Saves the order and its details, then clears the cart, all in a single transaction. */
    suspend fun placeOrder(
        userId: Long,
        items: List<CartWithFood>,
        shippingFee: Int,
        paymentMethod: String,
        shippingAddress: String
    ): Long = db.withTransaction {
        val subtotal = Pricing.subtotal(items)
        val orderId = orderDao.insertOrder(
            Order(
                userId = userId,
                totalPrice = subtotal + shippingFee,
                shippingFee = shippingFee,
                paymentMethod = paymentMethod,
                shippingAddress = shippingAddress,
                itemsSummary = items.joinToString(", ") { "${it.cart.quantity}x ${it.food.name}" },
                status = OrderStatus.SUCCESS,
                createdAt = System.currentTimeMillis()
            )
        )
        orderDao.insertDetails(
            items.map {
                OrderDetail(orderId = orderId, foodId = it.food.id, quantity = it.cart.quantity, price = it.food.price)
            }
        )
        cartDao.clear()
        orderId
    }
}
