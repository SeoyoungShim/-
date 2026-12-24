package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.TextButton
import androidx.compose.runtime.setValue
import androidx.compose.ui.window.Dialog
import com.example.auth.attemptAutoSignIn
import com.example.auth.authStateFlow
import com.example.auth.onGoogleSignInClicked
import com.example.auth.signOut
import com.example.data.AmbientSoundPlayer
import com.example.data.ForestRepository
import com.example.data.ForestScreen
import com.example.ui.ForestViewModel
import com.example.ui.screens.ClosingForestScreen
import com.example.ui.screens.ForestInviteDialog
import com.example.ui.screens.ForestSettingsDialog
import com.example.ui.screens.ForestWorldScreen
import com.example.ui.screens.GuestPostOfficeScreen
import com.example.ui.screens.LetterRevealScreen
import com.example.ui.screens.PostOfficeScreen
import com.example.ui.screens.TitleScreen
import com.example.ui.screens.WriteLetterSheet
import com.example.ui.theme.DreamLavender
import com.example.ui.theme.GlassNavy
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.LetterCream
import com.example.ui.theme.MailboxRed
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.SoftLavenderMist
import com.example.ui.theme.StarlightGold
import com.example.ui.theme.TwilightPurpleDark
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val pendingInviteState = mutableStateOf<String?>(null)
    private lateinit var soundPlayer: AmbientSoundPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        soundPlayer = AmbientSoundPlayer()
        pendingInviteState.value = extractInviteCode(intent)
        enableEdgeToEdge()

        setContent {
            com.example.ui.theme.ForestOfHopeTheme {
                ForestOfHopeRoot(
                    incomingInviteCode = pendingInviteState.value,
                    onConsumeIncomingInvite = { pendingInviteState.value = null },
                    onUpdateIncomingInvite = { code ->
                        pendingInviteState.value = ForestRepository.parseInviteCode(code).takeIf { it.isNotBlank() }
                    },
                    soundPlayer = soundPlayer,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val code = extractInviteCode(intent)
        if (!code.isNullOrBlank()) {
            pendingInviteState.value = code
        }
    }

    override fun onResume() {
        super.onResume()
        soundPlayer.startAmbient()
    }

    override fun onPause() {
        super.onPause()
        soundPlayer.stopAmbient()
    }

    override fun onDestroy() {
        super.onDestroy()
        soundPlayer.release()
    }

    private fun extractInviteCode(intent: Intent?): String? {
        val data = intent?.data ?: return null
        if (data.scheme == "forestofhope" && data.host == "join") {
            return data.getQueryParameter("code")
                ?.trim()
                ?.takeIf { it.isNotBlank() }
                ?.let { ForestRepository.parseInviteCode(it) }
        }
        return null
    }
}

@Composable
private fun ForestOfHopeRoot(
    incomingInviteCode: String?,
    onConsumeIncomingInvite: () -> Unit,
    onUpdateIncomingInvite: (String) -> Unit,
    soundPlayer: AmbientSoundPlayer,
) {
    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        GuestForestExperience(
            incomingInviteCode = incomingInviteCode,
            onUpdateIncomingInvite = onUpdateIncomingInvite,
            soundPlayer = soundPlayer,
        )
    } else {
        key(user.uid) {
            ForestAppContent(
                currentUserId = user.uid,
                userDisplayName = user.displayName ?: "숲속 여행자",
                incomingInviteCode = incomingInviteCode,
                onConsumeIncomingInvite = onConsumeIncomingInvite,
                soundPlayer = soundPlayer,
            )
        }
    }
}

@Composable
private fun GuestForestExperience(
    incomingInviteCode: String?,
    onUpdateIncomingInvite: (String) -> Unit,
    soundPlayer: AmbientSoundPlayer,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var guestScreen by remember { mutableStateOf(ForestScreen.TITLE) }
    var guestSoundEnabled by remember { mutableStateOf(true) }
    var discoveredIds by remember { mutableStateOf(setOf<String>()) }
    var showGuestMenu by remember { mutableStateOf(false) }

    // Silent auto sign-in for returning users without blocking entry
    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = scope,
        )
    }

    LaunchedEffect(guestSoundEnabled) {
        soundPlayer.setEnabled(guestSoundEnabled)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightNavy),
    ) {
        AnimatedContent(
            targetState = guestScreen,
            transitionSpec = { fadeIn(tween(380)) togetherWith fadeOut(tween(280)) },
            label = "guest_screen_transition",
        ) { screen ->
            when (screen) {
                ForestScreen.TITLE -> {
                    TitleScreen(
                        activeForest = null,
                        hasUnreadLetter = false,
                        soundEnabled = guestSoundEnabled,
                        pendingInviteCode = incomingInviteCode,
                        onEnterForest = {
                            soundPlayer.playSparkleChime()
                            guestScreen = ForestScreen.EXPLORE
                        },
                        onOpenInvite = {
                            soundPlayer.playSparkleChime()
                            guestScreen = ForestScreen.POST_OFFICE
                        },
                        onOpenSettings = { showGuestMenu = true },
                        onToggleSound = { guestSoundEnabled = !guestSoundEnabled },
                    )
                }

                ForestScreen.EXPLORE -> {
                    ForestWorldScreen(
                        forestTitle = "희망의 숲",
                        hasUnreadLetter = !incomingInviteCode.isNullOrBlank(),
                        discoveredIds = discoveredIds,
                        onDiscoverObject = { id -> discoveredIds = discoveredIds + id },
                        onOpenPostOffice = {
                            soundPlayer.playSparkleChime()
                            guestScreen = ForestScreen.POST_OFFICE
                        },
                        onOpenMenu = { showGuestMenu = true },
                        onBackToTitle = { guestScreen = ForestScreen.TITLE },
                        onSparkleSound = { soundPlayer.playSparkleChime() },
                    )
                }

                else -> {
                    GuestPostOfficeScreen(
                        pendingInviteCode = incomingInviteCode,
                        onInviteCodeChange = onUpdateIncomingInvite,
                        onBackToForest = { guestScreen = ForestScreen.EXPLORE },
                        onSignedIn = { soundPlayer.playSparkleChime() },
                    )
                }
            }
        }
    }

    if (showGuestMenu) {
        Dialog(onDismissRequest = { showGuestMenu = false }) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = TwilightPurpleDark,
                border = BorderStroke(1.dp, GoldBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Text(
                        text = "희망의 숲 설정",
                        style = MaterialTheme.typography.headlineMedium,
                        color = StarlightGold,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("잔잔한 숲속 오르골", style = MaterialTheme.typography.bodyMedium, color = LetterCream)
                        Switch(
                            checked = guestSoundEnabled,
                            onCheckedChange = { guestSoundEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MidnightNavy,
                                checkedTrackColor = StarlightGold,
                            ),
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            showGuestMenu = false
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = { soundPlayer.playSparkleChime() },
                                onAuthError = {},
                                scope = scope,
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StarlightGold,
                            contentColor = MidnightNavy,
                        ),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                    ) {
                        Text("Google 계정으로 우체통 연결")
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(
                        onClick = { showGuestMenu = false },
                        modifier = Modifier.align(Alignment.End).height(48.dp),
                    ) {
                        Text("닫기", color = SoftLavenderMist)
                    }
                }
            }
        }
    }
}

@Composable
private fun ForestAppContent(
    currentUserId: String,
    userDisplayName: String,
    incomingInviteCode: String?,
    onConsumeIncomingInvite: () -> Unit,
    soundPlayer: AmbientSoundPlayer,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: ForestViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                ForestViewModel(
                    repository = ForestRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = userDisplayName,
                    initialInviteCode = incomingInviteCode,
                )
            }
        },
    )

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(incomingInviteCode) {
        if (!incomingInviteCode.isNullOrBlank()) {
            viewModel.onIncomingInviteCode(incomingInviteCode)
            onConsumeIncomingInvite()
        }
    }

    LaunchedEffect(state.soundEnabled) {
        soundPlayer.setEnabled(state.soundEnabled)
    }

    DisposableEffect(Unit) {
        onDispose { soundPlayer.stopAmbient() }
    }

    LaunchedEffect(state.toastMessage) {
        if (state.toastMessage != null) {
            delay(3600L)
            viewModel.clearToast()
        }
    }

    LaunchedEffect(state.errorMessage) {
        if (state.errorMessage != null) {
            delay(4600L)
            viewModel.clearError()
        }
    }

    val hasUnread = state.hasUnreadLetter(currentUserId)
    val myName = state.profile?.displayName?.takeIf { it.isNotBlank() } ?: userDisplayName
    val defaultRecipient = state.activeForest?.friendDisplayNameFor(currentUserId) ?: "소중한 친구"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightNavy),
    ) {
        AnimatedContent(
            targetState = state.screen,
            transitionSpec = { fadeIn(tween(380)) togetherWith fadeOut(tween(280)) },
            label = "screen_transition",
        ) { screen ->
            when (screen) {
                ForestScreen.TITLE -> {
                    TitleScreen(
                        activeForest = state.activeForest,
                        hasUnreadLetter = hasUnread,
                        soundEnabled = state.soundEnabled,
                        onEnterForest = {
                            soundPlayer.playSparkleChime()
                            viewModel.navigateTo(ForestScreen.EXPLORE)
                        },
                        onOpenInvite = { viewModel.setShowInviteDialog(true) },
                        onOpenSettings = { viewModel.setShowSettingsDialog(true) },
                        onToggleSound = { viewModel.toggleSound() },
                    )
                }

                ForestScreen.EXPLORE -> {
                    ForestWorldScreen(
                        forestTitle = state.activeForest?.title ?: "희망의 숲",
                        hasUnreadLetter = hasUnread,
                        discoveredIds = state.discoveredObjectIds,
                        onDiscoverObject = { viewModel.markObjectDiscovered(it) },
                        onOpenPostOffice = {
                            soundPlayer.playSparkleChime()
                            viewModel.openPostOffice()
                        },
                        onOpenMenu = { viewModel.setShowSettingsDialog(true) },
                        onBackToTitle = { viewModel.navigateTo(ForestScreen.TITLE) },
                        onSparkleSound = { soundPlayer.playSparkleChime() },
                    )
                }

                ForestScreen.POST_OFFICE -> {
                    PostOfficeScreen(
                        currentUserId = currentUserId,
                        activeForest = state.activeForest,
                        letters = state.letters,
                        onBackToForest = { viewModel.returnToForest() },
                        onOpenLetter = { letter ->
                            soundPlayer.playSparkleChime()
                            viewModel.openLetter(letter)
                        },
                        onOpenWriteSheet = { viewModel.setShowWriteSheet(true) },
                        onOpenInviteDialog = { viewModel.setShowInviteDialog(true) },
                    )
                }

                ForestScreen.LETTER_REVEAL -> {
                    val letter = state.selectedLetter
                    if (letter != null) {
                        LetterRevealScreen(
                            letter = letter,
                            onEnvelopeOpened = { soundPlayer.playEnvelopeOpen() },
                            onCloseToClosing = {
                                soundPlayer.playSparkleChime()
                                viewModel.closeLetterToClosing()
                            },
                        )
                    } else {
                        LaunchedEffect(Unit) { viewModel.returnToForest() }
                    }
                }

                ForestScreen.CLOSING -> {
                    ClosingForestScreen(
                        onReturnToForest = {
                            soundPlayer.playSparkleChime()
                            viewModel.returnToForest()
                        },
                    )
                }
            }
        }

        // Floating toast / error banner
        AnimatedVisibility(
            visible = state.toastMessage != null || state.errorMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = 68.dp, start = 20.dp, end = 20.dp),
        ) {
            val isError = state.errorMessage != null
            val message = state.errorMessage ?: state.toastMessage ?: ""
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isError) Color(0xF050222A) else GlassNavy.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, if (isError) MailboxRed else GoldBorder),
                modifier = Modifier.clickable {
                    viewModel.clearToast()
                    viewModel.clearError()
                },
            ) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isError) LetterCream else StarlightGold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                )
            }
        }
    }

    if (state.showWriteSheet) {
        WriteLetterSheet(
            defaultRecipient = defaultRecipient,
            isBusy = state.isBusy,
            onDismiss = { viewModel.setShowWriteSheet(false) },
            onSend = { recipient, body, stamp, paper, doodle ->
                soundPlayer.playSparkleChime()
                viewModel.sendLetter(recipient, body, stamp, paper, doodle)
            },
        )
    }

    if (state.showInviteDialog) {
        ForestInviteDialog(
            activeForest = state.activeForest,
            myForests = state.forests,
            defaultMyName = myName,
            pendingInviteCode = state.pendingInviteCode,
            isBusy = state.isBusy,
            shareTextBuilder = { viewModel.buildInviteShareText(it) },
            onCreateForest = { title, name, welcome ->
                viewModel.createForest(title, name, welcome)
            },
            onJoinForest = { code, name ->
                viewModel.joinForest(code, name)
            },
            onSelectForest = { viewModel.selectForest(it) },
            onCopiedMessage = { msg ->
                viewModel.showToast(msg)
                soundPlayer.playSparkleChime()
            },
            onDismiss = { viewModel.setShowInviteDialog(false) },
        )
    }

    if (state.showSettingsDialog) {
        ForestSettingsDialog(
            activeForest = state.activeForest,
            defaultMyName = myName,
            soundEnabled = state.soundEnabled,
            isBusy = state.isBusy,
            onToggleSound = { viewModel.toggleSound() },
            onSaveNames = { title, name -> viewModel.updateNames(title, name) },
            onOpenInvite = { viewModel.setShowInviteDialog(true) },
            onSignOut = {
                viewModel.setShowSettingsDialog(false)
                soundPlayer.stopAmbient()
                signOut(credentialManager = credentialManager, scope = scope)
            },
            onDismiss = { viewModel.setShowSettingsDialog(false) },
        )
    }
}
