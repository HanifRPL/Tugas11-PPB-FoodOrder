package com.foodorder.app.ui.auth

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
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
fun RegisterScreen(
    onBack: () -> Unit,
    onSignIn: () -> Unit,
    onSuccess: (message: String, goHome: Boolean) -> Unit,
    viewModel: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            if (event is AuthEvent.Success) onSuccess(event.message, event.goHome)
        }
    }

    val submit = { viewModel.register(name, email, password, confirm) }

    AuthScaffold(
        title = "Sign Up",
        headline = "Create Account",
        subtitle = "Join FoodOrder and start ordering your favorite meals.",
        onBack = onBack
    ) {
        state.error?.let { ErrorBanner(it) }
        AppTextField(
            value = name, onValueChange = { name = it }, label = "Full Name",
            error = state.fieldErrors[AuthField.NAME], leadingIcon = Icons.Filled.Person
        )
        AppTextField(
            value = email, onValueChange = { email = it }, label = "Email",
            error = state.fieldErrors[AuthField.EMAIL], leadingIcon = Icons.Filled.Email,
            keyboardType = KeyboardType.Email
        )
        PasswordField(
            value = password, onValueChange = { password = it }, label = "Password",
            error = state.fieldErrors[AuthField.PASSWORD]
        )
        PasswordField(
            value = confirm, onValueChange = { confirm = it }, label = "Confirm Password",
            error = state.fieldErrors[AuthField.CONFIRM], imeAction = ImeAction.Done, onDone = { submit() }
        )
        PrimaryButton("Create Account", onClick = { submit() }, isLoading = state.isLoading)
        TextButton(onClick = onSignIn, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Already have an account? Sign In")
        }
    }
}
