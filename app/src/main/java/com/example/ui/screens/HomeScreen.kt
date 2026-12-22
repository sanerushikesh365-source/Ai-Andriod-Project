package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Toys
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AnimeSeries
import com.example.data.Category
import com.example.data.DemoCatalogSeed
import com.example.data.Product
import com.example.data.PromoBanner
import com.example.ui.components.AnimeVerseLogoMark
import com.example.ui.components.GradientActionButton
import com.example.ui.components.ProductCard
import com.example.ui.components.PromoAnnouncementBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.categoryArtworkKey
import com.example.ui.components.featuredSeriesBannerKey
import com.example.ui.components.resolveDrawableRes
import com.example.ui.theme.AmberLowStock
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldStock
import com.example.ui.theme.NeonViolet

@Composable
fun HomeScreen(
    products: List<Product>,
    categories: List<Category>,
    animeSeries: List<AnimeSeries>,
    banners: List<PromoBanner>,
    wishlistIds: Set<String>,
    isUsingDemoCatalog: Boolean,
    darkMode: Boolean,
    newsletterEmail: String?,
    onToggleTheme: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenWishlist: () -> Unit,
    onOpenAllSeries: () -> Unit,
    onOpenSeries: (AnimeSeries) -> Unit,
    onOpenCategory: (String) -> Unit,
    onOpenCollection: (String) -> Unit,
    onProductClick: (Product) -> Unit,
    onWishlistToggle: (Product) -> Unit,
    onQuickAdd: (Product) -> Unit,
    onSubscribeNewsletter: (String) -> Unit,
    onOpenSupportSheet: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val featured = remember(products) { products.filter { it.featured }.ifEmpty { products.take(6) } }
    val actionFigures = remember(products) { products.filter { it.categoryId in setOf("action_figures", "anime_figures", "anime_statues") } }
    val apparel = remember(products) { products.filter { it.categoryId in setOf("anime_tshirts", "anime_hoodies") } }
    val mangaAndArt = remember(products) { products.filter { it.categoryId in setOf("manga_books", "anime_collectibles") } }
    val postersAndDecor = remember(products) { products.filter { it.categoryId in setOf("anime_posters", "keychains", "home_lifestyle", "anime_accessories") } }
    val trending = remember(products) { products.filter { it.trending }.ifEmpty { products.take(6) } }
    val bestSellers = remember(products) { products.filter { it.bestSeller }.ifEmpty { products.take(6) } }
    val newArrivals = remember(products) { products.filter { it.newArrival }.ifEmpty { products.take(6) } }
    val limited = remember(products) { products.filter { it.limitedEdition } }
    val upcoming = remember(products) { products.filter { it.upcoming } }
    val topSeries = remember(animeSeries) {
        animeSeries.filter { it.featured }.ifEmpty { animeSeries }.take(5)
    }
    val heroBanner = banners.firstOrNull() ?: DemoCatalogSeed.banners.first()

    var emailInput by remember { mutableStateOf(newsletterEmail ?: "") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Promo announcement bar (Free Shipping over $50 | Code: ANIME10)
        item {
            PromoAnnouncementBar()
        }

        // 2. Brand header with Tagline, Search, Wishlist Badge & Theme Toggle
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AnimeVerseLogoMark(iconSize = 34.dp, showTagline = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenSearch,
                        modifier = Modifier.testTag("home_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = stringResource(R.string.cd_search),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    IconButton(
                        onClick = onOpenWishlist,
                        modifier = Modifier.testTag("home_wishlist_button")
                    ) {
                        if (wishlistIds.isNotEmpty()) {
                            BadgedBox(badge = { Badge { Text("${wishlistIds.size}") } }) {
                                Icon(Icons.Filled.FavoriteBorder, contentDescription = "Wishlist")
                            }
                        } else {
                            Icon(Icons.Filled.FavoriteBorder, contentDescription = "Wishlist")
                        }
                    }
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.testTag("theme_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (darkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = stringResource(R.string.cd_toggle_theme),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
        }

        // 3. Quick Navigation Strip (like PDF visual reference navbar)
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val navItems = listOf(
                    "Anime Series" to onOpenAllSeries,
                    "New Arrivals" to { onOpenCollection("new_arrival") },
                    "Best Sellers" to { onOpenCollection("best_seller") },
                    "Pre-Orders" to { onOpenCollection("upcoming") },
                    "Special Offers" to { onOpenCollection("sale") },
                    "Limited" to { onOpenCollection("limited") }
                )
                items(navItems, key = { it.first }) { (label, action) ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        onClick = action
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        if (isUsingDemoCatalog) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = ElectricBlue.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = stringResource(R.string.demo_catalog_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // 4. Cinematic Hero Banner matching PDF visual concept
        item {
            HeroBannerCard(
                banner = heroBanner,
                onShopNow = { onOpenCollection("featured") },
                onExploreAnime = onOpenAllSeries,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // 5. Compact Category Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Shop by Category",
                    subtitle = "${categories.size} curated anime & manga departments",
                    actionLabel = "View All",
                    onActionClick = { onOpenCollection("") },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(categories, key = { it.id }) { cat ->
                        CategoryTile(category = cat, onClick = { onOpenCategory(cat.id) })
                    }
                }
            }
        }

        // 5b. Featured Anime Series Collage & 6-Franchise Visual Grid
        item {
            FeaturedSeriesCollageCard(
                animeSeries = animeSeries,
                onSeriesClick = onOpenSeries,
                onViewAll = onOpenAllSeries,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // 6. Shop by Anime Series Carousel (25+ franchises!)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Shop by Anime Series",
                    subtitle = "${animeSeries.size} dedicated franchise stores",
                    actionLabel = "View All",
                    onActionClick = onOpenAllSeries,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(animeSeries.take(12), key = { it.id }) { series ->
                        val count = products.count {
                            it.seriesId.equals(series.id, true) || it.series.equals(series.name, true)
                        }
                        HomeSeriesChipCard(
                            series = series,
                            itemCount = count,
                            onClick = { onOpenSeries(series) }
                        )
                    }
                }
            }
        }

        // 7. Featured Products
        item {
            ProductCarouselSection(
                title = "Featured Products",
                subtitle = "Studio centerpieces & fan-favorite drops",
                products = featured,
                wishlistIds = wishlistIds,
                onSeeAll = { onOpenCollection("featured") },
                onProductClick = onProductClick,
                onWishlistToggle = onWishlistToggle,
                onQuickAdd = onQuickAdd
            )
        }

        // 8. Limited Edition Collector's Set Spotlight (Amber accent like PDF reference)
        if (banners.size > 1) {
            item {
                LimitedSpotlightBanner(
                    banner = banners[1],
                    onClick = {
                        val aot = animeSeries.firstOrNull { it.id == "attack_on_titan" }
                        if (aot != null) onOpenSeries(aot) else onOpenCollection("limited")
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // 9. Top Anime Series Ranked Panel (matches right column of visual reference!)
        if (topSeries.isNotEmpty()) {
            item {
                TopAnimeSeriesPanel(
                    seriesList = topSeries,
                    allProducts = products,
                    onSeriesClick = onOpenSeries,
                    onViewAll = onOpenAllSeries,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // 10. Trust Strip (4 cards matching visual reference)
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    TrustMiniCard(Icons.Filled.Security, "Secure Demo", "No card stored", Modifier.weight(1f))
                    TrustMiniCard(Icons.Filled.LocalShipping, "Free Shipping", "Orders over $50", Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    TrustMiniCard(Icons.Filled.Replay, "Easy Returns", "Within 30 days", Modifier.weight(1f))
                    TrustMiniCard(Icons.Filled.SupportAgent, "24/7 Support", "Demo help desk", Modifier.weight(1f))
                }
            }
        }

        // 11. Department Carousels
        if (actionFigures.isNotEmpty()) {
            item {
                ProductCarouselSection(
                    title = "Best-Selling Figures & Statues",
                    subtitle = "Articulated action figures, scale sculpts & resin dioramas",
                    products = actionFigures,
                    wishlistIds = wishlistIds,
                    onSeeAll = { onOpenCategory("action_figures") },
                    onProductClick = onProductClick,
                    onWishlistToggle = onWishlistToggle,
                    onQuickAdd = onQuickAdd
                )
            }
        }

        if (apparel.isNotEmpty()) {
            item {
                ProductCarouselSection(
                    title = "Trending Hoodies & T-Shirts",
                    subtitle = "Heavyweight streetwear & graphic anime tees",
                    products = apparel,
                    wishlistIds = wishlistIds,
                    onSeeAll = { onOpenCategory("anime_hoodies") },
                    onProductClick = onProductClick,
                    onWishlistToggle = onWishlistToggle,
                    onQuickAdd = onQuickAdd
                )
            }
        }

        if (mangaAndArt.isNotEmpty()) {
            item {
                ProductCarouselSection(
                    title = "New Manga & Collectibles",
                    subtitle = "Box sets, omnibuses, artbooks, cards & vinyl OSTs",
                    products = mangaAndArt,
                    wishlistIds = wishlistIds,
                    onSeeAll = { onOpenCategory("manga_books") },
                    onProductClick = onProductClick,
                    onWishlistToggle = onWishlistToggle,
                    onQuickAdd = onQuickAdd
                )
            }
        }

        if (postersAndDecor.isNotEmpty()) {
            item {
                ProductCarouselSection(
                    title = "Posters, Gaming & Decor",
                    subtitle = "Foil prints, LED lamps, desk mats, mugs & keychains",
                    products = postersAndDecor,
                    wishlistIds = wishlistIds,
                    onSeeAll = { onOpenCategory("anime_posters") },
                    onProductClick = onProductClick,
                    onWishlistToggle = onWishlistToggle,
                    onQuickAdd = onQuickAdd
                )
            }
        }

        item {
            ProductCarouselSection(
                title = "Trending Now",
                subtitle = "Most wishlisted across all 25+ series",
                products = trending,
                wishlistIds = wishlistIds,
                onSeeAll = { onOpenCollection("trending") },
                onProductClick = onProductClick,
                onWishlistToggle = onWishlistToggle,
                onQuickAdd = onQuickAdd
            )
        }

        item {
            ProductCarouselSection(
                title = "Best Sellers",
                subtitle = "Top-rated favorites back in stock",
                products = bestSellers,
                wishlistIds = wishlistIds,
                onSeeAll = { onOpenCollection("best_seller") },
                onProductClick = onProductClick,
                onWishlistToggle = onWishlistToggle,
                onQuickAdd = onQuickAdd
            )
        }

        if (limited.isNotEmpty()) {
            item {
                ProductCarouselSection(
                    title = "Limited Edition Collections",
                    subtitle = "Numbered demo runs — once gone, retired",
                    products = limited,
                    wishlistIds = wishlistIds,
                    onSeeAll = { onOpenCollection("limited") },
                    onProductClick = onProductClick,
                    onWishlistToggle = onWishlistToggle,
                    onQuickAdd = onQuickAdd
                )
            }
        }

        if (upcoming.isNotEmpty()) {
            item {
                ProductCarouselSection(
                    title = "Upcoming & Pre-Orders",
                    subtitle = "Preview next season collectible drops",
                    products = upcoming,
                    wishlistIds = wishlistIds,
                    onSeeAll = { onOpenCollection("upcoming") },
                    onProductClick = onProductClick,
                    onWishlistToggle = onWishlistToggle,
                    onQuickAdd = onQuickAdd
                )
            }
        }

        // 12. Customer Reviews
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = "Collector Reviews",
                    subtitle = "Demo community feedback",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(DemoCatalogSeed.testimonials, key = { it.id }) { t ->
                        Card(
                            modifier = Modifier.width(270.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    repeat(t.rating) {
                                        Icon(Icons.Filled.Star, null, tint = AmberLowStock, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Text("\"${t.quote}\"", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(t.author, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Icon(Icons.Filled.CheckCircle, null, tint = EmeraldStock, modifier = Modifier.size(14.dp))
                                    Text(t.badge, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 13. Newsletter & Rich Footer matching visual reference
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(
                    1.dp,
                    Brush.linearGradient(listOf(ElectricBlue.copy(alpha = 0.45f), NeonViolet.copy(alpha = 0.45f)))
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatusPill(label = "NEWSLETTER", color = NeonViolet)
                    Text("Subscribe to drop alerts", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text("Get the latest anime deals, restocks & series launches.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        placeholder = { Text("Enter your email address") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("newsletter_email_input")
                    )
                    Button(
                        onClick = { onSubscribeNewsletter(emailInput) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonViolet),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("newsletter_subscribe_button")
                    ) {
                        Text(if (newsletterEmail != null) "Update Subscription" else "Subscribe", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnimeVerseLogoMark(iconSize = 26.dp, showTagline = true)
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    TextButton(onClick = { onOpenSupportSheet("FAQ") }) { Text("FAQ") }
                    TextButton(onClick = { onOpenSupportSheet("Shipping") }) { Text("Shipping") }
                    TextButton(onClick = { onOpenSupportSheet("Returns") }) { Text("Returns") }
                    TextButton(onClick = { onOpenSupportSheet("Privacy") }) { Text("Privacy") }
                }
                Text(
                    text = "Demo Support: support@animeverse.demo · Not a live store",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "© 2026 AnimeVerse · Demo Merchandise Showcase",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun HeroBannerCard(
    banner: PromoBanner,
    onShopNow: () -> Unit,
    onExploreAnime: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onShopNow),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF0A0F1F),
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(listOf(ElectricBlue.copy(alpha = 0.7f), NeonViolet.copy(alpha = 0.7f)))
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Full uncropped hero artwork banner matching 1536×370 ratio
            Image(
                painter = painterResource(id = resolveDrawableRes(banner.imageKey)),
                contentDescription = stringResource(R.string.cd_hero_banner),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1536f / 370f),
                contentScale = ContentScale.Crop
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF0A1024), Color(0xFF140E2D))
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(label = "25+ ANIME SERIES · DEMO STORE", color = ElectricBlue)
                    Text(
                        text = "Free Shipping \$50+",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldStock,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GradientActionButton(
                        text = banner.ctaLabel,
                        onClick = onShopNow,
                        icon = Icons.Filled.AutoAwesome,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hero_shop_now_button")
                    )
                    OutlinedButton(
                        onClick = onExploreAnime,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("hero_explore_anime_button")
                    ) {
                        Text("Explore Anime", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun LimitedSpotlightBanner(
    banner: PromoBanner,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(152.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, AmberLowStock.copy(alpha = 0.65f))
    ) {
        Box(Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = resolveDrawableRes(banner.imageKey)),
                contentDescription = banner.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0f to Color(0xFF0A0A0F).copy(alpha = 0.96f),
                            0.65f to Color(0xFF1F1606).copy(alpha = 0.78f),
                            1f to Color.Transparent
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Limited Edition",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = AmberLowStock,
                        fontWeight = FontWeight.Bold
                    )
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = banner.title.replace("\n", " "),
                        style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = banner.subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFE2E8F0)),
                        maxLines = 1
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AmberLowStock
                ) {
                    Text(
                        text = "${banner.ctaLabel} →",
                        style = MaterialTheme.typography.labelLarge.copy(color = Color(0xFF0B0B0F), fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FeaturedSeriesCollageCard(
    animeSeries: List<AnimeSeries>,
    onSeriesClick: (AnimeSeries) -> Unit,
    onViewAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val featuredIds = remember {
        listOf(
            "naruto" to "Naruto",
            "one_piece" to "One Piece",
            "bleach" to "Bleach",
            "my_hero_academia" to "My Hero Academia",
            "attack_on_titan" to "Attack on Titan",
            "dragon_ball" to "Dragon Ball"
        )
    }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(
            title = "Featured Anime Series",
            subtitle = "Naruto • One Piece • Bleach • MHA • AOT • Dragon Ball",
            actionLabel = "All Series",
            onActionClick = onViewAll
        )
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onViewAll),
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF0A0F1F),
            border = BorderStroke(
                1.dp,
                Brush.linearGradient(listOf(ElectricBlue.copy(alpha = 0.65f), NeonViolet.copy(alpha = 0.65f)))
            )
        ) {
            Image(
                painter = painterResource(id = resolveDrawableRes("img_featured_collage")),
                contentDescription = "Featured Anime Series collage banner",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1536f / 726f),
                contentScale = ContentScale.Crop
            )
        }
        featuredIds.chunked(2).forEach { rowPair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowPair.forEach { (sid, label) ->
                    val target = animeSeries.firstOrNull { it.id.equals(sid, true) }
                    val imgKey = featuredSeriesBannerKey(sid, "img_feat_naruto")
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(104.dp)
                            .clickable(enabled = target != null) { target?.let(onSeriesClick) }
                            .testTag("featured_series_card_$sid"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.45f))
                    ) {
                        Box(Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(id = resolveDrawableRes(imgKey)),
                                contentDescription = label,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            0f to Color.Transparent,
                                            0.55f to Color.Transparent,
                                            1f to Color(0xFF080A12).copy(alpha = 0.78f)
                                        )
                                    )
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopAnimeSeriesPanel(
    seriesList: List<AnimeSeries>,
    allProducts: List<Product>,
    onSeriesClick: (AnimeSeries) -> Unit,
    onViewAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Top Anime Series", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                TextButton(onClick = onViewAll) {
                    Text("View All →", color = MaterialTheme.colorScheme.primary)
                }
            }
            seriesList.forEachIndexed { idx, s ->
                val count = allProducts.count {
                    it.seriesId.equals(s.id, true) || it.series.equals(s.name, true)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSeriesClick(s) }
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(resolveDrawableRes(s.imageKey)),
                        contentDescription = s.name,
                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Column(Modifier.weight(1f)) {
                        Text(s.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Filled.Star, null, tint = AmberLowStock, modifier = Modifier.size(13.dp))
                            Text("${s.rating}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text("· $count item${if (count == 1) "" else "s"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                }
                if (idx < seriesList.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                }
            }
        }
    }
}

@Composable
private fun HomeSeriesChipCard(
    series: AnimeSeries,
    itemCount: Int,
    onClick: () -> Unit
) {
    val accent = remember(series.accentColorHex) { parseSeriesAccent(series.accentColorHex) }
    Surface(
        modifier = Modifier
            .width(142.dp)
            .clickable(onClick = onClick)
            .testTag("home_series_${series.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column {
            Box(Modifier.fillMaxWidth().height(112.dp)) {
                Image(
                    painter = painterResource(resolveDrawableRes(series.imageKey)),
                    contentDescription = series.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.62f to Color.Transparent,
                            1f to Color(0xFF080A12).copy(alpha = 0.88f)
                        )
                    )
                )
                Text(
                    text = series.genre,
                    style = MaterialTheme.typography.labelSmall.copy(color = accent, fontWeight = FontWeight.Bold),
                    modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
                )
            }
            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = series.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$itemCount merch item${if (itemCount == 1) "" else "s"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun TrustMiniCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
    }
}

private fun categoryIconFor(iconKey: String): ImageVector = when (iconKey) {
    "figure", "action", "statue" -> Icons.Filled.Toys
    "tshirt", "hoodie", "cosplay" -> Icons.Filled.Style
    "manga" -> Icons.Filled.MenuBook
    "poster", "collectible" -> Icons.Filled.Palette
    else -> Icons.Filled.AutoAwesome
}

@Composable
private fun CategoryTile(
    category: Category,
    onClick: () -> Unit
) {
    val artworkKey = remember(category.id) { categoryArtworkKey(category.id) }
    Surface(
        modifier = Modifier
            .width(120.dp)
            .clickable(onClick = onClick)
            .testTag("category_tile_${category.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.45f))
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
            ) {
                Image(
                    painter = painterResource(id = resolveDrawableRes(artworkKey)),
                    contentDescription = category.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                0.68f to Color.Transparent,
                                1f to Color(0xFF080A12).copy(alpha = 0.72f)
                            )
                        )
                )
            }
            Text(
                text = category.name,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp)
            )
        }
    }
}

@Composable
private fun ProductCarouselSection(
    title: String,
    subtitle: String,
    products: List<Product>,
    wishlistIds: Set<String>,
    onSeeAll: () -> Unit,
    onProductClick: (Product) -> Unit,
    onWishlistToggle: (Product) -> Unit,
    onQuickAdd: (Product) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
            title = title,
            subtitle = subtitle,
            actionLabel = "View All",
            onActionClick = onSeeAll,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(products, key = { "${title}_${it.id}" }) { product ->
                ProductCard(
                    product = product,
                    isWishlisted = wishlistIds.contains(product.id),
                    onProductClick = { onProductClick(product) },
                    onWishlistToggle = { onWishlistToggle(product) },
                    onQuickAdd = { onQuickAdd(product) },
                    modifier = Modifier.width(196.dp)
                )
            }
        }
    }
}
