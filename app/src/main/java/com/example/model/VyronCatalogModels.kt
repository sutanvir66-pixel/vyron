package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.Bloodtype
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class BrandConfig(
    @DocumentId val id: String = "branding",
    val logoUrl: String = "",
    val brandName: String = "VYRON",
    val tagline: String = "One Platform. Endless Possibilities.",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class HeroBannerConfig(
    @DocumentId val id: String = "heroBanner",
    val title: String = "Smart Life\nMade Easy",
    val subtitle: String = "Shop • Recharge • Pay • More",
    val buttonText: String = "Explore Now",
    val imageUrl: String = "",
    val isVisible: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CatalogProduct(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val description: String = "",
    val shopCategory: String = "Electronics",
    val pricePaisa: Long = 0L,
    val shippingPaisa: Long = 6000L,
    val rating: Double = 4.6,
    val stockCount: Long = 25L,
    val imageUrls: List<String> = emptyList(),
    val bannerUrl: String = "",
    val tintHex: String = "#D81B60",
    val iconKey: String = "SHOPPING",
    val notePlaceholder: String = "Delivery area & contact note",
    val active: Boolean = true,
    val sortOrder: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CatalogService(
    @DocumentId val id: String = "",
    val title: String = "",
    val banglaTitle: String = "",
    val subtitle: String = "",
    val description: String = "",
    val serviceCategory: String = "OTHER",
    val pricePaisa: Long = 0L,
    val shippingPaisa: Long = 0L,
    val imageUrl: String = "",
    val bannerUrl: String = "",
    val iconKey: String = "APPS",
    val tintHex: String = "#D81B60",
    val notePlaceholder: String = "Enter order details",
    val accessLevel: String = "ACCOUNT_REQUIRED",
    val popular: Boolean = false,
    val active: Boolean = true,
    val sortOrder: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

data class ServiceCatalogItem(
    val id: String,
    val title: String,
    val banglaTitle: String = title,
    val subtitle: String,
    val description: String,
    val category: String,
    val shopCategory: String = "All",
    val rating: Float = 4.6f,
    val pricePaisa: Long,
    val shippingPaisa: Long,
    val icon: ImageVector,
    val tint: Color,
    val notePlaceholder: String = "Add number, delivery address, or custom option...",
    val imageUrl: String = "",
    val imageUrls: List<String> = emptyList(),
    val bannerUrl: String = "",
    @DrawableRes val defaultImageResId: Int? = null,
    @DrawableRes val defaultBannerResId: Int? = null,
    val stockCount: Int = 25,
    val iconKey: String = "APPS",
    val tintHex: String = "#D81B60",
    val popular: Boolean = false,
    val sortOrder: Long = 0L,
    val defaultAccessLevel: String = "ACCOUNT_REQUIRED",
)

fun resolveCatalogIcon(key: String): ImageVector = when (key.uppercase()) {
    "HEADPHONES" -> Icons.Rounded.Headphones
    "WATCH" -> Icons.Rounded.Watch
    "SHOES" -> Icons.AutoMirrored.Rounded.DirectionsBike
    "BACKPACK" -> Icons.Rounded.Backpack
    "LAMP" -> Icons.Rounded.Lightbulb
    "PHONE" -> Icons.Rounded.PhoneAndroid
    "WIFI" -> Icons.Rounded.Wifi
    "MINUTE" -> Icons.Rounded.PhoneInTalk
    "BILL" -> Icons.AutoMirrored.Rounded.ReceiptLong
    "ISLAMIC" -> Icons.Rounded.Mosque
    "BLOOD" -> Icons.Rounded.Bloodtype
    "COMPUTER", "DESIGNSERVICES" -> Icons.Rounded.DesignServices
    "JOBS" -> Icons.Rounded.BusinessCenter
    "MEDICAL" -> Icons.Rounded.MedicalServices
    "RIDE" -> Icons.Rounded.DirectionsCar
    "SHIPPING" -> Icons.Rounded.LocalShipping
    "STORE" -> Icons.Rounded.Storefront
    "SHOPPING" -> Icons.Rounded.ShoppingBag
    else -> Icons.Rounded.Apps
}

@DrawableRes
fun resolveDefaultProductImageRes(id: String): Int? = when (id) {
    "p1" -> R.drawable.img_prod_headphones
    "p2" -> R.drawable.img_prod_smartwatch
    "p3" -> R.drawable.img_prod_shoes
    "p4" -> R.drawable.img_prod_backpack
    "p5" -> R.drawable.img_prod_lamp
    else -> null
}

@DrawableRes
fun resolveDefaultProductBannerRes(id: String): Int? = when (id) {
    "p1" -> R.drawable.img_banner_prod_headphones
    "p2" -> R.drawable.img_banner_prod_smartwatch
    "p3" -> R.drawable.img_banner_prod_shoes
    "p4" -> R.drawable.img_banner_prod_backpack
    "p5" -> R.drawable.img_banner_prod_lamp
    else -> null
}

@DrawableRes
fun resolveDefaultServiceImageRes(id: String): Int? = when (id) {
    "s1" -> R.drawable.img_svc_recharge
    "s2" -> R.drawable.img_svc_internet
    "s9" -> R.drawable.img_svc_minute
    "s10" -> R.drawable.img_svc_utility
    "s7" -> R.drawable.img_svc_islamic
    "s6" -> R.drawable.img_svc_blood
    "s3" -> R.drawable.img_svc_digital
    "s5" -> R.drawable.img_svc_jobs
    "s11" -> R.drawable.img_svc_doctor
    "s12" -> R.drawable.img_svc_ride
    "s13" -> R.drawable.img_svc_courier
    "s8" -> R.drawable.img_svc_localshop
    else -> null
}

@DrawableRes
fun resolveDefaultServiceBannerRes(id: String): Int? = when (id) {
    "s1" -> R.drawable.img_banner_svc_recharge
    "s2" -> R.drawable.img_banner_svc_internet
    "s9" -> R.drawable.img_banner_svc_minute
    "s10" -> R.drawable.img_banner_svc_utility
    "s7" -> R.drawable.img_banner_svc_islamic
    "s6" -> R.drawable.img_banner_svc_blood
    "s3" -> R.drawable.img_banner_svc_digital
    "s5" -> R.drawable.img_banner_svc_jobs
    "s11" -> R.drawable.img_banner_svc_doctor
    "s12" -> R.drawable.img_banner_svc_ride
    "s13" -> R.drawable.img_banner_svc_courier
    "s8" -> R.drawable.img_banner_svc_localshop
    else -> null
}

fun resolveCatalogColor(hex: String, fallback: Color = Color(0xFFD81B60)): Color {
    return try {
        val clean = hex.trim().removePrefix("#")
        val value = when (clean.length) {
            6 -> 0xFF000000L or clean.toLong(16)
            8 -> clean.toLong(16)
            else -> return fallback
        }
        Color(value)
    } catch (_: Exception) {
        fallback
    }
}

fun CatalogProduct.toServiceCatalogItem(): ServiceCatalogItem {
    val cleanUrls = imageUrls.filter { it.isNotBlank() }
    return ServiceCatalogItem(
        id = id,
        title = title,
        banglaTitle = title,
        subtitle = subtitle,
        description = description,
        category = "ECOMMERCE",
        shopCategory = shopCategory.ifBlank { "Electronics" },
        rating = rating.toFloat().coerceIn(0f, 5f),
        pricePaisa = pricePaisa,
        shippingPaisa = shippingPaisa,
        icon = resolveCatalogIcon(iconKey),
        tint = resolveCatalogColor(tintHex),
        notePlaceholder = notePlaceholder.ifBlank { "Delivery area & contact note" },
        imageUrl = cleanUrls.firstOrNull() ?: "",
        imageUrls = cleanUrls,
        bannerUrl = bannerUrl.trim(),
        defaultImageResId = resolveDefaultProductImageRes(id),
        defaultBannerResId = resolveDefaultProductBannerRes(id),
        stockCount = stockCount.toInt().coerceAtLeast(0),
        iconKey = iconKey,
        tintHex = tintHex,
        sortOrder = sortOrder,
        defaultAccessLevel = "ACCOUNT_REQUIRED"
    )
}

fun CatalogService.toServiceCatalogItem(): ServiceCatalogItem {
    return ServiceCatalogItem(
        id = id,
        title = title,
        banglaTitle = banglaTitle.ifBlank { title },
        subtitle = subtitle,
        description = description,
        category = serviceCategory.ifBlank { "OTHER" },
        shopCategory = "All",
        pricePaisa = pricePaisa,
        shippingPaisa = shippingPaisa,
        icon = resolveCatalogIcon(iconKey),
        tint = resolveCatalogColor(tintHex),
        notePlaceholder = notePlaceholder.ifBlank { "Enter details or contact info" },
        imageUrl = imageUrl,
        imageUrls = if (imageUrl.isNotBlank()) listOf(imageUrl) else emptyList(),
        bannerUrl = bannerUrl.trim(),
        defaultImageResId = resolveDefaultServiceImageRes(id),
        defaultBannerResId = resolveDefaultServiceBannerRes(id),
        iconKey = iconKey,
        tintHex = tintHex,
        popular = popular,
        sortOrder = sortOrder,
        defaultAccessLevel = accessLevel
    )
}

val vyronDefaultShopProducts = listOf(
    ServiceCatalogItem(
        id = "p1",
        title = "Wireless Headphones",
        banglaTitle = "Wireless Headphones",
        subtitle = "Active Noise Cancelling",
        description = "40h battery life, USB-C fast charging, crystal-clear dual-mic calls, 1-year VYRON Dhaka warranty.",
        category = "ECOMMERCE",
        shopCategory = "Electronics",
        rating = 4.5f,
        pricePaisa = 199900L,
        shippingPaisa = 6000L,
        icon = Icons.Rounded.Headphones,
        tint = Color(0xFFD81B60),
        notePlaceholder = "Color preference & Dhaka delivery area",
        defaultImageResId = R.drawable.img_prod_headphones,
        defaultBannerResId = R.drawable.img_banner_prod_headphones,
        stockCount = 28,
        iconKey = "HEADPHONES",
        tintHex = "#D81B60",
        sortOrder = 1L
    ),
    ServiceCatalogItem(
        id = "p2",
        title = "Smart Watch",
        banglaTitle = "Smart Watch",
        subtitle = "AMOLED Fitness Tracker",
        description = "1.43\" AMOLED display, SpO2 & heart rate monitor, IP68 waterproof, Bangla & English alerts.",
        category = "ECOMMERCE",
        shopCategory = "Electronics",
        rating = 4.6f,
        pricePaisa = 499900L,
        shippingPaisa = 8000L,
        icon = Icons.Rounded.Watch,
        tint = Color(0xFF3B82F6),
        notePlaceholder = "Strap color & delivery address",
        defaultImageResId = R.drawable.img_prod_smartwatch,
        defaultBannerResId = R.drawable.img_banner_prod_smartwatch,
        stockCount = 19,
        iconKey = "WATCH",
        tintHex = "#3B82F6",
        sortOrder = 2L
    ),
    ServiceCatalogItem(
        id = "p3",
        title = "Sports Shoes",
        banglaTitle = "Sports Shoes",
        subtitle = "Lightweight Mesh Runner",
        description = "Breathable knit upper with cushioned EVA sole built for daily running and gym workouts.",
        category = "ECOMMERCE",
        shopCategory = "Fashion",
        rating = 4.7f,
        pricePaisa = 249900L,
        shippingPaisa = 7000L,
        icon = Icons.AutoMirrored.Rounded.DirectionsBike,
        tint = Color(0xFF1E3A8A),
        notePlaceholder = "EU size (40-44) & delivery area",
        defaultImageResId = R.drawable.img_prod_shoes,
        defaultBannerResId = R.drawable.img_banner_prod_shoes,
        stockCount = 34,
        iconKey = "SHOES",
        tintHex = "#1E3A8A",
        sortOrder = 3L
    ),
    ServiceCatalogItem(
        id = "p4",
        title = "Backpack",
        banglaTitle = "Backpack",
        subtitle = "Waterproof 16\" Laptop",
        description = "Anti-theft hidden pocket, USB pass-through port, ergonomic padded straps, rain-resistant nylon.",
        category = "ECOMMERCE",
        shopCategory = "Fashion",
        rating = 4.5f,
        pricePaisa = 179900L,
        shippingPaisa = 6000L,
        icon = Icons.Rounded.Backpack,
        tint = Color(0xFF831843),
        notePlaceholder = "Delivery area & contact note",
        defaultImageResId = R.drawable.img_prod_backpack,
        defaultBannerResId = R.drawable.img_banner_prod_backpack,
        stockCount = 22,
        iconKey = "BACKPACK",
        tintHex = "#831843",
        sortOrder = 4L
    ),
    ServiceCatalogItem(
        id = "p5",
        title = "Smart Home Lamp",
        banglaTitle = "Smart Home Lamp",
        subtitle = "Warm Touch Ambient LED",
        description = "Dimmable bedside & desk glass LED lamp with USB-C rechargeable battery for modern Bangladeshi homes.",
        category = "ECOMMERCE",
        shopCategory = "Home",
        rating = 4.8f,
        pricePaisa = 149900L,
        shippingPaisa = 6000L,
        icon = Icons.Rounded.Lightbulb,
        tint = Color(0xFFF59E0B),
        notePlaceholder = "Warm/Daylight color & delivery area",
        defaultImageResId = R.drawable.img_prod_lamp,
        defaultBannerResId = R.drawable.img_banner_prod_lamp,
        stockCount = 40,
        iconKey = "LAMP",
        tintHex = "#F59E0B",
        sortOrder = 5L
    ),
)

val vyronDefaultTwelveServices = listOf(
    ServiceCatalogItem(
        id = "s1",
        title = "Mobile Recharge",
        banglaTitle = "মোবাইল\nরিচার্জ",
        subtitle = "Grameenphone, Robi, Banglalink, Teletalk",
        description = "Instant prepaid & postpaid mobile balance top-up across all Bangladeshi telecom operators.",
        category = "MOBILE_RECHARGE",
        pricePaisa = 10000L,
        shippingPaisa = 0L,
        icon = Icons.Rounded.PhoneAndroid,
        tint = Color(0xFFD81B60),
        notePlaceholder = "Enter 11-digit BD mobile number (e.g. 017XXXXXXXX)",
        defaultImageResId = R.drawable.img_svc_recharge,
        defaultBannerResId = R.drawable.img_banner_svc_recharge,
        iconKey = "PHONE",
        tintHex = "#D81B60",
        sortOrder = 1L
    ),
    ServiceCatalogItem(
        id = "s2",
        title = "Internet Pack",
        banglaTitle = "ইন্টারনেট\nপ্যাক",
        subtitle = "30-Day 25GB + 500 Min Combo",
        description = "High-speed 4G data bundle plus talktime minutes valid nationwide across operators.",
        category = "INTERNET_PACK",
        pricePaisa = 39900L,
        shippingPaisa = 0L,
        icon = Icons.Rounded.Wifi,
        tint = Color(0xFF3B82F6),
        notePlaceholder = "Target mobile number & operator",
        defaultImageResId = R.drawable.img_svc_internet,
        defaultBannerResId = R.drawable.img_banner_svc_internet,
        iconKey = "WIFI",
        tintHex = "#3B82F6",
        sortOrder = 2L
    ),
    ServiceCatalogItem(
        id = "s9",
        title = "Minute Pack",
        banglaTitle = "মিনিট\nপ্যাক",
        subtitle = "500 Talktime Minutes Any-Net",
        description = "Nationwide voice minute bundles for Grameenphone, Robi, Airtel, and Banglalink.",
        category = "MOBILE_RECHARGE",
        pricePaisa = 24900L,
        shippingPaisa = 0L,
        icon = Icons.Rounded.PhoneInTalk,
        tint = Color(0xFFDC2626),
        notePlaceholder = "Target mobile number",
        defaultImageResId = R.drawable.img_svc_minute,
        defaultBannerResId = R.drawable.img_banner_svc_minute,
        iconKey = "MINUTE",
        tintHex = "#DC2626",
        sortOrder = 3L
    ),
    ServiceCatalogItem(
        id = "s10",
        title = "Utility Bill",
        banglaTitle = "ইউটিলিটি\nবিল",
        subtitle = "DESCO, DPDC, Titas, WASA & Internet",
        description = "Pay electricity, gas, water, and broadband bills across Bangladesh with instant digital receipt.",
        category = "OTHER",
        pricePaisa = 50000L,
        shippingPaisa = 0L,
        icon = Icons.AutoMirrored.Rounded.ReceiptLong,
        tint = Color(0xFF10B981),
        notePlaceholder = "Meter / Subscriber ID & Biller Name",
        defaultImageResId = R.drawable.img_svc_utility,
        defaultBannerResId = R.drawable.img_banner_svc_utility,
        iconKey = "BILL",
        tintHex = "#10B981",
        sortOrder = 4L
    ),
    ServiceCatalogItem(
        id = "s7",
        title = "Islamic Corner",
        banglaTitle = "ইসলামিক\nকর্নার",
        subtitle = "Prayer Times, Qibla & Zakat Helper",
        description = "Free public access to Dhaka daily prayer schedule, Qibla bearing (277° WNW from Dhaka), and 2.5% Zakat estimator.",
        category = "OTHER",
        pricePaisa = 10000L,
        shippingPaisa = 0L,
        icon = Icons.Rounded.Mosque,
        tint = Color(0xFF15803D),
        notePlaceholder = "Optional Sadaqah / Mosque Welfare contribution note",
        defaultImageResId = R.drawable.img_svc_islamic,
        defaultBannerResId = R.drawable.img_banner_svc_islamic,
        iconKey = "ISLAMIC",
        tintHex = "#15803D",
        popular = true,
        sortOrder = 5L,
        defaultAccessLevel = "PUBLIC"
    ),
    ServiceCatalogItem(
        id = "s6",
        title = "Blood Bank",
        banglaTitle = "ব্লাড\nব্যাংক",
        subtitle = "Public Donor Directory & Requests",
        description = "Open-access Bangladesh blood group compatibility guide, emergency hospital helplines, and donor requests.",
        category = "OTHER",
        pricePaisa = 20000L,
        shippingPaisa = 0L,
        icon = Icons.Rounded.Bloodtype,
        tint = Color(0xFFEF4444),
        notePlaceholder = "Blood group, hospital name & urgent contact",
        defaultImageResId = R.drawable.img_svc_blood,
        defaultBannerResId = R.drawable.img_banner_svc_blood,
        iconKey = "BLOOD",
        tintHex = "#EF4444",
        popular = true,
        sortOrder = 6L,
        defaultAccessLevel = "PUBLIC"
    ),
    ServiceCatalogItem(
        id = "s3",
        title = "Digital Services",
        banglaTitle = "ডিজিটাল\nসার্ভিস",
        subtitle = "Design, Web, Social Boost & CV",
        description = "Logo branding, business cards, social media campaigns, and professional resume packages delivered in 24-72h.",
        category = "DIGITAL_SERVICE",
        pricePaisa = 150000L,
        shippingPaisa = 0L,
        icon = Icons.Rounded.DesignServices,
        tint = Color(0xFF0EA5E9),
        notePlaceholder = "Project brief or business page link",
        defaultImageResId = R.drawable.img_svc_digital,
        defaultBannerResId = R.drawable.img_banner_svc_digital,
        iconKey = "DESIGNSERVICES",
        tintHex = "#0EA5E9",
        popular = true,
        sortOrder = 7L
    ),
    ServiceCatalogItem(
        id = "s5",
        title = "Jobs & Training",
        banglaTitle = "জব ও\nট্রেনিং",
        subtitle = "Verified Skill Training & Listings",
        description = "Apply to verified freelance gigs, digital micro-tasks, and career certification enrollments.",
        category = "OTHER",
        pricePaisa = 50000L,
        shippingPaisa = 0L,
        icon = Icons.Rounded.BusinessCenter,
        tint = Color(0xFF7C3AED),
        notePlaceholder = "Skill track or task reference",
        defaultImageResId = R.drawable.img_svc_jobs,
        defaultBannerResId = R.drawable.img_banner_svc_jobs,
        iconKey = "JOBS",
        tintHex = "#7C3AED",
        popular = true,
        sortOrder = 8L
    ),
    ServiceCatalogItem(
        id = "s11",
        title = "Doctor Consultation",
        banglaTitle = "ডাক্তার\nপরামর্শ",
        subtitle = "24/7 Telemedicine & Specialists",
        description = "Book verified MBBS & specialist video consultations in Bangla and English with digital prescription.",
        category = "DIGITAL_SERVICE",
        pricePaisa = 40000L,
        shippingPaisa = 0L,
        icon = Icons.Rounded.MedicalServices,
        tint = Color(0xFF0F766E),
        notePlaceholder = "Patient age, symptoms & preferred slot",
        defaultImageResId = R.drawable.img_svc_doctor,
        defaultBannerResId = R.drawable.img_banner_svc_doctor,
        iconKey = "MEDICAL",
        tintHex = "#0F766E",
        sortOrder = 9L
    ),
    ServiceCatalogItem(
        id = "s12",
        title = "Ride Share",
        banglaTitle = "রাইড\nশেয়ার",
        subtitle = "Bike, Car & Intercity Rides",
        description = "Request reliable Dhaka metro and intercity rides with transparent fare estimates.",
        category = "OTHER",
        pricePaisa = 25000L,
        shippingPaisa = 0L,
        icon = Icons.Rounded.DirectionsCar,
        tint = Color(0xFF2563EB),
        notePlaceholder = "Pickup & drop-off location",
        defaultImageResId = R.drawable.img_svc_ride,
        defaultBannerResId = R.drawable.img_banner_svc_ride,
        iconKey = "RIDE",
        tintHex = "#2563EB",
        sortOrder = 10L
    ),
    ServiceCatalogItem(
        id = "s13",
        title = "Courier Service",
        banglaTitle = "কুরিয়ার\nসেবা",
        subtitle = "Same-Day Parcel & COD Pickup",
        description = "Door-to-door parcel delivery inside Dhaka and across 64 districts with Cash-on-Delivery support.",
        category = "OTHER",
        pricePaisa = 12000L,
        shippingPaisa = 0L,
        icon = Icons.Rounded.LocalShipping,
        tint = Color(0xFFD97706),
        notePlaceholder = "Pickup address, receiver phone & weight",
        defaultImageResId = R.drawable.img_svc_courier,
        defaultBannerResId = R.drawable.img_banner_svc_courier,
        iconKey = "SHIPPING",
        tintHex = "#D97706",
        sortOrder = 11L
    ),
    ServiceCatalogItem(
        id = "s8",
        title = "Local Shop",
        banglaTitle = "লোকাল\nশপ",
        subtitle = "Verified Neighborhood Merchants & Food",
        description = "Explore trusted Dhaka neighborhood restaurants, groceries, electronics, and pharmacy merchants openly.",
        category = "RESTAURANT",
        pricePaisa = 65000L,
        shippingPaisa = 4000L,
        icon = Icons.Rounded.Storefront,
        tint = Color(0xFFDB2777),
        notePlaceholder = "Shop / restaurant item & delivery area",
        defaultImageResId = R.drawable.img_svc_localshop,
        defaultBannerResId = R.drawable.img_banner_svc_localshop,
        iconKey = "STORE",
        tintHex = "#DB2777",
        sortOrder = 12L,
        defaultAccessLevel = "PUBLIC"
    ),
)

fun allVyronCatalogItems(): List<ServiceCatalogItem> = vyronDefaultShopProducts + vyronDefaultTwelveServices

fun effectiveAccessLevel(item: ServiceCatalogItem, accessRules: Map<String, String>): ServiceAccessLevel {
    val raw = accessRules[item.id] ?: item.defaultAccessLevel
    return ServiceAccessLevel.fromRaw(raw)
}
