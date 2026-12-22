package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.auth.signOutUser
import com.example.data.AnimeVerseRepository
import com.example.data.DemoCatalogSeed
import com.example.data.PreferencesManager
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.GuestPreviewApp
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrderConfirmationScreen
import com.example.ui.screens.OrderDetailScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.SeriesCatalogScreen
import com.example.ui.screens.SeriesStoreScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.WishlistScreen
import com.example.ui.theme.AnimeVerseTheme
import com.example.ui.viewmodel.AnimeVerseViewModel
import com.example.ui.viewmodel.UiMessage
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

object Routes {
    const val HOME = "home"
    const val SERIES = "series"
    const val SERIES_STORE = "series/{seriesId}"
    const val SHOP = "shop"
    const val WISHLIST = "wishlist"
    const val CART = "cart"
    const val ACCOUNT = "account"
    const val PRODUCT_DETAIL = "product/{productId}"
    const val CHECKOUT = "checkout"
    const val ORDER_CONFIRM = "order_confirm"
    const val ORDER_DETAIL = "order/{orderId}"
    const val ADMIN = "admin"

    fun seriesStore(id: String) = "series/$id"
    fun productDetail(id: String) = "product/$id"
    fun orderDetail(id: String) = "order/$id"
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val mainTabs = listOf(
    BottomNavTab(Routes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavTab(Routes.SERIES, "Series", Icons.Filled.AutoStories, Icons.Outlined.AutoStories),
    BottomNavTab(Routes.SHOP, "Shop", Icons.Filled.Storefront, Icons.Outlined.Storefront),
    BottomNavTab(Routes.CART, "Cart", Icons.Filled.ShoppingBag, Icons.Outlined.ShoppingBag),
    BottomNavTab(Routes.ACCOUNT, "Account", Icons.Filled.Person, Icons.Outlined.Person)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppRoot()
        }
    }
}

@Composable
private fun AppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var guestPreview by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) guestPreview = false
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    when {
        user != null -> {
            key(user.uid) {
                AuthenticatedAnimeVerseApp(user = user)
            }
        }
        guestPreview -> {
            GuestPreviewApp(
                onExitGuest = { guestPreview = false },
                onGoogleAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                    guestPreview = false
                }
            )
        }
        else -> {
            AnimeVerseTheme(darkTheme = true) {
                AuthScreen(
                    onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                    onContinueAsGuest = { guestPreview = true }
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedAnimeVerseApp(user: FirebaseUser) {
    val vm: AnimeVerseViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                AnimeVerseViewModel(
                    repository = AnimeVerseRepository(db),
                    preferencesManager = PreferencesManager(app),
                    currentUserId = user.uid,
                    userEmail = user.email ?: "",
                    userDisplayName = user.displayName ?: "Collector",
                    userPhotoUrl = user.photoUrl?.toString() ?: "",
                    emailVerified = user.isEmailVerified
                )
            }
        }
    )

    val darkMode by vm.darkMode.collectAsStateWithLifecycle()
    val isAdmin by vm.isAdmin.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()
    val userProfile by vm.userProfile.collectAsStateWithLifecycle()
    val products by vm.products.collectAsStateWithLifecycle()
    val allAdminProducts by vm.allProductsForAdmin.collectAsStateWithLifecycle()
    val filteredProducts by vm.filteredProducts.collectAsStateWithLifecycle()
    val isUsingDemo by vm.isUsingDemoCatalog.collectAsStateWithLifecycle()
    val categories by vm.categories.collectAsStateWithLifecycle()
    val animeSeries by vm.animeSeries.collectAsStateWithLifecycle()
    val allAdminSeries by vm.allAnimeSeriesForAdmin.collectAsStateWithLifecycle()
    val characters by vm.characters.collectAsStateWithLifecycle()
    val banners by vm.banners.collectAsStateWithLifecycle()
    val coupons by vm.coupons.collectAsStateWithLifecycle()
    val cartItems by vm.cartItems.collectAsStateWithLifecycle()
    val cartPricing by vm.cartPricing.collectAsStateWithLifecycle()
    val shippingMethod by vm.shippingMethod.collectAsStateWithLifecycle()
    val wishlistItems by vm.wishlistItems.collectAsStateWithLifecycle()
    val wishlistIds by vm.wishlistProductIds.collectAsStateWithLifecycle()
    val addresses by vm.addresses.collectAsStateWithLifecycle()
    val customerOrders by vm.customerOrders.collectAsStateWithLifecycle()
    val adminOrders by vm.adminOrders.collectAsStateWithLifecycle()
    val adminUsers by vm.adminUsers.collectAsStateWithLifecycle()
    val adminAuditLogs by vm.adminAuditLogs.collectAsStateWithLifecycle()
    val activeReviews by vm.activeReviews.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val searchHistory by vm.searchHistory.collectAsStateWithLifecycle()
    val filter by vm.filter.collectAsStateWithLifecycle()
    val newsletterEmail by vm.newsletterEmail.collectAsStateWithLifecycle()
    val lastPlacedOrder by vm.lastPlacedOrder.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    LaunchedEffect(Unit) {
        vm.messages.collect { msg ->
            val text = when (msg) {
                is UiMessage.Success -> msg.text
                is UiMessage.Error -> msg.text
            }
            snackbarHostState.showSnackbar(text)
        }
    }

    val cartBadgeCount = cartItems.sumOf { it.quantity }.toInt()
    val showMainNav = currentRoute in mainTabs.map { it.route }

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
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
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            mainTabs.forEach { tab ->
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
                            mainTabs.forEach { tab ->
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
                        NavHost(
                            navController = navController,
                            startDestination = Routes.HOME
                        ) {
                            composable(Routes.HOME) {
                                HomeScreen(
                                    products = products,
                                    categories = categories,
                                    animeSeries = animeSeries,
                                    banners = banners,
                                    wishlistIds = wishlistIds,
                                    isUsingDemoCatalog = isUsingDemo,
                                    darkMode = darkMode,
                                    newsletterEmail = newsletterEmail,
                                    onToggleTheme = { vm.toggleDarkMode() },
                                    onOpenSearch = { navigateTab(Routes.SHOP) },
                                    onOpenWishlist = { navController.navigate(Routes.WISHLIST) },
                                    onOpenAllSeries = { navigateTab(Routes.SERIES) },
                                    onOpenSeries = { s -> navController.navigate(Routes.seriesStore(s.id)) },
                                    onOpenCategory = { catId ->
                                        vm.updateFilter { it.copy(categoryId = catId, seriesId = null, series = null, collectionTag = null) }
                                        navigateTab(Routes.SHOP)
                                    },
                                    onOpenCollection = { tag ->
                                        vm.updateFilter { it.copy(categoryId = null, seriesId = null, series = null, collectionTag = tag.ifBlank { null }) }
                                        navigateTab(Routes.SHOP)
                                    },
                                    onProductClick = { p ->
                                        vm.markProductViewed(p.id)
                                        navController.navigate(Routes.productDetail(p.id))
                                    },
                                    onWishlistToggle = { vm.toggleWishlist(it) },
                                    onQuickAdd = { vm.addToCart(it) },
                                    onSubscribeNewsletter = { vm.subscribeNewsletter(it) },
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
                                val targetSeries = animeSeries.firstOrNull { it.id == sid }
                                    ?: animeSeries.firstOrNull()
                                if (targetSeries != null) {
                                    val seriesChars = characters.filter { it.seriesId == targetSeries.id }
                                    SeriesStoreScreen(
                                        series = targetSeries,
                                        allSeries = animeSeries,
                                        allProducts = products,
                                        seriesCharacters = seriesChars,
                                        categories = categories,
                                        wishlistIds = wishlistIds,
                                        onBack = { navController.popBackStack() },
                                        onSwitchSeries = { s ->
                                            navController.navigate(Routes.seriesStore(s.id)) {
                                                popUpTo(Routes.SERIES_STORE) { inclusive = true }
                                            }
                                        },
                                        onProductClick = { p ->
                                            vm.markProductViewed(p.id)
                                            navController.navigate(Routes.productDetail(p.id))
                                        },
                                        onWishlistToggle = { vm.toggleWishlist(it) },
                                        onQuickAdd = { vm.addToCart(it) },
                                        onBrowseAllShop = { navigateTab(Routes.SHOP) }
                                    )
                                }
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
                                    onSearchQueryChange = { vm.setSearchQuery(it) },
                                    onCommitSearch = { vm.commitSearchQuery(it) },
                                    onClearSearchHistory = { vm.clearSearchHistory() },
                                    onUpdateFilter = { vm.updateFilter(it) },
                                    onResetFilters = { vm.resetFilters() },
                                    onProductClick = { p ->
                                        vm.markProductViewed(p.id)
                                        navController.navigate(Routes.productDetail(p.id))
                                    },
                                    onWishlistToggle = { vm.toggleWishlist(it) },
                                    onQuickAdd = { vm.addToCart(it) }
                                )
                            }

                            composable(Routes.WISHLIST) {
                                WishlistScreen(
                                    wishlistItems = wishlistItems,
                                    allProducts = products,
                                    onExploreShop = { navigateTab(Routes.SHOP) },
                                    onProductClick = { p ->
                                        vm.markProductViewed(p.id)
                                        navController.navigate(Routes.productDetail(p.id))
                                    },
                                    onMoveToCart = { vm.addToCart(it) },
                                    onRemove = { vm.toggleWishlist(it) }
                                )
                            }

                            composable(Routes.CART) {
                                CartScreen(
                                    cartItems = cartItems,
                                    pricing = cartPricing,
                                    shippingMethod = shippingMethod,
                                    onExploreShop = { navigateTab(Routes.SHOP) },
                                    onUpdateQuantity = { id, qty -> vm.updateCartQuantity(id, qty) },
                                    onRemoveItem = { vm.removeFromCart(it) },
                                    onSelectShipping = { vm.setShippingMethod(it) },
                                    onApplyCoupon = { vm.applyCouponCode(it) },
                                    onRemoveCoupon = { vm.removeCoupon() },
                                    onProceedCheckout = { navController.navigate(Routes.CHECKOUT) }
                                )
                            }

                            composable(Routes.ACCOUNT) {
                                AccountScreen(
                                    userProfile = userProfile,
                                    fallbackName = user.displayName ?: "Collector",
                                    fallbackEmail = user.email ?: "",
                                    isAdmin = isAdmin,
                                    darkMode = darkMode,
                                    orders = customerOrders,
                                    addresses = addresses,
                                    onToggleTheme = { vm.toggleDarkMode() },
                                    onUpdateProfile = { name, phone -> vm.updateProfile(name, phone) },
                                    onSaveAddress = { addr, done -> vm.saveAddress(addr, done) },
                                    onDeleteAddress = { vm.deleteAddress(it) },
                                    onOrderClick = { ord -> navController.navigate(Routes.orderDetail(ord.id)) },
                                    onOpenAdminDashboard = { navController.navigate(Routes.ADMIN) },
                                    onSendSupportNotice = { vm.emitNotice(it) },
                                    onSignOut = {
                                        signOutUser(credentialManager, scope)
                                    }
                                )
                            }

                            composable(Routes.PRODUCT_DETAIL) { entry ->
                                val pid = entry.arguments?.getString("productId") ?: ""
                                val product = products.firstOrNull { it.id == pid }
                                    ?: DemoCatalogSeed.allProducts.firstOrNull { it.id == pid }
                                    ?: products.first()
                                LaunchedEffect(product.id) { vm.markProductViewed(product.id) }
                                val related = products.filter { it.id != product.id && (it.categoryId == product.categoryId || it.series == product.series) }.take(4)

                                ProductDetailScreen(
                                    product = product,
                                    relatedProducts = related,
                                    reviews = activeReviews,
                                    isWishlisted = wishlistIds.contains(product.id),
                                    wishlistIds = wishlistIds,
                                    onBack = { navController.popBackStack() },
                                    onAddToCart = { p, v, q -> vm.addToCart(p, v, q) },
                                    onBuyNow = { p, v, q ->
                                        vm.addToCart(p, v, q)
                                        navController.navigate(Routes.CHECKOUT)
                                    },
                                    onWishlistToggle = { vm.toggleWishlist(it) },
                                    onSubmitReview = { id, r, t, b, done -> vm.submitReview(id, r, t, b, done) },
                                    onProductClick = { p ->
                                        vm.markProductViewed(p.id)
                                        navController.navigate(Routes.productDetail(p.id))
                                    }
                                )
                            }

                            composable(Routes.CHECKOUT) {
                                CheckoutScreen(
                                    cartItems = cartItems,
                                    pricing = cartPricing,
                                    shippingMethod = shippingMethod,
                                    savedAddresses = addresses,
                                    defaultName = userProfile?.displayName?.ifBlank { user.displayName ?: "" } ?: (user.displayName ?: ""),
                                    defaultEmail = user.email ?: "",
                                    isBusy = isBusy,
                                    onBack = { navController.popBackStack() },
                                    onPlaceOrder = { name, email, addr ->
                                        vm.placeDemoOrder(name, email, addr) {
                                            navController.navigate(Routes.ORDER_CONFIRM) {
                                                popUpTo(Routes.CART) { inclusive = false }
                                            }
                                        }
                                    }
                                )
                            }

                            composable(Routes.ORDER_CONFIRM) {
                                val ord = lastPlacedOrder ?: customerOrders.firstOrNull()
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
                                val ord = customerOrders.firstOrNull { it.id == oid }
                                    ?: adminOrders.firstOrNull { it.id == oid }
                                    ?: lastPlacedOrder
                                if (ord != null) {
                                    OrderDetailScreen(
                                        order = ord,
                                        onBack = { navController.popBackStack() },
                                        onRequestCancel = { vm.requestOrderCancellation(it) }
                                    )
                                }
                            }

                            composable(Routes.ADMIN) {
                                if (isAdmin) {
                                    AdminDashboardScreen(
                                        products = allAdminProducts,
                                        animeSeries = allAdminSeries,
                                        characters = characters,
                                        orders = adminOrders,
                                        users = adminUsers,
                                        coupons = coupons,
                                        banners = banners,
                                        auditLogs = adminAuditLogs,
                                        isBusy = isBusy,
                                        onBack = { navController.popBackStack() },
                                        onSeedDemoCatalog = { vm.seedDemoCatalog() },
                                        onSaveProduct = { p, done -> vm.saveProductAdmin(p, done) },
                                        onArchiveProduct = { vm.archiveProductAdmin(it) },
                                        onSaveSeries = { s, done -> vm.saveAnimeSeriesAdmin(s, done) },
                                        onArchiveSeries = { vm.archiveAnimeSeriesAdmin(it) },
                                        onSaveCharacter = { ch, done -> vm.saveCharacterAdmin(ch, done) },
                                        onDeleteCharacter = { vm.deleteCharacterAdmin(it) },
                                        onUpdateOrderStatus = { id, f, p, trk -> vm.updateOrderStatusAdmin(id, f, p, trk) },
                                        onSaveCoupon = { c, done -> vm.saveCouponAdmin(c, done) },
                                        onSaveBanner = { b, done -> vm.saveBannerAdmin(b, done) }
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
