package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Product
import com.example.ui.theme.AmberLowStock
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldStock
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.RoseDiscount
import com.example.ui.viewmodel.formatPrice

fun resolveDrawableRes(imageKey: String): Int = when (imageKey) {
    "img_hero_catalogue" -> R.drawable.img_hero_catalogue
    "img_hero_banner" -> R.drawable.img_hero_banner
    "img_featured_collage" -> R.drawable.img_featured_collage
    "img_feat_naruto" -> R.drawable.img_feat_naruto
    "img_feat_one_piece" -> R.drawable.img_feat_one_piece
    "img_feat_bleach" -> R.drawable.img_feat_bleach
    "img_feat_mha" -> R.drawable.img_feat_mha
    "img_feat_aot" -> R.drawable.img_feat_aot
    "img_feat_dragon_ball" -> R.drawable.img_feat_dragon_ball
    "img_tile_action_figures" -> R.drawable.img_tile_action_figures
    "img_tile_posters" -> R.drawable.img_tile_posters
    "img_tile_manga" -> R.drawable.img_tile_manga
    "img_tile_tshirts" -> R.drawable.img_tile_tshirts
    "img_tile_hoodies" -> R.drawable.img_tile_hoodies
    "img_tile_accessories" -> R.drawable.img_tile_accessories
    "img_tile_cosplay" -> R.drawable.img_tile_cosplay
    "img_tile_home_decor" -> R.drawable.img_tile_home_decor
    "img_cat_action_figures" -> R.drawable.img_cat_action_figures
    "img_cat_statues" -> R.drawable.img_cat_statues
    "img_cat_clothing" -> R.drawable.img_cat_clothing
    "img_cat_posters" -> R.drawable.img_cat_posters
    "img_cat_manga" -> R.drawable.img_cat_manga
    "img_cat_accessories" -> R.drawable.img_cat_accessories
    "img_cat_home_decor" -> R.drawable.img_cat_home_decor
    "img_cat_cosplay" -> R.drawable.img_cat_cosplay
    "img_ser_naruto" -> R.drawable.img_ser_naruto
    "img_ser_one_piece" -> R.drawable.img_ser_one_piece
    "img_ser_dragon_ball" -> R.drawable.img_ser_dragon_ball
    "img_ser_demon_slayer" -> R.drawable.img_ser_demon_slayer
    "img_ser_jujutsu_kaisen" -> R.drawable.img_ser_jujutsu_kaisen
    "img_ser_attack_on_titan" -> R.drawable.img_ser_attack_on_titan
    "img_ser_bleach" -> R.drawable.img_ser_bleach
    "img_ser_solo_leveling" -> R.drawable.img_ser_solo_leveling
    "img_prod_figure" -> R.drawable.img_prod_figure
    "img_prod_apparel" -> R.drawable.img_prod_apparel
    "img_prod_manga" -> R.drawable.img_prod_manga
    "img_prod_decor" -> R.drawable.img_prod_decor
    else -> R.drawable.img_cat_action_figures
}

fun categoryArtworkKey(categoryId: String): String = when (categoryId) {
    "action_figures" -> "img_tile_action_figures"
    "anime_figures" -> "img_cat_action_figures"
    "anime_statues" -> "img_cat_statues"
    "anime_tshirts" -> "img_tile_tshirts"
    "anime_hoodies" -> "img_tile_hoodies"
    "anime_posters" -> "img_tile_posters"
    "manga_books" -> "img_tile_manga"
    "anime_collectibles" -> "img_cat_manga"
    "keychains" -> "img_tile_accessories"
    "anime_accessories" -> "img_cat_accessories"
    "home_lifestyle" -> "img_tile_home_decor"
    "cosplay_accessories" -> "img_tile_cosplay"
    else -> "img_cat_action_figures"
}

fun featuredSeriesBannerKey(seriesId: String, fallbackKey: String): String = when (seriesId.lowercase()) {
    "naruto" -> "img_feat_naruto"
    "one_piece" -> "img_feat_one_piece"
    "bleach" -> "img_feat_bleach"
    "my_hero_academia" -> "img_feat_mha"
    "attack_on_titan" -> "img_feat_aot"
    "dragon_ball" -> "img_feat_dragon_ball"
    else -> fallbackKey
}

@Composable
fun AnimeVerseLogoMark(
    modifier: Modifier = Modifier,
    showText: Boolean = true,
    showTagline: Boolean = false,
    iconSize: Dp = 32.dp
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_animeverse_logo),
            contentDescription = stringResource(id = R.string.cd_brand_logo),
            modifier = Modifier
                .size(iconSize)
                .clip(RoundedCornerShape(10.dp)),
            contentScale = ContentScale.Crop
        )
        if (showText) {
            Column {
                Text(
                    text = "ANIMEVERSE",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp,
                        brush = Brush.linearGradient(listOf(ElectricBlue, NeonViolet))
                    )
                )
                if (showTagline) {
                    Text(
                        text = "YOUR ULTIMATE ANIME STORE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.sp,
                            letterSpacing = 1.1.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun PromoAnnouncementBar(
    text: String = stringResource(R.string.promo_banner_text),
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF0A2540), Color(0xFF231347), Color(0xFF0A2540))
                )
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color(0xFFE0F2FE),
                letterSpacing = 0.7.sp,
                fontWeight = FontWeight.SemiBold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun GradientActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    val brush = if (enabled) {
        Brush.horizontalGradient(listOf(ElectricBlue, NeonViolet))
    } else {
        Brush.horizontalGradient(
            listOf(
                MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            )
        )
    }
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(brush)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = color,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            maxLines = 1
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(
                onClick = onActionClick,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun ProductCard(
    product: Product,
    isWishlisted: Boolean,
    onProductClick: () -> Unit,
    onWishlistToggle: () -> Unit,
    onQuickAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val heartScale by animateFloatAsState(
        targetValue = if (isWishlisted) 1.18f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "wishlist_scale"
    )
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}")
            .clickable(onClick = onProductClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.15f)
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            ) {
                Image(
                    painter = painterResource(id = resolveDrawableRes(product.imageKey)),
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // Top badges
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (product.hasDiscount) {
                        StatusPill(label = "-${product.discountPercent}%", color = RoseDiscount)
                    } else if (product.limitedEdition) {
                        StatusPill(label = "LIMITED", color = NeonViolet)
                    } else if (product.upcoming) {
                        StatusPill(label = "PRE-ORDER", color = ElectricBlue)
                    }
                }
                // Wishlist button (48dp touch target)
                IconButton(
                    onClick = onWishlistToggle,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("wishlist_btn_${product.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = stringResource(
                                if (isWishlisted) R.string.cd_remove_wishlist else R.string.cd_add_wishlist
                            ),
                            tint = if (isWishlisted) RoseDiscount else Color.White,
                            modifier = Modifier
                                .size(18.dp)
                                .scale(heartScale)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (product.characterName.isNotBlank())
                        "${product.series.uppercase()} · ${product.characterName}"
                    else
                        product.series.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = AmberLowStock,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${product.rating}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "(${product.reviewCount})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.weight(1f))
                    val stockColor = when {
                        product.stock <= 0L -> AmberLowStock
                        product.stock <= 7L -> AmberLowStock
                        else -> EmeraldStock
                    }
                    Text(
                        text = when {
                            product.stock <= 0L -> "Pre-Order"
                            product.stock <= 7L -> "${product.stock} left"
                            else -> "In Stock"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(color = stockColor)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = formatPrice(product.effectivePriceCents),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    if (product.hasDiscount) {
                        Text(
                            text = formatPrice(product.priceCents),
                            style = MaterialTheme.typography.labelSmall.copy(
                                textDecoration = TextDecoration.LineThrough,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (product.stock > 0L)
                                Brush.horizontalGradient(listOf(NeonViolet, ElectricBlue))
                            else
                                Brush.horizontalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                    )
                                )
                        )
                        .clickable(enabled = product.stock > 0L, onClick = onQuickAdd)
                        .testTag("quick_add_${product.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ShoppingBag,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (product.stock > 0L) "Add to Cart" else "Pre-Order",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuantityStepper(
    quantity: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onDecrement) {
                Icon(
                    imageVector = Icons.Filled.Remove,
                    contentDescription = "Decrease quantity",
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = quantity.toString(),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            IconButton(onClick = onIncrement) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Increase quantity",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(34.dp)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text(actionLabel)
            }
        }
    }
}
