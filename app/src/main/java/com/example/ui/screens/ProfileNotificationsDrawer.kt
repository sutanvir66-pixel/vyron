package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Badge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppNotification
import com.example.model.ServiceCatalogItem
import com.example.model.ServiceTransaction
import com.example.model.VyronUser
import com.example.model.Wallet
import com.example.model.formatBdt
import com.example.model.formatDateShort
import com.example.ui.components.GlossyCapsuleButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.VyronAsyncImage
import com.example.ui.components.VyronCopy
import com.example.ui.components.VyronOfficialLogo
import com.example.ui.theme.LocalVyronGlass
import com.example.ui.theme.StatusBlue
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.VyronGold
import com.example.ui.theme.VyronMagenta
import com.example.ui.theme.VyronMagentaBright
import com.example.ui.theme.VyronMagentaDeep

enum class ProfileSheetKind {
    EDIT_PROFILE,
    MY_ORDERS,
    SAVED_ITEMS,
    SETTINGS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    user: VyronUser,
    userPhotoUrl: String = "",
    wallet: Wallet,
    transactions: List<ServiceTransaction>,
    referralCount: Int,
    savedItems: List<ServiceCatalogItem>,
    initialSheet: ProfileSheetKind? = null,
    currentTheme: String,
    currentLanguage: String,
    isBusy: Boolean,
    onBack: () -> Unit,
    onNavigateMembership: () -> Unit,
    onNavigateReferrals: () -> Unit,
    onNavigateWallet: () -> Unit,
    onNavigateSupport: () -> Unit,
    onRemoveSavedItem: (String) -> Unit,
    onOrderSavedItem: (ServiceCatalogItem) -> Unit,
    onSavePreferences: (name: String, phone: String, consentPhone: Boolean, lang: String, theme: String) -> Unit,
    onBindLateReferral: (String) -> Unit,
    onSignOut: () -> Unit
) {
    BackHandler { onBack() }

    var activeSheet by remember(initialSheet) { mutableStateOf(initialSheet) }
    var nameInput by remember(user.name) { mutableStateOf(user.name) }
    var phoneInput by remember(user.phone) { mutableStateOf(user.phone) }
    var consentPhone by remember(user.phoneConsentToReferrer) { mutableStateOf(user.phoneConsentToReferrer) }
    var selectedLang by remember(currentLanguage) { mutableStateOf(currentLanguage) }
    var selectedTheme by remember(currentTheme) { mutableStateOf(currentTheme) }
    var lateReferralInput by remember { mutableStateOf("") }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val horizontalPad = if (maxWidth >= 700.dp) 28.dp else 16.dp
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = horizontalPad, end = horizontalPad, top = 8.dp, bottom = 108.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Top Bar matching Screen 5
                item {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.align(Alignment.CenterStart)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = LocalVyronGlass.current.textPrimary)
                        }
                        Text(
                            text = "My Profile",
                            style = MaterialTheme.typography.titleLarge,
                            color = LocalVyronGlass.current.textPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.Center)
                        )
                        IconButton(
                            onClick = { activeSheet = ProfileSheetKind.SETTINGS },
                            modifier = Modifier.align(Alignment.CenterEnd)
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = LocalVyronGlass.current.textPrimary)
                        }
                    }
                }

                // Centered Avatar, Name, Email, Verified + 3-stat Glass Card matching Screen 5
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(82.dp)
                                .clip(CircleShape)
                                .border(2.5.dp, Color.White, CircleShape)
                                .background(Brush.linearGradient(listOf(VyronMagentaDeep, VyronMagentaBright))),
                            contentAlignment = Alignment.Center
                        ) {
                            if (userPhotoUrl.isNotBlank()) {
                                VyronAsyncImage(
                                    imageUrl = userPhotoUrl,
                                    contentDescription = user.name,
                                    contentScale = ContentScale.Crop,
                                    fallbackIcon = Icons.Rounded.Person,
                                    fallbackTint = Color.White,
                                    iconSize = 38.dp,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(
                                    text = user.name.take(1).uppercase().ifBlank { "V" },
                                    color = Color.White,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = user.name.ifBlank { "VYRON Member" },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = LocalVyronGlass.current.textPrimary
                        )
                        Text(
                            text = user.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = LocalVyronGlass.current.textSecondary
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = StatusBlue, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (user.isActiveBusinessMember) "Verified • Lifetime Member" else "Verified",
                                style = MaterialTheme.typography.labelMedium,
                                color = StatusBlue,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.height(14.dp))

                        LiquidGlassCard(elevated = true, cornerRadius = 22.dp, padding = PaddingValues(vertical = 14.dp, horizontal = 8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ProfileStatCell("${transactions.size}", "Orders", Modifier.weight(1f)) {
                                    activeSheet = ProfileSheetKind.MY_ORDERS
                                }
                                VerticalDivider(
                                    modifier = Modifier.height(30.dp),
                                    thickness = 1.dp,
                                    color = LocalVyronGlass.current.glassBorder.copy(alpha = 0.7f)
                                )
                                ProfileStatCell("$referralCount", "Referrals", Modifier.weight(1f)) {
                                    onNavigateReferrals()
                                }
                                VerticalDivider(
                                    modifier = Modifier.height(30.dp),
                                    thickness = 1.dp,
                                    color = LocalVyronGlass.current.glassBorder.copy(alpha = 0.7f)
                                )
                                ProfileStatCell(
                                    formatBdt(wallet.availableBalancePaisa),
                                    "Wallet",
                                    Modifier.weight(1f)
                                ) {
                                    onNavigateWallet()
                                }
                            }
                        }
                    }
                }

                // Frosted Glass Profile Action Menu matching Screen 5
                item {
                    LiquidGlassCard(elevated = true, cornerRadius = 24.dp, padding = PaddingValues(vertical = 4.dp)) {
                        ProfileMenuRow("Edit Profile", Icons.Rounded.Edit) {
                            activeSheet = ProfileSheetKind.EDIT_PROFILE
                        }
                        ProfileMenuRow("My Orders", Icons.AutoMirrored.Rounded.ReceiptLong, trailingText = "${transactions.size}") {
                            activeSheet = ProfileSheetKind.MY_ORDERS
                        }
                        ProfileMenuRow(
                            "Membership Details",
                            Icons.Rounded.WorkspacePremium,
                            trailingText = if (user.isActiveBusinessMember) "Lifetime" else "Join"
                        ) {
                            onNavigateMembership()
                        }
                        ProfileMenuRow("Referral Statistics", Icons.Rounded.CardGiftcard, trailingText = "$referralCount") {
                            onNavigateReferrals()
                        }
                        ProfileMenuRow("Transaction History", Icons.Rounded.History) {
                            onNavigateWallet()
                        }
                        ProfileMenuRow("Saved Items", Icons.Rounded.FavoriteBorder, trailingText = "${savedItems.size}") {
                            activeSheet = ProfileSheetKind.SAVED_ITEMS
                        }
                        ProfileMenuRow("Settings", Icons.Rounded.Settings) {
                            activeSheet = ProfileSheetKind.SETTINGS
                        }
                        ProfileMenuRow("Help & Support", Icons.AutoMirrored.Rounded.HelpOutline, showDivider = false) {
                            onNavigateSupport()
                        }
                    }
                }

                item {
                    GlossyCapsuleButton(
                        text = "Logout",
                        icon = Icons.AutoMirrored.Rounded.Logout,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onSignOut
                    )
                }
            }
        }
    }

    // Functional Bottom Sheets for Edit Profile, My Orders, Saved Items, and Settings
    when (activeSheet) {
        ProfileSheetKind.EDIT_PROFILE -> {
            ModalBottomSheet(onDismissRequest = { activeSheet = null }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Text("Edit Profile & Referral Link", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it },
                        label = { Text("Mobile Number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Share Mobile With Referrer", style = MaterialTheme.typography.titleSmall)
                            Text("Masked default: ${user.maskedPhone.ifBlank { "01XXXXXXXXX" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = consentPhone, onCheckedChange = { consentPhone = it }, colors = SwitchDefaults.colors(checkedTrackColor = VyronMagenta))
                    }
                    Spacer(Modifier.height(12.dp))
                    GlossyCapsuleButton(
                        text = "Save Profile Changes",
                        loading = isBusy,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            onSavePreferences(nameInput, phoneInput, consentPhone, selectedLang, selectedTheme)
                            activeSheet = null
                        }
                    )

                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(12.dp))
                    Text("Referral Attribution Status", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    if (user.referralAttributionLocked) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = StatusEmerald, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Linked permanently to code: ${user.referredByCode}", color = StatusEmerald)
                        }
                    } else if (user.isActiveBusinessMember || user.hasCompletedReferralTx) {
                        Text(
                            text = "Referral attribution window closed (available only before Business Membership or first completed order).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        OutlinedTextField(
                            value = lateReferralInput,
                            onValueChange = { lateReferralInput = it.uppercase() },
                            label = { Text("Referral Code (Optional)") },
                            placeholder = { Text("Enter referral code") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("late_referral_input")
                        )
                        Spacer(Modifier.height(8.dp))
                        GlossyCapsuleButton(
                            text = "Confirm & Lock Referrer",
                            loading = isBusy,
                            tag = "confirm_late_referral_button",
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                onBindLateReferral(lateReferralInput)
                                activeSheet = null
                            }
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }

        ProfileSheetKind.MY_ORDERS -> {
            ModalBottomSheet(onDismissRequest = { activeSheet = null }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Text("My Orders (${transactions.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    if (transactions.isEmpty()) {
                        Text("You have no orders yet. Explore Online Shop or All Services to place an order.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        LazyColumn(
                            modifier = Modifier.height(340.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(transactions) { tx ->
                                LiquidGlassCard(padding = PaddingValues(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(tx.itemTitle, style = MaterialTheme.typography.titleSmall)
                                            Text("${tx.serviceCategory} • ${formatBdt(tx.transactionAmountPaisa)} • ${formatDateShort(tx.createdAt)}", style = MaterialTheme.typography.bodySmall, color = LocalVyronGlass.current.textSecondary)
                                        }
                                        StatusBadge(tx.transactionStatus)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }
        }

        ProfileSheetKind.SAVED_ITEMS -> {
            ModalBottomSheet(onDismissRequest = { activeSheet = null }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Text("Saved Items (${savedItems.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    if (savedItems.isEmpty()) {
                        Text("Tap the heart icon on any Online Shop product to save it here.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        LazyColumn(
                            modifier = Modifier.height(320.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(savedItems, key = { it.id }) { item ->
                                LiquidGlassCard(padding = PaddingValues(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.title, style = MaterialTheme.typography.titleSmall)
                                            Text(formatBdt(item.pricePaisa), style = MaterialTheme.typography.bodySmall, color = VyronMagenta, fontWeight = FontWeight.Bold)
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            OutlinedButton(onClick = { onRemoveSavedItem(item.id) }) { Text("Remove") }
                                            GlossyCapsuleButton(text = "Order", onClick = {
                                                activeSheet = null
                                                onOrderSavedItem(item)
                                            })
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }
        }

        ProfileSheetKind.SETTINGS -> {
            ModalBottomSheet(onDismissRequest = { activeSheet = null }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Text("Language & Theme Settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Text("Language", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = selectedLang == "en", onClick = { selectedLang = "en" }, label = { Text("English") })
                        FilterChip(selected = selectedLang == "bn", onClick = { selectedLang = "bn" }, label = { Text("বাংলা") })
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Theme Mode", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = selectedTheme == "system", onClick = { selectedTheme = "system" }, label = { Text("System") })
                        FilterChip(selected = selectedTheme == "light", onClick = { selectedTheme = "light" }, label = { Text("Light") })
                        FilterChip(selected = selectedTheme == "dark", onClick = { selectedTheme = "dark" }, label = { Text("Dark") })
                    }
                    Spacer(Modifier.height(16.dp))
                    GlossyCapsuleButton(
                        text = "Save Settings",
                        loading = isBusy,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            onSavePreferences(nameInput, phoneInput, consentPhone, selectedLang, selectedTheme)
                            activeSheet = null
                        }
                    )
                    Spacer(Modifier.height(22.dp))
                }
            }
        }

        null -> Unit
    }
}

@Composable
private fun ProfileStatCell(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    accent: Color = LocalVyronGlass.current.textPrimary,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
    ) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = accent)
        Text(label, style = MaterialTheme.typography.bodySmall, color = LocalVyronGlass.current.textSecondary)
    }
}

@Composable
private fun ProfileMenuRow(
    title: String,
    icon: ImageVector,
    trailingText: String? = null,
    showDivider: Boolean = true,
    onClick: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = LocalVyronGlass.current.accentMagenta, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = LocalVyronGlass.current.textPrimary,
                modifier = Modifier.weight(1f)
            )
            if (!trailingText.isNullOrBlank()) {
                Text(
                    text = trailingText,
                    style = MaterialTheme.typography.labelMedium,
                    color = VyronMagenta
                )
                Spacer(Modifier.width(6.dp))
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = LocalVyronGlass.current.textSecondary)
        }
        if (showDivider) {
            HorizontalDivider(
                color = LocalVyronGlass.current.glassBorder.copy(alpha = 0.5f),
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
fun NotificationsScreen(
    notifications: List<AppNotification>,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit
) {
    BackHandler { onBack() }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val horizontalPad = if (maxWidth >= 700.dp) 28.dp else 16.dp
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = horizontalPad, end = horizontalPad, top = 10.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = LocalVyronGlass.current.textPrimary)
                        }
                        Text("Notifications", style = MaterialTheme.typography.headlineSmall, color = LocalVyronGlass.current.textPrimary)
                    }
                }
                if (notifications.isEmpty()) {
                    item {
                        LiquidGlassCard(padding = PaddingValues(20.dp)) {
                            Text(
                                text = "No notifications yet. Referral, membership, commission, and withdrawal alerts appear here.",
                                color = LocalVyronGlass.current.textSecondary
                            )
                        }
                    }
                } else {
                    items(notifications) { notif ->
                        LiquidGlassCard(
                            elevated = !notif.read,
                            onClick = { if (!notif.read) onMarkRead(notif.id) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = notif.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = if (!notif.read) FontWeight.Bold else FontWeight.Medium
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(notif.body, style = MaterialTheme.typography.bodySmall, color = LocalVyronGlass.current.textSecondary)
                                    Spacer(Modifier.height(4.dp))
                                    Text(formatDateShort(notif.createdAt), style = MaterialTheme.typography.labelSmall, color = LocalVyronGlass.current.textSecondary)
                                }
                                if (!notif.read) {
                                    Surface(shape = RoundedCornerShape(50), color = VyronMagenta) {
                                        Text("NEW", color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
