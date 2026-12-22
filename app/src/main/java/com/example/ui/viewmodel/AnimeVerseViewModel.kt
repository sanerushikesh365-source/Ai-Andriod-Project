package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Address
import com.example.data.AnimeCharacter
import com.example.data.AnimeSeries
import com.example.data.AnimeSeriesSeed
import com.example.data.AnimeVerseRepository
import com.example.data.AuditLog
import com.example.data.CartItem
import com.example.data.CartPricingSummary
import com.example.data.CatalogFilter
import com.example.data.Category
import com.example.data.Coupon
import com.example.data.DemoCatalogSeed
import com.example.data.FulfillmentStatus
import com.example.data.OrderRecord
import com.example.data.PaymentStatus
import com.example.data.PreferencesManager
import com.example.data.Product
import com.example.data.ProductReview
import com.example.data.PromoBanner
import com.example.data.ShippingMethod
import com.example.data.SortOption
import com.example.data.UserProfile
import com.example.data.WishlistItem
import com.example.data.calculateCartSummary
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiMessage {
    data class Success(val text: String) : UiMessage
    data class Error(val text: String) : UiMessage
}

class AnimeVerseViewModel(
    private val repository: AnimeVerseRepository,
    private val preferencesManager: PreferencesManager,
    val currentUserId: String,
    private val userEmail: String,
    private val userDisplayName: String,
    private val userPhotoUrl: String,
    private val emailVerified: Boolean
) : ViewModel() {

    private val _messages = MutableSharedFlow<UiMessage>(extraBufferCapacity = 4)
    val messages = _messages.asSharedFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _filter = MutableStateFlow(CatalogFilter())
    val filter: StateFlow<CatalogFilter> = _filter.asStateFlow()

    private val _shippingMethod = MutableStateFlow(ShippingMethod.STANDARD)
    val shippingMethod: StateFlow<ShippingMethod> = _shippingMethod.asStateFlow()

    private val _appliedCouponCode = MutableStateFlow<String?>(null)
    val appliedCouponCode: StateFlow<String?> = _appliedCouponCode.asStateFlow()

    private val _lastPlacedOrder = MutableStateFlow<OrderRecord?>(null)
    val lastPlacedOrder: StateFlow<OrderRecord?> = _lastPlacedOrder.asStateFlow()

    private val _recentlyViewedIds = MutableStateFlow<List<String>>(emptyList())
    val recentlyViewedIds: StateFlow<List<String>> = _recentlyViewedIds.asStateFlow()

    // Admin-only streams activated only after isAdmin resolves true
    private val _adminOrders = MutableStateFlow<List<OrderRecord>>(emptyList())
    val adminOrders: StateFlow<List<OrderRecord>> = _adminOrders.asStateFlow()

    private val _adminUsers = MutableStateFlow<List<UserProfile>>(emptyList())
    val adminUsers: StateFlow<List<UserProfile>> = _adminUsers.asStateFlow()

    private val _adminAuditLogs = MutableStateFlow<List<AuditLog>>(emptyList())
    val adminAuditLogs: StateFlow<List<AuditLog>> = _adminAuditLogs.asStateFlow()

    // Active product reviews flow
    private val _activeReviews = MutableStateFlow<List<ProductReview>>(emptyList())
    val activeReviews: StateFlow<List<ProductReview>> = _activeReviews.asStateFlow()
    private var observedReviewProductId: String? = null

    val darkMode: StateFlow<Boolean> = preferencesManager.darkModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)

    val searchHistory: StateFlow<List<String>> = preferencesManager.searchHistoryFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val newsletterEmail: StateFlow<String?> = preferencesManager.newsletterEmailFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val userProfile: StateFlow<UserProfile?> = repository.observeUserProfile(currentUserId)
        .catchWithUnwrap("userProfile", null)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val rawFirestoreProducts: StateFlow<List<Product>> = repository.observeProducts()
        .catchWithUnwrap("products", emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val isUsingDemoCatalog: StateFlow<Boolean> = rawFirestoreProducts
        .map { it.isEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)

    val products: StateFlow<List<Product>> = rawFirestoreProducts
        .map { live ->
            val source = if (live.isEmpty()) DemoCatalogSeed.allProducts else live
            source.filter { it.active }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DemoCatalogSeed.allProducts)

    val allProductsForAdmin: StateFlow<List<Product>> = rawFirestoreProducts
        .map { live -> if (live.isEmpty()) DemoCatalogSeed.allProducts else live }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DemoCatalogSeed.allProducts)

    val rawFirestoreSeries: StateFlow<List<AnimeSeries>> = repository.observeAnimeSeries()
        .catchWithUnwrap("animeSeries", emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val animeSeries: StateFlow<List<AnimeSeries>> = rawFirestoreSeries
        .map { live ->
            val source = if (live.isEmpty()) AnimeSeriesSeed.series else live
            source.filter { it.active }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AnimeSeriesSeed.series)

    val allAnimeSeriesForAdmin: StateFlow<List<AnimeSeries>> = rawFirestoreSeries
        .map { live -> if (live.isEmpty()) AnimeSeriesSeed.series else live }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AnimeSeriesSeed.series)

    val characters: StateFlow<List<AnimeCharacter>> = repository.observeCharacters()
        .map { live -> if (live.isEmpty()) AnimeSeriesSeed.characters else live.filter { it.active } }
        .catchWithUnwrap("characters", AnimeSeriesSeed.characters)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AnimeSeriesSeed.characters)

    val categories: StateFlow<List<Category>> = repository.observeCategories()
        .map { live -> if (live.isEmpty()) DemoCatalogSeed.categories else live.filter { it.active } }
        .catchWithUnwrap("categories", DemoCatalogSeed.categories)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DemoCatalogSeed.categories)

    val coupons: StateFlow<List<Coupon>> = repository.observeCoupons()
        .map { live -> if (live.isEmpty()) DemoCatalogSeed.coupons else live }
        .catchWithUnwrap("coupons", DemoCatalogSeed.coupons)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DemoCatalogSeed.coupons)

    val banners: StateFlow<List<PromoBanner>> = repository.observeBanners()
        .map { live -> if (live.isEmpty()) DemoCatalogSeed.banners else live.filter { it.active } }
        .catchWithUnwrap("banners", DemoCatalogSeed.banners)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DemoCatalogSeed.banners)

    val cartItems: StateFlow<List<CartItem>> = repository.observeCart(currentUserId)
        .catchWithUnwrap("cartItems", emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val wishlistItems: StateFlow<List<WishlistItem>> = repository.observeWishlist(currentUserId)
        .catchWithUnwrap("wishlist", emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val wishlistProductIds: StateFlow<Set<String>> = wishlistItems
        .map { list -> list.map { it.productId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val addresses: StateFlow<List<Address>> = repository.observeAddresses(currentUserId)
        .catchWithUnwrap("addresses", emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val customerOrders: StateFlow<List<OrderRecord>> = repository.observeCustomerOrders(currentUserId)
        .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
        .catchWithUnwrap("orders", emptyList())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val cartPricing: StateFlow<CartPricingSummary> = combine(
        cartItems,
        _shippingMethod,
        _appliedCouponCode,
        coupons
    ) { items, shipMethod, code, allCoupons ->
        val matched = code?.let { target ->
            allCoupons.firstOrNull { it.active && it.code.equals(target.trim(), ignoreCase = true) }
        }
        calculateCartSummary(items, shipMethod, matched)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CartPricingSummary())

    val filteredProducts: StateFlow<List<Product>> = combine(
        products,
        _searchQuery,
        _filter
    ) { all, query, f ->
        val q = query.trim().lowercase()
        val matched = all.filter { p ->
            val queryMatch = q.isBlank() ||
                p.name.lowercase().contains(q) ||
                p.series.lowercase().contains(q) ||
                p.characterName.lowercase().contains(q) ||
                p.categoryId.lowercase().contains(q) ||
                p.sku.lowercase().contains(q) ||
                p.tags.any { it.lowercase().contains(q) }

            val catMatch = f.categoryId == null || p.categoryId == f.categoryId
            val seriesIdMatch = f.seriesId == null || p.seriesId.equals(f.seriesId, ignoreCase = true)
            val seriesMatch = f.series == null || p.series.equals(f.series, ignoreCase = true)
            val charMatch = f.characterName == null || p.characterName.equals(f.characterName, ignoreCase = true)
            val brandMatch = f.brand == null || p.brand.equals(f.brand, ignoreCase = true)
            val editionMatch = f.edition == null || p.edition.equals(f.edition, ignoreCase = true)
            val typeMatch = f.productType == null || p.productType.equals(f.productType, ignoreCase = true)
            val priceMatch = p.effectivePriceCents <= f.maxPriceCents
            val ratingMatch = p.rating >= f.minRating
            val stockMatch = !f.inStockOnly || p.stock > 0L
            val tagMatch = when (f.collectionTag) {
                "featured" -> p.featured
                "trending" -> p.trending
                "best_seller" -> p.bestSeller
                "new_arrival" -> p.newArrival
                "limited" -> p.limitedEdition
                "upcoming" -> p.upcoming
                "sale" -> p.hasDiscount
                else -> true
            }

            queryMatch && catMatch && seriesIdMatch && seriesMatch && charMatch && brandMatch && editionMatch && typeMatch && priceMatch && ratingMatch && stockMatch && tagMatch
        }

        when (f.sortOption) {
            SortOption.POPULARITY -> matched.sortedByDescending { it.reviewCount }
            SortOption.NEWEST -> matched.sortedByDescending { it.newArrival }.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            SortOption.PRICE_LOW_HIGH -> matched.sortedBy { it.effectivePriceCents }
            SortOption.PRICE_HIGH_LOW -> matched.sortedByDescending { it.effectivePriceCents }
            SortOption.HIGHEST_RATED -> matched.sortedByDescending { it.rating }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DemoCatalogSeed.allProducts)

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(currentUserId, userDisplayName, userEmail, userPhotoUrl)
            val admin = repository.checkIsAdmin(currentUserId, userEmail, emailVerified)
            _isAdmin.value = admin
            if (admin) {
                startAdminObservers()
            }
        }
    }

    private fun startAdminObservers() {
        viewModelScope.launch {
            repository.observeAllOrdersAdmin()
                .catchWithUnwrap("adminOrders", emptyList())
                .collect { list ->
                    _adminOrders.value = list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
        }
        viewModelScope.launch {
            repository.observeAllUsersAdmin()
                .catchWithUnwrap("adminUsers", emptyList())
                .collect { _adminUsers.value = it }
        }
        viewModelScope.launch {
            repository.observeAuditLogsAdmin()
                .catchWithUnwrap("adminAuditLogs", emptyList())
                .collect { list ->
                    _adminAuditLogs.value = list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
        }
    }

    private fun <T> kotlinx.coroutines.flow.Flow<T>.catchWithUnwrap(
        streamName: String,
        fallback: T
    ): kotlinx.coroutines.flow.Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        Log.w(TAG, "Stream error on $streamName", firestoreError ?: error)
        emit(fallback)
    }

    // --- THEME & SEARCH ---

    fun toggleDarkMode() {
        viewModelScope.launch {
            preferencesManager.setDarkMode(!darkMode.value)
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun commitSearchQuery(query: String) {
        _searchQuery.value = query
        viewModelScope.launch { preferencesManager.addSearchQuery(query) }
    }

    fun clearSearchHistory() {
        viewModelScope.launch { preferencesManager.clearSearchHistory() }
    }

    fun updateFilter(transform: (CatalogFilter) -> CatalogFilter) {
        _filter.value = transform(_filter.value)
    }

    fun resetFilters() {
        _filter.value = CatalogFilter()
        _searchQuery.value = ""
    }

    fun markProductViewed(productId: String) {
        val current = _recentlyViewedIds.value.toMutableList()
        current.remove(productId)
        current.add(0, productId)
        _recentlyViewedIds.value = current.take(6)

        if (observedReviewProductId != productId) {
            observedReviewProductId = productId
            viewModelScope.launch {
                repository.observeReviews(productId)
                    .catchWithUnwrap("reviews/$productId", emptyList())
                    .collect { list ->
                        _activeReviews.value = list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                    }
            }
        }
    }

    // --- CART & WISHLIST ---

    fun addToCart(product: Product, variantLabel: String? = null, quantity: Long = 1L) {
        if (product.stock <= 0L) {
            _messages.tryEmit(UiMessage.Error("This item is currently out of stock or pre-order only."))
            return
        }
        val selectedVariant = variantLabel ?: product.variantOptions.firstOrNull() ?: "Standard Edition"
        viewModelScope.launch {
            val res = repository.addToCart(currentUserId, product, selectedVariant, quantity)
            res.onSuccess {
                _messages.tryEmit(UiMessage.Success("Added ${product.name} to cart"))
            }.onFailure {
                _messages.tryEmit(UiMessage.Error(it.localizedMessage ?: "Failed to add to cart"))
            }
        }
    }

    fun updateCartQuantity(cartItemId: String, nextQty: Long) {
        viewModelScope.launch {
            repository.updateCartQuantity(currentUserId, cartItemId, nextQty)
                .onFailure { _messages.tryEmit(UiMessage.Error("Unable to update quantity")) }
        }
    }

    fun removeFromCart(cartItemId: String) {
        viewModelScope.launch {
            repository.removeFromCart(currentUserId, cartItemId)
                .onSuccess { _messages.tryEmit(UiMessage.Success("Item removed from cart")) }
                .onFailure { _messages.tryEmit(UiMessage.Error("Failed to remove item")) }
        }
    }

    fun toggleWishlist(product: Product) {
        val saved = wishlistProductIds.value.contains(product.id)
        viewModelScope.launch {
            repository.toggleWishlist(currentUserId, product, saved)
                .onSuccess { nowSaved ->
                    _messages.tryEmit(
                        UiMessage.Success(if (nowSaved) "Saved to wishlist" else "Removed from wishlist")
                    )
                }
                .onFailure { _messages.tryEmit(UiMessage.Error("Could not update wishlist")) }
        }
    }

    fun setShippingMethod(method: ShippingMethod) {
        _shippingMethod.value = method
    }

    fun applyCouponCode(rawCode: String) {
        val code = rawCode.trim().uppercase()
        if (code.isBlank()) {
            _appliedCouponCode.value = null
            return
        }
        val matched = coupons.value.firstOrNull { it.active && it.code.equals(code, ignoreCase = true) }
        if (matched == null) {
            _messages.tryEmit(UiMessage.Error("Coupon '$code' not found or inactive."))
            return
        }
        val subtotal = cartItems.value.sumOf { it.unitPriceCents * it.quantity }
        if (subtotal < matched.minOrderCents) {
            _messages.tryEmit(
                UiMessage.Error("Code ${matched.code} requires minimum order ${formatPrice(matched.minOrderCents)}.")
            )
            return
        }
        _appliedCouponCode.value = matched.code
        _messages.tryEmit(UiMessage.Success("Coupon ${matched.code} applied!"))
    }

    fun removeCoupon() {
        _appliedCouponCode.value = null
    }

    // --- CHECKOUT & ORDERS ---

    fun placeDemoOrder(
        customerName: String,
        customerEmail: String,
        shippingAddress: String,
        onSuccess: (OrderRecord) -> Unit
    ) {
        val items = cartItems.value
        if (items.isEmpty()) {
            _messages.tryEmit(UiMessage.Error("Your cart is empty."))
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.placeDemoOrder(
                userId = currentUserId,
                customerName = customerName,
                customerEmail = customerEmail,
                shippingAddress = shippingAddress,
                shippingMethod = _shippingMethod.value,
                cartItems = items,
                summary = cartPricing.value
            )
            _isBusy.value = false
            res.onSuccess { order ->
                _appliedCouponCode.value = null
                _lastPlacedOrder.value = order
                _messages.tryEmit(UiMessage.Success("Demo order ${order.orderNumber} placed!"))
                onSuccess(order)
            }.onFailure {
                _messages.tryEmit(UiMessage.Error(it.localizedMessage ?: "Failed to place demo order"))
            }
        }
    }

    fun requestOrderCancellation(orderId: String) {
        viewModelScope.launch {
            repository.requestOrderCancellation(currentUserId, orderId)
                .onSuccess { _messages.tryEmit(UiMessage.Success("Cancellation request submitted.")) }
                .onFailure { _messages.tryEmit(UiMessage.Error("Unable to cancel this order.")) }
        }
    }

    // --- PROFILE & ADDRESSES & REVIEWS ---

    fun updateProfile(displayName: String, phone: String) {
        viewModelScope.launch {
            repository.updateUserProfile(currentUserId, displayName, phone)
                .onSuccess { _messages.tryEmit(UiMessage.Success("Profile updated.")) }
                .onFailure { _messages.tryEmit(UiMessage.Error(it.localizedMessage ?: "Update failed")) }
        }
    }

    fun subscribeNewsletter(email: String) {
        if (!email.contains("@") || !email.contains(".")) {
            _messages.tryEmit(UiMessage.Error("Please enter a valid email address."))
            return
        }
        viewModelScope.launch {
            preferencesManager.saveNewsletterEmail(email)
            repository.updateNewsletterOptIn(currentUserId, true)
            _messages.tryEmit(UiMessage.Success("Subscribed to AnimeVerse drop alerts!"))
        }
    }

    fun saveAddress(address: Address, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveAddress(currentUserId, address)
                .onSuccess {
                    _messages.tryEmit(UiMessage.Success("Address saved."))
                    onDone()
                }
                .onFailure { _messages.tryEmit(UiMessage.Error(it.localizedMessage ?: "Failed to save address")) }
        }
    }

    fun deleteAddress(addressId: String) {
        viewModelScope.launch {
            repository.deleteAddress(currentUserId, addressId)
                .onSuccess { _messages.tryEmit(UiMessage.Success("Address deleted.")) }
                .onFailure { _messages.tryEmit(UiMessage.Error("Failed to delete address")) }
        }
    }

    fun submitReview(productId: String, rating: Int, title: String, body: String, onDone: () -> Unit = {}) {
        if (title.trim().length < 2 || body.trim().length < 5) {
            _messages.tryEmit(UiMessage.Error("Please add a title and short review (5+ chars)."))
            return
        }
        viewModelScope.launch {
            val name = userProfile.value?.displayName?.ifBlank { userDisplayName } ?: userDisplayName.ifBlank { "Collector" }
            repository.addReview(currentUserId, name, productId, rating, title, body)
                .onSuccess {
                    _messages.tryEmit(UiMessage.Success("Review posted!"))
                    onDone()
                }
                .onFailure { _messages.tryEmit(UiMessage.Error(it.localizedMessage ?: "Could not post review")) }
        }
    }

    // --- ADMIN ACTIONS ---

    fun seedDemoCatalog() {
        viewModelScope.launch {
            _isBusy.value = true
            repository.seedDemoCatalog()
                .onSuccess { _messages.tryEmit(UiMessage.Success("Seeded demo catalog to Cloud Firestore!")) }
                .onFailure { _messages.tryEmit(UiMessage.Error(it.localizedMessage ?: "Seeding failed (admin required)")) }
            _isBusy.value = false
        }
    }

    fun saveProductAdmin(product: Product, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.upsertProductAdmin(product)
                .onSuccess {
                    _messages.tryEmit(UiMessage.Success("Saved ${product.name}"))
                    onDone()
                }
                .onFailure { _messages.tryEmit(UiMessage.Error(it.localizedMessage ?: "Failed to save product")) }
            _isBusy.value = false
        }
    }

    fun archiveProductAdmin(productId: String) {
        viewModelScope.launch {
            repository.archiveProductAdmin(productId)
                .onSuccess { _messages.tryEmit(UiMessage.Success("Product archived")) }
                .onFailure { _messages.tryEmit(UiMessage.Error("Failed to archive product")) }
        }
    }

    fun updateOrderStatusAdmin(
        orderId: String,
        fulfillment: FulfillmentStatus,
        payment: PaymentStatus,
        tracking: String
    ) {
        viewModelScope.launch {
            repository.updateOrderStatusAdmin(orderId, fulfillment, payment, tracking)
                .onSuccess { _messages.tryEmit(UiMessage.Success("Order status updated")) }
                .onFailure { _messages.tryEmit(UiMessage.Error("Failed to update order")) }
        }
    }

    fun saveCouponAdmin(coupon: Coupon, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveCouponAdmin(coupon)
                .onSuccess {
                    _messages.tryEmit(UiMessage.Success("Coupon ${coupon.code} saved"))
                    onDone()
                }
                .onFailure { _messages.tryEmit(UiMessage.Error("Failed to save coupon")) }
        }
    }

    fun saveBannerAdmin(banner: PromoBanner, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveBannerAdmin(banner)
                .onSuccess {
                    _messages.tryEmit(UiMessage.Success("Banner saved"))
                    onDone()
                }
                .onFailure { _messages.tryEmit(UiMessage.Error("Failed to save banner")) }
        }
    }

    fun saveAnimeSeriesAdmin(series: AnimeSeries, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.upsertAnimeSeriesAdmin(series)
                .onSuccess {
                    _messages.tryEmit(UiMessage.Success("Saved series ${series.name}"))
                    onDone()
                }
                .onFailure { _messages.tryEmit(UiMessage.Error(it.localizedMessage ?: "Failed to save anime series")) }
            _isBusy.value = false
        }
    }

    fun archiveAnimeSeriesAdmin(seriesId: String) {
        viewModelScope.launch {
            repository.archiveAnimeSeriesAdmin(seriesId)
                .onSuccess { _messages.tryEmit(UiMessage.Success("Series archived")) }
                .onFailure { _messages.tryEmit(UiMessage.Error("Failed to archive series")) }
        }
    }

    fun saveCharacterAdmin(character: AnimeCharacter, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.upsertCharacterAdmin(character)
                .onSuccess {
                    _messages.tryEmit(UiMessage.Success("Saved character ${character.name}"))
                    onDone()
                }
                .onFailure { _messages.tryEmit(UiMessage.Error(it.localizedMessage ?: "Failed to save character")) }
            _isBusy.value = false
        }
    }

    fun deleteCharacterAdmin(characterId: String) {
        viewModelScope.launch {
            repository.deleteCharacterAdmin(characterId)
                .onSuccess { _messages.tryEmit(UiMessage.Success("Character removed")) }
                .onFailure { _messages.tryEmit(UiMessage.Error("Failed to delete character")) }
        }
    }

    fun emitNotice(text: String) {
        _messages.tryEmit(UiMessage.Success(text))
    }

    private companion object {
        const val TAG = "AnimeVerseVM"
    }
}

fun formatPrice(cents: Long): String {
    val dollars = cents / 100
    val rem = kotlin.math.abs(cents % 100)
    return "$${dollars}.${rem.toString().padStart(2, '0')}"
}
