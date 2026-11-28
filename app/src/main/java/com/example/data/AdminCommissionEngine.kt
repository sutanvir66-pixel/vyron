package com.example.data

import com.example.model.AuditLog
import com.example.model.BrandConfig
import com.example.model.CashbackRecord
import com.example.model.CommissionRecord
import com.example.model.HeroBannerConfig
import com.example.model.MembershipPayment
import com.example.model.ReferralAttribution
import com.example.model.ReferralSettings
import com.example.model.ServiceCatalogItem
import com.example.model.ServiceTransaction
import com.example.model.SupportMessage
import com.example.model.VyronUser
import com.example.model.Wallet
import com.example.model.WalletDeposit
import com.example.model.WalletLedgerEntry
import com.example.model.WithdrawalRequest
import com.example.model.defaultServiceAccessRules
import com.example.model.formatBdt
import com.example.model.vyronDefaultShopProducts
import com.example.model.vyronDefaultTwelveServices
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.SecureRandom

class AdminCommissionEngine(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private val secureRandom = SecureRandom()
    private val codeAlphabet = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ"

    private fun requireAdminIdentity(): Pair<String, String> {
        val user = auth.currentUser ?: throw IllegalStateException("Admin must be signed in.")
        return user.uid to (user.email ?: "")
    }

    private fun <T> unwrapAndLog(
        flow: Flow<T>,
        operationType: OperationType,
        path: String,
        uid: String
    ): Flow<T> = flow.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    fun observeAllUsers(adminUid: String): Flow<List<VyronUser>> = flow {
        emitAll(
            unwrapAndLog(
                db.collection("users").snapshots().map { snap ->
                    snap.toObjects(VyronUser::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                },
                OperationType.LIST,
                "users",
                adminUid
            )
        )
    }

    fun observeAllReferrals(adminUid: String): Flow<List<ReferralAttribution>> = flow {
        emitAll(
            unwrapAndLog(
                db.collection("referrals").snapshots().map { snap ->
                    snap.toObjects(ReferralAttribution::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                },
                OperationType.LIST,
                "referrals",
                adminUid
            )
        )
    }

    fun observeAllMembershipPayments(adminUid: String): Flow<List<MembershipPayment>> = flow {
        emitAll(
            unwrapAndLog(
                db.collection("membershipPayments").snapshots().map { snap ->
                    snap.toObjects(MembershipPayment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                },
                OperationType.LIST,
                "membershipPayments",
                adminUid
            )
        )
    }

    fun observeAllTransactions(adminUid: String): Flow<List<ServiceTransaction>> = flow {
        emitAll(
            unwrapAndLog(
                db.collection("transactions").snapshots().map { snap ->
                    snap.toObjects(ServiceTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                },
                OperationType.LIST,
                "transactions",
                adminUid
            )
        )
    }

    fun observeAllSupportMessages(adminUid: String): Flow<List<SupportMessage>> = flow {
        emitAll(
            unwrapAndLog(
                db.collection("supportTickets").snapshots().map { snap ->
                    snap.toObjects(SupportMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy {
                            it.createdAt?.let { ts -> ts.seconds * 1_000_000_000L + ts.nanoseconds }
                                ?: Long.MAX_VALUE
                        }
                },
                OperationType.LIST,
                "supportTickets",
                adminUid
            )
        )
    }

    fun observeAllCommissions(adminUid: String): Flow<List<CommissionRecord>> = flow {
        emitAll(
            unwrapAndLog(
                db.collection("commissions").snapshots().map { snap ->
                    snap.toObjects(CommissionRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                },
                OperationType.LIST,
                "commissions",
                adminUid
            )
        )
    }

    fun observeAllWithdrawals(adminUid: String): Flow<List<WithdrawalRequest>> = flow {
        emitAll(
            unwrapAndLog(
                db.collection("withdrawals").snapshots().map { snap ->
                    snap.toObjects(WithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.requestedAt?.seconds ?: 0L }
                },
                OperationType.LIST,
                "withdrawals",
                adminUid
            )
        )
    }

    fun observeAllDeposits(adminUid: String): Flow<List<WalletDeposit>> = flow {
        emitAll(
            unwrapAndLog(
                db.collection("walletDeposits").snapshots().map { snap ->
                    snap.toObjects(WalletDeposit::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending {
                            it.createdAt?.let { ts -> ts.seconds * 1_000_000_000L + ts.nanoseconds }
                                ?: Long.MAX_VALUE
                        }
                },
                OperationType.LIST,
                "walletDeposits",
                adminUid
            )
        )
    }

    fun observeAuditLogs(adminUid: String): Flow<List<AuditLog>> = flow {
        emitAll(
            unwrapAndLog(
                db.collection("auditLogs").snapshots().map { snap ->
                    snap.toObjects(AuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                },
                OperationType.LIST,
                "auditLogs",
                adminUid
            )
        )
    }

    private fun randomVyronCode(): String {
        val sb = StringBuilder("VYRON")
        repeat(4) {
            sb.append(codeAlphabet[secureRandom.nextInt(codeAlphabet.length)])
        }
        return sb.toString()
    }

    suspend fun verifyMembershipPayment(paymentId: String, approve: Boolean, reason: String): Result<String> {
        val (adminUid, adminEmail) = try {
            requireAdminIdentity()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val paymentRef = db.collection("membershipPayments").document(paymentId)
        return try {
            // Pre-generate candidate code and verify uniqueness inside transaction
            var candidateCode = randomVyronCode()
            repeat(5) {
                val snap = db.collection("referralCodes").document(candidateCode).get().await()
                if (snap.exists()) candidateCode = randomVyronCode()
            }

            val resultCode = db.runTransaction { tx ->
                val paySnap = tx.get(paymentRef)
                val payment = paySnap.toObject(MembershipPayment::class.java)
                    ?: throw IllegalStateException("Membership payment not found.")
                if (payment.status != "PENDING_VERIFICATION") {
                    throw IllegalStateException("Payment has already been processed (${payment.status}).")
                }

                val settingsSnap = tx.get(db.collection("adminSettings").document("referral"))
                val settings = settingsSnap.toObject(ReferralSettings::class.java) ?: ReferralSettings()

                val userRef = db.collection("users").document(payment.userId)
                val userSnap = tx.get(userRef)
                val user = userSnap.toObject(VyronUser::class.java)
                    ?: throw IllegalStateException("User profile not found.")

                val referrerUid = user.referredByUid
                val referrerRef = if (referrerUid.isNotBlank()) db.collection("users").document(referrerUid) else null
                val referrerSnap = referrerRef?.let { tx.get(it) }
                val referrerWalletRef = if (referrerUid.isNotBlank()) db.collection("wallets").document(referrerUid) else null
                val referrerWalletSnap = referrerWalletRef?.let { tx.get(it) }
                val referralRef = if (referrerUid.isNotBlank()) db.collection("referrals").document(user.uid) else null
                val referralSnap = referralRef?.let { tx.get(it) }

                val assignedCode = user.referralCode.ifBlank { candidateCode }
                val codeRef = db.collection("referralCodes").document(assignedCode)
                val existingCodeSnap = if (approve && user.referralCode.isBlank()) tx.get(codeRef) else null

                val commId = "memb_$paymentId"
                val commRef = db.collection("commissions").document(commId)
                val existingComm = if (approve && referrerUid.isNotBlank() && referrerUid != user.uid) tx.get(commRef) else null

                if (!approve) {
                    tx.update(
                        paymentRef,
                        mapOf(
                            "status" to "REJECTED",
                            "verifiedByAdminUid" to adminUid,
                            "rejectionReason" to reason.ifBlank { "Payment verification failed." },
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                    tx.update(
                        userRef,
                        mapOf(
                            "membershipStatus" to if (user.membershipStatus == "PENDING") "NONE" else user.membershipStatus,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                    tx.set(
                        userRef.collection("notifications").document(),
                        mapOf(
                            "title" to "Membership Payment Rejected",
                            "body" to (reason.ifBlank { "Your payment reference could not be verified." }),
                            "category" to "MEMBERSHIP",
                            "read" to false,
                            "createdAt" to FieldValue.serverTimestamp(),
                        )
                    )
                    tx.set(
                        db.collection("auditLogs").document(),
                        mapOf(
                            "actorUid" to adminUid,
                            "actorEmail" to adminEmail,
                            "action" to "MEMBERSHIP_PAYMENT_REJECTED",
                            "targetType" to "membershipPayments",
                            "targetId" to paymentId,
                            "reason" to reason.ifBlank { "Unverified reference" },
                            "amountPaisa" to payment.amountPaisa,
                            "createdAt" to FieldValue.serverTimestamp(),
                        )
                    )
                    return@runTransaction "REJECTED"
                }

                // Reuse existing referralCode if member already has one; otherwise assign unique code
                if (user.referralCode.isBlank()) {
                    if (existingCodeSnap?.exists() == true) {
                        throw IllegalStateException("Generated referral code collision, please retry.")
                    }
                    tx.set(
                        codeRef,
                        mapOf(
                            "ownerUid" to user.uid,
                            "ownerName" to user.name.ifBlank { "VYRON Member" },
                            "status" to "ACTIVE",
                            "createdAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }

                // Lifetime Business Membership never expires (0L = permanent Lifetime)
                val expiryMillis = 0L
                tx.update(
                    paymentRef,
                    mapOf(
                        "status" to "VERIFIED",
                        "verifiedByAdminUid" to adminUid,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                tx.update(
                    userRef,
                    mapOf(
                        "membershipStatus" to "ACTIVE",
                        "membershipExpiryMillis" to expiryMillis,
                        "referralCode" to assignedCode,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                tx.set(
                    userRef.collection("notifications").document(),
                    mapOf(
                        "title" to "Lifetime Business Membership Active!",
                        "body" to "Your VYRON Lifetime Business Membership is permanently active. Your unique code is $assignedCode.",
                        "category" to "MEMBERSHIP",
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )

                // Process Business Member Referral Commission (idempotent by memb_<paymentId>)
                if (settings.referralEnabled && settings.businessReferralEnabled &&
                    referrerUid.isNotBlank() && referrerUid != user.uid && referrerSnap?.exists() == true
                ) {
                    val referrer = referrerSnap.toObject(VyronUser::class.java)
                    if (existingComm != null && !existingComm.exists() && referrer != null && referrer.isActiveBusinessMember && !referrer.suspended) {
                        val bps = settings.membershipCommissionBps
                        val commPaisa = (payment.amountPaisa * bps) / 10_000L
                        if (commPaisa > 0L) {
                            val currentWallet = referrerWalletSnap?.toObject(Wallet::class.java) ?: Wallet(uid = referrerUid)
                            val underReview = user.fraudFlagged || referrer.fraudFlagged
                            val commStatus = if (underReview) "UNDER_REVIEW" else "PENDING"

                            tx.set(
                                commRef,
                                mapOf(
                                    "referrerUid" to referrerUid,
                                    "referredUid" to user.uid,
                                    "referredName" to user.name.ifBlank { "VYRON Member" },
                                    "transactionId" to paymentId,
                                    "referralId" to user.uid,
                                    "commissionType" to "BUSINESS_MEMBERSHIP",
                                    "serviceCategory" to "MEMBERSHIP",
                                    "eligibleAmountPaisa" to payment.amountPaisa,
                                    "commissionRateBps" to bps,
                                    "commissionAmountPaisa" to commPaisa,
                                    "status" to commStatus,
                                    "fraudReason" to if (underReview) "Account flagged for review" else "",
                                    "createdAt" to FieldValue.serverTimestamp(),
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                )
                            )

                            if (!underReview && referrerWalletRef != null) {
                                tx.set(
                                    referrerWalletRef,
                                    mapOf(
                                        "uid" to referrerUid,
                                        "availableBalancePaisa" to currentWallet.availableBalancePaisa,
                                        "pendingBalancePaisa" to (currentWallet.pendingBalancePaisa + commPaisa),
                                        "reservedWithdrawalPaisa" to currentWallet.reservedWithdrawalPaisa,
                                        "totalEarnedPaisa" to currentWallet.totalEarnedPaisa,
                                        "totalWithdrawnPaisa" to currentWallet.totalWithdrawnPaisa,
                                        "cashbackBalancePaisa" to currentWallet.cashbackBalancePaisa,
                                        "totalCashbackEarnedPaisa" to currentWallet.totalCashbackEarnedPaisa,
                                        "updatedAt" to FieldValue.serverTimestamp(),
                                    )
                                )
                                tx.set(
                                    db.collection("walletLedger").document(),
                                    mapOf(
                                        "uid" to referrerUid,
                                        "transactionId" to paymentId,
                                        "commissionId" to commId,
                                        "withdrawalId" to "",
                                        "entryType" to "COMMISSION_PENDING",
                                        "walletBucket" to "COMMISSION",
                                        "amountPaisa" to commPaisa,
                                        "note" to "Business Membership referral commission for ${user.name}",
                                        "actorUid" to adminUid,
                                        "createdAt" to FieldValue.serverTimestamp(),
                                    )
                                )
                            }

                            if (referralRef != null && referralSnap?.exists() == true) {
                                val prevRef = referralSnap.toObject(ReferralAttribution::class.java)!!
                                tx.update(
                                    referralRef,
                                    mapOf(
                                        "referralType" to "BUSINESS_MEMBER",
                                        "completedEligibleTxCount" to (prevRef.completedEligibleTxCount + 1L),
                                        "totalEligibleAmountPaisa" to (prevRef.totalEligibleAmountPaisa + payment.amountPaisa),
                                        "totalCommissionGeneratedPaisa" to (prevRef.totalCommissionGeneratedPaisa + commPaisa),
                                        "updatedAt" to FieldValue.serverTimestamp(),
                                    )
                                )
                            }

                            tx.set(
                                db.collection("users").document(referrerUid).collection("notifications").document(),
                                mapOf(
                                    "title" to "Business Member Commission Pending",
                                    "body" to "${formatBdt(commPaisa)} earned from ${user.name}'s Business Membership activation.",
                                    "category" to "COMMISSION",
                                    "read" to false,
                                    "createdAt" to FieldValue.serverTimestamp(),
                                )
                            )
                        }
                    }
                }

                tx.set(
                    db.collection("auditLogs").document(),
                    mapOf(
                        "actorUid" to adminUid,
                        "actorEmail" to adminEmail,
                        "action" to "MEMBERSHIP_VERIFIED",
                        "targetType" to "membershipPayments",
                        "targetId" to paymentId,
                        "reason" to reason.ifBlank { "Verified payment & activated $assignedCode" },
                        "amountPaisa" to payment.amountPaisa,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
                assignedCode
            }.await()
            Result.success(resultCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, paymentRef.path)
            Result.failure(e)
        }
    }

    suspend fun verifyAndProcessServiceTransaction(
        txId: String,
        targetAction: String, // "COMPLETE", "FAIL", "CANCEL", "REFUND"
        reason: String
    ): Result<Unit> {
        val (adminUid, adminEmail) = try {
            requireAdminIdentity()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val txRef = db.collection("transactions").document(txId)
        return try {
            // Query recent commissions for fraud velocity signal before transaction
            val txSnapPre = txRef.get().await()
            val txPre = txSnapPre.toObject(ServiceTransaction::class.java)
                ?: return Result.failure(IllegalStateException("Transaction not found."))
            val recentPairCount = if (txPre.referrerUid.isNotBlank()) {
                db.collection("commissions")
                    .whereEqualTo("referrerUid", txPre.referrerUid)
                    .get().await()
                    .documents.count { doc ->
                        val c = doc.toObject(CommissionRecord::class.java)
                        c?.referredUid == txPre.customerUid &&
                            ((c.createdAt?.seconds ?: 0L) > (System.currentTimeMillis() / 1000L - 86_400L))
                    }.toLong()
            } else 0L

            db.runTransaction { tx ->
                val snap = tx.get(txRef)
                val serviceTx = snap.toObject(ServiceTransaction::class.java)
                    ?: throw IllegalStateException("Transaction not found.")

                val settings = tx.get(db.collection("adminSettings").document("referral"))
                    .toObject(ReferralSettings::class.java) ?: ReferralSettings()

                val customerRef = db.collection("users").document(serviceTx.customerUid)
                val customer = tx.get(customerRef).toObject(VyronUser::class.java)
                    ?: throw IllegalStateException("Customer user not found.")
                val customerWalletRef = db.collection("wallets").document(serviceTx.customerUid)
                val customerWallet = tx.get(customerWalletRef).toObject(Wallet::class.java) ?: Wallet(uid = serviceTx.customerUid)

                val referrerUid = customer.referredByUid
                val referrerRef = if (referrerUid.isNotBlank()) db.collection("users").document(referrerUid) else null
                val referrer = referrerRef?.let { tx.get(it).toObject(VyronUser::class.java) }
                val referrerWalletRef = if (referrerUid.isNotBlank()) db.collection("wallets").document(referrerUid) else null
                val referrerWallet = referrerWalletRef?.let { tx.get(it).toObject(Wallet::class.java) ?: Wallet(uid = referrerUid) }
                val referralRef = if (referrerUid.isNotBlank()) db.collection("referrals").document(customer.uid) else null
                val referralSnap = referralRef?.let { tx.get(it) }

                val commId = "comm_$txId"
                val commRef = db.collection("commissions").document(commId)
                val existingCommSnap = tx.get(commRef)

                val cbId = "cb_$txId"
                val cbRef = db.collection("cashbacks").document(cbId)
                val existingCbSnap = tx.get(cbRef)

                when (targetAction) {
                    "FAIL", "CANCEL" -> {
                        if (serviceTx.transactionStatus == "COMPLETED" || serviceTx.transactionStatus == "REFUNDED") {
                            throw IllegalStateException("Cannot mark a ${serviceTx.transactionStatus} transaction as $targetAction; use REFUND.")
                        }
                        tx.update(
                            txRef,
                            mapOf(
                                "paymentStatus" to if (targetAction == "FAIL") "FAILED" else "PENDING",
                                "transactionStatus" to if (targetAction == "FAIL") "PENDING" else "CANCELLED",
                                "updatedAt" to FieldValue.serverTimestamp(),
                            )
                        )
                    }

                    "REFUND" -> {
                        if (serviceTx.transactionStatus == "REFUNDED") {
                            throw IllegalStateException("Transaction already refunded.")
                        }
                        tx.update(
                            txRef,
                            mapOf(
                                "paymentStatus" to "REFUNDED",
                                "transactionStatus" to "REFUNDED",
                                "updatedAt" to FieldValue.serverTimestamp(),
                            )
                        )
                        // Reverse existing commission without deleting original record
                        val existingComm = existingCommSnap.toObject(CommissionRecord::class.java)
                        val rwRef = referrerWalletRef
                        val rw = referrerWallet
                        if (existingComm != null && existingComm.status in listOf("PENDING", "APPROVED", "AVAILABLE") && rw != null && rwRef != null) {
                            val amt = existingComm.commissionAmountPaisa
                            val newPending = if (existingComm.status == "PENDING") (rw.pendingBalancePaisa - amt).coerceAtLeast(0L) else rw.pendingBalancePaisa
                            val newAvail = if (existingComm.status in listOf("APPROVED", "AVAILABLE")) (rw.availableBalancePaisa - amt).coerceAtLeast(0L) else rw.availableBalancePaisa
                            val newEarned = if (existingComm.status in listOf("APPROVED", "AVAILABLE")) (rw.totalEarnedPaisa - amt).coerceAtLeast(0L) else rw.totalEarnedPaisa

                            tx.update(
                                commRef,
                                mapOf(
                                    "status" to "REVERSED",
                                    "fraudReason" to "Reversed due to transaction refund: $reason",
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                )
                            )
                            tx.set(
                                rwRef,
                                mapOf(
                                    "uid" to referrerUid,
                                    "availableBalancePaisa" to newAvail,
                                    "pendingBalancePaisa" to newPending,
                                    "reservedWithdrawalPaisa" to rw.reservedWithdrawalPaisa,
                                    "totalEarnedPaisa" to newEarned,
                                    "totalWithdrawnPaisa" to rw.totalWithdrawnPaisa,
                                    "cashbackBalancePaisa" to rw.cashbackBalancePaisa,
                                    "totalCashbackEarnedPaisa" to rw.totalCashbackEarnedPaisa,
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                )
                            )
                            tx.set(
                                db.collection("walletLedger").document(),
                                mapOf(
                                    "uid" to referrerUid,
                                    "transactionId" to txId,
                                    "commissionId" to commId,
                                    "withdrawalId" to "",
                                    "entryType" to "COMMISSION_REVERSAL",
                                    "walletBucket" to "COMMISSION",
                                    "amountPaisa" to -amt,
                                    "note" to "Commission reversed on refund (${serviceTx.itemTitle})",
                                    "actorUid" to adminUid,
                                    "createdAt" to FieldValue.serverTimestamp(),
                                )
                            )
                            tx.set(
                                db.collection("users").document(referrerUid).collection("notifications").document(),
                                mapOf(
                                    "title" to "Commission Reversed",
                                    "body" to "${formatBdt(amt)} commission reversed due to refund on ${serviceTx.itemTitle}.",
                                    "category" to "COMMISSION",
                                    "read" to false,
                                    "createdAt" to FieldValue.serverTimestamp(),
                                )
                            )
                        }
                        // Reverse existing cashback if credited
                        val existingCb = existingCbSnap.toObject(CashbackRecord::class.java)
                        if (existingCb != null && existingCb.status == "CREDITED") {
                            tx.update(cbRef, mapOf("status" to "REVERSED"))
                            tx.set(
                                customerWalletRef,
                                mapOf(
                                    "uid" to serviceTx.customerUid,
                                    "availableBalancePaisa" to customerWallet.availableBalancePaisa,
                                    "pendingBalancePaisa" to customerWallet.pendingBalancePaisa,
                                    "reservedWithdrawalPaisa" to customerWallet.reservedWithdrawalPaisa,
                                    "totalEarnedPaisa" to customerWallet.totalEarnedPaisa,
                                    "totalWithdrawnPaisa" to customerWallet.totalWithdrawnPaisa,
                                    "cashbackBalancePaisa" to (customerWallet.cashbackBalancePaisa - existingCb.cashbackAmountPaisa).coerceAtLeast(0L),
                                    "totalCashbackEarnedPaisa" to customerWallet.totalCashbackEarnedPaisa,
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                )
                            )
                            tx.set(
                                db.collection("walletLedger").document(),
                                mapOf(
                                    "uid" to serviceTx.customerUid,
                                    "transactionId" to txId,
                                    "commissionId" to "",
                                    "withdrawalId" to "",
                                    "entryType" to "CASHBACK_REVERSAL",
                                    "walletBucket" to "CASHBACK",
                                    "amountPaisa" to -existingCb.cashbackAmountPaisa,
                                    "note" to "Cashback reversed on refund (${serviceTx.itemTitle})",
                                    "actorUid" to adminUid,
                                    "createdAt" to FieldValue.serverTimestamp(),
                                )
                            )
                        }
                    }

                    "COMPLETE" -> {
                        if (serviceTx.transactionStatus == "COMPLETED" && serviceTx.commissionProcessed && serviceTx.cashbackProcessed) {
                            throw IllegalStateException("Transaction already completed and processed.")
                        }
                        var eligibleAmount = serviceTx.subtotalPaisa
                        if (settings.includeShippingInCommission) eligibleAmount += serviceTx.shippingPaisa
                        if (settings.includeTaxInCommission) eligibleAmount += serviceTx.taxPaisa
                        if (settings.deductDiscountInCommission) eligibleAmount = (eligibleAmount - serviceTx.discountPaisa).coerceAtLeast(0L)

                        // 1. Referral Commission Calculation (integer paisa math, idempotent)
                        if (!serviceTx.commissionProcessed &&
                            !existingCommSnap.exists() &&
                            settings.referralEnabled &&
                            settings.customerReferralEnabled &&
                            referrerUid.isNotBlank() &&
                            referrerUid != serviceTx.customerUid &&
                            referrer != null &&
                            referrer.isActiveBusinessMember &&
                            !referrer.suspended &&
                            referrerWalletRef != null &&
                            referrerWallet != null
                        ) {
                            val rateBps = settings.serviceCommissionRatesBps[serviceTx.serviceCategory] ?: 0L
                            val commPaisa = (eligibleAmount * rateBps) / 10_000L
                            if (commPaisa > 0L) {
                                val velocityFlag = recentPairCount >= settings.fraudMaxDailyTxPerPair
                                val suspicious = velocityFlag || customer.fraudFlagged || referrer.fraudFlagged
                                val commStatus = if (suspicious) "UNDER_REVIEW" else "PENDING"
                                val fraudReason = if (velocityFlag) "Daily tx velocity limit (${settings.fraudMaxDailyTxPerPair}) exceeded" else if (suspicious) "Account flagged" else ""

                                tx.set(
                                    commRef,
                                    mapOf(
                                        "referrerUid" to referrerUid,
                                        "referredUid" to serviceTx.customerUid,
                                        "referredName" to customer.name.ifBlank { "VYRON Customer" },
                                        "transactionId" to txId,
                                        "referralId" to customer.uid,
                                        "commissionType" to "CUSTOMER_SERVICE",
                                        "serviceCategory" to serviceTx.serviceCategory,
                                        "eligibleAmountPaisa" to eligibleAmount,
                                        "commissionRateBps" to rateBps,
                                        "commissionAmountPaisa" to commPaisa,
                                        "status" to commStatus,
                                        "fraudReason" to fraudReason,
                                        "createdAt" to FieldValue.serverTimestamp(),
                                        "updatedAt" to FieldValue.serverTimestamp(),
                                    )
                                )

                                if (!suspicious) {
                                    tx.set(
                                        referrerWalletRef,
                                        mapOf(
                                            "uid" to referrerUid,
                                            "availableBalancePaisa" to referrerWallet.availableBalancePaisa,
                                            "pendingBalancePaisa" to (referrerWallet.pendingBalancePaisa + commPaisa),
                                            "reservedWithdrawalPaisa" to referrerWallet.reservedWithdrawalPaisa,
                                            "totalEarnedPaisa" to referrerWallet.totalEarnedPaisa,
                                            "totalWithdrawnPaisa" to referrerWallet.totalWithdrawnPaisa,
                                            "cashbackBalancePaisa" to referrerWallet.cashbackBalancePaisa,
                                            "totalCashbackEarnedPaisa" to referrerWallet.totalCashbackEarnedPaisa,
                                            "updatedAt" to FieldValue.serverTimestamp(),
                                        )
                                    )
                                    tx.set(
                                        db.collection("walletLedger").document(),
                                        mapOf(
                                            "uid" to referrerUid,
                                            "transactionId" to txId,
                                            "commissionId" to commId,
                                            "withdrawalId" to "",
                                            "entryType" to "COMMISSION_PENDING",
                                            "walletBucket" to "COMMISSION",
                                            "amountPaisa" to commPaisa,
                                            "note" to "Pending commission for ${serviceTx.itemTitle}",
                                            "actorUid" to adminUid,
                                            "createdAt" to FieldValue.serverTimestamp(),
                                        )
                                    )
                                }

                                if (referralRef != null && referralSnap?.exists() == true) {
                                    val prevRef = referralSnap.toObject(ReferralAttribution::class.java)!!
                                    tx.update(
                                        referralRef,
                                        mapOf(
                                            "completedEligibleTxCount" to (prevRef.completedEligibleTxCount + 1L),
                                            "totalEligibleAmountPaisa" to (prevRef.totalEligibleAmountPaisa + eligibleAmount),
                                            "totalCommissionGeneratedPaisa" to (prevRef.totalCommissionGeneratedPaisa + commPaisa),
                                            "status" to if (suspicious) "UNDER_REVIEW" else prevRef.status,
                                            "fraudReason" to if (suspicious) fraudReason else prevRef.fraudReason,
                                            "updatedAt" to FieldValue.serverTimestamp(),
                                        )
                                    )
                                }

                                tx.set(
                                    db.collection("users").document(referrerUid).collection("notifications").document(),
                                    mapOf(
                                        "title" to if (suspicious) "Commission Under Review" else "Referral Commission Pending",
                                        "body" to "${formatBdt(commPaisa)} from ${customer.name}'s ${serviceTx.itemTitle}.",
                                        "category" to "COMMISSION",
                                        "read" to false,
                                        "createdAt" to FieldValue.serverTimestamp(),
                                    )
                                )
                            }
                        }

                        // 2. Separate Cashback Calculation (Customer vs Business Member rates)
                        if (!serviceTx.cashbackProcessed && !existingCbSnap.exists() && eligibleAmount >= settings.cashbackMinTxPaisa) {
                            val isMemberTier = customer.isActiveBusinessMember
                            val cbRateBps = if (isMemberTier) {
                                settings.memberCashbackRatesBps[serviceTx.serviceCategory] ?: 0L
                            } else {
                                settings.customerCashbackRatesBps[serviceTx.serviceCategory] ?: 0L
                            }
                            val rawCb = (eligibleAmount * cbRateBps) / 10_000L
                            val cbAmount = if (settings.cashbackMaxPerTxPaisa > 0L) rawCb.coerceAtMost(settings.cashbackMaxPerTxPaisa) else rawCb
                            if (cbAmount > 0L) {
                                val expiresAt = System.currentTimeMillis() + (settings.cashbackExpiryDays * 86_400_000L)
                                tx.set(
                                    cbRef,
                                    mapOf(
                                        "userId" to serviceTx.customerUid,
                                        "transactionId" to txId,
                                        "serviceCategory" to serviceTx.serviceCategory,
                                        "userTier" to if (isMemberTier) "BUSINESS_MEMBER" else "CUSTOMER",
                                        "eligibleAmountPaisa" to eligibleAmount,
                                        "cashbackRateBps" to cbRateBps,
                                        "cashbackAmountPaisa" to cbAmount,
                                        "status" to "CREDITED",
                                        "expiresAtMillis" to expiresAt,
                                        "createdAt" to FieldValue.serverTimestamp(),
                                    )
                                )
                                // Note: if customer == referrer (never possible for same tx) or customer != referrer, update customer's wallet
                                val baseWallet = if (referrerUid == serviceTx.customerUid) customerWallet else customerWallet
                                tx.set(
                                    customerWalletRef,
                                    mapOf(
                                        "uid" to serviceTx.customerUid,
                                        "availableBalancePaisa" to baseWallet.availableBalancePaisa,
                                        "pendingBalancePaisa" to baseWallet.pendingBalancePaisa,
                                        "reservedWithdrawalPaisa" to baseWallet.reservedWithdrawalPaisa,
                                        "totalEarnedPaisa" to baseWallet.totalEarnedPaisa,
                                        "totalWithdrawnPaisa" to baseWallet.totalWithdrawnPaisa,
                                        "cashbackBalancePaisa" to (baseWallet.cashbackBalancePaisa + cbAmount),
                                        "totalCashbackEarnedPaisa" to (baseWallet.totalCashbackEarnedPaisa + cbAmount),
                                        "updatedAt" to FieldValue.serverTimestamp(),
                                    )
                                )
                                tx.set(
                                    db.collection("walletLedger").document(),
                                    mapOf(
                                        "uid" to serviceTx.customerUid,
                                        "transactionId" to txId,
                                        "commissionId" to "",
                                        "withdrawalId" to "",
                                        "entryType" to "CASHBACK_CREDIT",
                                        "walletBucket" to "CASHBACK",
                                        "amountPaisa" to cbAmount,
                                        "note" to "Cashback credited for ${serviceTx.itemTitle}",
                                        "actorUid" to adminUid,
                                        "createdAt" to FieldValue.serverTimestamp(),
                                    )
                                )
                                tx.set(
                                    customerRef.collection("notifications").document(),
                                    mapOf(
                                        "title" to "Cashback Credited!",
                                        "body" to "${formatBdt(cbAmount)} cashback added to your Cashback Vault for ${serviceTx.itemTitle}.",
                                        "category" to "CASHBACK",
                                        "read" to false,
                                        "createdAt" to FieldValue.serverTimestamp(),
                                    )
                                )
                            }
                        }

                        tx.update(
                            txRef,
                            mapOf(
                                "paymentStatus" to "PAID",
                                "transactionStatus" to "COMPLETED",
                                "commissionProcessed" to true,
                                "cashbackProcessed" to true,
                                "updatedAt" to FieldValue.serverTimestamp(),
                            )
                        )
                        if (!customer.hasCompletedReferralTx) {
                            tx.update(
                                customerRef,
                                mapOf(
                                    "hasCompletedReferralTx" to true,
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                )
                            )
                        }
                    }
                }

                tx.set(
                    db.collection("auditLogs").document(),
                    mapOf(
                        "actorUid" to adminUid,
                        "actorEmail" to adminEmail,
                        "action" to "TRANSACTION_$targetAction",
                        "targetType" to "transactions",
                        "targetId" to txId,
                        "reason" to reason.ifBlank { "Admin transaction processing: $targetAction" },
                        "amountPaisa" to serviceTx.transactionAmountPaisa,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, txRef.path)
            Result.failure(e)
        }
    }

    suspend fun approveCommissionToAvailable(commissionId: String, reason: String): Result<Unit> {
        val (adminUid, adminEmail) = try {
            requireAdminIdentity()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val commRef = db.collection("commissions").document(commissionId)
        return try {
            db.runTransaction { tx ->
                val comm = tx.get(commRef).toObject(CommissionRecord::class.java)
                    ?: throw IllegalStateException("Commission record not found.")
                if (comm.status != "PENDING" && comm.status != "UNDER_REVIEW") {
                    throw IllegalStateException("Commission is already ${comm.status}.")
                }
                val walletRef = db.collection("wallets").document(comm.referrerUid)
                val wallet = tx.get(walletRef).toObject(Wallet::class.java) ?: Wallet(uid = comm.referrerUid)

                val deductPending = if (comm.status == "PENDING") comm.commissionAmountPaisa else 0L
                tx.update(
                    commRef,
                    mapOf(
                        "status" to "AVAILABLE",
                        "fraudReason" to "",
                        "approvedAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                tx.set(
                    walletRef,
                    mapOf(
                        "uid" to comm.referrerUid,
                        "availableBalancePaisa" to (wallet.availableBalancePaisa + comm.commissionAmountPaisa),
                        "pendingBalancePaisa" to (wallet.pendingBalancePaisa - deductPending).coerceAtLeast(0L),
                        "reservedWithdrawalPaisa" to wallet.reservedWithdrawalPaisa,
                        "totalEarnedPaisa" to (wallet.totalEarnedPaisa + comm.commissionAmountPaisa),
                        "totalWithdrawnPaisa" to wallet.totalWithdrawnPaisa,
                        "cashbackBalancePaisa" to wallet.cashbackBalancePaisa,
                        "totalCashbackEarnedPaisa" to wallet.totalCashbackEarnedPaisa,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                tx.set(
                    db.collection("walletLedger").document(),
                    mapOf(
                        "uid" to comm.referrerUid,
                        "transactionId" to comm.transactionId,
                        "commissionId" to commissionId,
                        "withdrawalId" to "",
                        "entryType" to "COMMISSION_AVAILABLE",
                        "walletBucket" to "COMMISSION",
                        "amountPaisa" to comm.commissionAmountPaisa,
                        "note" to "Commission approved & unlocked for withdrawal",
                        "actorUid" to adminUid,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
                tx.set(
                    db.collection("users").document(comm.referrerUid).collection("notifications").document(),
                    mapOf(
                        "title" to "Commission Available for Withdrawal",
                        "body" to "${formatBdt(comm.commissionAmountPaisa)} is now available in your Commission Wallet.",
                        "category" to "COMMISSION",
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
                tx.set(
                    db.collection("auditLogs").document(),
                    mapOf(
                        "actorUid" to adminUid,
                        "actorEmail" to adminEmail,
                        "action" to "COMMISSION_APPROVED",
                        "targetType" to "commissions",
                        "targetId" to commissionId,
                        "reason" to reason.ifBlank { "Approved pending commission" },
                        "amountPaisa" to comm.commissionAmountPaisa,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, commRef.path)
            Result.failure(e)
        }
    }

    suspend fun rejectCommission(commissionId: String, reason: String): Result<Unit> {
        val (adminUid, adminEmail) = try {
            requireAdminIdentity()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val commRef = db.collection("commissions").document(commissionId)
        return try {
            db.runTransaction { tx ->
                val comm = tx.get(commRef).toObject(CommissionRecord::class.java)
                    ?: throw IllegalStateException("Commission record not found.")
                if (comm.status !in listOf("PENDING", "UNDER_REVIEW")) {
                    throw IllegalStateException("Only PENDING or UNDER_REVIEW commissions can be rejected.")
                }
                val walletRef = db.collection("wallets").document(comm.referrerUid)
                val wallet = tx.get(walletRef).toObject(Wallet::class.java) ?: Wallet(uid = comm.referrerUid)
                val deductPending = if (comm.status == "PENDING") comm.commissionAmountPaisa else 0L

                tx.update(
                    commRef,
                    mapOf(
                        "status" to "REJECTED",
                        "fraudReason" to reason.ifBlank { "Rejected by Admin" },
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                if (deductPending > 0L) {
                    tx.set(
                        walletRef,
                        mapOf(
                            "uid" to comm.referrerUid,
                            "availableBalancePaisa" to wallet.availableBalancePaisa,
                            "pendingBalancePaisa" to (wallet.pendingBalancePaisa - deductPending).coerceAtLeast(0L),
                            "reservedWithdrawalPaisa" to wallet.reservedWithdrawalPaisa,
                            "totalEarnedPaisa" to wallet.totalEarnedPaisa,
                            "totalWithdrawnPaisa" to wallet.totalWithdrawnPaisa,
                            "cashbackBalancePaisa" to wallet.cashbackBalancePaisa,
                            "totalCashbackEarnedPaisa" to wallet.totalCashbackEarnedPaisa,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }
                tx.set(
                    db.collection("auditLogs").document(),
                    mapOf(
                        "actorUid" to adminUid,
                        "actorEmail" to adminEmail,
                        "action" to "COMMISSION_REJECTED",
                        "targetType" to "commissions",
                        "targetId" to commissionId,
                        "reason" to reason.ifBlank { "Rejected by admin" },
                        "amountPaisa" to comm.commissionAmountPaisa,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, commRef.path)
            Result.failure(e)
        }
    }

    suspend fun processWithdrawalStatus(
        withdrawalId: String,
        newStatus: String, // "APPROVED" (reserves balance), "PAID", "REJECTED"
        note: String
    ): Result<Unit> {
        val (adminUid, adminEmail) = try {
            requireAdminIdentity()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val wdRef = db.collection("withdrawals").document(withdrawalId)
        return try {
            db.runTransaction { tx ->
                val wd = tx.get(wdRef).toObject(WithdrawalRequest::class.java)
                    ?: throw IllegalStateException("Withdrawal request not found.")
                val walletRef = db.collection("wallets").document(wd.uid)
                val wallet = tx.get(walletRef).toObject(Wallet::class.java) ?: Wallet(uid = wd.uid)

                var avail = wallet.availableBalancePaisa
                var reserved = wallet.reservedWithdrawalPaisa
                var withdrawn = wallet.totalWithdrawnPaisa

                when (newStatus) {
                    "APPROVED" -> {
                        if (wd.status != "PENDING" && wd.status != "PROCESSING") {
                            throw IllegalStateException("Cannot approve from ${wd.status}.")
                        }
                        if (avail < wd.amountPaisa) {
                            throw IllegalStateException("Insufficient available balance to reserve withdrawal.")
                        }
                        avail -= wd.amountPaisa
                        reserved += wd.amountPaisa
                        tx.set(
                            db.collection("walletLedger").document(),
                            mapOf(
                                "uid" to wd.uid,
                                "transactionId" to "",
                                "commissionId" to "",
                                "withdrawalId" to withdrawalId,
                                "entryType" to "WITHDRAWAL_RESERVE",
                                "walletBucket" to "COMMISSION",
                                "amountPaisa" to -wd.amountPaisa,
                                "note" to "Reserved for ${wd.paymentMethod} payout",
                                "actorUid" to adminUid,
                                "createdAt" to FieldValue.serverTimestamp(),
                            )
                        )
                    }

                    "PAID" -> {
                        if (wd.status == "PENDING" || wd.status == "PROCESSING") {
                            if (avail < wd.amountPaisa) throw IllegalStateException("Insufficient available balance.")
                            avail -= wd.amountPaisa
                        } else if (wd.status == "APPROVED") {
                            reserved = (reserved - wd.amountPaisa).coerceAtLeast(0L)
                        } else {
                            throw IllegalStateException("Cannot mark PAID from ${wd.status}.")
                        }
                        withdrawn += wd.amountPaisa
                        tx.set(
                            db.collection("walletLedger").document(),
                            mapOf(
                                "uid" to wd.uid,
                                "transactionId" to "",
                                "commissionId" to "",
                                "withdrawalId" to withdrawalId,
                                "entryType" to "WITHDRAWAL_PAID",
                                "walletBucket" to "COMMISSION",
                                "amountPaisa" to -wd.amountPaisa,
                                "note" to "Paid via ${wd.paymentMethod} (${wd.accountNumber})",
                                "actorUid" to adminUid,
                                "createdAt" to FieldValue.serverTimestamp(),
                            )
                        )
                    }

                    "REJECTED" -> {
                        if (wd.status == "APPROVED") {
                            reserved = (reserved - wd.amountPaisa).coerceAtLeast(0L)
                            avail += wd.amountPaisa
                            tx.set(
                                db.collection("walletLedger").document(),
                                mapOf(
                                    "uid" to wd.uid,
                                    "transactionId" to "",
                                    "commissionId" to "",
                                    "withdrawalId" to withdrawalId,
                                    "entryType" to "WITHDRAWAL_REJECT_REFUND",
                                    "walletBucket" to "COMMISSION",
                                    "amountPaisa" to wd.amountPaisa,
                                    "note" to "Returned reserved balance on rejection",
                                    "actorUid" to adminUid,
                                    "createdAt" to FieldValue.serverTimestamp(),
                                )
                            )
                        } else if (wd.status != "PENDING" && wd.status != "PROCESSING") {
                            throw IllegalStateException("Cannot reject from ${wd.status}.")
                        }
                    }

                    else -> throw IllegalArgumentException("Unsupported withdrawal status: $newStatus")
                }

                tx.update(
                    wdRef,
                    mapOf(
                        "status" to newStatus,
                        "adminUid" to adminUid,
                        "adminNote" to note.ifBlank { "Updated to $newStatus" },
                        "processedAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                tx.set(
                    walletRef,
                    mapOf(
                        "uid" to wd.uid,
                        "availableBalancePaisa" to avail,
                        "pendingBalancePaisa" to wallet.pendingBalancePaisa,
                        "reservedWithdrawalPaisa" to reserved,
                        "totalEarnedPaisa" to wallet.totalEarnedPaisa,
                        "totalWithdrawnPaisa" to withdrawn,
                        "cashbackBalancePaisa" to wallet.cashbackBalancePaisa,
                        "totalCashbackEarnedPaisa" to wallet.totalCashbackEarnedPaisa,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                tx.set(
                    db.collection("users").document(wd.uid).collection("notifications").document(),
                    mapOf(
                        "title" to "Withdrawal $newStatus",
                        "body" to "Your ${formatBdt(wd.amountPaisa)} ${wd.paymentMethod} withdrawal is now $newStatus.",
                        "category" to "WITHDRAWAL",
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
                tx.set(
                    db.collection("auditLogs").document(),
                    mapOf(
                        "actorUid" to adminUid,
                        "actorEmail" to adminEmail,
                        "action" to "WITHDRAWAL_$newStatus",
                        "targetType" to "withdrawals",
                        "targetId" to withdrawalId,
                        "reason" to note.ifBlank { "Withdrawal $newStatus" },
                        "amountPaisa" to wd.amountPaisa,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, wdRef.path)
            Result.failure(e)
        }
    }

    suspend fun processDepositStatus(
        depositId: String,
        approve: Boolean,
        note: String
    ): Result<Unit> {
        val (adminUid, adminEmail) = try {
            requireAdminIdentity()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val depRef = db.collection("walletDeposits").document(depositId)
        return try {
            db.runTransaction { tx ->
                val deposit = tx.get(depRef).toObject(WalletDeposit::class.java)
                    ?: throw IllegalStateException("Deposit request not found.")
                if (deposit.status != "PENDING_VERIFICATION") {
                    throw IllegalStateException("Deposit has already been processed (${deposit.status}).")
                }
                val walletRef = db.collection("wallets").document(deposit.uid)
                val wallet = tx.get(walletRef).toObject(Wallet::class.java) ?: Wallet(uid = deposit.uid)
                val nextStatus = if (approve) "VERIFIED" else "REJECTED"

                tx.update(
                    depRef,
                    mapOf(
                        "status" to nextStatus,
                        "adminUid" to adminUid,
                        "adminNote" to note.ifBlank { if (approve) "Verified & credited" else "Payment ref could not be verified" },
                        "processedAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )

                if (approve) {
                    tx.set(
                        walletRef,
                        mapOf(
                            "uid" to deposit.uid,
                            "availableBalancePaisa" to (wallet.availableBalancePaisa + deposit.amountPaisa),
                            "pendingBalancePaisa" to wallet.pendingBalancePaisa,
                            "reservedWithdrawalPaisa" to wallet.reservedWithdrawalPaisa,
                            "totalEarnedPaisa" to wallet.totalEarnedPaisa,
                            "totalWithdrawnPaisa" to wallet.totalWithdrawnPaisa,
                            "cashbackBalancePaisa" to wallet.cashbackBalancePaisa,
                            "totalCashbackEarnedPaisa" to wallet.totalCashbackEarnedPaisa,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                    tx.set(
                        db.collection("walletLedger").document(),
                        mapOf(
                            "uid" to deposit.uid,
                            "transactionId" to depositId,
                            "commissionId" to "",
                            "withdrawalId" to "",
                            "entryType" to "WALLET_DEPOSIT",
                            "walletBucket" to "COMMISSION",
                            "amountPaisa" to deposit.amountPaisa,
                            "note" to "Deposit verified via ${deposit.paymentMethod} (Ref: ${deposit.transactionRef})",
                            "actorUid" to adminUid,
                            "createdAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }

                tx.set(
                    db.collection("users").document(deposit.uid).collection("notifications").document(),
                    mapOf(
                        "title" to if (approve) "Wallet Deposit Credited" else "Wallet Deposit Rejected",
                        "body" to if (approve) {
                            "${formatBdt(deposit.amountPaisa)} added to your VYRON Digital Wallet."
                        } else {
                            note.ifBlank { "Your ${formatBdt(deposit.amountPaisa)} deposit could not be verified." }
                        },
                        "category" to "DEPOSIT",
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
                tx.set(
                    db.collection("auditLogs").document(),
                    mapOf(
                        "actorUid" to adminUid,
                        "actorEmail" to adminEmail,
                        "action" to "WALLET_DEPOSIT_$nextStatus",
                        "targetType" to "walletDeposits",
                        "targetId" to depositId,
                        "reason" to note.ifBlank { "Deposit $nextStatus" },
                        "amountPaisa" to deposit.amountPaisa,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, depRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleUserFraudSuspension(
        targetUid: String,
        suspendAccount: Boolean,
        fraudFlagged: Boolean,
        reason: String
    ): Result<Unit> {
        val (adminUid, adminEmail) = try {
            requireAdminIdentity()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val userRef = db.collection("users").document(targetUid)
        return try {
            db.runTransaction { tx ->
                val user = tx.get(userRef).toObject(VyronUser::class.java)
                    ?: throw IllegalStateException("User not found.")
                tx.update(
                    userRef,
                    mapOf(
                        "suspended" to suspendAccount,
                        "fraudFlagged" to fraudFlagged,
                        "membershipStatus" to if (suspendAccount && user.membershipStatus == "ACTIVE") "SUSPENDED" else user.membershipStatus,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                if (user.referralCode.isNotBlank()) {
                    tx.update(
                        db.collection("referralCodes").document(user.referralCode),
                        mapOf("status" to if (suspendAccount) "SUSPENDED" else "ACTIVE")
                    )
                }
                tx.set(
                    db.collection("auditLogs").document(),
                    mapOf(
                        "actorUid" to adminUid,
                        "actorEmail" to adminEmail,
                        "action" to if (suspendAccount) "ACCOUNT_SUSPENDED" else "FRAUD_FLAG_UPDATED",
                        "targetType" to "users",
                        "targetId" to targetUid,
                        "reason" to reason.ifBlank { "Admin moderation action" },
                        "amountPaisa" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            Result.failure(e)
        }
    }

    suspend fun adjustUserWallet(
        targetUid: String,
        deltaPaisa: Long,
        reason: String
    ): Result<Unit> {
        val (adminUid, adminEmail) = try {
            requireAdminIdentity()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        if (reason.trim().length < 4) {
            return Result.failure(IllegalArgumentException("A clear audit reason (min 4 chars) is required for wallet adjustments."))
        }
        val walletRef = db.collection("wallets").document(targetUid)
        return try {
            db.runTransaction { tx ->
                val wallet = tx.get(walletRef).toObject(Wallet::class.java) ?: Wallet(uid = targetUid)
                val newAvail = wallet.availableBalancePaisa + deltaPaisa
                if (newAvail < 0L) {
                    throw IllegalStateException("Resulting available balance cannot be negative.")
                }
                tx.set(
                    walletRef,
                    mapOf(
                        "uid" to targetUid,
                        "availableBalancePaisa" to newAvail,
                        "pendingBalancePaisa" to wallet.pendingBalancePaisa,
                        "reservedWithdrawalPaisa" to wallet.reservedWithdrawalPaisa,
                        "totalEarnedPaisa" to (wallet.totalEarnedPaisa + deltaPaisa.coerceAtLeast(0L)),
                        "totalWithdrawnPaisa" to wallet.totalWithdrawnPaisa,
                        "cashbackBalancePaisa" to wallet.cashbackBalancePaisa,
                        "totalCashbackEarnedPaisa" to wallet.totalCashbackEarnedPaisa,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                tx.set(
                    db.collection("walletLedger").document(),
                    mapOf(
                        "uid" to targetUid,
                        "transactionId" to "",
                        "commissionId" to "",
                        "withdrawalId" to "",
                        "entryType" to "ADMIN_ADJUSTMENT",
                        "walletBucket" to "COMMISSION",
                        "amountPaisa" to deltaPaisa,
                        "note" to reason.trim(),
                        "actorUid" to adminUid,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
                tx.set(
                    db.collection("auditLogs").document(),
                    mapOf(
                        "actorUid" to adminUid,
                        "actorEmail" to adminEmail,
                        "action" to "ADMIN_WALLET_ADJUSTMENT",
                        "targetType" to "wallets",
                        "targetId" to targetUid,
                        "reason" to reason.trim(),
                        "amountPaisa" to deltaPaisa,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, walletRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveReferralSettings(settings: ReferralSettings): Result<Unit> {
        val (adminUid, adminEmail) = try {
            requireAdminIdentity()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val docRef = db.collection("adminSettings").document("referral")
        return try {
            val payload = mapOf(
                "referralEnabled" to settings.referralEnabled,
                "customerReferralEnabled" to settings.customerReferralEnabled,
                "businessReferralEnabled" to settings.businessReferralEnabled,
                "membershipPricePaisa" to settings.membershipPricePaisa.coerceAtLeast(0L),
                "membershipDurationDays" to settings.membershipDurationDays.coerceAtLeast(0L),
                "membershipBenefits" to settings.membershipBenefits.take(12),
                "referralBaseUrl" to settings.referralBaseUrl.trim().take(200),
                "membershipCommissionBps" to settings.membershipCommissionBps.coerceIn(0L, 10000L),
                "serviceCommissionRatesBps" to settings.serviceCommissionRatesBps,
                "customerCashbackRatesBps" to settings.customerCashbackRatesBps,
                "memberCashbackRatesBps" to settings.memberCashbackRatesBps,
                "cashbackMinTxPaisa" to settings.cashbackMinTxPaisa.coerceAtLeast(0L),
                "cashbackMaxPerTxPaisa" to settings.cashbackMaxPerTxPaisa.coerceAtLeast(0L),
                "cashbackExpiryDays" to settings.cashbackExpiryDays.coerceAtLeast(1L),
                "minimumWithdrawalPaisa" to settings.minimumWithdrawalPaisa.coerceAtLeast(0L),
                "maxWithdrawalPerDayPaisa" to settings.maxWithdrawalPerDayPaisa.coerceAtLeast(0L),
                "commissionApprovalHours" to settings.commissionApprovalHours.coerceAtLeast(0L),
                "includeShippingInCommission" to settings.includeShippingInCommission,
                "includeTaxInCommission" to settings.includeTaxInCommission,
                "deductDiscountInCommission" to settings.deductDiscountInCommission,
                "enabledWithdrawalMethods" to settings.enabledWithdrawalMethods.take(10),
                "fraudMaxDailyTxPerPair" to settings.fraudMaxDailyTxPerPair.coerceAtLeast(1L),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            db.collection("auditLogs").document().set(
                mapOf(
                    "actorUid" to adminUid,
                    "actorEmail" to adminEmail,
                    "action" to "SETTINGS_UPDATED",
                    "targetType" to "adminSettings",
                    "targetId" to "referral",
                    "reason" to "Super Admin updated referral, commission, cashback & withdrawal rules",
                    "amountPaisa" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun savePublicServiceAccessRules(rules: Map<String, String>): Result<Unit> {
        val (adminUid, adminEmail) = try {
            requireAdminIdentity()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val docRef = db.collection("publicCatalog").document("services")
        return try {
            val sanitized = rules.mapValues { (_, v) ->
                if (v == "PUBLIC") "PUBLIC" else "ACCOUNT_REQUIRED"
            }
            docRef.set(
                mapOf(
                    "accessRules" to sanitized,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            db.collection("auditLogs").document().set(
                mapOf(
                    "actorUid" to adminUid,
                    "actorEmail" to adminEmail,
                    "action" to "SERVICE_ACCESS_UPDATED",
                    "targetType" to "publicCatalog",
                    "targetId" to "services",
                    "reason" to "Super Admin updated public vs account-required service access settings",
                    "amountPaisa" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveBrandConfig(config: BrandConfig): Result<Unit> {
        val (adminUid, adminEmail) = try {
            requireAdminIdentity()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val docRef = db.collection("publicCatalog").document("branding")
        return try {
            docRef.set(
                mapOf(
                    "logoUrl" to config.logoUrl.trim().take(350_000),
                    "brandName" to config.brandName.trim().ifBlank { "VYRON" }.take(60),
                    "tagline" to config.tagline.trim().take(140),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            db.collection("auditLogs").document().set(
                mapOf(
                    "actorUid" to adminUid,
                    "actorEmail" to adminEmail,
                    "action" to "BRAND_LOGO_UPDATED",
                    "targetType" to "publicCatalog",
                    "targetId" to "branding",
                    "reason" to "Admin updated official VYRON logo/branding",
                    "amountPaisa" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveHeroBannerConfig(config: HeroBannerConfig): Result<Unit> {
        val (adminUid, adminEmail) = try {
            requireAdminIdentity()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val cleanTitle = config.title.trim().take(100)
        if (cleanTitle.isEmpty()) return Result.failure(IllegalArgumentException("Banner title cannot be empty."))
        val docRef = db.collection("publicCatalog").document("heroBanner")
        return try {
            docRef.set(
                mapOf(
                    "title" to cleanTitle,
                    "subtitle" to config.subtitle.trim().take(160),
                    "buttonText" to config.buttonText.trim().ifBlank { "Explore Now" }.take(40),
                    "imageUrl" to config.imageUrl.trim().take(350_000),
                    "isVisible" to config.isVisible,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            db.collection("auditLogs").document().set(
                mapOf(
                    "actorUid" to adminUid,
                    "actorEmail" to adminEmail,
                    "action" to "HERO_BANNER_UPDATED",
                    "targetType" to "publicCatalog",
                    "targetId" to "heroBanner",
                    "reason" to "Admin updated homepage banner (${cleanTitle.take(40)})",
                    "amountPaisa" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    private fun productPayloadMap(item: ServiceCatalogItem, id: String, active: Boolean, sortOrder: Long): Map<String, Any> {
        val urls = item.imageUrls.filter { it.isNotBlank() }.take(5)
        return mapOf(
            "id" to id,
            "title" to item.title.trim().ifBlank { "VYRON Product" }.take(120),
            "subtitle" to item.subtitle.trim().take(140),
            "description" to item.description.trim().take(1000),
            "shopCategory" to item.shopCategory.trim().ifBlank { "Electronics" }.take(40),
            "pricePaisa" to item.pricePaisa.coerceAtLeast(100L),
            "shippingPaisa" to item.shippingPaisa.coerceAtLeast(0L),
            "rating" to item.rating.toDouble().coerceIn(0.0, 5.0),
            "stockCount" to item.stockCount.toLong().coerceAtLeast(0L),
            "imageUrls" to urls,
            "bannerUrl" to item.bannerUrl.trim().take(350_000),
            "tintHex" to item.tintHex.ifBlank { "#D81B60" }.take(16),
            "iconKey" to item.iconKey.ifBlank { "SHOPPING" }.take(40),
            "notePlaceholder" to item.notePlaceholder.trim().take(160),
            "active" to active,
            "sortOrder" to sortOrder.coerceAtLeast(0L),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
    }

    suspend fun upsertCatalogProduct(item: ServiceCatalogItem, active: Boolean = true): Result<Unit> {
        val (adminUid, adminEmail) = try {
            requireAdminIdentity()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val cleanId = item.id.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "").ifBlank {
            "prod_${System.currentTimeMillis()}"
        }.take(64)
        val col = db.collection("catalogProducts")
        return try {
            val existing = col.get().await()
            val batch = db.batch()
            if (existing.isEmpty) {
                vyronDefaultShopProducts.forEachIndexed { idx, def ->
                    if (def.id != cleanId) {
                        batch.set(col.document(def.id), productPayloadMap(def, def.id, active = true, sortOrder = (idx + 1).toLong()))
                    }
                }
            }
            val sortOrder = if (item.sortOrder > 0L) item.sortOrder else (existing.size() + 1L)
            batch.set(col.document(cleanId), productPayloadMap(item, cleanId, active = active, sortOrder = sortOrder))
            batch.set(
                db.collection("auditLogs").document(),
                mapOf(
                    "actorUid" to adminUid,
                    "actorEmail" to adminEmail,
                    "action" to "CATALOG_PRODUCT_SAVED",
                    "targetType" to "catalogProducts",
                    "targetId" to cleanId,
                    "reason" to "Admin saved product: ${item.title.take(60)}",
                    "amountPaisa" to item.pricePaisa,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "catalogProducts/$cleanId")
            Result.failure(e)
        }
    }

    suspend fun deleteCatalogProduct(productId: String): Result<Unit> {
        val (adminUid, adminEmail) = try {
            requireAdminIdentity()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val col = db.collection("catalogProducts")
        return try {
            val existing = col.get().await()
            val batch = db.batch()
            if (existing.isEmpty) {
                vyronDefaultShopProducts.forEachIndexed { idx, def ->
                    if (def.id != productId) {
                        batch.set(col.document(def.id), productPayloadMap(def, def.id, active = true, sortOrder = (idx + 1).toLong()))
                    }
                }
            } else {
                batch.delete(col.document(productId))
            }
            batch.set(
                db.collection("auditLogs").document(),
                mapOf(
                    "actorUid" to adminUid,
                    "actorEmail" to adminEmail,
                    "action" to "CATALOG_PRODUCT_DELETED",
                    "targetType" to "catalogProducts",
                    "targetId" to productId,
                    "reason" to "Admin deleted product $productId",
                    "amountPaisa" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "catalogProducts/$productId")
            Result.failure(e)
        }
    }

    private fun servicePayloadMap(item: ServiceCatalogItem, id: String, accessLevel: String, active: Boolean, sortOrder: Long): Map<String, Any> {
        val validCategory = if (item.category in listOf("MOBILE_RECHARGE", "INTERNET_PACK", "DIGITAL_SERVICE", "ECOMMERCE", "RESTAURANT", "OTHER")) {
            item.category
        } else "OTHER"
        val validAccess = if (accessLevel == "PUBLIC") "PUBLIC" else "ACCOUNT_REQUIRED"
        return mapOf(
            "id" to id,
            "title" to item.title.trim().ifBlank { "VYRON Service" }.take(100),
            "banglaTitle" to item.banglaTitle.trim().ifBlank { item.title }.take(100),
            "subtitle" to item.subtitle.trim().take(140),
            "description" to item.description.trim().take(1000),
            "serviceCategory" to validCategory,
            "pricePaisa" to item.pricePaisa.coerceAtLeast(0L),
            "shippingPaisa" to item.shippingPaisa.coerceAtLeast(0L),
            "imageUrl" to item.imageUrl.trim().take(350_000),
            "bannerUrl" to item.bannerUrl.trim().take(350_000),
            "iconKey" to item.iconKey.ifBlank { "APPS" }.take(40),
            "tintHex" to item.tintHex.ifBlank { "#D81B60" }.take(16),
            "notePlaceholder" to item.notePlaceholder.trim().take(160),
            "accessLevel" to validAccess,
            "popular" to item.popular,
            "active" to active,
            "sortOrder" to sortOrder.coerceAtLeast(0L),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
    }

    suspend fun upsertCatalogService(item: ServiceCatalogItem, accessLevel: String, active: Boolean = true): Result<Unit> {
        val (adminUid, adminEmail) = try {
            requireAdminIdentity()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val cleanId = item.id.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "").ifBlank {
            "svc_${System.currentTimeMillis()}"
        }.take(64)
        val col = db.collection("catalogServices")
        return try {
            val existing = col.get().await()
            val batch = db.batch()
            if (existing.isEmpty) {
                vyronDefaultTwelveServices.forEachIndexed { idx, def ->
                    if (def.id != cleanId) {
                        val defAccess = defaultServiceAccessRules[def.id] ?: def.defaultAccessLevel
                        batch.set(col.document(def.id), servicePayloadMap(def, def.id, defAccess, active = true, sortOrder = (idx + 1).toLong()))
                    }
                }
            }
            val sortOrder = if (item.sortOrder > 0L) item.sortOrder else (existing.size() + 1L)
            batch.set(col.document(cleanId), servicePayloadMap(item, cleanId, accessLevel, active = active, sortOrder = sortOrder))
            batch.set(
                db.collection("auditLogs").document(),
                mapOf(
                    "actorUid" to adminUid,
                    "actorEmail" to adminEmail,
                    "action" to "CATALOG_SERVICE_SAVED",
                    "targetType" to "catalogServices",
                    "targetId" to cleanId,
                    "reason" to "Admin saved service: ${item.title.take(60)}",
                    "amountPaisa" to item.pricePaisa,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "catalogServices/$cleanId")
            Result.failure(e)
        }
    }

    suspend fun deleteCatalogService(serviceId: String): Result<Unit> {
        val (adminUid, adminEmail) = try {
            requireAdminIdentity()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val col = db.collection("catalogServices")
        return try {
            val existing = col.get().await()
            val batch = db.batch()
            if (existing.isEmpty) {
                vyronDefaultTwelveServices.forEachIndexed { idx, def ->
                    if (def.id != serviceId) {
                        val defAccess = defaultServiceAccessRules[def.id] ?: def.defaultAccessLevel
                        batch.set(col.document(def.id), servicePayloadMap(def, def.id, defAccess, active = true, sortOrder = (idx + 1).toLong()))
                    }
                }
            } else {
                batch.delete(col.document(serviceId))
            }
            batch.set(
                db.collection("auditLogs").document(),
                mapOf(
                    "actorUid" to adminUid,
                    "actorEmail" to adminEmail,
                    "action" to "CATALOG_SERVICE_DELETED",
                    "targetType" to "catalogServices",
                    "targetId" to serviceId,
                    "reason" to "Admin deleted service $serviceId",
                    "amountPaisa" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "catalogServices/$serviceId")
            Result.failure(e)
        }
    }

    suspend fun replyToSupportTicket(
        targetUserId: String,
        targetUserName: String,
        message: String
    ): Result<Unit> {
        try {
            requireAdminIdentity()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val cleanUid = targetUserId.trim()
        val cleanMsg = message.trim().take(500)
        if (cleanUid.isEmpty() || cleanMsg.isEmpty()) {
            return Result.failure(IllegalArgumentException("Target user and reply message are required."))
        }
        val safeName = targetUserName.trim().ifBlank { "VYRON User" }.take(100)
        val ticketRef = db.collection("supportTickets").document()
        return try {
            val batch = db.batch()
            batch.set(
                ticketRef,
                mapOf(
                    "userId" to cleanUid,
                    "userName" to safeName,
                    "message" to cleanMsg,
                    "senderRole" to "SUPPORT",
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.set(
                db.collection("users").document(cleanUid).collection("notifications").document(),
                mapOf(
                    "title" to "New Support Reply",
                    "body" to cleanMsg.take(200),
                    "category" to "SUPPORT",
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ticketRef.path)
            Result.failure(e)
        }
    }
}
