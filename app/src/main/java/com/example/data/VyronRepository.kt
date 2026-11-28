package com.example.data

import android.content.Context
import com.example.R
import com.example.model.AppNotification
import com.example.model.BrandConfig
import com.example.model.CashbackRecord
import com.example.model.CatalogProduct
import com.example.model.CatalogService
import com.example.model.CommissionRecord
import com.example.model.HeroBannerConfig
import com.example.model.MembershipPayment
import com.example.model.PublicCatalogDoc
import com.example.model.ReferralAttribution
import com.example.model.ReferralCodeEntry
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
import com.example.model.maskBdPhone
import com.example.model.toServiceCatalogItem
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
import java.util.Locale

class VyronRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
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

    fun observeUser(uid: String): Flow<VyronUser?> = flow {
        val path = "users/$uid"
        emitAll(
            unwrapAndLog(
                db.collection("users").document(uid)
                    .snapshots()
                    .map { snap ->
                        if (!snap.exists()) null
                        else snap.toObject(VyronUser::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    },
                OperationType.GET,
                path,
                uid
            )
        )
    }

    fun observeAdminSettings(uid: String): Flow<ReferralSettings> = flow {
        val path = "adminSettings/referral"
        emitAll(
            unwrapAndLog(
                db.collection("adminSettings").document("referral")
                    .snapshots()
                    .map { snap ->
                        if (!snap.exists()) ReferralSettings()
                        else snap.toObject(ReferralSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: ReferralSettings()
                    },
                OperationType.GET,
                path,
                uid
            )
        )
    }

    fun observePublicServiceAccess(): Flow<Map<String, String>> = flow {
        emitAll(
            db.collection("publicCatalog").document("services")
                .snapshots()
                .map { snap ->
                    val doc = if (snap.exists()) {
                        snap.toObject(PublicCatalogDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                    val merged = defaultServiceAccessRules.toMutableMap()
                    doc?.accessRules?.forEach { (k, v) ->
                        if (v == "PUBLIC" || v == "ACCOUNT_REQUIRED") {
                            merged[k] = v
                        }
                    }
                    merged.toMap()
                }
                .catch { error ->
                    if (error is CancellationException) throw error
                    emit(defaultServiceAccessRules)
                }
        )
    }

    fun observeBrandConfig(): Flow<BrandConfig> = flow {
        emitAll(
            db.collection("publicCatalog").document("branding")
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) BrandConfig()
                    else snap.toObject(BrandConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: BrandConfig()
                }
                .catch { error ->
                    if (error is CancellationException) throw error
                    emit(BrandConfig())
                }
        )
    }

    fun observeHeroBannerConfig(): Flow<HeroBannerConfig> = flow {
        emitAll(
            db.collection("publicCatalog").document("heroBanner")
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) HeroBannerConfig()
                    else snap.toObject(HeroBannerConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: HeroBannerConfig()
                }
                .catch { error ->
                    if (error is CancellationException) throw error
                    emit(HeroBannerConfig())
                }
        )
    }

    fun observeCatalogProducts(): Flow<List<ServiceCatalogItem>> = flow {
        emitAll(
            db.collection("catalogProducts")
                .snapshots()
                .map { snap ->
                    if (snap.isEmpty) {
                        vyronDefaultShopProducts
                    } else {
                        snap.toObjects(CatalogProduct::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .filter { it.active }
                            .sortedWith(compareBy<CatalogProduct> { it.sortOrder }.thenBy { it.title })
                            .map { it.toServiceCatalogItem() }
                    }
                }
                .catch { error ->
                    if (error is CancellationException) throw error
                    emit(vyronDefaultShopProducts)
                }
        )
    }

    fun observeCatalogServices(): Flow<List<ServiceCatalogItem>> = flow {
        emitAll(
            db.collection("catalogServices")
                .snapshots()
                .map { snap ->
                    if (snap.isEmpty) {
                        vyronDefaultTwelveServices
                    } else {
                        snap.toObjects(CatalogService::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .filter { it.active }
                            .sortedWith(compareBy<CatalogService> { it.sortOrder }.thenBy { it.title })
                            .map { it.toServiceCatalogItem() }
                    }
                }
                .catch { error ->
                    if (error is CancellationException) throw error
                    emit(vyronDefaultTwelveServices)
                }
        )
    }

    fun observeWallet(uid: String): Flow<Wallet> = flow {
        val path = "wallets/$uid"
        emitAll(
            unwrapAndLog(
                db.collection("wallets").document(uid)
                    .snapshots()
                    .map { snap ->
                        if (!snap.exists()) Wallet(id = uid, uid = uid)
                        else snap.toObject(Wallet::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: Wallet(id = uid, uid = uid)
                    },
                OperationType.GET,
                path,
                uid
            )
        )
    }

    fun observeReferrals(uid: String): Flow<List<ReferralAttribution>> = flow {
        val path = "referrals"
        emitAll(
            unwrapAndLog(
                db.collection("referrals")
                    .whereEqualTo("referrerUid", uid)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(ReferralAttribution::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    },
                OperationType.LIST,
                path,
                uid
            )
        )
    }

    fun observeCommissions(uid: String): Flow<List<CommissionRecord>> = flow {
        val path = "commissions"
        emitAll(
            unwrapAndLog(
                db.collection("commissions")
                    .whereEqualTo("referrerUid", uid)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(CommissionRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    },
                OperationType.LIST,
                path,
                uid
            )
        )
    }

    fun observeCashbacks(uid: String): Flow<List<CashbackRecord>> = flow {
        val path = "cashbacks"
        emitAll(
            unwrapAndLog(
                db.collection("cashbacks")
                    .whereEqualTo("userId", uid)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(CashbackRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending {
                                it.createdAt?.let { ts -> ts.seconds * 1_000_000_000L + ts.nanoseconds }
                                    ?: Long.MAX_VALUE
                            }
                    },
                OperationType.LIST,
                path,
                uid
            )
        )
    }

    fun observeWalletLedger(uid: String): Flow<List<WalletLedgerEntry>> = flow {
        val path = "walletLedger"
        emitAll(
            unwrapAndLog(
                db.collection("walletLedger")
                    .whereEqualTo("uid", uid)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(WalletLedgerEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    },
                OperationType.LIST,
                path,
                uid
            )
        )
    }

    fun observeWithdrawals(uid: String): Flow<List<WithdrawalRequest>> = flow {
        val path = "withdrawals"
        emitAll(
            unwrapAndLog(
                db.collection("withdrawals")
                    .whereEqualTo("uid", uid)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(WithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.requestedAt?.seconds ?: 0L }
                    },
                OperationType.LIST,
                path,
                uid
            )
        )
    }

    fun observeDeposits(uid: String): Flow<List<WalletDeposit>> = flow {
        val path = "walletDeposits"
        emitAll(
            unwrapAndLog(
                db.collection("walletDeposits")
                    .whereEqualTo("uid", uid)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(WalletDeposit::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending {
                                it.createdAt?.let { ts -> ts.seconds * 1_000_000_000L + ts.nanoseconds }
                                    ?: Long.MAX_VALUE
                            }
                    },
                OperationType.LIST,
                path,
                uid
            )
        )
    }

    fun observeMembershipPayments(uid: String): Flow<List<MembershipPayment>> = flow {
        val path = "membershipPayments"
        emitAll(
            unwrapAndLog(
                db.collection("membershipPayments")
                    .whereEqualTo("userId", uid)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(MembershipPayment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    },
                OperationType.LIST,
                path,
                uid
            )
        )
    }

    fun observeMyTransactions(uid: String): Flow<List<ServiceTransaction>> = flow {
        val path = "transactions"
        emitAll(
            unwrapAndLog(
                db.collection("transactions")
                    .whereEqualTo("customerUid", uid)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(ServiceTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending {
                                it.createdAt?.let { ts -> ts.seconds * 1_000_000_000L + ts.nanoseconds }
                                    ?: Long.MAX_VALUE
                            }
                    },
                OperationType.LIST,
                path,
                uid
            )
        )
    }

    fun observeNotifications(uid: String): Flow<List<AppNotification>> = flow {
        val path = "users/$uid/notifications"
        emitAll(
            unwrapAndLog(
                db.collection("users").document(uid).collection("notifications")
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    },
                OperationType.LIST,
                path,
                uid
            )
        )
    }

    fun observeSupportMessages(uid: String): Flow<List<SupportMessage>> = flow {
        val path = "supportTickets"
        emitAll(
            unwrapAndLog(
                db.collection("supportTickets")
                    .whereEqualTo("userId", uid)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(SupportMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedBy {
                                it.createdAt?.let { ts -> ts.seconds * 1_000_000_000L + ts.nanoseconds }
                                    ?: Long.MAX_VALUE
                            }
                    },
                OperationType.LIST,
                path,
                uid
            )
        )
    }

    suspend fun validateReferralCode(rawCode: String, currentUid: String): Result<ReferralCodeEntry> {
        val normalized = rawCode.trim().uppercase(Locale.US)
        if (normalized.length < 4 || normalized.length > 20 || !normalized.matches(Regex("^[A-Z0-9_\\-]+$"))) {
            return Result.failure(IllegalArgumentException("Referral code format is invalid."))
        }
        val path = "referralCodes/$normalized"
        return try {
            val snap = db.collection("referralCodes").document(normalized).get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalArgumentException("Referral code '$normalized' was not found."))
            }
            val entry = snap.toObject(ReferralCodeEntry::class.java)
                ?: return Result.failure(IllegalArgumentException("Invalid referral code data."))
            if (entry.status != "ACTIVE") {
                return Result.failure(IllegalArgumentException("This referral code is currently suspended."))
            }
            if (entry.ownerUid == currentUid) {
                return Result.failure(IllegalArgumentException("Self-referral is not permitted."))
            }
            Result.success(entry.copy(code = normalized))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun completeOnboarding(
        name: String,
        email: String,
        phone: String,
        phoneConsentToReferrer: Boolean,
        optionalReferralCode: String,
        preferredLanguage: String,
        preferredTheme: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Please sign in with Google first."))
        val cleanName = name.trim().take(100)
        if (cleanName.isEmpty()) {
            return Result.failure(IllegalArgumentException("Full name is required."))
        }
        val cleanPhone = phone.trim().take(20)
        if (cleanPhone.length < 6) {
            return Result.failure(IllegalArgumentException("Please enter a valid Bangladesh mobile number."))
        }
        val masked = maskBdPhone(cleanPhone)
        val normalizedCode = optionalReferralCode.trim().uppercase(Locale.US)
        var referrerUid = ""
        var locked = false

        if (normalizedCode.isNotEmpty()) {
            val validated = validateReferralCode(normalizedCode, uid).getOrElse {
                return Result.failure(it)
            }
            referrerUid = validated.ownerUid
            locked = true
        }

        val userPath = "users/$uid"
        return try {
            val batch = db.batch()
            val userRef = db.collection("users").document(uid)
            val walletRef = db.collection("wallets").document(uid)

            val userPayload = mapOf(
                "uid" to uid,
                "name" to cleanName,
                "email" to email.trim().take(150),
                "phone" to cleanPhone,
                "maskedPhone" to masked,
                "phoneConsentToReferrer" to phoneConsentToReferrer,
                "role" to "USER",
                "membershipStatus" to "NONE",
                "membershipExpiryMillis" to 0L,
                "referralCode" to "",
                "referredByUid" to referrerUid,
                "referredByCode" to normalizedCode,
                "referralAttributionLocked" to locked,
                "hasCompletedReferralTx" to false,
                "fraudFlagged" to false,
                "suspended" to false,
                "preferredLanguage" to preferredLanguage,
                "preferredTheme" to preferredTheme,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            batch.set(userRef, userPayload)

            val walletPayload = mapOf(
                "uid" to uid,
                "availableBalancePaisa" to 0L,
                "pendingBalancePaisa" to 0L,
                "reservedWithdrawalPaisa" to 0L,
                "totalEarnedPaisa" to 0L,
                "totalWithdrawnPaisa" to 0L,
                "cashbackBalancePaisa" to 0L,
                "totalCashbackEarnedPaisa" to 0L,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            batch.set(walletRef, walletPayload)

            if (locked && referrerUid.isNotEmpty()) {
                val referralRef = db.collection("referrals").document(uid)
                val referralPayload = mapOf(
                    "referrerUid" to referrerUid,
                    "referredUid" to uid,
                    "referredName" to cleanName,
                    "maskedPhone" to masked,
                    "consentedPhone" to if (phoneConsentToReferrer) cleanPhone else "",
                    "phoneShared" to phoneConsentToReferrer,
                    "referralCode" to normalizedCode,
                    "referralType" to "CUSTOMER",
                    "status" to "ACTIVE",
                    "completedEligibleTxCount" to 0L,
                    "totalEligibleAmountPaisa" to 0L,
                    "totalCommissionGeneratedPaisa" to 0L,
                    "fraudReason" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                batch.set(referralRef, referralPayload)

                val selfNotifRef = userRef.collection("notifications").document()
                batch.set(
                    selfNotifRef,
                    mapOf(
                        "title" to "Referral Attribution Confirmed",
                        "body" to "Your account is permanently linked to referral code $normalizedCode.",
                        "category" to "REFERRAL",
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, userPath)
            Result.failure(e)
        }
    }

    private fun nextVyronReferralCode(): String {
        val alphabet = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ"
        val rng = SecureRandom()
        val suffix = buildString {
            repeat(6) {
                append(alphabet[rng.nextInt(alphabet.length)])
            }
        }
        return "VYRON$suffix"
    }

    suspend fun generateUniqueReferralCode(user: VyronUser): Result<String> {
        val uid = requireUserId()
        if (user.suspended) {
            return Result.failure(IllegalStateException("Account is suspended. Cannot generate referral code."))
        }
        if (user.referralCode.isNotBlank()) {
            return Result.success(user.referralCode)
        }
        val userPath = "users/$uid"
        return try {
            val userSnap = db.collection("users").document(uid).get().await()
            val existingCode = userSnap.getString("referralCode").orEmpty()
            if (existingCode.isNotBlank()) {
                return Result.success(existingCode)
            }

            var candidate = nextVyronReferralCode()
            var available = false
            for (attempt in 0 until 6) {
                val snap = db.collection("referralCodes").document(candidate).get().await()
                if (!snap.exists()) {
                    available = true
                    break
                }
                candidate = nextVyronReferralCode()
            }
            if (!available) {
                return Result.failure(IllegalStateException("Could not reserve a unique referral code. Please try again."))
            }

            val safeOwnerName = user.name.trim().ifBlank { "VYRON Member" }.take(100)
            val batch = db.batch()
            val codeRef = db.collection("referralCodes").document(candidate)
            val userRef = db.collection("users").document(uid)

            batch.set(
                codeRef,
                mapOf(
                    "ownerUid" to uid,
                    "ownerName" to safeOwnerName,
                    "status" to "ACTIVE",
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.update(
                userRef,
                mapOf(
                    "referralCode" to candidate,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.set(
                userRef.collection("notifications").document(),
                mapOf(
                    "title" to "Unique Referral Code Ready",
                    "body" to "Your referral code $candidate is now active in Firestore. Share it to invite friends!",
                    "category" to "REFERRAL",
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(candidate)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userPath)
            Result.failure(e)
        }
    }

    suspend fun bindReferralCodeLater(user: VyronUser, rawCode: String): Result<Unit> {
        val uid = requireUserId()
        if (user.referralAttributionLocked) {
            return Result.failure(IllegalStateException("Referral attribution is already permanently locked."))
        }
        if (user.membershipStatus == "ACTIVE" || user.hasCompletedReferralTx) {
            return Result.failure(IllegalStateException("Referral code can only be added before Business Membership activation or first eligible transaction."))
        }
        val normalizedCode = rawCode.trim().uppercase(Locale.US)
        val validated = validateReferralCode(normalizedCode, uid).getOrElse {
            return Result.failure(it)
        }

        val path = "users/$uid"
        return try {
            val batch = db.batch()
            val userRef = db.collection("users").document(uid)
            batch.update(
                userRef,
                mapOf(
                    "referredByUid" to validated.ownerUid,
                    "referredByCode" to normalizedCode,
                    "referralAttributionLocked" to true,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            val referralRef = db.collection("referrals").document(uid)
            batch.set(
                referralRef,
                mapOf(
                    "referrerUid" to validated.ownerUid,
                    "referredUid" to uid,
                    "referredName" to user.name.ifBlank { "VYRON User" },
                    "maskedPhone" to user.maskedPhone.ifBlank { maskBdPhone(user.phone) },
                    "consentedPhone" to if (user.phoneConsentToReferrer) user.phone else "",
                    "phoneShared" to user.phoneConsentToReferrer,
                    "referralCode" to normalizedCode,
                    "referralType" to "CUSTOMER",
                    "status" to "ACTIVE",
                    "completedEligibleTxCount" to 0L,
                    "totalEligibleAmountPaisa" to 0L,
                    "totalCommissionGeneratedPaisa" to 0L,
                    "fraudReason" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfilePreferences(
        user: VyronUser,
        name: String,
        phone: String,
        phoneConsentToReferrer: Boolean,
        preferredLanguage: String,
        preferredTheme: String
    ): Result<Unit> {
        val uid = requireUserId()
        val cleanName = name.trim().take(100)
        if (cleanName.isEmpty()) return Result.failure(IllegalArgumentException("Name cannot be empty."))
        val cleanPhone = phone.trim().take(20)
        val masked = maskBdPhone(cleanPhone)
        val path = "users/$uid"
        return try {
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "name" to cleanName,
                    "phone" to cleanPhone,
                    "maskedPhone" to masked,
                    "phoneConsentToReferrer" to phoneConsentToReferrer,
                    "preferredLanguage" to preferredLanguage,
                    "preferredTheme" to preferredTheme,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            if (user.referralAttributionLocked && user.referredByUid.isNotBlank()) {
                val referralRef = db.collection("referrals").document(uid)
                val refSnap = referralRef.get().await()
                if (refSnap.exists()) {
                    batch.update(
                        referralRef,
                        mapOf(
                            "referredName" to cleanName,
                            "maskedPhone" to masked,
                            "consentedPhone" to if (phoneConsentToReferrer) cleanPhone else "",
                            "phoneShared" to phoneConsentToReferrer,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitMembershipPayment(
        user: VyronUser,
        settings: ReferralSettings,
        paymentMethod: String,
        transactionRef: String,
        payerAccount: String
    ): Result<Unit> {
        val uid = requireUserId()
        val cleanRef = transactionRef.trim().take(80)
        val cleanAccount = payerAccount.trim().take(60)
        if (cleanRef.length < 4) {
            return Result.failure(IllegalArgumentException("Enter a valid payment transaction reference (min 4 chars)."))
        }
        if (cleanAccount.length < 4) {
            return Result.failure(IllegalArgumentException("Enter the sender account or mobile number."))
        }
        val docRef = db.collection("membershipPayments").document()
        return try {
            val payload = mapOf(
                "userId" to uid,
                "userName" to user.name.ifBlank { "VYRON User" },
                "amountPaisa" to settings.membershipPricePaisa,
                "durationDays" to 0L,
                "paymentMethod" to paymentMethod,
                "transactionRef" to cleanRef,
                "payerAccount" to cleanAccount,
                "status" to "PENDING_VERIFICATION",
                "referrerUid" to user.referredByUid,
                "verifiedByAdminUid" to "",
                "rejectionReason" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun createServiceTransaction(
        user: VyronUser,
        serviceCategory: String,
        itemTitle: String,
        subtotalPaisa: Long,
        shippingPaisa: Long,
        taxPaisa: Long,
        discountPaisa: Long,
        paymentMethod: String
    ): Result<Unit> {
        val uid = requireUserId()
        if (subtotalPaisa <= 0L) {
            return Result.failure(IllegalArgumentException("Transaction amount must be positive."))
        }
        val totalPaisa = (subtotalPaisa + shippingPaisa + taxPaisa - discountPaisa).coerceAtLeast(100L)
        val docRef = db.collection("transactions").document()
        return try {
            val payload = mapOf(
                "customerUid" to uid,
                "customerName" to user.name.ifBlank { "VYRON User" },
                "serviceCategory" to serviceCategory,
                "itemTitle" to itemTitle.trim().take(120),
                "subtotalPaisa" to subtotalPaisa,
                "shippingPaisa" to shippingPaisa,
                "taxPaisa" to taxPaisa,
                "discountPaisa" to discountPaisa,
                "transactionAmountPaisa" to totalPaisa,
                "paymentMethod" to paymentMethod,
                "paymentStatus" to "PENDING",
                "transactionStatus" to "PENDING",
                "commissionProcessed" to false,
                "cashbackProcessed" to false,
                "referrerUid" to user.referredByUid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun requestWithdrawal(
        user: VyronUser,
        wallet: Wallet,
        settings: ReferralSettings,
        existingWithdrawals: List<WithdrawalRequest>,
        amountPaisa: Long,
        paymentMethod: String,
        accountNumber: String,
        accountHolderName: String
    ): Result<Unit> {
        val uid = requireUserId()
        if (!user.isActiveBusinessMember) {
            return Result.failure(IllegalStateException("Active Business Membership is required to request withdrawals."))
        }
        if (existingWithdrawals.any { it.status == "PENDING" || it.status == "PROCESSING" }) {
            return Result.failure(IllegalStateException("You already have a pending or processing withdrawal request."))
        }
        if (amountPaisa < settings.minimumWithdrawalPaisa) {
            return Result.failure(IllegalArgumentException("Amount is below the minimum withdrawal limit."))
        }
        if (amountPaisa > wallet.availableBalancePaisa) {
            return Result.failure(IllegalArgumentException("Requested amount exceeds your available commission balance."))
        }
        val cleanAcc = accountNumber.trim().take(50)
        if (cleanAcc.length < 5) {
            return Result.failure(IllegalArgumentException("Please enter a valid account number."))
        }
        val docRef = db.collection("withdrawals").document()
        return try {
            val payload = mapOf(
                "uid" to uid,
                "userName" to user.name.ifBlank { "VYRON Member" },
                "amountPaisa" to amountPaisa,
                "paymentMethod" to paymentMethod,
                "accountNumber" to cleanAcc,
                "accountHolderName" to accountHolderName.trim().take(100),
                "status" to "PENDING",
                "adminUid" to "",
                "adminNote" to "",
                "requestedAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            db.collection("users").document(uid).collection("notifications").document().set(
                mapOf(
                    "title" to "Withdrawal Requested",
                    "body" to "Your $paymentMethod withdrawal request is pending admin review.",
                    "category" to "WITHDRAWAL",
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun requestDeposit(
        user: VyronUser,
        amountPaisa: Long,
        paymentMethod: String,
        transactionRef: String,
        payerAccount: String
    ): Result<Unit> {
        val uid = requireUserId()
        if (user.suspended) {
            return Result.failure(IllegalStateException("Account is suspended. Deposits are currently disabled."))
        }
        val allowedMethods = listOf("bKash", "Nagad", "Rocket", "Bank Transfer")
        if (paymentMethod !in allowedMethods) {
            return Result.failure(IllegalArgumentException("Unsupported payment method: $paymentMethod"))
        }
        if (amountPaisa < 1000L || amountPaisa > 100_000_000L) {
            return Result.failure(IllegalArgumentException("Deposit amount must be between ৳10 and ৳10,00,000."))
        }
        val cleanRef = transactionRef.trim().take(80)
        if (cleanRef.length < 4) {
            return Result.failure(IllegalArgumentException("Please enter a valid transaction reference (min 4 chars)."))
        }
        val cleanAccount = payerAccount.trim().take(50)
        if (cleanAccount.length < 5) {
            return Result.failure(IllegalArgumentException("Please enter a valid sender account or mobile number."))
        }
        val docRef = db.collection("walletDeposits").document()
        return try {
            val payload = mapOf(
                "uid" to uid,
                "userName" to user.name.trim().ifBlank { "VYRON Member" }.take(100),
                "amountPaisa" to amountPaisa,
                "paymentMethod" to paymentMethod,
                "transactionRef" to cleanRef,
                "payerAccount" to cleanAccount,
                "status" to "PENDING_VERIFICATION",
                "adminUid" to "",
                "adminNote" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            db.collection("users").document(uid).collection("notifications").document().set(
                mapOf(
                    "title" to "Deposit Submitted",
                    "body" to "Your $paymentMethod deposit of ${com.example.model.formatBdt(amountPaisa)} (Ref: $cleanRef) is pending verification.",
                    "category" to "WALLET",
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        val uid = requireUserId()
        if (notificationId.isBlank()) return Result.success(Unit)
        val docRef = db.collection("users").document(uid).collection("notifications").document(notificationId)
        return try {
            docRef.update(mapOf("read" to true)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun sendSupportMessage(user: VyronUser, message: String): Result<Unit> {
        val uid = requireUserId()
        val cleanMsg = message.trim().take(500)
        if (cleanMsg.isEmpty()) return Result.failure(IllegalArgumentException("Message cannot be empty."))
        val safeName = user.name.trim().ifBlank { "VYRON User" }.take(100)
        val docRef = db.collection("supportTickets").document()
        return try {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "userName" to safeName,
                    "message" to cleanMsg,
                    "senderRole" to "USER",
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }
}
