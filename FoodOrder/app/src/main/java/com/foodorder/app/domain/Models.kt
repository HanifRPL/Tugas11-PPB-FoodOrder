package com.foodorder.app.domain

import com.foodorder.app.data.local.entity.Address
import com.foodorder.app.data.local.entity.CartWithFood

enum class ThemeMode(val label: String) {
    LIGHT("Light Mode"),
    DARK("Dark Mode"),
    SYSTEM("System Default")
}

enum class PaymentMethod(val label: String, val description: String) {
    BANK_TRANSFER("Bank Transfer", "Pay via virtual account (simulation)"),
    E_WALLET("E-Wallet", "Pay with your e-wallet balance (simulation)"),
    COD("Cash on Delivery (COD)", "Pay in cash when the food arrives")
}

object FoodCategory {
    const val ALL = "All"
    val all = listOf(ALL, "Rice", "Noodles", "Chicken", "Drinks", "Snacks")
}

object OrderStatus {
    const val SUCCESS = "SUCCESS"
}

/** Central place for all price calculations. */
object Pricing {
    const val SHIPPING_FEE = 10_000
    const val COD_LIMIT = 300_000
    const val MAX_QUANTITY = 99

    fun subtotal(items: List<CartWithFood>): Int =
        items.sumOf { lineTotal(it.food.price, it.cart.quantity) }

    fun lineTotal(price: Int, quantity: Int): Int = price * quantity

    fun shippingFee(subtotal: Int): Int = if (subtotal > 0) SHIPPING_FEE else 0

    fun total(subtotal: Int): Int = subtotal + shippingFee(subtotal)
}

fun Address.toDisplayString(): String = "$recipient ($phone), $address, $city $postalCode"
