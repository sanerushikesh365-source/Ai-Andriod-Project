package com.example

import com.example.data.CartItem
import com.example.data.Coupon
import com.example.data.CouponType
import com.example.data.FulfillmentStatus
import com.example.data.PaymentStatus
import com.example.data.ShippingMethod
import com.example.data.calculateCartSummary
import com.example.ui.viewmodel.formatPrice
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AnimeVerseUnitTest {

    @Test
    fun cartSummary_appliesPercentCouponAndFreeShippingOver150() {
        val items = listOf(
            CartItem(productId = "p1", productName = "Figure", unitPriceCents = 16900, quantity = 1)
        )
        val coupon = Coupon(
            code = "ANIME10",
            discountType = CouponType.PERCENT.code,
            value = 10,
            minOrderCents = 5000,
            active = true
        )
        val summary = calculateCartSummary(items, ShippingMethod.STANDARD, coupon)
        assertEquals(16900L, summary.subtotalCents)
        assertEquals(1690L, summary.discountCents)
        assertEquals(0L, summary.shippingCents)
        assertEquals(15210L, summary.totalCents)
        assertTrue(summary.freeShippingUnlocked)
    }

    @Test
    fun cartSummary_rejectsCouponBelowMinimumSubtotal() {
        val items = listOf(
            CartItem(productId = "p2", productName = "Keychain", unitPriceCents = 2800, quantity = 1)
        )
        val coupon = Coupon(
            code = "VIP20",
            discountType = CouponType.PERCENT.code,
            value = 20,
            minOrderCents = 15000,
            active = true
        )
        val summary = calculateCartSummary(items, ShippingMethod.STANDARD, coupon)
        assertNull(summary.appliedCoupon)
        assertEquals(0L, summary.discountCents)
        assertEquals(900L, summary.shippingCents)
        assertEquals(3700L, summary.totalCents)
        assertFalse(summary.freeShippingUnlocked)
    }

    @Test
    fun cartSummary_freeshipCouponWaivesExpressShipping() {
        val items = listOf(
            CartItem(productId = "p3", productName = "Hoodie", unitPriceCents = 7400, quantity = 1)
        )
        val coupon = Coupon(
            code = "FREESHIP",
            discountType = CouponType.FREESHIP.code,
            value = 0,
            minOrderCents = 0,
            active = true
        )
        val summary = calculateCartSummary(items, ShippingMethod.EXPRESS, coupon)
        assertEquals(0L, summary.shippingCents)
        assertEquals(7400L, summary.totalCents)
        assertTrue(summary.freeShippingUnlocked)
    }

    @Test
    fun statusEnums_fallBackSafelyOnUnknownCodes() {
        assertEquals(FulfillmentStatus.PENDING, FulfillmentStatus.fromCode("UNKNOWN_STATE"))
        assertEquals(PaymentStatus.DEMO_PENDING, PaymentStatus.fromCode("INVALID"))
        assertEquals(FulfillmentStatus.SHIPPED, FulfillmentStatus.fromCode("SHIPPED"))
    }

    @Test
    fun formatPrice_formatsCentsAccurately() {
        assertEquals("$0.00", formatPrice(0L))
        assertEquals("$169.00", formatPrice(16900L))
        assertEquals("$28.05", formatPrice(2805L))
    }
}
