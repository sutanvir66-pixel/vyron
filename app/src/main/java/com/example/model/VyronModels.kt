package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Keep
@IgnoreExtraProperties
data class VyronUser(
    @DocumentId val id: String = "",
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val maskedPhone: String = "",
    val phoneConsentToReferrer: Boolean = false,
    val role: String = "USER",
    val membershipStatus: String = "NONE",
    val membershipExpiryMillis: Long = 0L,
    val referralCode: String = "",
    val referredByUid: String = "",
    val referredByCode: String = "",
    val referralAttributionLocked: Boolean = false,
    val hasCompletedReferralTx: Boolean = false,
    val fraudFlagged: Boolean = false,
    val suspended: Boolean = false,
    val preferredLanguage: String = "en",
    val preferredTheme: String = "system",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val isActiveBusinessMember: Boolean
        get() = membershipStatus == "ACTIVE"

    val isAdminUser: Boolean
        get() = role == "ADMIN" || role == "SUPER_ADMIN" ||
            email.equals("sutanvir66@gmail.com", ignoreCase = true)

    val isSuperAdminUser: Boolean
        get() = role == "SUPER_ADMIN" ||
            email.equals("sutanvir66@gmail.com", ignoreCase = true)
}

@Keep
@IgnoreExtraProperties
data class ReferralCodeEntry(
    @DocumentId val code: String = "",
    val ownerUid: String = "",
    val ownerName: String = "",
    val status: String = "ACTIVE",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ReferralAttribution(
    @DocumentId val id: String = "",
    val referrerUid: String = "",
    val referredUid: String = "",
    val referredName: String = "",
    val maskedPhone: String = "",
    val consentedPhone: String = "",
    val phoneShared: Boolean = false,
    val referralCode: String = "",
    val referralType: String = "CUSTOMER",
    val status: String = "ACTIVE",
    val completedEligibleTxCount: Long = 0L,
    val totalEligibleAmountPaisa: Long = 0L,
    val totalCommissionGeneratedPaisa: Long = 0L,
    val fraudReason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MembershipPayment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val amountPaisa: Long = 0L,
    val durationDays: Long = 0L,
    val paymentMethod: String = "bKash",
    val transactionRef: String = "",
    val payerAccount: String = "",
    val status: String = "PENDING_VERIFICATION",
    val referrerUid: String = "",
    val verifiedByAdminUid: String = "",
    val rejectionReason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ServiceTransaction(
    @DocumentId val id: String = "",
    val customerUid: String = "",
    val customerName: String = "",
    val serviceCategory: String = "OTHER",
    val itemTitle: String = "",
    val subtotalPaisa: Long = 0L,
    val shippingPaisa: Long = 0L,
    val taxPaisa: Long = 0L,
    val discountPaisa: Long = 0L,
    val transactionAmountPaisa: Long = 0L,
    val paymentMethod: String = "bKash",
    val paymentStatus: String = "PENDING",
    val transactionStatus: String = "PENDING",
    val commissionProcessed: Boolean = false,
    val cashbackProcessed: Boolean = false,
    val referrerUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CommissionRecord(
    @DocumentId val id: String = "",
    val referrerUid: String = "",
    val referredUid: String = "",
    val referredName: String = "",
    val transactionId: String = "",
    val referralId: String = "",
    val commissionType: String = "CUSTOMER_SERVICE",
    val serviceCategory: String = "",
    val eligibleAmountPaisa: Long = 0L,
    val commissionRateBps: Long = 0L,
    val commissionAmountPaisa: Long = 0L,
    val status: String = "PENDING",
    val fraudReason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    val approvedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CashbackRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val transactionId: String = "",
    val serviceCategory: String = "",
    val userTier: String = "CUSTOMER",
    val eligibleAmountPaisa: Long = 0L,
    val cashbackRateBps: Long = 0L,
    val cashbackAmountPaisa: Long = 0L,
    val status: String = "CREDITED",
    val expiresAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Wallet(
    @DocumentId val id: String = "",
    val uid: String = "",
    val availableBalancePaisa: Long = 0L,
    val pendingBalancePaisa: Long = 0L,
    val reservedWithdrawalPaisa: Long = 0L,
    val totalEarnedPaisa: Long = 0L,
    val totalWithdrawnPaisa: Long = 0L,
    val cashbackBalancePaisa: Long = 0L,
    val totalCashbackEarnedPaisa: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class WalletLedgerEntry(
    @DocumentId val id: String = "",
    val uid: String = "",
    val transactionId: String = "",
    val commissionId: String = "",
    val withdrawalId: String = "",
    val entryType: String = "",
    val walletBucket: String = "COMMISSION",
    val amountPaisa: Long = 0L,
    val note: String = "",
    val actorUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class WithdrawalRequest(
    @DocumentId val id: String = "",
    val uid: String = "",
    val userName: String = "",
    val amountPaisa: Long = 0L,
    val paymentMethod: String = "bKash",
    val accountNumber: String = "",
    val accountHolderName: String = "",
    val status: String = "PENDING",
    val adminUid: String = "",
    val adminNote: String = "",
    @ServerTimestamp val requestedAt: Timestamp? = null,
    val processedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class WalletDeposit(
    @DocumentId val id: String = "",
    val uid: String = "",
    val userName: String = "",
    val amountPaisa: Long = 0L,
    val paymentMethod: String = "bKash",
    val transactionRef: String = "",
    val payerAccount: String = "",
    val status: String = "PENDING_VERIFICATION",
    val adminUid: String = "",
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    val processedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ReferralSettings(
    @DocumentId val id: String = "referral",
    val referralEnabled: Boolean = true,
    val customerReferralEnabled: Boolean = true,
    val businessReferralEnabled: Boolean = true,
    val membershipPricePaisa: Long = 49900L,
    val membershipDurationDays: Long = 0L,
    val membershipBenefits: List<String> = listOf(
        "Get more customers",
        "Earn commission",
        "Access premium features",
        "Unique VYRON Referral Code & QR Link",
        "Lifetime Priority Support & Business Dashboard"
    ),
    val referralBaseUrl: String = "https://vyron.app/register",
    val membershipCommissionBps: Long = 1500L,
    val serviceCommissionRatesBps: Map<String, Long> = mapOf(
        "MOBILE_RECHARGE" to 200L,
        "INTERNET_PACK" to 300L,
        "DIGITAL_SERVICE" to 500L,
        "ECOMMERCE" to 400L,
        "RESTAURANT" to 350L,
        "OTHER" to 200L
    ),
    val customerCashbackRatesBps: Map<String, Long> = mapOf(
        "MOBILE_RECHARGE" to 100L,
        "INTERNET_PACK" to 150L,
        "DIGITAL_SERVICE" to 200L,
        "ECOMMERCE" to 150L,
        "RESTAURANT" to 150L,
        "OTHER" to 100L
    ),
    val memberCashbackRatesBps: Map<String, Long> = mapOf(
        "MOBILE_RECHARGE" to 250L,
        "INTERNET_PACK" to 300L,
        "DIGITAL_SERVICE" to 400L,
        "ECOMMERCE" to 350L,
        "RESTAURANT" to 300L,
        "OTHER" to 250L
    ),
    val cashbackMinTxPaisa: Long = 5000L,
    val cashbackMaxPerTxPaisa: Long = 50000L,
    val cashbackExpiryDays: Long = 90L,
    val minimumWithdrawalPaisa: Long = 20000L,
    val maxWithdrawalPerDayPaisa: Long = 2500000L,
    val commissionApprovalHours: Long = 24L,
    val includeShippingInCommission: Boolean = false,
    val includeTaxInCommission: Boolean = false,
    val deductDiscountInCommission: Boolean = true,
    val enabledWithdrawalMethods: List<String> = listOf("bKash", "Nagad", "Rocket", "Bank Transfer"),
    val fraudMaxDailyTxPerPair: Long = 5L,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "SYSTEM",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AuditLog(
    @DocumentId val id: String = "",
    val actorUid: String = "",
    val actorEmail: String = "",
    val action: String = "",
    val targetType: String = "",
    val targetId: String = "",
    val reason: String = "",
    val amountPaisa: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SupportMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val message: String = "",
    val senderRole: String = "USER",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AdminRecord(
    @DocumentId val id: String = "",
    val uid: String = "",
    val email: String = "",
    val role: String = "ADMIN",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

fun formatBdt(paisa: Long): String {
    val sign = if (paisa < 0) "-" else ""
    val absPaisa = kotlin.math.abs(paisa)
    val taka = absPaisa / 100L
    val remPaisa = absPaisa % 100L
    val formattedTaka = NumberFormat.getIntegerInstance(Locale.US).format(taka)
    return if (remPaisa == 0L) "${sign}৳$formattedTaka" else "${sign}৳$formattedTaka.${remPaisa.toString().padStart(2, '0')}"
}

fun formatBps(bps: Long): String {
    val whole = bps / 100L
    val frac = bps % 100L
    return if (frac == 0L) "$whole%" else "$whole.${frac.toString().padStart(2, '0').trimEnd('0')}%"
}

fun maskBdPhone(raw: String): String {
    val clean = raw.trim()
    if (clean.length < 7) return if (clean.isEmpty()) "01XXXXXXXXX" else "01XXXXXXXXX"
    return "${clean.take(3)}XXXXX${clean.takeLast(3)}"
}

fun formatDateShort(ts: Timestamp?): String {
    val date = ts?.toDate() ?: Date()
    return SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(date)
}

enum class ServiceAccessLevel {
    PUBLIC,
    ACCOUNT_REQUIRED;

    companion object {
        fun fromRaw(raw: String?): ServiceAccessLevel =
            if (raw == "PUBLIC") PUBLIC else ACCOUNT_REQUIRED
    }
}

@Keep
@IgnoreExtraProperties
data class PublicCatalogDoc(
    @DocumentId val id: String = "services",
    val accessRules: Map<String, String> = emptyMap(),
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

val defaultServiceAccessRules: Map<String, String> = mapOf(
    "s1" to "ACCOUNT_REQUIRED",
    "s2" to "ACCOUNT_REQUIRED",
    "s3" to "ACCOUNT_REQUIRED",
    "s4" to "PUBLIC",
    "s5" to "ACCOUNT_REQUIRED",
    "s6" to "PUBLIC",
    "s7" to "PUBLIC",
    "s8" to "PUBLIC",
    "s9" to "ACCOUNT_REQUIRED",
    "s10" to "ACCOUNT_REQUIRED",
    "s11" to "ACCOUNT_REQUIRED",
    "s12" to "ACCOUNT_REQUIRED",
    "s13" to "ACCOUNT_REQUIRED",
    "p1" to "ACCOUNT_REQUIRED",
    "p2" to "ACCOUNT_REQUIRED",
    "p3" to "ACCOUNT_REQUIRED",
    "p4" to "ACCOUNT_REQUIRED"
)

