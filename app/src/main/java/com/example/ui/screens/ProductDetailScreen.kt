package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.Product
import com.example.data.ProductReview
import com.example.ui.components.GradientActionButton
import com.example.ui.components.ProductCard
import com.example.ui.components.QuantityStepper
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.resolveDrawableRes
import com.example.ui.theme.AmberLowStock
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldStock
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.RoseDiscount
import com.example.ui.viewmodel.formatPrice

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductDetailScreen(
    product: Product,
    relatedProducts: List<Product>,
    reviews: List<ProductReview>,
    isWishlisted: Boolean,
    wishlistIds: Set<String>,
    onBack: () -> Unit,
    onAddToCart: (Product, String, Long) -> Unit,
    onBuyNow: (Product, String, Long) -> Unit,
    onWishlistToggle: (Product) -> Unit,
    onSubmitReview: (String, Int, String, String, () -> Unit) -> Unit,
    onProductClick: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var selectedVariant by remember(product.id) {
        mutableStateOf(product.variantOptions.firstOrNull() ?: "Standard Edition")
    }
    var quantity by remember(product.id) { mutableIntStateOf(1) }
    var showZoomDialog by remember { mutableStateOf(false) }
    var showReviewDialog by remember { mutableStateOf(false) }

    // Multi-angle gallery list reusing bundled high-res catalogue artwork cleanly
    val galleryKeys = remember(product.imageKey, product.categoryId) {
        listOf(product.imageKey, com.example.ui.components.categoryArtworkKey(product.categoryId), "img_hero_catalogue").distinct()
    }
    var activeImageKey by remember(product.id) { mutableStateOf(product.imageKey) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Gallery Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp)
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            ) {
                Image(
                    painter = painterResource(id = resolveDrawableRes(activeImageKey)),
                    contentDescription = product.name,
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { showZoomDialog = true },
                    contentScale = ContentScale.Crop
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.55f))
                            .testTag("pdp_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = Color.White
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = { showZoomDialog = true },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.55f))
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ZoomIn,
                                contentDescription = stringResource(R.string.cd_zoom_image),
                                tint = Color.White
                            )
                        }
                        IconButton(
                            onClick = { onWishlistToggle(product) },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.55f))
                                .testTag("pdp_wishlist_button")
                        ) {
                            Icon(
                                imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = stringResource(R.string.cd_add_wishlist),
                                tint = if (isWishlisted) RoseDiscount else Color.White
                            )
                        }
                    }
                }
            }
        }

        // Thumbnails strip
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(galleryKeys) { key ->
                    val selected = key == activeImageKey
                    Image(
                        painter = painterResource(id = resolveDrawableRes(key)),
                        contentDescription = null,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { activeImageKey = key }
                            .then(
                                if (selected) Modifier.background(ElectricBlue).padding(2.dp)
                                else Modifier
                            ),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }

        // Core Product Details
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusPill(label = product.series.uppercase(), color = ElectricBlue)
                    if (product.limitedEdition) {
                        StatusPill(label = "LIMITED EDITION", color = NeonViolet)
                    }
                    if (product.hasDiscount) {
                        StatusPill(label = "-${product.discountPercent}%", color = RoseDiscount)
                    }
                }

                Text(
                    text = product.name,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "SKU: ${product.sku}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text("·", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Icon(Icons.Filled.Star, null, tint = AmberLowStock, modifier = Modifier.size(16.dp))
                    Text(
                        text = "${product.rating} (${product.reviewCount + reviews.size})",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = formatPrice(product.effectivePriceCents),
                        style = MaterialTheme.typography.displayMedium.copy(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    if (product.hasDiscount) {
                        Text(
                            text = formatPrice(product.priceCents),
                            style = MaterialTheme.typography.titleMedium.copy(
                                textDecoration = TextDecoration.LineThrough,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                }

                val stockText = when {
                    product.stock <= 0L -> "Out of Stock / Upcoming Pre-Order"
                    product.stock <= 7L -> "Low Stock — Only ${product.stock} remaining"
                    else -> "In Stock (${product.stock} units ready to ship)"
                }
                Text(
                    text = stockText,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (product.stock > 7L) EmeraldStock else AmberLowStock
                )
            }
        }

        // Variants & Quantity
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Select Edition / Size / Color", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    product.variantOptions.forEach { variant ->
                        FilterChip(
                            selected = selectedVariant == variant,
                            onClick = { selectedVariant = variant },
                            label = { Text(variant) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Quantity", style = MaterialTheme.typography.titleMedium)
                    QuantityStepper(
                        quantity = quantity,
                        onDecrement = { if (quantity > 1) quantity-- },
                        onIncrement = {
                            val maxStock = product.stock.coerceAtLeast(1L).coerceAtMost(20L).toInt()
                            if (quantity < maxStock) quantity++
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onAddToCart(product, selectedVariant, quantity.toLong()) },
                        enabled = product.stock > 0L,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("pdp_add_to_cart_button")
                    ) {
                        Text("Add to Cart")
                    }
                    GradientActionButton(
                        text = if (product.stock > 0L) "Buy Now" else "Pre-Order",
                        onClick = { onBuyNow(product, selectedVariant, quantity.toLong()) },
                        enabled = product.stock > 0L,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pdp_buy_now_button")
                    )
                }
            }
        }

        // Description & Specs
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Overview", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = product.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    Text("Specifications", style = MaterialTheme.typography.titleMedium)
                    SpecRow("Franchise / Series", product.series)
                    SpecRow("Character", product.characterName.ifBlank { "Original Character" })
                    SpecRow("Brand", product.brand.ifBlank { "AnimeVerse Studio" })
                    SpecRow("Edition", product.edition.ifBlank { "Standard" })
                    SpecRow("Type", product.productType.ifBlank { "Collectible" })
                    SpecRow("SKU", product.sku)
                    SpecRow("Selected Variant", selectedVariant)
                }
            }
        }

        // Shipping & Returns Info
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.LocalShipping, null, tint = ElectricBlue, modifier = Modifier.size(18.dp))
                        Text("Shipping", style = MaterialTheme.typography.titleSmall)
                        Text("Free Standard over $50. Armored foam packaging.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Filled.Replay, null, tint = NeonViolet, modifier = Modifier.size(18.dp))
                        Text("Returns", style = MaterialTheme.typography.titleSmall)
                        Text("30-day unopened return guarantee on collectibles.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Reviews Section
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Customer Reviews (${reviews.size})", style = MaterialTheme.typography.headlineMedium)
                    TextButton(onClick = { showReviewDialog = true }) { Text("Write Review") }
                }
                if (reviews.isEmpty()) {
                    Text(
                        text = "No cloud reviews yet for this product. Be the first collector to review it!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    reviews.forEach { rev ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text(rev.authorName, style = MaterialTheme.typography.titleSmall)
                                    Row {
                                        repeat(rev.rating.toInt()) {
                                            Icon(Icons.Filled.Star, null, tint = AmberLowStock, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }
                                Text(rev.title, style = MaterialTheme.typography.titleMedium)
                                Text(rev.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Related Products
        if (relatedProducts.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Related Merchandise", modifier = Modifier.padding(horizontal = 16.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(relatedProducts, key = { it.id }) { rel ->
                            ProductCard(
                                product = rel,
                                isWishlisted = wishlistIds.contains(rel.id),
                                onProductClick = { onProductClick(rel) },
                                onWishlistToggle = { onWishlistToggle(rel) },
                                onQuickAdd = { onAddToCart(rel, rel.variantOptions.firstOrNull() ?: "Standard", 1L) },
                                modifier = Modifier.width(180.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Pinch-to-Zoom Dialog
    if (showZoomDialog) {
        Dialog(
            onDismissRequest = { showZoomDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            var scale by remember { mutableFloatStateOf(1f) }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.95f))
                    .pointerInput(Unit) {
                        detectTransformGestures { _, _, zoom, _ ->
                            scale = (scale * zoom).coerceIn(1f, 3.5f)
                        }
                    }
            ) {
                Image(
                    painter = painterResource(resolveDrawableRes(activeImageKey)),
                    contentDescription = product.name,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(scaleX = scale, scaleY = scale),
                    contentScale = ContentScale.Fit
                )
                IconButton(
                    onClick = { showZoomDialog = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close zoom", tint = Color.White)
                }
            }
        }
    }

    // Write Review Dialog
    if (showReviewDialog) {
        var revRating by remember { mutableIntStateOf(5) }
        var revTitle by remember { mutableStateOf("") }
        var revBody by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            title = { Text("Write a Review") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        (1..5).forEach { s ->
                            IconButton(onClick = { revRating = s }) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = "Rate $s stars",
                                    tint = if (s <= revRating) AmberLowStock else MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = revTitle,
                        onValueChange = { revTitle = it },
                        label = { Text("Headline") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = revBody,
                        onValueChange = { revBody = it },
                        label = { Text("Share your thoughts") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSubmitReview(product.id, revRating, revTitle, revBody) {
                        showReviewDialog = false
                    }
                }) { Text("Post Review") }
            },
            dismissButton = {
                TextButton(onClick = { showReviewDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
    }
}
