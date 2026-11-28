package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CashbackRecord
import com.example.model.CommissionRecord
import com.example.model.ReferralAttribution
import com.example.model.Wallet
import com.example.model.formatBdt
import com.example.ui.theme.LocalVyronGlass
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusBlue
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.VyronGold
import com.example.ui.theme.VyronMagenta
import com.example.ui.theme.VyronMagentaBright
import com.example.ui.theme.VyronMagentaDeep
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class AnalyticsGranularity(val label: String) {
    MONTHLY("Monthly"),
    WEEKLY("Weekly")
}

enum class AnalyticsChartMode(val label: String) {
    PERIOD("Period"),
    CUMULATIVE("Growth")
}

data class CommissionTimeBucket(
    val shortLabel: String,
    val fullLabel: String,
    val periodPaisa: Long,
    val cumulativePaisa: Long,
    val recordCount: Int
)

fun buildCommissionGrowthBuckets(
    commissions: List<CommissionRecord>,
    granularity: AnalyticsGranularity,
    nowMillis: Long = System.currentTimeMillis()
): List<CommissionTimeBucket> {
    val eligible = commissions.filter { it.status !in listOf("REJECTED", "REVERSED") }
    val bucketCount = 6
    val starts = LongArray(bucketCount)
    val ends = LongArray(bucketCount)
    val shortLabels = Array(bucketCount) { "" }
    val fullLabels = Array(bucketCount) { "" }

    val shortMonthFmt = SimpleDateFormat("MMM", Locale.US)
    val fullMonthFmt = SimpleDateFormat("MMM yyyy", Locale.US)
    val shortWeekFmt = SimpleDateFormat("d MMM", Locale.US)

    val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }

    if (granularity == AnalyticsGranularity.MONTHLY) {
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        cal.add(Calendar.MONTH, -(bucketCount - 1))

        for (i in 0 until bucketCount) {
            val start = cal.timeInMillis
            val date = Date(start)
            shortLabels[i] = shortMonthFmt.format(date)
            fullLabels[i] = fullMonthFmt.format(date)
            cal.add(Calendar.MONTH, 1)
            starts[i] = start
            ends[i] = cal.timeInMillis
        }
    } else {
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        cal.add(Calendar.DAY_OF_YEAR, -((bucketCount - 1) * 7 + 6))

        for (i in 0 until bucketCount) {
            val start = cal.timeInMillis
            val startDate = Date(start)
            cal.add(Calendar.DAY_OF_YEAR, 7)
            val end = cal.timeInMillis
            starts[i] = start
            ends[i] = end
            shortLabels[i] = "W${i + 1}"
            fullLabels[i] = "Wk of ${shortWeekFmt.format(startDate)}"
        }
    }

    val periodTotals = LongArray(bucketCount)
    val counts = IntArray(bucketCount)
    var priorPaisa = 0L

    eligible.forEach { rec ->
        val tsMillis = rec.createdAt?.toDate()?.time ?: nowMillis
        if (tsMillis < starts[0]) {
            priorPaisa += rec.commissionAmountPaisa
        } else {
            val idx = (0 until bucketCount).firstOrNull { tsMillis >= starts[it] && tsMillis < ends[it] }
                ?: (bucketCount - 1)
            periodTotals[idx] += rec.commissionAmountPaisa
            counts[idx] += 1
        }
    }

    var running = priorPaisa
    return List(bucketCount) { i ->
        running += periodTotals[i]
        CommissionTimeBucket(
            shortLabel = shortLabels[i],
            fullLabel = fullLabels[i],
            periodPaisa = periodTotals[i],
            cumulativePaisa = running,
            recordCount = counts[i]
        )
    }
}

@Composable
fun CommissionAnalyticsView(
    referrals: List<ReferralAttribution>,
    wallet: Wallet,
    commissions: List<CommissionRecord>,
    cashbacks: List<CashbackRecord>,
    activeReferralsCount: Int
) {
    val glass = LocalVyronGlass.current
    var granularity by remember { mutableStateOf(AnalyticsGranularity.MONTHLY) }
    var chartMode by remember { mutableStateOf(AnalyticsChartMode.PERIOD) }
    var selectedBarIndex by remember(granularity) { mutableIntStateOf(5) }

    val buckets = remember(commissions, granularity) {
        buildCommissionGrowthBuckets(commissions, granularity)
    }

    val pendingComm = commissions.filter { it.status == "PENDING" }.sumOf { it.commissionAmountPaisa }
    val approvedComm = commissions.filter { it.status == "APPROVED" }.sumOf { it.commissionAmountPaisa }
    val availableComm = wallet.availableBalancePaisa
    val paidComm = wallet.totalWithdrawnPaisa
    val rejectedComm = commissions.filter { it.status == "REJECTED" || it.status == "REVERSED" }.sumOf { it.commissionAmountPaisa }
    val activeEarnedComm = commissions
        .filter { it.status !in listOf("REJECTED", "REVERSED") }
        .sumOf { it.commissionAmountPaisa }
    val totalEarnedDisplay = maxOf(activeEarnedComm, wallet.totalEarnedPaisa)

    val membershipBonusPaisa = commissions
        .filter { it.status !in listOf("REJECTED", "REVERSED") && it.commissionType == "BUSINESS_MEMBERSHIP" }
        .sumOf { it.commissionAmountPaisa }
    val serviceOrderCommPaisa = commissions
        .filter { it.status !in listOf("REJECTED", "REVERSED") && it.commissionType != "BUSINESS_MEMBERSHIP" }
        .sumOf { it.commissionAmountPaisa }

    val currentBucketVal = buckets.lastOrNull()?.periodPaisa ?: 0L
    val prevBucketVal = buckets.getOrNull(buckets.size - 2)?.periodPaisa ?: 0L
    val growthLabel = when {
        totalEarnedDisplay == 0L -> "Ready to Earn"
        prevBucketVal == 0L && currentBucketVal > 0L -> "+100% this ${if (granularity == AnalyticsGranularity.MONTHLY) "month" else "week"}"
        prevBucketVal > 0L -> {
            val pct = ((currentBucketVal - prevBucketVal) * 100L) / prevBucketVal
            val prefix = if (pct >= 0) "+" else ""
            "$prefix$pct% vs prior ${if (granularity == AnalyticsGranularity.MONTHLY) "month" else "week"}"
        }
        else -> "Steady growth"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("commission_analytics_view"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Earnings Summary Card
        LiquidGlassCard(elevated = true, padding = PaddingValues(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Analytics, contentDescription = null, tint = VyronMagenta, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Commission Analytics",
                            style = MaterialTheme.typography.titleMedium,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = formatBdt(totalEarnedDisplay),
                        style = MaterialTheme.typography.displaySmall,
                        color = VyronMagenta,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.testTag("commission_analytics_total")
                    )
                    Text(
                        text = "Total referral commissions from Firestore",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = StatusEmerald.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, StatusEmerald.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.TrendingUp, contentDescription = null, tint = StatusEmerald, modifier = Modifier.size(15.dp))
                        Text(
                            text = growthLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusEmerald,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricGlassTile(
                    label = "Available Payout",
                    value = formatBdt(availableComm),
                    icon = Icons.Rounded.AccountBalanceWallet,
                    tint = StatusEmerald,
                    modifier = Modifier.weight(1f)
                )
                MetricGlassTile(
                    label = "Pending Review",
                    value = formatBdt(pendingComm + approvedComm),
                    icon = Icons.Rounded.HourglassTop,
                    tint = StatusAmber,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricGlassTile(
                    label = "Paid Out",
                    value = formatBdt(paidComm),
                    icon = Icons.Rounded.Paid,
                    tint = StatusBlue,
                    modifier = Modifier.weight(1f)
                )
                val avgPerRef = if (referrals.isEmpty()) 0L else totalEarnedDisplay / referrals.size
                MetricGlassTile(
                    label = "Avg / Referral",
                    value = formatBdt(avgPerRef),
                    icon = Icons.AutoMirrored.Rounded.TrendingUp,
                    tint = VyronGold,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Bar Chart Card: Earnings Growth Over Time
        LiquidGlassCard(
            elevated = true,
            padding = PaddingValues(18.dp),
            modifier = Modifier.testTag("commission_growth_chart_card")
        ) {
            Text(
                text = "Earnings Growth Over Time",
                style = MaterialTheme.typography.titleMedium,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Tap any bar to inspect earnings for that period",
                style = MaterialTheme.typography.bodySmall,
                color = glass.textSecondary
            )

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AnalyticsGranularity.entries.forEach { g ->
                        FilterChip(
                            selected = granularity == g,
                            onClick = { granularity = g },
                            label = { Text(g.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VyronMagenta.copy(alpha = 0.16f),
                                selectedLabelColor = VyronMagentaDeep
                            ),
                            modifier = Modifier.testTag("analytics_granularity_${g.name.lowercase()}")
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AnalyticsChartMode.entries.forEach { mode ->
                        FilterChip(
                            selected = chartMode == mode,
                            onClick = { chartMode = mode },
                            label = { Text(mode.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = StatusEmerald.copy(alpha = 0.16f),
                                selectedLabelColor = StatusEmerald
                            ),
                            modifier = Modifier.testTag("analytics_mode_${mode.name.lowercase()}")
                        )
                    }
                }
            }

            // Selected Bar Tooltip Banner
            val focusedBucket = buckets.getOrNull(selectedBarIndex) ?: buckets.last()
            val focusedAmount = if (chartMode == AnalyticsChartMode.PERIOD) focusedBucket.periodPaisa else focusedBucket.cumulativePaisa
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = VyronMagenta.copy(alpha = 0.09f),
                border = BorderStroke(1.dp, VyronMagenta.copy(alpha = 0.22f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .testTag("analytics_selected_bar_tooltip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = focusedBucket.fullLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${focusedBucket.recordCount} commission${if (focusedBucket.recordCount == 1) "" else "s"} • Cumulative: ${formatBdt(focusedBucket.cumulativePaisa)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = glass.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = formatBdt(focusedAmount),
                        style = MaterialTheme.typography.titleMedium,
                        color = VyronMagenta,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // Bar Chart Visualization
            val valuesPaisa = remember(buckets, chartMode) {
                buckets.map { if (chartMode == AnalyticsChartMode.PERIOD) it.periodPaisa else it.cumulativePaisa }
            }
            val maxPaisa = (valuesPaisa.maxOrNull() ?: 0L).coerceAtLeast(10_000L) // minimum ৳100 Y-scale when empty

            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                // Y-Axis Scale Labels
                Column(
                    modifier = Modifier
                        .width(54.dp)
                        .fillMaxHeight()
                        .padding(bottom = 26.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatBdt(maxPaisa),
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = formatBdt(maxPaisa / 2L),
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "৳0",
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.textSecondary
                    )
                }

                // Plot Area + Interactive X-Axis Columns
                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        val animatedFractions = valuesPaisa.mapIndexed { idx, v ->
                            val target = (v.toFloat() / maxPaisa.toFloat()).coerceIn(0f, 1f)
                            val anim by animateFloatAsState(
                                targetValue = target,
                                animationSpec = tween(durationMillis = 480),
                                label = "commission_bar_$idx"
                            )
                            anim
                        }

                        val gridColor = glass.textSecondary.copy(alpha = 0.22f)
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight()
                                .testTag("commission_bar_chart_canvas")
                        ) {
                            val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                            listOf(0f, 0.5f, 1f).forEach { ratio ->
                                val y = size.height * ratio
                                drawLine(
                                    color = gridColor,
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = 1.5f,
                                    pathEffect = if (ratio < 1f) dash else null
                                )
                            }

                            val slotWidth = size.width / buckets.size.toFloat()
                            val barWidth = (slotWidth * 0.54f).coerceAtLeast(14f)
                            animatedFractions.forEachIndexed { idx, frac ->
                                val rawHeight = frac * (size.height - 8f)
                                val barHeight = if (valuesPaisa[idx] > 0L) rawHeight.coerceAtLeast(10f) else 4f
                                val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                                val top = size.height - barHeight
                                val isSelected = idx == selectedBarIndex
                                val brush = if (valuesPaisa[idx] == 0L) {
                                    Brush.verticalGradient(listOf(gridColor, gridColor))
                                } else if (isSelected) {
                                    Brush.verticalGradient(listOf(VyronMagentaBright, VyronMagenta, VyronMagentaDeep))
                                } else {
                                    Brush.verticalGradient(
                                        listOf(
                                            VyronMagentaBright.copy(alpha = 0.72f),
                                            VyronMagenta.copy(alpha = 0.55f)
                                        )
                                    )
                                }
                                drawRoundRect(
                                    brush = brush,
                                    topLeft = Offset(left, top),
                                    size = Size(barWidth, barHeight),
                                    cornerRadius = CornerRadius(14f, 14f)
                                )
                            }
                        }

                        // Touch overlay columns (48dp+ accessible height)
                        Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                            buckets.forEachIndexed { idx, bucket ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .minimumInteractiveComponentSize()
                                        .testTag("commission_bar_slot_$idx")
                                        .clickable { selectedBarIndex = idx }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        buckets.forEachIndexed { idx, bucket ->
                            val isSelected = idx == selectedBarIndex
                            Text(
                                text = bucket.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) VyronMagenta else glass.textSecondary,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            if (totalEarnedDisplay == 0L) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Earn your first referral commission to watch your growth bars climb over time.",
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary
                )
            }
        }

        // Source Breakdown & Funnel Metrics Card
        LiquidGlassCard(padding = PaddingValues(18.dp)) {
            Text(
                text = "Earnings Breakdown & Funnel",
                style = MaterialTheme.typography.titleMedium,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))

            val totalSources = (membershipBonusPaisa + serviceOrderCommPaisa).coerceAtLeast(1L)
            SourceProgressRow(
                label = "Business Membership Bonuses",
                amountPaisa = membershipBonusPaisa,
                fraction = membershipBonusPaisa.toFloat() / totalSources.toFloat(),
                color = VyronGold
            )
            Spacer(Modifier.height(10.dp))
            SourceProgressRow(
                label = "Service & Shop Commissions",
                amountPaisa = serviceOrderCommPaisa,
                fraction = serviceOrderCommPaisa.toFloat() / totalSources.toFloat(),
                color = VyronMagenta
            )

            Spacer(Modifier.height(14.dp))
            val totalRegs = referrals.size
            val conversionPct = if (totalRegs == 0) 0 else (activeReferralsCount * 100) / totalRegs
            val eligibleVolume = referrals.sumOf { it.totalEligibleAmountPaisa }
            val cashbackGenerated = cashbacks.filter { it.status == "CREDITED" }.sumOf { it.cashbackAmountPaisa }

            SummaryLineRow("Conversion Rate", "$conversionPct% ($activeReferralsCount/$totalRegs active)")
            SummaryLineRow("Eligible Referral Volume", formatBdt(eligibleVolume))
            SummaryLineRow("Personal Cashback Earned", formatBdt(cashbackGenerated))
            SummaryLineRow("Rejected / Reversed", formatBdt(rejectedComm), valueColor = if (rejectedComm > 0L) StatusCrimson else glass.textSecondary)
        }
    }
}

@Composable
private fun SourceProgressRow(
    label: String,
    amountPaisa: Long,
    fraction: Float,
    color: Color
) {
    val glass = LocalVyronGlass.current
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
                Text(label, style = MaterialTheme.typography.bodySmall, color = glass.textSecondary)
            }
            Text(
                text = formatBdt(amountPaisa),
                style = MaterialTheme.typography.titleSmall,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold
            )
        }
        LinearProgressIndicator(
            progress = { fraction.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
            color = color,
            trackColor = color.copy(alpha = 0.14f)
        )
    }
}

@Composable
private fun SummaryLineRow(
    label: String,
    value: String,
    valueColor: Color = LocalVyronGlass.current.textPrimary
) {
    val glass = LocalVyronGlass.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = glass.textSecondary)
        Text(value, style = MaterialTheme.typography.titleSmall, color = valueColor, fontWeight = FontWeight.Bold)
    }
}
