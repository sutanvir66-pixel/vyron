package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.AuditLog
import com.example.model.BrandConfig
import com.example.model.CommissionRecord
import com.example.model.HeroBannerConfig
import com.example.model.MembershipPayment
import com.example.model.ReferralAttribution
import com.example.model.ReferralSettings
import com.example.model.ServiceCatalogItem
import com.example.model.ServiceTransaction
import com.example.model.SupportMessage
import com.example.model.VyronUser
import com.example.model.WalletDeposit
import com.example.model.WithdrawalRequest
import com.example.model.allVyronCatalogItems
import com.example.model.formatBdt
import com.example.model.formatBps
import com.example.model.formatDateShort
import com.example.ui.components.GlossyCapsuleButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.MetricGlassTile
import com.example.ui.components.StatusBadge
import com.example.ui.theme.LocalVyronGlass
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusBlue
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.StatusPurple
import com.example.ui.theme.VyronGold
import com.example.ui.theme.VyronMagenta

@Composable
fun AdminPanelScreen(
    currentUser: VyronUser,
    settings: ReferralSettings,
    users: List<VyronUser>,
    referrals: List<ReferralAttribution>,
    payments: List<MembershipPayment>,
    transactions: List<ServiceTransaction>,
    commissions: List<CommissionRecord>,
    withdrawals: List<WithdrawalRequest>,
    deposits: List<WalletDeposit> = emptyList(),
    auditLogs: List<AuditLog>,
    accessRules: Map<String, String>,
    brandConfig: BrandConfig,
    heroBanner: HeroBannerConfig,
    products: List<ServiceCatalogItem>,
    services: List<ServiceCatalogItem>,
    supportMessages: List<SupportMessage> = emptyList(),
    isBusy: Boolean,
    onBack: () -> Unit,
    onVerifyMembershipPayment: (paymentId: String, approve: Boolean, reason: String) -> Unit,
    onProcessTransaction: (txId: String, action: String, reason: String) -> Unit,
    onApproveCommission: (commId: String, reason: String) -> Unit,
    onRejectCommission: (commId: String, reason: String) -> Unit,
    onProcessWithdrawal: (wdId: String, status: String, note: String) -> Unit,
    onProcessDeposit: (depositId: String, approve: Boolean, note: String) -> Unit = { _, _, _ -> },
    onToggleUserFraudSuspend: (uid: String, suspend: Boolean, fraudFlagged: Boolean, reason: String) -> Unit,
    onAdjustWallet: (uid: String, deltaPaisa: Long, reason: String) -> Unit,
    onSaveSettings: (ReferralSettings) -> Unit,
    onSaveAccessRules: (Map<String, String>) -> Unit,
    onSaveBrandConfig: (BrandConfig) -> Unit,
    onSaveHeroBannerConfig: (HeroBannerConfig) -> Unit,
    onUpsertProduct: (ServiceCatalogItem) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onUpsertService: (ServiceCatalogItem, String) -> Unit,
    onDeleteService: (String) -> Unit,
    onReplySupport: (userId: String, userName: String, message: String) -> Unit = { _, _, _ -> }
) {
    BackHandler { onBack() }

    if (!currentUser.isAdminUser) {
        LiquidGlassCard(modifier = Modifier.padding(16.dp)) {
            Text("Unauthorized: Admin privileges required.", color = StatusCrimson)
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = LocalVyronGlass.current.textPrimary)
                }
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = VyronMagenta)
                        Spacer(Modifier.width(6.dp))
                        Text("VYRON Admin Console", style = MaterialTheme.typography.headlineSmall, color = LocalVyronGlass.current.textPrimary)
                    }
                    Text(
                        text = if (currentUser.isSuperAdminUser) "Super Admin Access • Full Rule & Ledger Control" else "Admin Access",
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalVyronGlass.current.textSecondary
                    )
                }
            }
        }

        item {
            val openTickets = remember(supportMessages) {
                supportMessages.groupBy { it.userId }.count { (_, msgs) ->
                    msgs.maxByOrNull { it.createdAt?.seconds ?: 0L }?.senderRole == "USER"
                }
            }
            val supportTabLabel = if (openTickets > 0) "Live Support ($openTickets)" else "Live Support"
            val tabs = listOf("Overview", "Verify & Engine", "Wallet & Payouts", "Users & Fraud", "Settings", "Media & CMS", supportTabLabel)
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = VyronMagenta,
                edgePadding = 0.dp
            ) {
                tabs.forEachIndexed { idx, title ->
                    Tab(selected = selectedTab == idx, onClick = { selectedTab = idx }, text = { Text(title) })
                }
            }
        }

        when (selectedTab) {
            // 0: Admin Overview & Analytics
            0 -> {
                val activeMembers = users.count { it.isActiveBusinessMember }
                val totalLiabilityPaisa = commissions.filter { it.status in listOf("PENDING", "APPROVED", "AVAILABLE") }.sumOf { it.commissionAmountPaisa }
                val totalPaidPaisa = withdrawals.filter { it.status == "PAID" }.sumOf { it.amountPaisa }
                val fraudCount = users.count { it.fraudFlagged || it.suspended } + commissions.count { it.status == "UNDER_REVIEW" }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            MetricGlassTile("Referral Registrations", "${referrals.size}", Icons.Rounded.Groups, VyronMagenta, Modifier.weight(1f))
                            MetricGlassTile("Active Members", "$activeMembers", Icons.Rounded.WorkspacePremium, VyronGold, Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            MetricGlassTile("Referral Txs", "${transactions.size}", Icons.AutoMirrored.Rounded.ReceiptLong, StatusBlue, Modifier.weight(1f))
                            MetricGlassTile("Comm. Liability", formatBdt(totalLiabilityPaisa), Icons.Rounded.AccountBalanceWallet, StatusAmber, Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            MetricGlassTile("Total Paid Out", formatBdt(totalPaidPaisa), Icons.Rounded.Paid, StatusEmerald, Modifier.weight(1f))
                            MetricGlassTile("Fraud / Review", "$fraudCount", Icons.Rounded.Warning, StatusCrimson, Modifier.weight(1f))
                        }
                    }
                }
                item {
                    Text("Recent Immutable Audit Logs", style = MaterialTheme.typography.titleMedium)
                }
                if (auditLogs.isEmpty()) {
                    item { LiquidGlassCard { Text("No audit events yet.", color = LocalVyronGlass.current.textSecondary) } }
                } else {
                    items(auditLogs.take(15)) { log ->
                        LiquidGlassCard(padding = PaddingValues(12.dp)) {
                            Text("${log.action} • ${log.targetType}/${log.targetId.take(8)}", style = MaterialTheme.typography.titleSmall)
                            Text("${log.reason} (${formatBdt(log.amountPaisa)})", style = MaterialTheme.typography.bodySmall, color = LocalVyronGlass.current.textSecondary)
                            Text("${log.actorEmail} • ${formatDateShort(log.createdAt)}", style = MaterialTheme.typography.labelSmall, color = LocalVyronGlass.current.textSecondary)
                        }
                    }
                }
            }

            // 1: Verifications & Commission Engine
            1 -> {
                item {
                    Text("Pending Membership Payments", style = MaterialTheme.typography.titleMedium)
                }
                val pendingPay = payments.filter { it.status == "PENDING_VERIFICATION" }
                if (pendingPay.isEmpty()) {
                    item { LiquidGlassCard { Text("No pending membership payments.", color = LocalVyronGlass.current.textSecondary) } }
                } else {
                    items(pendingPay) { pay ->
                        LiquidGlassCard(elevated = true) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pay.userName, style = MaterialTheme.typography.titleSmall)
                                    Text("${pay.paymentMethod} • Ref: ${pay.transactionRef} • Acct: ${pay.payerAccount}", style = MaterialTheme.typography.bodySmall, color = LocalVyronGlass.current.textSecondary)
                                    Text(formatBdt(pay.amountPaisa), style = MaterialTheme.typography.titleMedium, color = VyronMagenta, fontWeight = FontWeight.Bold)
                                }
                                StatusBadge(pay.status)
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onVerifyMembershipPayment(pay.id, true, "Verified by Admin") },
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = StatusEmerald),
                                    modifier = Modifier.weight(1f).testTag("admin_verify_membership_${pay.id}")
                                ) {
                                    Text("Verify & Activate")
                                }
                                OutlinedButton(
                                    onClick = { onVerifyMembershipPayment(pay.id, false, "Reference not matched") },
                                    enabled = !isBusy,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Reject", color = StatusCrimson)
                                }
                            }
                        }
                    }
                }

                item {
                    Text("Service Transactions (Commission & Cashback Engine)", style = MaterialTheme.typography.titleMedium)
                }
                if (transactions.isEmpty()) {
                    item { LiquidGlassCard { Text("No service transactions yet.", color = LocalVyronGlass.current.textSecondary) } }
                } else {
                    items(transactions.take(25)) { tx ->
                        LiquidGlassCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${tx.itemTitle} (${tx.customerName})", style = MaterialTheme.typography.titleSmall)
                                    Text("${tx.serviceCategory} • ${formatBdt(tx.transactionAmountPaisa)} • ${tx.paymentMethod}", style = MaterialTheme.typography.bodySmall, color = LocalVyronGlass.current.textSecondary)
                                }
                                StatusBadge(tx.transactionStatus)
                            }
                            Spacer(Modifier.height(8.dp))
                            if (tx.transactionStatus == "PENDING") {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onProcessTransaction(tx.id, "COMPLETE", "Payment verified") },
                                        enabled = !isBusy,
                                        colors = ButtonDefaults.buttonColors(containerColor = VyronMagenta),
                                        modifier = Modifier.weight(1f).testTag("admin_complete_tx_${tx.id}")
                                    ) { Text("Verify & Complete") }
                                    OutlinedButton(
                                        onClick = { onProcessTransaction(tx.id, "CANCEL", "Cancelled") },
                                        enabled = !isBusy,
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Cancel") }
                                }
                            } else if (tx.transactionStatus == "COMPLETED") {
                                OutlinedButton(
                                    onClick = { onProcessTransaction(tx.id, "REFUND", "Customer refund processed") },
                                    enabled = !isBusy,
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Process Refund & Reverse Commission", color = StatusCrimson) }
                            }
                        }
                    }
                }

                item {
                    Text("Pending / Under-Review Commissions", style = MaterialTheme.typography.titleMedium)
                }
                val reviewComms = commissions.filter { it.status == "PENDING" || it.status == "UNDER_REVIEW" }
                if (reviewComms.isEmpty()) {
                    item { LiquidGlassCard { Text("No pending commissions awaiting approval.", color = LocalVyronGlass.current.textSecondary) } }
                } else {
                    items(reviewComms) { comm ->
                        LiquidGlassCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${comm.referredName} -> Referrer ${comm.referrerUid.take(8)}", style = MaterialTheme.typography.titleSmall)
                                    Text("${formatBdt(comm.commissionAmountPaisa)} (${formatBps(comm.commissionRateBps)}) • ${comm.commissionType}", style = MaterialTheme.typography.bodySmall)
                                    if (comm.fraudReason.isNotBlank()) Text(comm.fraudReason, style = MaterialTheme.typography.bodySmall, color = StatusCrimson)
                                }
                                StatusBadge(comm.status)
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onApproveCommission(comm.id, "Verification window passed") },
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = StatusEmerald),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Approve to Wallet") }
                                OutlinedButton(
                                    onClick = { onRejectCommission(comm.id, "Failed verification") },
                                    enabled = !isBusy,
                                    modifier = Modifier.weight(1f)
                                ) { Text("Reject", color = StatusCrimson) }
                            }
                        }
                    }
                }
            }

            // 2: Wallet Deposits & Withdrawals Management
            2 -> {
                item {
                    Text("Wallet Deposits", style = MaterialTheme.typography.titleMedium)
                }
                if (deposits.isEmpty()) {
                    item { LiquidGlassCard { Text("No wallet deposit requests yet.", color = LocalVyronGlass.current.textSecondary) } }
                } else {
                    items(deposits, key = { "admin_dep_${it.id}" }) { dep ->
                        LiquidGlassCard(elevated = dep.status == "PENDING_VERIFICATION") {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${dep.userName} • ${dep.paymentMethod}", style = MaterialTheme.typography.titleSmall)
                                    Text("Acct: ${dep.payerAccount} • Ref: ${dep.transactionRef}", style = MaterialTheme.typography.bodySmall, color = LocalVyronGlass.current.textSecondary)
                                    Text(formatBdt(dep.amountPaisa), style = MaterialTheme.typography.titleMedium, color = StatusEmerald, fontWeight = FontWeight.Bold)
                                }
                                StatusBadge(dep.status)
                            }
                            if (dep.status == "PENDING_VERIFICATION") {
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onProcessDeposit(dep.id, true, "Verified & credited via ${dep.paymentMethod}") },
                                        enabled = !isBusy,
                                        colors = ButtonDefaults.buttonColors(containerColor = StatusEmerald),
                                        modifier = Modifier.weight(1f).testTag("admin_verify_deposit_${dep.id}")
                                    ) { Text("Verify & Credit", maxLines = 1) }
                                    OutlinedButton(
                                        onClick = { onProcessDeposit(dep.id, false, "Reference not matched") },
                                        enabled = !isBusy,
                                        modifier = Modifier.weight(1f).testTag("admin_reject_deposit_${dep.id}")
                                    ) { Text("Reject", color = StatusCrimson, maxLines = 1) }
                                }
                            }
                        }
                    }
                }

                item {
                    Text("Withdrawal Requests", style = MaterialTheme.typography.titleMedium)
                }
                if (withdrawals.isEmpty()) {
                    item { LiquidGlassCard { Text("No withdrawal requests yet.", color = LocalVyronGlass.current.textSecondary) } }
                } else {
                    items(withdrawals) { wd ->
                        LiquidGlassCard(elevated = wd.status == "PENDING") {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${wd.userName} • ${wd.paymentMethod}", style = MaterialTheme.typography.titleSmall)
                                    Text("Acct: ${wd.accountNumber} (${wd.accountHolderName})", style = MaterialTheme.typography.bodySmall, color = LocalVyronGlass.current.textSecondary)
                                    Text(formatBdt(wd.amountPaisa), style = MaterialTheme.typography.titleMedium, color = VyronMagenta, fontWeight = FontWeight.Bold)
                                }
                                StatusBadge(wd.status)
                            }
                            if (wd.status in listOf("PENDING", "PROCESSING", "APPROVED")) {
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (wd.status == "PENDING") {
                                        Button(
                                            onClick = { onProcessWithdrawal(wd.id, "APPROVED", "Reserved for payout") },
                                            enabled = !isBusy,
                                            colors = ButtonDefaults.buttonColors(containerColor = StatusBlue),
                                            modifier = Modifier.weight(1f)
                                        ) { Text("Approve", maxLines = 1) }
                                    }
                                    Button(
                                        onClick = { onProcessWithdrawal(wd.id, "PAID", "Disbursed via ${wd.paymentMethod}") },
                                        enabled = !isBusy,
                                        colors = ButtonDefaults.buttonColors(containerColor = StatusEmerald),
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Mark Paid", maxLines = 1) }
                                    OutlinedButton(
                                        onClick = { onProcessWithdrawal(wd.id, "REJECTED", "Rejected by Admin") },
                                        enabled = !isBusy,
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Reject", color = StatusCrimson, maxLines = 1) }
                                }
                            }
                        }
                    }
                }
            }

            // 3: Users, Referrals, Fraud & Wallet Adjustment
            3 -> {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search name, referral code, phone or email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                val filteredUsers = users.filter {
                    searchQuery.isBlank() ||
                        it.name.contains(searchQuery, ignoreCase = true) ||
                        it.referralCode.contains(searchQuery, ignoreCase = true) ||
                        it.phone.contains(searchQuery, ignoreCase = true) ||
                        it.email.contains(searchQuery, ignoreCase = true)
                }
                items(filteredUsers) { u ->
                    var adjustTaka by remember(u.uid) { mutableStateOf("") }
                    var adjustReason by remember(u.uid) { mutableStateOf("") }

                    LiquidGlassCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${u.name} (${u.role})", style = MaterialTheme.typography.titleSmall)
                                Text("${u.email} • ${u.phone}", style = MaterialTheme.typography.bodySmall, color = LocalVyronGlass.current.textSecondary)
                                Text(
                                    text = "Code: ${u.referralCode.ifBlank { "None" }} • RefBy: ${u.referredByCode.ifBlank { "Direct" }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VyronMagenta
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                StatusBadge(u.membershipStatus)
                                if (u.fraudFlagged || u.suspended) {
                                    Spacer(Modifier.height(4.dp))
                                    StatusBadge(if (u.suspended) "SUSPENDED" else "UNDER_REVIEW")
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    onToggleUserFraudSuspend(u.uid, !u.suspended, !u.suspended, "Admin fraud review toggle")
                                },
                                enabled = !isBusy,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (u.suspended) "Unsuspend" else "Suspend Fraud", color = if (u.suspended) StatusEmerald else StatusCrimson)
                            }
                        }
                        if (currentUser.isSuperAdminUser) {
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = adjustTaka,
                                    onValueChange = { adjustTaka = it },
                                    label = { Text("+/- ৳") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(0.9f)
                                )
                                OutlinedTextField(
                                    value = adjustReason,
                                    onValueChange = { adjustReason = it },
                                    label = { Text("Audit Reason") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1.4f)
                                )
                                Button(
                                    onClick = {
                                        val deltaTaka = adjustTaka.trim().toLongOrNull() ?: 0L
                                        if (deltaTaka != 0L) {
                                            onAdjustWallet(u.uid, deltaTaka * 100L, adjustReason)
                                            adjustTaka = ""
                                            adjustReason = ""
                                        }
                                    },
                                    enabled = !isBusy
                                ) { Text("Apply") }
                            }
                        }
                    }
                }
            }

            // 4: Super Admin Settings
            4 -> {
                item {
                    if (!currentUser.isSuperAdminUser) {
                        LiquidGlassCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Security, contentDescription = null, tint = StatusCrimson)
                                Spacer(Modifier.width(8.dp))
                                Text("Only Super Admin can modify platform-wide commission, cashback, and membership rates.", color = StatusCrimson)
                            }
                        }
                    } else {
                        SuperAdminSettingsCard(
                            settings = settings,
                            isBusy = isBusy,
                            onSave = onSaveSettings
                        )
                    }
                }
                if (currentUser.isSuperAdminUser) {
                    item {
                        ServiceAccessSettingsCard(
                            catalog = (products + services).ifEmpty { allVyronCatalogItems() },
                            accessRules = accessRules,
                            isBusy = isBusy,
                            onSaveAccessRules = onSaveAccessRules
                        )
                    }
                }
            }

            // 5: Media, Logo, Banner & Dynamic Catalog CMS
            5 -> {
                item {
                    AdminMediaAndCmsColumn(
                        brandConfig = brandConfig,
                        heroBanner = heroBanner,
                        products = products,
                        services = services,
                        accessRules = accessRules,
                        isBusy = isBusy,
                        onSaveBrandConfig = onSaveBrandConfig,
                        onSaveHeroBannerConfig = onSaveHeroBannerConfig,
                        onUpsertProduct = onUpsertProduct,
                        onDeleteProduct = onDeleteProduct,
                        onUpsertService = onUpsertService,
                        onDeleteService = onDeleteService
                    )
                }
            }

            // 6: Real-Time Live Support Agent Desk
            6 -> {
                item {
                    AdminSupportDeskSection(
                        supportMessages = supportMessages,
                        isBusy = isBusy,
                        onSendReply = onReplySupport
                    )
                }
            }
        }
    }
}

@Composable
private fun ServiceAccessSettingsCard(
    catalog: List<ServiceCatalogItem>,
    accessRules: Map<String, String>,
    isBusy: Boolean,
    onSaveAccessRules: (Map<String, String>) -> Unit
) {
    var editableRules by remember(accessRules) { mutableStateOf(accessRules) }

    LiquidGlassCard(elevated = true) {
        Text("Service & Product Access Settings", style = MaterialTheme.typography.titleLarge, color = LocalVyronGlass.current.textPrimary)
        Text(
            text = "Toggle each item between Public Service (usable without login) and Account Required (sign-in prompted when used/ordered).",
            style = MaterialTheme.typography.bodySmall,
            color = LocalVyronGlass.current.textSecondary
        )
        Spacer(Modifier.height(10.dp))
        catalog.forEach { item ->
            val isPublic = editableRules[item.id] == "PUBLIC"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.title, style = MaterialTheme.typography.titleSmall, color = LocalVyronGlass.current.textPrimary)
                    Text(
                        text = if (isPublic) "Public Service (No login to use)" else "Account Required (Login when used)",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isPublic) StatusEmerald else StatusAmber
                    )
                }
                Switch(
                    checked = isPublic,
                    onCheckedChange = { checked ->
                        editableRules = editableRules.toMutableMap().apply {
                            this[item.id] = if (checked) "PUBLIC" else "ACCOUNT_REQUIRED"
                        }
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = StatusEmerald)
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        GlossyCapsuleButton(
            text = "Save Service Access Rules",
            loading = isBusy,
            tag = "save_service_access_button",
            modifier = Modifier.fillMaxWidth(),
            onClick = { onSaveAccessRules(editableRules) }
        )
    }
}

@Composable
private fun SuperAdminSettingsCard(
    settings: ReferralSettings,
    isBusy: Boolean,
    onSave: (ReferralSettings) -> Unit
) {
    var referralEnabled by remember(settings) { mutableStateOf(settings.referralEnabled) }
    var customerEnabled by remember(settings) { mutableStateOf(settings.customerReferralEnabled) }
    var memberEnabled by remember(settings) { mutableStateOf(settings.businessReferralEnabled) }
    var priceTaka by remember(settings) { mutableStateOf((settings.membershipPricePaisa / 100L).toString()) }
    var baseUrl by remember(settings) { mutableStateOf(settings.referralBaseUrl) }
    var membershipBps by remember(settings) { mutableStateOf((settings.membershipCommissionBps / 100.0).toString()) }
    var minWithdrawTaka by remember(settings) { mutableStateOf((settings.minimumWithdrawalPaisa / 100L).toString()) }
    var approvalHours by remember(settings) { mutableStateOf(settings.commissionApprovalHours.toString()) }
    var rechargeCommPct by remember(settings) { mutableStateOf(((settings.serviceCommissionRatesBps["MOBILE_RECHARGE"] ?: 200L) / 100.0).toString()) }
    var ecommerceCommPct by remember(settings) { mutableStateOf(((settings.serviceCommissionRatesBps["ECOMMERCE"] ?: 400L) / 100.0).toString()) }
    var digitalCommPct by remember(settings) { mutableStateOf(((settings.serviceCommissionRatesBps["DIGITAL_SERVICE"] ?: 500L) / 100.0).toString()) }
    var customerCbPct by remember(settings) { mutableStateOf(((settings.customerCashbackRatesBps["ECOMMERCE"] ?: 150L) / 100.0).toString()) }
    var memberCbPct by remember(settings) { mutableStateOf(((settings.memberCashbackRatesBps["ECOMMERCE"] ?: 350L) / 100.0).toString()) }
    var maxDailyTx by remember(settings) { mutableStateOf(settings.fraudMaxDailyTxPerPair.toString()) }

    LiquidGlassCard(elevated = true) {
        Text("Super Admin Configuration", style = MaterialTheme.typography.titleLarge, color = LocalVyronGlass.current.textPrimary)
        Spacer(Modifier.height(10.dp))

        SettingToggleRow("Referral System Enabled", referralEnabled) { referralEnabled = it }
        SettingToggleRow("Customer Referrals Enabled", customerEnabled) { customerEnabled = it }
        SettingToggleRow("Business Member Referrals Enabled", memberEnabled) { memberEnabled = it }

        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = priceTaka, onValueChange = { priceTaka = it }, label = { Text("Lifetime Membership Price (BDT ৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(6.dp))
        Text("Membership Duration: Lifetime (Permanent • Never Expires)", style = MaterialTheme.typography.bodySmall, color = StatusEmerald)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = baseUrl, onValueChange = { baseUrl = it }, label = { Text("Configured Referral Base URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = membershipBps, onValueChange = { membershipBps = it }, label = { Text("Membership Referral Commission (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = rechargeCommPct, onValueChange = { rechargeCommPct = it }, label = { Text("Mobile Recharge Commission (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = ecommerceCommPct, onValueChange = { ecommerceCommPct = it }, label = { Text("E-Commerce Commission (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = digitalCommPct, onValueChange = { digitalCommPct = it }, label = { Text("Digital Service Commission (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = customerCbPct, onValueChange = { customerCbPct = it }, label = { Text("Customer Cashback (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = memberCbPct, onValueChange = { memberCbPct = it }, label = { Text("Business Member Cashback (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = minWithdrawTaka, onValueChange = { minWithdrawTaka = it }, label = { Text("Minimum Withdrawal (BDT ৳)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = approvalHours, onValueChange = { approvalHours = it }, label = { Text("Commission Approval Window (Hours)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = maxDailyTx, onValueChange = { maxDailyTx = it }, label = { Text("Fraud Velocity Threshold (Daily Tx / Pair)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())

        Spacer(Modifier.height(16.dp))
        GlossyCapsuleButton(
            text = "Save Super Admin Settings",
            loading = isBusy,
            tag = "save_super_admin_settings_button",
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                fun pctToBps(s: String, fallback: Long): Long =
                    ((s.trim().toDoubleOrNull() ?: (fallback / 100.0)) * 100.0).toLong().coerceIn(0L, 10000L)

                val newSvcComm = settings.serviceCommissionRatesBps.toMutableMap().apply {
                    this["MOBILE_RECHARGE"] = pctToBps(rechargeCommPct, 200L)
                    this["ECOMMERCE"] = pctToBps(ecommerceCommPct, 400L)
                    this["DIGITAL_SERVICE"] = pctToBps(digitalCommPct, 500L)
                }
                val custCbBps = pctToBps(customerCbPct, 150L)
                val memCbBps = pctToBps(memberCbPct, 350L)
                val newCustCb = settings.customerCashbackRatesBps.mapValues { custCbBps }
                val newMemCb = settings.memberCashbackRatesBps.mapValues { memCbBps }

                onSave(
                    settings.copy(
                        referralEnabled = referralEnabled,
                        customerReferralEnabled = customerEnabled,
                        businessReferralEnabled = memberEnabled,
                        membershipPricePaisa = (priceTaka.toLongOrNull() ?: 499L) * 100L,
                        membershipDurationDays = 0L,
                        referralBaseUrl = baseUrl.ifBlank { "https://vyron.app/register" },
                        membershipCommissionBps = pctToBps(membershipBps, 1500L),
                        serviceCommissionRatesBps = newSvcComm,
                        customerCashbackRatesBps = newCustCb,
                        memberCashbackRatesBps = newMemCb,
                        minimumWithdrawalPaisa = (minWithdrawTaka.toLongOrNull() ?: 200L) * 100L,
                        commissionApprovalHours = (approvalHours.toLongOrNull() ?: 24L).coerceAtLeast(0L),
                        fraudMaxDailyTxPerPair = (maxDailyTx.toLongOrNull() ?: 5L).coerceAtLeast(1L)
                    )
                )
            }
        )
    }
}

@Composable
private fun SettingToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChange, colors = SwitchDefaults.colors(checkedTrackColor = VyronMagenta))
    }
}
