package com.example.ui.components

import androidx.compose.runtime.Immutable

@Immutable
data class VyronCopy(
    val isBn: Boolean,
    val tagline: String,
    val home: String,
    val shop: String,
    val membership: String,
    val membershipTwoLine: String,
    val services: String,
    val support: String,
    val searchPlaceholder: String,
    val heroTitle: String,
    val heroSubtitle: String,
    val exploreNow: String,
    val businessBannerTitle: String,
    val businessBannerSub: String,
    val popularServices: String,
    val referralHub: String,
    val walletWithdraw: String,
    val cashbackVault: String,
    val notifications: String,
    val adminPanel: String,
    val myProfile: String,
    val accountSettings: String,
    val myOrders: String,
    val membershipDetails: String,
    val savedItems: String,
    val languageSettings: String,
    val themeSettings: String,
    val helpAndSupport: String,
    val logout: String,
    val signIn: String,
    val guestExplorer: String,
    val lifetimeLabel: String
)

fun vyronCopy(lang: String): VyronCopy {
    val bn = lang == "bn"
    return VyronCopy(
        isBn = bn,
        tagline = if (bn) "একটি প্ল্যাটফর্ম। অসীম সম্ভাবনা।" else "One Platform. Endless Possibilities.",
        home = if (bn) "হোম" else "Home",
        shop = if (bn) "অনলাইন শপ" else "Online Shop",
        membership = if (bn) "বিজনেস মেম্বারশিপ" else "Business Membership",
        membershipTwoLine = if (bn) "বিজনেস\nমেম্বারশিপ" else "Business\nMembership",
        services = if (bn) "সকল সেবা" else "All Services",
        support = if (bn) "লাইভ সাপোর্ট" else "Live Support",
        searchPlaceholder = if (bn) "সেবা খুঁজুন..." else "Search services...",
        heroTitle = if (bn) "স্মার্ট জীবন\nএখন সহজ" else "Smart Life\nMade Easy",
        heroSubtitle = if (bn) "শপিং • রিচার্জ • পেমেন্ট • আরও" else "Shop • Recharge • Pay • More",
        exploreNow = if (bn) "এখনই দেখুন" else "Explore Now",
        businessBannerTitle = if (bn) "বিজনেস মেম্বারশিপ" else "Business Membership",
        businessBannerSub = if (bn) "VYRON-এর সাথে আপনার ব্যবসা বাড়ান" else "Grow Your Business with VYRON",
        popularServices = if (bn) "জনপ্রিয় সেবাসমূহ" else "Popular Services",
        referralHub = if (bn) "রেফারেল ড্যাশবোর্ড" else "Referral Dashboard",
        walletWithdraw = if (bn) "ওয়ালেট / লেনদেন" else "Wallet / Transactions",
        cashbackVault = if (bn) "ক্যাশব্যাক ভল্ট" else "Cashback Vault",
        notifications = if (bn) "নোটিফিকেশন" else "Notifications",
        adminPanel = if (bn) "অ্যাডমিন প্যানেল" else "Admin Panel",
        myProfile = if (bn) "আমার প্রোফাইল" else "My Profile",
        accountSettings = if (bn) "অ্যাকাউন্ট সেটিংস" else "Account Settings",
        myOrders = if (bn) "আমার অর্ডার" else "My Orders",
        membershipDetails = if (bn) "মেম্বারশিপ বিবরণ" else "Membership Details",
        savedItems = if (bn) "সেভ করা পণ্য" else "Saved Items",
        languageSettings = if (bn) "ভাষা সেটিংস" else "Language Settings",
        themeSettings = if (bn) "থিম সেটিংস" else "Theme Settings",
        helpAndSupport = if (bn) "সাহায্য ও সাপোর্ট" else "Help and Support",
        logout = if (bn) "লগআউট" else "Logout",
        signIn = if (bn) "সাইন ইন" else "Sign In",
        guestExplorer = if (bn) "অতিথি ব্যবহারকারী" else "Guest Explorer",
        lifetimeLabel = if (bn) "লাইফটাইম" else "Lifetime"
    )
}
