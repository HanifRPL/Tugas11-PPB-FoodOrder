package com.foodorder.app.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "users", indices = [Index(value = ["email"], unique = true)])
data class User(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val password: String
)

@Entity(tableName = "foods")
data class Food(
    @PrimaryKey val id: Long,
    val name: String,
    val description: String,
    val price: Int,
    val image: String,
    val category: String,
    val rating: Double,
    val sold: Int = 0
)

@Entity(
    tableName = "cart",
    foreignKeys = [
        ForeignKey(
            entity = Food::class,
            parentColumns = ["id"],
            childColumns = ["foodId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["foodId"], unique = true)]
)
data class Cart(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val foodId: Long,
    val quantity: Int
)

@Entity(
    tableName = "wishlist",
    foreignKeys = [
        ForeignKey(
            entity = Food::class,
            parentColumns = ["id"],
            childColumns = ["foodId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["foodId"], unique = true)]
)
data class Wishlist(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val foodId: Long
)

@Entity(
    tableName = "addresses",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"], unique = true)]
)
data class Address(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val recipient: String,
    val phone: String,
    val address: String,
    val city: String,
    val postalCode: String
)

@Entity(
    tableName = "orders",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"])]
)
data class Order(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val totalPrice: Int,
    val shippingFee: Int,
    val paymentMethod: String,
    val shippingAddress: String,
    val itemsSummary: String,
    val status: String,
    val createdAt: Long
)

@Entity(
    tableName = "order_details",
    foreignKeys = [
        ForeignKey(
            entity = Order::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Food::class,
            parentColumns = ["id"],
            childColumns = ["foodId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["orderId"]), Index(value = ["foodId"])]
)
data class OrderDetail(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val foodId: Long,
    val quantity: Int,
    val price: Int
)

data class CartWithFood(
    @Embedded val cart: Cart,
    @Relation(parentColumn = "foodId", entityColumn = "id") val food: Food
)

data class WishlistWithFood(
    @Embedded val wishlist: Wishlist,
    @Relation(parentColumn = "foodId", entityColumn = "id") val food: Food
)
