package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AnimeCharacter
import com.example.data.AnimeSeries
import com.example.data.AuditLog
import com.example.data.Coupon
import com.example.data.CouponType
import com.example.data.FulfillmentStatus
import com.example.data.OrderRecord
import com.example.data.PaymentStatus
import com.example.data.Product
import com.example.data.PromoBanner
import com.example.data.UserProfile
import com.example.ui.components.GradientActionButton
import com.example.ui.components.StatusPill
import com.example.ui.theme.AmberLowStock
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldStock
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.RoseDiscount
import com.example.ui.viewmodel.formatPrice

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminDashboardScreen(
    products: List<Product>,
    animeSeries: List<AnimeSeries>,
    characters: List<AnimeCharacter>,
    orders: List<OrderRecord>,
    users: List<UserProfile>,
    coupons: List<Coupon>,
    banners: List<PromoBanner>,
    auditLogs: List<AuditLog>,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSeedDemoCatalog: () -> Unit,
    onSaveProduct: (Product, () -> Unit) -> Unit,
    onArchiveProduct: (String) -> Unit,
    onSaveSeries: (AnimeSeries, () -> Unit) -> Unit,
    onArchiveSeries: (String) -> Unit,
    onSaveCharacter: (AnimeCharacter, () -> Unit) -> Unit,
    onDeleteCharacter: (String) -> Unit,
    onUpdateOrderStatus: (String, FulfillmentStatus, PaymentStatus, String) -> Unit,
    onSaveCoupon: (Coupon, () -> Unit) -> Unit,
    onSaveBanner: (PromoBanner, () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Series", "Characters", "Products", "Orders", "Store & Logs")

    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var showNewProductDialog by remember { mutableStateOf(false) }
    var editingSeries by remember { mutableStateOf<AnimeSeries?>(null) }
    var showNewSeriesDialog by remember { mutableStateOf(false) }
    var showNewCharDialog by remember { mutableStateOf(false) }
    var editingOrder by remember { mutableStateOf<OrderRecord?>(null) }
    var showNewCouponDialog by remember { mutableStateOf(false) }
    var showNewBannerDialog by remember { mutableStateOf(false) }

    val totalRevenueCents = remember(orders) { orders.sumOf { it.totalCents } }
    val avgOrderCents = remember(orders) { if (orders.isEmpty()) 0L else totalRevenueCents / orders.size }
    val lowStockCount = remember(products) { products.count { it.active && it.stock <= 7L } }
    val pendingCount = remember(orders) { orders.count { it.fulfillmentStatus == FulfillmentStatus.PENDING.code } }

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
            Column(Modifier.weight(1f)) {
                Text("Admin Dashboard", style = MaterialTheme.typography.headlineMedium)
                Text("Unlimited Series, Characters & Cloud Firestore Store", style = MaterialTheme.typography.labelSmall, color = NeonViolet)
            }
        }

        ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 16.dp) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label) }
                )
            }
        }

        when (selectedTab) {
            // --- OVERVIEW ---
            0 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            KpiCard("Demo Revenue", formatPrice(totalRevenueCents), ElectricBlue, Modifier.weight(1f))
                            KpiCard("Total Orders", "${orders.size}", NeonViolet, Modifier.weight(1f))
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            KpiCard("Anime Series", "${animeSeries.size}", EmeraldStock, Modifier.weight(1f))
                            KpiCard("Products", "${products.size}", ElectricBlue, Modifier.weight(1f))
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            KpiCard("Low Stock", "$lowStockCount items", AmberLowStock, Modifier.weight(1f))
                            KpiCard("Pending Orders", "$pendingCount", RoseDiscount, Modifier.weight(1f))
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            KpiCard("Avg Order", formatPrice(avgOrderCents), EmeraldStock, Modifier.weight(1f))
                            KpiCard("Customers", "${users.size}", NeonViolet, Modifier.weight(1f))
                        }
                    }
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Inventory Levels (Top 6 SKUs)", style = MaterialTheme.typography.titleMedium)
                                val topItems = products.take(6)
                                val maxStock = (topItems.maxOfOrNull { it.stock } ?: 1L).coerceAtLeast(1L).toFloat()
                                Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                                    if (topItems.isNotEmpty()) {
                                        val barGap = 16f
                                        val barW = (size.width - barGap * (topItems.size - 1)) / topItems.size
                                        topItems.forEachIndexed { idx, p ->
                                            val hRatio = (p.stock.toFloat() / maxStock).coerceIn(0.08f, 1f)
                                            val barH = size.height * hRatio
                                            drawRoundRect(
                                                brush = Brush.verticalGradient(listOf(ElectricBlue, NeonViolet)),
                                                topLeft = Offset(idx * (barW + barGap), size.height - barH),
                                                size = Size(barW, barH),
                                                cornerRadius = CornerRadius(8f, 8f)
                                            )
                                        }
                                    }
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    topItems.forEach { p ->
                                        Text(p.sku.takeLast(3), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                    item {
                        GradientActionButton(
                            text = if (isBusy) "Syncing..." else "Seed All 25 Series & Catalog to Firestore",
                            onClick = onSeedDemoCatalog,
                            icon = Icons.Filled.CloudUpload,
                            enabled = !isBusy,
                            modifier = Modifier.fillMaxWidth().testTag("seed_catalog_button")
                        )
                    }
                }
            }

            // --- ANIME SERIES MANAGEMENT ---
            1 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Button(
                            onClick = { showNewSeriesDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_add_series_button")
                        ) {
                            Icon(Icons.Filled.Add, null, Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Add New Anime Series")
                        }
                    }
                    items(animeSeries, key = { it.id }) { s ->
                        val accent = parseSeriesAccent(s.accentColorHex)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(s.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${s.genre} · ★ ${s.rating} · Order #${s.sortOrder}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (!s.active) {
                                        StatusPill("ARCHIVED", RoseDiscount)
                                    } else if (s.featured) {
                                        StatusPill("FEATURED", accent)
                                    }
                                }
                                IconButton(onClick = { editingSeries = s }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Edit series")
                                }
                                IconButton(onClick = { onArchiveSeries(s.id) }) {
                                    Icon(Icons.Filled.Archive, contentDescription = "Archive series")
                                }
                            }
                        }
                    }
                }
            }

            // --- CHARACTERS MANAGEMENT ---
            2 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Button(
                            onClick = { showNewCharDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_add_character_button")
                        ) {
                            Icon(Icons.Filled.Add, null, Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Add Character Tag")
                        }
                    }
                    items(characters, key = { it.id }) { ch ->
                        val seriesName = animeSeries.firstOrNull { it.id == ch.seriesId }?.name ?: ch.seriesId
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(ch.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("$seriesName · ${ch.role}", style = MaterialTheme.typography.labelSmall, color = ElectricBlue)
                                }
                                IconButton(onClick = { onDeleteCharacter(ch.id) }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete character")
                                }
                            }
                        }
                    }
                }
            }

            // --- PRODUCTS MANAGEMENT ---
            3 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Button(
                            onClick = { showNewProductDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Filled.Add, null, Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Add New Product")
                        }
                    }
                    items(products, key = { it.id }) { prod ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(prod.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${prod.series} · ${prod.sku} · ${formatPrice(prod.effectivePriceCents)} · Stock: ${prod.stock}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (!prod.active) {
                                        StatusPill("ARCHIVED", RoseDiscount)
                                    } else if (prod.stock <= 7L) {
                                        StatusPill("LOW STOCK", AmberLowStock)
                                    }
                                }
                                IconButton(onClick = { editingProduct = prod }) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Edit product")
                                }
                                IconButton(onClick = { onArchiveProduct(prod.id) }) {
                                    Icon(Icons.Filled.Archive, contentDescription = "Archive product")
                                }
                            }
                        }
                    }
                }
            }

            // --- ORDERS ---
            4 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (orders.isEmpty()) {
                        item {
                            Text("No customer orders in Firestore yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    items(orders, key = { it.id }) { ord ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(ord.orderNumber, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(formatPrice(ord.totalCents), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                }
                                Text("${ord.customerName} (${ord.customerEmail})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    StatusPill(ord.fulfillmentStatus, ElectricBlue)
                                    StatusPill(ord.paymentStatus, AmberLowStock)
                                    Spacer(Modifier.weight(1f))
                                    TextButton(onClick = { editingOrder = ord }) { Text("Manage") }
                                }
                            }
                        }
                    }
                }
            }

            // --- STORE & AUDIT LOGS ---
            5 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Coupons (${coupons.size})", style = MaterialTheme.typography.titleLarge)
                            TextButton(onClick = { showNewCouponDialog = true }) { Text("+ Add") }
                        }
                    }
                    items(coupons, key = { it.id }) { c ->
                        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(c.code, style = MaterialTheme.typography.titleSmall, color = ElectricBlue)
                                Text("${c.discountType} · ${c.value}", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                    item {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Promo Banners (${banners.size})", style = MaterialTheme.typography.titleLarge)
                            TextButton(onClick = { showNewBannerDialog = true }) { Text("+ Add") }
                        }
                    }
                    items(banners, key = { it.id }) { b ->
                        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp)) {
                                Text(b.title.replace("\n", " "), style = MaterialTheme.typography.titleSmall)
                                Text(b.ctaLabel, style = MaterialTheme.typography.labelSmall, color = NeonViolet)
                            }
                        }
                    }
                    item {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                        Text("Audit Logs (${auditLogs.size})", style = MaterialTheme.typography.titleLarge)
                    }
                    items(auditLogs, key = { it.id }) { log ->
                        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("${log.action} · ${log.entityType}", style = MaterialTheme.typography.labelLarge, color = NeonViolet)
                                Text(log.details, style = MaterialTheme.typography.bodySmall)
                                Text(log.actorEmail, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }

    // Add / Edit Anime Series Dialog
    val seriesDialogTarget = editingSeries ?: if (showNewSeriesDialog) {
        AnimeSeries(genre = "Action", imageKey = "img_hero_catalogue", accentColorHex = "#00A3FF", rating = 4.8, sortOrder = (animeSeries.size + 1).toLong())
    } else null
    if (seriesDialogTarget != null) {
        var name by remember(seriesDialogTarget) { mutableStateOf(seriesDialogTarget.name) }
        var genre by remember(seriesDialogTarget) { mutableStateOf(seriesDialogTarget.genre) }
        var tagline by remember(seriesDialogTarget) { mutableStateOf(seriesDialogTarget.tagline) }
        var description by remember(seriesDialogTarget) { mutableStateOf(seriesDialogTarget.description) }
        var accentHex by remember(seriesDialogTarget) { mutableStateOf(seriesDialogTarget.accentColorHex) }
        AlertDialog(
            onDismissRequest = { editingSeries = null; showNewSeriesDialog = false },
            title = { Text(if (seriesDialogTarget.id.isBlank()) "Create Anime Series" else "Edit Anime Series") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Series Name") }, singleLine = true)
                    OutlinedTextField(value = genre, onValueChange = { genre = it }, label = { Text("Genre (Shonen, Fantasy, etc.)") }, singleLine = true)
                    OutlinedTextField(value = tagline, onValueChange = { tagline = it }, label = { Text("Short Tagline") }, singleLine = true)
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, minLines = 2)
                    OutlinedTextField(value = accentHex, onValueChange = { accentHex = it }, label = { Text("Accent Hex (e.g. #00A3FF)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        onSaveSeries(
                            seriesDialogTarget.copy(
                                name = name,
                                genre = genre,
                                tagline = tagline,
                                description = description,
                                accentColorHex = accentHex,
                                active = true
                            )
                        ) {
                            editingSeries = null
                            showNewSeriesDialog = false
                        }
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingSeries = null; showNewSeriesDialog = false }) { Text("Cancel") } }
        )
    }

    // Add Character Dialog
    if (showNewCharDialog) {
        var name by remember { mutableStateOf("") }
        var role by remember { mutableStateOf("Hero") }
        var chosenSeriesId by remember { mutableStateOf(animeSeries.firstOrNull()?.id ?: "naruto") }
        AlertDialog(
            onDismissRequest = { showNewCharDialog = false },
            title = { Text("Add Character") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Character Name") }, singleLine = true)
                    OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Role (Protagonist, Rival, etc.)") }, singleLine = true)
                    Text("Series", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        animeSeries.take(12).forEach { s ->
                            FilterChip(
                                selected = chosenSeriesId == s.id,
                                onClick = { chosenSeriesId = s.id },
                                label = { Text(s.name) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        onSaveCharacter(
                            AnimeCharacter(seriesId = chosenSeriesId, name = name, role = role, active = true)
                        ) { showNewCharDialog = false }
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showNewCharDialog = false }) { Text("Cancel") } }
        )
    }

    // Add / Edit Product Dialog
    val productDialogTarget = editingProduct ?: if (showNewProductDialog) {
        Product(
            sku = "AV-NEW-01",
            seriesId = animeSeries.firstOrNull()?.id ?: "",
            series = animeSeries.firstOrNull()?.name ?: "Naruto",
            categoryId = "anime_figures",
            priceCents = 7900,
            stock = 10
        )
    } else null
    if (productDialogTarget != null) {
        var name by remember(productDialogTarget) { mutableStateOf(productDialogTarget.name) }
        var sku by remember(productDialogTarget) { mutableStateOf(productDialogTarget.sku) }
        var seriesName by remember(productDialogTarget) { mutableStateOf(productDialogTarget.series) }
        var seriesId by remember(productDialogTarget) { mutableStateOf(productDialogTarget.seriesId) }
        var charName by remember(productDialogTarget) { mutableStateOf(productDialogTarget.characterName) }
        var priceText by remember(productDialogTarget) { mutableStateOf((productDialogTarget.priceCents / 100).toString()) }
        var stockText by remember(productDialogTarget) { mutableStateOf(productDialogTarget.stock.toString()) }
        AlertDialog(
            onDismissRequest = { editingProduct = null; showNewProductDialog = false },
            title = { Text(if (productDialogTarget.id.isBlank()) "Create Product" else "Edit Product") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true)
                    OutlinedTextField(value = sku, onValueChange = { sku = it }, label = { Text("SKU") }, singleLine = true)
                    OutlinedTextField(value = seriesName, onValueChange = { seriesName = it }, label = { Text("Anime Series") }, singleLine = true)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        animeSeries.take(8).forEach { s ->
                            FilterChip(
                                selected = seriesId == s.id || seriesName.equals(s.name, true),
                                onClick = {
                                    seriesId = s.id
                                    seriesName = s.name
                                },
                                label = { Text(s.name) }
                            )
                        }
                    }
                    OutlinedTextField(value = charName, onValueChange = { charName = it }, label = { Text("Character Name") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = priceText, onValueChange = { priceText = it }, label = { Text("Price ($)") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = stockText, onValueChange = { stockText = it }, label = { Text("Stock") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val priceCents = (priceText.toLongOrNull() ?: 79L) * 100L
                    val stock = stockText.toLongOrNull() ?: 0L
                    onSaveProduct(
                        productDialogTarget.copy(
                            name = name,
                            sku = sku,
                            seriesId = seriesId,
                            series = seriesName,
                            characterName = charName,
                            priceCents = priceCents,
                            stock = stock,
                            active = true
                        )
                    ) {
                        editingProduct = null
                        showNewProductDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingProduct = null; showNewProductDialog = false }) { Text("Cancel") } }
        )
    }

    // Manage Order Status Dialog
    editingOrder?.let { ord ->
        var fStatus by remember(ord.id) { mutableStateOf(FulfillmentStatus.fromCode(ord.fulfillmentStatus)) }
        var pStatus by remember(ord.id) { mutableStateOf(PaymentStatus.fromCode(ord.paymentStatus)) }
        var tracking by remember(ord.id) { mutableStateOf(ord.trackingNumber) }
        AlertDialog(
            onDismissRequest = { editingOrder = null },
            title = { Text("Update ${ord.orderNumber}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Fulfillment", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FulfillmentStatus.entries.forEach { st ->
                            FilterChip(selected = fStatus == st, onClick = { fStatus = st }, label = { Text(st.label) })
                        }
                    }
                    Text("Payment", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PaymentStatus.entries.forEach { st ->
                            FilterChip(selected = pStatus == st, onClick = { pStatus = st }, label = { Text(st.label) })
                        }
                    }
                    OutlinedTextField(value = tracking, onValueChange = { tracking = it }, label = { Text("Tracking Number") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateOrderStatus(ord.id, fStatus, pStatus, tracking)
                    editingOrder = null
                }) { Text("Update") }
            },
            dismissButton = { TextButton(onClick = { editingOrder = null }) { Text("Cancel") } }
        )
    }

    if (showNewCouponDialog) {
        var code by remember { mutableStateOf("") }
        var pct by remember { mutableStateOf("15") }
        AlertDialog(
            onDismissRequest = { showNewCouponDialog = false },
            title = { Text("Create Coupon") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Code (e.g. OTAKU15)") }, singleLine = true)
                    OutlinedTextField(value = pct, onValueChange = { pct = it }, label = { Text("Percent Off") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveCoupon(Coupon(code = code, discountType = CouponType.PERCENT.code, value = pct.toLongOrNull() ?: 10L, minOrderCents = 0L, active = true)) {
                        showNewCouponDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showNewCouponDialog = false }) { Text("Cancel") } }
        )
    }

    if (showNewBannerDialog) {
        var title by remember { mutableStateOf("") }
        var subtitle by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewBannerDialog = false },
            title = { Text("Add Promo Banner") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Banner Title") }, singleLine = true)
                    OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Subtitle") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveBanner(PromoBanner(title = title, subtitle = subtitle, ctaLabel = "Shop Drop", active = true, sortOrder = (banners.size + 1).toLong())) {
                        showNewBannerDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showNewBannerDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun KpiCard(title: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineMedium.copy(color = accent, fontWeight = FontWeight.Bold))
        }
    }
}
