package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val BOOTSTRAPPED_ADMIN_EMAIL = "sanerushikesh363@gmail.com"

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class SortOption(val label: String) {
    POPULARITY("Popularity"),
    NEWEST("Newest"),
    PRICE_LOW_HIGH("Price: Low to High"),
    PRICE_HIGH_LOW("Price: High to Low"),
    HIGHEST_RATED("Highest Rated")
}

enum class FulfillmentStatus(val code: String, val label: String) {
    PENDING("PENDING", "Pending"),
    CONFIRMED("CONFIRMED", "Confirmed"),
    PROCESSING("PROCESSING", "Processing"),
    SHIPPED("SHIPPED", "Shipped"),
    DELIVERED("DELIVERED", "Delivered"),
    CANCEL_REQUESTED("CANCEL_REQUESTED", "Cancel Requested"),
    CANCELLED("CANCELLED", "Cancelled");

    companion object {
        fun fromCode(raw: String): FulfillmentStatus =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

enum class PaymentStatus(val code: String, val label: String) {
    DEMO_PENDING("DEMO_PENDING", "Demo Pending"),
    DEMO_AUTHORIZED("DEMO_AUTHORIZED", "Demo Authorized"),
    REFUND_REQUESTED("REFUND_REQUESTED", "Refund Requested"),
    REFUNDED("REFUNDED", "Refunded");

    companion object {
        fun fromCode(raw: String): PaymentStatus =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: DEMO_PENDING
    }
}

enum class CouponType(val code: String, val label: String) {
    PERCENT("PERCENT", "% Off"),
    FIXED("FIXED", "Fixed Off"),
    FREESHIP("FREESHIP", "Free Ship");

    companion object {
        fun fromCode(raw: String): CouponType =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: PERCENT
    }
}

enum class ShippingMethod(val label: String, val subtitle: String, val costCents: Long) {
    STANDARD("Standard Ground", "5–7 business days · Free over $50", 900L),
    EXPRESS("Express Air", "2–3 business days · Tracked", 1900L),
    COLLECTOR("Collector Armored", "Next-day insured foam box", 3400L)
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val photoUrl: String = "",
    val role: String = "customer",
    val darkMode: Boolean = true,
    val newsletterOptIn: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Category(
    @DocumentId val id: String = "",
    val name: String = "",
    val slug: String = "",
    val iconKey: String = "category",
    val active: Boolean = true,
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AnimeSeries(
    @DocumentId val id: String = "",
    val name: String = "",
    val slug: String = "",
    val genre: String = "Action",
    val tagline: String = "",
    val description: String = "",
    val imageKey: String = "img_hero_banner",
    val accentColorHex: String = "#00A3FF",
    val rating: Double = 4.8,
    val featured: Boolean = false,
    val active: Boolean = true,
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AnimeCharacter(
    @DocumentId val id: String = "",
    val seriesId: String = "",
    val name: String = "",
    val role: String = "Hero",
    val description: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Product(
    @DocumentId val id: String = "",
    val name: String = "",
    val sku: String = "",
    val categoryId: String = "",
    val seriesId: String = "",
    val series: String = "",
    val characterName: String = "",
    val brand: String = "AnimeVerse Studio",
    val edition: String = "Standard",
    val productType: String = "",
    val description: String = "",
    val imageKey: String = "img_prod_figure",
    val priceCents: Long = 0L,
    val salePriceCents: Long? = null,
    val stock: Long = 0L,
    val rating: Double = 4.8,
    val reviewCount: Long = 0L,
    val featured: Boolean = false,
    val trending: Boolean = false,
    val bestSeller: Boolean = false,
    val newArrival: Boolean = false,
    val limitedEdition: Boolean = false,
    val upcoming: Boolean = false,
    val active: Boolean = true,
    val tags: List<String> = emptyList(),
    val variantOptions: List<String> = listOf("Standard Edition"),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val effectivePriceCents: Long
        get() = salePriceCents?.takeIf { it in 1..<priceCents } ?: priceCents

    val hasDiscount: Boolean
        get() = salePriceCents != null && salePriceCents in 1..<priceCents

    val discountPercent: Int
        get() = if (hasDiscount && priceCents > 0L) {
            (((priceCents - effectivePriceCents).toDouble() / priceCents.toDouble()) * 100.0).toInt()
        } else 0
}

@Keep
@IgnoreExtraProperties
data class CartItem(
    @DocumentId val id: String = "",
    val productId: String = "",
    val productName: String = "",
    val sku: String = "",
    val imageKey: String = "img_prod_figure",
    val variantLabel: String = "Standard Edition",
    val unitPriceCents: Long = 0L,
    val quantity: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val lineTotalCents: Long get() = unitPriceCents * quantity
}

@Keep
@IgnoreExtraProperties
data class WishlistItem(
    @DocumentId val id: String = "",
    val productId: String = "",
    val productName: String = "",
    val imageKey: String = "img_prod_figure",
    val priceCents: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Address(
    @DocumentId val id: String = "",
    val recipientName: String = "",
    val phone: String = "",
    val streetLine: String = "",
    val city: String = "",
    val state: String = "",
    val postalCode: String = "",
    val country: String = "USA",
    val defaultAddress: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun formatted(): String = "$streetLine, $city, $state $postalCode, $country"
}

@Keep
@IgnoreExtraProperties
data class OrderRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val orderNumber: String = "",
    val customerName: String = "",
    val customerEmail: String = "",
    val shippingAddress: String = "",
    val shippingMethod: String = "",
    val couponCode: String = "",
    val itemsSummary: List<String> = emptyList(),
    val subtotalCents: Long = 0L,
    val discountCents: Long = 0L,
    val shippingCents: Long = 0L,
    val totalCents: Long = 0L,
    val paymentStatus: String = PaymentStatus.DEMO_PENDING.code,
    val fulfillmentStatus: String = FulfillmentStatus.PENDING.code,
    val trackingNumber: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ProductReview(
    @DocumentId val id: String = "",
    val productId: String = "",
    val userId: String = "",
    val authorName: String = "",
    val rating: Long = 5L,
    val title: String = "",
    val body: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Coupon(
    @DocumentId val id: String = "",
    val code: String = "",
    val discountType: String = CouponType.PERCENT.code,
    val value: Long = 0L,
    val minOrderCents: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PromoBanner(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val ctaLabel: String = "Shop Now",
    val imageKey: String = "img_hero_banner",
    val active: Boolean = true,
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AuditLog(
    @DocumentId val id: String = "",
    val actorUid: String = "",
    val actorEmail: String = "",
    val action: String = "",
    val entityType: String = "",
    val entityId: String = "",
    val details: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class CartPricingSummary(
    val subtotalCents: Long = 0L,
    val discountCents: Long = 0L,
    val shippingCents: Long = 0L,
    val totalCents: Long = 0L,
    val appliedCoupon: Coupon? = null,
    val freeShippingUnlocked: Boolean = false
)

data class CatalogFilter(
    val categoryId: String? = null,
    val seriesId: String? = null,
    val series: String? = null,
    val characterName: String? = null,
    val brand: String? = null,
    val edition: String? = null,
    val productType: String? = null,
    val maxPriceCents: Long = 50000L,
    val minRating: Double = 0.0,
    val inStockOnly: Boolean = false,
    val sortOption: SortOption = SortOption.POPULARITY,
    val collectionTag: String? = null
)

fun calculateCartSummary(
    items: List<CartItem>,
    shippingMethod: ShippingMethod,
    coupon: Coupon?
): CartPricingSummary {
    val subtotal = items.sumOf { it.unitPriceCents * it.quantity }
    if (subtotal <= 0L) return CartPricingSummary()

    val validCoupon = coupon?.takeIf { it.active && subtotal >= it.minOrderCents }
    val discount = when (validCoupon?.let { CouponType.fromCode(it.discountType) }) {
        CouponType.PERCENT -> (subtotal * validCoupon.value.coerceIn(0L, 90L)) / 100L
        CouponType.FIXED -> validCoupon.value.coerceAtMost(subtotal)
        else -> 0L
    }

    val freeShipBySubtotal = subtotal >= 5000L
    val freeShipByCoupon = validCoupon != null && CouponType.fromCode(validCoupon.discountType) == CouponType.FREESHIP
    val shipping = if (freeShipBySubtotal && shippingMethod == ShippingMethod.STANDARD || freeShipByCoupon) {
        0L
    } else {
        shippingMethod.costCents
    }

    val total = (subtotal - discount + shipping).coerceAtLeast(0L)
    return CartPricingSummary(
        subtotalCents = subtotal,
        discountCents = discount,
        shippingCents = shipping,
        totalCents = total,
        appliedCoupon = validCoupon,
        freeShippingUnlocked = freeShipBySubtotal || freeShipByCoupon
    )
}
