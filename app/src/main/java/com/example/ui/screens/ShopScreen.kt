package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.data.CatalogFilter
import com.example.data.Category
import com.example.data.DemoCatalogSeed
import com.example.data.Product
import com.example.data.SortOption
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ProductCard
import com.example.ui.components.resolveDrawableRes
import com.example.ui.viewmodel.formatPrice

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ShopScreen(
    allProducts: List<Product>,
    filteredProducts: List<Product>,
    categories: List<Category>,
    searchQuery: String,
    searchHistory: List<String>,
    filter: CatalogFilter,
    wishlistIds: Set<String>,
    onSearchQueryChange: (String) -> Unit,
    onCommitSearch: (String) -> Unit,
    onClearSearchHistory: () -> Unit,
    onUpdateFilter: ((CatalogFilter) -> CatalogFilter) -> Unit,
    onResetFilters: () -> Unit,
    onProductClick: (Product) -> Unit,
    onWishlistToggle: (Product) -> Unit,
    onQuickAdd: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    var showFiltersSheet by remember { mutableStateOf(false) }
    var showSortSheet by remember { mutableStateOf(false) }
    var searchFocused by remember { mutableStateOf(false) }
    var quickViewProduct by remember { mutableStateOf<Product?>(null) }

    val autocompleteSuggestions = remember(searchQuery, allProducts) {
        val q = searchQuery.trim().lowercase()
        if (q.length < 2) emptyList()
        else {
            buildList {
                allProducts.forEach { p ->
                    if (p.name.lowercase().contains(q)) add(p.name)
                    if (p.series.lowercase().contains(q)) add(p.series)
                    if (p.characterName.lowercase().contains(q)) add(p.characterName)
                    if (p.sku.lowercase().contains(q)) add(p.sku)
                }
            }.distinct().take(5)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header + Search
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Catalog",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${filteredProducts.size} items available",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row {
                    IconButton(
                        onClick = { showSortSheet = true },
                        modifier = Modifier.testTag("shop_sort_button")
                    ) {
                        Icon(Icons.Filled.Sort, contentDescription = "Sort products")
                    }
                    IconButton(
                        onClick = { showFiltersSheet = true },
                        modifier = Modifier.testTag("shop_filter_button")
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = "Filter products")
                    }
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    onSearchQueryChange(it)
                    searchFocused = true
                },
                placeholder = { Text("Search name, series, character, SKU...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = {
                            onSearchQueryChange("")
                            searchFocused = false
                        }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    onCommitSearch(searchQuery)
                    searchFocused = false
                    focusManager.clearFocus()
                }),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shop_search_input")
            )

            // Autocomplete & search history dropdown
            AnimatedVisibility(visible = searchFocused && (autocompleteSuggestions.isNotEmpty() || (searchQuery.isBlank() && searchHistory.isNotEmpty()))) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        if (autocompleteSuggestions.isNotEmpty()) {
                            autocompleteSuggestions.forEach { sug ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onCommitSearch(sug)
                                            searchFocused = false
                                            focusManager.clearFocus()
                                        }
                                        .padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Filled.Search, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                    Text(sug, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Recent Searches", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                TextButton(onClick = onClearSearchHistory) { Text("Clear") }
                            }
                            searchHistory.forEach { h ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onCommitSearch(h)
                                            searchFocused = false
                                            focusManager.clearFocus()
                                        }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Filled.History, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(h, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Category pills
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = filter.categoryId == null && filter.collectionTag == null,
                    onClick = { onUpdateFilter { it.copy(categoryId = null, collectionTag = null) } },
                    label = { Text("All") }
                )
            }
            items(categories, key = { it.id }) { cat ->
                FilterChip(
                    selected = filter.categoryId == cat.id,
                    onClick = {
                        onUpdateFilter {
                            it.copy(
                                categoryId = if (it.categoryId == cat.id) null else cat.id,
                                collectionTag = null
                            )
                        }
                    },
                    label = { Text(cat.name) }
                )
            }
        }

        // Active filter chips indicator
        if (filter.series != null || filter.seriesId != null || filter.characterName != null || filter.brand != null || filter.edition != null || filter.productType != null || filter.inStockOnly || filter.collectionTag != null || filter.minRating > 0.0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Sorted by ${filter.sortOption.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = onResetFilters) { Text("Reset filters") }
            }
        }

        Spacer(Modifier.height(4.dp))

        if (filteredProducts.isEmpty()) {
            EmptyStateView(
                icon = Icons.Filled.SearchOff,
                title = "No matching items",
                subtitle = "Try clearing filters or searching by series like Neon Ronin or Starfall.",
                actionLabel = "Reset Filters",
                onAction = onResetFilters
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 168.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredProducts, key = { it.id }) { product ->
                    ProductCard(
                        product = product,
                        isWishlisted = wishlistIds.contains(product.id),
                        onProductClick = { onProductClick(product) },
                        onWishlistToggle = { onWishlistToggle(product) },
                        onQuickAdd = { quickViewProduct = product }
                    )
                }
            }
        }
    }

    // Quick View Bottom Sheet
    quickViewProduct?.let { prod ->
        ModalBottomSheet(onDismissRequest = { quickViewProduct = null }) {
            var chosenVariant by remember(prod.id) { mutableStateOf(prod.variantOptions.firstOrNull() ?: "Standard Edition") }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(resolveDrawableRes(prod.imageKey)),
                        contentDescription = prod.name,
                        modifier = Modifier
                            .size(88.dp)
                            .clip(RoundedCornerShape(14.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(prod.series.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text(prod.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(formatPrice(prod.effectivePriceCents), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    }
                }
                Text("Select Edition / Size", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    prod.variantOptions.forEach { opt ->
                        FilterChip(
                            selected = chosenVariant == opt,
                            onClick = { chosenVariant = opt },
                            label = { Text(opt) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            quickViewProduct = null
                            onProductClick(prod)
                        },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Full Details")
                    }
                    Button(
                        onClick = {
                            onQuickAdd(prod)
                            quickViewProduct = null
                        },
                        enabled = prod.stock > 0L,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(if (prod.stock > 0L) "Add to Cart" else "Pre-Order")
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Sort Modal
    if (showSortSheet) {
        ModalBottomSheet(onDismissRequest = { showSortSheet = false }) {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                Text("Sort Catalog", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(12.dp))
                SortOption.entries.forEach { opt ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onUpdateFilter { it.copy(sortOption = opt) }
                                showSortSheet = false
                            }
                            .padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = opt.label,
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (filter.sortOption == opt) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                        if (filter.sortOption == opt) {
                            Text("ACTIVE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Filter Modal
    if (showFiltersSheet) {
        ModalBottomSheet(onDismissRequest = { showFiltersSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Filter Merchandise", style = MaterialTheme.typography.headlineMedium)

                val dynamicSeries = remember(allProducts) {
                    (DemoCatalogSeed.seriesList + allProducts.map { it.series }).filter { it.isNotBlank() }.distinct().sorted()
                }
                val dynamicBrands = remember(allProducts) {
                    allProducts.map { it.brand }.filter { it.isNotBlank() }.distinct().sorted()
                }
                val dynamicEditions = remember(allProducts) {
                    allProducts.map { it.edition }.filter { it.isNotBlank() }.distinct().sorted()
                }

                Text("Anime Series", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = filter.series == null,
                        onClick = { onUpdateFilter { it.copy(series = null, seriesId = null) } },
                        label = { Text("Any Series") }
                    )
                    dynamicSeries.forEach { series ->
                        FilterChip(
                            selected = filter.series == series,
                            onClick = { onUpdateFilter { it.copy(series = if (it.series == series) null else series, seriesId = null) } },
                            label = { Text(series) }
                        )
                    }
                }

                if (dynamicEditions.isNotEmpty()) {
                    Text("Edition", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = filter.edition == null,
                            onClick = { onUpdateFilter { it.copy(edition = null) } },
                            label = { Text("All") }
                        )
                        dynamicEditions.forEach { ed ->
                            FilterChip(
                                selected = filter.edition == ed,
                                onClick = { onUpdateFilter { it.copy(edition = if (it.edition == ed) null else ed) } },
                                label = { Text(ed) }
                            )
                        }
                    }
                }

                if (dynamicBrands.isNotEmpty()) {
                    Text("Brand / Studio", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = filter.brand == null,
                            onClick = { onUpdateFilter { it.copy(brand = null) } },
                            label = { Text("All") }
                        )
                        dynamicBrands.forEach { br ->
                            FilterChip(
                                selected = filter.brand == br,
                                onClick = { onUpdateFilter { it.copy(brand = if (it.brand == br) null else br) } },
                                label = { Text(br) }
                            )
                        }
                    }
                }

                Text("Max Price: ${formatPrice(filter.maxPriceCents)}", style = MaterialTheme.typography.titleSmall)
                Slider(
                    value = filter.maxPriceCents.toFloat(),
                    onValueChange = { v -> onUpdateFilter { it.copy(maxPriceCents = v.toLong()) } },
                    valueRange = 2000f..50000f
                )

                Text("Minimum Rating", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0.0 to "All", 4.5 to "4.5+", 4.8 to "4.8+").forEach { (valRating, label) ->
                        FilterChip(
                            selected = filter.minRating == valRating,
                            onClick = { onUpdateFilter { it.copy(minRating = valRating) } },
                            label = { Text(label) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("In Stock Only", style = MaterialTheme.typography.titleSmall)
                    Switch(
                        checked = filter.inStockOnly,
                        onCheckedChange = { checked -> onUpdateFilter { it.copy(inStockOnly = checked) } }
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            onResetFilters()
                            showFiltersSheet = false
                        },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Clear All") }
                    Button(
                        onClick = { showFiltersSheet = false },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Apply (${filteredProducts.size})") }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
