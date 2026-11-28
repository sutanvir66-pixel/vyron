package com.example.ui.components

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.MiscellaneousServices
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CashbackRecord
import com.example.model.ReferralSettings
import com.example.model.ServiceTransaction
import com.example.model.VyronUser
import com.example.model.formatBdt
import com.example.model.formatBps
import com.example.model.formatDateShort
import com.example.ui.theme.LocalVyronGlass
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusBlue
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.VyronGold
import com.example.ui.theme.VyronGoldDeep
import com.example.ui.theme.VyronMagenta
import com.example.ui.theme.VyronMagentaBright
import com.example.ui.theme.VyronMagentaDeep
import com.google.firebase.Timestamp

@Immutable
data class CashbackHistoryItem(
    val id: String,
    val title: String,
    val serviceCategory: String,
    val categoryLabel: String,
    val transactionAmountPaisa: Long,
    val cashbackAmountPaisa: Long,
    val cashbackRateBps: Long,
    val cashbackStatus: String,
    val transactionStatus: String,
    val paymentMethod: String,
    val isEstimatedPending: Boolean,
    val timestamp: Timestamp?
)

fun buildCashbackHistoryItems(
    user: VyronUser?,
    settings: ReferralSettings,
    transactions: List<ServiceTransaction>,
    cashbacks: List<CashbackRecord>
): List<CashbackHistoryItem> {
    val cbByTxId = cashbacks
        .filter { it.transactionId.isNotBlank() }
        .associateBy { it.transactionId }
    val matchedCbIds = mutableSetOf<String>()

    val isMember = user?.isActiveBusinessMember == true
    val ratesMap = if (isMember) settings.memberCashbackRatesBps else settings.customerCashbackRatesBps

    val txItems = transactions.map { tx ->
        val matchedCb = cbByTxId[tx.id]
        if (matchedCb != null) {
            matchedCbIds.add(matchedCb.id)
            CashbackHistoryItem(
                id = "tx_${tx.id}",
                title = tx.itemTitle.ifBlank { formatCategoryLabel(tx.serviceCategory) },
                serviceCategory = tx.serviceCategory,
                categoryLabel = formatCategoryLabel(tx.serviceCategory),
                transactionAmountPaisa = tx.transactionAmountPaisa,
                cashbackAmountPaisa = matchedCb.cashbackAmountPaisa,
                cashbackRateBps = matchedCb.cashbackRateBps,
                cashbackStatus = matchedCb.status,
                transactionStatus = tx.transactionStatus,
                paymentMethod = tx.paymentMethod,
                isEstimatedPending = false,
                timestamp = tx.createdAt ?: matchedCb.createdAt
            )
        } else {
            val eligibleAmount = if (tx.subtotalPaisa > 0L) {
                tx.subtotalPaisa
            } else {
                (tx.transactionAmountPaisa - tx.shippingPaisa - tx.taxPaisa).coerceAtLeast(0L)
            }
            val rateBps = ratesMap[tx.serviceCategory] ?: 0L
            val estRaw = if (eligibleAmount >= settings.cashbackMinTxPaisa) {
                (eligibleAmount * rateBps) / 10_000L
            } else {
                0L
            }
            val estAmount = if (settings.cashbackMaxPerTxPaisa > 0L) {
                estRaw.coerceAtMost(settings.cashbackMaxPerTxPaisa)
            } else {
                estRaw
            }
            val isPendingWithEstimate = tx.transactionStatus == "PENDING" && estAmount > 0L
            val resolvedCbStatus = when {
                isPendingWithEstimate -> "PENDING"
                tx.transactionStatus == "PENDING" -> "PENDING"
                tx.transactionStatus == "COMPLETED" -> "NO_CASHBACK"
                else -> tx.transactionStatus
            }
            CashbackHistoryItem(
                id = "tx_${tx.id}",
                title = tx.itemTitle.ifBlank { formatCategoryLabel(tx.serviceCategory) },
                serviceCategory = tx.serviceCategory,
                categoryLabel = formatCategoryLabel(tx.serviceCategory),
                transactionAmountPaisa = tx.transactionAmountPaisa,
                cashbackAmountPaisa = if (isPendingWithEstimate) estAmount else 0L,
                cashbackRateBps = if (isPendingWithEstimate) rateBps else 0L,
                cashbackStatus = resolvedCbStatus,
                transactionStatus = tx.transactionStatus,
                paymentMethod = tx.paymentMethod,
                isEstimatedPending = isPendingWithEstimate,
                timestamp = tx.createdAt
            )
        }
    }

    val orphanCashbackItems = cashbacks
        .filter { it.id !in matchedCbIds }
        .map { cb ->
            CashbackHistoryItem(
                id = "cb_${cb.id}",
                title = "${formatCategoryLabel(cb.serviceCategory)} Reward",
                serviceCategory = cb.serviceCategory,
                categoryLabel = formatCategoryLabel(cb.serviceCategory),
                transactionAmountPaisa = cb.eligibleAmountPaisa,
                cashbackAmountPaisa = cb.cashbackAmountPaisa,
                cashbackRateBps = cb.cashbackRateBps,
                cashbackStatus = cb.status,
                transactionStatus = if (cb.status == "REVERSED") "REFUNDED" else "COMPLETED",
                paymentMethod = cb.userTier.replace('_', ' '),
                isEstimatedPending = false,
                timestamp = cb.createdAt
            )
        }

    return (txItems + orphanCashbackItems).sortedByDescending { item ->
        item.timestamp?.let { ts -> ts.seconds * 1_000_000_000L + ts.nanoseconds } ?: Long.MAX_VALUE
    }
}

@Composable
fun CompactDashboardCashbackHistoryStrip(
    isSignedIn: Boolean,
    isLoading: Boolean,
    errorMessage: String?,
    items: List<CashbackHistoryItem>,
    hideAmounts: Boolean,
    copy: VyronCopy,
    onOpenCashback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalVyronGlass.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("wallet_card_cashback_history")
    ) {
        HorizontalDivider(
            color = glass.glassBorder.copy(alpha = if (glass.isDark) 0.14f else 0.45f),
            thickness = 1.dp
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = VyronMagenta,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (copy.isBn) "ক্যাশব্যাক ইতিহাস" else "Cashback History",
                    style = MaterialTheme.typography.labelLarge,
                    color = glass.textPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isSignedIn && items.isNotEmpty()) {
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = StatusEmerald.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = "${items.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusEmerald,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .testTag("wallet_card_cashback_history_see_all")
                    .clickable(onClick = onOpenCashback)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (copy.isBn) "সব দেখুন" else "See All",
                    style = MaterialTheme.typography.labelSmall,
                    color = VyronMagenta,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = VyronMagenta,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
        Spacer(Modifier.height(6.dp))

        when {
            !isSignedIn -> {
                Text(
                    text = if (copy.isBn) {
                        "সাম্প্রতিক লেনদেন ও ক্যাশব্যাক দেখতে সাইন ইন করুন।"
                    } else {
                        "Sign in to view recent transactions and cashback history."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary
                )
            }
            isLoading && items.isEmpty() -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        color = VyronMagenta,
                        strokeWidth = 2.dp
                    )
                    Text(
                        text = if (copy.isBn) "ক্যাশব্যাক লোড হচ্ছে..." else "Syncing cashback history...",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary
                    )
                }
            }
            errorMessage != null && items.isEmpty() -> {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = StatusCrimson,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            items.isEmpty() -> {
                Text(
                    text = if (copy.isBn) {
                        "এখনো কোনো লেনদেন নেই। ক্যাশব্যাক পেতে প্রথম অর্ডার করুন!"
                    } else {
                        "No recent transactions yet. Place an order to start earning cashback."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary
                )
            }
            else -> {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items.take(2).forEach { entry ->
                        CompactCashbackRow(entry = entry, hideAmounts = hideAmounts)
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactCashbackRow(
    entry: CashbackHistoryItem,
    hideAmounts: Boolean
) {
    val glass = LocalVyronGlass.current
    val (cbText, cbColor) = formatCashbackAmountAndColor(entry, hideAmounts, glass.textSecondary)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (glass.isDark) Color.White.copy(alpha = 0.05f) else Color(0xFFFFF8FB),
        border = BorderStroke(1.dp, glass.glassBorder.copy(alpha = if (glass.isDark) 0.14f else 0.55f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(VyronMagenta.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIcon(entry.serviceCategory),
                        contentDescription = null,
                        tint = VyronMagenta,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${if (hideAmounts) "৳ •••" else formatBdt(entry.transactionAmountPaisa)} • ${formatDateShort(entry.timestamp)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = cbText,
                    style = MaterialTheme.typography.labelLarge,
                    color = cbColor,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
                Text(
                    text = when {
                        entry.cashbackStatus == "CREDITED" -> "Cashback"
                        entry.isEstimatedPending -> "Est. Pending"
                        entry.cashbackStatus == "REVERSED" -> "Reversed"
                        else -> entry.transactionStatus.lowercase().replaceFirstChar { it.uppercase() }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.textSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun DashboardCashbackHistoryCard(
    isSignedIn: Boolean,
    isLoading: Boolean,
    errorMessage: String?,
    items: List<CashbackHistoryItem>,
    totalCashbackPaisa: Long,
    copy: VyronCopy,
    onViewAll: () -> Unit,
    onSignInClick: () -> Unit,
    modifier: Modifier = Modifier,
    maxItems: Int = 5
) {
    val glass = LocalVyronGlass.current
    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("dashboard_cashback_history_section"),
        cornerRadius = 24.dp,
        elevated = true,
        padding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.linearGradient(listOf(StatusEmerald, Color(0xFF059669))))
                        .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalOffer,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (copy.isBn) "ক্যাশব্যাক ইতিহাস" else "Cashback History",
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("dashboard_cashback_history_title")
                    )
                    Text(
                        text = if (isSignedIn) {
                            if (copy.isBn) {
                                "মোট ক্যাশব্যাক: ${formatBdt(totalCashbackPaisa)} • ${items.size} টি লেনদেন"
                            } else {
                                "Credited: ${formatBdt(totalCashbackPaisa)} • ${items.size} transactions"
                            }
                        } else {
                            if (copy.isBn) "ফায়ারস্টোর লেনদেন সিঙ্ক" else "Recent transactions & cashback rewards"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (isSignedIn) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = VyronMagenta.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, VyronMagenta.copy(alpha = 0.28f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .testTag("cashback_history_see_all")
                        .clickable(onClick = onViewAll)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (copy.isBn) "ভল্ট" else "See All",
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

        Spacer(Modifier.height(12.dp))

        when {
            !isSignedIn -> {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (glass.isDark) Color.White.copy(alpha = 0.06f) else Color(0xFFFFF7FA),
                    border = BorderStroke(1.dp, VyronMagenta.copy(alpha = 0.22f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Sync Your Cashback History",
                                style = MaterialTheme.typography.titleSmall,
                                color = glass.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Sign in with Google to view live orders and earned cashback.",
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.textSecondary
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = VyronMagenta,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onSignInClick)
                        ) {
                            Text(
                                text = copy.signIn,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
            isLoading && items.isEmpty() -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = VyronMagenta,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Loading recent transactions & cashback...",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary
                    )
                }
            }
            errorMessage != null && items.isEmpty() -> {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = StatusCrimson.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, StatusCrimson.copy(alpha = 0.28f))
                ) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusCrimson,
                        modifier = Modifier.fillMaxWidth().padding(12.dp)
                    )
                }
            }
            items.isEmpty() -> {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (glass.isDark) Color.White.copy(alpha = 0.05f) else Color(0xFFFFF8FB),
                    border = BorderStroke(1.dp, glass.glassBorder.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = VyronMagenta,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "No transactions recorded yet. Complete an eligible service or shop order to see cashback rewards here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.textSecondary
                        )
                    }
                }
            }
            else -> {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items.take(maxItems).forEach { entry ->
                        CashbackHistoryTransactionRow(item = entry)
                    }
                }
            }
        }
    }
}

@Composable
fun CashbackHistoryTransactionRow(
    item: CashbackHistoryItem,
    modifier: Modifier = Modifier
) {
    val glass = LocalVyronGlass.current
    val (amountText, amountColor) = formatCashbackAmountAndColor(item, false, glass.textSecondary)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cashback_history_row_${item.id}"),
        shape = RoundedCornerShape(16.dp),
        color = if (glass.isDark) Color.White.copy(alpha = 0.06f) else Color(0xFFFFF8FB),
        border = BorderStroke(
            1.dp,
            when (item.cashbackStatus) {
                "CREDITED" -> StatusEmerald.copy(alpha = 0.24f)
                "REVERSED" -> StatusCrimson.copy(alpha = 0.24f)
                else -> glass.glassBorder.copy(alpha = if (glass.isDark) 0.16f else 0.55f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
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
                        .clip(RoundedCornerShape(11.dp))
                        .background(VyronMagenta.copy(alpha = 0.12f))
                        .border(1.dp, VyronMagenta.copy(alpha = 0.22f), RoundedCornerShape(11.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIcon(item.serviceCategory),
                        contentDescription = null,
                        tint = VyronMagenta,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${item.categoryLabel} • ${formatBdt(item.transactionAmountPaisa)} • ${formatDateShort(item.timestamp)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(3.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(item.transactionStatus)
                        if (item.cashbackRateBps > 0L) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = VyronGold.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "${formatBps(item.cashbackRateBps)} rate",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (glass.isDark) VyronGold else VyronGoldDeep,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.width(10.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = amountText,
                    style = MaterialTheme.typography.titleSmall,
                    color = amountColor,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = when {
                        item.cashbackStatus == "CREDITED" -> "Cashback Credited"
                        item.isEstimatedPending -> "Est. Cashback"
                        item.cashbackStatus == "PENDING" -> "Awaiting Confirm"
                        item.cashbackStatus == "REVERSED" -> "Cashback Reversed"
                        item.cashbackStatus == "NO_CASHBACK" -> "No Cashback"
                        else -> "No Cashback"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.textSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

private fun formatCashbackAmountAndColor(
    item: CashbackHistoryItem,
    hideAmounts: Boolean,
    mutedColor: Color
): Pair<String, Color> {
    if (hideAmounts) {
        val color = when {
            item.cashbackStatus == "CREDITED" -> StatusEmerald
            item.isEstimatedPending -> StatusAmber
            item.cashbackStatus == "REVERSED" -> StatusCrimson
            else -> mutedColor
        }
        return "৳ •••" to color
    }
    return when {
        item.cashbackStatus == "CREDITED" -> "+${formatBdt(item.cashbackAmountPaisa)}" to StatusEmerald
        item.cashbackStatus == "REVERSED" -> "-${formatBdt(item.cashbackAmountPaisa)}" to StatusCrimson
        item.isEstimatedPending -> "Est. +${formatBdt(item.cashbackAmountPaisa)}" to StatusAmber
        item.cashbackStatus == "PENDING" -> "Pending" to StatusBlue
        else -> "৳0" to mutedColor
    }
}

private fun formatCategoryLabel(raw: String): String =
    when (raw.uppercase()) {
        "MOBILE_RECHARGE" -> "Mobile Recharge"
        "INTERNET_PACK" -> "Internet Pack"
        "DIGITAL_SERVICE" -> "Digital Service"
        "ECOMMERCE" -> "Online Shop"
        "RESTAURANT" -> "Food & Dining"
        else -> raw.replace('_', ' ')
            .lowercase()
            .split(' ')
            .joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } }
            .ifBlank { "Service" }
    }

private fun categoryIcon(raw: String): ImageVector =
    when (raw.uppercase()) {
        "MOBILE_RECHARGE" -> Icons.Rounded.PhoneAndroid
        "INTERNET_PACK" -> Icons.Rounded.Wifi
        "ECOMMERCE" -> Icons.Rounded.ShoppingBag
        "RESTAURANT" -> Icons.Rounded.Restaurant
        else -> Icons.Rounded.MiscellaneousServices
    }
