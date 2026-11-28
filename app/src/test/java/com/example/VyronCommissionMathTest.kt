package com.example

import androidx.compose.ui.graphics.Color
import com.example.model.CatalogProduct
import com.example.model.CatalogService
import com.example.model.ReferralSettings
import com.example.model.ServiceAccessLevel
import com.example.model.defaultServiceAccessRules
import com.example.model.effectiveAccessLevel
import com.example.model.formatBdt
import com.example.model.formatBps
import com.example.model.maskBdPhone
import com.example.model.resolveCatalogColor
import com.example.model.toServiceCatalogItem
import com.example.model.vyronDefaultShopProducts
import com.example.model.vyronDefaultTwelveServices
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VyronCommissionMathTest {

    @Test
    fun integerPaisaCommissionCalculation_avoidsFloatingPointRounding() {
        val eligibleAmountPaisa = 100_000L // ৳1,000.00
        val commissionRateBps = 500L      // 5.00%
        val commissionPaisa = (eligibleAmountPaisa * commissionRateBps) / 10_000L
        assertEquals(5_000L, commissionPaisa) // ৳50.00
        assertEquals("৳50", formatBdt(commissionPaisa))
        assertEquals("৳1,000", formatBdt(eligibleAmountPaisa))
        assertEquals("5%", formatBps(commissionRateBps))
    }

    @Test
    fun phoneMasking_protectsCustomerPrivacyByDefault() {
        assertEquals("017XXXXX678", maskBdPhone("01712345678"))
        assertEquals("01XXXXXXXXX", maskBdPhone(""))
    }

    @Test
    fun cashbackTiers_differentiateCustomerAndBusinessMember() {
        val settings = ReferralSettings()
        val customerRate = settings.customerCashbackRatesBps["ECOMMERCE"] ?: 0L
        val memberRate = settings.memberCashbackRatesBps["ECOMMERCE"] ?: 0L
        assertEquals(150L, customerRate)
        assertEquals(350L, memberRate)
    }

    @Test
    fun serviceAccessLevels_parsePublicAndAccountRequiredSafely() {
        assertEquals(ServiceAccessLevel.PUBLIC, ServiceAccessLevel.fromRaw(defaultServiceAccessRules["s7"]))
        assertEquals(ServiceAccessLevel.PUBLIC, ServiceAccessLevel.fromRaw(defaultServiceAccessRules["s6"]))
        assertEquals(ServiceAccessLevel.ACCOUNT_REQUIRED, ServiceAccessLevel.fromRaw(defaultServiceAccessRules["s1"]))
        assertEquals(ServiceAccessLevel.ACCOUNT_REQUIRED, ServiceAccessLevel.fromRaw(defaultServiceAccessRules["p1"]))
        assertEquals(ServiceAccessLevel.ACCOUNT_REQUIRED, ServiceAccessLevel.fromRaw(null))
        assertEquals(ServiceAccessLevel.ACCOUNT_REQUIRED, ServiceAccessLevel.fromRaw("UNKNOWN"))
    }

    @Test
    fun lifetimeBusinessMembership_hasZeroDurationAndPersistsAcrossSessions() {
        val settings = ReferralSettings()
        assertEquals(0L, settings.membershipDurationDays)
        assertEquals(49900L, settings.membershipPricePaisa)
        val activeMember = com.example.model.VyronUser(
            uid = "u1",
            membershipStatus = "ACTIVE",
            membershipExpiryMillis = 0L
        )
        assertEquals(true, activeMember.isActiveBusinessMember)
    }

    @Test
    fun catalogProductConversion_filtersBlankImagesAndClampsRatingAndStock() {
        val product = CatalogProduct(
            id = "p_custom",
            title = "Smart Speaker",
            subtitle = "360° Audio",
            description = "Rich bass speaker",
            shopCategory = "",
            pricePaisa = 299900L,
            shippingPaisa = 6000L,
            rating = 6.2,
            stockCount = -4L,
            imageUrls = listOf("", "https://example.com/1.jpg", "   ", "https://example.com/2.jpg"),
            bannerUrl = "https://example.com/banner.jpg",
            tintHex = "#EC4899",
            iconKey = "HEADPHONES",
            notePlaceholder = ""
        )
        val mapped = product.toServiceCatalogItem()
        assertEquals("p_custom", mapped.id)
        assertEquals("ECOMMERCE", mapped.category)
        assertEquals("Electronics", mapped.shopCategory)
        assertEquals(5.0f, mapped.rating)
        assertEquals(0, mapped.stockCount)
        assertEquals(listOf("https://example.com/1.jpg", "https://example.com/2.jpg"), mapped.imageUrls)
        assertEquals("https://example.com/1.jpg", mapped.imageUrl)
        assertEquals("https://example.com/banner.jpg", mapped.bannerUrl)
        assertNull(mapped.defaultImageResId)
        assertNull(mapped.defaultBannerResId)
        assertEquals("Delivery area & contact note", mapped.notePlaceholder)
    }

    @Test
    fun catalogServiceConversion_preservesBanglaTitleImageBannerAndAccessLevel() {
        val service = CatalogService(
            id = "s_custom",
            title = "Islamic Corner",
            banglaTitle = "ইসলামিক কর্নার",
            subtitle = "Prayer & Quran",
            description = "Daily Islamic utilities",
            serviceCategory = "ISLAMIC",
            pricePaisa = 0L,
            shippingPaisa = 0L,
            imageUrl = "https://example.com/service.png",
            bannerUrl = "https://example.com/service_banner.png",
            iconKey = "ISLAMIC",
            tintHex = "#10B981",
            notePlaceholder = "",
            accessLevel = "PUBLIC",
            popular = true,
            sortOrder = 5L
        )
        val mapped = service.toServiceCatalogItem()
        assertEquals("s_custom", mapped.id)
        assertEquals("ইসলামিক কর্নার", mapped.banglaTitle)
        assertEquals("https://example.com/service.png", mapped.imageUrl)
        assertEquals(listOf("https://example.com/service.png"), mapped.imageUrls)
        assertEquals("https://example.com/service_banner.png", mapped.bannerUrl)
        assertNull(mapped.defaultImageResId)
        assertNull(mapped.defaultBannerResId)
        assertEquals(true, mapped.popular)
        assertEquals("PUBLIC", mapped.defaultAccessLevel)

        // effectiveAccessLevel uses override first, then item's defaultAccessLevel
        assertEquals(ServiceAccessLevel.PUBLIC, effectiveAccessLevel(mapped, emptyMap()))
        assertEquals(
            ServiceAccessLevel.ACCOUNT_REQUIRED,
            effectiveAccessLevel(mapped, mapOf("s_custom" to "ACCOUNT_REQUIRED"))
        )
    }

    @Test
    fun resolveCatalogColor_handlesValidAndInvalidHexSafely() {
        val fallback = Color(0xFFD81B60)
        assertEquals(Color(0xFF10B981), resolveCatalogColor("#10B981", fallback))
        assertEquals(Color(0x80EC4899), resolveCatalogColor("80EC4899", fallback))
        assertEquals(fallback, resolveCatalogColor("not-a-hex", fallback))
        assertEquals(fallback, resolveCatalogColor("#123", fallback))
    }

    @Test
    fun defaultProductsAndServices_haveUniqueIconsImagesAndBannersWithoutReuse() {
        val products = vyronDefaultShopProducts
        assertEquals(5, products.size)
        val productImageIds = products.mapNotNull { it.defaultImageResId }
        val productBannerIds = products.mapNotNull { it.defaultBannerResId }
        assertEquals(products.size, productImageIds.toSet().size)
        assertEquals(products.size, productBannerIds.toSet().size)
        assertEquals(products.size, products.map { it.iconKey }.toSet().size)

        val services = vyronDefaultTwelveServices
        assertEquals(12, services.size)
        val serviceImageIds = services.mapNotNull { it.defaultImageResId }
        val serviceBannerIds = services.mapNotNull { it.defaultBannerResId }
        assertEquals(services.size, serviceImageIds.toSet().size)
        assertEquals(services.size, serviceBannerIds.toSet().size)
        assertEquals(services.size, services.map { it.icon }.toSet().size)
        assertEquals(services.size, services.map { it.tintHex }.toSet().size)

        // Verify no image or banner resource is reused across products and services combined
        val allVisualResources = productImageIds + productBannerIds + serviceImageIds + serviceBannerIds
        assertEquals(allVisualResources.size, allVisualResources.toSet().size)

        // Verify synced Firestore default IDs still resolve bundled default image & banner fallbacks
        val syncedDefaultProd = CatalogProduct(id = "p1", title = "Wireless Headphones", iconKey = "HEADPHONES").toServiceCatalogItem()
        val syncedDefaultSvc = CatalogService(id = "s3", title = "Digital Services", iconKey = "COMPUTER").toServiceCatalogItem()
        assertTrue(syncedDefaultProd.defaultImageResId != null && syncedDefaultProd.defaultBannerResId != null)
        assertTrue(syncedDefaultSvc.defaultImageResId != null && syncedDefaultSvc.defaultBannerResId != null)
    }
}

