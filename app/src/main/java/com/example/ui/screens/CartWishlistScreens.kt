package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CartItem
import com.example.data.CartPricingSummary
import com.example.data.Product
import com.example.data.ShippingMethod
import com.example.data.WishlistItem
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GradientActionButton
import com.example.ui.components.QuantityStepper
import com.example.ui.components.StatusPill
import com.example.ui.components.resolveDrawableRes
import com.example.ui.theme.EmeraldStock
import com.example.ui.theme.NeonViolet
import com.example.ui.viewmodel.formatPrice

@Composable
fun WishlistScreen(
    wishlistItems: List<WishlistItem>,
    allProducts: List<Product>,
    onExploreShop: () -> Unit,
    onProductClick: (Product) -> Unit,
    onMoveToCart: (Product) -> Unit,
    onRemove: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text("Wishlist", style = MaterialTheme.typography.headlineLarge)
            Text(
                "${wishlistItems.size} saved collectibles",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (wishlistItems.isEmpty()) {
            EmptyStateView(
                icon = Icons.Filled.FavoriteBorder,
                title = "Your wishlist is empty",
                subtitle = "Tap the heart on figures, hoodies, or manga box sets to save them for later.",
                actionLabel = "Browse Store",
                onAction = onExploreShop
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 170.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(wishlistItems, key = { it.id }) { wish ->
                    val matched = allProducts.firstOrNull { it.id == wish.productId } ?: Product(
                        id = wish.productId,
                        name = wish.productName,
                        imageKey = wish.imageKey,
                        priceCents = wish.priceCents,
                        stock = 10
                    )
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onProductClick(matched) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    ) {
                        Column {
                            Image(
                                painter = painterResource(resolveDrawableRes(wish.imageKey)),
                                contentDescription = wish.productName,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp),
                                contentScale = ContentScale.Crop
                            )
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(wish.productName, style = MaterialTheme.typography.titleSmall, maxLines = 2)
                                Text(formatPrice(wish.priceCents), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Button(
                                        onClick = { onMoveToCart(matched) },
                                        modifier = Modifier.weight(1f).height(48.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp)
                                    ) {
                                        Text("Add", style = MaterialTheme.typography.labelLarge)
                                    }
                                    IconButton(onClick = { onRemove(matched) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove from wishlist")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CartScreen(
    cartItems: List<CartItem>,
    pricing: CartPricingSummary,
    shippingMethod: ShippingMethod,
    onExploreShop: () -> Unit,
    onUpdateQuantity: (String, Long) -> Unit,
    onRemoveItem: (String) -> Unit,
    onSelectShipping: (ShippingMethod) -> Unit,
    onApplyCoupon: (String) -> Unit,
    onRemoveCoupon: () -> Unit,
    onProceedCheckout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var couponInput by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text("Shopping Cart", style = MaterialTheme.typography.headlineLarge)
            Text(
                "${cartItems.sumOf { it.quantity }} item(s) synced to cloud",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (cartItems.isEmpty()) {
            EmptyStateView(
                icon = Icons.Filled.ShoppingBag,
                title = "Your cart is empty",
                subtitle = "Explore limited scale figures, manga box sets, and cyberpunk apparel.",
                actionLabel = "Shop Now",
                onAction = onExploreShop
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(cartItems, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(resolveDrawableRes(item.imageKey)),
                                contentDescription = item.productName,
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(item.productName, style = MaterialTheme.typography.titleSmall, maxLines = 2)
                                Text(
                                    "${item.variantLabel} · ${item.sku}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    formatPrice(item.lineTotalCents),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    QuantityStepper(
                                        quantity = item.quantity.toInt(),
                                        onDecrement = { onUpdateQuantity(item.id, item.quantity - 1) },
                                        onIncrement = { onUpdateQuantity(item.id, item.quantity + 1) }
                                    )
                                    IconButton(onClick = { onRemoveItem(item.id) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove item")
                                    }
                                }
                            }
                        }
                    }
                }

                // Coupon box
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Filled.LocalOffer, null, tint = NeonViolet, modifier = Modifier.size(18.dp))
                                Text("Promo Code", style = MaterialTheme.typography.titleSmall)
                                Spacer(Modifier.weight(1f))
                                Text("Try ANIME10, VIP20, FREESHIP", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (pricing.appliedCoupon != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusPill(label = "APPLIED: ${pricing.appliedCoupon.code}", color = EmeraldStock)
                                    TextButton(onClick = onRemoveCoupon) { Text("Remove") }
                                }
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(
                                        value = couponInput,
                                        onValueChange = { couponInput = it },
                                        placeholder = { Text("Enter coupon") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).testTag("coupon_input")
                                    )
                                    OutlinedButton(
                                        onClick = { onApplyCoupon(couponInput) },
                                        modifier = Modifier.height(52.dp).testTag("apply_coupon_button")
                                    ) { Text("Apply") }
                                }
                            }
                        }
                    }
                }

                // Shipping method
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Shipping Estimate", style = MaterialTheme.typography.titleSmall)
                            ShippingMethod.entries.forEach { method ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectShipping(method) }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = shippingMethod == method,
                                        onClick = { onSelectShipping(method) }
                                    )
                                    Column(Modifier.weight(1f)) {
                                        Text(method.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        Text(method.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    val priceLabel = if (method == ShippingMethod.STANDARD && pricing.freeShippingUnlocked) "FREE" else formatPrice(method.costCents)
                                    Text(priceLabel, style = MaterialTheme.typography.labelLarge, color = if (priceLabel == "FREE") EmeraldStock else MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }

                // Summary card
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SummaryRow("Subtotal", formatPrice(pricing.subtotalCents))
                            if (pricing.discountCents > 0L) {
                                SummaryRow("Discount", "-${formatPrice(pricing.discountCents)}", EmeraldStock)
                            }
                            SummaryRow("Shipping", if (pricing.shippingCents == 0L) "FREE" else formatPrice(pricing.shippingCents))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Total", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text(formatPrice(pricing.totalCents), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(Modifier.height(4.dp))
                            GradientActionButton(
                                text = "Proceed to Demo Checkout",
                                onClick = onProceedCheckout,
                                modifier = Modifier.fillMaxWidth().testTag("checkout_button")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryRow(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, color = valueColor))
    }
}
