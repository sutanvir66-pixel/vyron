package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Redeem
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CashbackRecord
import com.example.model.ReferralSettings
import com.example.model.ServiceTransaction
import com.example.model.VyronUser
import com.example.model.Wallet
import com.example.model.formatBdt
import com.example.model.formatBps
import com.example.ui.theme.LocalVyronGlass
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.VyronGold
import com.example.ui.theme.VyronGoldBright
import com.example.ui.theme.VyronGoldDeep
import com.example.ui.theme.VyronMagenta
import com.example.ui.theme.VyronMagentaBright
import com.example.ui.theme.VyronMagentaDeep

@Composable
fun WalletRewardsDashboardCard(
    user: VyronUser?,
    wallet: Wallet,
    settings: ReferralSettings,
    referralCount: Int,
    cashbackCount: Int,
    copy: VyronCopy,
    onOpenWallet: () -> Unit,
    onOpenReferrals: () -> Unit,
    onOpenCashback: () -> Unit,
    modifier: Modifier = Modifier,
    recentTransactions: List<ServiceTransaction> = emptyList(),
    cashbacks: List<CashbackRecord> = emptyList(),
    isHistoryLoading: Boolean = false,
    historyError: String? = null
) {
    val glass = LocalVyronGlass.current
    var hideBalances by rememberSaveable { mutableStateOf(false) }

    val historyItems = remember(user, settings, recentTransactions, cashbacks) {
        buildCashbackHistoryItems(
            user = user,
            settings = settings,
            transactions = recentTransactions,
            cashbacks = cashbacks
        )
    }

    val availableText = if (hideBalances) "৳ ••••" else formatBdt(wallet.availableBalancePaisa)
    val pendingText = if (hideBalances) "৳ •••" else formatBdt(wallet.pendingBalancePaisa)
    val cashbackText = if (hideBalances) "৳ ••••" else formatBdt(wallet.cashbackBalancePaisa)
    val referralRewardsPaisa = maxOf(
        wallet.totalEarnedPaisa,
        wallet.availableBalancePaisa + wallet.pendingBalancePaisa
    )
    val referralRewardsText = if (hideBalances) "৳ ••••" else formatBdt(referralRewardsPaisa)

    val maxCashbackBps = if (user?.isActiveBusinessMember == true) {
        settings.memberCashbackRatesBps.values.maxOrNull() ?: 400L
    } else {
        settings.customerCashbackRatesBps.values.maxOrNull() ?: 200L
    }

    val tierLabel = when {
        user == null -> if (copy.isBn) "অতিথি" else "Guest"
        user.isActiveBusinessMember -> if (copy.isBn) "প্রিমিয়াম" else "Business"
        else -> if (copy.isBn) "ভেরিফায়েড" else "Standard"
    }

    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("main_wallet_rewards_dashboard"),
        cornerRadius = 24.dp,
        elevated = true,
        padding = PaddingValues(16.dp)
    ) {
        // Top Header: Wallet Balance label + Visibility toggle + Open Wallet pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.linearGradient(listOf(VyronMagentaDeep, VyronMagentaBright))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalanceWallet,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (copy.isBn) "ওয়ালেট ব্যালেন্স" else "Wallet Balance",
                            style = MaterialTheme.typography.labelLarge,
                            color = glass.textSecondary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = (if (user?.isActiveBusinessMember == true) VyronGold else VyronMagenta).copy(alpha = 0.16f),
                            border = BorderStroke(
                                1.dp,
                                (if (user?.isActiveBusinessMember == true) VyronGold else VyronMagenta).copy(alpha = 0.35f)
                            )
                        ) {
                            Text(
                                text = tierLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (user?.isActiveBusinessMember == true) VyronGoldDeep else VyronMagenta,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                maxLines = 1
                            )
                        }
                    }
                    Text(
                        text = availableText,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = glass.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { hideBalances = !hideBalances },
                    modifier = Modifier.testTag("dashboard_balance_toggle")
                ) {
                    Icon(
                        imageVector = if (hideBalances) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        contentDescription = if (hideBalances) "Show balance" else "Hide balance",
                        tint = glass.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = VyronMagenta.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, VyronMagenta.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .testTag("dashboard_wallet_button")
                        .clickable(onClick = onOpenWallet)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (copy.isBn) "ওয়ালেট" else "Wallet",
                            style = MaterialTheme.typography.labelMedium,
                            color = VyronMagenta,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(3.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = VyronMagenta,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        // Pending / Sign-in Status Caption
        Text(
            text = if (user == null) {
                if (copy.isBn) {
                    "রিওয়ার্ড ও ক্যাশব্যাক দেখতে সাইন ইন করুন • সর্বোচ্চ ${formatBps(maxCashbackBps)} ক্যাশব্যাক"
                } else {
                    "Sign in to sync wallet & rewards • Up to ${formatBps(maxCashbackBps)} cashback"
                }
            } else {
                if (copy.isBn) {
                    "পেন্ডিং: $pendingText • মোট অর্জিত: ${if (hideBalances) "৳ •••" else formatBdt(wallet.totalEarnedPaisa)}"
                } else {
                    "Pending: $pendingText • Total Earned: ${if (hideBalances) "৳ •••" else formatBdt(wallet.totalEarnedPaisa)}"
                }
            },
            style = MaterialTheme.typography.bodySmall,
            color = glass.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 2.dp)
        )

        Spacer(Modifier.height(12.dp))

        // Current Rewards Strip: Cashback Rewards + Referral Rewards
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val stackTiles = maxWidth < 310.dp
            if (stackTiles) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    RewardSummaryTile(
                        title = if (copy.isBn) "ক্যাশব্যাক রিওয়ার্ড" else "Cashback Rewards",
                        value = cashbackText,
                        subtitle = if (user != null && cashbackCount > 0) {
                            if (copy.isBn) "$cashbackCount টি রিওয়ার্ড" else "$cashbackCount rewards credited"
                        } else {
                            if (copy.isBn) "সর্বোচ্চ ${formatBps(maxCashbackBps)}" else "Up to ${formatBps(maxCashbackBps)} rate"
                        },
                        icon = Icons.Rounded.LocalOffer,
                        accentColor = StatusEmerald,
                        tag = "dashboard_cashback_tile",
                        onClick = onOpenCashback,
                        modifier = Modifier.fillMaxWidth()
                    )
                    RewardSummaryTile(
                        title = if (copy.isBn) "রেফারেল রিওয়ার্ড" else "Referral Rewards",
                        value = referralRewardsText,
                        subtitle = if (user != null) {
                            if (copy.isBn) "$referralCount টি রেফারেল" else "$referralCount referrals • ${formatBps(settings.membershipCommissionBps)}"
                        } else {
                            if (copy.isBn) "প্রতি মেম্বারে ${formatBps(settings.membershipCommissionBps)}" else "${formatBps(settings.membershipCommissionBps)} member bonus"
                        },
                        icon = Icons.Rounded.Groups,
                        accentColor = VyronMagenta,
                        tag = "dashboard_referral_tile",
                        onClick = onOpenReferrals,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RewardSummaryTile(
                        title = if (copy.isBn) "ক্যাশব্যাক রিওয়ার্ড" else "Cashback Rewards",
                        value = cashbackText,
                        subtitle = if (user != null && cashbackCount > 0) {
                            if (copy.isBn) "$cashbackCount টি রিওয়ার্ড" else "$cashbackCount credited"
                        } else {
                            if (copy.isBn) "সর্বোচ্চ ${formatBps(maxCashbackBps)}" else "Up to ${formatBps(maxCashbackBps)}"
                        },
                        icon = Icons.Rounded.LocalOffer,
                        accentColor = StatusEmerald,
                        tag = "dashboard_cashback_tile",
                        onClick = onOpenCashback,
                        modifier = Modifier.weight(1f)
                    )
                    RewardSummaryTile(
                        title = if (copy.isBn) "রেফারেল রিওয়ার্ড" else "Referral Rewards",
                        value = referralRewardsText,
                        subtitle = if (user != null) {
                            if (copy.isBn) "$referralCount টি রেফারেল" else "$referralCount referrals"
                        } else {
                            if (copy.isBn) "${formatBps(settings.membershipCommissionBps)} বোনাস" else "${formatBps(settings.membershipCommissionBps)} bonus"
                        },
                        icon = Icons.Rounded.Groups,
                        accentColor = VyronMagenta,
                        tag = "dashboard_referral_tile",
                        onClick = onOpenReferrals,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Quick-Access Buttons for Referral & Cashback Features
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GlossyCapsuleButton(
                text = if (copy.isBn) "রেফার ও আয়" else "Refer & Earn",
                icon = Icons.Rounded.Share,
                tag = "dashboard_referral_button",
                modifier = Modifier.weight(1f),
                onClick = onOpenReferrals
            )

            Surface(
                shape = RoundedCornerShape(50),
                color = if (glass.isDark) Color(0xFF422239) else Color(0xFFFFF5F9),
                border = BorderStroke(1.2.dp, VyronGold.copy(alpha = 0.65f)),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .shadow(
                        elevation = 6.dp,
                        shape = RoundedCornerShape(50),
                        ambientColor = VyronGold.copy(alpha = 0.22f),
                        spotColor = VyronGold.copy(alpha = 0.22f)
                    )
                    .clip(RoundedCornerShape(50))
                    .testTag("dashboard_cashback_button")
                    .clickable(onClick = onOpenCashback)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(VyronGoldBright, VyronGold))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Redeem,
                            contentDescription = null,
                            tint = Color(0xFF4F3400),
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = if (copy.isBn) "ক্যাশব্যাক" else "Cashback",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (glass.isDark) VyronGoldBright else VyronMagentaDeep,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Inline Cashback History Strip inside the Main Dashboard Card
        CompactDashboardCashbackHistoryStrip(
            isSignedIn = user != null,
            isLoading = isHistoryLoading,
            errorMessage = historyError,
            items = historyItems,
            hideAmounts = hideBalances,
            copy = copy,
            onOpenCashback = onOpenCashback
        )
    }
}

@Composable
private fun RewardSummaryTile(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalVyronGlass.current
    val shape = RoundedCornerShape(18.dp)
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(shape)
            .testTag(tag)
            .clickable(onClick = onClick),
        shape = shape,
        color = if (glass.isDark) Color.White.copy(alpha = 0.06f) else Color(0xFFFFF8FB),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.22f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.14f))
                    .border(1.dp, accentColor.copy(alpha = 0.24f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(9.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
