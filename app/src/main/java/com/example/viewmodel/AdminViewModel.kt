package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminCommissionEngine
import com.example.model.AuditLog
import com.example.model.BrandConfig
import com.example.model.CommissionRecord
import com.example.model.HeroBannerConfig
import com.example.model.MembershipPayment
import com.example.model.ReferralAttribution
import com.example.model.ReferralSettings
import com.example.model.ServiceCatalogItem
import com.example.model.ServiceTransaction
import com.example.model.SupportMessage
import com.example.model.VyronUser
import com.example.model.WalletDeposit
import com.example.model.WithdrawalRequest
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(
    private val engine: AdminCommissionEngine,
    private val adminUid: String
) : ViewModel() {

    private val _adminFeedback = MutableStateFlow<ActionFeedback?>(null)
    val adminFeedback: StateFlow<ActionFeedback?> = _adminFeedback.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private fun <T> Flow<List<T>>.toAdminState(tag: String): StateFlow<UiState<List<T>>> =
        this.map<List<T>, UiState<List<T>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(tag, "Admin stream error", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Admin stream failed"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val allUsers: StateFlow<UiState<List<VyronUser>>> =
        engine.observeAllUsers(adminUid).toAdminState("AdminUsers")

    val allReferrals: StateFlow<UiState<List<ReferralAttribution>>> =
        engine.observeAllReferrals(adminUid).toAdminState("AdminReferrals")

    val allMembershipPayments: StateFlow<UiState<List<MembershipPayment>>> =
        engine.observeAllMembershipPayments(adminUid).toAdminState("AdminPayments")

    val allTransactions: StateFlow<UiState<List<ServiceTransaction>>> =
        engine.observeAllTransactions(adminUid).toAdminState("AdminTransactions")

    val allCommissions: StateFlow<UiState<List<CommissionRecord>>> =
        engine.observeAllCommissions(adminUid).toAdminState("AdminCommissions")

    val allWithdrawals: StateFlow<UiState<List<WithdrawalRequest>>> =
        engine.observeAllWithdrawals(adminUid).toAdminState("AdminWithdrawals")

    val allDeposits: StateFlow<UiState<List<WalletDeposit>>> =
        engine.observeAllDeposits(adminUid).toAdminState("AdminDeposits")

    val auditLogs: StateFlow<UiState<List<AuditLog>>> =
        engine.observeAuditLogs(adminUid).toAdminState("AdminAudit")

    val allSupportMessages: StateFlow<UiState<List<SupportMessage>>> =
        engine.observeAllSupportMessages(adminUid).toAdminState("AdminSupport")

    fun clearFeedback() {
        _adminFeedback.value = null
    }

    fun verifyMembershipPayment(paymentId: String, approve: Boolean, reason: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = engine.verifyMembershipPayment(paymentId, approve, reason)
            _isBusy.value = false
            res.fold(
                onSuccess = { code ->
                    val msg = if (approve) "Membership activated & code $code assigned!" else "Membership payment rejected."
                    _adminFeedback.value = ActionFeedback(msg)
                },
                onFailure = { _adminFeedback.value = ActionFeedback(it.message ?: "Failed", true) }
            )
        }
    }

    fun processServiceTransaction(txId: String, action: String, reason: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = engine.verifyAndProcessServiceTransaction(txId, action, reason)
            _isBusy.value = false
            res.fold(
                onSuccess = { _adminFeedback.value = ActionFeedback("Transaction updated ($action).") },
                onFailure = { _adminFeedback.value = ActionFeedback(it.message ?: "Failed", true) }
            )
        }
    }

    fun approveCommission(commissionId: String, reason: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = engine.approveCommissionToAvailable(commissionId, reason)
            _isBusy.value = false
            res.fold(
                onSuccess = { _adminFeedback.value = ActionFeedback("Commission approved & moved to Available.") },
                onFailure = { _adminFeedback.value = ActionFeedback(it.message ?: "Failed", true) }
            )
        }
    }

    fun rejectCommission(commissionId: String, reason: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = engine.rejectCommission(commissionId, reason)
            _isBusy.value = false
            res.fold(
                onSuccess = { _adminFeedback.value = ActionFeedback("Commission rejected.") },
                onFailure = { _adminFeedback.value = ActionFeedback(it.message ?: "Failed", true) }
            )
        }
    }

    fun processWithdrawal(withdrawalId: String, newStatus: String, note: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = engine.processWithdrawalStatus(withdrawalId, newStatus, note)
            _isBusy.value = false
            res.fold(
                onSuccess = { _adminFeedback.value = ActionFeedback("Withdrawal marked $newStatus.") },
                onFailure = { _adminFeedback.value = ActionFeedback(it.message ?: "Failed", true) }
            )
        }
    }

    fun processDeposit(depositId: String, approve: Boolean, note: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = engine.processDepositStatus(depositId, approve, note)
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    val msg = if (approve) "Deposit verified & credited to wallet!" else "Deposit rejected."
                    _adminFeedback.value = ActionFeedback(msg)
                },
                onFailure = { _adminFeedback.value = ActionFeedback(it.message ?: "Failed", true) }
            )
        }
    }

    fun toggleUserFraudSuspension(targetUid: String, suspend: Boolean, fraudFlagged: Boolean, reason: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = engine.toggleUserFraudSuspension(targetUid, suspend, fraudFlagged, reason)
            _isBusy.value = false
            res.fold(
                onSuccess = { _adminFeedback.value = ActionFeedback("User moderation status updated.") },
                onFailure = { _adminFeedback.value = ActionFeedback(it.message ?: "Failed", true) }
            )
        }
    }

    fun adjustUserWallet(targetUid: String, deltaPaisa: Long, reason: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = engine.adjustUserWallet(targetUid, deltaPaisa, reason)
            _isBusy.value = false
            res.fold(
                onSuccess = { _adminFeedback.value = ActionFeedback("Wallet adjusted & logged in audit trail.") },
                onFailure = { _adminFeedback.value = ActionFeedback(it.message ?: "Adjustment failed", true) }
            )
        }
    }

    fun saveReferralSettings(settings: ReferralSettings) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = engine.saveReferralSettings(settings)
            _isBusy.value = false
            res.fold(
                onSuccess = { _adminFeedback.value = ActionFeedback("Super Admin settings saved.") },
                onFailure = { _adminFeedback.value = ActionFeedback(it.message ?: "Failed to save settings", true) }
            )
        }
    }

    fun savePublicServiceAccessRules(rules: Map<String, String>) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = engine.savePublicServiceAccessRules(rules)
            _isBusy.value = false
            res.fold(
                onSuccess = { _adminFeedback.value = ActionFeedback("Public vs Account service access settings saved.") },
                onFailure = { _adminFeedback.value = ActionFeedback(it.message ?: "Failed to save access settings", true) }
            )
        }
    }

    fun saveBrandConfig(config: BrandConfig) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = engine.saveBrandConfig(config)
            _isBusy.value = false
            res.fold(
                onSuccess = { _adminFeedback.value = ActionFeedback("Official VYRON logo & branding updated.") },
                onFailure = { _adminFeedback.value = ActionFeedback(it.message ?: "Failed to update logo", true) }
            )
        }
    }

    fun saveHeroBannerConfig(config: HeroBannerConfig) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = engine.saveHeroBannerConfig(config)
            _isBusy.value = false
            res.fold(
                onSuccess = { _adminFeedback.value = ActionFeedback("Homepage hero banner updated.") },
                onFailure = { _adminFeedback.value = ActionFeedback(it.message ?: "Failed to update banner", true) }
            )
        }
    }

    fun upsertCatalogProduct(item: ServiceCatalogItem) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = engine.upsertCatalogProduct(item)
            _isBusy.value = false
            res.fold(
                onSuccess = { _adminFeedback.value = ActionFeedback("Product saved: ${item.title}") },
                onFailure = { _adminFeedback.value = ActionFeedback(it.message ?: "Failed to save product", true) }
            )
        }
    }

    fun deleteCatalogProduct(productId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = engine.deleteCatalogProduct(productId)
            _isBusy.value = false
            res.fold(
                onSuccess = { _adminFeedback.value = ActionFeedback("Product deleted from catalog.") },
                onFailure = { _adminFeedback.value = ActionFeedback(it.message ?: "Failed to delete product", true) }
            )
        }
    }

    fun upsertCatalogService(item: ServiceCatalogItem, accessLevel: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = engine.upsertCatalogService(item, accessLevel)
            _isBusy.value = false
            res.fold(
                onSuccess = { _adminFeedback.value = ActionFeedback("Service saved: ${item.title}") },
                onFailure = { _adminFeedback.value = ActionFeedback(it.message ?: "Failed to save service", true) }
            )
        }
    }

    fun deleteCatalogService(serviceId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = engine.deleteCatalogService(serviceId)
            _isBusy.value = false
            res.fold(
                onSuccess = { _adminFeedback.value = ActionFeedback("Service deleted from catalog.") },
                onFailure = { _adminFeedback.value = ActionFeedback(it.message ?: "Failed to delete service", true) }
            )
        }
    }

    fun replyToSupport(targetUserId: String, targetUserName: String, message: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = engine.replyToSupportTicket(targetUserId, targetUserName, message)
            _isBusy.value = false
            res.fold(
                onSuccess = { _adminFeedback.value = ActionFeedback("Support reply sent to $targetUserName.") },
                onFailure = { _adminFeedback.value = ActionFeedback(it.message ?: "Failed to send support reply.", true) }
            )
        }
    }
}
