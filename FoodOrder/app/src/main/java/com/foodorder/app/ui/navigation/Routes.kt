package com.foodorder.app.ui.navigation

import android.net.Uri

object Routes {
    // Authentication
    const val WELCOME = "welcome"
    const val REGISTER = "register"
    const val LOGIN = "login"
    const val FORGOT_PASSWORD = "forgot_password"
    const val AUTH_SUCCESS = "auth_success/{message}/{goHome}"

    // Bottom navigation
    const val HOME = "home"
    const val SEARCH = "search"
    const val WISHLIST = "wishlist"
    const val CART = "cart"
    const val PROFILE = "profile"

    // Other
    const val DETAIL = "detail/{foodId}"
    const val CHECKOUT = "checkout"
    const val ORDER_SUCCESS = "order_success/{orderId}"
    const val ORDER_FAILED = "order_failed/{reason}"

    fun authSuccess(message: String, goHome: Boolean) = "auth_success/${Uri.encode(message)}/$goHome"
    fun detail(foodId: Long) = "detail/$foodId"
    fun orderSuccess(orderId: Long) = "order_success/$orderId"
    fun orderFailed(reason: String) = "order_failed/${Uri.encode(reason)}"
}
