package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.onGoogleSignInClicked
import com.example.ui.components.GlossyCapsuleButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.VyronOfficialLogo
import com.example.ui.components.VyronSilkBackground
import com.example.ui.theme.LocalVyronGlass
import com.example.ui.theme.StatusCrimson
import com.example.ui.theme.VyronGold
import com.example.ui.theme.VyronMagenta

@Composable
fun AuthScreen(
    logoUrl: String = "",
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    VyronSilkBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                VyronOfficialLogo(
                    logoUrl = logoUrl,
                    size = 132.dp,
                    cornerRadius = 28.dp,
                    padding = 8.dp
                )

                Spacer(Modifier.height(22.dp))

                Text(
                    text = "VYRON",
                    style = MaterialTheme.typography.displaySmall,
                    color = LocalVyronGlass.current.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "One Platform. Endless Possibilities.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = LocalVyronGlass.current.textSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(24.dp))

                LiquidGlassCard(
                    elevated = true,
                    padding = PaddingValues(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = VyronMagenta,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Secure VYRON Access",
                            style = MaterialTheme.typography.titleMedium,
                            color = LocalVyronGlass.current.textPrimary
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Sign in with Google to access VYRON shopping, mobile recharge, Business Membership, referral wallet, and cashback.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LocalVyronGlass.current.textSecondary
                    )
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = VyronGold.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.CardGiftcard,
                                contentDescription = null,
                                tint = VyronGold
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "New accounts can apply an optional referral code during VYRON onboarding.",
                                style = MaterialTheme.typography.bodySmall,
                                color = LocalVyronGlass.current.textPrimary
                            )
                        }
                    }

                    if (!errorMessage.isNullOrBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusCrimson
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    GlossyCapsuleButton(
                        text = "Sign in with Google",
                        icon = Icons.Rounded.AccountCircle,
                        loading = isLoading,
                        tag = "google_signin_button",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            errorMessage = null
                            isLoading = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isLoading = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isLoading = false
                                    errorMessage = msg
                                },
                                scope = scope,
                                onAuthCancelled = {
                                    isLoading = false
                                }
                            )
                        }
                    )
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Protected by Firebase Authentication & Zero-Trust Ledger Rules",
                    style = MaterialTheme.typography.labelSmall,
                    color = LocalVyronGlass.current.textSecondary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthPromptModal(
    reasonTitle: String,
    reasonBody: String,
    preservedSummary: String?,
    logoUrl: String = "",
    onDismiss: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            VyronOfficialLogo(
                logoUrl = logoUrl,
                size = 64.dp,
                cornerRadius = 18.dp,
                padding = 4.dp
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = reasonTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = reasonBody,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (!preservedSummary.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = VyronGold.copy(alpha = 0.16f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = VyronGold)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = preservedSummary,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
            if (!errorMessage.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(errorMessage!!, style = MaterialTheme.typography.bodySmall, color = StatusCrimson)
            }
            Spacer(Modifier.height(18.dp))
            GlossyCapsuleButton(
                text = "Sign in / Create Account with Google",
                icon = Icons.Rounded.AccountCircle,
                loading = isLoading,
                tag = "prompt_google_signin_button",
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    errorMessage = null
                    isLoading = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isLoading = false
                        }
                    )
                }
            )
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("continue_as_guest_button")
            ) {
                Text("Continue Browsing as Guest")
            }
            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
fun OnboardingScreen(
    defaultName: String,
    defaultEmail: String,
    isBusy: Boolean,
    errorText: String?,
    preservedActionSummary: String? = null,
    logoUrl: String = "",
    preferredLanguage: String,
    preferredTheme: String,
    onSubmit: (
        name: String,
        email: String,
        phone: String,
        phoneConsent: Boolean,
        referralCode: String
    ) -> Unit,
    onSignOut: () -> Unit
) {
    var fullName by remember(defaultName) { mutableStateOf(defaultName) }
    var mobileNumber by remember { mutableStateOf("") }
    var referralCode by remember { mutableStateOf("") }
    var consentPhone by remember { mutableStateOf(false) }

    VyronSilkBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(18.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 500.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                VyronOfficialLogo(
                    logoUrl = logoUrl,
                    size = 76.dp,
                    cornerRadius = 20.dp,
                    padding = 5.dp
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Complete VYRON Registration",
                    style = MaterialTheme.typography.headlineMedium,
                    color = LocalVyronGlass.current.textPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Verify your details and optionally link a referral code before entering VYRON.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LocalVyronGlass.current.textSecondary,
                    textAlign = TextAlign.Center
                )
                if (!preservedActionSummary.isNullOrBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = VyronGold.copy(alpha = 0.16f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = preservedActionSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = LocalVyronGlass.current.textPrimary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))

                LiquidGlassCard(elevated = true, modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full Name") },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_name_input")
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = defaultEmail,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Email Address") },
                        leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = mobileNumber,
                        onValueChange = { mobileNumber = it },
                        label = { Text("Mobile Number (Bangladesh)") },
                        placeholder = { Text("01XXXXXXXXX") },
                        leadingIcon = { Icon(Icons.Rounded.PhoneAndroid, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_phone_input")
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = referralCode,
                        onValueChange = { referralCode = it.uppercase() },
                        label = { Text("Referral Code (Optional)") },
                        placeholder = { Text("Enter referral code") },
                        supportingText = {
                            Text("Have a referral code? Enter it here. You can also leave it blank.")
                        },
                        leadingIcon = { Icon(Icons.Rounded.CardGiftcard, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_referral_input")
                    )

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = consentPhone,
                            onCheckedChange = { consentPhone = it },
                            colors = CheckboxDefaults.colors(checkedColor = VyronMagenta)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Allow my referrer to see my full mobile number (masked by default as 01XXXXXXXXX).",
                            style = MaterialTheme.typography.bodySmall,
                            color = LocalVyronGlass.current.textSecondary
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = VyronMagenta.copy(alpha = 0.08f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = VyronMagenta, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Once confirmed, referral attribution is permanently locked.",
                                style = MaterialTheme.typography.bodySmall,
                                color = LocalVyronGlass.current.textPrimary
                            )
                        }
                    }

                    if (!errorText.isNullOrBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = errorText,
                            style = MaterialTheme.typography.bodySmall,
                            color = StatusCrimson
                        )
                    }

                    Spacer(Modifier.height(18.dp))
                    GlossyCapsuleButton(
                        text = if (referralCode.isBlank()) "Continue Without Referral" else "Verify & Complete Registration",
                        loading = isBusy,
                        tag = "complete_onboarding_button",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            onSubmit(fullName, defaultEmail, mobileNumber, consentPhone, referralCode)
                        }
                    )
                    Spacer(Modifier.height(10.dp))
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        androidx.compose.material3.TextButton(onClick = onSignOut) {
                            Text("Cancel & continue as Guest")
                        }
                    }
                }
            }
        }
    }
}
