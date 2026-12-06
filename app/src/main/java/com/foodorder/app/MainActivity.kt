package com.foodorder.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.foodorder.app.ui.navigation.FoodOrderRoot
import com.foodorder.app.ui.navigation.Routes
import com.foodorder.app.ui.theme.FoodOrderTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as FoodOrderApp).container
        setContent {
            val themeMode by container.session.themeMode.collectAsStateWithLifecycle()
            val startDestination = remember {
                if (container.session.isLoggedIn) Routes.HOME else Routes.WELCOME
            }
            FoodOrderTheme(themeMode = themeMode) {
                FoodOrderRoot(startDestination = startDestination)
            }
        }
    }
}
