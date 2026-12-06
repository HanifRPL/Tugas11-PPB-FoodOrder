package com.foodorder.app.ui.checkout

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.foodorder.app.domain.PaymentMethod
import com.foodorder.app.domain.Pricing
import com.foodorder.app.ui.common.AppViewModelProvider
import com.foodorder.app.ui.components.AppTextField
import com.foodorder.app.ui.components.AppTopBar
import com.foodorder.app.ui.components.CollectMessages
import com.foodorder.app.ui.components.EmptyState
import com.foodorder.app.ui.components.PriceSummary
import com.foodorder.app.ui.components.PrimaryButton
import com.foodorder.app.util.toRupiah

@Composable
fun CheckoutScreen(
    onBack: () -> Unit,
    onOrderSuccess: (Long) -> Unit,
    onOrderFailed: (String) -> Unit,
    onBrowse: () -> Unit,
    viewModel: CheckoutViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    CollectMessages(viewModel.messages, snackbar)

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is CheckoutEvent.Success -> onOrderSuccess(event.orderId)
                is CheckoutEvent.Failure -> onOrderFailed(event.reason)
            }
        }
    }

    Scaffold(
        topBar = { AppTopBar("Checkout", onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (state.items.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 12.dp,
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                ) {
                    PrimaryButton(
                        text = "Confirm Order  ${state.total.toRupiah()}",
                        onClick = viewModel::placeOrder,
                        isLoading = state.isPlacing,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    ) { padding ->
        if (state.items.isEmpty() && !state.isPlacing) {
            EmptyState(
                icon = Icons.Filled.ShoppingCart,
                title = "Nothing to checkout",
                subtitle = "Add some food to your cart first.",
                modifier = Modifier.padding(padding),
                actionLabel = "Browse Food",
                onAction = onBrowse
            )
        } else {
            Column(
                Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ShippingAddressSection(state, viewModel)
                PaymentSection(state, viewModel::selectPayment)
                OrderSummarySection(state)
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, icon: ImageVector, content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            content()
        }
    }
}

@Composable
private fun ShippingAddressSection(state: CheckoutUiState, viewModel: CheckoutViewModel) {
    SectionCard("Shipping Address", Icons.Filled.LocationOn) {
        val saved = state.savedAddress
        if (state.isEditing || saved == null) {
            val form = state.form
            AppTextField(
                form.recipient, { viewModel.onFieldChange(AddressField.RECIPIENT, it) }, "Recipient Name",
                error = state.errors[AddressField.RECIPIENT.key], leadingIcon = Icons.Filled.Person
            )
            AppTextField(
                form.phone, { viewModel.onFieldChange(AddressField.PHONE, it) }, "Phone Number",
                error = state.errors[AddressField.PHONE.key], leadingIcon = Icons.Filled.Phone,
                keyboardType = KeyboardType.Phone
            )
            AppTextField(
                form.address, { viewModel.onFieldChange(AddressField.ADDRESS, it) }, "Full Address",
                error = state.errors[AddressField.ADDRESS.key], leadingIcon = Icons.Filled.LocationOn,
                singleLine = false, minLines = 2
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AppTextField(
                    form.city, { viewModel.onFieldChange(AddressField.CITY, it) }, "City",
                    modifier = Modifier.weight(1f), error = state.errors[AddressField.CITY.key]
                )
                AppTextField(
                    form.postalCode, { viewModel.onFieldChange(AddressField.POSTAL_CODE, it) }, "Postal Code",
                    modifier = Modifier.weight(1f), error = state.errors[AddressField.POSTAL_CODE.key],
                    keyboardType = KeyboardType.Number, imeAction = ImeAction.Done,
                    onDone = viewModel::saveAddress
                )
            }
            PrimaryButton("Save Address", viewModel::saveAddress)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(saved.recipient, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(saved.phone, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(saved.address)
                Text("${saved.city} ${saved.postalCode}")
            }
            TextButton(onClick = viewModel::editAddress) {
                Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text("Edit Address")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaymentSection(state: CheckoutUiState, onSelect: (PaymentMethod) -> Unit) {
    SectionCard("Payment Method", Icons.Filled.Payments) {
        PaymentMethod.entries.forEach { method ->
            val selected = state.payment == method
            Card(
                onClick = { onSelect(method) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(paymentIcon(method), contentDescription = null)
                    Column(Modifier.weight(1f)) {
                        Text(method.label, style = MaterialTheme.typography.titleMedium)
                        Text(
                            method.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    RadioButton(
                        selected = selected,
                        onClick = null,
                        colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }
        state.paymentError?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }
        if (state.payment == PaymentMethod.COD) {
            Text(
                "COD is available for orders up to ${Pricing.COD_LIMIT.toRupiah()}.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun paymentIcon(method: PaymentMethod): ImageVector = when (method) {
    PaymentMethod.BANK_TRANSFER -> Icons.Filled.AccountBalance
    PaymentMethod.E_WALLET -> Icons.Filled.AccountBalanceWallet
    PaymentMethod.COD -> Icons.Filled.Payments
}

@Composable
private fun OrderSummarySection(state: CheckoutUiState) {
    SectionCard("Order Summary", Icons.Filled.Receipt) {
        state.items.forEach { item ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${item.cart.quantity}x ${item.food.name}", modifier = Modifier.weight(1f))
                Text(
                    Pricing.lineTotal(item.food.price, item.cart.quantity).toRupiah(),
                    fontWeight = FontWeight.Medium
                )
            }
        }
        PriceSummary(state.subtotal, state.shippingFee, state.total, modifier = Modifier.padding(top = 4.dp))
    }
}
