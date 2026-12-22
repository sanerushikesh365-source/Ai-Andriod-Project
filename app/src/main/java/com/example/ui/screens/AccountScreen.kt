package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Address
import com.example.data.DemoCatalogSeed
import com.example.data.FulfillmentStatus
import com.example.data.OrderRecord
import com.example.data.UserProfile
import com.example.ui.components.StatusPill
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldStock
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.RoseDiscount
import com.example.ui.viewmodel.formatPrice

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen(
    userProfile: UserProfile?,
    fallbackName: String,
    fallbackEmail: String,
    isAdmin: Boolean,
    darkMode: Boolean,
    orders: List<OrderRecord>,
    addresses: List<Address>,
    onToggleTheme: () -> Unit,
    onUpdateProfile: (String, String) -> Unit,
    onSaveAddress: (Address, () -> Unit) -> Unit,
    onDeleteAddress: (String) -> Unit,
    onOrderClick: (OrderRecord) -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onSendSupportNotice: (String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
    isGuest: Boolean = false,
    onGuestSignInClick: (() -> Unit)? = null
) {
    val displayName = userProfile?.displayName?.ifBlank { fallbackName } ?: fallbackName.ifBlank { "AnimeVerse Collector" }
    val email = userProfile?.email?.ifBlank { fallbackEmail } ?: fallbackEmail

    var showEditProfile by remember { mutableStateOf(false) }
    var showAddAddress by remember { mutableStateOf(false) }
    var showSupportSheet by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Account", style = MaterialTheme.typography.headlineLarge)
        }

        // Profile Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(
                    1.dp,
                    Brush.linearGradient(listOf(ElectricBlue.copy(alpha = 0.5f), NeonViolet.copy(alpha = 0.5f)))
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(ElectricBlue, NeonViolet))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Person, null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(displayName, style = MaterialTheme.typography.titleLarge)
                        Text(email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        StatusPill(
                            label = when {
                                isGuest -> "GUEST PREVIEW"
                                isAdmin -> "ADMIN"
                                else -> "COLLECTOR"
                            },
                            color = when {
                                isGuest -> ElectricBlue
                                isAdmin -> NeonViolet
                                else -> ElectricBlue
                            }
                        )
                    }
                    if (!isGuest) {
                        IconButton(onClick = { showEditProfile = true }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit profile")
                        }
                    }
                }
            }
        }

        if (isGuest && onGuestSignInClick != null) {
            item {
                Button(
                    onClick = onGuestSignInClick,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("guest_account_sign_in_button")
                ) {
                    Text("Sign in with Google to Sync & Unlock Admin")
                }
            }
        }

        // Admin Dashboard Entry
        if (isAdmin) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenAdminDashboard)
                        .testTag("open_admin_dashboard_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = NeonViolet.copy(alpha = 0.16f)),
                    border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Filled.AdminPanelSettings, null, tint = NeonViolet, modifier = Modifier.size(28.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Admin Dashboard", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Manage products, inventory, orders, coupons, banners & audit logs", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Filled.ChevronRight, null)
                    }
                }
            }
        }

        // Preferences & Support
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Filled.DarkMode, null, tint = ElectricBlue)
                        Text("Dark Futuristic Theme", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Switch(checked = darkMode, onCheckedChange = { onToggleTheme() })
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showSupportSheet = true }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Filled.HelpOutline, null, tint = NeonViolet)
                        Text("Support, FAQ & Policies", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Icon(Icons.Filled.ChevronRight, null)
                    }
                }
            }
        }

        // Order History
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.ReceiptLong, null, tint = ElectricBlue, modifier = Modifier.size(20.dp))
                    Text("Order History (${orders.size})", style = MaterialTheme.typography.titleLarge)
                }
            }
        }

        if (orders.isEmpty()) {
            item {
                Text(
                    "No orders placed yet. Your demo orders and tracking updates will appear here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(orders, key = { it.id }) { ord ->
                val st = FulfillmentStatus.fromCode(ord.fulfillmentStatus)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOrderClick(ord) },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(ord.orderNumber, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${ord.itemsSummary.size} item(s) · ${ord.shippingMethod}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            StatusPill(
                                label = st.label.uppercase(),
                                color = if (st == FulfillmentStatus.DELIVERED) EmeraldStock else ElectricBlue
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(formatPrice(ord.totalCents), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            Icon(Icons.Filled.ChevronRight, null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Saved Addresses
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.LocationOn, null, tint = NeonViolet, modifier = Modifier.size(20.dp))
                    Text("Saved Addresses (${addresses.size})", style = MaterialTheme.typography.titleLarge)
                }
                TextButton(onClick = { showAddAddress = true }) {
                    Icon(Icons.Filled.Add, null, Modifier.size(16.dp))
                    Text("Add")
                }
            }
        }

        items(addresses, key = { it.id }) { addr ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(addr.recipientName, style = MaterialTheme.typography.titleSmall)
                        Text(addr.formatted(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(addr.phone, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onDeleteAddress(addr.id) }) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete address")
                    }
                }
            }
        }

        // Sign Out
        item {
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, null, tint = RoseDiscount, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text(if (isGuest) "Exit Guest Preview" else "Sign Out", color = RoseDiscount)
            }
        }
    }

    if (showEditProfile) {
        var nameInput by remember { mutableStateOf(displayName) }
        var phoneInput by remember { mutableStateOf(userProfile?.phone ?: "") }
        AlertDialog(
            onDismissRequest = { showEditProfile = false },
            title = { Text("Edit Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = nameInput, onValueChange = { nameInput = it }, label = { Text("Display Name") }, singleLine = true)
                    OutlinedTextField(value = phoneInput, onValueChange = { phoneInput = it }, label = { Text("Phone Number") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateProfile(nameInput, phoneInput)
                    showEditProfile = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showEditProfile = false }) { Text("Cancel") } }
        )
    }

    if (showAddAddress) {
        var recipient by remember { mutableStateOf(displayName) }
        var phone by remember { mutableStateOf("") }
        var street by remember { mutableStateOf("") }
        var city by remember { mutableStateOf("") }
        var state by remember { mutableStateOf("") }
        var zip by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddAddress = false },
            title = { Text("Add Shipping Address") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = recipient, onValueChange = { recipient = it }, label = { Text("Recipient Name") }, singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true)
                    OutlinedTextField(value = street, onValueChange = { street = it }, label = { Text("Street Address") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = state, onValueChange = { state = it }, label = { Text("State") }, singleLine = true, modifier = Modifier.weight(0.7f))
                    }
                    OutlinedTextField(value = zip, onValueChange = { zip = it }, label = { Text("Postal Code") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveAddress(
                        Address(
                            recipientName = recipient,
                            phone = phone.ifBlank { "555-0100" },
                            streetLine = street,
                            city = city,
                            state = state.ifBlank { "CA" },
                            postalCode = zip,
                            country = "USA",
                            defaultAddress = addresses.isEmpty()
                        )
                    ) { showAddAddress = false }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddAddress = false }) { Text("Cancel") } }
        )
    }

    if (showSupportSheet) {
        var msgInput by remember { mutableStateOf("") }
        ModalBottomSheet(onDismissRequest = { showSupportSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Support, FAQ & Policies", style = MaterialTheme.typography.headlineMedium)
                DemoCatalogSeed.faqs.forEach { faq ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(faq.question, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Text(faq.answer, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                }
                OutlinedTextField(
                    value = msgInput,
                    onValueChange = { msgInput = it },
                    label = { Text("Quick Support Message") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onSendSupportNotice("Support note saved locally (configure email service for live dispatch).")
                        msgInput = ""
                        showSupportSheet = false
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Send Inquiry") }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
