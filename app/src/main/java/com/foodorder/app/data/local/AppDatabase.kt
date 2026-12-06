package com.foodorder.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.foodorder.app.data.local.dao.AddressDao
import com.foodorder.app.data.local.dao.CartDao
import com.foodorder.app.data.local.dao.FoodDao
import com.foodorder.app.data.local.dao.OrderDao
import com.foodorder.app.data.local.dao.UserDao
import com.foodorder.app.data.local.dao.WishlistDao
import com.foodorder.app.data.local.entity.Address
import com.foodorder.app.data.local.entity.Cart
import com.foodorder.app.data.local.entity.Food
import com.foodorder.app.data.local.entity.Order
import com.foodorder.app.data.local.entity.OrderDetail
import com.foodorder.app.data.local.entity.User
import com.foodorder.app.data.local.entity.Wishlist

@Database(
    entities = [User::class, Food::class, Cart::class, Wishlist::class, Address::class, Order::class, OrderDetail::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun foodDao(): FoodDao
    abstract fun cartDao(): CartDao
    abstract fun wishlistDao(): WishlistDao
    abstract fun addressDao(): AddressDao
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "foodorder.db"
            ).build().also { INSTANCE = it }
        }
    }
}
