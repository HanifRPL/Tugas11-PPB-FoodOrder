package com.foodorder.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.foodorder.app.data.repository.UserRepository
import com.foodorder.app.data.session.SessionManager
import com.foodorder.app.util.Validator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val emailVerified: Boolean = false
)

sealed interface AuthEvent {
    /** [goHome] = true when the user is now signed in, false for password-reset (go back to sign in). */
    data class Success(val message: String, val goHome: Boolean) : AuthEvent
}

object AuthField {
    const val NAME = "name"
    const val EMAIL = "email"
    const val PASSWORD = "password"
    const val CONFIRM = "confirm"
}

class AuthViewModel(
    private val users: UserRepository,
    private val session: SessionManager
) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    private val _events = Channel<AuthEvent>(Channel.BUFFERED)
    val events: Flow<AuthEvent> = _events.receiveAsFlow()

    fun register(name: String, email: String, password: String, confirm: String) {
        val errors = errorsOf(
            AuthField.NAME to Validator.name(name),
            AuthField.EMAIL to Validator.email(email),
            AuthField.PASSWORD to Validator.password(password),
            AuthField.CONFIRM to Validator.confirmPassword(password, confirm)
        )
        if (errors.isNotEmpty()) return showFieldErrors(errors)

        launchAuth {
            users.register(name, email, password).fold(
                onSuccess = { user ->
                    session.login(user.id, remember = true)
                    _events.send(AuthEvent.Success("Your account has been created!", goHome = true))
                },
                onFailure = { e -> _state.update { it.copy(error = e.message) } }
            )
        }
    }

    fun login(email: String, password: String, remember: Boolean) {
        val errors = errorsOf(
            AuthField.EMAIL to Validator.email(email),
            AuthField.PASSWORD to Validator.loginPassword(password)
        )
        if (errors.isNotEmpty()) return showFieldErrors(errors)

        launchAuth {
            users.login(email, password).fold(
                onSuccess = { user ->
                    session.login(user.id, remember)
                    _events.send(AuthEvent.Success("Welcome back, ${user.name.substringBefore(" ")}!", goHome = true))
                },
                onFailure = { e -> _state.update { it.copy(error = e.message) } }
            )
        }
    }

    /** Step 1 of Forgot Password: validate the email and make sure an account exists. */
    fun verifyEmail(email: String) {
        val errors = errorsOf(AuthField.EMAIL to Validator.email(email))
        if (errors.isNotEmpty()) return showFieldErrors(errors)

        launchAuth {
            if (users.emailExists(email)) {
                _state.update { it.copy(emailVerified = true) }
            } else {
                _state.update { it.copy(fieldErrors = mapOf(AuthField.EMAIL to "No account found with this email")) }
            }
        }
    }

    /** Step 2 of Forgot Password: set a new password (local simulation, no email is sent). */
    fun resetPassword(email: String, password: String, confirm: String) {
        val errors = errorsOf(
            AuthField.PASSWORD to Validator.password(password),
            AuthField.CONFIRM to Validator.confirmPassword(password, confirm)
        )
        if (errors.isNotEmpty()) return showFieldErrors(errors)

        launchAuth {
            if (users.resetPassword(email, password)) {
                _events.send(AuthEvent.Success("Your password has been reset!", goHome = false))
            } else {
                _state.update { it.copy(error = "Failed to reset password") }
            }
        }
    }

    private fun errorsOf(vararg pairs: Pair<String, String?>): Map<String, String> =
        pairs.mapNotNull { (key, error) -> error?.let { key to it } }.toMap()

    private fun showFieldErrors(errors: Map<String, String>) {
        _state.update { it.copy(fieldErrors = errors, error = null) }
    }

    private fun launchAuth(block: suspend () -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null, fieldErrors = emptyMap()) }
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(error = "Something went wrong. Please try again.") }
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }
}
