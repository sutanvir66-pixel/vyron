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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.CashbackRecord
import com.example.model.ReferralSettings
import com.example.model.ServiceTransaction
import com.example.model.VyronUser
import com.example.model.Wallet
import com.example.model.WalletDeposit
import com.example.model.WalletLedgerEntry
import com.example.model.WithdrawalRequest
import com.example.model.formatBdt
import com.example.model.formatBps
import com.example.ui.components.CashbackHistoryTransactionRow
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.MetricGlassTile
import com.example.ui.components.RecentWalletTransactionRow
import com.example.ui.components.WalletActionSheet
import com.example.ui.components.WalletDepositFormCard
import com.example.ui.components.WalletHeroBalanceCard
import com.example.ui.components.WalletTxFilter
import com.example.ui.components.WalletWithdrawFormCard
import com.example.ui.components.buildCashbackHistoryItems
import com.example.ui.components.buildRecentWalletTransactions
import com.example.ui.theme.LocalVyronGlass
import com.example.ui.theme.StatusBlue
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.VyronGold
import com.example.ui.theme.VyronMagenta
import com.example.ui.theme.VyronMagentaDeep

@Composable
fun WalletAndCashbackScreen(
    user: VyronUser,
    wallet: Wallet,
    settings: ReferralSettings,
    ledger: List<WalletLedgerEntry>,
    withdrawals: List<WithdrawalRequest>,
    deposits: List<WalletDeposit> = emptyList(),
    cashbacks: List<CashbackRecord>,
    isBusy: Boolean,
    initialTab: Int = 0,
    transactions: List<ServiceTransaction> = emptyList(),
    isHistoryLoading: Boolean = false,
    historyError: String? = null,
    onBack: () -> Unit,
    onNavigateMembership: () -> Unit = {},
    onRequestDeposit: (amountPaisa: Long, method: String, transactionRef: String, payerAccount: String) -> Unit = { _, _, _, _ -> },
    onRequestWithdrawal: (amountPaisa: Long, method: String, accountNumber: String, holderName: String) -> Unit
) {
    BackHandler { onBack() }

    val glass = LocalVyronGlass.current
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var balanceHidden by remember { mutableStateOf(false) }
    var activeAction by remember { mutableStateOf(WalletActionSheet.NONE) }
    var selectedTxFilter by remember { mutableStateOf(WalletTxFilter.ALL) }

    val recentFeed = remember(deposits, withdrawals, transactions, ledger) {
        buildRecentWalletTransactions(
            deposits = deposits,
            withdrawals = withdrawals,
            transactions = transactions,
            ledger = ledger
        )
    }

    val filteredFeed = remember(recentFeed, selectedTxFilter) {
        if (selectedTxFilter == WalletTxFilter.ALL) recentFeed
        else recentFeed.filter { it.category == selectedTxFilter }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("digital_wallet_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("wallet_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = glass.textPrimary)
                }
                Column {
                    Text("Wallet Dashboard", style = MaterialTheme.typography.headlineSmall, color = glass.textPrimary)
                    Text(
                        text = "Balance, Firestore transaction history, deposit & withdraw",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary
                    )
                }
            }
        }

        item {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = VyronMagenta
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Wallet") },
                    modifier = Modifier.testTag("wallet_tab_digital")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Cashback Vault") },
                    modifier = Modifier.testTag("wallet_tab_cashback")
                )
            }
        }

        if (selectedTab == 0) {
            item {
                WalletHeroBalanceCard(
                    wallet = wallet,
                    balanceHidden = balanceHidden,
                    activeAction = activeAction,
                    onToggleBalanceHidden = { balanceHidden = !balanceHidden },
                    onSelectDeposit = {
                        activeAction = if (activeAction == WalletActionSheet.DEPOSIT) WalletActionSheet.NONE else WalletActionSheet.DEPOSIT
                    },
                    onSelectWithdraw = {
                        activeAction = if (activeAction == WalletActionSheet.WITHDRAW) WalletActionSheet.NONE else WalletActionSheet.WITHDRAW
                    }
                )
            }

            item {
                WalletDepositFormCard(
                    visible = activeAction == WalletActionSheet.DEPOSIT,
                    user = user,
                    isBusy = isBusy,
                    onClose = { activeAction = WalletActionSheet.NONE },
                    onSubmitDeposit = { amountPaisa, method, txRef, payerAccount ->
                        onRequestDeposit(amountPaisa, method, txRef, payerAccount)
                        activeAction = WalletActionSheet.NONE
                    }
                )
            }

            item {
                WalletWithdrawFormCard(
                    visible = activeAction == WalletActionSheet.WITHDRAW,
                    user = user,
                    wallet = wallet,
                    settings = settings,
                    isBusy = isBusy,
                    onClose = { activeAction = WalletActionSheet.NONE },
                    onNavigateMembership = onNavigateMembership,
                    onSubmitWithdrawal = { amountPaisa, method, account, holder ->
                        onRequestWithdrawal(amountPaisa, method, account, holder)
                        activeAction = WalletActionSheet.NONE
                    }
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricGlassTile(
                        label = "Reserved Payout",
                        value = if (balanceHidden) "৳••••" else formatBdt(wallet.reservedWithdrawalPaisa),
                        icon = Icons.Rounded.Lock,
                        tint = StatusBlue,
                        modifier = Modifier.weight(1f)
                    )
                    MetricGlassTile(
                        label = "Pending Deposits",
                        value = "${deposits.count { it.status == "PENDING_VERIFICATION" }}",
                        icon = Icons.Rounded.Paid,
                        tint = VyronMagenta,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().testTag("wallet_recent_transactions"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Transaction History", style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
                        Text(
                            text = "${filteredFeed.size} records",
                            style = MaterialTheme.typography.labelMedium,
                            color = glass.textSecondary
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(WalletTxFilter.entries) { filter ->
                            FilterChip(
                                selected = selectedTxFilter == filter,
                                onClick = { selectedTxFilter = filter },
                                label = { Text(filter.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VyronMagenta.copy(alpha = 0.16f),
                                    selectedLabelColor = VyronMagentaDeep
                                ),
                                modifier = Modifier.testTag("wallet_tx_filter_${filter.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            if (isHistoryLoading && filteredFeed.isEmpty()) {
                item {
                    LiquidGlassCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = VyronMagenta)
                            Text("Syncing transactions from Firestore...", color = glass.textSecondary)
                        }
                    }
                }
            } else if (historyError != null && filteredFeed.isEmpty()) {
                item {
                    LiquidGlassCard {
                        Text(historyError, color = StatusCrimson)
                    }
                }
            } else if (filteredFeed.isEmpty()) {
                item {
                    LiquidGlassCard {
                        Text(
                            text = "No wallet activity in ${selectedTxFilter.label.lowercase()} yet. Tap Deposit or complete an order to get started.",
                            color = glass.textSecondary
                        )
                    }
                }
            } else {
                items(filteredFeed, key = { it.id }) { item ->
                    RecentWalletTransactionRow(item = item)
                }
            }
        } else {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricGlassTile("Cashback Balance", formatBdt(wallet.cashbackBalancePaisa), Icons.Rounded.LocalOffer, VyronGold, Modifier.weight(1f))
                    MetricGlassTile("Lifetime Cashback", formatBdt(wallet.totalCashbackEarnedPaisa), Icons.Rounded.Paid, StatusEmerald, Modifier.weight(1f))
                }
            }
            item {
                LiquidGlassCard {
                    val tier = if (user.isActiveBusinessMember) "Business Member Tier" else "Customer Tier"
                    Text("Cashback Rules ($tier)", style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Min Order: ${formatBdt(settings.cashbackMinTxPaisa)} • Max/Order: ${formatBdt(settings.cashbackMaxPerTxPaisa)} • Expiry: ${settings.cashbackExpiryDays} days",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    val rates = if (user.isActiveBusinessMember) settings.memberCashbackRatesBps else settings.customerCashbackRatesBps
                    rates.forEach { (cat, bps) ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(cat.replace('_', ' '), style = MaterialTheme.typography.bodySmall)
                            Text(formatBps(bps), style = MaterialTheme.typography.labelMedium, color = VyronMagenta)
                        }
                    }
                }
            }
            item {
                Text("Cashback History", style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
            }
            val historyItems = buildCashbackHistoryItems(
                user = user,
                settings = settings,
                transactions = transactions,
                cashbacks = cashbacks
            )
            if (historyItems.isEmpty()) {
                item {
                    LiquidGlassCard { Text("No cashback rewards yet. Complete an eligible service order!", color = glass.textSecondary) }
                }
            } else {
                items(historyItems, key = { it.id }) { item ->
                    CashbackHistoryTransactionRow(item = item)
                }
            }
        }
    }
}
