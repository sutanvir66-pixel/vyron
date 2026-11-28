package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CashbackRecord
import com.example.model.CommissionRecord
import com.example.model.ReferralAttribution
import com.example.model.ReferralSettings
import com.example.model.VyronUser
import com.example.model.Wallet
import com.example.model.formatBdt
import com.example.model.formatBps
import com.example.ui.components.BindReferrerCodeCard
import com.example.ui.components.CommissionAnalyticsView
import com.example.ui.components.GlossyCapsuleButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.MetricGlassTile
import com.example.ui.components.ReferralCodeHeroCard
import com.example.ui.components.ReferralCommissionCard
import com.example.ui.components.ReferralGoalsProgressCard
import com.example.ui.components.ReferralPersonCard
import com.example.ui.components.ReferredPeopleFilter
import com.example.ui.theme.LocalVyronGlass
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusBlue
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.StatusPurple
import com.example.ui.theme.VyronGold
import com.example.ui.theme.VyronMagenta
import com.example.ui.theme.VyronMagentaDeep

@Composable
fun ReferralDashboardScreen(
    user: VyronUser,
    settings: ReferralSettings,
    wallet: Wallet,
    referrals: List<ReferralAttribution>,
    commissions: List<CommissionRecord>,
    cashbacks: List<CashbackRecord>,
    isBusy: Boolean = false,
    onBack: () -> Unit,
    onGoMembership: () -> Unit,
    onGenerateReferralCode: () -> Unit = {},
    onBindReferralCode: (String) -> Unit = {},
    onShowMessage: (String) -> Unit
) {
    BackHandler { onBack() }

    val glass = LocalVyronGlass.current
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var peopleFilter by remember { mutableStateOf(ReferredPeopleFilter.ALL) }
    var showQrDialog by remember { mutableStateOf(false) }

    val activeCode = user.referralCode.trim()
    val referralLink = remember(activeCode, settings.referralBaseUrl) {
        val base = settings.referralBaseUrl.trimEnd('/')
        if (activeCode.isNotBlank()) "$base?ref=$activeCode" else base
    }

    val shareReferral: () -> Unit = {
        if (activeCode.isBlank()) {
            onShowMessage("Generate your unique referral code first to share an invite link.")
        } else {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                putExtra(Intent.EXTRA_SUBJECT, "Join VYRON with my referral code $activeCode")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Join VYRON for shopping, mobile recharge, and digital services! Use my referral code $activeCode or register here: $referralLink"
                )
                type = "text/plain"
            }
            try {
                context.startActivity(Intent.createChooser(sendIntent, "Share VYRON Referral"))
            } catch (_: ActivityNotFoundException) {
                clipboard.setText(AnnotatedString(referralLink))
                onShowMessage("Referral link copied to clipboard!")
            }
        }
    }

    val customerReferrals = remember(referrals) { referrals.filter { it.referralType == "CUSTOMER" } }
    val memberReferrals = remember(referrals) { referrals.filter { it.referralType == "BUSINESS_MEMBER" } }
    val activeCustomers = remember(customerReferrals) { customerReferrals.count { it.completedEligibleTxCount > 0L } }
    val activeReferralsCount = activeCustomers + memberReferrals.size
    val completedReferralTxs = remember(referrals) { referrals.sumOf { it.completedEligibleTxCount } }

    val filteredReferrals = remember(referrals, peopleFilter) {
        when (peopleFilter) {
            ReferredPeopleFilter.ALL -> referrals
            ReferredPeopleFilter.CUSTOMERS -> referrals.filter { it.referralType == "CUSTOMER" }
            ReferredPeopleFilter.MEMBERS -> referrals.filter { it.referralType == "BUSINESS_MEMBER" }
            ReferredPeopleFilter.ACTIVE -> referrals.filter {
                it.referralType == "BUSINESS_MEMBER" || it.completedEligibleTxCount > 0L
            }
        }
    }

    val pendingComm = commissions.filter { it.status == "PENDING" }.sumOf { it.commissionAmountPaisa }
    val approvedComm = commissions.filter { it.status == "APPROVED" }.sumOf { it.commissionAmountPaisa }
    val availableComm = wallet.availableBalancePaisa
    val paidComm = wallet.totalWithdrawnPaisa
    val rejectedComm = commissions.filter { it.status == "REJECTED" || it.status == "REVERSED" }.sumOf { it.commissionAmountPaisa }
    val earnedTotalComm = commissions
        .filter { it.status in listOf("PENDING", "APPROVED", "AVAILABLE", "WITHDRAWN") }
        .sumOf { it.commissionAmountPaisa }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .testTag("referral_dashboard_screen"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("referral_back_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = glass.textPrimary
                            )
                        }
                        Column {
                            Text(
                                text = "Referral Dashboard",
                                style = MaterialTheme.typography.headlineSmall,
                                color = glass.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Generate your unique code & track referred people",
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(
                        onClick = shareReferral,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("referral_header_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share referral",
                            tint = VyronMagenta
                        )
                    }
                }
            }

            // Unique Referral Code Generation / Sharing Card (Firestore-backed)
            item {
                ReferralCodeHeroCard(
                    user = user,
                    referralLink = referralLink,
                    isBusy = isBusy,
                    showQrDialog = showQrDialog,
                    onToggleQr = { showQrDialog = !showQrDialog },
                    onGenerateCode = onGenerateReferralCode,
                    onCopyCode = {
                        clipboard.setText(AnnotatedString(activeCode))
                        onShowMessage("Referral code copied: $activeCode")
                    },
                    onCopyLink = {
                        clipboard.setText(AnnotatedString(referralLink))
                        onShowMessage("Referral link copied!")
                    },
                    onShare = shareReferral
                )
            }

            // Referral Goals Progress Bar Card
            item {
                ReferralGoalsProgressCard(
                    currentReferrals = referrals.size,
                    activeReferrals = activeReferralsCount,
                    earnedCommissionPaisa = maxOf(earnedTotalComm, wallet.totalEarnedPaisa)
                )
            }

            // Navigation Tabs — Referred People is Tab 0 so users see their referred list right away
            item {
                val tabs = listOf(
                    "Referred People (${referrals.size})",
                    "Commission History",
                    "Commission Analytics"
                )
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.Transparent,
                    contentColor = VyronMagenta,
                    edgePadding = 0.dp
                ) {
                    tabs.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = { Text(title, maxLines = 1) },
                            modifier = Modifier.testTag("referral_tab_$idx")
                        )
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ReferredPeopleFilter.entries) { filter ->
                                val count = when (filter) {
                                    ReferredPeopleFilter.ALL -> referrals.size
                                    ReferredPeopleFilter.CUSTOMERS -> customerReferrals.size
                                    ReferredPeopleFilter.MEMBERS -> memberReferrals.size
                                    ReferredPeopleFilter.ACTIVE -> activeReferralsCount
                                }
                                FilterChip(
                                    selected = peopleFilter == filter,
                                    onClick = { peopleFilter = filter },
                                    label = { Text("${filter.label} ($count)") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = VyronMagenta.copy(alpha = 0.16f),
                                        selectedLabelColor = VyronMagentaDeep
                                    ),
                                    modifier = Modifier.testTag("referral_filter_${filter.name.lowercase()}")
                                )
                            }
                        }
                    }

                    if (filteredReferrals.isEmpty()) {
                        item {
                            val emptyMessage = when {
                                activeCode.isBlank() -> "Generate your unique referral code above, then share it to start building your referred network."
                                peopleFilter == ReferredPeopleFilter.ALL -> "No referred users yet. Share your code $activeCode so friends appear here as soon as they join!"
                                else -> "No referred people match the ${peopleFilter.label.lowercase()} filter."
                            }
                            LiquidGlassCard(
                                padding = PaddingValues(20.dp),
                                modifier = Modifier.testTag("empty_referrals_state")
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = emptyMessage,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = glass.textSecondary
                                    )
                                    if (activeCode.isBlank()) {
                                        GlossyCapsuleButton(
                                            text = "Generate Referral Code",
                                            loading = isBusy,
                                            enabled = !user.suspended,
                                            onClick = onGenerateReferralCode
                                        )
                                    } else if (peopleFilter == ReferredPeopleFilter.ALL) {
                                        GlossyCapsuleButton(
                                            text = "Share Referral Link",
                                            icon = Icons.Rounded.Share,
                                            onClick = shareReferral
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        item {
                            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                val isWide = maxWidth >= 600.dp
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.testTag("referred_people_list")
                                ) {
                                    if (isWide) {
                                        LiquidGlassCard(padding = PaddingValues(12.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text("Referred User", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.4f))
                                                Text("Mobile", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f))
                                                Text("Txs", fontWeight = FontWeight.Bold, modifier = Modifier.weight(0.6f))
                                                Text("Volume", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                                Text("Comm.", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                    filteredReferrals.forEach { ref ->
                                        ReferralPersonCard(ref, isWide)
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    if (commissions.isEmpty()) {
                        item {
                            LiquidGlassCard(padding = PaddingValues(20.dp)) {
                                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    Text("No commission records yet.", style = MaterialTheme.typography.bodyMedium, color = glass.textSecondary)
                                }
                            }
                        }
                    } else {
                        items(commissions, key = { it.id }) { c ->
                            ReferralCommissionCard(c)
                        }
                    }
                }

                2 -> {
                    item {
                        CommissionAnalyticsView(
                            referrals = referrals,
                            wallet = wallet,
                            commissions = commissions,
                            cashbacks = cashbacks,
                            activeReferralsCount = activeReferralsCount
                        )
                    }
                }
            }

            // Optional Bind Friend's Referral Code if not yet locked
            if (!user.referralAttributionLocked && !user.isActiveBusinessMember && !user.hasCompletedReferralTx) {
                item {
                    BindReferrerCodeCard(isBusy = isBusy, onBindCode = onBindReferralCode)
                }
            } else if (user.referredByCode.isNotBlank()) {
                item {
                    LiquidGlassCard(padding = PaddingValues(14.dp)) {
                        Text(
                            text = "Referred by code: ${user.referredByCode}",
                            style = MaterialTheme.typography.labelLarge,
                            color = glass.textSecondary
                        )
                    }
                }
            }

            // KPI Summary Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MetricGlassTile("Total Referred", "${referrals.size}", Icons.Rounded.Groups, VyronMagenta, Modifier.weight(1f))
                        MetricGlassTile("Active Referred", "$activeReferralsCount", Icons.Rounded.CheckCircle, StatusEmerald, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MetricGlassTile("Business Members", "${memberReferrals.size}", Icons.Rounded.WorkspacePremium, VyronGold, Modifier.weight(1f))
                        MetricGlassTile("Completed Txs", "$completedReferralTxs", Icons.AutoMirrored.Rounded.ReceiptLong, StatusBlue, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MetricGlassTile("Pending Comm.", formatBdt(pendingComm), Icons.Rounded.HourglassTop, StatusAmber, Modifier.weight(1f))
                        MetricGlassTile("Available Comm.", formatBdt(availableComm), Icons.Rounded.Paid, StatusEmerald, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MetricGlassTile("Approved Comm.", formatBdt(approvedComm), Icons.Rounded.CheckCircle, StatusBlue, Modifier.weight(1f))
                        MetricGlassTile("Paid / Rejected", "${formatBdt(paidComm)} / ${formatBdt(rejectedComm)}", Icons.Rounded.Analytics, StatusPurple, Modifier.weight(1f))
                    }
                }
            }

            // Non-blocking Business Membership Upgrade Card for Standard Users
            if (!user.isActiveBusinessMember) {
                item {
                    LiquidGlassCard(
                        elevated = false,
                        padding = PaddingValues(16.dp),
                        modifier = Modifier.testTag("referral_membership_upgrade_card")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = VyronGold,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Unlock Full Referral Commissions",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = glass.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Activate Lifetime Business Membership (${formatBdt(settings.membershipPricePaisa)}) to earn ${formatBps(settings.membershipCommissionBps)} member bonus and service commissions.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = glass.textSecondary
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        GlossyCapsuleButton(
                            text = "Activate Business Membership",
                            onClick = onGoMembership,
                            tag = "referral_go_membership_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
