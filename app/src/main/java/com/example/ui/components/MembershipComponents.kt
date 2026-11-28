package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.MembershipPayment
import com.example.model.ReferralSettings
import com.example.model.VyronUser
import com.example.model.formatBdt
import com.example.model.formatBps
import com.example.ui.theme.LocalVyronGlass
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusBlue
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.VyronGold
import com.example.ui.theme.VyronGoldBright
import com.example.ui.theme.VyronMagenta
import com.example.ui.theme.VyronMagentaBright
import com.example.ui.theme.VyronMagentaDeep

@Composable
fun MembershipCrownEmblem() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(132.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .width(230.dp)
                .height(64.dp)
        ) {
            val w = size.width
            val h = size.height
            val leftRibbon = Path().apply {
                moveTo(0f, h * 0.25f)
                lineTo(w * 0.36f, h * 0.14f)
                lineTo(w * 0.36f, h * 0.86f)
                lineTo(0f, h * 0.78f)
                lineTo(w * 0.08f, h * 0.52f)
                close()
            }
            drawPath(leftRibbon, color = VyronMagenta)
            val rightRibbon = Path().apply {
                moveTo(w, h * 0.25f)
                lineTo(w * 0.64f, h * 0.14f)
                lineTo(w * 0.64f, h * 0.86f)
                lineTo(w, h * 0.78f)
                lineTo(w * 0.92f, h * 0.52f)
                close()
            }
            drawPath(rightRibbon, color = VyronMagenta)
        }

        Box(
            modifier = Modifier
                .size(116.dp)
                .shadow(18.dp, CircleShape, ambientColor = VyronMagenta, spotColor = VyronGold)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            Color(0xFFFFD5E5),
                            VyronMagentaBright,
                            VyronMagentaDeep
                        )
                    )
                )
                .border(3.dp, Color.White.copy(alpha = 0.85f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(Color(0xFFFFF1B8), VyronGoldBright, VyronGold))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = "Business Membership Crown",
                    tint = Color(0xFF4F3400),
                    modifier = Modifier.size(52.dp)
                )
            }
        }
    }
}

@Composable
fun CurrentSubscriptionStatusCard(
    user: VyronUser?,
    pendingPayment: MembershipPayment?,
    priceFormatted: String
) {
    val glass = LocalVyronGlass.current
    val isActiveMember = user?.isActiveBusinessMember == true
    val (tierName, tierBadge, accentColor, tierDescription) = when {
        user == null -> listOf(
            "Guest Mode",
            "GUEST",
            StatusBlue,
            "Sign in or upgrade to unlock Business commissions and boosted cashback."
        )
        isActiveMember -> listOf(
            "Business Membership • Lifetime",
            "ACTIVE",
            StatusEmerald,
            "All premium features, commission payouts & boosted cashback are permanently unlocked."
        )
        pendingPayment != null || user.membershipStatus == "PENDING" -> listOf(
            "Standard Plan (Upgrade Pending)",
            "PENDING",
            StatusAmber,
            "Your $priceFormatted payment verification is under admin review."
        )
        else -> listOf(
            "Standard Plan (Free)",
            "FREE TIER",
            VyronMagenta,
            "Upgrade anytime for a one-time $priceFormatted fee to earn commissions & withdraw funds."
        )
    }

    val resolvedTitle = tierName as String
    val resolvedBadge = tierBadge as String
    val resolvedColor = accentColor as Color
    val resolvedDesc = tierDescription as String

    LiquidGlassCard(
        elevated = true,
        cornerRadius = 22.dp,
        padding = PaddingValues(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("current_subscription_card")
    ) {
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
                        .clip(CircleShape)
                        .background(resolvedColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isActiveMember) Icons.Rounded.WorkspacePremium else Icons.Rounded.Star,
                        contentDescription = null,
                        tint = resolvedColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Current Subscription Level",
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.textSecondary
                    )
                    Text(
                        text = resolvedTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("current_subscription_tier_text")
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = resolvedColor.copy(alpha = 0.15f),
                border = BorderStroke(1.dp, resolvedColor.copy(alpha = 0.35f))
            ) {
                Text(
                    text = resolvedBadge,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = resolvedColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = resolvedDesc,
            style = MaterialTheme.typography.bodySmall,
            color = glass.textSecondary
        )
        if (isActiveMember && user?.referralCode?.isNotBlank() == true) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Member Referral Code: ${user.referralCode}",
                style = MaterialTheme.typography.labelMedium,
                color = StatusEmerald,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun MembershipBenefitRowItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val glass = LocalVyronGlass.current
    val iconColor = if (glass.isDark) Color(0xFFFF7A99) else Color(0xFFDC2626)
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(iconColor.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = glass.textPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = glass.textSecondary
            )
        }
    }
}

@Composable
fun MembershipPlanComparisonSection(
    isActiveMember: Boolean,
    hasPendingPayment: Boolean,
    settings: ReferralSettings,
    isBusy: Boolean,
    onUpgradeClick: () -> Unit,
    onOpenDashboard: () -> Unit
) {
    val glass = LocalVyronGlass.current
    val priceFormatted = formatBdt(settings.membershipPricePaisa)
    val maxCustCashback = formatBps(settings.customerCashbackRatesBps.values.maxOrNull() ?: 200L)
    val maxMemberCashback = formatBps(settings.memberCashbackRatesBps.values.maxOrNull() ?: 400L)
    val maxServiceComm = formatBps(settings.serviceCommissionRatesBps.values.maxOrNull() ?: 500L)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("membership_plan_comparison"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Compare Plans",
            style = MaterialTheme.typography.titleMedium,
            color = glass.textPrimary,
            fontWeight = FontWeight.Bold
        )

        // Standard (Free) Plan Card
        LiquidGlassCard(
            elevated = !isActiveMember,
            cornerRadius = 22.dp,
            padding = PaddingValues(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Standard Plan",
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Free Forever",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary
                    )
                }
                if (!isActiveMember) {
                    StatusBadge("CURRENT")
                }
            }
            Spacer(Modifier.height(10.dp))
            PlanFeatureLine("Up to $maxCustCashback customer cashback on orders", included = true)
            PlanFeatureLine("Digital Wallet deposits & order tracking", included = true)
            PlanFeatureLine("Unique referral code & invite tracking", included = true)
            PlanFeatureLine("Earn cash referral & service commissions", included = false)
            PlanFeatureLine("Withdraw commission wallet funds", included = false)
        }

        // Business Membership (Lifetime Upgrade) Card
        LiquidGlassCard(
            elevated = true,
            cornerRadius = 24.dp,
            padding = PaddingValues(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Business Membership",
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$priceFormatted • One-time Lifetime Access",
                        style = MaterialTheme.typography.bodySmall,
                        color = VyronMagenta,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                StatusBadge(if (isActiveMember) "ACTIVE" else "PRO TIER")
            }
            Spacer(Modifier.height(10.dp))
            PlanFeatureLine("Boosted cashback up to $maxMemberCashback on orders", included = true)
            PlanFeatureLine("${formatBps(settings.membershipCommissionBps)} membership & up to $maxServiceComm service commissions", included = true)
            PlanFeatureLine("Withdraw funds to bKash, Nagad, Rocket & Bank", included = true)
            PlanFeatureLine("Full Business Analytics & Priority 24/7 Support", included = true)
            Spacer(Modifier.height(14.dp))
            if (isActiveMember) {
                GlossyCapsuleButton(
                    text = "Manage in Business Dashboard",
                    icon = Icons.Rounded.WorkspacePremium,
                    tag = "membership_manage_dashboard_button",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onOpenDashboard
                )
            } else {
                GlossyCapsuleButton(
                    text = if (hasPendingPayment) "Submit Another Payment" else "Upgrade Plan – $priceFormatted | Lifetime",
                    icon = Icons.Rounded.RocketLaunch,
                    loading = isBusy,
                    tag = "upgrade_plan_button",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onUpgradeClick
                )
            }
        }
    }
}

@Composable
private fun PlanFeatureLine(text: String, included: Boolean) {
    val glass = LocalVyronGlass.current
    Row(
        modifier = Modifier.padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (included) Icons.Rounded.CheckCircle else Icons.Rounded.Close,
            contentDescription = if (included) "Included" else "Not included",
            tint = if (included) StatusEmerald else glass.textSecondary.copy(alpha = 0.55f),
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = if (included) glass.textPrimary else glass.textSecondary
        )
    }
}
