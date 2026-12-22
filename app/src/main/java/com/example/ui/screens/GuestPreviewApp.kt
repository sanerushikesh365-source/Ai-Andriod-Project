package com.example.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.Routes
import com.example.auth.onGoogleSignInClicked
import com.example.data.Address
import com.example.data.AnimeSeriesSeed
import com.example.data.CartItem
import com.example.data.CatalogFilter
import com.example.data.DemoCatalogSeed
import com.example.data.FulfillmentStatus
import com.example.data.OrderRecord
import com.example.data.PaymentStatus
import com.example.data.Product
import com.example.data.ProductReview
import com.example.data.ShippingMethod
import com.example.data.SortOption
import com.example.data.WishlistItem
import com.example.data.calculateCartSummary
import com.example.ui.theme.AnimeVerseTheme
import com.example.ui.viewmodel.formatPrice
import com.google.firebase.Timestamp
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

private data class GuestNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val guestTabs = listOf(
    GuestNavTab(Routes.HOME, "Home", androidx.compose.material.icons.Icons.Filled.Home, androidx.compose.material.icons.Icons.Outlined.Home),
    GuestNavTab(Routes.SERIES, "Series", androidx.compose.material.icons.Icons.Filled.AutoStories, androidx.compose.material.icons.Icons.Outlined.AutoStories),
    GuestNavTab(Routes.SHOP, "Shop", androidx.compose.material.icons.Icons.Filled.Storefront, androidx.compose.material.icons.Icons.Outlined.Storefront),
    GuestNavTab(Routes.CART, "Cart", androidx.compose.material.icons.Icons.Filled.ShoppingBag, androidx.compose.material.icons.Icons.Outlined.ShoppingBag),
    GuestNavTab(Routes.ACCOUNT, "Account", androidx.compose.material.icons.Icons.Filled.Person, androidx.compose.material.icons.Icons.Outlined.Person)
)

/**
 * Fully interactive local demo preview of AnimeVerse with ZERO Firestore calls.
 * Allows users to explore, search, filter, add to cart/wishlist, apply coupons,
 * and walk through demo checkout without requiring Google Sign-In.
 */
@Composable
fun GuestPreviewApp(
    onExitGuest: () -> Unit,
    onGoogleAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    var darkMode by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(CatalogFilter()) }
    var newsletterEmail by remember { mutableStateOf<String?>(null) }
    var shippingMethod by remember { mutableStateOf(ShippingMethod.STANDARD) }
    var appliedCouponCode by remember { mutableStateOf<String?>(null) }
    var lastOrder by remember { mutableStateOf<OrderRecord?>(null) }

    val searchHistory = remember { mutableStateListOf<String>() }
    val cartItems = remember { mutableStateListOf<CartItem>() }
    val wishlistItems = remember { mutableStateListOf<WishlistItem>() }
    val addresses = remember { mutableStateListOf<Address>() }
    val localOrders = remember { mutableStateListOf<OrderRecord>() }
    val localReviews = remember { mutableStateListOf<ProductReview>() }

    val products = DemoCatalogSeed.allProducts
    val animeSeries = AnimeSeriesSeed.series
    val characters = AnimeSeriesSeed.characters
    val categories = DemoCatalogSeed.categories
    val banners = DemoCatalogSeed.banners
    val coupons = DemoCatalogSeed.coupons
    val wishlistIds = wishlistItems.map { it.productId }.toSet()

    val filteredProducts = remember(searchQuery, filter) {
        val q = searchQuery.trim().lowercase()
        val matched = products.filter { p ->
            val qMatch = q.isBlank() ||
                p.name.lowercase().contains(q) ||
                p.series.lowercase().contains(q) ||
                p.characterName.lowercase().contains(q) ||
                p.sku.lowercase().contains(q) ||
                p.tags.any { it.lowercase().contains(q) }
            val catMatch = filter.categoryId == null || p.categoryId == filter.categoryId
            val seriesIdMatch = filter.seriesId == null || p.seriesId.equals(filter.seriesId, ignoreCase = true)
            val seriesMatch = filter.series == null || p.series.equals(filter.series, ignoreCase = true)
            val charMatch = filter.characterName == null || p.characterName.equals(filter.characterName, ignoreCase = true)
            val brandMatch = filter.brand == null || p.brand.equals(filter.brand, ignoreCase = true)
            val editionMatch = filter.edition == null || p.edition.equals(filter.edition, ignoreCase = true)
            val priceMatch = p.effectivePriceCents <= filter.maxPriceCents
            val ratingMatch = p.rating >= filter.minRating
            val stockMatch = !filter.inStockOnly || p.stock > 0L
            val tagMatch = when (filter.collectionTag) {
                "featured" -> p.featured
                "trending" -> p.trending
                "best_seller" -> p.bestSeller
                "new_arrival" -> p.newArrival
                "limited" -> p.limitedEdition
                "upcoming" -> p.upcoming
                "sale" -> p.hasDiscount
                else -> true
            }
            qMatch && catMatch && seriesIdMatch && seriesMatch && charMatch && brandMatch && editionMatch && priceMatch && ratingMatch && stockMatch && tagMatch
        }
        when (filter.sortOption) {
            SortOption.POPULARITY -> matched.sortedByDescending { it.reviewCount }
            SortOption.NEWEST -> matched.sortedByDescending { it.newArrival }
            SortOption.PRICE_LOW_HIGH -> matched.sortedBy { it.effectivePriceCents }
            SortOption.PRICE_HIGH_LOW -> matched.sortedByDescending { it.effectivePriceCents }
            SortOption.HIGHEST_RATED -> matched.sortedByDescending { it.rating }
        }
    }

    val appliedCoupon = appliedCouponCode?.let { code ->
        coupons.firstOrNull { it.active && it.code.equals(code, ignoreCase = true) }
    }
    val cartPricing = calculateCartSummary(cartItems, shippingMethod, appliedCoupon)

    fun showToast(text: String) {
        scope.launch { snackbarHostState.showSnackbar(text) }
    }

    fun addLocalToCart(product: Product, variant: String = product.variantOptions.firstOrNull() ?: "Standard Edition", qty: Long = 1L) {
        if (product.stock <= 0L) {
            showToast("This item is currently pre-order / out of stock.")
            return
        }
        val keyId = "${product.id}_$variant"
        val existingIdx = cartItems.indexOfFirst { it.id == keyId }
        if (existingIdx >= 0) {
            val cur = cartItems[existingIdx]
            cartItems[existingIdx] = cur.copy(quantity = (cur.quantity + qty).coerceAtMost(99L))
        } else {
            cartItems.add(
                CartItem(
                    id = keyId,
                    productId = product.id,
                    productName = product.name,
                    sku = product.sku,
                    imageKey = product.imageKey,
                    variantLabel = variant,
                    unitPriceCents = product.effectivePriceCents,
                    quantity = qty
                )
            )
        }
        showToast("Added ${product.name} (local preview cart)")
    }

    fun toggleLocalWishlist(product: Product) {
        val idx = wishlistItems.indexOfFirst { it.productId == product.id }
        if (idx >= 0) {
            wishlistItems.removeAt(idx)
            showToast("Removed from wishlist")
        } else {
            wishlistItems.add(
                WishlistItem(
                    id = product.id,
                    productId = product.id,
                    productName = product.name,
                    imageKey = product.imageKey,
                    priceCents = product.effectivePriceCents
                )
            )
            showToast("Saved to wishlist (local preview)")
        }
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME
    val cartBadgeCount = cartItems.sumOf { it.quantity }.toInt()
    val showMainNav = currentRoute in guestTabs.map { it.route }

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    AnimeVerseTheme(darkTheme = darkMode) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (showMainNav && !useRail) {
                        NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                            guestTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTab(tab.route) },
                                    icon = {
                                        if (tab.route == Routes.CART && cartBadgeCount > 0) {
                                            BadgedBox(badge = { Badge { Text("$cartBadgeCount") } }) {
                                                Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, tab.label)
                                            }
                                        } else {
                                            Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, tab.label)
                                        }
                                    },
                                    label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (showMainNav && useRail) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                            guestTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTab(tab.route) },
                                    icon = {
                                        if (tab.route == Routes.CART && cartBadgeCount > 0) {
                                            BadgedBox(badge = { Badge { Text("$cartBadgeCount") } }) {
                                                Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, tab.label)
                                            }
                                        } else {
                                            Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, tab.label)
                                        }
                                    },
                                    label = { Text(tab.label) }
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        NavHost(navController = navController, startDestination = Routes.HOME) {
                            composable(Routes.HOME) {
                                HomeScreen(
                                    products = products,
                                    categories = categories,
                                    animeSeries = animeSeries,
                                    banners = banners,
                                    wishlistIds = wishlistIds,
                                    isUsingDemoCatalog = true,
                                    darkMode = darkMode,
                                    newsletterEmail = newsletterEmail,
                                    onToggleTheme = { darkMode = !darkMode },
                                    onOpenSearch = { navigateTab(Routes.SHOP) },
                                    onOpenWishlist = { navController.navigate(Routes.WISHLIST) },
                                    onOpenAllSeries = { navigateTab(Routes.SERIES) },
                                    onOpenSeries = { s -> navController.navigate(Routes.seriesStore(s.id)) },
                                    onOpenCategory = { catId ->
                                        filter = filter.copy(categoryId = catId, seriesId = null, series = null, collectionTag = null)
                                        navigateTab(Routes.SHOP)
                                    },
                                    onOpenCollection = { tag ->
                                        filter = filter.copy(categoryId = null, seriesId = null, series = null, collectionTag = tag.ifBlank { null })
                                        navigateTab(Routes.SHOP)
                                    },
                                    onProductClick = { navController.navigate(Routes.productDetail(it.id)) },
                                    onWishlistToggle = { toggleLocalWishlist(it) },
                                    onQuickAdd = { addLocalToCart(it) },
                                    onSubscribeNewsletter = { email ->
                                        if (email.contains("@") && email.contains(".")) {
                                            newsletterEmail = email.trim()
                                            showToast("Subscribed locally (guest preview)")
                                        } else {
                                            showToast("Please enter a valid email address.")
                                        }
                                    },
                                    onOpenSupportSheet = { navigateTab(Routes.ACCOUNT) }
                                )
                            }

                            composable(Routes.SERIES) {
                                SeriesCatalogScreen(
                                    seriesList = animeSeries,
                                    allProducts = products,
                                    onSeriesClick = { s -> navController.navigate(Routes.seriesStore(s.id)) },
                                    onOpenWishlist = { navController.navigate(Routes.WISHLIST) }
                                )
                            }

                            composable(Routes.SERIES_STORE) { entry ->
                                val sid = entry.arguments?.getString("seriesId") ?: ""
                                val targetSeries = animeSeries.firstOrNull { it.id == sid } ?: animeSeries.first()
                                SeriesStoreScreen(
                                    series = targetSeries,
                                    allSeries = animeSeries,
                                    allProducts = products,
                                    seriesCharacters = characters.filter { it.seriesId == targetSeries.id },
                                    categories = categories,
                                    wishlistIds = wishlistIds,
                                    onBack = { navController.popBackStack() },
                                    onSwitchSeries = { s ->
                                        navController.navigate(Routes.seriesStore(s.id)) {
                                            popUpTo(Routes.SERIES_STORE) { inclusive = true }
                                        }
                                    },
                                    onProductClick = { navController.navigate(Routes.productDetail(it.id)) },
                                    onWishlistToggle = { toggleLocalWishlist(it) },
                                    onQuickAdd = { addLocalToCart(it) },
                                    onBrowseAllShop = { navigateTab(Routes.SHOP) }
                                )
                            }

                            composable(Routes.SHOP) {
                                ShopScreen(
                                    allProducts = products,
                                    filteredProducts = filteredProducts,
                                    categories = categories,
                                    searchQuery = searchQuery,
                                    searchHistory = searchHistory,
                                    filter = filter,
                                    wishlistIds = wishlistIds,
                                    onSearchQueryChange = { searchQuery = it },
                                    onCommitSearch = { q ->
                                        searchQuery = q
                                        val clean = q.trim()
                                        if (clean.length >= 2) {
                                            searchHistory.removeAll { it.equals(clean, true) }
                                            searchHistory.add(0, clean)
                                        }
                                    },
                                    onClearSearchHistory = { searchHistory.clear() },
                                    onUpdateFilter = { filter = it(filter) },
                                    onResetFilters = {
                                        filter = CatalogFilter()
                                        searchQuery = ""
                                    },
                                    onProductClick = { navController.navigate(Routes.productDetail(it.id)) },
                                    onWishlistToggle = { toggleLocalWishlist(it) },
                                    onQuickAdd = { addLocalToCart(it) }
                                )
                            }

                            composable(Routes.WISHLIST) {
                                WishlistScreen(
                                    wishlistItems = wishlistItems,
                                    allProducts = products,
                                    onExploreShop = { navigateTab(Routes.SHOP) },
                                    onProductClick = { navController.navigate(Routes.productDetail(it.id)) },
                                    onMoveToCart = { addLocalToCart(it) },
                                    onRemove = { toggleLocalWishlist(it) }
                                )
                            }

                            composable(Routes.CART) {
                                CartScreen(
                                    cartItems = cartItems,
                                    pricing = cartPricing,
                                    shippingMethod = shippingMethod,
                                    onExploreShop = { navigateTab(Routes.SHOP) },
                                    onUpdateQuantity = { id, qty ->
                                        val idx = cartItems.indexOfFirst { it.id == id }
                                        if (idx >= 0) {
                                            if (qty <= 0L) cartItems.removeAt(idx)
                                            else cartItems[idx] = cartItems[idx].copy(quantity = qty.coerceAtMost(99L))
                                        }
                                    },
                                    onRemoveItem = { id -> cartItems.removeAll { it.id == id } },
                                    onSelectShipping = { shippingMethod = it },
                                    onApplyCoupon = { raw ->
                                        val code = raw.trim().uppercase()
                                        val found = coupons.firstOrNull { it.active && it.code.equals(code, true) }
                                        val subtotal = cartItems.sumOf { it.lineTotalCents }
                                        when {
                                            found == null -> showToast("Coupon '$code' not found.")
                                            subtotal < found.minOrderCents -> showToast("Requires minimum ${formatPrice(found.minOrderCents)}.")
                                            else -> {
                                                appliedCouponCode = found.code
                                                showToast("Coupon ${found.code} applied!")
                                            }
                                        }
                                    },
                                    onRemoveCoupon = { appliedCouponCode = null },
                                    onProceedCheckout = { navController.navigate(Routes.CHECKOUT) }
                                )
                            }

                            composable(Routes.ACCOUNT) {
                                AccountScreen(
                                    userProfile = null,
                                    fallbackName = "Guest Collector",
                                    fallbackEmail = "Local Demo Preview · Not signed in",
                                    isAdmin = false,
                                    darkMode = darkMode,
                                    orders = localOrders,
                                    addresses = addresses,
                                    onToggleTheme = { darkMode = !darkMode },
                                    onUpdateProfile = { _, _ -> showToast("Sign in with Google to save profile.") },
                                    onSaveAddress = { addr, done ->
                                        addresses.add(addr.copy(id = "guest_addr_${System.currentTimeMillis()}"))
                                        showToast("Address saved locally (guest preview)")
                                        done()
                                    },
                                    onDeleteAddress = { id -> addresses.removeAll { it.id == id } },
                                    onOrderClick = { ord -> navController.navigate(Routes.orderDetail(ord.id)) },
                                    onOpenAdminDashboard = { showToast("Sign in with Google as admin to access.") },
                                    onSendSupportNotice = { showToast(it) },
                                    onSignOut = onExitGuest,
                                    isGuest = true,
                                    onGuestSignInClick = {
                                        onGoogleSignInClicked(
                                            context = context,
                                            credentialManager = credentialManager,
                                            onAuthSuccess = onGoogleAuthSuccess,
                                            onAuthError = { msg -> showToast(msg) },
                                            scope = scope
                                        )
                                    }
                                )
                            }

                            composable(Routes.PRODUCT_DETAIL) { entry ->
                                val pid = entry.arguments?.getString("productId") ?: ""
                                val product = products.firstOrNull { it.id == pid } ?: products.first()
                                val related = products.filter { it.id != product.id && (it.categoryId == product.categoryId || it.series == product.series) }.take(4)
                                val reviews = localReviews.filter { it.productId == product.id }

                                ProductDetailScreen(
                                    product = product,
                                    relatedProducts = related,
                                    reviews = reviews,
                                    isWishlisted = wishlistIds.contains(product.id),
                                    wishlistIds = wishlistIds,
                                    onBack = { navController.popBackStack() },
                                    onAddToCart = { p, v, q -> addLocalToCart(p, v, q) },
                                    onBuyNow = { p, v, q ->
                                        addLocalToCart(p, v, q)
                                        navController.navigate(Routes.CHECKOUT)
                                    },
                                    onWishlistToggle = { toggleLocalWishlist(it) },
                                    onSubmitReview = { id, r, t, b, done ->
                                        localReviews.add(
                                            ProductReview(
                                                id = "grev_${System.currentTimeMillis()}",
                                                productId = id,
                                                authorName = "Guest Collector",
                                                rating = r.toLong(),
                                                title = t,
                                                body = b,
                                                createdAt = Timestamp.now()
                                            )
                                        )
                                        showToast("Review posted (local preview)")
                                        done()
                                    },
                                    onProductClick = { navController.navigate(Routes.productDetail(it.id)) }
                                )
                            }

                            composable(Routes.CHECKOUT) {
                                CheckoutScreen(
                                    cartItems = cartItems,
                                    pricing = cartPricing,
                                    shippingMethod = shippingMethod,
                                    savedAddresses = addresses,
                                    defaultName = "Guest Collector",
                                    defaultEmail = "guest@animeverse.demo",
                                    isBusy = false,
                                    onBack = { navController.popBackStack() },
                                    onPlaceOrder = { name, email, addr ->
                                        val datePart = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
                                        val ord = OrderRecord(
                                            id = "guest_ord_${System.currentTimeMillis()}",
                                            orderNumber = "AV-DEMO-$datePart-${Random.nextInt(100, 999)}",
                                            customerName = name,
                                            customerEmail = email,
                                            shippingAddress = addr,
                                            shippingMethod = shippingMethod.label,
                                            couponCode = cartPricing.appliedCoupon?.code ?: "",
                                            itemsSummary = cartItems.map { "${it.productName} x${it.quantity} (${it.variantLabel})" },
                                            subtotalCents = cartPricing.subtotalCents,
                                            discountCents = cartPricing.discountCents,
                                            shippingCents = cartPricing.shippingCents,
                                            totalCents = cartPricing.totalCents,
                                            paymentStatus = PaymentStatus.DEMO_PENDING.code,
                                            fulfillmentStatus = FulfillmentStatus.PENDING.code
                                        )
                                        localOrders.add(0, ord)
                                        lastOrder = ord
                                        cartItems.clear()
                                        appliedCouponCode = null
                                        navController.navigate(Routes.ORDER_CONFIRM) {
                                            popUpTo(Routes.CART) { inclusive = false }
                                        }
                                    }
                                )
                            }

                            composable(Routes.ORDER_CONFIRM) {
                                val ord = lastOrder ?: localOrders.firstOrNull()
                                if (ord != null) {
                                    OrderConfirmationScreen(
                                        order = ord,
                                        onTrackOrder = {
                                            navController.navigate(Routes.orderDetail(ord.id)) {
                                                popUpTo(Routes.HOME) { inclusive = false }
                                            }
                                        },
                                        onContinueShopping = {
                                            navController.popBackStack(Routes.HOME, inclusive = false)
                                        }
                                    )
                                }
                            }

                            composable(Routes.ORDER_DETAIL) { entry ->
                                val oid = entry.arguments?.getString("orderId") ?: ""
                                val ord = localOrders.firstOrNull { it.id == oid } ?: lastOrder
                                if (ord != null) {
                                    OrderDetailScreen(
                                        order = ord,
                                        onBack = { navController.popBackStack() },
                                        onRequestCancel = { targetId ->
                                            val idx = localOrders.indexOfFirst { it.id == targetId }
                                            if (idx >= 0) {
                                                localOrders[idx] = localOrders[idx].copy(
                                                    fulfillmentStatus = FulfillmentStatus.CANCEL_REQUESTED.code
                                                )
                                                showToast("Cancellation requested (local preview)")
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
