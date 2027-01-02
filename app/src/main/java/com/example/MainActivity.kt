package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AccountBackupDialog
import com.example.auth.AuthScreen
import com.example.auth.ManageRecoveryCodeDialog
import com.example.auth.attemptAutoSignIn
import com.example.auth.isExplicitSignOut
import com.example.auth.onGoogleSignInClicked
import com.example.auth.setExplicitSignOut
import com.example.auth.signOutGoogleAndClearCredentials
import com.example.data.local.LocalAccountEntity
import com.example.data.local.LocalInkDreamsRepository
import com.example.data.model.GenderIdentity
import com.example.data.remote.CloudMultiplayerRepository
import com.example.data.remote.LanMultiplayerManager
import com.example.ui.GameViewModel
import com.example.ui.GameWorldScreen
import com.example.ui.ProfileUiState
import com.example.ui.creator.CharacterCreatorScreen
import com.example.ui.theme.InkAndDreamsTheme
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkNavy
import com.example.ui.theme.MarmaraTeal
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.Terracotta
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InkAndDreamsTheme {
                InkDreamsAppRoot()
            }
        }
    }
}

private fun observeFirebaseAuthUser(context: Context): Flow<FirebaseUser?> = callbackFlow {
    val appCtx = context.applicationContext
    if (FirebaseApp.getApps(appCtx).isEmpty()) {
        runCatching { FirebaseApp.initializeApp(appCtx) }
    }
    if (FirebaseApp.getApps(appCtx).isEmpty()) {
        trySend(null)
        close()
        return@callbackFlow
    }
    val auth = Firebase.auth
    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        trySend(firebaseAuth.currentUser)
    }
    auth.addAuthStateListener(listener)
    awaitClose { auth.removeAuthStateListener(listener) }
}

@Composable
private fun InkDreamsAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember(context) { LocalInkDreamsRepository(context.applicationContext) }

    val activeUserPair by remember(repository) {
        repository.observeActiveUserId().map { true to it }
    }.collectAsStateWithLifecycle(initialValue = false to null)
    val dbSessionLoaded = activeUserPair.first
    val activeUserId = activeUserPair.second

    val fbUserPair by remember(context) {
        observeFirebaseAuthUser(context).map { true to it }
    }.collectAsStateWithLifecycle(initialValue = false to null)
    val firebaseAuthLoaded = fbUserPair.first
    val firebaseUser = fbUserPair.second

    var startupCheckDone by remember { mutableStateOf(false) }

    LaunchedEffect(dbSessionLoaded, firebaseAuthLoaded) {
        if (!dbSessionLoaded || !firebaseAuthLoaded || startupCheckDone) return@LaunchedEffect
        try {
            val storedUid = repository.getActiveUserIdOnce()
            val explicitSignedOut = isExplicitSignOut(context)
            val currentFbUser = firebaseUser
            if (storedUid == null) {
                if (currentFbUser != null && !explicitSignedOut) {
                    repository.activateCloudAccount(
                        currentFbUser.uid,
                        currentFbUser.displayName ?: "Bulut Yazarı"
                    )
                } else if (currentFbUser == null && !explicitSignedOut) {
                    val autoUid = attemptAutoSignIn(context, CredentialManager.create(context))
                    if (autoUid != null) {
                        setExplicitSignOut(context, false)
                        val name = runCatching { Firebase.auth.currentUser?.displayName }.getOrNull() ?: "Bulut Yazarı"
                        repository.activateCloudAccount(autoUid, name)
                    }
                }
            } else if (repository.isCloudAccountId(storedUid) && currentFbUser == null && !explicitSignedOut) {
                val autoUid = attemptAutoSignIn(context, CredentialManager.create(context))
                if (autoUid != null && autoUid != storedUid) {
                    val name = runCatching { Firebase.auth.currentUser?.displayName }.getOrNull() ?: "Bulut Yazarı"
                    repository.activateCloudAccount(autoUid, name)
                }
            }
        } finally {
            startupCheckDone = true
        }
    }

    val uid = activeUserId
    val dbId = stringResource(R.string.firestore_database_id)
    val cloudRepository = remember(context, uid, firebaseUser?.uid, dbId) {
        runCatching {
            val appCtx = context.applicationContext
            if (uid != null && firebaseUser != null && firebaseUser.uid == uid) {
                if (FirebaseApp.getApps(appCtx).isEmpty()) {
                    FirebaseApp.initializeApp(appCtx)
                }
                val db = FirebaseFirestore.getInstance(dbId)
                CloudMultiplayerRepository(db, Firebase.auth)
            } else null
        }.getOrNull()
    }

    if (!dbSessionLoaded || !firebaseAuthLoaded || !startupCheckDone) {
        StartupLoadingScreen("Oturum ve hesap verileri kontrol ediliyor...")
        return
    }

    if (uid == null) {
        AuthScreen(
            repository = repository,
            onAuthSuccess = { /* activeUserId StateFlow automatically transitions host */ }
        )
    } else {
        key(uid) {
            var isCloudAccount by remember(uid) { mutableStateOf<Boolean?>(null) }
            LaunchedEffect(uid) {
                isCloudAccount = repository.isCloudAccountId(uid)
            }
            val resolvedIsCloud = isCloudAccount
            if (resolvedIsCloud == null) {
                StartupLoadingScreen("Hesap türü doğrulanıyor...")
            } else {
                val lanManager = remember(context, uid) {
                    LanMultiplayerManager(context.applicationContext, uid)
                }
                DisposableEffect(lanManager) {
                    onDispose { lanManager.stop() }
                }
                AuthenticatedGameHost(
                    repository = repository,
                    cloudRepository = cloudRepository,
                    lanManager = lanManager,
                    currentUserId = uid,
                    isCloudAccount = resolvedIsCloud,
                    onSignOut = {
                        setExplicitSignOut(context, true)
                        val credentialManager = CredentialManager.create(context)
                        signOutGoogleAndClearCredentials(
                            credentialManager = credentialManager,
                            scope = scope,
                            beforeSignOut = {
                                lanManager.stop()
                                cloudRepository?.let { cloud ->
                                    runCatching { cloud.setOffline(uid) }
                                }
                            },
                            onSignOutComplete = {
                                scope.launch {
                                    repository.signOut()
                                }
                            }
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun StartupLoadingScreen(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ParchmentLight),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            CircularProgressIndicator(
                color = Terracotta,
                modifier = Modifier.size(38.dp),
                strokeWidth = 3.dp
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.titleMedium,
                color = InkNavy,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AuthenticatedGameHost(
    repository: LocalInkDreamsRepository,
    cloudRepository: CloudMultiplayerRepository?,
    lanManager: LanMultiplayerManager,
    currentUserId: String,
    isCloudAccount: Boolean,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val gameViewModel: GameViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                GameViewModel(
                    repository = repository,
                    currentUserId = currentUserId,
                    initialCloudRepository = cloudRepository,
                    lanManager = lanManager,
                    isCloudAccount = isCloudAccount
                )
            }
        }
    )

    LaunchedEffect(currentUserId, cloudRepository) {
        gameViewModel.onSessionActivated(cloudRepository)
    }

    val profileState by gameViewModel.profileState.collectAsStateWithLifecycle()
    val cloudGateState by gameViewModel.cloudGateState.collectAsStateWithLifecycle()
    val isCreating by gameViewModel.isCreatingCharacter.collectAsStateWithLifecycle()
    val creatorError by gameViewModel.creatorError.collectAsStateWithLifecycle()
    var reconnectingGoogle by remember { mutableStateOf(false) }
    var reconnectMessage by remember { mutableStateOf<String?>(null) }

    when (val state = profileState) {
        is ProfileUiState.Loading -> {
            StartupLoadingScreen("İstanbul ortak dünyası ve kayıtların yükleniyor...")
        }

        is ProfileUiState.NeedsCharacterCreation -> {
            var account by remember(currentUserId) { mutableStateOf<LocalAccountEntity?>(null) }
            var accountLoaded by remember(currentUserId) { mutableStateOf(false) }
            LaunchedEffect(currentUserId) {
                account = repository.getAccountSummary(currentUserId)
                accountLoaded = true
            }
            if (!accountLoaded) {
                StartupLoadingScreen("Yazar profili hazırlanıyor...")
            } else {
                val initialGender = GenderIdentity.entries.firstOrNull {
                    it.name == account?.preferredGender
                } ?: GenderIdentity.WOMAN
                CharacterCreatorScreen(
                    currentUserId = currentUserId,
                    initialDisplayName = account?.displayName?.ifBlank { "Yazar" } ?: "Yazar",
                    initialGender = initialGender,
                    isSaving = isCreating,
                    errorText = creatorError,
                    onCreateProfile = gameViewModel::createProfile
                )
            }
        }

        is ProfileUiState.Ready -> {
            var localAccount by remember(currentUserId) { mutableStateOf<LocalAccountEntity?>(null) }
            var showManageRecoveryDialog by remember(currentUserId) { mutableStateOf(false) }
            var showBackupDialog by remember(currentUserId) { mutableStateOf(false) }
            LaunchedEffect(currentUserId, showManageRecoveryDialog) {
                localAccount = repository.getAccountSummary(currentUserId)
            }
            val currentAcc = localAccount
            val canManageCode = currentAcc != null && repository.isLocalPasswordAccount(currentAcc)

            GameWorldScreen(
                viewModel = gameViewModel,
                profile = state.profile,
                onSignOut = {
                    gameViewModel.prepareForSignOut()
                    onSignOut()
                },
                onManageRecoveryCode = if (canManageCode) {
                    { showManageRecoveryDialog = true }
                } else {
                    null
                },
                onOpenBackupDialog = { showBackupDialog = true }
            )

            if (showManageRecoveryDialog && currentAcc != null) {
                ManageRecoveryCodeDialog(
                    userId = currentAcc.userId,
                    username = currentAcc.username,
                    hasExistingCode = currentAcc.recoveryCodeHash.isNotBlank(),
                    repository = repository,
                    onDismiss = { showManageRecoveryDialog = false }
                )
            }

            if (showBackupDialog) {
                AccountBackupDialog(
                    userId = currentUserId,
                    isCloudConnected = cloudRepository != null,
                    cloudGateState = cloudGateState,
                    repository = repository,
                    onManualCloudSync = if (cloudRepository != null) {
                        { gameViewModel.syncCloudBackupNow() }
                    } else {
                        null
                    },
                    onRetryCloudConnection = if (cloudRepository != null) {
                        { gameViewModel.retryCloudAccountLoad() }
                    } else {
                        null
                    },
                    onDismiss = { showBackupDialog = false }
                )
            }
        }

        is ProfileUiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ParchmentLight)
                    .padding(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Hesap ve Veri Koruma",
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkNavy
                    )
                    Text(
                        text = reconnectMessage ?: state.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted,
                        textAlign = TextAlign.Center
                    )
                    if (state.requiresGoogleSignIn) {
                        Button(
                            onClick = {
                                reconnectingGoogle = true
                                reconnectMessage = null
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = CredentialManager.create(context),
                                    onAuthSuccess = { signedUid ->
                                        scope.launch {
                                            setExplicitSignOut(context, false)
                                            val displayName = runCatching { Firebase.auth.currentUser?.displayName }.getOrNull()
                                                ?: "Bulut Yazarı"
                                            repository.activateCloudAccount(signedUid, displayName)
                                            reconnectingGoogle = false
                                            if (signedUid == currentUserId) {
                                                gameViewModel.retryCloudAccountLoad()
                                            }
                                        }
                                    },
                                    onAuthError = { err ->
                                        reconnectingGoogle = false
                                        reconnectMessage = err
                                    },
                                    scope = scope,
                                    onAuthCancelled = {
                                        reconnectingGoogle = false
                                    }
                                )
                            },
                            enabled = !reconnectingGoogle,
                            colors = ButtonDefaults.buttonColors(containerColor = MarmaraTeal),
                            modifier = Modifier.testTag("error_google_reconnect_button")
                        ) {
                            Text(if (reconnectingGoogle) "Google Bağlanıyor..." else "Google ile Bağlan")
                        }
                    }
                    if (state.canRetry && !state.requiresGoogleSignIn) {
                        Button(
                            onClick = {
                                reconnectMessage = null
                                gameViewModel.retryCloudAccountLoad()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MarmaraTeal),
                            modifier = Modifier.testTag("error_retry_cloud_button")
                        ) {
                            Text("Tekrar Dene")
                        }
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        enabled = !reconnectingGoogle,
                        modifier = Modifier.testTag("error_return_auth_button")
                    ) {
                        Text("Giriş Ekranına Dön", color = Terracotta)
                    }
                }
            }
        }
    }
}
