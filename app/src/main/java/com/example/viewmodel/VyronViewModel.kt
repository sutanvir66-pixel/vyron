package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ThemeLanguagePrefs
import com.example.data.VyronRepository
import com.example.model.AppNotification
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
import com.example.model.vyronDefaultShopProducts
import com.example.model.vyronDefaultTwelveServices
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class ActionFeedback(
    val message: String,
    val isError: Boolean = false
)

class VyronViewModel(
    private val repository: VyronRepository,
    private val prefs: ThemeLanguagePrefs,
    private val currentUserId: String?
) : ViewModel() {

    private val _feedback = MutableStateFlow<ActionFeedback?>(null)
    val feedback: StateFlow<ActionFeedback?> = _feedback.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _isSendingSupport = MutableStateFlow(false)
    val isSendingSupport: StateFlow<Boolean> = _isSendingSupport.asStateFlow()

    private fun <T> Flow<T>.toUiState(tag: String, initial: UiState<T> = UiState.Loading): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(tag, "Stream error", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Failed to load data"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = initial
            )

    val publicServiceAccess: StateFlow<Map<String, String>> =
        repository.observePublicServiceAccess()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), defaultServiceAccessRules)

    val brandConfig: StateFlow<BrandConfig> =
        repository.observeBrandConfig()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), BrandConfig())

    val heroBannerConfig: StateFlow<HeroBannerConfig> =
        repository.observeHeroBannerConfig()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), HeroBannerConfig())

    val catalogProducts: StateFlow<List<ServiceCatalogItem>> =
        repository.observeCatalogProducts()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), vyronDefaultShopProducts)

    val catalogServices: StateFlow<List<ServiceCatalogItem>> =
        repository.observeCatalogServices()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), vyronDefaultTwelveServices)

    val userState: StateFlow<UiState<VyronUser?>> =
        if (currentUserId == null) flowOf<UiState<VyronUser?>>(UiState.Success(null))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(null))
        else repository.observeUser(currentUserId).toUiState("UserState")

    val settingsState: StateFlow<ReferralSettings> =
        if (currentUserId == null) flowOf(ReferralSettings())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ReferralSettings())
        else repository.observeAdminSettings(currentUserId)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(ReferralSettings())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ReferralSettings())

    val walletState: StateFlow<Wallet> =
        if (currentUserId == null) flowOf(Wallet())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), Wallet())
        else repository.observeWallet(currentUserId)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(Wallet(uid = currentUserId))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), Wallet(uid = currentUserId))

    private fun <T> privateListState(tag: String, source: (String) -> Flow<List<T>>): StateFlow<UiState<List<T>>> =
        if (currentUserId == null) flowOf<UiState<List<T>>>(UiState.Success(emptyList()))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(emptyList()))
        else source(currentUserId).toUiState(tag)

    val referralsState: StateFlow<UiState<List<ReferralAttribution>>> =
        privateListState("Referrals") { repository.observeReferrals(it) }

    val commissionsState: StateFlow<UiState<List<CommissionRecord>>> =
        privateListState("Commissions") { repository.observeCommissions(it) }

    val cashbacksState: StateFlow<UiState<List<CashbackRecord>>> =
        privateListState("Cashbacks") { repository.observeCashbacks(it) }

    val ledgerState: StateFlow<UiState<List<WalletLedgerEntry>>> =
        privateListState("Ledger") { repository.observeWalletLedger(it) }

    val withdrawalsState: StateFlow<UiState<List<WithdrawalRequest>>> =
        privateListState("Withdrawals") { repository.observeWithdrawals(it) }

    val depositsState: StateFlow<UiState<List<WalletDeposit>>> =
        privateListState("Deposits") { repository.observeDeposits(it) }

    val membershipPaymentsState: StateFlow<UiState<List<MembershipPayment>>> =
        privateListState("MembershipPayments") { repository.observeMembershipPayments(it) }

    val transactionsState: StateFlow<UiState<List<ServiceTransaction>>> =
        privateListState("Transactions") { repository.observeMyTransactions(it) }

    val notificationsState: StateFlow<UiState<List<AppNotification>>> =
        privateListState("Notifications") { repository.observeNotifications(it) }

    val supportMessagesState: StateFlow<UiState<List<SupportMessage>>> =
        privateListState("SupportMessages") { repository.observeSupportMessages(it) }

    val localTheme: StateFlow<String> = prefs.preferredTheme
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), "system")

    val localLanguage: StateFlow<String> = prefs.preferredLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), "en")

    fun clearFeedback() {
        _feedback.value = null
    }

    fun showFeedback(msg: String, isError: Boolean = false) {
        _feedback.value = ActionFeedback(msg, isError)
    }

    fun setTheme(theme: String) {
        viewModelScope.launch { prefs.setTheme(theme) }
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch { prefs.setLanguage(lang) }
    }

    fun completeOnboarding(
        name: String,
        email: String,
        phone: String,
        phoneConsentToReferrer: Boolean,
        optionalReferralCode: String,
        preferredLanguage: String,
        preferredTheme: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.completeOnboarding(
                name = name,
                email = email,
                phone = phone,
                phoneConsentToReferrer = phoneConsentToReferrer,
                optionalReferralCode = optionalReferralCode,
                preferredLanguage = preferredLanguage,
                preferredTheme = preferredTheme
            )
            _isBusy.value = false
            res.fold(
                onSuccess = { showFeedback("Welcome to VYRON!") },
                onFailure = { showFeedback(it.message ?: "Could not complete registration.", true) }
            )
        }
    }

    fun generateReferralCode(user: VyronUser) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.generateUniqueReferralCode(user)
            _isBusy.value = false
            res.fold(
                onSuccess = { code -> showFeedback("Your unique referral code $code is now active!") },
                onFailure = { showFeedback(it.message ?: "Could not generate referral code.", true) }
            )
        }
    }

    fun bindReferralCodeLater(user: VyronUser, code: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.bindReferralCodeLater(user, code)
            _isBusy.value = false
            res.fold(
                onSuccess = { showFeedback("Referral attribution locked permanently.") },
                onFailure = { showFeedback(it.message ?: "Invalid referral code.", true) }
            )
        }
    }

    fun updateProfilePreferences(
        user: VyronUser,
        name: String,
        phone: String,
        phoneConsentToReferrer: Boolean,
        language: String,
        theme: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            prefs.setLanguage(language)
            prefs.setTheme(theme)
            val res = repository.updateProfilePreferences(user, name, phone, phoneConsentToReferrer, language, theme)
            _isBusy.value = false
            res.fold(
                onSuccess = { showFeedback("Profile & privacy preferences saved.") },
                onFailure = { showFeedback(it.message ?: "Update failed.", true) }
            )
        }
    }

    fun submitMembershipPayment(
        user: VyronUser,
        settings: ReferralSettings,
        paymentMethod: String,
        transactionRef: String,
        payerAccount: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitMembershipPayment(user, settings, paymentMethod, transactionRef, payerAccount)
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    showFeedback("Payment submitted for verification. Membership activates once verified.")
                },
                onFailure = { showFeedback(it.message ?: "Failed to submit payment.", true) }
            )
        }
    }

    fun placeServiceTransaction(
        user: VyronUser,
        serviceCategory: String,
        itemTitle: String,
        subtotalPaisa: Long,
        shippingPaisa: Long = 0L,
        taxPaisa: Long = 0L,
        discountPaisa: Long = 0L,
        paymentMethod: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.createServiceTransaction(
                user = user,
                serviceCategory = serviceCategory,
                itemTitle = itemTitle,
                subtotalPaisa = subtotalPaisa,
                shippingPaisa = shippingPaisa,
                taxPaisa = taxPaisa,
                discountPaisa = discountPaisa,
                paymentMethod = paymentMethod
            )
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    showFeedback("Order placed! Pending verification for commission & cashback.")
                },
                onFailure = { showFeedback(it.message ?: "Order failed.", true) }
            )
        }
    }

    fun requestWithdrawal(
        user: VyronUser,
        wallet: Wallet,
        settings: ReferralSettings,
        existingWithdrawals: List<WithdrawalRequest>,
        amountPaisa: Long,
        paymentMethod: String,
        accountNumber: String,
        accountHolderName: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.requestWithdrawal(
                user = user,
                wallet = wallet,
                settings = settings,
                existingWithdrawals = existingWithdrawals,
                amountPaisa = amountPaisa,
                paymentMethod = paymentMethod,
                accountNumber = accountNumber,
                accountHolderName = accountHolderName
            )
            _isBusy.value = false
            res.fold(
                onSuccess = { showFeedback("Withdrawal request submitted for admin review.") },
                onFailure = { showFeedback(it.message ?: "Withdrawal failed.", true) }
            )
        }
    }

    fun requestDeposit(
        user: VyronUser,
        amountPaisa: Long,
        paymentMethod: String,
        transactionRef: String,
        payerAccount: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.requestDeposit(
                user = user,
                amountPaisa = amountPaisa,
                paymentMethod = paymentMethod,
                transactionRef = transactionRef,
                payerAccount = payerAccount
            )
            _isBusy.value = false
            res.fold(
                onSuccess = { showFeedback("Deposit request submitted to Firebase for verification.") },
                onFailure = { showFeedback(it.message ?: "Deposit failed.", true) }
            )
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    fun sendSupportMessage(user: VyronUser, message: String) {
        viewModelScope.launch {
            _isSendingSupport.value = true
            val res = repository.sendSupportMessage(user, message)
            _isSendingSupport.value = false
            res.onFailure { showFeedback(it.message ?: "Failed to send message.", true) }
        }
    }
}
