package com.foodorder.app.ui.order

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.foodorder.app.data.local.entity.Order
import com.foodorder.app.ui.common.AppViewModelProvider
import com.foodorder.app.ui.components.PrimaryButton
import com.foodorder.app.ui.components.SecondaryButton
import com.foodorder.app.ui.theme.SuccessGreen
import com.foodorder.app.util.toDateTimeString
import com.foodorder.app.util.toOrderCode
import com.foodorder.app.util.toRupiah

@Composable
fun OrderSuccessScreen(
    onBackToHome: () -> Unit,
    viewModel: OrderStatusViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val order by viewModel.order.collectAsStateWithLifecycle()
    BackHandler(onBack = onBackToHome)

    StatusLayout(
        icon = Icons.Filled.CheckCircle,
        iconTint = SuccessGreen,
        title = "Your Order is Complete!",
        subtitle = "Thank you! Your order has been placed and is being prepared.",
        primaryText = "Back to Home",
        onPrimary = onBackToHome
    ) {
        order?.let { OrderInfoCard(it) }
    }
}

@Composable
fun OrderFailedScreen(reason: String, onTryAgain: () -> Unit, onBackToHome: () -> Unit) {
    StatusLayout(
        icon = Icons.Filled.Error,
        iconTint = MaterialTheme.colorScheme.error,
        title = "Your Order Failed!",
        subtitle = reason.ifBlank { "Something went wrong while processing your order." },
        primaryText = "Try Again",
        onPrimary = onTryAgain,
        secondaryText = "Back to Home",
        onSecondary = onBackToHome
    )
}

@Composable
private fun StatusLayout(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    primaryText: String,
    onPrimary: () -> Unit,
    secondaryText: String? = null,
    onSecondary: () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit = {}
) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(120.dp))
                Spacer(Modifier.height(24.dp))
                Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(24.dp))
                content()
            }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PrimaryButton(primaryText, onPrimary)
                if (secondaryText != null) SecondaryButton(secondaryText, onSecondary)
            }
        }
    }
}

@Composable
private fun OrderInfoCard(order: Order) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            InfoRow("Order ID", order.id.toOrderCode())
            InfoRow("Date", order.createdAt.toDateTimeString())
            InfoRow("Items", order.itemsSummary)
            InfoRow("Payment", order.paymentMethod)
            InfoRow("Ship to", order.shippingAddress)
            InfoRow("Total", order.totalPrice.toRupiah(), bold = true)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(label, modifier = Modifier.weight(0.35f), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value,
            modifier = Modifier.weight(0.65f),
            textAlign = TextAlign.End,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium
        )
    }
}
