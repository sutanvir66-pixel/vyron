package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.MembershipPayment
import com.example.model.ReferralSettings
import com.example.model.VyronUser
import com.example.model.formatBdt
import com.example.model.formatBps
import com.example.model.formatDateShort
import com.example.ui.components.CurrentSubscriptionStatusCard
import com.example.ui.components.GlossyCapsuleButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.MembershipBenefitRowItem
import com.example.ui.components.MembershipCrownEmblem
import com.example.ui.components.MembershipPlanComparisonSection
import com.example.ui.components.StatusBadge
import com.example.ui.theme.LocalVyronGlass
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.VyronMagenta

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessMembershipScreen(
    user: VyronUser?,
    settings: ReferralSettings,
    payments: List<MembershipPayment>,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSubmitPayment: (method: String, txRef: String, payerAccount: String) -> Unit,
    onRequireAuthForPayment: (method: String, txRef: String, payerAccount: String) -> Unit,
    onOpenReferralDashboard: () -> Unit,
    onOpenSupport: () -> Unit
) {
    BackHandler { onBack() }

    val glass = LocalVyronGlass.current
    var showPaymentSheet by remember { mutableStateOf(false) }
    var selectedMethod by remember { mutableStateOf("bKash") }
    var txRef by remember { mutableStateOf("") }
    var payerAccount by remember(user?.phone) { mutableStateOf(user?.phone ?: "") }
    var paymentInputError by remember { mutableStateOf<String?>(null) }

    val paymentMethods = listOf("bKash", "Nagad", "Rocket", "Bank Transfer")
    val isActiveMember = user?.isActiveBusinessMember == true
    val pendingPayment = payments.firstOrNull { it.status == "PENDING_VERIFICATION" }
    val priceFormatted = formatBdt(settings.membershipPricePaisa)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val horizontalPad = if (maxWidth >= 700.dp) 28.dp else 16.dp
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxSize()
                    .testTag("membership_screen"),
                contentPadding = PaddingValues(start = horizontalPad, end = horizontalPad, top = 8.dp, bottom = 108.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Header Bar matching reference Screen 7
                item {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .minimumInteractiveComponentSize()
                                .testTag("membership_back_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = glass.textPrimary
                            )
                        }
                        Text(
                            text = "Business Membership",
                            style = MaterialTheme.typography.titleLarge,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }

                // Crown Emblem with Ribbon Wings + Headlines + Checkmarks + Primary Lifetime CTA
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        MembershipCrownEmblem()

                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Business Membership",
                            style = MaterialTheme.typography.headlineMedium,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Grow Your Business with VYRON",
                            style = MaterialTheme.typography.bodyLarge,
                            color = glass.textSecondary,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(16.dp))

                        val coreBullets = listOf(
                            "Get more customers",
                            "Earn commission",
                            "Access premium features"
                        )
                        Column(
                            modifier = Modifier
                                .widthIn(max = 320.dp)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            coreBullets.forEach { bullet ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = StatusEmerald,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = bullet,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = glass.textPrimary,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(22.dp))

                        if (user != null && isActiveMember) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = StatusEmerald.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, StatusEmerald.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = "Active • Lifetime Member • Code: ${user.referralCode}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = StatusEmerald,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            GlossyCapsuleButton(
                                text = "Open Business Dashboard",
                                icon = Icons.Rounded.WorkspacePremium,
                                tag = "open_referral_dashboard_button",
                                modifier = Modifier
                                    .widthIn(max = 360.dp)
                                    .fillMaxWidth(),
                                onClick = onOpenReferralDashboard
                            )
                        } else {
                            GlossyCapsuleButton(
                                text = "Join Now – $priceFormatted | Lifetime",
                                loading = isBusy,
                                tag = "join_lifetime_membership_button",
                                modifier = Modifier
                                    .widthIn(max = 360.dp)
                                    .fillMaxWidth(),
                                onClick = { showPaymentSheet = true }
                            )
                            if (pendingPayment != null) {
                                Spacer(Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = StatusAmber.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "Pending Verification • ${pendingPayment.paymentMethod} (${pendingPayment.transactionRef})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (glass.isDark) Color(0xFFFCD34D) else Color(0xFFB45309),
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Current Subscription Level Card
                item {
                    CurrentSubscriptionStatusCard(
                        user = user,
                        pendingPayment = pendingPayment,
                        priceFormatted = priceFormatted
                    )
                }

                // "Your Benefits:" 2-column grid matching reference Screen 7
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("membership_benefits_section"),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Your Benefits:",
                            style = MaterialTheme.typography.titleMedium,
                            color = glass.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            MembershipBenefitRowItem(
                                title = "Referral Earnings",
                                subtitle = "${formatBps(settings.membershipCommissionBps)} Lifetime Bonus",
                                icon = Icons.Rounded.Groups,
                                modifier = Modifier.weight(1f),
                                onClick = onOpenReferralDashboard
                            )
                            MembershipBenefitRowItem(
                                title = "Business Dashboard",
                                subtitle = "Track team & payouts",
                                icon = Icons.Rounded.AccountBalanceWallet,
                                modifier = Modifier.weight(1f),
                                onClick = onOpenReferralDashboard
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            MembershipBenefitRowItem(
                                title = "Priority Support",
                                subtitle = "24/7 Bangla & English",
                                icon = Icons.Rounded.SupportAgent,
                                modifier = Modifier.weight(1f),
                                onClick = onOpenSupport
                            )
                            MembershipBenefitRowItem(
                                title = "Lifetime Validity",
                                subtitle = "One-time $priceFormatted fee",
                                icon = Icons.Rounded.VerifiedUser,
                                modifier = Modifier.weight(1f),
                                onClick = { if (!isActiveMember) showPaymentSheet = true }
                            )
                        }
                    }
                }

                // Standard vs Business Membership Plan Comparison + Upgrade CTA
                item {
                    MembershipPlanComparisonSection(
                        isActiveMember = isActiveMember,
                        hasPendingPayment = pendingPayment != null,
                        settings = settings,
                        isBusy = isBusy,
                        onUpgradeClick = { showPaymentSheet = true },
                        onOpenDashboard = onOpenReferralDashboard
                    )
                }

                // Submitted Lifetime Membership Payment History (when signed in and records exist)
                if (payments.isNotEmpty()) {
                    item {
                        Text(
                            text = "Membership Verification History",
                            style = MaterialTheme.typography.titleMedium,
                            color = glass.textPrimary
                        )
                    }
                    items(payments, key = { it.id }) { p ->
                        LiquidGlassCard(padding = PaddingValues(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${p.paymentMethod} • ${p.transactionRef}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = glass.textPrimary
                                    )
                                    Text(
                                        text = "${formatBdt(p.amountPaisa)} • Lifetime • ${formatDateShort(p.createdAt)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = glass.textSecondary
                                    )
                                    if (p.rejectionReason.isNotBlank()) {
                                        Text(
                                            text = "Reason: ${p.rejectionReason}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = StatusCrimson
                                        )
                                    }
                                }
                                StatusBadge(p.status)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPaymentSheet) {
        ModalBottomSheet(onDismissRequest = {
            showPaymentSheet = false
            paymentInputError = null
        }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = VyronMagenta)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Activate Lifetime Membership",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "One-time fee: $priceFormatted | Lifetime (Never Expires). Submit your payment reference for verified activation.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                Text("Payment Method", style = MaterialTheme.typography.labelLarge)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    items(paymentMethods) { method ->
                        FilterChip(
                            selected = selectedMethod == method,
                            onClick = {
                                selectedMethod = method
                                paymentInputError = null
                            },
                            label = { Text(method) }
                        )
                    }
                }
                OutlinedTextField(
                    value = payerAccount,
                    onValueChange = {
                        payerAccount = it
                        paymentInputError = null
                    },
                    label = { Text("$selectedMethod Sender Account / Number") },
                    placeholder = { Text("017XXXXXXXX") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("membership_payer_input")
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = txRef,
                    onValueChange = {
                        txRef = it
                        paymentInputError = null
                    },
                    label = { Text("Transaction Reference / TrxID") },
                    placeholder = { Text("e.g. BK9X74M21Q") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("membership_txref_input")
                )
                paymentInputError?.let { err ->
                    Spacer(Modifier.height(6.dp))
                    Text(err, style = MaterialTheme.typography.bodySmall, color = StatusCrimson)
                }
                Spacer(Modifier.height(16.dp))
                GlossyCapsuleButton(
                    text = if (user == null) {
                        "Sign In & Submit ($priceFormatted | Lifetime)"
                    } else {
                        "Submit for Verification ($priceFormatted | Lifetime)"
                    },
                    loading = isBusy,
                    tag = "submit_membership_payment_button",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val cleanAcct = payerAccount.trim()
                        val cleanRef = txRef.trim()
                        when {
                            cleanAcct.length < 4 -> paymentInputError = "Enter your $selectedMethod sender account (min 4 characters)."
                            cleanRef.length < 4 -> paymentInputError = "Enter a valid transaction reference / TrxID (min 4 characters)."
                            else -> {
                                paymentInputError = null
                                showPaymentSheet = false
                                if (user == null) {
                                    onRequireAuthForPayment(selectedMethod, cleanRef, cleanAcct)
                                } else {
                                    onSubmitPayment(selectedMethod, cleanRef, cleanAcct)
                                    txRef = ""
                                }
                            }
                        }
                    }
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
