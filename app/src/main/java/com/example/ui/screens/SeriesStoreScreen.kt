package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AnimeCharacter
import com.example.data.AnimeSeries
import com.example.data.Category
import com.example.data.Product
import com.example.data.SortOption
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ProductCard
import com.example.ui.components.StatusPill
import com.example.ui.components.resolveDrawableRes
import com.example.ui.theme.AmberLowStock

@Composable
fun SeriesStoreScreen(
    series: AnimeSeries,
    allSeries: List<AnimeSeries>,
    allProducts: List<Product>,
    seriesCharacters: List<AnimeCharacter>,
    categories: List<Category>,
    wishlistIds: Set<String>,
    onBack: () -> Unit,
    onSwitchSeries: (AnimeSeries) -> Unit,
    onProductClick: (Product) -> Unit,
    onWishlistToggle: (Product) -> Unit,
    onQuickAdd: (Product) -> Unit,
    onBrowseAllShop: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val accent = remember(series.accentColorHex) { parseSeriesAccent(series.accentColorHex) }
    var selectedCharacter by remember(series.id) { mutableStateOf<String?>(null) }
    var selectedCategoryId by remember(series.id) { mutableStateOf<String?>(null) }
    var inStockOnly by remember(series.id) { mutableStateOf(false) }
    var sortOption by remember(series.id) { mutableStateOf(SortOption.POPULARITY) }
    var showSortMenu by remember { mutableStateOf(false) }

    val seriesProducts = remember(allProducts, series.id, series.name) {
        allProducts.filter { p ->
            p.seriesId.equals(series.id, ignoreCase = true) ||
                p.series.equals(series.name, ignoreCase = true)
        }
    }

    val availableCharacters = remember(seriesCharacters, seriesProducts) {
        (seriesCharacters.map { it.name } + seriesProducts.map { it.characterName })
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
    }

    val availableCategories = remember(categories, seriesProducts) {
        val catIds = seriesProducts.map { it.categoryId }.toSet()
        categories.filter { it.id in catIds }
    }

    val filtered = remember(seriesProducts, selectedCharacter, selectedCategoryId, inStockOnly, sortOption) {
        val matched = seriesProducts.filter { p ->
            val chOk = selectedCharacter == null || p.characterName.equals(selectedCharacter, ignoreCase = true)
            val catOk = selectedCategoryId == null || p.categoryId == selectedCategoryId
            val stockOk = !inStockOnly || p.stock > 0L
            chOk && catOk && stockOk
        }
        when (sortOption) {
            SortOption.POPULARITY -> matched.sortedByDescending { it.reviewCount }
            SortOption.NEWEST -> matched.sortedByDescending { it.newArrival }
            SortOption.PRICE_LOW_HIGH -> matched.sortedBy { it.effectivePriceCents }
            SortOption.PRICE_HIGH_LOW -> matched.sortedByDescending { it.effectivePriceCents }
            SortOption.HIGHEST_RATED -> matched.sortedByDescending { it.rating }
        }
    }

    val otherSeries = remember(allSeries, series.id) {
        allSeries.filter { it.id != series.id }.take(10)
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 168.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Series Hero Banner
        item(span = { GridItemSpan(maxLineSpan) }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            ) {
                Image(
                    painter = painterResource(id = resolveDrawableRes(com.example.ui.components.featuredSeriesBannerKey(series.id, series.imageKey))),
                    contentDescription = "${series.name} banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF080A12).copy(alpha = 0.55f),
                                    Color(0xFF080A12).copy(alpha = 0.94f)
                                )
                            )
                        )
                )
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .padding(12.dp)
                        .align(Alignment.TopStart)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .testTag("series_store_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = Color.White
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(label = series.genre.uppercase(), color = accent)
                        StatusPill(label = "DEMO STORE", color = AmberLowStock)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Star, null, tint = AmberLowStock, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "${series.rating}",
                                style = MaterialTheme.typography.labelLarge.copy(color = Color.White)
                            )
                        }
                    }
                    Text(
                        text = "${series.name} Store",
                        style = MaterialTheme.typography.displaySmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = series.description.ifBlank { series.tagline },
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFCBD5E1)),
                        maxLines = 2
                    )
                }
            }
        }

        // Character filters
        if (availableCharacters.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Filter by Character",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = selectedCharacter == null,
                                onClick = { selectedCharacter = null },
                                label = { Text("All Characters") }
                            )
                        }
                        items(availableCharacters, key = { it }) { ch ->
                            FilterChip(
                                selected = selectedCharacter == ch,
                                onClick = { selectedCharacter = if (selectedCharacter == ch) null else ch },
                                label = { Text(ch) }
                            )
                        }
                    }
                }
            }
        }

        // Category pills + Sort & Stock controls
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (availableCategories.isNotEmpty()) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = selectedCategoryId == null,
                                onClick = { selectedCategoryId = null },
                                label = { Text("All Merch (${seriesProducts.size})") }
                            )
                        }
                        items(availableCategories, key = { it.id }) { cat ->
                            FilterChip(
                                selected = selectedCategoryId == cat.id,
                                onClick = { selectedCategoryId = if (selectedCategoryId == cat.id) null else cat.id },
                                label = { Text(cat.name) }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${filtered.size} item${if (filtered.size == 1) "" else "s"}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("In Stock", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Switch(checked = inStockOnly, onCheckedChange = { inStockOnly = it })
                        Box {
                            IconButton(onClick = { showSortMenu = true }) {
                                Icon(Icons.Filled.Sort, contentDescription = "Sort series products")
                            }
                            DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                                SortOption.entries.forEach { opt ->
                                    DropdownMenuItem(
                                        text = { Text(opt.label) },
                                        onClick = {
                                            sortOption = opt
                                            showSortMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Products Grid
        if (filtered.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                EmptyStateView(
                    icon = Icons.Filled.Inventory2,
                    title = "No matching ${series.name} merch",
                    subtitle = "Admins can add unlimited items for ${series.name} in the Admin Dashboard.",
                    actionLabel = if (selectedCharacter != null || selectedCategoryId != null || inStockOnly) "Clear Filters" else "Browse Full Catalog",
                    onAction = {
                        if (selectedCharacter != null || selectedCategoryId != null || inStockOnly) {
                            selectedCharacter = null
                            selectedCategoryId = null
                            inStockOnly = false
                        } else {
                            onBrowseAllShop()
                        }
                    }
                )
            }
        } else {
            items(filtered, key = { it.id }) { product ->
                Box(modifier = Modifier.padding(horizontal = 8.dp)) {
                    ProductCard(
                        product = product,
                        isWishlisted = wishlistIds.contains(product.id),
                        onProductClick = { onProductClick(product) },
                        onWishlistToggle = { onWishlistToggle(product) },
                        onQuickAdd = { onQuickAdd(product) }
                    )
                }
            }
        }

        // More Anime Series switcher
        if (otherSeries.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Explore More Anime Series",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(otherSeries, key = { it.id }) { s ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                onClick = { onSwitchSeries(s) }
                            ) {
                                Text(
                                    text = s.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
