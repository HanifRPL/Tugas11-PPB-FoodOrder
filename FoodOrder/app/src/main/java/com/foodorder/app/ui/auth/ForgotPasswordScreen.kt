package com.foodorder.app.ui.auth

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.foodorder.app.ui.common.AppViewModelProvider
import com.foodorder.app.ui.components.AppTextField
import com.foodorder.app.ui.components.ErrorBanner
import com.foodorder.app.ui.components.PasswordField
import com.foodorder.app.ui.components.PrimaryButton

@Composable
fun ForgotPasswordScreen(
    onBack: () -> Unit,
    onSuccess: (message: String, goHome: Boolean) -> Unit,
    viewModel: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            if (event is AuthEvent.Success) onSuccess(event.message, event.goHome)
        }
    }

    AuthScaffold(
        title = "Forgot Password",
        headline = if (state.emailVerified) "Set New Password" else "Reset Password",
        subtitle = if (state.emailVerified) {
            "Choose a new password for $email."
        } else {
            "Enter the email linked to your account. This is a local simulation, no email is sent."
        },
        onBack = onBack
    ) {
        state.error?.let { ErrorBanner(it) }
        AppTextField(
            value = email, onValueChange = { email = it }, label = "Email",
            error = state.fieldErrors[AuthField.EMAIL], leadingIcon = Icons.Filled.Email,
            keyboardType = KeyboardType.Email,
            enabled = !state.emailVerified,
            imeAction = ImeAction.Done,
            onDone = { if (!state.emailVerified) viewModel.verifyEmail(email) }
        )
        if (state.emailVerified) {
            PasswordField(
                value = password, onValueChange = { password = it }, label = "New Password",
                error = state.fieldErrors[AuthField.PASSWORD]
            )
            PasswordField(
                value = confirm, onValueChange = { confirm = it }, label = "Confirm New Password",
                error = state.fieldErrors[AuthField.CONFIRM], imeAction = ImeAction.Done,
                onDone = { viewModel.resetPassword(email, password, confirm) }
            )
            PrimaryButton(
                "Reset Password",
                onClick = { viewModel.resetPassword(email, password, confirm) },
                isLoading = state.isLoading
            )
        } else {
            PrimaryButton("Submit", onClick = { viewModel.verifyEmail(email) }, isLoading = state.isLoading)
        }
    }
}
