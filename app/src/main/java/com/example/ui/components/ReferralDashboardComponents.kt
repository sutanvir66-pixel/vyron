package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CashbackRecord
import com.example.model.CommissionRecord
import com.example.model.ReferralAttribution
import com.example.model.VyronUser
import com.example.model.formatBdt
import com.example.model.formatBps
import com.example.model.formatDateShort
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalVyronGlass
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusBlue
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.VyronGold
import com.example.ui.theme.VyronMagenta
import java.util.Locale

enum class ReferredPeopleFilter(val label: String) {
    ALL("All"),
    CUSTOMERS("Customers"),
    MEMBERS("Members"),
    ACTIVE("Active")
}

@Composable
fun ReferralCodeHeroCard(
    user: VyronUser,
    referralLink: String,
    isBusy: Boolean,
    showQrDialog: Boolean,
    onToggleQr: () -> Unit,
    onGenerateCode: () -> Unit,
    onCopyCode: () -> Unit,
    onCopyLink: () -> Unit,
    onShare: () -> Unit
) {
    val glass = LocalVyronGlass.current
    val hasGeneratedCode = user.referralCode.isNotBlank()

    LiquidGlassCard(
        elevated = true,
        padding = PaddingValues(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("referral_code_card")
    ) {
        if (!hasGeneratedCode) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Your Unique Referral Code",
                        style = MaterialTheme.typography.labelMedium,
                        color = glass.textSecondary
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Not Generated Yet",
                        style = MaterialTheme.typography.titleLarge,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("referral_code_empty_title")
                    )
                }
                StatusBadge("PENDING")
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Generate a permanent, Firestore-verified VYRON code to invite friends and track everyone who joins with your code.",
                style = MaterialTheme.typography.bodySmall,
                color = glass.textSecondary
            )
            if (user.suspended) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Referral code generation is paused while your account is suspended.",
                    style = MaterialTheme.typography.bodySmall,
                    color = StatusCrimson
                )
            }
            Spacer(Modifier.height(14.dp))
            GlossyCapsuleButton(
                text = "Generate Unique Referral Code",
                icon = Icons.Rounded.AutoAwesome,
                loading = isBusy,
                enabled = !user.suspended,
                tag = "generate_referral_code_button",
                modifier = Modifier.fillMaxWidth(),
                onClick = onGenerateCode
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            text = "Your Unique Referral Code",
                            style = MaterialTheme.typography.labelMedium,
                            color = glass.textSecondary
                        )
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = "Verified in Firestore",
                            tint = StatusEmerald,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = user.referralCode,
                        style = MaterialTheme.typography.headlineMedium.copy(fontFamily = JetBrainsMono),
                        color = VyronMagenta,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("referral_code_text")
                    )
                }
                StatusBadge("ACTIVE")
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (user.isActiveBusinessMember) {
                    "Active in Firestore • Earning commissions & referral tracking enabled"
                } else {
                    "Active in Firestore • Share to track referred users (upgrade to Business Membership to unlock cash commissions)"
                },
                style = MaterialTheme.typography.bodySmall,
                color = glass.textSecondary
            )
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = VyronMagenta.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, VyronMagenta.copy(alpha = 0.16f))
            ) {
                Text(
                    text = referralLink,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono),
                    color = glass.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("referral_link_text")
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onCopyCode,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("copy_referral_code_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = VyronMagenta)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Code", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onCopyLink,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("copy_referral_link_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = VyronMagenta)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Link", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onToggleQr,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("toggle_qr_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = VyronMagenta)
                ) {
                    Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("QR", maxLines = 1)
                }
            }
            Spacer(Modifier.height(10.dp))
            GlossyCapsuleButton(
                text = "Share & Invite Others",
                icon = Icons.Rounded.Share,
                tag = "share_referral_button",
                modifier = Modifier.fillMaxWidth(),
                onClick = onShare
            )
            if (showQrDialog) {
                Spacer(Modifier.height(14.dp))
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        ReferralQrCode(data = referralLink, size = 180.dp)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Scan to register with ${user.referralCode}",
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.textSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BindReferrerCodeCard(
    isBusy: Boolean,
    onBindCode: (String) -> Unit
) {
    val glass = LocalVyronGlass.current
    var codeInput by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    LiquidGlassCard(
        elevated = false,
        padding = PaddingValues(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bind_referrer_code_card")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = VyronMagenta, modifier = Modifier.size(20.dp))
            Text(
                text = "Were You Invited by a Friend?",
                style = MaterialTheme.typography.titleSmall,
                color = glass.textPrimary,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Enter their referral code once to link your account permanently in Firestore.",
            style = MaterialTheme.typography.bodySmall,
            color = glass.textSecondary
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = codeInput,
                onValueChange = {
                    codeInput = it.uppercase(Locale.US).trim()
                    localError = null
                },
                label = { Text("Referral Code") },
                placeholder = { Text("e.g. VYRON7K92") },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("apply_referrer_code_input")
            )
            GlossyCapsuleButton(
                text = "Apply",
                loading = isBusy,
                tag = "apply_referrer_code_button",
                onClick = {
                    val clean = codeInput.trim().uppercase(Locale.US)
                    if (clean.length < 4) {
                        localError = "Enter at least 4 characters."
                    } else {
                        localError = null
                        onBindCode(clean)
                    }
                }
            )
        }
        localError?.let { err ->
            Spacer(Modifier.height(4.dp))
            Text(err, style = MaterialTheme.typography.bodySmall, color = StatusCrimson)
        }
    }
}

@Composable
fun ReferralPersonCard(ref: ReferralAttribution, isWide: Boolean) {
    val glass = LocalVyronGlass.current
    val visiblePhone = if (ref.phoneShared && ref.consentedPhone.isNotBlank()) {
        ref.consentedPhone
    } else {
        ref.maskedPhone.ifBlank { "01XXXXXXXXX" }
    }
    val initial = ref.referredName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "V"
    val isMember = ref.referralType == "BUSINESS_MEMBER"

    LiquidGlassCard(
        padding = PaddingValues(14.dp),
        modifier = Modifier.testTag("referred_person_card_${ref.referredUid}")
    ) {
        if (isWide) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Row(modifier = Modifier.weight(1.4f), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background((if (isMember) VyronGold else VyronMagenta).copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(initial, fontWeight = FontWeight.Bold, color = if (isMember) VyronGold else VyronMagenta)
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(ref.referredName, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(visiblePhone, modifier = Modifier.weight(1.2f), style = MaterialTheme.typography.bodySmall)
                Text("${ref.completedEligibleTxCount}", modifier = Modifier.weight(0.6f))
                Text(formatBdt(ref.totalEligibleAmountPaisa), modifier = Modifier.weight(1f))
                Text(formatBdt(ref.totalCommissionGeneratedPaisa), modifier = Modifier.weight(1f), color = StatusEmerald, fontWeight = FontWeight.Bold)
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background((if (isMember) VyronGold else VyronMagenta).copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initial,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isMember) VyronGold else VyronMagenta
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = ref.referredName.ifBlank { "VYRON User" },
                                style = MaterialTheme.typography.titleSmall,
                                color = glass.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = (if (isMember) VyronGold else StatusBlue).copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = if (isMember) "Member" else "Customer",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isMember) VyronGold else StatusBlue,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "$visiblePhone ${if (ref.phoneShared) "(Consented)" else "(Masked)"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.textSecondary
                        )
                        Text(
                            text = "Code ${ref.referralCode} • Joined ${formatDateShort(ref.createdAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = glass.textSecondary
                        )
                    }
                }
                Spacer(Modifier.width(6.dp))
                StatusBadge(ref.status)
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Eligible Txs: ${ref.completedEligibleTxCount}", style = MaterialTheme.typography.bodySmall)
                Text("Vol: ${formatBdt(ref.totalEligibleAmountPaisa)}", style = MaterialTheme.typography.bodySmall)
                Text("Comm: ${formatBdt(ref.totalCommissionGeneratedPaisa)}", style = MaterialTheme.typography.bodySmall, color = StatusEmerald, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ReferralCommissionCard(c: CommissionRecord) {
    val glass = LocalVyronGlass.current
    LiquidGlassCard(padding = PaddingValues(14.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${c.referredName} • ${c.commissionType.replace('_', ' ')}", style = MaterialTheme.typography.titleSmall, color = glass.textPrimary)
                Text(
                    text = "Tx: ${c.transactionId.take(10)} • Eligible ${formatBdt(c.eligibleAmountPaisa)} @ ${formatBps(c.commissionRateBps)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary
                )
                if (c.fraudReason.isNotBlank()) {
                    Text(c.fraudReason, style = MaterialTheme.typography.bodySmall, color = StatusCrimson)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(formatBdt(c.commissionAmountPaisa), style = MaterialTheme.typography.titleMedium, color = VyronMagenta, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                StatusBadge(c.status)
            }
        }
    }
}

@Composable
fun ReferralAnalyticsCard(
    referrals: List<ReferralAttribution>,
    activeReferralsCount: Int,
    commissions: List<CommissionRecord>,
    cashbacks: List<CashbackRecord>,
    pendingComm: Long,
    availableComm: Long,
    paidComm: Long,
    rejectedComm: Long
) {
    val glass = LocalVyronGlass.current
    val totalRegs = referrals.size
    val customerCount = referrals.count { it.referralType == "CUSTOMER" }
    val memberCount = referrals.count { it.referralType == "BUSINESS_MEMBER" }
    val conversionPct = if (totalRegs == 0) 0 else (activeReferralsCount * 100) / totalRegs
    val eligibleVolume = referrals.sumOf { it.totalEligibleAmountPaisa }
    val earnedTotal = commissions.filter { it.status in listOf("PENDING", "APPROVED", "AVAILABLE", "WITHDRAWN") }.sumOf { it.commissionAmountPaisa }
    val cashbackGenerated = cashbacks.filter { it.status == "CREDITED" }.sumOf { it.cashbackAmountPaisa }

    LiquidGlassCard(elevated = true) {
        Text("Referral Performance Analytics", style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
        Spacer(Modifier.height(10.dp))
        AnalyticsMetricRow("Conversion Rate", "$conversionPct%")
        AnalyticsMetricRow("Total Referred People", "$totalRegs")
        AnalyticsMetricRow("Referred Customers", "$customerCount")
        AnalyticsMetricRow("Referred Business Members", "$memberCount")
        AnalyticsMetricRow("Eligible Transaction Volume", formatBdt(eligibleVolume))
        AnalyticsMetricRow("Total Commission Earned", formatBdt(earnedTotal))
        AnalyticsMetricRow("Your Cashback Generated", formatBdt(cashbackGenerated))
        Spacer(Modifier.height(14.dp))
        Text("Commission Breakdown", style = MaterialTheme.typography.labelMedium, color = glass.textSecondary)
        Spacer(Modifier.height(8.dp))
        val bars = listOf(
            Triple("Pending", pendingComm.toFloat(), StatusAmber),
            Triple("Available", availableComm.toFloat(), StatusEmerald),
            Triple("Paid", paidComm.toFloat(), StatusBlue),
            Triple("Reversed", rejectedComm.toFloat(), StatusCrimson)
        )
        val maxVal = (bars.maxOfOrNull { it.second } ?: 1f).coerceAtLeast(1f)
        Canvas(modifier = Modifier.fillMaxWidth().height(110.dp)) {
            val barW = size.width / (bars.size * 2f)
            bars.forEachIndexed { idx, item ->
                val h = ((item.second / maxVal) * (size.height - 16f)).coerceAtLeast(8f)
                val left = idx * (barW * 2f) + barW * 0.5f
                drawRoundRect(
                    color = item.third,
                    topLeft = Offset(left, size.height - h),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(12f, 12f)
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            bars.forEach {
                Text(it.first, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
            }
        }
    }
}

@Composable
private fun AnalyticsMetricRow(label: String, value: String) {
    val glass = LocalVyronGlass.current
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = glass.textSecondary)
        Text(value, style = MaterialTheme.typography.titleSmall, color = glass.textPrimary, fontWeight = FontWeight.Bold)
    }
}
