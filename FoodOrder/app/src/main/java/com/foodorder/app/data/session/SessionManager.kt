package com.foodorder.app.data.session

import android.content.Context
import com.foodorder.app.domain.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Holds the logged-in user and theme preference.
 * The user id is only persisted to disk when "Remember Me" is enabled.
 */
class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("foodorder_session", Context.MODE_PRIVATE)

    private val _userId = MutableStateFlow(prefs.getLong(KEY_USER_ID, NO_USER))
    val userId: StateFlow<Long> = _userId.asStateFlow()

    private val _themeMode = MutableStateFlow(
        runCatching { ThemeMode.valueOf(prefs.getString(KEY_THEME, ThemeMode.SYSTEM.name)!!) }
            .getOrDefault(ThemeMode.SYSTEM)
    )
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    val isLoggedIn: Boolean get() = _userId.value != NO_USER

    fun login(userId: Long, remember: Boolean) {
        prefs.edit().putLong(KEY_USER_ID, if (remember) userId else NO_USER).apply()
        _userId.value = userId
    }

    fun logout() {
        prefs.edit().putLong(KEY_USER_ID, NO_USER).apply()
        _userId.value = NO_USER
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME, mode.name).apply()
        _themeMode.value = mode
    }

    companion object {
        const val NO_USER = -1L
        private const val KEY_USER_ID = "user_id"
        private const val KEY_THEME = "theme_mode"
    }
}
