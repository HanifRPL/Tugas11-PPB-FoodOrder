package com.foodorder.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.foodorder.app.data.local.entity.Address
import com.foodorder.app.data.local.entity.Cart
import com.foodorder.app.data.local.entity.CartWithFood
import com.foodorder.app.data.local.entity.Food
import com.foodorder.app.data.local.entity.Order
import com.foodorder.app.data.local.entity.OrderDetail
import com.foodorder.app.data.local.entity.User
import com.foodorder.app.data.local.entity.Wishlist
import com.foodorder.app.data.local.entity.WishlistWithFood
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert
    suspend fun insert(user: User): Long

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): User?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<User?>

    @Query("UPDATE users SET password = :password WHERE email = :email")
    suspend fun updatePassword(email: String, password: String): Int
}

@Dao
interface FoodDao {
    @Query(
        "SELECT * FROM foods WHERE (:category = 'All' OR category = :category) " +
            "AND name LIKE '%' || :query || '%' ORDER BY id"
    )
    fun observeFoods(category: String, query: String): Flow<List<Food>>

    @Query("SELECT * FROM foods WHERE id = :id LIMIT 1")
    fun observeFood(id: Long): Flow<Food?>

    @Query("SELECT COUNT(*) FROM foods")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(foods: List<Food>)
}

@Dao
interface CartDao {
    @Transaction
    @Query("SELECT * FROM cart ORDER BY id")
    fun observeCart(): Flow<List<CartWithFood>>

    @Query("SELECT COALESCE(SUM(quantity), 0) FROM cart")
    fun observeCount(): Flow<Int>

    @Query("SELECT * FROM cart WHERE foodId = :foodId LIMIT 1")
    suspend fun getByFoodId(foodId: Long): Cart?

    @Insert
    suspend fun insert(item: Cart): Long

    @Query("UPDATE cart SET quantity = :quantity WHERE foodId = :foodId")
    suspend fun updateQuantity(foodId: Long, quantity: Int)

    @Query("DELETE FROM cart WHERE foodId = :foodId")
    suspend fun deleteByFoodId(foodId: Long)

    @Query("DELETE FROM cart")
    suspend fun clear()
}

@Dao
interface WishlistDao {
    @Transaction
    @Query("SELECT * FROM wishlist ORDER BY id DESC")
    fun observeWishlist(): Flow<List<WishlistWithFood>>

    @Query("SELECT foodId FROM wishlist")
    fun observeIds(): Flow<List<Long>>

    @Query("SELECT COUNT(*) FROM wishlist WHERE foodId = :foodId")
    suspend fun count(foodId: Long): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(item: Wishlist): Long

    @Query("DELETE FROM wishlist WHERE foodId = :foodId")
    suspend fun deleteByFoodId(foodId: Long)
}

@Dao
interface AddressDao {
    @Query("SELECT * FROM addresses WHERE userId = :userId LIMIT 1")
    suspend fun getByUser(userId: Long): Address?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(address: Address): Long
}

@Dao
interface OrderDao {
    @Insert
    suspend fun insertOrder(order: Order): Long

    @Insert
    suspend fun insertDetails(details: List<OrderDetail>)

    @Query("SELECT * FROM orders WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeByUser(userId: Long): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<Order?>

    @Query("SELECT * FROM order_details WHERE orderId = :orderId")
    suspend fun getDetails(orderId: Long): List<OrderDetail>
}
