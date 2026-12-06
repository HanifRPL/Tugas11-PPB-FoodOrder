package com.foodorder.app.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
fun LoginScreen(
    onBack: () -> Unit,
    onForgotPassword: () -> Unit,
    onSignUp: () -> Unit,
    onSuccess: (message: String, goHome: Boolean) -> Unit,
    viewModel: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var remember by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            if (event is AuthEvent.Success) onSuccess(event.message, event.goHome)
        }
    }

    val submit = { viewModel.login(email, password, remember) }

    AuthScaffold(
        title = "Sign In",
        headline = "Welcome Back",
        subtitle = "Sign in to continue ordering your favorite food.",
        onBack = onBack
    ) {
        state.error?.let { ErrorBanner(it) }
        AppTextField(
            value = email, onValueChange = { email = it }, label = "Email",
            error = state.fieldErrors[AuthField.EMAIL], leadingIcon = Icons.Filled.Email,
            keyboardType = KeyboardType.Email
        )
        PasswordField(
            value = password, onValueChange = { password = it }, label = "Password",
            error = state.fieldErrors[AuthField.PASSWORD], imeAction = ImeAction.Done, onDone = { submit() }
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = remember,
                    onCheckedChange = { remember = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = MaterialTheme.colorScheme.primary,
                        checkmarkColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
                Text("Remember Me", style = MaterialTheme.typography.bodyMedium)
            }
            TextButton(onClick = onForgotPassword) { Text("Forgot Password?") }
        }
        PrimaryButton("Sign In", onClick = { submit() }, isLoading = state.isLoading)
        TextButton(onClick = onSignUp, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Don't have an account? Sign Up")
        }
    }
}
