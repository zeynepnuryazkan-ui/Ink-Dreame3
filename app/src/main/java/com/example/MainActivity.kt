package com.example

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.credentials.CredentialManager
import com.example.auth.AccountBackupDialog
import com.example.auth.AuthScreen
import com.example.auth.ManageRecoveryCodeDialog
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
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.Terracotta
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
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

@Composable
private fun InkDreamsAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember(context) { LocalInkDreamsRepository(context.applicationContext) }

    val activeUserId by repository.observeActiveUserId()
        .collectAsStateWithLifecycle(initialValue = null)

    val uid = activeUserId
    val dbId = stringResource(R.string.firestore_database_id)
    val cloudRepository = remember(context, uid, dbId) {
        runCatching {
            val appCtx = context.applicationContext
            val fbUser = if (FirebaseApp.getApps(appCtx).isNotEmpty()) Firebase.auth.currentUser else null
            if (uid != null && fbUser != null && fbUser.uid == uid) {
                val db = FirebaseFirestore.getInstance(dbId)
                CloudMultiplayerRepository(db, Firebase.auth)
            } else null
        }.getOrNull()
    }

    if (uid == null) {
        AuthScreen(
            repository = repository,
            onAuthSuccess = { /* activeUserId StateFlow automatically triggers host below */ }
        )
    } else {
        key(uid) {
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
                onSignOut = {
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

@Composable
private fun AuthenticatedGameHost(
    repository: LocalInkDreamsRepository,
    cloudRepository: CloudMultiplayerRepository?,
    lanManager: LanMultiplayerManager,
    currentUserId: String,
    onSignOut: () -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                GameViewModel(
                    repository = repository,
                    currentUserId = currentUserId,
                    cloudRepository = cloudRepository,
                    lanManager = lanManager
                )
            }
        }
    )

    val profileState by gameViewModel.profileState.collectAsStateWithLifecycle()
    val isCreating by gameViewModel.isCreatingCharacter.collectAsStateWithLifecycle()
    val creatorError by gameViewModel.creatorError.collectAsStateWithLifecycle()

    when (val state = profileState) {
        is ProfileUiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ParchmentLight),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(
                        color = Terracotta,
                        modifier = Modifier.size(38.dp),
                        strokeWidth = 3.dp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "İstanbul ortak dünyası yükleniyor...",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkNavy
                    )
                }
            }
        }

        is ProfileUiState.NeedsCharacterCreation -> {
            var account by remember(currentUserId) { mutableStateOf<LocalAccountEntity?>(null) }
            var accountLoaded by remember(currentUserId) { mutableStateOf(false) }
            LaunchedEffect(currentUserId) {
                account = repository.getAccountSummary(currentUserId)
                accountLoaded = true
            }
            if (!accountLoaded) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ParchmentLight),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Terracotta)
                }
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
                    repository = repository,
                    onManualCloudSync = if (cloudRepository != null) {
                        { gameViewModel.syncCloudBackupNow() }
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
                        text = "Kayıt Sorunu",
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkNavy
                    )
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onSignOut,
                        colors = ButtonDefaults.buttonColors(containerColor = Terracotta)
                    ) {
                        Text("Giriş Ekranına Dön")
                    }
                }
            }
        }
    }
}
