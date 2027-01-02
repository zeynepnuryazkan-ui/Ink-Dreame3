package com.example.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.LocalInkDreamsRepository
import com.example.data.model.GenderIdentity
import com.example.data.model.LocalAccountSummary
import com.example.ui.theme.BrassGold
import com.example.ui.theme.EditorialSerif
import com.example.ui.theme.InkNavyDeep
import com.example.ui.theme.MarmaraTeal
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.Terracotta
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val TAG = "Auth"
private const val AUTH_PREFS_NAME = "ink_dreams_auth_prefs"
private const val KEY_EXPLICIT_SIGN_OUT = "explicit_sign_out"

fun isExplicitSignOut(context: Context): Boolean =
    context.applicationContext
        .getSharedPreferences(AUTH_PREFS_NAME, Context.MODE_PRIVATE)
        .getBoolean(KEY_EXPLICIT_SIGN_OUT, false)

fun setExplicitSignOut(context: Context, signedOut: Boolean) {
    context.applicationContext
        .getSharedPreferences(AUTH_PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(KEY_EXPLICIT_SIGN_OUT, signedOut)
        .apply()
}

private tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun resolveWebClientId(context: Context): String? =
    runCatching { context.getString(R.string.default_web_client_id) }
        .getOrNull()
        ?.takeIf { it.isNotBlank() }

suspend fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager
): String? {
    val activity = context.findActivity() ?: return null
    val appCtx = context.applicationContext
    if (FirebaseApp.getApps(appCtx).isEmpty()) {
        runCatching { FirebaseApp.initializeApp(appCtx) }
    }
    if (FirebaseApp.getApps(appCtx).isEmpty()) return null
    val existingUid = Firebase.auth.currentUser?.uid?.takeIf { it.isNotBlank() }
    if (existingUid != null) return existingUid
    val clientId = resolveWebClientId(context) ?: return null
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    return try {
        val cred = credentialManager.getCredential(activity, request).credential
        if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
            val authRes = Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
            authRes.user?.uid?.takeIf { it.isNotBlank() }
        } else {
            null
        }
    } catch (e: GetCredentialCancellationException) {
        null
    } catch (e: NoCredentialException) {
        null
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w(TAG, "Silent Google auto-sign-in skipped: ${e.message}")
        null
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: (String) -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Google giriş ekranı başlatılamadı (Activity bulunamadı).")
        return
    }
    val appCtx = context.applicationContext
    if (FirebaseApp.getApps(appCtx).isEmpty()) {
        runCatching { FirebaseApp.initializeApp(appCtx) }
    }
    if (FirebaseApp.getApps(appCtx).isEmpty()) {
        onAuthError("Firebase yapılandırması eksik. Oyun içi yazar hesabı ile devam edebilirsiniz.")
        return
    }
    val clientId = resolveWebClientId(context) ?: run {
        onAuthError("Google Web Client ID bulunamadı. Lütfen oyun içi yazar hesabıyla giriş yapın.")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val authRes = Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                val uid = authRes.user?.uid?.takeIf { it.isNotBlank() }
                if (uid == null) {
                    onAuthError("Google oturum kimliği alınamadı. Lütfen tekrar dene.")
                } else {
                    setExplicitSignOut(appCtx, false)
                    onAuthSuccess(uid)
                }
            } else {
                onAuthError("Beklenmeyen kimlik bilgisi türü.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In flow cancelled: ${e.message}", e)
            onAuthCancelled()
        } catch (e: NoCredentialException) {
            Log.w(TAG, "No Google credential found on device: ${e.message}", e)
            onAuthError("Bu cihazda aktif Google hesabı bulunamadı. Telefon Ayarları'ndan Google hesabı ekleyip tekrar dene.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Google ile bağlanılamadı.")
        }
    }
}

fun signOutGoogleAndClearCredentials(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    beforeSignOut: suspend () -> Unit = {},
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                beforeSignOut()
            } catch (e: Exception) {
                Log.w(TAG, "Pre-signout warning: ${e.message}")
            }
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(TAG, "Clear credential state warning: ${e.message}")
            } finally {
                runCatching { Firebase.auth.signOut() }
                onSignOutComplete()
            }
        }
    }
}

@Composable
fun AuthScreen(
    repository: LocalInkDreamsRepository,
    onAuthSuccess: (userId: String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    val savedAccounts by repository.observeSavedAccounts()
        .collectAsStateWithLifecycle(initialValue = emptyList())

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Giriş Yap, 1: Yeni Yazar

    // Login Form State
    var loginUsername by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var loginPasswordVisible by remember { mutableStateOf(false) }

    // Register Form State
    var registerUsername by remember { mutableStateOf("") }
    var registerDisplayName by remember { mutableStateOf("") }
    var registerPassword by remember { mutableStateOf("") }
    var registerPasswordVisible by remember { mutableStateOf(false) }
    var registerGender by remember { mutableStateOf(GenderIdentity.WOMAN) }
    var registerSecurityQuestion by remember { mutableStateOf(LocalInkDreamsRepository.SECURITY_QUESTIONS.first()) }
    var registerSecurityAnswer by remember { mutableStateOf("") }
    var registerQuestionMenuExpanded by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }
    var pendingUnlockAccount by remember { mutableStateOf<LocalAccountSummary?>(null) }
    var unlockPassword by remember { mutableStateOf("") }
    var unlockPasswordVisible by remember { mutableStateOf(false) }
    var unlockError by remember { mutableStateOf<String?>(null) }

    // Forgot Password & One-Time Recovery Code Dialog State
    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    var forgotInitialUsername by remember { mutableStateOf("") }
    var pendingRecoveryCode by remember { mutableStateOf<String?>(null) }
    var pendingRegisteredUserId by remember { mutableStateOf<String?>(null) }
    var pendingRegisteredUsername by remember { mutableStateOf("") }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_moda_auth_hero_1798635457269)
    } else null

    fun launchGoogleSignIn() {
        val credentialManager = CredentialManager.create(context)
        isLoading = true
        errorMessage = null
        infoMessage = null
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { uid ->
                scope.launch {
                    setExplicitSignOut(context, false)
                    val displayName = Firebase.auth.currentUser?.displayName ?: "Bulut Yazarı"
                    val res = repository.activateCloudAccount(uid, displayName)
                    isLoading = false
                    res.onSuccess { activatedUid ->
                        onAuthSuccess(activatedUid)
                    }.onFailure { err ->
                        errorMessage = err.localizedMessage ?: "Bulut oturumu başlatılamadı."
                    }
                }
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

    fun handleLogin() {
        if (loginUsername.isBlank()) {
            errorMessage = "Lütfen kullanıcı adını veya mahlasını gir."
            return
        }
        errorMessage = null
        isLoading = true
        scope.launch {
            val res = repository.loginInGame(loginUsername.trim(), loginPassword)
            isLoading = false
            res.onSuccess { uid ->
                setExplicitSignOut(context, false)
                loginPassword = ""
                onAuthSuccess(uid)
            }.onFailure { err ->
                errorMessage = err.localizedMessage ?: "Giriş yapılamadı. Bilgilerini kontrol et."
            }
        }
    }

    fun handleRegister() {
        if (registerUsername.isBlank()) {
            errorMessage = "Lütfen bir kullanıcı adı belirle."
            return
        }
        if (registerDisplayName.isBlank()) {
            errorMessage = "Lütfen kitaplarındaki imzanı (Yazar Adını) yaz."
            return
        }
        if (registerPassword.length < 4) {
            errorMessage = "Şifre en az 4 karakter olmalıdır."
            return
        }
        val useQuestion = registerSecurityQuestion.isNotBlank() && registerSecurityAnswer.isNotBlank()
        if (registerSecurityQuestion.isNotBlank() && registerSecurityAnswer.isNotBlank() && registerSecurityAnswer.trim().length < 2) {
            errorMessage = "Güvenlik sorusu cevabı en az 2 karakter olmalıdır."
            return
        }
        errorMessage = null
        isLoading = true
        scope.launch {
            val res = repository.registerInGameWithRecovery(
                username = registerUsername.trim(),
                displayName = registerDisplayName.trim(),
                password = registerPassword,
                preferredGender = registerGender.name,
                securityQuestion = if (useQuestion) registerSecurityQuestion else "",
                securityAnswer = if (useQuestion) registerSecurityAnswer else ""
            )
            isLoading = false
            res.onSuccess { created ->
                setExplicitSignOut(context, false)
                registerPassword = ""
                registerSecurityAnswer = ""
                pendingRegisteredUserId = created.userId
                pendingRegisteredUsername = registerUsername.trim()
                pendingRecoveryCode = created.recoveryCode
            }.onFailure { err ->
                errorMessage = err.localizedMessage ?: "Kayıt oluşturulamadı."
            }
        }
    }

    fun handleQuickGuest() {
        errorMessage = null
        isLoading = true
        scope.launch {
            val res = repository.quickStartGuest()
            isLoading = false
            res.onSuccess { uid ->
                setExplicitSignOut(context, false)
                onAuthSuccess(uid)
            }.onFailure { err ->
                errorMessage = err.localizedMessage ?: "Hızlı giriş başlatılamadı."
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InkNavyDeep)
    ) {
        // Hero Background Artwork
        AsyncImage(
            model = R.drawable.img_moda_auth_hero_1798635457269,
            contentDescription = "Kadıköy Moda sahilinde gün batımı",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Dark Editorial Gradient Mask
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to InkNavyDeep.copy(alpha = 0.50f),
                            0.28f to InkNavyDeep.copy(alpha = 0.72f),
                            0.60f to InkNavyDeep.copy(alpha = 0.94f),
                            1.0f to InkNavyDeep.copy(alpha = 0.98f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .widthIn(max = 480.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Pill
            Surface(
                shape = RoundedCornerShape(50),
                color = InkNavyDeep.copy(alpha = 0.82f),
                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoStories,
                        contentDescription = null,
                        tint = BrassGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "İSTANBUL · OYUN İÇİ YAZAR OTURUMU",
                        style = MaterialTheme.typography.labelMedium,
                        color = BrassGold,
                        letterSpacing = 1.1.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Game Logo & Subtitle
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "INK & DREAMS",
                    fontFamily = EditorialSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 38.sp,
                    lineHeight = 42.sp,
                    letterSpacing = 1.2.sp,
                    color = ParchmentLight,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Mürekkebin, vapur sesinin ve hikâyelerin şehri.",
                    fontFamily = EditorialSerif,
                    fontStyle = FontStyle.Italic,
                    fontSize = 16.sp,
                    color = ParchmentLight.copy(alpha = 0.90f),
                    textAlign = TextAlign.Center
                )
            }

            // Saved Accounts Quick Switcher (If any exist on device)
            if (savedAccounts.isNotEmpty()) {
                SavedAccountsCard(
                    accounts = savedAccounts,
                    isLoading = isLoading,
                    onSelectAccount = { acc ->
                        errorMessage = null
                        infoMessage = null
                        when {
                            acc.isQuickGuest -> {
                                isLoading = true
                                scope.launch {
                                    val res = repository.loginQuickSavedAccount(acc.userId)
                                    isLoading = false
                                    res.onSuccess { uid ->
                                        setExplicitSignOut(context, false)
                                        onAuthSuccess(uid)
                                    }.onFailure { err -> errorMessage = err.localizedMessage }
                                }
                            }
                            acc.username.startsWith("cloud_") -> {
                                launchGoogleSignIn()
                            }
                            else -> {
                                pendingUnlockAccount = acc
                                unlockPassword = ""
                                unlockPasswordVisible = false
                                unlockError = null
                            }
                        }
                    }
                )
            }

            // Main In-Game Auth Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = InkNavyDeep.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.50f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Mode Tabs
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color.Transparent,
                        contentColor = ParchmentLight,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = BrassGold,
                                height = 3.dp
                            )
                        },
                        divider = {
                            HorizontalDivider(color = BrassGold.copy(alpha = 0.25f))
                        }
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0; errorMessage = null },
                            text = {
                                Text(
                                    "Oturum Aç",
                                    fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selectedTab == 0) BrassGold else ParchmentLight.copy(alpha = 0.7f)
                                )
                            }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1; errorMessage = null },
                            text = {
                                Text(
                                    "Yeni Yazar",
                                    fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selectedTab == 1) BrassGold else ParchmentLight.copy(alpha = 0.7f)
                                )
                            }
                        )
                    }

                    // Error & Info Banners
                    if (errorMessage != null) {
                        Surface(
                            color = Terracotta.copy(alpha = 0.95f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage ?: "",
                                color = ParchmentLight,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    if (infoMessage != null) {
                        Surface(
                            color = MarmaraTeal.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = infoMessage ?: "",
                                color = ParchmentLight,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Tab 0: In-Game Login Form
                    if (selectedTab == 0) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = loginUsername,
                                onValueChange = { loginUsername = it },
                                label = { Text("Kullanıcı Adı veya Mahlas") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Person, contentDescription = null, tint = BrassGold)
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Text,
                                    imeAction = ImeAction.Next
                                ),
                                keyboardActions = KeyboardActions(
                                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                ),
                                colors = authTextFieldColors(),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("in_game_username_input")
                            )

                            OutlinedTextField(
                                value = loginPassword,
                                onValueChange = { loginPassword = it },
                                label = { Text("Şifre") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = BrassGold)
                                },
                                trailingIcon = {
                                    IconButton(onClick = { loginPasswordVisible = !loginPasswordVisible }) {
                                        Icon(
                                            imageVector = if (loginPasswordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = if (loginPasswordVisible) "Gizle" else "Göster",
                                            tint = ParchmentLight.copy(alpha = 0.7f)
                                        )
                                    }
                                },
                                singleLine = true,
                                visualTransformation = if (loginPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        focusManager.clearFocus()
                                        handleLogin()
                                    }
                                ),
                                colors = authTextFieldColors(),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("in_game_password_input")
                            )

                            Box(modifier = Modifier.fillMaxWidth()) {
                                TextButton(
                                    onClick = {
                                        forgotInitialUsername = loginUsername.trim()
                                        errorMessage = null
                                        infoMessage = null
                                        showForgotPasswordDialog = true
                                    },
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .height(48.dp)
                                        .testTag("forgot_password_button")
                                ) {
                                    Text(
                                        text = "Şifremi Unuttum? (Kod ile)",
                                        color = BrassGold,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    handleLogin()
                                },
                                enabled = !isLoading,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ParchmentLight,
                                    contentColor = InkNavyDeep
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("in_game_login_button")
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = InkNavyDeep,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text("Giriş yapılıyor...", fontWeight = FontWeight.Bold)
                                } else {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("İstanbul'a Giriş Yap", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                            }
                        }
                    }

                    // Tab 1: In-Game Register Form
                    if (selectedTab == 1) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = registerUsername,
                                onValueChange = { registerUsername = it },
                                label = { Text("Kullanıcı Adı (Giriş için)") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Person, contentDescription = null, tint = BrassGold)
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Text,
                                    imeAction = ImeAction.Next
                                ),
                                keyboardActions = KeyboardActions(
                                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                ),
                                colors = authTextFieldColors(),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("in_game_register_username_input")
                            )

                            OutlinedTextField(
                                value = registerDisplayName,
                                onValueChange = { registerDisplayName = it },
                                label = { Text("Yazar / İmza Adı (Örn: Orhan Kemal)") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Edit, contentDescription = null, tint = BrassGold)
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Text,
                                    imeAction = ImeAction.Next
                                ),
                                keyboardActions = KeyboardActions(
                                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                ),
                                colors = authTextFieldColors(),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("in_game_display_name_input")
                            )

                            OutlinedTextField(
                                value = registerPassword,
                                onValueChange = { registerPassword = it },
                                label = { Text("Şifre (En az 4 karakter)") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = BrassGold)
                                },
                                trailingIcon = {
                                    IconButton(onClick = { registerPasswordVisible = !registerPasswordVisible }) {
                                        Icon(
                                            imageVector = if (registerPasswordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = if (registerPasswordVisible) "Gizle" else "Göster",
                                            tint = ParchmentLight.copy(alpha = 0.7f)
                                        )
                                    }
                                },
                                singleLine = true,
                                visualTransformation = if (registerPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        focusManager.clearFocus()
                                        handleRegister()
                                    }
                                ),
                                colors = authTextFieldColors(),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("in_game_register_password_input")
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Karakter Cinsiyeti (Giriş Tercihi)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrassGold,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                ) {
                                    GenderIdentity.entries.forEach { g ->
                                        val selected = registerGender == g
                                        FilterChip(
                                            selected = selected,
                                            onClick = { registerGender = g },
                                            label = { Text("${g.icon} ${g.label}") },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = BrassGold,
                                                selectedLabelColor = InkNavyDeep,
                                                containerColor = InkNavyDeep.copy(alpha = 0.65f),
                                                labelColor = ParchmentLight
                                            ),
                                            modifier = Modifier.testTag("register_gender_${g.name.lowercase()}")
                                        )
                                    }
                                }
                            }

                            // Optional Security Question for offline password recovery
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Güvenlik Sorusu (Şifre kurtarma için, isteğe bağlı)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrassGold,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = { registerQuestionMenuExpanded = true },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.50f)),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = InkNavyDeep.copy(alpha = 0.55f),
                                            contentColor = ParchmentLight
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("register_security_question_picker")
                                    ) {
                                        Text(
                                            text = registerSecurityQuestion.ifBlank { "Soru seç..." },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                            textAlign = TextAlign.Start,
                                            fontSize = 12.5.sp
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.ArrowDropDown,
                                            contentDescription = "Güvenlik sorusu seç",
                                            tint = BrassGold
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = registerQuestionMenuExpanded,
                                        onDismissRequest = { registerQuestionMenuExpanded = false },
                                        modifier = Modifier.background(InkNavyDeep)
                                    ) {
                                        LocalInkDreamsRepository.SECURITY_QUESTIONS.forEach { question ->
                                            DropdownMenuItem(
                                                text = { Text(question, color = ParchmentLight, fontSize = 13.sp) },
                                                onClick = {
                                                    registerSecurityQuestion = question
                                                    registerQuestionMenuExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = registerSecurityAnswer,
                                    onValueChange = { registerSecurityAnswer = it },
                                    label = { Text("Güvenlik Cevabı (Boş bırakırsan yalnızca kurtarma kodu kullanılır)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                    colors = authTextFieldColors(),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("in_game_register_security_answer_input")
                                )
                            }

                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    handleRegister()
                                },
                                enabled = !isLoading,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrassGold,
                                    contentColor = InkNavyDeep
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("in_game_register_button")
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = InkNavyDeep,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text("Yazar kaydı yapılıyor...", fontWeight = FontWeight.Bold)
                                } else {
                                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Karakteri Oluştur & Başla", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                            }
                        }
                    }

                    // Fast-Track Guest Button
                    OutlinedButton(
                        onClick = {
                            focusManager.clearFocus()
                            handleQuickGuest()
                        },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = InkNavyDeep.copy(alpha = 0.50f),
                            contentColor = BrassGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("quick_guest_login_button")
                    ) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "⚡ Hızlı Giriş (Kayıt Olmadan Misafir Yazar)",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp
                        )
                    }

                    // Multiplayer & Local Connection Notice
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(InkNavyDeep.copy(alpha = 0.60f))
                            .border(1.dp, MarmaraTeal.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            tint = MarmaraTeal,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Oyun içi/misafir girişle aynı Wi-Fi veya Hotspot'taki arkadaşlarınla Google olmadan da oynayabilirsin. Farklı şehirlerden bağlanmak için alttan Google ile eşle.",
                            style = MaterialTheme.typography.labelSmall,
                            color = ParchmentLight.copy(alpha = 0.85f),
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            // Optional / Secondary Google Cloud Backup (Non-blocking)
            OptionalGoogleBackupRow(
                isLoading = isLoading,
                onGoogleSignIn = { launchGoogleSignIn() }
            )
        }

        // Password verification dialog for protected saved author accounts
        pendingUnlockAccount?.let { acc ->
            AlertDialog(
                onDismissRequest = {
                    if (!isLoading) {
                        pendingUnlockAccount = null
                        unlockPassword = ""
                        unlockError = null
                    }
                },
                containerColor = InkNavyDeep,
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = BrassGold)
                        Text(
                            text = acc.penName.ifBlank { acc.displayName },
                            color = ParchmentLight,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "@${acc.username} yazar hesabını açmak için şifreni gir. Tüm taslak ve kitap bilgilerin şifreyle korunur.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ParchmentLight.copy(alpha = 0.85f)
                        )
                        if (unlockError != null) {
                            Surface(
                                color = Terracotta.copy(alpha = 0.92f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = unlockError ?: "",
                                    color = ParchmentLight,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }
                        }
                        OutlinedTextField(
                            value = unlockPassword,
                            onValueChange = { unlockPassword = it; unlockError = null },
                            label = { Text("Şifre") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = BrassGold)
                            },
                            trailingIcon = {
                                IconButton(onClick = { unlockPasswordVisible = !unlockPasswordVisible }) {
                                    Icon(
                                        imageVector = if (unlockPasswordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = if (unlockPasswordVisible) "Gizle" else "Göster",
                                        tint = ParchmentLight.copy(alpha = 0.7f)
                                    )
                                }
                            },
                            singleLine = true,
                            visualTransformation = if (unlockPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            colors = authTextFieldColors(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("unlock_saved_account_password_input")
                        )
                        TextButton(
                            onClick = {
                                forgotInitialUsername = acc.username
                                pendingUnlockAccount = null
                                unlockPassword = ""
                                unlockError = null
                                showForgotPasswordDialog = true
                            },
                            modifier = Modifier
                                .align(Alignment.End)
                                .height(48.dp)
                                .testTag("unlock_forgot_password_button")
                        ) {
                            Text(
                                text = "Şifremi Unuttum? (Kod ile)",
                                color = BrassGold,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = {
                            pendingUnlockAccount = null
                            unlockPassword = ""
                            unlockError = null
                        },
                        enabled = !isLoading,
                        border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.5f))
                    ) {
                        Text("Vazgeç", color = ParchmentLight)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (unlockPassword.isBlank()) {
                                unlockError = "Lütfen şifreni gir."
                                return@Button
                            }
                            isLoading = true
                            unlockError = null
                            val entered = unlockPassword
                            scope.launch {
                                val res = repository.loginQuickSavedAccount(acc.userId, entered)
                                isLoading = false
                                res.onSuccess { uid ->
                                    unlockPassword = ""
                                    pendingUnlockAccount = null
                                    onAuthSuccess(uid)
                                }.onFailure { err ->
                                    unlockError = err.localizedMessage ?: "Şifre hatalı."
                                }
                            }
                        },
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrassGold,
                            contentColor = InkNavyDeep
                        ),
                        modifier = Modifier.testTag("unlock_saved_account_confirm_button")
                    ) {
                        Text(if (isLoading) "Doğrulanıyor..." else "Kilidi Aç", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        if (showForgotPasswordDialog) {
            ForgotPasswordDialog(
                initialUsername = forgotInitialUsername,
                repository = repository,
                onDismiss = { showForgotPasswordDialog = false },
                onPasswordResetSuccess = { resetUser, msg ->
                    showForgotPasswordDialog = false
                    selectedTab = 0
                    if (resetUser.isNotBlank()) {
                        loginUsername = resetUser
                    }
                    loginPassword = ""
                    errorMessage = null
                    infoMessage = msg
                }
            )
        }

        if (pendingRecoveryCode != null && pendingRegisteredUserId != null) {
            RecoveryCodeNoticeDialog(
                recoveryCode = pendingRecoveryCode!!,
                username = pendingRegisteredUsername,
                isRotation = false,
                onDismiss = {
                    val uid = pendingRegisteredUserId!!
                    pendingRecoveryCode = null
                    pendingRegisteredUserId = null
                    onAuthSuccess(uid)
                }
            )
        }
    }
}

@Composable
private fun SavedAccountsCard(
    accounts: List<LocalAccountSummary>,
    isLoading: Boolean,
    onSelectAccount: (LocalAccountSummary) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = InkNavyDeep.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = BrassGold,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Bu Cihazdaki Kayıtlı Yazarlar · Şifre Korumalı",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = BrassGold
                )
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(accounts) { acc ->
                    val isCloud = !acc.isQuickGuest && acc.username.startsWith("cloud_")
                    val isProtectedLocal = !acc.isQuickGuest && !isCloud
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ParchmentLight.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.35f)),
                        modifier = Modifier.clickable(enabled = !isLoading) { onSelectAccount(acc) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(BrassGold),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = (acc.penName.ifBlank { acc.displayName }).take(1).uppercase(),
                                    fontWeight = FontWeight.Bold,
                                    color = InkNavyDeep,
                                    fontSize = 15.sp
                                )
                            }

                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = acc.penName.ifBlank { acc.displayName },
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ParchmentLight,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (isProtectedLocal) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = "Şifre korumalı hesap",
                                            tint = BrassGold,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    } else if (isCloud) {
                                        Icon(
                                            imageVector = Icons.Rounded.CloudDone,
                                            contentDescription = "Google ile korunan hesap",
                                            tint = MarmaraTeal,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = when {
                                        acc.isQuickGuest -> "Misafir"
                                        isCloud -> "Google Hesabı"
                                        else -> "@${acc.username}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ParchmentLight.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionalGoogleBackupRow(
    isLoading: Boolean,
    onGoogleSignIn: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = InkNavyDeep.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, MarmaraTeal.copy(alpha = 0.70f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CloudDone,
                    contentDescription = null,
                    tint = MarmaraTeal,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Çevrimiçi Çok Oyunculu (Firebase Bulut)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = ParchmentLight
                )
            }
            OutlinedButton(
                onClick = onGoogleSignIn,
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BrassGold.copy(alpha = 0.80f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MarmaraTeal.copy(alpha = 0.28f),
                    contentColor = ParchmentLight
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("optional_google_signin_button")
            ) {
                Icon(Icons.Rounded.Public, contentDescription = null, tint = BrassGold, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Google ile Çevrimiçi Giriş Yap",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
internal fun authTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = ParchmentLight,
    unfocusedTextColor = ParchmentLight,
    focusedBorderColor = BrassGold,
    unfocusedBorderColor = BrassGold.copy(alpha = 0.40f),
    focusedLabelColor = BrassGold,
    unfocusedLabelColor = ParchmentLight.copy(alpha = 0.70f),
    cursorColor = BrassGold,
    focusedContainerColor = InkNavyDeep.copy(alpha = 0.70f),
    unfocusedContainerColor = InkNavyDeep.copy(alpha = 0.50f)
)
