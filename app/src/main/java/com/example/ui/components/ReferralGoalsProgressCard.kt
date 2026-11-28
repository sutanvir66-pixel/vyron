package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.formatBdt
import com.example.ui.theme.LocalVyronGlass
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.VyronGold
import com.example.ui.theme.VyronGoldBright
import com.example.ui.theme.VyronGoldDeep
import com.example.ui.theme.VyronMagenta
import com.example.ui.theme.VyronMagentaBright
import com.example.ui.theme.VyronMagentaDeep

@Immutable
data class ReferralGoalTier(
    val id: String,
    val label: String,
    val targetReferrals: Int,
    val badgeLabel: String
)

private val DefaultReferralGoalTiers = listOf(
    ReferralGoalTier("starter", "Starter", 3, "Scout"),
    ReferralGoalTier("bronze", "Bronze", 5, "Connector"),
    ReferralGoalTier("silver", "Silver", 10, "Ambassador"),
    ReferralGoalTier("gold", "Gold", 25, "Partner"),
    ReferralGoalTier("diamond", "Diamond", 50, "Leader")
)

@Composable
fun ReferralGoalsProgressCard(
    currentReferrals: Int,
    activeReferrals: Int,
    earnedCommissionPaisa: Long,
    modifier: Modifier = Modifier
) {
    val glass = LocalVyronGlass.current
    val tiers = DefaultReferralGoalTiers
    val defaultIndex = remember(currentReferrals) {
        val next = tiers.indexOfFirst { currentReferrals < it.targetReferrals }
        if (next == -1) tiers.lastIndex else next
    }
    var selectedTierIndex by remember(defaultIndex) { mutableIntStateOf(defaultIndex) }
    val activeTier = tiers[selectedTierIndex.coerceIn(0, tiers.lastIndex)]

    val rawProgress = (currentReferrals.toFloat() / activeTier.targetReferrals.toFloat()).coerceIn(0f, 1f)
    val isReached = currentReferrals >= activeTier.targetReferrals
    val pct = (rawProgress * 100f).toInt()
    val remaining = (activeTier.targetReferrals - currentReferrals).coerceAtLeast(0)

    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessLow),
        label = "referral_goal_progress"
    )

    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("referral_goals_card"),
        cornerRadius = 24.dp,
        elevated = true,
        padding = PaddingValues(18.dp)
    ) {
        // Header Row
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
                        .size(40.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(
                            Brush.linearGradient(
                                if (isReached) listOf(StatusEmerald, Color(0xFF059669))
                                else listOf(VyronMagentaDeep, VyronMagentaBright)
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isReached) Icons.Rounded.EmojiEvents else Icons.Rounded.Flag,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Referral Goal • ${activeTier.label}",
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$currentReferrals / ${activeTier.targetReferrals} referrals • ${activeTier.badgeLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.width(8.dp))

            val accent = if (isReached) StatusEmerald else VyronMagenta
            Surface(
                shape = RoundedCornerShape(50),
                color = accent.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                modifier = Modifier.testTag("referral_goal_percentage")
            ) {
                Text(
                    text = "$pct%",
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // Animated Liquid-Glass Progress Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    if (glass.isDark) Color.White.copy(alpha = 0.10f)
                    else VyronMagenta.copy(alpha = 0.12f)
                )
                .border(
                    width = 1.dp,
                    color = if (glass.isDark) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(50)
                )
                .semantics {
                    progressBarRangeInfo = ProgressBarRangeInfo(rawProgress, 0f..1f)
                }
                .testTag("referral_goal_progress_bar"),
            contentAlignment = Alignment.CenterStart
        ) {
            if (animatedProgress > 0.005f) {
                val fillFraction = animatedProgress.coerceAtLeast(0.05f)
                val barColors = if (isReached) {
                    listOf(StatusEmerald, Color(0xFF34D399), VyronGoldBright)
                } else {
                    listOf(VyronMagentaDeep, VyronMagenta, Color(0xFFFF7EB6))
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fillFraction)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(barColors))
                        .drawBehind {
                            drawRect(
                                brush = Brush.verticalGradient(
                                    0f to Color.White.copy(alpha = 0.38f),
                                    0.5f to Color.Transparent
                                )
                            )
                        },
                    contentAlignment = Alignment.CenterEnd
                ) {
                    if (animatedProgress >= 0.08f) {
                        Box(
                            modifier = Modifier
                                .padding(end = 3.dp)
                                .size(9.dp)
                                .shadow(2.dp, CircleShape)
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Milestone Step Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            tiers.forEachIndexed { idx, tier ->
                val tierUnlocked = currentReferrals >= tier.targetReferrals
                val isSelected = selectedTierIndex == idx
                val pillColor = when {
                    isSelected && tierUnlocked -> StatusEmerald.copy(alpha = 0.16f)
                    isSelected -> VyronMagenta.copy(alpha = 0.15f)
                    tierUnlocked -> StatusEmerald.copy(alpha = 0.08f)
                    glass.isDark -> Color.White.copy(alpha = 0.05f)
                    else -> Color(0xFFFFF5F9)
                }
                val pillBorder = when {
                    isSelected && tierUnlocked -> StatusEmerald
                    isSelected -> VyronMagenta
                    tierUnlocked -> StatusEmerald.copy(alpha = 0.35f)
                    else -> glass.glassBorder.copy(alpha = 0.45f)
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = pillColor,
                    border = BorderStroke(if (isSelected) 1.4.dp else 1.dp, pillBorder),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .testTag("referral_goal_chip_${tier.targetReferrals}")
                        .clickable { selectedTierIndex = idx }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (tierUnlocked) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "${tier.label} unlocked",
                                tint = StatusEmerald,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                        }
                        Text(
                            text = "${tier.targetReferrals}",
                            style = MaterialTheme.typography.labelMedium,
                            color = when {
                                tierUnlocked -> StatusEmerald
                                isSelected -> VyronMagenta
                                else -> glass.textPrimary
                            },
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Footer Goal Caption & Sub-metrics
        Text(
            text = if (remaining > 0) {
                "Invite $remaining more ${if (remaining == 1) "friend" else "friends"} to reach ${activeTier.label} (${activeTier.targetReferrals} referrals)."
            } else {
                "${activeTier.label} milestone unlocked! Keep inviting others to climb higher."
            },
            style = MaterialTheme.typography.bodySmall,
            color = if (isReached) StatusEmerald else glass.textSecondary,
            fontWeight = if (isReached) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.testTag("referral_goal_summary_text")
        )

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (glass.isDark) Color.White.copy(alpha = 0.06f) else Color(0xFFFFF8FB),
                border = BorderStroke(1.dp, VyronMagenta.copy(alpha = 0.18f)),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    Text("Active Referrals", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                    Text(
                        text = "$activeReferrals active",
                        style = MaterialTheme.typography.labelLarge,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (glass.isDark) Color.White.copy(alpha = 0.06f) else Color(0xFFFFFAEE),
                border = BorderStroke(1.dp, VyronGold.copy(alpha = 0.30f)),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    Text("Total Earned", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                    Text(
                        text = formatBdt(earnedCommissionPaisa),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (glass.isDark) VyronGoldBright else VyronGoldDeep,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
