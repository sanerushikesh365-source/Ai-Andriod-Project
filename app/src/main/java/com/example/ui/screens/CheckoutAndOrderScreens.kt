package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Address
import com.example.data.CartItem
import com.example.data.CartPricingSummary
import com.example.data.FulfillmentStatus
import com.example.data.OrderRecord
import com.example.data.PaymentStatus
import com.example.data.ShippingMethod
import com.example.ui.components.GradientActionButton
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberLowStock
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldStock
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.RoseDiscount
import com.example.ui.viewmodel.formatPrice

@Composable
fun CheckoutScreen(
    cartItems: List<CartItem>,
    pricing: CartPricingSummary,
    shippingMethod: ShippingMethod,
    savedAddresses: List<Address>,
    defaultName: String,
    defaultEmail: String,
    isBusy: Boolean,
    onBack: () -> Unit,
    onPlaceOrder: (name: String, email: String, address: String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val initialAddr = savedAddresses.firstOrNull { it.defaultAddress } ?: savedAddresses.firstOrNull()
    var fullName by remember(defaultName) { mutableStateOf(initialAddr?.recipientName ?: defaultName) }
    var email by remember(defaultEmail) { mutableStateOf(defaultEmail) }
    var phone by remember { mutableStateOf(initialAddr?.phone ?: "") }
    var street by remember { mutableStateOf(initialAddr?.streetLine ?: "") }
    var city by remember { mutableStateOf(initialAddr?.city ?: "") }
    var state by remember { mutableStateOf(initialAddr?.state ?: "") }
    var postalCode by remember { mutableStateOf(initialAddr?.postalCode ?: "") }
    var country by remember { mutableStateOf(initialAddr?.country ?: "USA") }
    var validationError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Text("Demo Checkout", style = MaterialTheme.typography.headlineMedium)
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Clear Demo Checkout Notice
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AmberLowStock.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, AmberLowStock.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Filled.Info, null, tint = AmberLowStock, modifier = Modifier.size(20.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Demo Checkout Boundary", style = MaterialTheme.typography.titleSmall, color = AmberLowStock)
                            Text(
                                text = stringResource(R.string.demo_checkout_notice),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }

            if (savedAddresses.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Use Saved Address", style = MaterialTheme.typography.titleSmall)
                        savedAddresses.forEach { addr ->
                            FilterChip(
                                selected = street == addr.streetLine && postalCode == addr.postalCode,
                                onClick = {
                                    fullName = addr.recipientName
                                    phone = addr.phone
                                    street = addr.streetLine
                                    city = addr.city
                                    state = addr.state
                                    postalCode = addr.postalCode
                                    country = addr.country
                                },
                                label = { Text("${addr.recipientName} · ${addr.city}") }
                            )
                        }
                    }
                }
            }

            // Shipping details form
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Shipping Information", style = MaterialTheme.typography.titleLarge)
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Full Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("checkout_name_input")
                        )
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email Address") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Phone Number") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = street,
                            onValueChange = { street = it },
                            label = { Text("Street Address") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("checkout_street_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = city,
                                onValueChange = { city = it },
                                label = { Text("City") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = state,
                                onValueChange = { state = it },
                                label = { Text("State") },
                                singleLine = true,
                                modifier = Modifier.weight(0.6f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = postalCode,
                                onValueChange = { postalCode = it },
                                label = { Text("Postal Code") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = country,
                                onValueChange = { country = it },
                                label = { Text("Country") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Payment Gateway Integration Boundary
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Shield, null, tint = ElectricBlue, modifier = Modifier.size(28.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Payment Provider (Unconfigured)", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Orders are saved as DEMO_PENDING. Connect Stripe/hosted checkout credentials server-side before taking live payments.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Order Summary
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Order Summary (${cartItems.size} items)", style = MaterialTheme.typography.titleLarge)
                        cartItems.forEach {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    "${it.productName} ×${it.quantity}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(formatPrice(it.lineTotalCents), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        SummaryRow("Shipping (${shippingMethod.label})", if (pricing.shippingCents == 0L) "FREE" else formatPrice(pricing.shippingCents))
                        if (pricing.discountCents > 0L) {
                            SummaryRow("Discount (${pricing.appliedCoupon?.code ?: ""})", "-${formatPrice(pricing.discountCents)}", EmeraldStock)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Order Total", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(formatPrice(pricing.totalCents), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            if (validationError != null) {
                item {
                    Text(
                        text = validationError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = RoseDiscount,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }

            item {
                if (isBusy) {
                    Box(Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    GradientActionButton(
                        text = "Place Demo Order · ${formatPrice(pricing.totalCents)}",
                        onClick = {
                            if (fullName.trim().length < 2 || !email.contains("@") || street.trim().length < 3 || city.trim().length < 2 || postalCode.trim().length < 2) {
                                validationError = "Please complete all required shipping fields with valid values."
                            } else {
                                validationError = null
                                val fullAddr = "$street, $city, $state $postalCode, $country".trim()
                                onPlaceOrder(fullName.trim(), email.trim(), fullAddr)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("place_demo_order_button")
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun OrderConfirmationScreen(
    order: OrderRecord,
    onTrackOrder: () -> Unit,
    onContinueShopping: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(EmeraldStock.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.CheckCircle, null, tint = EmeraldStock, modifier = Modifier.size(48.dp))
        }
        Spacer(Modifier.height(18.dp))
        StatusPill(label = "DEMO ORDER RECORDED", color = AmberLowStock)
        Spacer(Modifier.height(10.dp))
        Text("Order Confirmed!", style = MaterialTheme.typography.displayMedium)
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Reference: ${order.orderNumber}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(16.dp))
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SummaryRow("Customer", order.customerName)
                SummaryRow("Shipping", order.shippingMethod)
                SummaryRow("Payment Status", PaymentStatus.fromCode(order.paymentStatus).label, AmberLowStock)
                SummaryRow("Total", formatPrice(order.totalCents), MaterialTheme.colorScheme.primary)
            }
        }
        Spacer(Modifier.height(22.dp))
        GradientActionButton(
            text = "Track Order",
            onClick = onTrackOrder,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onContinueShopping,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Continue Shopping")
        }
    }
}

@Composable
fun OrderDetailScreen(
    order: OrderRecord,
    onBack: () -> Unit,
    onRequestCancel: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val status = FulfillmentStatus.fromCode(order.fulfillmentStatus)
    val payment = PaymentStatus.fromCode(order.paymentStatus)
    val steps = listOf(
        FulfillmentStatus.PENDING,
        FulfillmentStatus.CONFIRMED,
        FulfillmentStatus.PROCESSING,
        FulfillmentStatus.SHIPPED,
        FulfillmentStatus.DELIVERED
    )
    val activeStepIndex = steps.indexOf(status).let { if (it == -1) 0 else it }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
            }
            Text("Order ${order.orderNumber}", style = MaterialTheme.typography.titleLarge)
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Tracking Status", style = MaterialTheme.typography.titleLarge)
                            StatusPill(
                                label = status.label.uppercase(),
                                color = when (status) {
                                    FulfillmentStatus.DELIVERED -> EmeraldStock
                                    FulfillmentStatus.CANCELLED, FulfillmentStatus.CANCEL_REQUESTED -> RoseDiscount
                                    FulfillmentStatus.SHIPPED -> ElectricBlue
                                    else -> NeonViolet
                                }
                            )
                        }
                        if (order.trackingNumber.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.LocalShipping, null, tint = ElectricBlue, modifier = Modifier.size(18.dp))
                                Text("Tracking #: ${order.trackingNumber}", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        steps.forEachIndexed { idx, s ->
                            val reached = idx <= activeStepIndex && status != FulfillmentStatus.CANCELLED
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(if (reached) ElectricBlue else MaterialTheme.colorScheme.outline)
                                )
                                Text(
                                    text = s.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (reached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (reached) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Items", style = MaterialTheme.typography.titleLarge)
                        order.itemsSummary.forEach { line ->
                            Text("• $line", style = MaterialTheme.typography.bodyMedium)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        SummaryRow("Address", order.shippingAddress)
                        SummaryRow("Payment", payment.label, AmberLowStock)
                        SummaryRow("Subtotal", formatPrice(order.subtotalCents))
                        if (order.discountCents > 0L) SummaryRow("Discount", "-${formatPrice(order.discountCents)}", EmeraldStock)
                        SummaryRow("Shipping", if (order.shippingCents == 0L) "FREE" else formatPrice(order.shippingCents))
                        SummaryRow("Total", formatPrice(order.totalCents), MaterialTheme.colorScheme.primary)
                    }
                }
            }

            if (status == FulfillmentStatus.PENDING || status == FulfillmentStatus.CONFIRMED) {
                item {
                    OutlinedButton(
                        onClick = { onRequestCancel(order.id) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Request Cancellation", color = RoseDiscount)
                    }
                }
            }
        }
    }
}
