package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DoodleStyle
import com.example.data.Forest
import com.example.data.ForestRepository
import com.example.data.ForestScreen
import com.example.data.Letter
import com.example.data.PaperTone
import com.example.data.StampStyle
import com.example.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ForestUiState(
    val screen: ForestScreen = ForestScreen.TITLE,
    val profile: UserProfile? = null,
    val forests: List<Forest> = emptyList(),
    val activeForest: Forest? = null,
    val letters: List<Letter> = emptyList(),
    val selectedLetter: Letter? = null,
    val isLoading: Boolean = true,
    val isBusy: Boolean = false,
    val soundEnabled: Boolean = true,
    val showInviteDialog: Boolean = false,
    val showWriteSheet: Boolean = false,
    val showSettingsDialog: Boolean = false,
    val pendingInviteCode: String? = null,
    val discoveredObjectIds: Set<String> = emptySet(),
    val toastMessage: String? = null,
    val errorMessage: String? = null,
) {
    fun unreadLetters(currentUid: String): List<Letter> =
        letters.filter { it.isUnreadFor(currentUid) }

    fun hasUnreadLetter(currentUid: String): Boolean =
        unreadLetters(currentUid).isNotEmpty()
}

@OptIn(ExperimentalCoroutinesApi::class)
class ForestViewModel(
    private val repository: ForestRepository,
    val currentUserId: String,
    private val initialDisplayName: String,
    initialInviteCode: String?,
) : ViewModel() {

    private val _screen = MutableStateFlow(ForestScreen.TITLE)
    private val _selectedLetter = MutableStateFlow<Letter?>(null)
    private val _selectedForestId = MutableStateFlow<String?>(null)
    private val _showInviteDialog = MutableStateFlow(false)
    private val _showWriteSheet = MutableStateFlow(false)
    private val _showSettingsDialog = MutableStateFlow(false)
    private val _pendingInviteCode = MutableStateFlow(initialInviteCode?.takeIf { it.isNotBlank() })
    private val _discoveredObjectIds = MutableStateFlow<Set<String>>(emptySet())
    private val _isBusy = MutableStateFlow(false)
    private val _toastMessage = MutableStateFlow<String?>(null)
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _localSoundEnabled = MutableStateFlow(true)

    private val profileFlow: StateFlow<UserProfile?> = repository.observeUserProfile(currentUserId)
        .catch { error ->
            val fsErr = ForestRepository.extractFirestoreError(error)
            if (fsErr == null && error is CancellationException) throw error
            Log.w(TAG, "Profile observe error", fsErr ?: error)
            _errorMessage.value = "프로필을 불러오지 못했어요."
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    private val forestsFlow: StateFlow<List<Forest>> = repository.observeMyForests(currentUserId)
        .catch { error ->
            val fsErr = ForestRepository.extractFirestoreError(error)
            if (fsErr == null && error is CancellationException) throw error
            Log.w(TAG, "Forests observe error", fsErr ?: error)
            _errorMessage.value = fsErr?.localizedMessage ?: "숲 정보를 불러오지 못했어요."
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val activeForestFlow: StateFlow<Forest?> = combine(
        forestsFlow,
        profileFlow,
        _selectedForestId,
    ) { forests, profile, selectedId ->
        val preferredId = selectedId ?: profile?.activeForestId
        forests.firstOrNull { it.inviteCode == preferredId || it.id == preferredId }
            ?: forests.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    private val lettersFlow: StateFlow<List<Letter>> = activeForestFlow
        .map { it?.inviteCode?.ifBlank { it.id } }
        .distinctUntilChanged()
        .flatMapLatest { forestId ->
            if (forestId.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                repository.observeLetters(forestId, currentUserId)
                    .catch { error ->
                        val fsErr = ForestRepository.extractFirestoreError(error)
                        if (fsErr == null && error is CancellationException) throw error
                        Log.w(TAG, "Letters observe error", fsErr ?: error)
                        emit(emptyList())
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private data class OverlayState(
        val screen: ForestScreen,
        val selectedLetter: Letter?,
        val showInvite: Boolean,
        val showWrite: Boolean,
        val showSettings: Boolean,
        val pendingCode: String?,
        val discovered: Set<String>,
        val isBusy: Boolean,
        val toast: String?,
        val error: String?,
        val soundEnabled: Boolean,
    )

    private val overlayFlow = combine(
        combine(_screen, _selectedLetter, _showInviteDialog, _showWriteSheet, _showSettingsDialog) { a, b, c, d, e ->
            arrayOf<Any?>(a, b, c, d, e)
        },
        combine(_pendingInviteCode, _discoveredObjectIds, _isBusy, _toastMessage, _errorMessage) { a, b, c, d, e ->
            arrayOf<Any?>(a, b, c, d, e)
        },
        _localSoundEnabled,
    ) { part1, part2, sound ->
        OverlayState(
            screen = part1[0] as ForestScreen,
            selectedLetter = part1[1] as Letter?,
            showInvite = part1[2] as Boolean,
            showWrite = part1[3] as Boolean,
            showSettings = part1[4] as Boolean,
            pendingCode = part2[0] as String?,
            discovered = @Suppress("UNCHECKED_CAST") (part2[1] as Set<String>),
            isBusy = part2[2] as Boolean,
            toast = part2[3] as String?,
            error = part2[4] as String?,
            soundEnabled = sound,
        )
    }

    val uiState: StateFlow<ForestUiState> = combine(
        profileFlow,
        forestsFlow,
        activeForestFlow,
        lettersFlow,
        overlayFlow,
    ) { profile, forests, activeForest, letters, overlay ->
        ForestUiState(
            screen = overlay.screen,
            profile = profile,
            forests = forests,
            activeForest = activeForest,
            letters = letters,
            selectedLetter = overlay.selectedLetter,
            isLoading = profile == null && forests.isEmpty() && overlay.isBusy,
            isBusy = overlay.isBusy,
            soundEnabled = profile?.soundEnabled ?: overlay.soundEnabled,
            showInviteDialog = overlay.showInvite,
            showWriteSheet = overlay.showWrite,
            showSettingsDialog = overlay.showSettings,
            pendingInviteCode = overlay.pendingCode,
            discoveredObjectIds = overlay.discovered,
            toastMessage = overlay.toast,
            errorMessage = overlay.error,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = ForestUiState(pendingInviteCode = initialInviteCode),
    )

    init {
        viewModelScope.launch {
            _isBusy.value = true
            val profileResult = repository.ensureUserProfile(initialDisplayName)
            profileResult.onSuccess { prof ->
                _localSoundEnabled.value = prof.soundEnabled
            }.onFailure { err ->
                Log.w(TAG, "Failed to initialize profile", err)
            }

            if (!initialInviteCode.isNullOrBlank()) {
                _showInviteDialog.value = true
            }
            _isBusy.value = false
        }

        // Automatically sync memberUids on pre-join letters once a friend joins the forest
        viewModelScope.launch {
            combine(activeForestFlow, lettersFlow) { forest, letters -> forest to letters }
                .collect { (forest, letters) ->
                    if (forest != null && forest.hasPartner()) {
                        val hasOutdated = letters.any { it.memberUids != forest.memberUids }
                        if (hasOutdated) {
                            repository.syncLetterMembers(forest, letters)
                        }
                    }
                }
        }
    }

    fun onIncomingInviteCode(rawCode: String) {
        val parsed = ForestRepository.parseInviteCode(rawCode)
        if (parsed.isNotBlank()) {
            _pendingInviteCode.value = parsed
            _showInviteDialog.value = true
        }
    }

    fun navigateTo(screen: ForestScreen) {
        _screen.value = screen
    }

    fun openPostOffice() {
        _screen.value = ForestScreen.POST_OFFICE
    }

    fun openLetter(letter: Letter) {
        _selectedLetter.value = letter
        _screen.value = ForestScreen.LETTER_REVEAL
        if (letter.isUnreadFor(currentUserId)) {
            viewModelScope.launch {
                repository.markLetterRead(letter)
            }
        }
    }

    fun closeLetterToClosing() {
        _screen.value = ForestScreen.CLOSING
    }

    fun returnToForest() {
        _selectedLetter.value = null
        _screen.value = ForestScreen.EXPLORE
    }

    fun setShowInviteDialog(show: Boolean) {
        _showInviteDialog.value = show
        if (!show) _pendingInviteCode.value = null
    }

    fun setShowWriteSheet(show: Boolean) {
        _showWriteSheet.value = show
    }

    fun setShowSettingsDialog(show: Boolean) {
        _showSettingsDialog.value = show
    }

    fun toggleSound() {
        val next = !uiState.value.soundEnabled
        _localSoundEnabled.value = next
        viewModelScope.launch {
            repository.updateProfile(soundEnabled = next)
        }
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun markObjectDiscovered(objectId: String) {
        val current = _discoveredObjectIds.value
        if (objectId in current) return
        val updated = current + objectId
        _discoveredObjectIds.value = updated
        val forest = activeForestFlow.value ?: return
        viewModelScope.launch {
            repository.updateDiscoveredSecrets(forest, updated.size)
        }
    }

    fun createForest(title: String, myName: String, welcomeNote: String) {
        viewModelScope.launch {
            _isBusy.value = true
            _errorMessage.value = null
            repository.createForest(title, myName, welcomeNote)
                .onSuccess { created ->
                    _selectedForestId.value = created.inviteCode
                    _showInviteDialog.value = false
                    _toastMessage.value = "희망의 숲(${created.inviteCode})이 열렸어요! 초대 링크를 친구에게 보내보세요."
                }
                .onFailure { err ->
                    _errorMessage.value = err.localizedMessage ?: "숲을 만들지 못했어요."
                }
            _isBusy.value = false
        }
    }

    fun joinForest(rawCode: String, myName: String) {
        viewModelScope.launch {
            _isBusy.value = true
            _errorMessage.value = null
            repository.joinForestByCode(rawCode, myName)
                .onSuccess { joined ->
                    _selectedForestId.value = joined.inviteCode
                    _pendingInviteCode.value = null
                    _showInviteDialog.value = false
                    _toastMessage.value = "'${joined.title}'에 입장했어요! 숲속 우체국을 찾아보세요."
                }
                .onFailure { err ->
                    _errorMessage.value = err.localizedMessage ?: "초대 코드를 확인해 주세요."
                }
            _isBusy.value = false
        }
    }

    fun selectForest(forest: Forest) {
        val id = forest.inviteCode.ifBlank { forest.id }
        _selectedForestId.value = id
        viewModelScope.launch {
            repository.updateProfile(activeForestId = id)
        }
        _toastMessage.value = "'${forest.title}'으로 이동했어요."
    }

    fun updateNames(title: String, myName: String) {
        val forest = activeForestFlow.value
        viewModelScope.launch {
            _isBusy.value = true
            if (forest != null) {
                repository.updateForestNames(forest, title, myName)
                    .onSuccess {
                        _showSettingsDialog.value = false
                        _toastMessage.value = "설정이 저장되었어요."
                    }
                    .onFailure { err ->
                        _errorMessage.value = err.localizedMessage ?: "저장에 실패했어요."
                    }
            } else {
                repository.updateProfile(displayName = myName)
                    .onSuccess {
                        _showSettingsDialog.value = false
                        _toastMessage.value = "이름이 저장되었어요."
                    }
                    .onFailure { err ->
                        _errorMessage.value = err.localizedMessage ?: "저장에 실패했어요."
                    }
            }
            _isBusy.value = false
        }
    }

    fun sendLetter(
        recipientName: String,
        body: String,
        stampStyle: StampStyle,
        paperTone: PaperTone,
        doodleStyle: DoodleStyle,
    ) {
        val forest = activeForestFlow.value
        if (forest == null) {
            _showWriteSheet.value = false
            _showInviteDialog.value = true
            _toastMessage.value = "먼저 희망의 숲을 만들거나 친구의 초대 코드로 입장해 주세요."
            return
        }
        val senderName = uiState.value.profile?.displayName
            ?.takeIf { it.isNotBlank() }
            ?: forest.myDisplayNameFor(currentUserId)

        viewModelScope.launch {
            _isBusy.value = true
            _errorMessage.value = null
            repository.sendLetter(
                forest = forest,
                senderName = senderName,
                recipientName = recipientName,
                body = body,
                stampStyle = stampStyle,
                paperTone = paperTone,
                doodleStyle = doodleStyle,
            ).onSuccess {
                _showWriteSheet.value = false
                _toastMessage.value = "따뜻한 편지를 빨간 우체통에 넣었어요!"
            }.onFailure { err ->
                _errorMessage.value = err.localizedMessage ?: "편지를 보내지 못했어요."
            }
            _isBusy.value = false
        }
    }

    fun buildInviteShareText(forest: Forest): String {
        val code = forest.inviteCode.ifBlank { forest.id }
        val link = "forestofhope://join?code=$code"
        return "[희망의 숲 · FOREST OF HOPE]\n가장 소중한 마음이 머무는 곳으로 초대해요!\n\n초대 코드: $code\n초대 링크: $link\n\n앱을 열고 초대 코드를 입력하거나 링크를 눌러 함께 숲속 우체국을 탐험해 봐요."
    }

    companion object {
        private const val TAG = "ForestVM"
    }
}
