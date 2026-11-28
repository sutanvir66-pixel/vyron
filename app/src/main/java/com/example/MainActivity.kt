package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AdminCommissionEngine
import com.example.data.ThemeLanguagePrefs
import com.example.data.VyronRepository
import com.example.data.signOutFromVyron
import com.example.model.BrandConfig
import com.example.model.HeroBannerConfig
import com.example.model.ReferralSettings
import com.example.model.ServiceCatalogItem
import com.example.model.VyronUser
import com.example.model.effectiveAccessLevel
import com.example.model.formatBdt
import com.example.ui.components.ProfileDrawer
import com.example.ui.components.VyronCopy
import com.example.ui.components.VyronSilkBackground
import com.example.ui.components.vyronCopy
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AllServicesScreen
import com.example.ui.screens.AuthPromptModal
import com.example.ui.screens.BusinessMembershipScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveSupportScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.OnlineShopScreen
import com.example.ui.screens.ProductDetailsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProfileSheetKind
import com.example.ui.screens.ReferralDashboardScreen
import com.example.ui.screens.WalletAndCashbackScreen
import com.example.ui.theme.LocalVyronGlass
import com.example.ui.theme.VyronGoldBright
import com.example.ui.theme.VyronMagenta
import com.example.ui.theme.VyronMagentaBright
import com.example.ui.theme.VyronMagentaDeep
import com.example.ui.theme.VyronTheme
import com.example.viewmodel.AdminViewModel
import com.example.viewmodel.UiState
import com.example.viewmodel.VyronViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

enum class VyronDestination {
    HOME,
    SHOP,
    PRODUCT_DETAILS,
    MEMBERSHIP,
    SERVICES,
    SUPPORT,
    REFERRAL_HUB,
    WALLET,
    CASHBACK,
    PROFILE,
    NOTIFICATIONS,
    ADMIN
}

sealed interface PendingUserAction {
    data class PlaceOrder(
        val item: ServiceCatalogItem,
        val quantity: Int,
        val paymentMethod: String,
        val orderNote: String,
        val returnDestination: VyronDestination
    ) : PendingUserAction

    data class NavigateTo(val destination: VyronDestination) : PendingUserAction

    data class SubmitMembershipPayment(
        val method: String,
        val txRef: String,
        val payerAccount: String
    ) : PendingUserAction

    data class SendSupportMessage(val message: String) : PendingUserAction
}

private data class AuthPromptRequest(
    val title: String,
    val body: String,
    val summary: String?
)

private fun PendingUserAction.describePreservedAction(): String = when (this) {
    is PendingUserAction.PlaceOrder -> {
        val total = (item.pricePaisa * quantity) + item.shippingPaisa
        val noteBit = if (orderNote.isNotBlank()) " • Note: $orderNote" else ""
        "Preserved Order: ${item.title} ×$quantity (${formatBdt(total)} via $paymentMethod)$noteBit"
    }
    is PendingUserAction.SubmitMembershipPayment ->
        "Preserved Lifetime Membership Payment: $method (Ref: ${txRef.ifBlank { "pending" }})"
    is PendingUserAction.SendSupportMessage ->
        "Preserved Support Message: \"${message.take(60)}\""
    is PendingUserAction.NavigateTo ->
        "Destination ready after sign-in: ${destination.name.replace('_', ' ')}"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppRoot()
        }
    }
}

@Composable
fun AppRoot() {
    val context = LocalContext.current
    val prefs = remember(context) { ThemeLanguagePrefs(context.applicationContext) }
    val localTheme by prefs.preferredTheme.collectAsStateWithLifecycle(initialValue = "system")

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    var destination by remember { mutableStateOf(VyronDestination.HOME) }
    var pendingAction by remember { mutableStateOf<PendingUserAction?>(null) }
    var authPrompt by remember { mutableStateOf<AuthPromptRequest?>(null) }
    var cartQuantities by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var savedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectedCity by remember { mutableStateOf("Dhaka") }

    VyronTheme(preferredTheme = localTheme) {
        val uid = currentUser?.uid
        key(uid ?: "guest") {
            VyronMainShell(
                prefs = prefs,
                currentUserId = uid,
                authDisplayName = currentUser?.displayName ?: "VYRON Member",
                authEmail = currentUser?.email ?: "",
                authPhotoUrl = currentUser?.photoUrl?.toString().orEmpty(),
                destination = destination,
                onDestinationChange = { destination = it },
                pendingAction = pendingAction,
                onUpdatePendingAction = { pendingAction = it },
                cartQuantities = cartQuantities,
                onUpdateCartQuantities = { cartQuantities = it },
                savedIds = savedIds,
                onUpdateSavedIds = { savedIds = it },
                selectedCity = selectedCity,
                onSelectCity = { selectedCity = it },
                authPrompt = authPrompt,
                onShowAuthPrompt = { req -> authPrompt = req },
                onDismissAuthPrompt = { cancelPending ->
                    authPrompt = null
                    if (cancelPending) pendingAction = null
                },
                onAuthCompleted = {
                    currentUser = Firebase.auth.currentUser
                    authPrompt = null
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VyronMainShell(
    prefs: ThemeLanguagePrefs,
    currentUserId: String?,
    authDisplayName: String,
    authEmail: String,
    authPhotoUrl: String,
    destination: VyronDestination,
    onDestinationChange: (VyronDestination) -> Unit,
    pendingAction: PendingUserAction?,
    onUpdatePendingAction: (PendingUserAction?) -> Unit,
    cartQuantities: Map<String, Int>,
    onUpdateCartQuantities: (Map<String, Int>) -> Unit,
    savedIds: Set<String>,
    onUpdateSavedIds: (Set<String>) -> Unit,
    selectedCity: String,
    onSelectCity: (String) -> Unit,
    authPrompt: AuthPromptRequest?,
    onShowAuthPrompt: (AuthPromptRequest) -> Unit,
    onDismissAuthPrompt: (cancelPending: Boolean) -> Unit,
    onAuthCompleted: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: VyronViewModel = viewModel(
        key = currentUserId ?: "guest_vm",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                VyronViewModel(
                    repository = VyronRepository(db),
                    prefs = prefs,
                    currentUserId = currentUserId
                )
            }
        }
    )

    val publicAccessRules by viewModel.publicServiceAccess.collectAsStateWithLifecycle()
    val brandConfig by viewModel.brandConfig.collectAsStateWithLifecycle()
    val heroBannerConfig by viewModel.heroBannerConfig.collectAsStateWithLifecycle()
    val catalogProducts by viewModel.catalogProducts.collectAsStateWithLifecycle()
    val catalogServices by viewModel.catalogServices.collectAsStateWithLifecycle()
    val userState by viewModel.userState.collectAsStateWithLifecycle()
    val settings by viewModel.settingsState.collectAsStateWithLifecycle()
    val wallet by viewModel.walletState.collectAsStateWithLifecycle()
    val referralsState by viewModel.referralsState.collectAsStateWithLifecycle()
    val commissionsState by viewModel.commissionsState.collectAsStateWithLifecycle()
    val cashbacksState by viewModel.cashbacksState.collectAsStateWithLifecycle()
    val ledgerState by viewModel.ledgerState.collectAsStateWithLifecycle()
    val withdrawalsState by viewModel.withdrawalsState.collectAsStateWithLifecycle()
    val depositsState by viewModel.depositsState.collectAsStateWithLifecycle()
    val membershipPaymentsState by viewModel.membershipPaymentsState.collectAsStateWithLifecycle()
    val transactionsState by viewModel.transactionsState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val supportState by viewModel.supportMessagesState.collectAsStateWithLifecycle()
    val feedback by viewModel.feedback.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val isSendingSupport by viewModel.isSendingSupport.collectAsStateWithLifecycle()
    val localTheme by viewModel.localTheme.collectAsStateWithLifecycle()
    val localLang by viewModel.localLanguage.collectAsStateWithLifecycle()

    var requestedProfileSheet by remember { mutableStateOf<ProfileSheetKind?>(null) }
    var showAppearanceSheet by remember { mutableStateOf(false) }
    var selectedProductId by remember { mutableStateOf<String?>(null) }
    var productReturnDest by remember { mutableStateOf(VyronDestination.SHOP) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(feedback) {
        feedback?.let { fb ->
            snackbarHostState.showSnackbar(fb.message)
            viewModel.clearFeedback()
        }
    }

    val signOutAction: () -> Unit = {
        onUpdatePendingAction(null)
        signOutFromVyron(credentialManager = credentialManager, scope = scope) {
            if (destination in listOf(
                    VyronDestination.PROFILE,
                    VyronDestination.WALLET,
                    VyronDestination.CASHBACK,
                    VyronDestination.REFERRAL_HUB,
                    VyronDestination.NOTIFICATIONS,
                    VyronDestination.ADMIN
                )
            ) {
                onDestinationChange(VyronDestination.HOME)
            }
        }
    }

    val loadedUser = (userState as? UiState.Success)?.data
    LaunchedEffect(currentUserId, loadedUser?.uid, pendingAction) {
        if (currentUserId != null && loadedUser != null && pendingAction != null) {
            when (val action = pendingAction) {
                is PendingUserAction.PlaceOrder -> {
                    val qtyLabel = if (action.quantity > 1) " ×${action.quantity}" else ""
                    val noteSuffix = if (action.orderNote.isNotBlank()) " (${action.orderNote.take(36)})" else ""
                    onDestinationChange(action.returnDestination)
                    viewModel.placeServiceTransaction(
                        user = loadedUser,
                        serviceCategory = action.item.category,
                        itemTitle = "${action.item.title}$qtyLabel$noteSuffix",
                        subtotalPaisa = action.item.pricePaisa * action.quantity,
                        shippingPaisa = action.item.shippingPaisa,
                        paymentMethod = action.paymentMethod
                    )
                    onUpdateCartQuantities(emptyMap())
                }
                is PendingUserAction.NavigateTo -> {
                    onDestinationChange(action.destination)
                }
                is PendingUserAction.SubmitMembershipPayment -> {
                    onDestinationChange(VyronDestination.MEMBERSHIP)
                    if (action.txRef.trim().length >= 4 && action.payerAccount.trim().length >= 4) {
                        viewModel.submitMembershipPayment(
                            user = loadedUser,
                            settings = settings,
                            paymentMethod = action.method,
                            transactionRef = action.txRef,
                            payerAccount = action.payerAccount
                        )
                    } else {
                        viewModel.showFeedback("Signed in! Enter your transaction reference to complete Lifetime Membership verification.")
                    }
                }
                is PendingUserAction.SendSupportMessage -> {
                    onDestinationChange(VyronDestination.SUPPORT)
                    viewModel.sendSupportMessage(loadedUser, action.message)
                }
            }
            onUpdatePendingAction(null)
        }
    }

    if (currentUserId != null) {
        when (val state = userState) {
            is UiState.Loading -> {
                VyronSilkBackground {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = VyronMagenta)
                    }
                }
                return
            }
            is UiState.Error -> {
                VyronSilkBackground {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(state.message, color = MaterialTheme.colorScheme.error)
                    }
                }
                return
            }
            is UiState.Success -> {
                if (state.data == null) {
                    OnboardingScreen(
                        defaultName = authDisplayName,
                        defaultEmail = authEmail,
                        isBusy = isBusy,
                        errorText = feedback?.takeIf { it.isError }?.message,
                        preservedActionSummary = pendingAction?.describePreservedAction(),
                        logoUrl = brandConfig.logoUrl,
                        preferredLanguage = localLang,
                        preferredTheme = localTheme,
                        onSubmit = { name, email, phone, consent, refCode ->
                            viewModel.completeOnboarding(
                                name = name,
                                email = email,
                                phone = phone,
                                phoneConsentToReferrer = consent,
                                optionalReferralCode = refCode,
                                preferredLanguage = localLang,
                                preferredTheme = localTheme
                            )
                        },
                        onSignOut = signOutAction
                    )
                    return
                }
            }
        }
    }

    val vyronUser = if (currentUserId != null) loadedUser else null
    val activeTheme = if (vyronUser != null && vyronUser.preferredTheme != "system") vyronUser.preferredTheme else localTheme
    val activeLang = vyronUser?.preferredLanguage?.ifBlank { localLang } ?: localLang
    val copy = remember(activeLang) { vyronCopy(activeLang) }

    val triggerOrderSubmission: (ServiceCatalogItem, Int, String, String, VyronDestination) -> Unit =
        { item, quantity, method, orderNote, srcDest ->
            if (vyronUser == null) {
                val pending = PendingUserAction.PlaceOrder(item, quantity, method, orderNote, srcDest)
                onUpdatePendingAction(pending)
                onShowAuthPrompt(
                    AuthPromptRequest(
                        title = "Sign In to Place Order",
                        body = "Create or sign in to your VYRON account to place orders, earn cashback, and track delivery. All selected items remain saved.",
                        summary = pending.describePreservedAction()
                    )
                )
            } else {
                val qtyLabel = if (quantity > 1) " ×$quantity" else ""
                val noteSuffix = if (orderNote.isNotBlank()) " (${orderNote.take(36)})" else ""
                viewModel.placeServiceTransaction(
                    user = vyronUser,
                    serviceCategory = item.category,
                    itemTitle = "${item.title}$qtyLabel$noteSuffix",
                    subtotalPaisa = item.pricePaisa * quantity,
                    shippingPaisa = item.shippingPaisa,
                    paymentMethod = method
                )
                onUpdateCartQuantities(emptyMap())
            }
        }

    val navigateProtectedOrGuest: (VyronDestination, String) -> Unit = { target, label ->
        if (vyronUser == null) {
            val pending = PendingUserAction.NavigateTo(target)
            onUpdatePendingAction(pending)
            onShowAuthPrompt(
                AuthPromptRequest(
                    title = "Account Required",
                    body = "Sign in or register to view $label and manage your personal VYRON account.",
                    summary = pending.describePreservedAction()
                )
            )
        } else {
            onDestinationChange(target)
        }
    }

    val openProfileWithSheet: (ProfileSheetKind?, String) -> Unit = { sheetKind, label ->
        requestedProfileSheet = sheetKind
        navigateProtectedOrGuest(VyronDestination.PROFILE, label)
    }

    VyronTheme(preferredTheme = activeTheme) {
        var drawerOpen by remember { mutableStateOf(false) }
        val backgroundBlur by animateDpAsState(targetValue = if (drawerOpen) 14.dp else 0.dp, label = "drawer_blur")

        val referrals = (referralsState as? UiState.Success)?.data ?: emptyList()
        val commissions = (commissionsState as? UiState.Success)?.data ?: emptyList()
        val cashbacks = (cashbacksState as? UiState.Success)?.data ?: emptyList()
        val ledger = (ledgerState as? UiState.Success)?.data ?: emptyList()
        val withdrawals = (withdrawalsState as? UiState.Success)?.data ?: emptyList()
        val deposits = (depositsState as? UiState.Success)?.data ?: emptyList()
        val payments = (membershipPaymentsState as? UiState.Success)?.data ?: emptyList()
        val transactions = (transactionsState as? UiState.Success)?.data ?: emptyList()
        val notifications = (notificationsState as? UiState.Success)?.data ?: emptyList()
        val supportMsgs = (supportState as? UiState.Success)?.data ?: emptyList()
        val unreadCount = notifications.count { !it.read }
        val savedCatalogItems = remember(savedIds, catalogProducts) { catalogProducts.filter { it.id in savedIds } }

        Box(modifier = Modifier.fillMaxSize()) {
            VyronSilkBackground(
                modifier = if (backgroundBlur > 0.dp) Modifier.blur(backgroundBlur) else Modifier
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useNavigationRail = maxWidth >= 760.dp

                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useNavigationRail) {
                            VyronLiquidNavRail(
                                current = destination,
                                copy = copy,
                                onSelect = { onDestinationChange(it) }
                            )
                        }

                        Scaffold(
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            containerColor = Color.Transparent,
                            contentWindowInsets = WindowInsets(0, 0, 0, 0),
                            snackbarHost = {
                                SnackbarHost(hostState = snackbarHostState) { data ->
                                    Snackbar(snackbarData = data, containerColor = VyronMagentaDeep, contentColor = Color.White)
                                }
                            },
                            bottomBar = {
                                if (!useNavigationRail && destination in listOf(
                                        VyronDestination.HOME,
                                        VyronDestination.SHOP,
                                        VyronDestination.MEMBERSHIP,
                                        VyronDestination.SERVICES,
                                        VyronDestination.SUPPORT,
                                        VyronDestination.PROFILE
                                    )
                                ) {
                                    VyronLiquidBottomBar(
                                        current = destination,
                                        copy = copy,
                                        onSelect = { onDestinationChange(it) }
                                    )
                                }
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .statusBarsPadding()
                                    .padding(innerPadding)
                            ) {
                                when (destination) {
                                    VyronDestination.HOME -> HomeScreen(
                                        user = vyronUser,
                                        wallet = wallet,
                                        settings = settings,
                                        accessRules = publicAccessRules,
                                        copy = copy,
                                        selectedCity = selectedCity,
                                        onSelectCity = onSelectCity,
                                        unreadNotificationCount = unreadCount,
                                        referralCount = referrals.size,
                                        cashbackCount = cashbacks.size,
                                        recentTransactions = transactions,
                                        cashbacks = cashbacks,
                                        isCashbackHistoryLoading = currentUserId != null && (transactionsState is UiState.Loading || cashbacksState is UiState.Loading),
                                        cashbackHistoryError = (cashbacksState as? UiState.Error)?.message ?: (transactionsState as? UiState.Error)?.message,
                                        brandConfig = brandConfig,
                                        heroBanner = heroBannerConfig,
                                        catalogServices = catalogServices,
                                        catalogProducts = catalogProducts,
                                        savedIds = savedIds,
                                        onOpenDrawer = { drawerOpen = true },
                                        onSignInClick = {
                                            onShowAuthPrompt(
                                                AuthPromptRequest(
                                                    title = "Sign In to VYRON",
                                                    body = "Access your orders, cashback, wallet, and Lifetime Business Membership anytime.",
                                                    summary = null
                                                )
                                            )
                                        },
                                        onOpenNotifications = { navigateProtectedOrGuest(VyronDestination.NOTIFICATIONS, "Notifications") },
                                        onNavigateWallet = { navigateProtectedOrGuest(VyronDestination.WALLET, copy.walletWithdraw) },
                                        onNavigateReferrals = { navigateProtectedOrGuest(VyronDestination.REFERRAL_HUB, copy.referralHub) },
                                        onNavigateCashback = { navigateProtectedOrGuest(VyronDestination.CASHBACK, copy.cashbackVault) },
                                        onNavigateShop = { onDestinationChange(VyronDestination.SHOP) },
                                        onNavigateServices = { onDestinationChange(VyronDestination.SERVICES) },
                                        onNavigateMembership = { onDestinationChange(VyronDestination.MEMBERSHIP) },
                                        onOpenProductDetails = { prod ->
                                            selectedProductId = prod.id
                                            productReturnDest = VyronDestination.HOME
                                            onDestinationChange(VyronDestination.PRODUCT_DETAILS)
                                        },
                                        onAddToCart = { prod ->
                                            val updated = cartQuantities.toMutableMap()
                                            updated[prod.id] = (updated[prod.id] ?: 0) + 1
                                            onUpdateCartQuantities(updated)
                                            viewModel.showFeedback("Added ${prod.title} to cart")
                                        },
                                        onToggleSave = { id ->
                                            val next = if (id in savedIds) savedIds - id else savedIds + id
                                            onUpdateSavedIds(next)
                                        },
                                        onPlaceOrder = { item, qty, method, note ->
                                            triggerOrderSubmission(item, qty, method, note, VyronDestination.HOME)
                                        },
                                        onRequireAuthForOrder = { item, qty, method, note ->
                                            triggerOrderSubmission(item, qty, method, note, VyronDestination.HOME)
                                        }
                                    )

                                    VyronDestination.SHOP -> OnlineShopScreen(
                                        user = vyronUser,
                                        settings = settings,
                                        accessRules = publicAccessRules,
                                        cartQuantities = cartQuantities,
                                        savedIds = savedIds,
                                        products = catalogProducts,
                                        onBack = { onDestinationChange(VyronDestination.HOME) },
                                        onOpenProductDetails = { prod ->
                                            selectedProductId = prod.id
                                            productReturnDest = VyronDestination.SHOP
                                            onDestinationChange(VyronDestination.PRODUCT_DETAILS)
                                        },
                                        onAddToCart = { prod ->
                                            val updated = cartQuantities.toMutableMap()
                                            updated[prod.id] = (updated[prod.id] ?: 0) + 1
                                            onUpdateCartQuantities(updated)
                                            viewModel.showFeedback("Added ${prod.title} to cart")
                                        },
                                        onUpdateCartQty = { id, nextQty ->
                                            val updated = cartQuantities.toMutableMap()
                                            if (nextQty <= 0) updated.remove(id) else updated[id] = nextQty
                                            onUpdateCartQuantities(updated)
                                        },
                                        onToggleSave = { id ->
                                            val next = if (id in savedIds) savedIds - id else savedIds + id
                                            onUpdateSavedIds(next)
                                        },
                                        onPlaceOrder = { item, qty, method, note ->
                                            triggerOrderSubmission(item, qty, method, note, VyronDestination.SHOP)
                                        },
                                        onRequireAuthForOrder = { item, qty, method, note ->
                                            triggerOrderSubmission(item, qty, method, note, VyronDestination.SHOP)
                                        }
                                    )

                                    VyronDestination.PRODUCT_DETAILS -> {
                                        val selectedProduct = catalogProducts.find { it.id == selectedProductId }
                                        if (selectedProduct == null) {
                                            LaunchedEffect(Unit) { onDestinationChange(productReturnDest) }
                                        } else {
                                            ProductDetailsScreen(
                                                product = selectedProduct,
                                                accessLevel = effectiveAccessLevel(selectedProduct, publicAccessRules),
                                                user = vyronUser,
                                                settings = settings,
                                                isSaved = selectedProduct.id in savedIds,
                                                onBack = { onDestinationChange(productReturnDest) },
                                                onToggleSave = {
                                                    val next = if (selectedProduct.id in savedIds) savedIds - selectedProduct.id else savedIds + selectedProduct.id
                                                    onUpdateSavedIds(next)
                                                },
                                                onAddToCart = { qty ->
                                                    val updated = cartQuantities.toMutableMap()
                                                    updated[selectedProduct.id] = (updated[selectedProduct.id] ?: 0) + qty
                                                    onUpdateCartQuantities(updated)
                                                    viewModel.showFeedback("Added ${selectedProduct.title} ×$qty to cart")
                                                },
                                                onPlaceOrder = { qty, method, note ->
                                                    triggerOrderSubmission(selectedProduct, qty, method, note, VyronDestination.PRODUCT_DETAILS)
                                                },
                                                onRequireAuthForOrder = { qty, method, note ->
                                                    triggerOrderSubmission(selectedProduct, qty, method, note, VyronDestination.PRODUCT_DETAILS)
                                                }
                                            )
                                        }
                                    }

                                    VyronDestination.SERVICES -> AllServicesScreen(
                                        user = vyronUser,
                                        settings = settings,
                                        accessRules = publicAccessRules,
                                        services = catalogServices,
                                        onBack = { onDestinationChange(VyronDestination.HOME) },
                                        onPlaceOrder = { item, qty, method, note ->
                                            triggerOrderSubmission(item, qty, method, note, VyronDestination.SERVICES)
                                        },
                                        onRequireAuthForOrder = { item, qty, method, note ->
                                            triggerOrderSubmission(item, qty, method, note, VyronDestination.SERVICES)
                                        }
                                    )

                                    VyronDestination.MEMBERSHIP -> BusinessMembershipScreen(
                                        user = vyronUser,
                                        settings = settings,
                                        payments = payments,
                                        isBusy = isBusy,
                                        onBack = { onDestinationChange(VyronDestination.HOME) },
                                        onSubmitPayment = { method, ref, acct ->
                                            if (vyronUser != null) {
                                                viewModel.submitMembershipPayment(vyronUser, settings, method, ref, acct)
                                            }
                                        },
                                        onRequireAuthForPayment = { method, ref, acct ->
                                            val pending = PendingUserAction.SubmitMembershipPayment(method, ref, acct)
                                            onUpdatePendingAction(pending)
                                            onShowAuthPrompt(
                                                AuthPromptRequest(
                                                    title = "Sign In to Activate Lifetime Membership",
                                                    body = "Sign in with Google to submit payment verification and unlock your Lifetime Business Membership.",
                                                    summary = pending.describePreservedAction()
                                                )
                                            )
                                        },
                                        onOpenReferralDashboard = { navigateProtectedOrGuest(VyronDestination.REFERRAL_HUB, "Referral Dashboard") },
                                        onOpenSupport = { onDestinationChange(VyronDestination.SUPPORT) }
                                    )

                                    VyronDestination.SUPPORT -> LiveSupportScreen(
                                        user = vyronUser,
                                        messages = supportMsgs,
                                        recentTransactions = transactions,
                                        isLoading = currentUserId != null && supportState is UiState.Loading,
                                        errorMessage = (supportState as? UiState.Error)?.message,
                                        isSending = isSendingSupport,
                                        onBack = { onDestinationChange(VyronDestination.HOME) },
                                        onSendMessage = { msg ->
                                            if (vyronUser != null) {
                                                viewModel.sendSupportMessage(vyronUser, msg)
                                            }
                                        },
                                        onRequireAuthForSupport = { msg ->
                                            val pending = PendingUserAction.SendSupportMessage(msg)
                                            onUpdatePendingAction(pending)
                                            onShowAuthPrompt(
                                                AuthPromptRequest(
                                                    title = "Sign In to Send Message",
                                                    body = "Your support message draft is preserved and will be sent automatically once you sign in.",
                                                    summary = pending.describePreservedAction()
                                                )
                                            )
                                        }
                                    )

                                    VyronDestination.REFERRAL_HUB -> {
                                        if (vyronUser == null) {
                                            LaunchedEffect(Unit) { onDestinationChange(VyronDestination.HOME) }
                                        } else {
                                            ReferralDashboardScreen(
                                                user = vyronUser,
                                                settings = settings,
                                                wallet = wallet,
                                                referrals = referrals,
                                                commissions = commissions,
                                                cashbacks = cashbacks,
                                                isBusy = isBusy,
                                                onBack = { onDestinationChange(VyronDestination.HOME) },
                                                onGoMembership = { onDestinationChange(VyronDestination.MEMBERSHIP) },
                                                onGenerateReferralCode = { viewModel.generateReferralCode(vyronUser) },
                                                onBindReferralCode = { code -> viewModel.bindReferralCodeLater(vyronUser, code) },
                                                onShowMessage = { msg -> viewModel.showFeedback(msg) }
                                            )
                                        }
                                    }

                                    VyronDestination.WALLET, VyronDestination.CASHBACK -> {
                                        if (vyronUser == null) {
                                            LaunchedEffect(Unit) { onDestinationChange(VyronDestination.HOME) }
                                        } else {
                                            WalletAndCashbackScreen(
                                                user = vyronUser,
                                                wallet = wallet,
                                                settings = settings,
                                                ledger = ledger,
                                                withdrawals = withdrawals,
                                                deposits = deposits,
                                                cashbacks = cashbacks,
                                                isBusy = isBusy,
                                                initialTab = if (destination == VyronDestination.CASHBACK) 1 else 0,
                                                transactions = transactions,
                                                isHistoryLoading = currentUserId != null && (
                                                    depositsState is UiState.Loading ||
                                                        withdrawalsState is UiState.Loading ||
                                                        transactionsState is UiState.Loading ||
                                                        ledgerState is UiState.Loading
                                                    ),
                                                historyError = (depositsState as? UiState.Error)?.message
                                                    ?: (withdrawalsState as? UiState.Error)?.message
                                                    ?: (transactionsState as? UiState.Error)?.message
                                                    ?: (ledgerState as? UiState.Error)?.message,
                                                onBack = { onDestinationChange(VyronDestination.HOME) },
                                                onNavigateMembership = { onDestinationChange(VyronDestination.MEMBERSHIP) },
                                                onRequestDeposit = { amtPaisa, method, txRef, payerAcct ->
                                                    viewModel.requestDeposit(
                                                        user = vyronUser,
                                                        amountPaisa = amtPaisa,
                                                        paymentMethod = method,
                                                        transactionRef = txRef,
                                                        payerAccount = payerAcct
                                                    )
                                                },
                                                onRequestWithdrawal = { amtPaisa, method, acct, holder ->
                                                    viewModel.requestWithdrawal(
                                                        user = vyronUser,
                                                        wallet = wallet,
                                                        settings = settings,
                                                        existingWithdrawals = withdrawals,
                                                        amountPaisa = amtPaisa,
                                                        paymentMethod = method,
                                                        accountNumber = acct,
                                                        accountHolderName = holder
                                                    )
                                                }
                                            )
                                        }
                                    }

                                    VyronDestination.PROFILE -> {
                                        if (vyronUser == null) {
                                            LaunchedEffect(Unit) { onDestinationChange(VyronDestination.HOME) }
                                        } else {
                                            ProfileScreen(
                                                user = vyronUser,
                                                userPhotoUrl = authPhotoUrl,
                                                wallet = wallet,
                                                transactions = transactions,
                                                referralCount = referrals.size,
                                                savedItems = savedCatalogItems,
                                                initialSheet = requestedProfileSheet,
                                                currentTheme = activeTheme,
                                                currentLanguage = activeLang,
                                                isBusy = isBusy,
                                                onBack = {
                                                    requestedProfileSheet = null
                                                    onDestinationChange(VyronDestination.HOME)
                                                },
                                                onNavigateMembership = { onDestinationChange(VyronDestination.MEMBERSHIP) },
                                                onNavigateReferrals = { onDestinationChange(VyronDestination.REFERRAL_HUB) },
                                                onNavigateWallet = { onDestinationChange(VyronDestination.WALLET) },
                                                onNavigateSupport = { onDestinationChange(VyronDestination.SUPPORT) },
                                                onRemoveSavedItem = { id -> onUpdateSavedIds(savedIds - id) },
                                                onOrderSavedItem = { item ->
                                                    triggerOrderSubmission(item, 1, "bKash", "", VyronDestination.SHOP)
                                                },
                                                onSavePreferences = { name, phone, consent, lang, theme ->
                                                    viewModel.updateProfilePreferences(vyronUser, name, phone, consent, lang, theme)
                                                },
                                                onBindLateReferral = { code ->
                                                    viewModel.bindReferralCodeLater(vyronUser, code)
                                                },
                                                onSignOut = signOutAction
                                            )
                                        }
                                    }

                                    VyronDestination.NOTIFICATIONS -> {
                                        if (vyronUser == null) {
                                            LaunchedEffect(Unit) { onDestinationChange(VyronDestination.HOME) }
                                        } else {
                                            NotificationsScreen(
                                                notifications = notifications,
                                                onBack = { onDestinationChange(VyronDestination.HOME) },
                                                onMarkRead = { id -> viewModel.markNotificationRead(id) }
                                            )
                                        }
                                    }

                                    VyronDestination.ADMIN -> {
                                        if (vyronUser == null || !vyronUser.isAdminUser) {
                                            LaunchedEffect(Unit) { onDestinationChange(VyronDestination.HOME) }
                                        } else {
                                            AdminPanelRoute(
                                                currentUser = vyronUser,
                                                settings = settings,
                                                accessRules = publicAccessRules,
                                                brandConfig = brandConfig,
                                                heroBanner = heroBannerConfig,
                                                products = catalogProducts,
                                                services = catalogServices,
                                                onBack = { onDestinationChange(VyronDestination.HOME) },
                                                onFeedback = { msg, isErr -> viewModel.showFeedback(msg, isErr) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ProfileDrawer(
                visible = drawerOpen,
                user = vyronUser,
                userPhotoUrl = authPhotoUrl,
                copy = copy,
                unreadCount = unreadCount,
                savedCount = savedIds.size,
                logoUrl = brandConfig.logoUrl,
                brandName = brandConfig.brandName,
                onDismiss = { drawerOpen = false },
                onNavigateProfile = { openProfileWithSheet(null, "My Profile") },
                onNavigateAccountSettings = { openProfileWithSheet(ProfileSheetKind.EDIT_PROFILE, "Account Settings") },
                onNavigateOrders = { openProfileWithSheet(ProfileSheetKind.MY_ORDERS, "My Orders") },
                onNavigateMembership = { onDestinationChange(VyronDestination.MEMBERSHIP) },
                onNavigateWallet = { navigateProtectedOrGuest(VyronDestination.WALLET, "Wallet & Transactions") },
                onNavigateSavedItems = {
                    if (vyronUser == null) navigateProtectedOrGuest(VyronDestination.SHOP, "Saved Items")
                    else openProfileWithSheet(ProfileSheetKind.SAVED_ITEMS, "Saved Items")
                },
                onNavigateNotifications = { navigateProtectedOrGuest(VyronDestination.NOTIFICATIONS, "Notifications") },
                onNavigateLanguageSettings = { showAppearanceSheet = true },
                onNavigateThemeSettings = { showAppearanceSheet = true },
                onNavigateSupport = { onDestinationChange(VyronDestination.SUPPORT) },
                onNavigateReferralHub = { navigateProtectedOrGuest(VyronDestination.REFERRAL_HUB, "Referral Dashboard") },
                onNavigateAdmin = { onDestinationChange(VyronDestination.ADMIN) },
                onSignInClick = {
                    onShowAuthPrompt(
                        AuthPromptRequest(
                            title = "Sign In to VYRON",
                            body = "Sign in with Google to access orders, wallet, referrals, and notifications.",
                            summary = null
                        )
                    )
                },
                onLogout = signOutAction
            )
        }

        if (showAppearanceSheet) {
            ModalBottomSheet(onDismissRequest = { showAppearanceSheet = false }) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)) {
                    Text("Language & Theme Settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Text("Language", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = activeLang == "en",
                            onClick = {
                                viewModel.setLanguage("en")
                                if (vyronUser != null) {
                                    viewModel.updateProfilePreferences(vyronUser, vyronUser.name, vyronUser.phone, vyronUser.phoneConsentToReferrer, "en", activeTheme)
                                }
                            },
                            label = { Text("English") }
                        )
                        FilterChip(
                            selected = activeLang == "bn",
                            onClick = {
                                viewModel.setLanguage("bn")
                                if (vyronUser != null) {
                                    viewModel.updateProfilePreferences(vyronUser, vyronUser.name, vyronUser.phone, vyronUser.phoneConsentToReferrer, "bn", activeTheme)
                                }
                            },
                            label = { Text("বাংলা") }
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Theme Mode", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("system" to "System", "light" to "Light", "dark" to "Dark").forEach { (key, label) ->
                            FilterChip(
                                selected = activeTheme == key,
                                onClick = {
                                    viewModel.setTheme(key)
                                    if (vyronUser != null) {
                                        viewModel.updateProfilePreferences(vyronUser, vyronUser.name, vyronUser.phone, vyronUser.phoneConsentToReferrer, activeLang, key)
                                    }
                                },
                                label = { Text(label) }
                            )
                        }
                    }
                    Spacer(Modifier.height(22.dp))
                }
            }
        }

        authPrompt?.let { prompt ->
            AuthPromptModal(
                reasonTitle = prompt.title,
                reasonBody = prompt.body,
                preservedSummary = prompt.summary,
                logoUrl = brandConfig.logoUrl,
                onDismiss = { onDismissAuthPrompt(true) },
                onAuthSuccess = onAuthCompleted
            )
        }
    }
}

@Composable
private fun AdminPanelRoute(
    currentUser: VyronUser,
    settings: ReferralSettings,
    accessRules: Map<String, String>,
    brandConfig: BrandConfig,
    heroBanner: HeroBannerConfig,
    products: List<ServiceCatalogItem>,
    services: List<ServiceCatalogItem>,
    onBack: () -> Unit,
    onFeedback: (String, Boolean) -> Unit
) {
    val adminVm: AdminViewModel = viewModel(
        key = "admin_${currentUser.uid}",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                AdminViewModel(AdminCommissionEngine(db), currentUser.uid)
            }
        }
    )
    val adminFeedback by adminVm.adminFeedback.collectAsStateWithLifecycle()
    LaunchedEffect(adminFeedback) {
        adminFeedback?.let {
            onFeedback(it.message, it.isError)
            adminVm.clearFeedback()
        }
    }

    val usersState by adminVm.allUsers.collectAsStateWithLifecycle()
    val referralsState by adminVm.allReferrals.collectAsStateWithLifecycle()
    val paymentsState by adminVm.allMembershipPayments.collectAsStateWithLifecycle()
    val transactionsState by adminVm.allTransactions.collectAsStateWithLifecycle()
    val commissionsState by adminVm.allCommissions.collectAsStateWithLifecycle()
    val withdrawalsState by adminVm.allWithdrawals.collectAsStateWithLifecycle()
    val depositsState by adminVm.allDeposits.collectAsStateWithLifecycle()
    val auditState by adminVm.auditLogs.collectAsStateWithLifecycle()
    val supportMessagesState by adminVm.allSupportMessages.collectAsStateWithLifecycle()
    val isBusy by adminVm.isBusy.collectAsStateWithLifecycle()

    AdminPanelScreen(
        currentUser = currentUser,
        settings = settings,
        users = (usersState as? UiState.Success)?.data ?: emptyList(),
        referrals = (referralsState as? UiState.Success)?.data ?: emptyList(),
        payments = (paymentsState as? UiState.Success)?.data ?: emptyList(),
        transactions = (transactionsState as? UiState.Success)?.data ?: emptyList(),
        commissions = (commissionsState as? UiState.Success)?.data ?: emptyList(),
        withdrawals = (withdrawalsState as? UiState.Success)?.data ?: emptyList(),
        deposits = (depositsState as? UiState.Success)?.data ?: emptyList(),
        auditLogs = (auditState as? UiState.Success)?.data ?: emptyList(),
        accessRules = accessRules,
        brandConfig = brandConfig,
        heroBanner = heroBanner,
        products = products,
        services = services,
        supportMessages = (supportMessagesState as? UiState.Success)?.data ?: emptyList(),
        isBusy = isBusy,
        onBack = onBack,
        onVerifyMembershipPayment = { id, approve, reason -> adminVm.verifyMembershipPayment(id, approve, reason) },
        onProcessTransaction = { id, act, reason -> adminVm.processServiceTransaction(id, act, reason) },
        onApproveCommission = { id, reason -> adminVm.approveCommission(id, reason) },
        onRejectCommission = { id, reason -> adminVm.rejectCommission(id, reason) },
        onProcessWithdrawal = { id, st, note -> adminVm.processWithdrawal(id, st, note) },
        onProcessDeposit = { id, approve, note -> adminVm.processDeposit(id, approve, note) },
        onToggleUserFraudSuspend = { uid, susp, flag, reason -> adminVm.toggleUserFraudSuspension(uid, susp, flag, reason) },
        onAdjustWallet = { uid, delta, reason -> adminVm.adjustUserWallet(uid, delta, reason) },
        onSaveSettings = { s -> adminVm.saveReferralSettings(s) },
        onSaveAccessRules = { rules -> adminVm.savePublicServiceAccessRules(rules) },
        onSaveBrandConfig = { cfg -> adminVm.saveBrandConfig(cfg) },
        onSaveHeroBannerConfig = { banner -> adminVm.saveHeroBannerConfig(banner) },
        onUpsertProduct = { prod -> adminVm.upsertCatalogProduct(prod) },
        onDeleteProduct = { prodId -> adminVm.deleteCatalogProduct(prodId) },
        onUpsertService = { svc, access -> adminVm.upsertCatalogService(svc, access) },
        onDeleteService = { svcId -> adminVm.deleteCatalogService(svcId) },
        onReplySupport = { uid, name, msg -> adminVm.replyToSupport(uid, name, msg) }
    )
}

@Composable
private fun VyronLiquidNavRail(
    current: VyronDestination,
    copy: VyronCopy,
    onSelect: (VyronDestination) -> Unit
) {
    val glass = LocalVyronGlass.current
    Surface(
        modifier = Modifier
            .fillMaxHeight()
            .width(102.dp)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(start = 10.dp, top = 10.dp, bottom = 10.dp),
        shape = RoundedCornerShape(28.dp),
        color = glass.glassFillElevated,
        border = BorderStroke(1.dp, glass.glassBorder),
        shadowElevation = 10.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 18.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            BottomNavItem(copy.home, Icons.Rounded.Home, current == VyronDestination.HOME, "nav_home") {
                onSelect(VyronDestination.HOME)
            }
            BottomNavItem(copy.shop, Icons.Rounded.ShoppingBag, current == VyronDestination.SHOP, "nav_shop") {
                onSelect(VyronDestination.SHOP)
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("nav_membership")
                    .clickable { onSelect(VyronDestination.MEMBERSHIP) }
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .shadow(10.dp, CircleShape, ambientColor = VyronMagenta, spotColor = VyronMagenta)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(VyronMagentaDeep, VyronMagentaBright)))
                        .border(1.5.dp, VyronGoldBright, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = copy.membership, tint = VyronGoldBright, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = copy.membershipTwoLine,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (current == VyronDestination.MEMBERSHIP) VyronMagenta else glass.textSecondary,
                    fontWeight = if (current == VyronDestination.MEMBERSHIP) FontWeight.Bold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }
            BottomNavItem(copy.services, Icons.Rounded.Apps, current == VyronDestination.SERVICES, "nav_services") {
                onSelect(VyronDestination.SERVICES)
            }
            BottomNavItem(copy.support, Icons.Rounded.SupportAgent, current == VyronDestination.SUPPORT, "nav_support") {
                onSelect(VyronDestination.SUPPORT)
            }
        }
    }
}

@Composable
private fun VyronLiquidBottomBar(
    current: VyronDestination,
    copy: VyronCopy,
    onSelect: (VyronDestination) -> Unit
) {
    val glass = LocalVyronGlass.current
    val barShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 18.dp,
                    shape = barShape,
                    ambientColor = glass.shadowColor,
                    spotColor = glass.shadowColor
                ),
            shape = barShape,
            color = if (glass.isDark) glass.glassFillElevated else Color(0xFFFFEDF4).copy(alpha = 0.94f),
            border = BorderStroke(1.dp, glass.glassBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.Bottom
            ) {
                BottomNavItem(copy.home, Icons.Rounded.Home, current == VyronDestination.HOME, "nav_home") {
                    onSelect(VyronDestination.HOME)
                }
                BottomNavItem(copy.shop, Icons.Rounded.ShoppingBag, current == VyronDestination.SHOP, "nav_shop") {
                    onSelect(VyronDestination.SHOP)
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("nav_membership")
                        .clickable { onSelect(VyronDestination.MEMBERSHIP) }
                        .padding(horizontal = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .offset(y = (-12).dp)
                            .size(50.dp)
                            .shadow(14.dp, CircleShape, ambientColor = VyronMagenta, spotColor = VyronGoldBright)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(Color(0xFFF43F8E), VyronMagenta, VyronMagentaDeep)))
                            .border(2.dp, VyronGoldBright, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.WorkspacePremium,
                            contentDescription = copy.membership,
                            tint = VyronGoldBright,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Text(
                        text = copy.membershipTwoLine,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (current == VyronDestination.MEMBERSHIP) VyronMagenta else glass.textSecondary,
                        fontWeight = if (current == VyronDestination.MEMBERSHIP) FontWeight.Bold else FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        modifier = Modifier.offset(y = (-4).dp)
                    )
                }
                BottomNavItem(copy.services, Icons.Rounded.Apps, current == VyronDestination.SERVICES, "nav_services") {
                    onSelect(VyronDestination.SERVICES)
                }
                BottomNavItem(copy.support, Icons.Rounded.SupportAgent, current == VyronDestination.SUPPORT, "nav_support") {
                    onSelect(VyronDestination.SUPPORT)
                }
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    val glass = LocalVyronGlass.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(tag)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) VyronMagenta else glass.textPrimary.copy(alpha = 0.72f),
            modifier = Modifier.size(23.dp)
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) VyronMagenta else glass.textPrimary.copy(alpha = 0.76f),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
