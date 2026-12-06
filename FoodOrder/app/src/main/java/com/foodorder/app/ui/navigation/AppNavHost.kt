package com.foodorder.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.foodorder.app.ui.auth.AuthSuccessScreen
import com.foodorder.app.ui.auth.ForgotPasswordScreen
import com.foodorder.app.ui.auth.LoginScreen
import com.foodorder.app.ui.auth.RegisterScreen
import com.foodorder.app.ui.auth.WelcomeScreen
import com.foodorder.app.ui.cart.CartScreen
import com.foodorder.app.ui.checkout.CheckoutScreen
import com.foodorder.app.ui.detail.FoodDetailScreen
import com.foodorder.app.ui.home.HomeScreen
import com.foodorder.app.ui.order.OrderFailedScreen
import com.foodorder.app.ui.order.OrderSuccessScreen
import com.foodorder.app.ui.profile.ProfileScreen
import com.foodorder.app.ui.search.SearchScreen
import com.foodorder.app.ui.wishlist.WishlistScreen

/** Switches to a bottom-navigation tab while keeping Home at the bottom of the back stack. */
fun NavController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(Routes.HOME) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier
) {
    NavHost(navController = navController, startDestination = startDestination, modifier = modifier) {

        // ---------------- Authentication ----------------
        composable(Routes.WELCOME) {
            WelcomeScreen(
                onCreateAccount = { navController.navigate(Routes.REGISTER) },
                onSignIn = { navController.navigate(Routes.LOGIN) }
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                onBack = { navController.popBackStack() },
                onSignIn = {
                    navController.navigate(Routes.LOGIN) { popUpTo(Routes.REGISTER) { inclusive = true } }
                },
                onSuccess = { message, goHome ->
                    navController.navigate(Routes.authSuccess(message, goHome)) {
                        popUpTo(Routes.WELCOME) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.LOGIN) {
            LoginScreen(
                onBack = { navController.popBackStack() },
                onForgotPassword = { navController.navigate(Routes.FORGOT_PASSWORD) },
                onSignUp = {
                    navController.navigate(Routes.REGISTER) { popUpTo(Routes.LOGIN) { inclusive = true } }
                },
                onSuccess = { message, goHome ->
                    navController.navigate(Routes.authSuccess(message, goHome)) {
                        popUpTo(Routes.WELCOME) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                onBack = { navController.popBackStack() },
                onSuccess = { message, goHome ->
                    navController.navigate(Routes.authSuccess(message, goHome)) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = Routes.AUTH_SUCCESS,
            arguments = listOf(
                navArgument("message") { type = NavType.StringType },
                navArgument("goHome") { type = NavType.BoolType }
            )
        ) { entry ->
            val goHome = entry.arguments?.getBoolean("goHome") ?: true
            AuthSuccessScreen(
                message = entry.arguments?.getString("message").orEmpty(),
                goHome = goHome,
                onContinue = {
                    val target = if (goHome) Routes.HOME else Routes.LOGIN
                    navController.navigate(target) { popUpTo(Routes.AUTH_SUCCESS) { inclusive = true } }
                }
            )
        }

        // ---------------- Main tabs ----------------
        composable(Routes.HOME) {
            HomeScreen(
                onFoodClick = { navController.navigate(Routes.detail(it)) },
                onSearchClick = { navController.navigateToTab(Routes.SEARCH) }
            )
        }
        composable(Routes.SEARCH) {
            SearchScreen(onFoodClick = { navController.navigate(Routes.detail(it)) })
        }
        composable(Routes.WISHLIST) {
            WishlistScreen(
                onFoodClick = { navController.navigate(Routes.detail(it)) },
                onBrowse = { navController.navigateToTab(Routes.HOME) }
            )
        }
        composable(Routes.CART) {
            CartScreen(
                onFoodClick = { navController.navigate(Routes.detail(it)) },
                onCheckout = { navController.navigate(Routes.CHECKOUT) },
                onBrowse = { navController.navigateToTab(Routes.HOME) }
            )
        }
        composable(Routes.PROFILE) {
            ProfileScreen(
                onLogout = {
                    navController.navigate(Routes.WELCOME) { popUpTo(Routes.HOME) { inclusive = true } }
                }
            )
        }

        // ---------------- Detail & checkout flow ----------------
        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("foodId") { type = NavType.LongType })
        ) {
            FoodDetailScreen(
                onBack = { navController.popBackStack() },
                onGoToCart = { navController.navigateToTab(Routes.CART) }
            )
        }
        composable(Routes.CHECKOUT) {
            CheckoutScreen(
                onBack = { navController.popBackStack() },
                onOrderSuccess = { orderId ->
                    navController.navigate(Routes.orderSuccess(orderId)) { popUpTo(Routes.HOME) }
                },
                onOrderFailed = { reason -> navController.navigate(Routes.orderFailed(reason)) },
                onBrowse = { navController.navigateToTab(Routes.HOME) }
            )
        }
        composable(
            route = Routes.ORDER_SUCCESS,
            arguments = listOf(navArgument("orderId") { type = NavType.LongType })
        ) {
            OrderSuccessScreen(onBackToHome = { navController.popBackStack(Routes.HOME, inclusive = false) })
        }
        composable(
            route = Routes.ORDER_FAILED,
            arguments = listOf(navArgument("reason") { type = NavType.StringType })
        ) { entry ->
            OrderFailedScreen(
                reason = entry.arguments?.getString("reason").orEmpty(),
                onTryAgain = { navController.popBackStack() },
                onBackToHome = { navController.popBackStack(Routes.HOME, inclusive = false) }
            )
        }
    }
}
