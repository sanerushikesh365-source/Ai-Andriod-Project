package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class AnimeVerseRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    private fun safeFirestoreError(error: Throwable, op: OperationType, path: String) {
        val fsError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (fsError == null && error is CancellationException) throw error
        handleFirestoreError(fsError ?: error, op, path)
    }

    private fun sanitizeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(64).ifBlank { "doc_${System.currentTimeMillis()}" }

    // --- USER PROFILE ---

    suspend fun ensureUserProfile(uid: String, displayName: String, email: String, photoUrl: String): Result<Unit> =
        try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to displayName.ifBlank { "Collector" }.take(80),
                    "email" to email.ifBlank { "unknown@animeverse.app" }.take(120),
                    "photoUrl" to photoUrl.take(500),
                    "role" to "customer",
                    "darkMode" to true,
                    "newsletterOptIn" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid")
            Result.failure(e)
        }

    fun observeUserProfile(userId: String): Flow<UserProfile?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                safeFirestoreError(error, OperationType.GET, "users/$userId")
                throw error
            }

    suspend fun updateUserProfile(userId: String, displayName: String, phone: String): Result<Unit> =
        try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user profile update." }
            val trimmedName = displayName.trim().take(80)
            require(trimmedName.isNotEmpty()) { "Display name cannot be empty." }
            val payload = mapOf(
                "displayName" to trimmedName,
                "phone" to phone.trim().take(30),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(userId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$userId")
            Result.failure(e)
        }

    suspend fun updateNewsletterOptIn(userId: String, optIn: Boolean): Result<Unit> =
        try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(userId).update(
                mapOf("newsletterOptIn" to optIn, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$userId")
            Result.failure(e)
        }

    suspend fun checkIsAdmin(uid: String, email: String?, emailVerified: Boolean): Boolean {
        if (emailVerified && email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true)) {
            return true
        }
        return try {
            db.collection("admins").document(uid).get().await().exists()
        } catch (_: Exception) {
            false
        }
    }

    // --- CATALOG STREAMS ---

    fun observeProducts(): Flow<List<Product>> =
        db.collection("products")
            .snapshots()
            .map { snap -> snap.toObjects(Product::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                safeFirestoreError(error, OperationType.LIST, "products")
                throw error
            }

    fun observeCategories(): Flow<List<Category>> =
        db.collection("categories")
            .orderBy("sortOrder", Query.Direction.ASCENDING)
            .snapshots()
            .map { snap -> snap.toObjects(Category::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                safeFirestoreError(error, OperationType.LIST, "categories")
                throw error
            }

    fun observeAnimeSeries(): Flow<List<AnimeSeries>> =
        db.collection("animeSeries")
            .orderBy("sortOrder", Query.Direction.ASCENDING)
            .snapshots()
            .map { snap -> snap.toObjects(AnimeSeries::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                safeFirestoreError(error, OperationType.LIST, "animeSeries")
                throw error
            }

    fun observeCharacters(): Flow<List<AnimeCharacter>> =
        db.collection("characters")
            .snapshots()
            .map { snap -> snap.toObjects(AnimeCharacter::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                safeFirestoreError(error, OperationType.LIST, "characters")
                throw error
            }

    fun observeCoupons(): Flow<List<Coupon>> =
        db.collection("coupons")
            .snapshots()
            .map { snap -> snap.toObjects(Coupon::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                safeFirestoreError(error, OperationType.LIST, "coupons")
                throw error
            }

    fun observeBanners(): Flow<List<PromoBanner>> =
        db.collection("banners")
            .orderBy("sortOrder", Query.Direction.ASCENDING)
            .snapshots()
            .map { snap -> snap.toObjects(PromoBanner::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                safeFirestoreError(error, OperationType.LIST, "banners")
                throw error
            }

    fun observeReviews(productId: String): Flow<List<ProductReview>> =
        db.collection("reviews")
            .whereEqualTo("productId", productId)
            .snapshots()
            .map { snap -> snap.toObjects(ProductReview::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                safeFirestoreError(error, OperationType.LIST, "reviews")
                throw error
            }

    // --- CART ---

    fun observeCart(userId: String): Flow<List<CartItem>> =
        db.collection("users").document(userId).collection("cartItems")
            .snapshots()
            .map { snap -> snap.toObjects(CartItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                safeFirestoreError(error, OperationType.LIST, "users/$userId/cartItems")
                throw error
            }

    suspend fun addToCart(
        userId: String,
        product: Product,
        variantLabel: String,
        quantity: Long
    ): Result<Unit> {
        val docId = sanitizeId("${product.id}_${variantLabel.lowercase(Locale.US)}")
        val path = "users/$userId/cartItems/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(userId).collection("cartItems").document(docId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                val currentQty = existing.getLong("quantity") ?: 0L
                val nextQty = (currentQty + quantity).coerceIn(1L, 99L)
                docRef.update(
                    mapOf(
                        "quantity" to nextQty,
                        "unitPriceCents" to product.effectivePriceCents,
                        "variantLabel" to variantLabel.take(80),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mapOf(
                    "productId" to product.id.ifBlank { docId }.take(128),
                    "productName" to product.name.take(120),
                    "sku" to product.sku.ifBlank { "AV-SKU" }.take(40),
                    "imageKey" to product.imageKey.take(120),
                    "variantLabel" to variantLabel.take(80),
                    "unitPriceCents" to product.effectivePriceCents,
                    "quantity" to quantity.coerceIn(1L, 99L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCartQuantity(userId: String, cartItemId: String, quantity: Long): Result<Unit> =
        try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(userId).collection("cartItems").document(cartItemId)
            if (quantity <= 0L) {
                docRef.delete().await()
            } else {
                docRef.update(
                    mapOf(
                        "quantity" to quantity.coerceIn(1L, 99L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$userId/cartItems/$cartItemId")
            Result.failure(e)
        }

    suspend fun removeFromCart(userId: String, cartItemId: String): Result<Unit> =
        try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(userId).collection("cartItems").document(cartItemId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$userId/cartItems/$cartItemId")
            Result.failure(e)
        }

    suspend fun clearCart(userId: String): Result<Unit> =
        try {
            val uid = requireUserId()
            check(uid == userId)
            val docs = db.collection("users").document(userId).collection("cartItems").get().await()
            val batch = db.batch()
            docs.documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$userId/cartItems")
            Result.failure(e)
        }

    // --- WISHLIST ---

    fun observeWishlist(userId: String): Flow<List<WishlistItem>> =
        db.collection("users").document(userId).collection("wishlist")
            .snapshots()
            .map { snap -> snap.toObjects(WishlistItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                safeFirestoreError(error, OperationType.LIST, "users/$userId/wishlist")
                throw error
            }

    suspend fun toggleWishlist(userId: String, product: Product, currentlySaved: Boolean): Result<Boolean> {
        val docId = sanitizeId(product.id)
        val path = "users/$userId/wishlist/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val docRef = db.collection("users").document(userId).collection("wishlist").document(docId)
            if (currentlySaved) {
                docRef.delete().await()
                Result.success(false)
            } else {
                docRef.set(
                    mapOf(
                        "productId" to product.id.take(128),
                        "productName" to product.name.take(120),
                        "imageKey" to product.imageKey.take(120),
                        "priceCents" to product.effectivePriceCents,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- ADDRESSES ---

    fun observeAddresses(userId: String): Flow<List<Address>> =
        db.collection("users").document(userId).collection("addresses")
            .snapshots()
            .map { snap -> snap.toObjects(Address::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                safeFirestoreError(error, OperationType.LIST, "users/$userId/addresses")
                throw error
            }

    suspend fun saveAddress(userId: String, address: Address): Result<Unit> =
        try {
            val uid = requireUserId()
            check(uid == userId)
            val col = db.collection("users").document(userId).collection("addresses")
            val docRef = if (address.id.isBlank()) col.document() else col.document(sanitizeId(address.id))
            if (address.id.isBlank()) {
                docRef.set(
                    mapOf(
                        "recipientName" to address.recipientName.trim().take(80),
                        "phone" to address.phone.trim().take(30),
                        "streetLine" to address.streetLine.trim().take(160),
                        "city" to address.city.trim().take(80),
                        "state" to address.state.trim().take(80),
                        "postalCode" to address.postalCode.trim().take(20),
                        "country" to address.country.trim().take(80),
                        "defaultAddress" to address.defaultAddress,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "recipientName" to address.recipientName.trim().take(80),
                        "phone" to address.phone.trim().take(30),
                        "streetLine" to address.streetLine.trim().take(160),
                        "city" to address.city.trim().take(80),
                        "state" to address.state.trim().take(80),
                        "postalCode" to address.postalCode.trim().take(20),
                        "country" to address.country.trim().take(80),
                        "defaultAddress" to address.defaultAddress,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$userId/addresses")
            Result.failure(e)
        }

    suspend fun deleteAddress(userId: String, addressId: String): Result<Unit> =
        try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("users").document(userId).collection("addresses").document(addressId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$userId/addresses/$addressId")
            Result.failure(e)
        }

    // --- ORDERS ---

    fun observeCustomerOrders(userId: String): Flow<List<OrderRecord>> =
        db.collection("orders")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snap -> snap.toObjects(OrderRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                safeFirestoreError(error, OperationType.LIST, "orders")
                throw error
            }

    fun observeAllOrdersAdmin(): Flow<List<OrderRecord>> =
        db.collection("orders")
            .snapshots()
            .map { snap -> snap.toObjects(OrderRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                safeFirestoreError(error, OperationType.LIST, "orders")
                throw error
            }

    suspend fun placeDemoOrder(
        userId: String,
        customerName: String,
        customerEmail: String,
        shippingAddress: String,
        shippingMethod: ShippingMethod,
        cartItems: List<CartItem>,
        summary: CartPricingSummary
    ): Result<OrderRecord> {
        val orderRef = db.collection("orders").document()
        val datePart = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
        val suffix = Random.nextInt(1000, 9999)
        val orderNumber = "AV-$datePart-$suffix"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            require(cartItems.isNotEmpty()) { "Cart is empty." }

            val itemStrings = cartItems.map { "${it.productName} x${it.quantity} (${it.variantLabel})" }.take(50)
            val payload = mapOf(
                "userId" to userId,
                "orderNumber" to orderNumber,
                "customerName" to customerName.trim().take(100),
                "customerEmail" to customerEmail.trim().take(120),
                "shippingAddress" to shippingAddress.trim().take(400),
                "shippingMethod" to shippingMethod.label.take(60),
                "couponCode" to (summary.appliedCoupon?.code ?: ""),
                "itemsSummary" to itemStrings,
                "subtotalCents" to summary.subtotalCents,
                "discountCents" to summary.discountCents,
                "shippingCents" to summary.shippingCents,
                "totalCents" to summary.totalCents,
                "paymentStatus" to PaymentStatus.DEMO_PENDING.code,
                "fulfillmentStatus" to FulfillmentStatus.PENDING.code,
                "trackingNumber" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            orderRef.set(payload).await()
            clearCart(userId)

            Result.success(
                OrderRecord(
                    id = orderRef.id,
                    userId = userId,
                    orderNumber = orderNumber,
                    customerName = customerName.trim(),
                    customerEmail = customerEmail.trim(),
                    shippingAddress = shippingAddress.trim(),
                    shippingMethod = shippingMethod.label,
                    couponCode = summary.appliedCoupon?.code ?: "",
                    itemsSummary = itemStrings,
                    subtotalCents = summary.subtotalCents,
                    discountCents = summary.discountCents,
                    shippingCents = summary.shippingCents,
                    totalCents = summary.totalCents,
                    paymentStatus = PaymentStatus.DEMO_PENDING.code,
                    fulfillmentStatus = FulfillmentStatus.PENDING.code
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, orderRef.path)
            Result.failure(e)
        }
    }

    suspend fun requestOrderCancellation(userId: String, orderId: String): Result<Unit> =
        try {
            val uid = requireUserId()
            check(uid == userId)
            db.collection("orders").document(orderId).update(
                mapOf(
                    "fulfillmentStatus" to FulfillmentStatus.CANCEL_REQUESTED.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "orders/$orderId")
            Result.failure(e)
        }

    // --- REVIEWS ---

    suspend fun addReview(
        userId: String,
        authorName: String,
        productId: String,
        rating: Int,
        title: String,
        body: String
    ): Result<Unit> {
        val ref = db.collection("reviews").document()
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val payload = mapOf(
                "productId" to productId.take(128),
                "userId" to userId,
                "authorName" to authorName.ifBlank { "Collector" }.take(80),
                "rating" to rating.coerceIn(1, 5).toLong(),
                "title" to title.trim().take(100),
                "body" to body.trim().take(1000),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    // --- ADMIN OPERATIONS ---

    fun observeAllUsersAdmin(): Flow<List<UserProfile>> =
        db.collection("users")
            .snapshots()
            .map { snap -> snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                safeFirestoreError(error, OperationType.LIST, "users")
                throw error
            }

    fun observeAuditLogsAdmin(): Flow<List<AuditLog>> =
        db.collection("auditLogs")
            .snapshots()
            .map { snap -> snap.toObjects(AuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .catch { error ->
                safeFirestoreError(error, OperationType.LIST, "auditLogs")
                throw error
            }

    suspend fun logAuditEvent(action: String, entityType: String, entityId: String, details: String): Result<Unit> =
        try {
            val user = auth.currentUser ?: error("Not signed in")
            db.collection("auditLogs").document().set(
                mapOf(
                    "actorUid" to user.uid,
                    "actorEmail" to (user.email ?: "admin@animeverse.app").take(120),
                    "action" to action.take(60),
                    "entityType" to entityType.take(40),
                    "entityId" to sanitizeId(entityId),
                    "details" to details.take(400),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "auditLogs")
            Result.failure(e)
        }

    suspend fun seedDemoCatalog(): Result<Unit> =
        try {
            requireUserId()
            val batch = db.batch()
            DemoCatalogSeed.categories.forEach { cat ->
                val ref = db.collection("categories").document(sanitizeId(cat.id))
                batch.set(
                    ref,
                    mapOf(
                        "name" to cat.name,
                        "slug" to cat.slug,
                        "iconKey" to cat.iconKey,
                        "active" to true,
                        "sortOrder" to cat.sortOrder,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            AnimeSeriesSeed.series.forEach { s ->
                val ref = db.collection("animeSeries").document(sanitizeId(s.id))
                batch.set(
                    ref,
                    mapOf(
                        "name" to s.name,
                        "slug" to s.slug,
                        "genre" to s.genre,
                        "tagline" to s.tagline,
                        "description" to s.description,
                        "imageKey" to s.imageKey,
                        "accentColorHex" to s.accentColorHex,
                        "rating" to s.rating,
                        "featured" to s.featured,
                        "active" to true,
                        "sortOrder" to s.sortOrder,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            AnimeSeriesSeed.characters.forEach { ch ->
                val ref = db.collection("characters").document(sanitizeId(ch.id))
                batch.set(
                    ref,
                    mapOf(
                        "seriesId" to ch.seriesId,
                        "name" to ch.name,
                        "role" to ch.role,
                        "description" to ch.description,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            DemoCatalogSeed.allProducts.forEach { p ->
                val ref = db.collection("products").document(sanitizeId(p.id))
                val map = mutableMapOf<String, Any>(
                    "name" to p.name,
                    "sku" to p.sku,
                    "categoryId" to p.categoryId,
                    "seriesId" to p.seriesId,
                    "series" to p.series,
                    "characterName" to p.characterName,
                    "brand" to p.brand,
                    "edition" to p.edition,
                    "productType" to p.productType,
                    "description" to p.description,
                    "imageKey" to p.imageKey,
                    "priceCents" to p.priceCents,
                    "stock" to p.stock,
                    "rating" to p.rating,
                    "reviewCount" to p.reviewCount,
                    "featured" to p.featured,
                    "trending" to p.trending,
                    "bestSeller" to p.bestSeller,
                    "newArrival" to p.newArrival,
                    "limitedEdition" to p.limitedEdition,
                    "upcoming" to p.upcoming,
                    "active" to true,
                    "tags" to p.tags,
                    "variantOptions" to p.variantOptions,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                p.salePriceCents?.let { map["salePriceCents"] = it }
                batch.set(ref, map)
            }
            DemoCatalogSeed.coupons.forEach { c ->
                val ref = db.collection("coupons").document(sanitizeId(c.id))
                batch.set(
                    ref,
                    mapOf(
                        "code" to c.code,
                        "discountType" to c.discountType,
                        "value" to c.value,
                        "minOrderCents" to c.minOrderCents,
                        "active" to c.active,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            DemoCatalogSeed.banners.forEach { b ->
                val ref = db.collection("banners").document(sanitizeId(b.id))
                batch.set(
                    ref,
                    mapOf(
                        "title" to b.title,
                        "subtitle" to b.subtitle,
                        "ctaLabel" to b.ctaLabel,
                        "imageKey" to b.imageKey,
                        "active" to b.active,
                        "sortOrder" to b.sortOrder,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            logAuditEvent(
                "SEED_CATALOG",
                "Catalog",
                "demo_seed",
                "Seeded ${AnimeSeriesSeed.series.size} series, ${AnimeSeriesSeed.characters.size} characters, ${DemoCatalogSeed.categories.size} categories, ${DemoCatalogSeed.allProducts.size} products"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "products")
            Result.failure(e)
        }

    suspend fun upsertProductAdmin(product: Product): Result<Unit> =
        try {
            requireUserId()
            val isNew = product.id.isBlank()
            val docId = if (isNew) "av_p_${System.currentTimeMillis()}" else sanitizeId(product.id)
            val docRef = db.collection("products").document(docId)
            val baseMap = mutableMapOf<String, Any>(
                "name" to product.name.trim().take(120),
                "sku" to product.sku.trim().uppercase(Locale.US).take(40),
                "categoryId" to product.categoryId.ifBlank { "anime_figures" }.take(64),
                "seriesId" to product.seriesId.trim().take(64),
                "series" to product.series.trim().ifBlank { "Original Series" }.take(80),
                "characterName" to product.characterName.trim().take(80),
                "brand" to product.brand.trim().ifBlank { "AnimeVerse Studio" }.take(60),
                "edition" to product.edition.trim().ifBlank { "Standard" }.take(60),
                "productType" to product.productType.trim().take(50),
                "description" to product.description.trim().take(2000),
                "imageKey" to product.imageKey.ifBlank { "img_prod_figure" }.take(120),
                "priceCents" to product.priceCents.coerceAtLeast(0L),
                "stock" to product.stock.coerceAtLeast(0L),
                "rating" to product.rating.coerceIn(0.0, 5.0),
                "reviewCount" to product.reviewCount.coerceAtLeast(0L),
                "featured" to product.featured,
                "trending" to product.trending,
                "bestSeller" to product.bestSeller,
                "newArrival" to product.newArrival,
                "limitedEdition" to product.limitedEdition,
                "upcoming" to product.upcoming,
                "active" to product.active,
                "tags" to product.tags.take(15),
                "variantOptions" to product.variantOptions.ifEmpty { listOf("Standard Edition") }.take(12),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            product.salePriceCents?.takeIf { it in 1..<product.priceCents }?.let {
                baseMap["salePriceCents"] = it
            }
            if (isNew) {
                baseMap["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(baseMap).await()
            } else {
                docRef.update(baseMap).await()
            }
            logAuditEvent(
                action = if (isNew) "CREATE_PRODUCT" else "UPDATE_PRODUCT",
                entityType = "Product",
                entityId = docId,
                details = "${product.name} · Stock: ${product.stock}"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "products")
            Result.failure(e)
        }

    suspend fun archiveProductAdmin(productId: String): Result<Unit> =
        try {
            requireUserId()
            db.collection("products").document(productId).update(
                mapOf("active" to false, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            logAuditEvent("ARCHIVE_PRODUCT", "Product", productId, "Archived product from storefront")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "products/$productId")
            Result.failure(e)
        }

    suspend fun updateOrderStatusAdmin(
        orderId: String,
        fulfillmentStatus: FulfillmentStatus,
        paymentStatus: PaymentStatus,
        trackingNumber: String
    ): Result<Unit> =
        try {
            requireUserId()
            db.collection("orders").document(orderId).update(
                mapOf(
                    "fulfillmentStatus" to fulfillmentStatus.code,
                    "paymentStatus" to paymentStatus.code,
                    "trackingNumber" to trackingNumber.trim().take(64),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            logAuditEvent(
                "UPDATE_ORDER",
                "Order",
                orderId,
                "Status=${fulfillmentStatus.code}, Payment=${paymentStatus.code}, Tracking=${trackingNumber.trim()}"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "orders/$orderId")
            Result.failure(e)
        }

    suspend fun saveCouponAdmin(coupon: Coupon): Result<Unit> =
        try {
            requireUserId()
            val cleanCode = coupon.code.trim().uppercase(Locale.US).take(32)
            val docId = if (coupon.id.isBlank()) sanitizeId(cleanCode.lowercase(Locale.US)) else sanitizeId(coupon.id)
            val docRef = db.collection("coupons").document(docId)
            val exists = docRef.get().await().exists()
            val map = mutableMapOf<String, Any>(
                "code" to cleanCode,
                "discountType" to coupon.discountType,
                "value" to coupon.value.coerceAtLeast(0L),
                "minOrderCents" to coupon.minOrderCents.coerceAtLeast(0L),
                "active" to coupon.active,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (exists) {
                docRef.update(map).await()
            } else {
                map["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(map).await()
            }
            logAuditEvent("SAVE_COUPON", "Coupon", docId, "$cleanCode (${coupon.discountType} ${coupon.value})")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "coupons")
            Result.failure(e)
        }

    suspend fun saveBannerAdmin(banner: PromoBanner): Result<Unit> =
        try {
            requireUserId()
            val docId = if (banner.id.isBlank()) "banner_${System.currentTimeMillis()}" else sanitizeId(banner.id)
            val docRef = db.collection("banners").document(docId)
            val exists = docRef.get().await().exists()
            val map = mutableMapOf<String, Any>(
                "title" to banner.title.trim().take(100),
                "subtitle" to banner.subtitle.trim().take(200),
                "ctaLabel" to banner.ctaLabel.trim().take(40),
                "imageKey" to banner.imageKey.ifBlank { "img_hero_banner" }.take(120),
                "active" to banner.active,
                "sortOrder" to banner.sortOrder.coerceIn(0L, 100L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (exists) {
                docRef.update(map).await()
            } else {
                map["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(map).await()
            }
            logAuditEvent("SAVE_BANNER", "Banner", docId, banner.title.take(60))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "banners")
            Result.failure(e)
        }

    suspend fun upsertAnimeSeriesAdmin(series: AnimeSeries): Result<Unit> =
        try {
            requireUserId()
            val isNew = series.id.isBlank()
            val slug = series.slug.ifBlank {
                series.name.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "-").trim('-')
            }.ifBlank { "series-${System.currentTimeMillis()}" }.take(80)
            val docId = if (isNew) sanitizeId(slug.replace("-", "_")) else sanitizeId(series.id)
            val docRef = db.collection("animeSeries").document(docId)
            val exists = docRef.get().await().exists()
            val map = mutableMapOf<String, Any>(
                "name" to series.name.trim().take(80),
                "slug" to slug,
                "genre" to series.genre.trim().ifBlank { "Action" }.take(60),
                "tagline" to series.tagline.trim().take(120),
                "description" to series.description.trim().take(1000),
                "imageKey" to series.imageKey.ifBlank { "img_hero_banner" }.take(120),
                "accentColorHex" to series.accentColorHex.ifBlank { "#00A3FF" }.take(16),
                "rating" to series.rating.coerceIn(0.0, 5.0),
                "featured" to series.featured,
                "active" to series.active,
                "sortOrder" to series.sortOrder.coerceIn(0L, 1000L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (exists) {
                docRef.update(map).await()
            } else {
                map["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(map).await()
            }
            logAuditEvent(
                if (exists) "UPDATE_SERIES" else "CREATE_SERIES",
                "AnimeSeries",
                docId,
                "${series.name} (${series.genre})"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "animeSeries")
            Result.failure(e)
        }

    suspend fun archiveAnimeSeriesAdmin(seriesId: String): Result<Unit> =
        try {
            requireUserId()
            db.collection("animeSeries").document(seriesId).update(
                mapOf("active" to false, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            logAuditEvent("ARCHIVE_SERIES", "AnimeSeries", seriesId, "Archived anime series")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "animeSeries/$seriesId")
            Result.failure(e)
        }

    suspend fun upsertCharacterAdmin(character: AnimeCharacter): Result<Unit> =
        try {
            requireUserId()
            val isNew = character.id.isBlank()
            val docId = if (isNew) "ch_${System.currentTimeMillis()}" else sanitizeId(character.id)
            val docRef = db.collection("characters").document(docId)
            val exists = docRef.get().await().exists()
            val map = mutableMapOf<String, Any>(
                "seriesId" to character.seriesId.trim().take(64),
                "name" to character.name.trim().take(80),
                "role" to character.role.trim().ifBlank { "Hero" }.take(60),
                "description" to character.description.trim().take(500),
                "active" to character.active,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (exists) {
                docRef.update(map).await()
            } else {
                map["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(map).await()
            }
            logAuditEvent(
                if (exists) "UPDATE_CHARACTER" else "CREATE_CHARACTER",
                "AnimeCharacter",
                docId,
                "${character.name} (${character.seriesId})"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "characters")
            Result.failure(e)
        }

    suspend fun deleteCharacterAdmin(characterId: String): Result<Unit> =
        try {
            requireUserId()
            db.collection("characters").document(characterId).delete().await()
            logAuditEvent("DELETE_CHARACTER", "AnimeCharacter", characterId, "Removed character tag")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "characters/$characterId")
            Result.failure(e)
        }
}
