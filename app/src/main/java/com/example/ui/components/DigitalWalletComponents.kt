package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallMade
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddCard
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ReferralSettings
import com.example.model.ServiceTransaction
import com.example.model.VyronUser
import com.example.model.Wallet
import com.example.model.WalletDeposit
import com.example.model.WalletLedgerEntry
import com.example.model.WithdrawalRequest
import com.example.model.formatBdt
import com.example.model.formatDateShort
import com.example.ui.theme.LocalVyronGlass
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusBlue
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.VyronGold
import com.example.ui.theme.VyronMagenta
import com.example.ui.theme.VyronMagentaBright
import com.example.ui.theme.VyronMagentaDeep
import com.google.firebase.Timestamp

enum class WalletActionSheet {
    NONE,
    DEPOSIT,
    WITHDRAW
}

enum class WalletTxFilter(val label: String) {
    ALL("All"),
    DEPOSIT("Deposits"),
    WITHDRAWAL("Withdrawals"),
    ORDER("Orders"),
    LEDGER("Ledger")
}

data class UnifiedWalletTxItem(
    val id: String,
    val category: WalletTxFilter,
    val title: String,
    val subtitle: String,
    val amountPaisa: Long,
    val isPositive: Boolean,
    val status: String,
    val timestamp: Timestamp?,
    val method: String = ""
)

fun buildRecentWalletTransactions(
    deposits: List<WalletDeposit>,
    withdrawals: List<WithdrawalRequest>,
    transactions: List<ServiceTransaction>,
    ledger: List<WalletLedgerEntry>
): List<UnifiedWalletTxItem> {
    val items = mutableListOf<UnifiedWalletTxItem>()

    deposits.forEach { dep ->
        val noteBit = if (dep.adminNote.isNotBlank()) " • ${dep.adminNote}" else ""
        items.add(
            UnifiedWalletTxItem(
                id = "dep_${dep.id}",
                category = WalletTxFilter.DEPOSIT,
                title = "Deposit via ${dep.paymentMethod}",
                subtitle = "Ref: ${dep.transactionRef} • ${dep.payerAccount}$noteBit",
                amountPaisa = dep.amountPaisa,
                isPositive = true,
                status = dep.status,
                timestamp = dep.createdAt,
                method = dep.paymentMethod
            )
        )
    }

    withdrawals.forEach { wd ->
        val noteBit = if (wd.adminNote.isNotBlank()) " • ${wd.adminNote}" else ""
        items.add(
            UnifiedWalletTxItem(
                id = "wd_${wd.id}",
                category = WalletTxFilter.WITHDRAWAL,
                title = "Withdraw to ${wd.paymentMethod}",
                subtitle = "Acct: ${wd.accountNumber}$noteBit",
                amountPaisa = wd.amountPaisa,
                isPositive = false,
                status = wd.status,
                timestamp = wd.requestedAt,
                method = wd.paymentMethod
            )
        )
    }

    transactions.forEach { tx ->
        items.add(
            UnifiedWalletTxItem(
                id = "tx_${tx.id}",
                category = WalletTxFilter.ORDER,
                title = tx.itemTitle.ifBlank { tx.serviceCategory.replace('_', ' ') },
                subtitle = "${tx.serviceCategory.replace('_', ' ')} • ${tx.paymentMethod}",
                amountPaisa = tx.transactionAmountPaisa,
                isPositive = false,
                status = tx.transactionStatus,
                timestamp = tx.createdAt,
                method = tx.paymentMethod
            )
        )
    }

    ledger.filter { it.walletBucket == "COMMISSION" }.forEach { entry ->
        items.add(
            UnifiedWalletTxItem(
                id = "led_${entry.id}",
                category = WalletTxFilter.LEDGER,
                title = entry.entryType.replace('_', ' '),
                subtitle = entry.note.ifBlank { "Wallet ledger adjustment" },
                amountPaisa = kotlin.math.abs(entry.amountPaisa),
                isPositive = entry.amountPaisa >= 0L,
                status = if (entry.amountPaisa >= 0L) "CREDITED" else "DEBITED",
                timestamp = entry.createdAt
            )
        )
    }

    return items.sortedWith(
        compareByDescending<UnifiedWalletTxItem> { it.timestamp?.seconds ?: Long.MAX_VALUE }
            .thenByDescending { it.timestamp?.nanoseconds ?: Int.MAX_VALUE }
    )
}

@Composable
fun WalletHeroBalanceCard(
    wallet: Wallet,
    balanceHidden: Boolean,
    activeAction: WalletActionSheet,
    onToggleBalanceHidden: () -> Unit,
    onSelectDeposit: () -> Unit,
    onSelectWithdraw: () -> Unit
) {
    val shape = RoundedCornerShape(28.dp)
    val mask: (Long) -> String = { amount -> if (balanceHidden) "৳••••" else formatBdt(amount) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(18.dp, shape, ambientColor = VyronMagenta.copy(alpha = 0.35f), spotColor = VyronMagenta.copy(alpha = 0.35f))
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFFF64B98), VyronMagenta, VyronMagentaDeep)
                )
            )
            .border(1.2.dp, Color.White.copy(alpha = 0.45f), shape)
            .padding(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.22f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = "Digital Wallet",
                            tint = Color.White,
                            modifier = Modifier.padding(8.dp).size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Digital Wallet Balance",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.90f)
                        )
                        Text(
                            text = "Synced with Firebase",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                    }
                }
                IconButton(
                    onClick = onToggleBalanceHidden,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("wallet_balance_toggle")
                ) {
                    Icon(
                        imageVector = if (balanceHidden) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = if (balanceHidden) "Show wallet balance" else "Hide wallet balance",
                        tint = Color.White
                    )
                }
            }

            Text(
                text = mask(wallet.availableBalancePaisa),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                modifier = Modifier.testTag("wallet_hero_balance_value")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WalletMiniPill(
                    label = "Pending",
                    value = mask(wallet.pendingBalancePaisa),
                    modifier = Modifier.weight(1f)
                )
                WalletMiniPill(
                    label = "Cashback",
                    value = mask(wallet.cashbackBalancePaisa),
                    modifier = Modifier.weight(1f)
                )
                WalletMiniPill(
                    label = "Withdrawn",
                    value = mask(wallet.totalWithdrawnPaisa),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeroWalletActionButton(
                    text = "Deposit",
                    icon = Icons.Rounded.AddCard,
                    selected = activeAction == WalletActionSheet.DEPOSIT,
                    tag = "wallet_deposit_button",
                    modifier = Modifier.weight(1f),
                    onClick = onSelectDeposit
                )
                HeroWalletActionButton(
                    text = "Withdraw",
                    icon = Icons.Rounded.ArrowUpward,
                    selected = activeAction == WalletActionSheet.WITHDRAW,
                    tag = "wallet_withdraw_button",
                    modifier = Modifier.weight(1f),
                    onClick = onSelectWithdraw
                )
            }
        }
    }
}

@Composable
private fun WalletMiniPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.16f),
        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.28f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.78f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HeroWalletActionButton(
    text: String,
    icon: ImageVector,
    selected: Boolean,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg = if (selected) Color.White else Color.White.copy(alpha = 0.22f)
    val contentColor = if (selected) VyronMagentaDeep else Color.White
    Surface(
        modifier = modifier
            .testTag(tag)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun WalletDepositFormCard(
    visible: Boolean,
    user: VyronUser,
    isBusy: Boolean,
    onClose: () -> Unit,
    onSubmitDeposit: (amountPaisa: Long, method: String, transactionRef: String, payerAccount: String) -> Unit
) {
    val glass = LocalVyronGlass.current
    val depositMethods = remember { listOf("bKash", "Nagad", "Rocket", "Bank Transfer") }
    val presets = remember { listOf(500L, 1000L, 2000L, 5000L) }

    var selectedMethod by remember { mutableStateOf(depositMethods.first()) }
    var amountInput by remember { mutableStateOf("") }
    var payerAccount by remember(user.phone) { mutableStateOf(user.phone) }
    var txRef by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    AnimatedVisibility(
        visible = visible,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut()
    ) {
        LiquidGlassCard(elevated = true) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Deposit Funds to Wallet", style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
                    Text(
                        text = "Send via $selectedMethod & submit TrxID for Firebase verification",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary
                    )
                }
                IconButton(onClick = onClose, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close deposit form", tint = glass.textSecondary)
                }
            }

            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(depositMethods) { method ->
                    FilterChip(
                        selected = selectedMethod == method,
                        onClick = {
                            selectedMethod = method
                            validationError = null
                        },
                        label = { Text(method) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VyronMagenta.copy(alpha = 0.16f),
                            selectedLabelColor = VyronMagentaDeep
                        )
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(presets) { taka ->
                    FilterChip(
                        selected = amountInput.trim().toLongOrNull() == taka,
                        onClick = {
                            amountInput = taka.toString()
                            validationError = null
                        },
                        label = { Text("৳$taka") }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = amountInput,
                onValueChange = {
                    amountInput = it.filter { ch -> ch.isDigit() }
                    validationError = null
                },
                label = { Text("Deposit Amount (BDT ৳)") },
                placeholder = { Text("Minimum ৳10") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("wallet_deposit_amount_input")
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = payerAccount,
                onValueChange = {
                    payerAccount = it
                    validationError = null
                },
                label = { Text("Your $selectedMethod Account / Mobile") },
                placeholder = { Text("01XXXXXXXXX") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("wallet_deposit_account_input")
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = txRef,
                onValueChange = {
                    txRef = it
                    validationError = null
                },
                label = { Text("Transaction Reference / TrxID") },
                placeholder = { Text("e.g. BK9X42LM8P") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("wallet_deposit_ref_input")
            )

            validationError?.let { err ->
                Spacer(Modifier.height(6.dp))
                Text(err, style = MaterialTheme.typography.bodySmall, color = StatusCrimson)
            }

            Spacer(Modifier.height(14.dp))
            GlossyCapsuleButton(
                text = "Submit Deposit via Firebase",
                icon = Icons.Rounded.VerifiedUser,
                loading = isBusy,
                tag = "submit_deposit_button",
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val taka = amountInput.trim().toLongOrNull() ?: 0L
                    when {
                        taka < 10L -> validationError = "Enter a deposit amount of at least ৳10."
                        payerAccount.trim().length < 5 -> validationError = "Enter a valid sender account number (min 5 chars)."
                        txRef.trim().length < 4 -> validationError = "Enter your transaction reference / TrxID (min 4 chars)."
                        else -> {
                            validationError = null
                            onSubmitDeposit(taka * 100L, selectedMethod, txRef.trim(), payerAccount.trim())
                            amountInput = ""
                            txRef = ""
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun WalletWithdrawFormCard(
    visible: Boolean,
    user: VyronUser,
    wallet: Wallet,
    settings: ReferralSettings,
    isBusy: Boolean,
    onClose: () -> Unit,
    onNavigateMembership: () -> Unit = {},
    onSubmitWithdrawal: (amountPaisa: Long, method: String, accountNumber: String, holderName: String) -> Unit
) {
    val glass = LocalVyronGlass.current
    val methods = settings.enabledWithdrawalMethods.ifEmpty { listOf("bKash", "Nagad", "Rocket", "Bank Transfer") }
    var selectedMethod by remember(methods) { mutableStateOf(methods.first()) }
    var amountTakaInput by remember { mutableStateOf("") }
    var accountNumber by remember(user.phone) { mutableStateOf(user.phone) }
    var accountHolder by remember(user.name) { mutableStateOf(user.name) }
    var validationError by remember { mutableStateOf<String?>(null) }

    AnimatedVisibility(
        visible = visible,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut()
    ) {
        LiquidGlassCard(elevated = true) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Withdraw Funds", style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
                    Text(
                        text = "Min: ${formatBdt(settings.minimumWithdrawalPaisa)} • Available: ${formatBdt(wallet.availableBalancePaisa)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary
                    )
                }
                IconButton(onClick = onClose, modifier = Modifier.minimumInteractiveComponentSize()) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close withdrawal form", tint = glass.textSecondary)
                }
            }

            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(methods) { m ->
                    FilterChip(
                        selected = selectedMethod == m,
                        onClick = {
                            selectedMethod = m
                            validationError = null
                        },
                        label = { Text(m) }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = amountTakaInput,
                onValueChange = {
                    amountTakaInput = it.filter { ch -> ch.isDigit() }
                    validationError = null
                },
                label = { Text("Amount (BDT ৳)") },
                placeholder = { Text("e.g. 500") },
                trailingIcon = {
                    val maxTaka = wallet.availableBalancePaisa / 100L
                    if (maxTaka > 0L) {
                        TextButton(onClick = { amountTakaInput = maxTaka.toString() }) {
                            Text("Max", color = VyronMagenta, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("withdraw_amount_input")
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = accountNumber,
                onValueChange = {
                    accountNumber = it
                    validationError = null
                },
                label = { Text("$selectedMethod Account / Mobile Number") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("withdraw_account_input")
            )
            if (selectedMethod == "Bank Transfer") {
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = accountHolder,
                    onValueChange = { accountHolder = it },
                    label = { Text("Account Holder Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            validationError?.let { err ->
                Spacer(Modifier.height(6.dp))
                Text(err, style = MaterialTheme.typography.bodySmall, color = StatusCrimson)
            }

            Spacer(Modifier.height(14.dp))
            GlossyCapsuleButton(
                text = "Submit Withdrawal Request",
                loading = isBusy,
                enabled = user.isActiveBusinessMember,
                tag = "submit_withdrawal_button",
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val taka = amountTakaInput.trim().toLongOrNull() ?: 0L
                    val amountPaisa = taka * 100L
                    when {
                        amountPaisa < settings.minimumWithdrawalPaisa ->
                            validationError = "Minimum withdrawal is ${formatBdt(settings.minimumWithdrawalPaisa)}."
                        amountPaisa > wallet.availableBalancePaisa ->
                            validationError = "Insufficient wallet balance (${formatBdt(wallet.availableBalancePaisa)})."
                        accountNumber.trim().length < 5 ->
                            validationError = "Enter a valid payout account number."
                        else -> {
                            validationError = null
                            onSubmitWithdrawal(amountPaisa, selectedMethod, accountNumber.trim(), accountHolder.trim())
                            amountTakaInput = ""
                        }
                    }
                }
            )
            if (!user.isActiveBusinessMember) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Activate Business Membership to unlock withdrawals. Deposits are open to all members.",
                    style = MaterialTheme.typography.bodySmall,
                    color = StatusAmber
                )
                TextButton(
                    onClick = onNavigateMembership,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("wallet_unlock_membership_button")
                ) {
                    Text("Unlock Business Membership →", color = VyronMagenta, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun RecentWalletTransactionRow(item: UnifiedWalletTxItem) {
    val glass = LocalVyronGlass.current
    val (icon, tint) = when (item.category) {
        WalletTxFilter.DEPOSIT -> Icons.AutoMirrored.Rounded.CallReceived to StatusEmerald
        WalletTxFilter.WITHDRAWAL -> Icons.AutoMirrored.Rounded.CallMade to VyronMagenta
        WalletTxFilter.ORDER -> Icons.Rounded.ShoppingBag to StatusBlue
        WalletTxFilter.LEDGER, WalletTxFilter.ALL -> Icons.Rounded.ReceiptLong to if (item.isPositive) VyronGold else StatusCrimson
    }

    LiquidGlassCard(padding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = tint.copy(alpha = 0.14f),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = item.title,
                        tint = tint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = glass.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatDateShort(item.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.textSecondary.copy(alpha = 0.8f)
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = (if (item.isPositive) "+" else "-") + formatBdt(item.amountPaisa),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (item.isPositive) StatusEmerald else glass.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                StatusBadge(item.status)
            }
        }
    }
}
