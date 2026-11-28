package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.VyronUser
import com.example.ui.theme.LocalVyronGlass
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.VyronMagenta
import com.example.ui.theme.VyronMagentaBright
import com.example.ui.theme.VyronMagentaDeep

/**
 * Premium iOS-style Liquid Glass right-side ProfileDrawer overlay.
 * Intended to be rendered inside a full-screen Box above the blurred main content (`Modifier.blur(...)`).
 */
@Composable
fun BoxScope.ProfileDrawer(
    visible: Boolean,
    user: VyronUser?,
    userPhotoUrl: String = "",
    copy: VyronCopy,
    unreadCount: Int,
    savedCount: Int,
    logoUrl: String = "",
    brandName: String = "VYRON",
    onDismiss: () -> Unit,
    onNavigateProfile: () -> Unit,
    onNavigateAccountSettings: () -> Unit,
    onNavigateOrders: () -> Unit,
    onNavigateMembership: () -> Unit,
    onNavigateWallet: () -> Unit,
    onNavigateSavedItems: () -> Unit,
    onNavigateNotifications: () -> Unit,
    onNavigateLanguageSettings: () -> Unit,
    onNavigateThemeSettings: () -> Unit,
    onNavigateSupport: () -> Unit,
    onNavigateReferralHub: () -> Unit,
    onNavigateAdmin: () -> Unit,
    onSignInClick: () -> Unit,
    onLogout: () -> Unit
) {
    val glass = LocalVyronGlass.current
    BackHandler(enabled = visible) { onDismiss() }

    // Frosted translucent overlay scrim over the blurred app content
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag("profile_drawer_scrim")
                .background(
                    if (glass.isDark) {
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFF140610).copy(alpha = 0.48f),
                                Color(0xFF140610).copy(alpha = 0.62f)
                            )
                        )
                    } else {
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xFFFFE4F0).copy(alpha = 0.36f),
                                Color(0xFF421029).copy(alpha = 0.18f)
                            )
                        )
                    }
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        )
    }

    // Right-side slide-in frosted glass panel matching Reference Screen 2
    AnimatedVisibility(
        visible = visible,
        enter = slideInHorizontally(
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.88f),
            initialOffsetX = { it }
        ) + fadeIn(),
        exit = slideOutHorizontally(
            animationSpec = spring(stiffness = Spring.StiffnessMedium),
            targetOffsetX = { it }
        ) + fadeOut(),
        modifier = Modifier.align(Alignment.CenterEnd)
    ) {
        ProfileDrawerContent(
            user = user,
            userPhotoUrl = userPhotoUrl,
            copy = copy,
            unreadCount = unreadCount,
            savedCount = savedCount,
            logoUrl = logoUrl,
            brandName = brandName,
            onClose = onDismiss,
            onNavigateProfile = onNavigateProfile,
            onNavigateAccountSettings = onNavigateAccountSettings,
            onNavigateOrders = onNavigateOrders,
            onNavigateMembership = onNavigateMembership,
            onNavigateWallet = onNavigateWallet,
            onNavigateSavedItems = onNavigateSavedItems,
            onNavigateNotifications = onNavigateNotifications,
            onNavigateLanguageSettings = onNavigateLanguageSettings,
            onNavigateThemeSettings = onNavigateThemeSettings,
            onNavigateSupport = onNavigateSupport,
            onNavigateReferralHub = onNavigateReferralHub,
            onNavigateAdmin = onNavigateAdmin,
            onSignInClick = onSignInClick,
            onLogout = onLogout
        )
    }
}

@Composable
fun ProfileDrawerContent(
    user: VyronUser?,
    userPhotoUrl: String = "",
    copy: VyronCopy,
    unreadCount: Int,
    savedCount: Int,
    logoUrl: String = "",
    brandName: String = "VYRON",
    onClose: () -> Unit,
    onNavigateProfile: () -> Unit,
    onNavigateAccountSettings: () -> Unit,
    onNavigateOrders: () -> Unit,
    onNavigateMembership: () -> Unit,
    onNavigateWallet: () -> Unit,
    onNavigateSavedItems: () -> Unit,
    onNavigateNotifications: () -> Unit,
    onNavigateLanguageSettings: () -> Unit,
    onNavigateThemeSettings: () -> Unit,
    onNavigateSupport: () -> Unit,
    onNavigateReferralHub: () -> Unit,
    onNavigateAdmin: () -> Unit,
    onSignInClick: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalVyronGlass.current
    val drawerShape = RoundedCornerShape(topStart = 30.dp, bottomStart = 30.dp)
    val consistentIconTint = if (glass.isDark) glass.accentMagenta else Color(0xFF4A2538)

    Surface(
        shape = drawerShape,
        color = if (glass.isDark) {
            glass.glassFillElevated.copy(alpha = 0.94f)
        } else {
            Color(0xFFFFF0F6).copy(alpha = 0.93f)
        },
        border = BorderStroke(
            width = 1.2.dp,
            brush = Brush.verticalGradient(
                listOf(glass.glassBorder, glass.glassBorder.copy(alpha = 0.40f))
            )
        ),
        shadowElevation = 24.dp,
        modifier = modifier
            .widthIn(max = 310.dp)
            .fillMaxHeight()
            .testTag("profile_drawer_panel")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            glass.bgTop.copy(alpha = 0.78f),
                            glass.bgMid.copy(alpha = 0.72f),
                            glass.bgBottom.copy(alpha = 0.84f)
                        )
                    )
                )
                .drawBehind {
                    // Subtle iOS glass specular highlight along left and top edge
                    drawRect(
                        brush = Brush.verticalGradient(
                            0f to Color.White.copy(alpha = if (glass.isDark) 0.08f else 0.36f),
                            0.25f to Color.Transparent
                        )
                    )
                }
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            // Top bar with subtle brand badge on left & crisp close (X) icon on top right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    VyronOfficialLogo(
                        logoUrl = logoUrl,
                        size = 28.dp,
                        cornerRadius = 8.dp,
                        padding = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = brandName.ifBlank { "VYRON" },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = glass.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("close_drawer_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close Menu",
                        tint = glass.textPrimary
                    )
                }
            }

            // Centered Profile Avatar, Name & Membership Pill matching Reference Screen 2
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(82.dp)
                        .shadow(12.dp, CircleShape, ambientColor = glass.shadowColor, spotColor = glass.shadowColor)
                        .clip(CircleShape)
                        .border(2.5.dp, Color.White, CircleShape)
                        .background(Brush.linearGradient(listOf(VyronMagentaDeep, VyronMagentaBright))),
                    contentAlignment = Alignment.Center
                ) {
                    if (userPhotoUrl.isNotBlank()) {
                        VyronAsyncImage(
                            imageUrl = userPhotoUrl,
                            contentDescription = user?.name ?: "Profile Photo",
                            contentScale = ContentScale.Crop,
                            fallbackIcon = Icons.Rounded.Person,
                            fallbackTint = Color.White,
                            iconSize = 36.dp,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = user?.name?.take(1)?.uppercase()?.ifBlank { "V" } ?: "G",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = user?.name?.ifBlank { "VYRON Member" } ?: copy.guestExplorer,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = glass.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = VyronMagenta,
                    shadowElevation = 4.dp
                ) {
                    Text(
                        text = when {
                            user == null -> if (copy.isBn) "অতিথি" else "Guest Explorer"
                            user.isActiveBusinessMember -> if (copy.isBn) "প্রিমিয়াম মেম্বার" else "Premium Member"
                            else -> if (copy.isBn) "স্ট্যান্ডার্ড মেম্বার" else "Standard Member"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = glass.glassBorder.copy(alpha = 0.65f))
            Spacer(Modifier.height(6.dp))

            // Scrollable List of Menu Items matching Reference Screen 2 with consistent icons
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                ProfileDrawerMenuRow(
                    title = copy.myProfile,
                    icon = Icons.Rounded.Person,
                    iconTint = consistentIconTint,
                    tag = "drawer_item_profile"
                ) { onClose(); onNavigateProfile() }

                ProfileDrawerMenuRow(
                    title = copy.accountSettings,
                    icon = Icons.Rounded.ManageAccounts,
                    iconTint = consistentIconTint,
                    tag = "drawer_item_account_settings"
                ) { onClose(); onNavigateAccountSettings() }

                ProfileDrawerMenuRow(
                    title = copy.myOrders,
                    icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                    iconTint = consistentIconTint,
                    tag = "drawer_item_orders"
                ) { onClose(); onNavigateOrders() }

                ProfileDrawerMenuRow(
                    title = copy.membershipDetails,
                    icon = Icons.Rounded.WorkspacePremium,
                    iconTint = consistentIconTint,
                    tag = "drawer_item_membership"
                ) { onClose(); onNavigateMembership() }

                ProfileDrawerMenuRow(
                    title = copy.walletWithdraw,
                    icon = Icons.Rounded.AccountBalanceWallet,
                    iconTint = consistentIconTint,
                    tag = "drawer_item_wallet"
                ) { onClose(); onNavigateWallet() }

                ProfileDrawerMenuRow(
                    title = copy.savedItems,
                    icon = Icons.Rounded.FavoriteBorder,
                    iconTint = consistentIconTint,
                    badgeCount = savedCount,
                    badgeColor = VyronMagenta,
                    tag = "drawer_item_saved"
                ) { onClose(); onNavigateSavedItems() }

                ProfileDrawerMenuRow(
                    title = copy.notifications,
                    icon = Icons.Rounded.Notifications,
                    iconTint = consistentIconTint,
                    badgeCount = unreadCount,
                    badgeColor = StatusCrimson,
                    tag = "drawer_item_notifications"
                ) { onClose(); onNavigateNotifications() }

                ProfileDrawerMenuRow(
                    title = copy.languageSettings,
                    icon = Icons.Rounded.Language,
                    iconTint = consistentIconTint,
                    tag = "drawer_item_language"
                ) { onClose(); onNavigateLanguageSettings() }

                ProfileDrawerMenuRow(
                    title = copy.themeSettings,
                    icon = Icons.Rounded.DarkMode,
                    iconTint = consistentIconTint,
                    tag = "drawer_item_theme"
                ) { onClose(); onNavigateThemeSettings() }

                ProfileDrawerMenuRow(
                    title = copy.helpAndSupport,
                    icon = Icons.AutoMirrored.Rounded.HelpOutline,
                    iconTint = consistentIconTint,
                    tag = "drawer_item_support"
                ) { onClose(); onNavigateSupport() }

                ProfileDrawerMenuRow(
                    title = copy.referralHub,
                    icon = Icons.Rounded.CardGiftcard,
                    iconTint = consistentIconTint,
                    tag = "drawer_item_referral"
                ) { onClose(); onNavigateReferralHub() }

                if (user?.isAdminUser == true) {
                    ProfileDrawerMenuRow(
                        title = copy.adminPanel,
                        icon = Icons.Rounded.AdminPanelSettings,
                        iconTint = consistentIconTint,
                        tag = "drawer_item_admin"
                    ) { onClose(); onNavigateAdmin() }
                }
            }

            Spacer(Modifier.height(10.dp))
            if (user == null) {
                GlossyCapsuleButton(
                    text = "${copy.signIn} / Create Account",
                    icon = Icons.Rounded.Person,
                    tag = "drawer_signin_button",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onClose(); onSignInClick() }
                )
            } else {
                GlossyCapsuleButton(
                    text = copy.logout,
                    icon = Icons.AutoMirrored.Rounded.Logout,
                    tag = "drawer_logout_button",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onClose(); onLogout() }
                )
            }
        }
    }
}

@Composable
private fun ProfileDrawerMenuRow(
    title: String,
    icon: ImageVector,
    iconTint: Color,
    badgeCount: Int = 0,
    badgeColor: Color = StatusCrimson,
    tag: String = "",
    onClick: () -> Unit
) {
    val glass = LocalVyronGlass.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(21.dp)
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = glass.textPrimary,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badgeCount.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
