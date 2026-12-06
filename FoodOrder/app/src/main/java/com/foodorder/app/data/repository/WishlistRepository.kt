package com.foodorder.app.data.repository

import com.foodorder.app.data.local.dao.WishlistDao
import com.foodorder.app.data.local.entity.Wishlist
import com.foodorder.app.data.local.entity.WishlistWithFood
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WishlistRepository(private val dao: WishlistDao) {

    fun observeWishlist(): Flow<List<WishlistWithFood>> = dao.observeWishlist()

    fun observeIds(): Flow<Set<Long>> = dao.observeIds().map { it.toSet() }

    /** Returns true when the food was added, false when it was removed. */
    suspend fun toggle(foodId: Long): Boolean =
        if (dao.count(foodId) > 0) {
            dao.deleteByFoodId(foodId)
            false
        } else {
            dao.insert(Wishlist(foodId = foodId))
            true
        }
}
