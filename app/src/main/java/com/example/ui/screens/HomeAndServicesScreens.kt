package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.Bloodtype
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.LaunchedEffect
import com.example.R
import com.example.model.BrandConfig
import com.example.model.CashbackRecord
import com.example.model.HeroBannerConfig
import com.example.model.ReferralSettings
import com.example.model.ServiceAccessLevel
import com.example.model.ServiceCatalogItem
import com.example.model.ServiceTransaction
import com.example.model.SupportMessage
import com.example.model.VyronUser
import com.example.model.Wallet
import com.example.model.effectiveAccessLevel
import com.example.model.formatBdt
import com.example.model.formatBps
import com.example.model.formatDateShort
import com.example.model.vyronDefaultShopProducts
import com.example.model.vyronDefaultTwelveServices
import com.example.ui.components.DashboardCashbackHistoryCard
import com.example.ui.components.GlossyCapsuleButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.VyronAsyncImage
import com.example.ui.components.VyronCopy
import com.example.ui.components.VyronOfficialLogo
import com.example.ui.components.WalletRewardsDashboardCard
import com.example.ui.components.buildCashbackHistoryItems
import com.example.ui.theme.LocalVyronGlass
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusBlue
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.StatusPurple
import com.example.ui.theme.VyronGold
import com.example.ui.theme.VyronGoldBright
import com.example.ui.theme.VyronMagenta
import com.example.ui.theme.VyronMagentaBright
import com.example.ui.theme.VyronMagentaDeep

@Composable
fun HomeScreen(
    user: VyronUser?,
    wallet: Wallet = Wallet(),
    settings: ReferralSettings,
    accessRules: Map<String, String>,
    copy: VyronCopy,
    selectedCity: String,
    onSelectCity: (String) -> Unit,
    unreadNotificationCount: Int,
    referralCount: Int = 0,
    cashbackCount: Int = 0,
    recentTransactions: List<ServiceTransaction>,
    cashbacks: List<CashbackRecord> = emptyList(),
    isCashbackHistoryLoading: Boolean = false,
    cashbackHistoryError: String? = null,
    brandConfig: BrandConfig = BrandConfig(),
    heroBanner: HeroBannerConfig = HeroBannerConfig(),
    catalogServices: List<ServiceCatalogItem> = vyronDefaultTwelveServices,
    catalogProducts: List<ServiceCatalogItem> = vyronDefaultShopProducts,
    savedIds: Set<String> = emptySet(),
    onOpenDrawer: () -> Unit,
    onSignInClick: () -> Unit,
    onOpenNotifications: () -> Unit,
    onNavigateWallet: () -> Unit = {},
    onNavigateReferrals: () -> Unit = {},
    onNavigateCashback: () -> Unit = {},
    onNavigateShop: () -> Unit,
    onNavigateServices: () -> Unit,
    onNavigateMembership: () -> Unit,
    onOpenProductDetails: (ServiceCatalogItem) -> Unit = {},
    onAddToCart: (ServiceCatalogItem) -> Unit = {},
    onToggleSave: (String) -> Unit = {},
    onPlaceOrder: (item: ServiceCatalogItem, quantity: Int, paymentMethod: String, orderNote: String) -> Unit,
    onRequireAuthForOrder: (item: ServiceCatalogItem, quantity: Int, paymentMethod: String, orderNote: String) -> Unit
) {
    val glass = LocalVyronGlass.current
    var searchQuery by remember { mutableStateOf("") }
    var checkoutItem by remember { mutableStateOf<ServiceCatalogItem?>(null) }
    var showCityMenu by remember { mutableStateOf(false) }
    val cities = listOf("Dhaka", "Chattogram", "Sylhet", "Rajshahi", "Khulna")

    val popularDefaults = remember(catalogServices) {
        catalogServices.filter { it.popular }.ifEmpty { catalogServices.take(4) }
    }
    val popularDisplayed = remember(searchQuery, catalogServices, popularDefaults) {
        if (searchQuery.isBlank()) popularDefaults
        else catalogServices.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.banglaTitle.contains(searchQuery, ignoreCase = true) ||
                it.subtitle.contains(searchQuery, ignoreCase = true)
        }
    }
    val shopDisplayed = remember(searchQuery, catalogProducts) {
        if (searchQuery.isBlank()) catalogProducts
        else catalogProducts.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.subtitle.contains(searchQuery, ignoreCase = true) ||
                it.shopCategory.contains(searchQuery, ignoreCase = true)
        }
    }
    val cashbackHistoryItems = remember(user, settings, recentTransactions, cashbacks) {
        buildCashbackHistoryItems(
            user = user,
            settings = settings,
            transactions = recentTransactions,
            cashbacks = cashbacks
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 700.dp
        val horizontalPad = if (isWide) 28.dp else 16.dp
        val shopCols = if (maxWidth >= 820.dp) 4 else if (maxWidth >= 560.dp) 3 else 2

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 880.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = horizontalPad, end = horizontalPad, top = 6.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Top Header matching Screen 1 with official VYRON Logo + centered location selector
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                VyronOfficialLogo(
                                    logoUrl = brandConfig.logoUrl,
                                    size = 42.dp,
                                    cornerRadius = 13.dp,
                                    padding = 2.dp
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = brandConfig.brandName.ifBlank { "VYRON" },
                                        style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 0.6.sp),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = glass.textPrimary
                                    )
                                    Text(
                                        text = if (copy.isBn) copy.tagline else brandConfig.tagline.ifBlank { copy.tagline },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = glass.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (user == null) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = VyronMagenta.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, VyronMagenta.copy(alpha = 0.25f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50))
                                        .testTag("header_signin_pill")
                                        .clickable(onClick = onSignInClick)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.Person, contentDescription = copy.signIn, tint = VyronMagenta, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(copy.signIn, style = MaterialTheme.typography.labelMedium, color = VyronMagenta, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            } else {
                                IconButton(onClick = onOpenNotifications, modifier = Modifier.testTag("notifications_bell")) {
                                    BadgedBox(
                                        badge = {
                                            if (unreadNotificationCount > 0) {
                                                Badge(containerColor = VyronMagenta) {
                                                    Text(unreadNotificationCount.toString(), color = Color.White)
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Rounded.Notifications, contentDescription = "Notifications", tint = glass.textPrimary)
                                    }
                                }
                            }
                            IconButton(
                                onClick = onOpenDrawer,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("open_drawer_button")
                            ) {
                                Icon(Icons.Rounded.Menu, contentDescription = "Open menu", tint = glass.textPrimary)
                            }
                        }
                    }

                    // Centered Location Selector (📍 Dhaka ▾)
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box {
                            Row(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable { showCityMenu = true }
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = glass.accentMagenta, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = selectedCity,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = glass.textPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = glass.textPrimary, modifier = Modifier.size(16.dp))
                            }
                            DropdownMenu(expanded = showCityMenu, onDismissRequest = { showCityMenu = false }) {
                                cities.forEach { city ->
                                    DropdownMenuItem(
                                        text = { Text(city) },
                                        onClick = {
                                            onSelectCity(city)
                                            showCityMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

                // Sleek Frosted Glass Search Pill
                item {
                    VyronGlassSearchPill(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = copy.searchPlaceholder,
                        modifier = Modifier.testTag("home_search_bar")
                    )
                }

                // Dynamic Glassmorphism Hero Promotional Banner matching Screen 1
                if (heroBanner.isVisible) {
                    item {
                        val defaultBanner = HeroBannerConfig()
                        val displayTitle = if (copy.isBn && heroBanner.title == defaultBanner.title) copy.heroTitle else heroBanner.title
                        val displaySub = if (copy.isBn && heroBanner.subtitle == defaultBanner.subtitle) copy.heroSubtitle else heroBanner.subtitle
                        val displayBtn = if (copy.isBn && heroBanner.buttonText == defaultBanner.buttonText) copy.exploreNow else heroBanner.buttonText
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_hero_banner")
                                .shadow(16.dp, RoundedCornerShape(26.dp), ambientColor = VyronMagenta.copy(alpha = 0.34f), spotColor = VyronMagenta.copy(alpha = 0.34f))
                                .clip(RoundedCornerShape(26.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFFC21055), VyronMagentaBright, Color(0xFFF472B6))
                                    )
                                )
                                .drawBehind {
                                    // Top glossy liquid-glass specular sheen
                                    drawRect(
                                        Brush.verticalGradient(
                                            0f to Color.White.copy(alpha = 0.28f),
                                            0.42f to Color.White.copy(alpha = 0.04f),
                                            0.50f to Color.Transparent
                                        )
                                    )
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            listOf(Color.White.copy(alpha = 0.30f), Color.Transparent),
                                            center = androidx.compose.ui.geometry.Offset(size.width * 0.78f, size.height * 0.45f),
                                            radius = size.height * 0.95f
                                        ),
                                        center = androidx.compose.ui.geometry.Offset(size.width * 0.78f, size.height * 0.45f),
                                        radius = size.height * 0.95f
                                    )
                                }
                                .border(
                                    1.2.dp,
                                    Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.65f), Color.White.copy(alpha = 0.22f))),
                                    RoundedCornerShape(26.dp)
                                )
                                .padding(horizontal = 18.dp, vertical = 14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = displayTitle,
                                        style = MaterialTheme.typography.headlineSmall.copy(fontSize = 23.sp, lineHeight = 27.sp),
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = displaySub,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.94f)
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color.White.copy(alpha = 0.94f),
                                        border = BorderStroke(1.dp, Color.White),
                                        shadowElevation = 4.dp,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(50))
                                            .testTag("hero_explore_button")
                                            .clickable { onNavigateServices() }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(displayBtn, style = MaterialTheme.typography.labelLarge, color = VyronMagentaDeep, fontWeight = FontWeight.Bold)
                                            Spacer(Modifier.width(5.dp))
                                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = VyronMagentaDeep, modifier = Modifier.size(15.dp))
                                        }
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Box(
                                    modifier = Modifier
                                        .size(104.dp)
                                        .shadow(8.dp, CircleShape, ambientColor = VyronMagentaDeep.copy(alpha = 0.35f))
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                listOf(Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0.14f))
                                            )
                                        )
                                        .border(1.5.dp, Color.White.copy(alpha = 0.72f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    VyronAsyncImage(
                                        imageUrl = heroBanner.imageUrl,
                                        contentDescription = displayTitle,
                                        contentScale = ContentScale.Crop,
                                        fallbackIcon = Icons.Rounded.ShoppingBag,
                                        fallbackTint = Color.White,
                                        fallbackResId = R.drawable.img_hero_smart_life,
                                        iconSize = 38.dp,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }
                }

                // 4 Quick Action Tiles matching Screen 1 (pure vivid icons directly on frosted white glass cards)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionGlassTile(
                            title = "Mobile\nRecharge",
                            icon = Icons.Rounded.PhoneAndroid,
                            tint = VyronMagenta,
                            modifier = Modifier.weight(1f),
                            onClick = { checkoutItem = catalogServices.firstOrNull { it.id == "s1" } ?: catalogServices.firstOrNull() }
                        )
                        QuickActionGlassTile(
                            title = "Online\nShop",
                            icon = Icons.Rounded.ShoppingCart,
                            tint = Color(0xFFDC2626),
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateShop
                        )
                        QuickActionGlassTile(
                            title = "All\nServices",
                            icon = Icons.Rounded.Apps,
                            tint = Color(0xFFEA580C),
                            modifier = Modifier.weight(1f),
                            onClick = onNavigateServices
                        )
                        QuickActionGlassTile(
                            title = "More\n",
                            icon = Icons.Rounded.MoreHoriz,
                            tint = Color(0xFF7E22CE),
                            modifier = Modifier.weight(1f),
                            onClick = onOpenDrawer
                        )
                    }
                }

                // Glossy Pink Business Membership Promotional Banner matching Screen 1
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("home_membership_card")
                            .shadow(14.dp, RoundedCornerShape(24.dp), ambientColor = VyronMagenta.copy(alpha = 0.34f), spotColor = VyronMagenta.copy(alpha = 0.34f))
                            .clip(RoundedCornerShape(24.dp))
                            .background(Brush.horizontalGradient(listOf(VyronMagentaDeep, VyronMagenta, Color(0xFFEC4899))))
                            .drawBehind {
                                drawRect(
                                    Brush.verticalGradient(
                                        0f to Color.White.copy(alpha = 0.28f),
                                        0.45f to Color.Transparent
                                    )
                                )
                            }
                            .border(
                                1.2.dp,
                                Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.65f), Color.White.copy(alpha = 0.24f))),
                                RoundedCornerShape(24.dp)
                            )
                            .clickable { onNavigateMembership() }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .shadow(8.dp, CircleShape)
                                        .clip(CircleShape)
                                        .background(Brush.radialGradient(listOf(Color(0xFFFFF3C4), VyronGoldBright, VyronGold)))
                                        .border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = Color(0xFF4F3400), modifier = Modifier.size(30.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = copy.businessBannerTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = if (user?.isActiveBusinessMember == true) {
                                            "Lifetime Active • ${user.referralCode}"
                                        } else {
                                            "${copy.businessBannerSub} • ${formatBdt(settings.membershipPricePaisa)} Lifetime"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.94f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.26f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                // Wallet Balance, Current Rewards & Quick-Access Referral / Cashback Card
                item {
                    WalletRewardsDashboardCard(
                        user = user,
                        wallet = wallet,
                        settings = settings,
                        referralCount = referralCount,
                        cashbackCount = cashbackCount,
                        copy = copy,
                        onOpenWallet = onNavigateWallet,
                        onOpenReferrals = onNavigateReferrals,
                        onOpenCashback = onNavigateCashback,
                        recentTransactions = recentTransactions,
                        cashbacks = cashbacks,
                        isHistoryLoading = isCashbackHistoryLoading,
                        historyError = cashbackHistoryError
                    )
                }

                // Popular Services Section matching Screen 1 (4 compact frosted cards + See All ->)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(copy.popularServices, style = MaterialTheme.typography.titleMedium, color = glass.textPrimary, fontWeight = FontWeight.Bold)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onNavigateServices() }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("See All", style = MaterialTheme.typography.labelMedium, color = VyronMagenta, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.width(2.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = VyronMagenta, modifier = Modifier.size(14.dp))
                        }
                    }
                }

                val popularCols = 4
                items(popularDisplayed.chunked(popularCols)) { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { svc ->
                            LiquidGlassCard(
                                modifier = Modifier.weight(1f),
                                elevated = true,
                                cornerRadius = 18.dp,
                                padding = PaddingValues(vertical = 10.dp, horizontal = 6.dp),
                                onClick = { checkoutItem = svc }
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(svc.tint.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        VyronAsyncImage(
                                            imageUrl = svc.imageUrl,
                                            contentDescription = svc.title,
                                            contentScale = ContentScale.Crop,
                                            fallbackIcon = svc.icon,
                                            fallbackTint = svc.tint,
                                            fallbackResId = svc.defaultImageResId,
                                            iconSize = 22.dp,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = svc.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = glass.textPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        repeat(popularCols - rowItems.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }

                // Online Shop Products directly below Popular Services as the user scrolls!
                if (shopDisplayed.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = copy.shop,
                                style = MaterialTheme.typography.titleMedium,
                                color = glass.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onNavigateShop() }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("See All", style = MaterialTheme.typography.labelMedium, color = VyronMagenta, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.width(2.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = VyronMagenta, modifier = Modifier.size(14.dp))
                            }
                        }
                    }

                    items(shopDisplayed.chunked(shopCols)) { rowProds ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowProds.forEach { prod ->
                                ShopProductGlassCard(
                                    product = prod,
                                    isSaved = prod.id in savedIds,
                                    modifier = Modifier.weight(1f),
                                    onOpenDetails = { onOpenProductDetails(prod) },
                                    onToggleSave = { onToggleSave(prod.id) },
                                    onAddToCart = { onAddToCart(prod) }
                                )
                            }
                            repeat(shopCols - rowProds.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Cashback History section listing recent Firestore transactions & cashback amounts
                item {
                    DashboardCashbackHistoryCard(
                        isSignedIn = user != null,
                        isLoading = isCashbackHistoryLoading,
                        errorMessage = cashbackHistoryError,
                        items = cashbackHistoryItems,
                        totalCashbackPaisa = wallet.totalCashbackEarnedPaisa,
                        copy = copy,
                        onViewAll = onNavigateCashback,
                        onSignInClick = onSignInClick,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }

    checkoutItem?.let { item ->
        ServiceCheckoutSheet(
            item = item,
            accessLevel = effectiveAccessLevel(item, accessRules),
            user = user,
            settings = settings,
            onDismiss = { checkoutItem = null },
            onConfirmOrder = { qty, method, note ->
                if (user == null) {
                    checkoutItem = null
                    onRequireAuthForOrder(item, qty, method, note)
                } else {
                    checkoutItem = null
                    onPlaceOrder(item, qty, method, note)
                }
            }
        )
    }
}

@Composable
private fun VyronGlassSearchPill(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val glass = LocalVyronGlass.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(50), ambientColor = glass.shadowColor, spotColor = glass.shadowColor),
        shape = RoundedCornerShape(50),
        color = glass.glassFillElevated,
        border = BorderStroke(1.dp, glass.glassBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = glass.textSecondary,
                modifier = Modifier.size(19.dp)
            )
            Spacer(Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.textSecondary
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = glass.textPrimary),
                    cursorBrush = SolidColor(VyronMagenta),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ShopProductGlassCard(
    product: ServiceCatalogItem,
    isSaved: Boolean,
    modifier: Modifier = Modifier,
    onOpenDetails: () -> Unit,
    onToggleSave: () -> Unit,
    onAddToCart: () -> Unit
) {
    val glass = LocalVyronGlass.current
    val inStock = product.stockCount > 0
    LiquidGlassCard(
        modifier = modifier,
        elevated = true,
        cornerRadius = 22.dp,
        padding = PaddingValues(11.dp),
        onClick = onOpenDetails
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(if (glass.isDark) glass.glassFill else Color(0xFFFDF4F8))
        ) {
            VyronAsyncImage(
                imageUrl = product.imageUrls.firstOrNull() ?: product.imageUrl,
                contentDescription = product.title,
                contentScale = ContentScale.Crop,
                fallbackIcon = product.icon,
                fallbackTint = product.tint,
                fallbackResId = product.defaultImageResId,
                iconSize = 38.dp,
                modifier = Modifier.fillMaxSize()
            )
            if (!inStock || product.stockCount <= 5) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = (if (inStock) StatusAmber else StatusCrimson).copy(alpha = 0.90f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp)
                ) {
                    Text(
                        text = if (inStock) "${product.stockCount} left" else "Sold out",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
            IconButton(
                onClick = onToggleSave,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(34.dp)
            ) {
                Icon(
                    imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Save item",
                    tint = if (isSaved) VyronMagenta else glass.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = product.title,
            style = MaterialTheme.typography.titleSmall,
            color = glass.textPrimary,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = formatBdt(product.pricePaisa),
            style = MaterialTheme.typography.titleMedium,
            color = glass.accentMagenta,
            fontWeight = FontWeight.ExtraBold
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Star, contentDescription = null, tint = VyronGoldBright, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(3.dp))
            Text("${product.rating}", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(8.dp))
        Surface(
            shape = RoundedCornerShape(50),
            color = when {
                !inStock -> glass.glassBorder.copy(alpha = 0.25f)
                glass.isDark -> VyronMagenta.copy(alpha = 0.28f)
                else -> Color(0xFFFAD7E6)
            },
            border = BorderStroke(1.dp, Color.White.copy(alpha = if (glass.isDark) 0.16f else 0.70f)),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .clickable(enabled = inStock, onClick = onAddToCart)
        ) {
            Text(
                text = if (inStock) "Add to Cart" else "Out of Stock",
                style = MaterialTheme.typography.labelMedium,
                color = if (!inStock) glass.textSecondary else if (glass.isDark) Color(0xFFFFD6E5) else glass.textPrimary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 7.dp)
            )
        }
    }
}

@Composable
fun ServiceAccessChip(accessLevel: ServiceAccessLevel) {
    val isPublic = accessLevel == ServiceAccessLevel.PUBLIC
    Surface(
        shape = RoundedCornerShape(50),
        color = (if (isPublic) StatusEmerald else StatusAmber).copy(alpha = 0.14f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isPublic) Icons.Rounded.Public else Icons.Rounded.Lock,
                contentDescription = if (isPublic) "Public Service" else "Account Required",
                tint = if (isPublic) StatusEmerald else StatusAmber,
                modifier = Modifier.size(11.dp)
            )
            Spacer(Modifier.width(3.dp))
            Text(
                text = if (isPublic) "Public" else "Account",
                style = MaterialTheme.typography.labelSmall,
                color = if (isPublic) StatusEmerald else StatusAmber,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun QuickActionGlassTile(
    title: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    LiquidGlassCard(
        modifier = modifier,
        elevated = true,
        cornerRadius = 18.dp,
        padding = PaddingValues(vertical = 12.dp, horizontal = 4.dp),
        onClick = onClick
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Icon(
                imageVector = icon,
                contentDescription = title.replace("\n", " "),
                tint = tint,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = LocalVyronGlass.current.textPrimary,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnlineShopScreen(
    user: VyronUser?,
    settings: ReferralSettings,
    accessRules: Map<String, String>,
    cartQuantities: Map<String, Int>,
    savedIds: Set<String>,
    products: List<ServiceCatalogItem> = vyronDefaultShopProducts,
    onBack: () -> Unit,
    onOpenProductDetails: (ServiceCatalogItem) -> Unit = {},
    onAddToCart: (ServiceCatalogItem) -> Unit,
    onUpdateCartQty: (String, Int) -> Unit,
    onToggleSave: (String) -> Unit,
    onPlaceOrder: (item: ServiceCatalogItem, quantity: Int, paymentMethod: String, orderNote: String) -> Unit,
    onRequireAuthForOrder: (item: ServiceCatalogItem, quantity: Int, paymentMethod: String, orderNote: String) -> Unit
) {
    BackHandler { onBack() }

    val glass = LocalVyronGlass.current
    var query by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf("All") }
    var checkoutItem by remember { mutableStateOf<ServiceCatalogItem?>(null) }
    var showCartSheet by remember { mutableStateOf(false) }
    var cartMethod by remember { mutableStateOf("bKash") }
    var cartNote by remember { mutableStateOf("") }
    val categories = remember(products) {
        (listOf("All", "Fashion", "Electronics", "Home") + products.map { it.shopCategory }.filter { it.isNotBlank() }).distinct()
    }
    val totalCartItems = cartQuantities.values.sum()

    val filtered = remember(query, selectedCat, products) {
        products.filter { prod ->
            val matchesCat = selectedCat == "All" || prod.shopCategory.equals(selectedCat, ignoreCase = true)
            val matchesQuery = query.isBlank() || prod.title.contains(query, ignoreCase = true) || prod.subtitle.contains(query, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val cols = if (maxWidth >= 820.dp) 4 else if (maxWidth >= 560.dp) 3 else 2
        val horizontalPad = if (maxWidth >= 700.dp) 28.dp else 16.dp

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 920.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = horizontalPad, end = horizontalPad, top = 8.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header matching Screen 3 (< Online Shop CartBadge)
                item {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = glass.textPrimary)
                        }
                        Text(
                            text = "Online Shop",
                            style = MaterialTheme.typography.titleLarge,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.Center)
                        )
                        IconButton(
                            onClick = { showCartSheet = true },
                            modifier = Modifier.align(Alignment.CenterEnd).testTag("shop_cart_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (totalCartItems > 0) {
                                        Badge(containerColor = VyronMagenta) {
                                            Text(totalCartItems.toString(), color = Color.White)
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Rounded.ShoppingCart, contentDescription = "Shopping Cart", tint = glass.textPrimary)
                            }
                        }
                    }
                }

                item {
                    VyronGlassSearchPill(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = "Search products..."
                    )
                }

                // Category Pills: All, Fashion, Electronics, Home matching Screen 3
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { cat ->
                            val selected = selectedCat == cat
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) VyronMagenta else glass.glassFillElevated,
                                border = BorderStroke(1.dp, if (selected) VyronMagenta else glass.glassBorder),
                                shadowElevation = if (selected) 6.dp else 2.dp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { selectedCat = cat }
                            ) {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else glass.textPrimary,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                items(filtered.chunked(cols)) { rowProds ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        rowProds.forEach { prod ->
                            ShopProductGlassCard(
                                product = prod,
                                isSaved = prod.id in savedIds,
                                modifier = Modifier.weight(1f),
                                onOpenDetails = { onOpenProductDetails(prod) },
                                onToggleSave = { onToggleSave(prod.id) },
                                onAddToCart = { onAddToCart(prod) }
                            )
                        }
                        repeat(cols - rowProds.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }

    checkoutItem?.let { item ->
        ServiceCheckoutSheet(
            item = item,
            accessLevel = effectiveAccessLevel(item, accessRules),
            user = user,
            settings = settings,
            onDismiss = { checkoutItem = null },
            onConfirmOrder = { qty, method, note ->
                if (user == null) {
                    checkoutItem = null
                    onRequireAuthForOrder(item, qty, method, note)
                } else {
                    checkoutItem = null
                    onPlaceOrder(item, qty, method, note)
                }
            }
        )
    }

    if (showCartSheet) {
        val cartEntries = cartQuantities.entries.mapNotNull { (id, qty) ->
            products.find { it.id == id }?.let { it to qty }
        }
        val subtotal = cartEntries.sumOf { (item, qty) -> item.pricePaisa * qty }
        val shipping = if (cartEntries.isEmpty()) 0L else cartEntries.maxOf { it.first.shippingPaisa }
        val total = subtotal + shipping

        ModalBottomSheet(onDismissRequest = { showCartSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text("Shopping Cart ($totalCartItems)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                if (cartEntries.isEmpty()) {
                    Text("Your cart is empty. Tap \"Add to Cart\" on any product to add items.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    cartEntries.forEach { (prod, qty) ->
                        LiquidGlassCard(padding = PaddingValues(10.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(prod.title, style = MaterialTheme.typography.titleSmall)
                                    Text("${formatBdt(prod.pricePaisa)} × $qty", style = MaterialTheme.typography.bodySmall, color = VyronMagenta)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { onUpdateCartQty(prod.id, qty - 1) }) {
                                        Icon(if (qty <= 1) Icons.Rounded.DeleteOutline else Icons.Rounded.Remove, contentDescription = "Decrease")
                                    }
                                    Text("$qty", fontWeight = FontWeight.Bold)
                                    IconButton(onClick = { onUpdateCartQty(prod.id, qty + 1) }) {
                                        Icon(Icons.Rounded.Add, contentDescription = "Increase")
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = cartNote,
                        onValueChange = { cartNote = it },
                        label = { Text("Delivery Address / Order Note") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("bKash", "Nagad", "Rocket", "Bank Transfer")) { m ->
                            FilterChip(selected = cartMethod == m, onClick = { cartMethod = m }, label = { Text(m) })
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total Payable (incl. Delivery)", fontWeight = FontWeight.Bold)
                        Text(formatBdt(total), fontWeight = FontWeight.Bold, color = VyronMagenta)
                    }
                    Spacer(Modifier.height(14.dp))
                    val summaryItem = cartEntries.first().first.copy(
                        title = if (cartEntries.size == 1) cartEntries.first().first.title else "${cartEntries.first().first.title} + ${cartEntries.size - 1} more",
                        pricePaisa = subtotal,
                        shippingPaisa = shipping
                    )
                    GlossyCapsuleButton(
                        text = if (user == null) "Sign In & Checkout (${formatBdt(total)})" else "Place Cart Order (${formatBdt(total)})",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            showCartSheet = false
                            if (user == null) {
                                onRequireAuthForOrder(summaryItem, 1, cartMethod, cartNote)
                            } else {
                                onPlaceOrder(summaryItem, 1, cartMethod, cartNote)
                            }
                        }
                    )
                }
                Spacer(Modifier.height(22.dp))
            }
        }
    }
}

@Composable
fun AllServicesScreen(
    user: VyronUser?,
    settings: ReferralSettings,
    accessRules: Map<String, String>,
    services: List<ServiceCatalogItem> = vyronDefaultTwelveServices,
    onBack: () -> Unit,
    onPlaceOrder: (item: ServiceCatalogItem, quantity: Int, paymentMethod: String, orderNote: String) -> Unit,
    onRequireAuthForOrder: (item: ServiceCatalogItem, quantity: Int, paymentMethod: String, orderNote: String) -> Unit
) {
    BackHandler { onBack() }

    var query by remember { mutableStateOf("") }
    var checkoutItem by remember { mutableStateOf<ServiceCatalogItem?>(null) }

    val filtered = remember(query, services) {
        services.filter { svc ->
            query.isBlank() ||
                svc.title.contains(query, ignoreCase = true) ||
                svc.banglaTitle.contains(query, ignoreCase = true) ||
                svc.subtitle.contains(query, ignoreCase = true)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val cols = if (maxWidth >= 840.dp) 4 else 3
        val horizontalPad = if (maxWidth >= 700.dp) 28.dp else 16.dp

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 860.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = horizontalPad, end = horizontalPad, top = 8.dp, bottom = 108.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header matching Screen 4
                item {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = LocalVyronGlass.current.textPrimary)
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.align(Alignment.Center)
                        ) {
                            Text(
                                text = "All Services",
                                style = MaterialTheme.typography.titleLarge,
                                color = LocalVyronGlass.current.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Choose any service you need",
                                style = MaterialTheme.typography.bodySmall,
                                color = LocalVyronGlass.current.textSecondary
                            )
                        }
                    }
                }

                item {
                    VyronGlassSearchPill(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = "Search services..."
                    )
                }

                // 3-Column (or 4-Column on Tablet/Desktop) Frosted Glass Tile Grid matching Screen 4
                items(filtered.chunked(cols)) { rowServices ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowServices.forEach { svc ->
                            val access = effectiveAccessLevel(svc, accessRules)
                            LiquidGlassCard(
                                modifier = Modifier.weight(1f),
                                elevated = true,
                                cornerRadius = 20.dp,
                                padding = PaddingValues(vertical = 14.dp, horizontal = 8.dp),
                                onClick = { checkoutItem = svc }
                            ) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    if (access == ServiceAccessLevel.PUBLIC) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(StatusEmerald)
                                        )
                                    }
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(50.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(svc.tint.copy(alpha = 0.14f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            VyronAsyncImage(
                                                imageUrl = svc.imageUrl,
                                                contentDescription = svc.title,
                                                contentScale = ContentScale.Crop,
                                                fallbackIcon = svc.icon,
                                                fallbackTint = svc.tint,
                                                fallbackResId = svc.defaultImageResId,
                                                iconSize = 26.dp,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = svc.banglaTitle,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = LocalVyronGlass.current.textPrimary,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                        repeat(cols - rowServices.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }

    checkoutItem?.let { item ->
        ServiceCheckoutSheet(
            item = item,
            accessLevel = effectiveAccessLevel(item, accessRules),
            user = user,
            settings = settings,
            onDismiss = { checkoutItem = null },
            onConfirmOrder = { qty, method, note ->
                if (user == null) {
                    checkoutItem = null
                    onRequireAuthForOrder(item, qty, method, note)
                } else {
                    checkoutItem = null
                    onPlaceOrder(item, qty, method, note)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceCheckoutSheet(
    item: ServiceCatalogItem,
    accessLevel: ServiceAccessLevel,
    user: VyronUser?,
    settings: ReferralSettings,
    onDismiss: () -> Unit,
    onConfirmOrder: (quantity: Int, paymentMethod: String, orderNote: String) -> Unit
) {
    var quantity by remember(item.id) { mutableIntStateOf(1) }
    var selectedMethod by remember(item.id) { mutableStateOf("bKash") }
    var orderNote by remember(item.id) { mutableStateOf("") }
    var zakatSavingsText by remember(item.id) { mutableStateOf("") }
    var bloodGroupFilter by remember(item.id) { mutableStateOf("O+") }

    val methods = listOf("bKash", "Nagad", "Rocket", "Bank Transfer")
    val cbRate = if (user?.isActiveBusinessMember == true) {
        settings.memberCashbackRatesBps[item.category] ?: 0L
    } else {
        settings.customerCashbackRatesBps[item.category] ?: 0L
    }
    val subtotalPaisa = item.pricePaisa * quantity
    val totalPayablePaisa = subtotalPaisa + item.shippingPaisa

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            val glass = LocalVyronGlass.current
            if (item.bannerUrl.isNotBlank() || item.defaultBannerResId != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(item.tint.copy(alpha = 0.14f))
                        .border(1.dp, glass.glassBorder, RoundedCornerShape(18.dp))
                ) {
                    VyronAsyncImage(
                        imageUrl = item.bannerUrl,
                        contentDescription = "${item.title} banner",
                        contentScale = ContentScale.Crop,
                        fallbackIcon = item.icon,
                        fallbackTint = item.tint,
                        fallbackResId = item.defaultBannerResId,
                        iconSize = 42.dp,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(modifier = Modifier.size(54.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(15.dp))
                                .background(item.tint.copy(alpha = 0.14f))
                                .border(1.dp, glass.glassBorder, RoundedCornerShape(15.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            VyronAsyncImage(
                                imageUrl = item.imageUrl,
                                contentDescription = item.title,
                                contentScale = ContentScale.Crop,
                                fallbackIcon = item.icon,
                                fallbackTint = item.tint,
                                fallbackResId = item.defaultImageResId,
                                iconSize = 26.dp,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = if (glass.isDark) Color(0xFF1F1624) else Color.White,
                            border = BorderStroke(1.dp, glass.glassBorder),
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .size(22.dp)
                                .align(Alignment.BottomEnd)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = null,
                                    tint = item.tint,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(item.title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                }
                ServiceAccessChip(accessLevel)
            }
            Spacer(Modifier.height(6.dp))
            Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Text(item.description, style = MaterialTheme.typography.bodyMedium)

            if (accessLevel == ServiceAccessLevel.PUBLIC) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = StatusEmerald.copy(alpha = 0.10f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Open Public Access Feature",
                            style = MaterialTheme.typography.labelLarge,
                            color = StatusEmerald,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        when (item.id) {
                            "s7" -> {
                                Text("Dhaka Prayer Schedule: Fajr 05:05 AM • Dhuhr 12:02 PM • Asr 03:45 PM • Maghrib 05:14 PM • Isha 06:32 PM", style = MaterialTheme.typography.bodySmall)
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = zakatSavingsText,
                                    onValueChange = { zakatSavingsText = it },
                                    label = { Text("Quick Zakat Calculator (Net Zakatable BDT)") },
                                    placeholder = { Text("e.g. 200000") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                val netTaka = zakatSavingsText.trim().toLongOrNull() ?: 0L
                                if (netTaka > 0L) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Estimated 2.5% Zakat Payable: ৳${(netTaka * 25L) / 1000L}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = StatusEmerald
                                    )
                                }
                            }
                            "s6" -> {
                                Text("Select Blood Group to view Dhaka Emergency Helpline & Compatibility:", style = MaterialTheme.typography.bodySmall)
                                Spacer(Modifier.height(6.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(listOf("A+", "B+", "O+", "AB+", "O-")) { bg ->
                                        FilterChip(selected = bloodGroupFilter == bg, onClick = { bloodGroupFilter = bg }, label = { Text(bg) })
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Blood Group $bloodGroupFilter • Dhaka Medical & Quantum Voluntary Helplines open 24/7 (Free public access).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            else -> {
                                Text(
                                    text = "Full public information, rates, and directory previews are unlocked for everyone. Sign in only if you choose to submit a tracked personal order below.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Quantity", style = MaterialTheme.typography.labelLarge)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { if (quantity > 1) quantity-- }) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease quantity")
                    }
                    Text("$quantity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { if (quantity < 20) quantity++ }) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase quantity")
                    }
                }
            }

            OutlinedTextField(
                value = orderNote,
                onValueChange = { orderNote = it },
                label = { Text("Order Details / Option (Preserved during sign-in)") },
                placeholder = { Text(item.notePlaceholder) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Subtotal ($quantity × ${formatBdt(item.pricePaisa)})")
                Text(formatBdt(subtotalPaisa), fontWeight = FontWeight.SemiBold)
            }
            if (item.shippingPaisa > 0L) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Delivery")
                    Text(formatBdt(item.shippingPaisa))
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total Payable", fontWeight = FontWeight.Bold)
                Text(formatBdt(totalPayablePaisa), fontWeight = FontWeight.Bold, color = VyronMagenta)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Estimated Cashback (${if (user?.isActiveBusinessMember == true) "Lifetime Member" else "Customer"} ${formatBps(cbRate)}): credited after verification.",
                style = MaterialTheme.typography.bodySmall,
                color = StatusEmerald
            )
            Spacer(Modifier.height(12.dp))
            Text("Select Payment Method", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(methods) { m ->
                    FilterChip(selected = selectedMethod == m, onClick = { selectedMethod = m }, label = { Text(m) })
                }
            }
            Spacer(Modifier.height(16.dp))
            GlossyCapsuleButton(
                text = if (user == null) {
                    "Sign In & Place Order (${formatBdt(totalPayablePaisa)})"
                } else {
                    "Submit Order (${formatBdt(totalPayablePaisa)})"
                },
                tag = "submit_order_button",
                onClick = { onConfirmOrder(quantity, selectedMethod, orderNote) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(22.dp))
        }
    }
}

@Composable
fun LiveSupportScreen(
    user: VyronUser?,
    messages: List<SupportMessage>,
    recentTransactions: List<ServiceTransaction> = emptyList(),
    isLoading: Boolean = false,
    errorMessage: String? = null,
    isSending: Boolean = false,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onRequireAuthForSupport: (String) -> Unit
) {
    BackHandler { onBack() }

    var input by remember { mutableStateOf("") }
    var guestFaqAnswer by remember { mutableStateOf<String?>(null) }
    val quickChips = listOf("FAQ", "Order Tracking", "Contact Us")
    val listState = rememberLazyListState()

    val submitCurrentInput: () -> Unit = {
        val draft = input.trim()
        if (draft.isNotEmpty() && !isSending) {
            input = ""
            if (user == null) {
                onRequireAuthForSupport(draft)
            } else {
                onSendMessage(draft)
            }
        }
    }

    LaunchedEffect(messages.size, guestFaqAnswer) {
        val totalItems = 1 + (if (!guestFaqAnswer.isNullOrBlank()) 1 else 0) + messages.size
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val horizontalPad = if (maxWidth >= 700.dp) 28.dp else 16.dp
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
                    .padding(start = horizontalPad, end = horizontalPad, top = 8.dp, bottom = 96.dp)
            ) {
                // Header matching Screen 6 (< Live Support ● Online ⋮)
                Box(modifier = Modifier.fillMaxWidth()) {
                    IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = LocalVyronGlass.current.textPrimary)
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Text("Live Support", style = MaterialTheme.typography.titleLarge, color = LocalVyronGlass.current.textPrimary, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(StatusEmerald))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = if (user == null) "Online • Public FAQ" else "Online • Live Sync",
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusEmerald,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    IconButton(
                        onClick = { guestFaqAnswer = "VYRON 24/7 Support • Lifetime Members receive priority ticket handling in Bangla & English." },
                        modifier = Modifier.align(Alignment.CenterEnd)
                    ) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "Support Info", tint = LocalVyronGlass.current.textPrimary)
                    }
                }

                Spacer(Modifier.height(10.dp))

                if (!errorMessage.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = StatusCrimson.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, StatusCrimson.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusCrimson,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Initial Agent Greeting matching Screen 6
                    item {
                        Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(LocalVyronGlass.current.glassFillElevated)
                                    .border(1.dp, LocalVyronGlass.current.glassBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = LocalVyronGlass.current.accentMagenta, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = LocalVyronGlass.current.glassFillElevated,
                                    border = BorderStroke(1.dp, LocalVyronGlass.current.glassBorder)
                                ) {
                                    Text(
                                        text = "Hello!\nHow can we help you today?",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = LocalVyronGlass.current.textPrimary,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    )
                                }
                                Text(
                                    text = "VYRON Support • Online Now",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LocalVyronGlass.current.textSecondary,
                                    modifier = Modifier.padding(top = 3.dp, start = 4.dp)
                                )
                            }
                        }
                    }

                    if (isLoading && messages.isEmpty()) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = VyronMagenta,
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Syncing support messages...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LocalVyronGlass.current.textSecondary
                                )
                            }
                        }
                    }

                    if (!guestFaqAnswer.isNullOrBlank()) {
                        item {
                            Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(LocalVyronGlass.current.glassFillElevated),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = LocalVyronGlass.current.accentMagenta, modifier = Modifier.size(18.dp))
                                }
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = LocalVyronGlass.current.glassFillElevated,
                                    border = BorderStroke(1.dp, LocalVyronGlass.current.glassBorder)
                                ) {
                                    Text(
                                        text = guestFaqAnswer!!,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = LocalVyronGlass.current.textPrimary,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }

                    items(messages, key = { it.id.ifBlank { "${it.senderRole}_${it.createdAt?.seconds}_${it.message.hashCode()}" } }) { msg ->
                        val isUser = msg.senderRole == "USER"
                        if (isUser) {
                            Column(
                                horizontalAlignment = Alignment.End,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .widthIn(max = 260.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(Brush.horizontalGradient(listOf(VyronMagentaDeep, VyronMagentaBright)))
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(msg.message, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(top = 3.dp, end = 4.dp)
                                ) {
                                    Text(formatDateShort(msg.createdAt), style = MaterialTheme.typography.labelSmall, color = LocalVyronGlass.current.textSecondary)
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Rounded.DoneAll, contentDescription = null, tint = StatusBlue, modifier = Modifier.size(13.dp))
                                }
                            }
                        } else {
                            Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(LocalVyronGlass.current.glassFillElevated)
                                        .border(1.dp, LocalVyronGlass.current.glassBorder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = LocalVyronGlass.current.accentMagenta, modifier = Modifier.size(18.dp))
                                }
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = LocalVyronGlass.current.glassFillElevated,
                                        border = BorderStroke(1.dp, LocalVyronGlass.current.glassBorder),
                                        modifier = Modifier.widthIn(max = 260.dp)
                                    ) {
                                        Text(
                                            text = msg.message,
                                            color = LocalVyronGlass.current.textPrimary,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        )
                                    }
                                    Text(
                                        text = "Support Agent • ${formatDateShort(msg.createdAt)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LocalVyronGlass.current.textSecondary,
                                        modifier = Modifier.padding(top = 3.dp, start = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Quick Pill Buttons centered matching Screen 6 (FAQ, Order Tracking, Contact Us)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    quickChips.forEach { chip ->
                        val chipTag = "live_support_chip_" + chip.lowercase().replace(' ', '_')
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = LocalVyronGlass.current.glassFillElevated,
                            border = BorderStroke(1.dp, LocalVyronGlass.current.glassBorder),
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .testTag(chipTag)
                                .clickable {
                                    when (chip) {
                                        "Order Tracking" -> {
                                            if (user == null) {
                                                guestFaqAnswer = "Sign in to track live order verification & cashback progress on your Home and My Orders screens."
                                            } else if (recentTransactions.isEmpty()) {
                                                guestFaqAnswer = "You currently have no active orders. Visit Online Shop or All Services to place an order."
                                            } else {
                                                val latest = recentTransactions.first()
                                                guestFaqAnswer = "Latest Order: ${latest.itemTitle} (${formatBdt(latest.transactionAmountPaisa)}) • Status: ${latest.transactionStatus.replace('_', ' ')} • ${formatDateShort(latest.createdAt)}."
                                            }
                                        }
                                        "FAQ" -> {
                                            guestFaqAnswer = "Public services & browsing are open to everyone. Business Membership is Lifetime once activated (${if (user?.isActiveBusinessMember == true) "Active on your account" else "one-time fee"})."
                                        }
                                        else -> {
                                            if (user == null) {
                                                guestFaqAnswer = "অবশ্যই! আপনি এখানে মেসেজ পাঠালে আমাদের টিম বাংলা ও ইংরেজিতে দ্রুত সহায়তা দেবে।"
                                            } else {
                                                guestFaqAnswer = null
                                                onSendMessage("অবশ্যই! আমি সাপোর্ট টিমের সাথে যোগাযোগ করতে চাই।")
                                            }
                                        }
                                    }
                                }
                        ) {
                            Text(
                                text = chip,
                                style = MaterialTheme.typography.labelMedium,
                                color = LocalVyronGlass.current.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                // Composer Bar matching Screen 6
                val glass = LocalVyronGlass.current
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .shadow(6.dp, RoundedCornerShape(50), ambientColor = glass.shadowColor, spotColor = glass.shadowColor),
                        shape = RoundedCornerShape(50),
                        color = glass.glassFillElevated,
                        border = BorderStroke(1.dp, glass.glassBorder)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 13.dp)
                        ) {
                            if (input.isEmpty()) {
                                Text(
                                    text = if (user == null) "Type a message (sign-in to send)..." else "Type a message...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = glass.textSecondary
                                )
                            }
                            BasicTextField(
                                value = input,
                                onValueChange = { input = it },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(onSend = { submitCurrentInput() }),
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = glass.textPrimary),
                                cursorBrush = SolidColor(VyronMagenta),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("live_support_input")
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = submitCurrentInput,
                        enabled = !isSending,
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(8.dp, CircleShape, ambientColor = VyronMagenta, spotColor = VyronMagenta)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(VyronMagentaDeep, VyronMagentaBright)))
                            .testTag("live_support_send_button")
                    ) {
                        if (isSending) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}
