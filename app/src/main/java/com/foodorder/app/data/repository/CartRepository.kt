package com.foodorder.app.data.repository

import com.foodorder.app.data.local.dao.CartDao
import com.foodorder.app.data.local.entity.Cart
import com.foodorder.app.data.local.entity.CartWithFood
import com.foodorder.app.domain.Pricing
import kotlinx.coroutines.flow.Flow

class CartRepository(private val dao: CartDao) {

    fun observeCart(): Flow<List<CartWithFood>> = dao.observeCart()

    fun observeCount(): Flow<Int> = dao.observeCount()

    suspend fun addToCart(foodId: Long, quantity: Int) {
        val existing = dao.getByFoodId(foodId)
        if (existing == null) {
            dao.insert(Cart(foodId = foodId, quantity = quantity.coerceIn(1, Pricing.MAX_QUANTITY)))
        } else {
            dao.updateQuantity(foodId, (existing.quantity + quantity).coerceIn(1, Pricing.MAX_QUANTITY))
        }
    }

    suspend fun setQuantity(foodId: Long, quantity: Int) {
        if (quantity < 1) dao.deleteByFoodId(foodId)
        else dao.updateQuantity(foodId, quantity.coerceAtMost(Pricing.MAX_QUANTITY))
    }

    suspend fun remove(foodId: Long) = dao.deleteByFoodId(foodId)
}
