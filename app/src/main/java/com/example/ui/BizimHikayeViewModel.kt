package com.example.ui

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CloudCoupleSpace
import com.example.data.CoupleCloudRepository
import com.example.data.PhotoStorageManager
import com.example.data.SettingsDataStore
import com.example.model.AppThemeMode
import com.example.model.CoupleNote
import com.example.model.ElapsedBreakdown
import com.example.model.LevelStatus
import com.example.model.LevelUiModel
import com.example.model.MemoryPhoto
import com.example.model.MilestoneLevel
import com.example.model.NoteMood
import com.example.model.NoteReply
import com.example.model.RelationshipSettings
import com.example.model.TimeCalculator
import com.example.notifications.NoteNotificationHelper
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BizimHikayeUiState(
    val isLoading: Boolean = true,
    val nowEpochMillis: Long = System.currentTimeMillis(),
    val coupleId: String = "",
    val memberUids: List<String> = emptyList(),
    val isPartnerConnected: Boolean = false,
    val isJoining: Boolean = false,
    val syncError: String? = null,
    val settings: RelationshipSettings = RelationshipSettings(),
    val elapsed: ElapsedBreakdown = TimeCalculator.calculateElapsed(
        RelationshipSettings.defaultStartEpochMillis(),
        System.currentTimeMillis(),
    ),
    val levels: List<LevelUiModel> = emptyList(),
    val memories: List<MemoryPhoto> = emptyList(),
    val notes: List<CoupleNote> = emptyList(),
    val repliesByNoteId: Map<String, List<NoteReply>> = emptyMap(),
    val currentUserId: String = "",
    val currentLevel: LevelUiModel? = null,
    val nextLockedLevel: LevelUiModel? = null,
    val readyToClaimLevels: List<LevelUiModel> = emptyList(),
    val unlockedCount: Int = 0,
    val favoriteCount: Int = 0,
    val daysToNextAnniversary: Long = 0L,
    val nextAnniversaryEpochMillis: Long = 0L,
)

@OptIn(ExperimentalCoroutinesApi::class)
class BizimHikayeViewModel(
    private val repository: CoupleCloudRepository,
    private val settingsStore: SettingsDataStore,
    private val photoStorage: PhotoStorageManager,
    private val noteNotifier: NoteNotificationHelper,
    private val currentUserId: String,
    private val currentUserDisplayName: String,
) : ViewModel() {

    private val nowTicker = MutableStateFlow(System.currentTimeMillis())
    private val _celebrationLevel = MutableStateFlow<LevelUiModel?>(null)
    val celebrationLevel: StateFlow<LevelUiModel?> = _celebrationLevel

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 6)
    val toastMessage = _toastMessage.asSharedFlow()

    private val _isJoining = MutableStateFlow(false)
    private val _syncError = MutableStateFlow<String?>(null)

    private val activeCoupleIdFlow: StateFlow<String?> = repository.observeUserProfile(currentUserId)
        .map { it?.coupleId?.takeIf { id -> id.isNotBlank() } }
        .distinctUntilChanged()
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Error observing user profile", root)
            _syncError.value = root.localizedMessage ?: "Bağlantı hatası"
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    private val coupleSpaceFlow: StateFlow<CloudCoupleSpace?> = activeCoupleIdFlow
        .flatMapLatest { coupleId ->
            if (coupleId == null) flowOf(null)
            else repository.observeCoupleSpace(coupleId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Error observing couple space", firestoreError ?: error)
                    _syncError.value = (firestoreError ?: error).localizedMessage
                    emit(null)
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    private val levelsFlow: StateFlow<List<MilestoneLevel>> = activeCoupleIdFlow
        .flatMapLatest { coupleId ->
            if (coupleId == null) flowOf(emptyList())
            else repository.observeLevels(coupleId, currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Error observing levels", firestoreError ?: error)
                    _syncError.value = (firestoreError ?: error).localizedMessage
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val memoriesFlow: StateFlow<List<MemoryPhoto>> = activeCoupleIdFlow
        .flatMapLatest { coupleId ->
            if (coupleId == null) flowOf(emptyList())
            else repository.observeMemories(coupleId, currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Error observing memories", firestoreError ?: error)
                    _syncError.value = (firestoreError ?: error).localizedMessage
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val notesFlow: StateFlow<List<CoupleNote>> = activeCoupleIdFlow
        .flatMapLatest { coupleId ->
            if (coupleId == null) flowOf(emptyList())
            else repository.observeNotes(coupleId, currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Error observing notes", firestoreError ?: error)
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val noteRepliesFlow: StateFlow<List<NoteReply>> = activeCoupleIdFlow
        .flatMapLatest { coupleId ->
            if (coupleId == null) flowOf(emptyList())
            else repository.observeNoteReplies(coupleId, currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Error observing note replies", firestoreError ?: error)
                    emit(emptyList())
                }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val localThemeFlow = settingsStore.settingsFlow
        .map { it.themeMode }
        .distinctUntilChanged()

    private var lastBackfilledKey: String = ""

    val uiState: StateFlow<BizimHikayeUiState> = combine(
        combine(nowTicker, localThemeFlow, coupleSpaceFlow, levelsFlow, memoriesFlow) { now, theme, couple, levels, memories ->
            CoreSnapshot(now, theme, couple, levels, memories)
        },
        combine(notesFlow, noteRepliesFlow) { notes, replies -> notes to replies },
        _isJoining,
        _syncError,
    ) { snap, notesAndReplies, isJoining, syncError ->
        val (rawNotes, rawReplies) = notesAndReplies
        val couple = snap.couple
        val settings = if (couple != null) {
            RelationshipSettings(
                partnerOne = couple.partnerOne,
                partnerTwo = couple.partnerTwo,
                motto = couple.motto,
                startEpochMillis = if (couple.startEpochMillis > 0L) couple.startEpochMillis else RelationshipSettings.defaultStartEpochMillis(),
                coverPhotoPath = couple.coverPhotoDataUrl,
                themeMode = snap.theme,
                hasCustomizedDate = couple.motto.isNotBlank(),
            )
        } else {
            RelationshipSettings(themeMode = snap.theme, motto = "Seni çok seviyorum sevgilim")
        }

        val photoCounts = snap.memories
            .mapNotNull { it.levelId }
            .groupingBy { it }
            .eachCount()

        val evaluated = TimeCalculator.evaluateLevels(
            levels = snap.levels,
            startEpochMillis = settings.startEpochMillis,
            nowEpochMillis = snap.now,
            photoCountByLevel = photoCounts,
        )

        val elapsed = TimeCalculator.calculateElapsed(settings.startEpochMillis, snap.now)
        val current = evaluated.filter { it.status != LevelStatus.LOCKED }.lastOrNull() ?: evaluated.firstOrNull()
        val nextLocked = evaluated.firstOrNull { it.status == LevelStatus.LOCKED }
        val ready = evaluated.filter { it.status == LevelStatus.READY_TO_CLAIM }
        val (annivDays, annivEpoch) = TimeCalculator.daysUntilNextAnniversary(settings.startEpochMillis, snap.now)

        val activeNotes = rawNotes
            .filter { !it.isExpired(snap.now) }
            .sortedWith(compareByDescending<CoupleNote> { it.isPinned }.thenByDescending { it.createdAtMillis })
        val activeNoteIds = activeNotes.map { it.id }.toSet()
        val repliesByNoteId = rawReplies
            .filter { it.noteId in activeNoteIds }
            .groupBy { it.noteId }
            .mapValues { (_, list) -> list.sortedBy { it.createdAtMillis } }

        BizimHikayeUiState(
            isLoading = couple == null && syncError == null,
            nowEpochMillis = snap.now,
            coupleId = couple?.id ?: "",
            memberUids = couple?.memberUids ?: listOf(currentUserId),
            isPartnerConnected = (couple?.memberUids?.size ?: 0) >= 2,
            isJoining = isJoining,
            syncError = syncError,
            settings = settings,
            elapsed = elapsed,
            levels = evaluated,
            memories = snap.memories,
            notes = activeNotes,
            repliesByNoteId = repliesByNoteId,
            currentUserId = currentUserId,
            currentLevel = current,
            nextLockedLevel = nextLocked,
            readyToClaimLevels = ready,
            unlockedCount = evaluated.count { it.status == LevelStatus.UNLOCKED },
            favoriteCount = snap.memories.count { it.isFavorite },
            daysToNextAnniversary = annivDays,
            nextAnniversaryEpochMillis = annivEpoch,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = BizimHikayeUiState(),
    )

    init {
        viewModelScope.launch {
            val result = repository.ensureUserAndCouple(currentUserDisplayName)
            result.onFailure { e ->
                _syncError.value = e.localizedMessage ?: "Hesap hazırlanamadı"
            }
        }
        // Automatically backfill denormalized memberUids onto pre-join levels/memories
        // the instant the partner joins this couple space!
        viewModelScope.launch {
            coupleSpaceFlow.filterNotNull().collect { couple ->
                if (couple.memberUids.size >= 2) {
                    val key = "${couple.id}:${couple.memberUids.sorted().joinToString(",")}"
                    if (key != lastBackfilledKey) {
                        lastBackfilledKey = key
                        repository.backfillMemberUids(couple.id, couple.memberUids)
                    }
                }
            }
        }
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                nowTicker.value = System.currentTimeMillis()
            }
        }
        // Trigger heads-up notifications & toast banners when partner posts a NEW note or reply
        viewModelScope.launch {
            val sessionStartedAtMillis = System.currentTimeMillis()
            val seenNoteIds = mutableSetOf<String>()
            val seenReplyIds = mutableSetOf<String>()

            combine(activeCoupleIdFlow, notesFlow, noteRepliesFlow) { coupleId, notes, replies ->
                Triple(coupleId, notes, replies)
            }.collect { (coupleId, notes, replies) ->
                if (coupleId.isNullOrBlank()) {
                    seenNoteIds.clear()
                    seenReplyIds.clear()
                    return@collect
                }
                val now = System.currentTimeMillis()
                val noteById = notes.associateBy { it.id }

                for (note in notes) {
                    if (note.id !in seenNoteIds) {
                        seenNoteIds.add(note.id)
                        val isFresh = note.createdAtMillis >= sessionStartedAtMillis - 10_000L
                        if (note.authorId != currentUserId && !note.isExpired(now) && isFresh && !noteNotifier.wasNoteNotified(note.id)) {
                            noteNotifier.showNewNoteNotification(note)
                            _toastMessage.tryEmit("${note.mood.emoji} ${note.authorName.ifBlank { "Sevgilin" }} yeni bir not bıraktı!")
                        } else {
                            noteNotifier.markNoteNotified(note.id)
                        }
                    }
                }

                for (reply in replies) {
                    if (reply.id !in seenReplyIds) {
                        seenReplyIds.add(reply.id)
                        val parent = noteById[reply.noteId]
                        val isFresh = reply.createdAtMillis >= sessionStartedAtMillis - 10_000L
                        if (
                            reply.authorId != currentUserId &&
                            (parent == null || !parent.isExpired(now)) &&
                            isFresh &&
                            !noteNotifier.wasReplyNotified(reply.id)
                        ) {
                            noteNotifier.showNewReplyNotification(reply, parent?.message)
                            _toastMessage.tryEmit("💌 ${reply.authorName.ifBlank { "Sevgilin" }} notuna cevap yazdı!")
                        } else {
                            noteNotifier.markReplyNotified(reply.id)
                        }
                    }
                }
            }
        }
        // Automatically purge expired timed notes (and their replies) from Firestore
        viewModelScope.launch {
            val deletingExpiredIds = mutableSetOf<String>()
            var lastSweepAt = 0L

            combine(activeCoupleIdFlow, notesFlow, nowTicker) { coupleId, notes, now ->
                Triple(coupleId, notes, now)
            }.collect { (coupleId, notes, now) ->
                if (coupleId.isNullOrBlank()) {
                    deletingExpiredIds.clear()
                    return@collect
                }
                if (now - lastSweepAt < 15_000L && lastSweepAt != 0L) return@collect
                lastSweepAt = now

                val expired = notes.filter { note ->
                    !note.isPermanent &&
                        note.expiresAtMillis > 0L &&
                        now >= note.expiresAtMillis + 2_000L &&
                        note.id !in deletingExpiredIds
                }
                for (note in expired) {
                    deletingExpiredIds.add(note.id)
                    launch {
                        val res = repository.deleteNote(coupleId, note.id)
                        if (res.isFailure) {
                            deletingExpiredIds.remove(note.id)
                        }
                    }
                }
            }
        }
    }

    fun joinCoupleByCode(rawCode: String) {
        viewModelScope.launch {
            _isJoining.value = true
            _syncError.value = null
            val res = repository.joinCoupleByCode(rawCode)
            _isJoining.value = false
            res.onSuccess {
                _toastMessage.tryEmit("Eşleşme tamamlandı! Ortak hikayeniz senkronize ediliyor.")
            }.onFailure { e ->
                _toastMessage.tryEmit(e.localizedMessage ?: "Kod ile bağlanılamadı")
            }
        }
    }

    fun claimLevel(levelUi: LevelUiModel) {
        val coupleId = uiState.value.coupleId.ifBlank { return }
        viewModelScope.launch {
            val res = repository.setLevelClaimed(coupleId, levelUi.level.id, true)
            res.onSuccess {
                _celebrationLevel.value = levelUi.copy(
                    status = LevelStatus.UNLOCKED,
                    level = levelUi.level.copy(isClaimed = true),
                )
            }.onFailure {
                _toastMessage.tryEmit("Seviye açılamadı, bağlantınızı kontrol edin")
            }
        }
    }

    fun dismissCelebration() {
        _celebrationLevel.value = null
    }

    fun saveProfile(
        partnerOne: String,
        partnerTwo: String,
        motto: String,
        startEpochMillis: Long,
    ) {
        val coupleId = uiState.value.coupleId.ifBlank { return }
        viewModelScope.launch {
            val res = repository.updateCoupleProfile(coupleId, partnerOne, partnerTwo, motto, startEpochMillis)
            res.onSuccess {
                nowTicker.value = System.currentTimeMillis()
                _toastMessage.tryEmit("Ortak hikaye bilgileriniz kaydedildi")
            }.onFailure {
                _toastMessage.tryEmit("Kaydedilemedi, bağlantınızı kontrol edin")
            }
        }
    }

    fun updateThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            settingsStore.saveThemeMode(mode)
        }
    }

    fun updateCoverPhoto(uri: Uri?) {
        val coupleId = uiState.value.coupleId.ifBlank { return }
        viewModelScope.launch {
            val dataUrl = if (uri == null) {
                null
            } else {
                photoStorage.encodeUriToDataUrl(uri, maxDim = 960, quality = 72, maxBytes = 360_000)
                    ?: run {
                        _toastMessage.tryEmit("Fotoğraf sıkıştırılamadı")
                        return@launch
                    }
            }
            val res = repository.updateCoverPhoto(coupleId, dataUrl)
            res.onSuccess {
                _toastMessage.tryEmit(
                    if (uri == null) "Varsayılan kapak görseline dönüldü" else "Ortak kapak fotoğrafı güncellendi"
                )
            }.onFailure {
                _toastMessage.tryEmit("Kapak fotoğrafı yüklenemedi")
            }
        }
    }

    fun updateLevelCustomNote(levelId: String, note: String) {
        val coupleId = uiState.value.coupleId.ifBlank { return }
        viewModelScope.launch {
            val res = repository.updateLevelNote(coupleId, levelId, note)
            res.onSuccess { _toastMessage.tryEmit("Ortak seviye notu kaydedildi") }
                .onFailure { _toastMessage.tryEmit("Not kaydedilemedi") }
        }
    }

    fun addCustomLevel(
        title: String,
        requiredDays: Long,
        subtitle: String,
        loveLetter: String,
        iconKey: String,
    ) {
        if (title.isBlank()) return
        val coupleId = uiState.value.coupleId.ifBlank { return }
        val members = uiState.value.memberUids
        val nextNum = uiState.value.levels.size + 1
        viewModelScope.launch {
            val res = repository.addCustomLevel(coupleId, members, nextNum, title, requiredDays, subtitle, loveLetter, iconKey)
            res.onSuccess { _toastMessage.tryEmit("Yeni ortak seviye eklendi") }
                .onFailure { _toastMessage.tryEmit("Seviye eklenemedi") }
        }
    }

    fun deleteCustomLevel(levelId: String) {
        val coupleId = uiState.value.coupleId.ifBlank { return }
        viewModelScope.launch {
            val res = repository.deleteCustomLevel(coupleId, levelId)
            res.onSuccess { _toastMessage.tryEmit("Özel seviye silindi") }
                .onFailure { _toastMessage.tryEmit("Seviye silinemedi") }
        }
    }

    fun addMemory(
        photoUri: Uri,
        caption: String,
        location: String,
        dateEpochMillis: Long,
        levelId: String?,
        isFavorite: Boolean,
    ) {
        val coupleId = uiState.value.coupleId.ifBlank { return }
        val members = uiState.value.memberUids
        viewModelScope.launch {
            val dataUrl = photoStorage.encodeUriToDataUrl(photoUri, maxDim = 920, quality = 74, maxBytes = 440_000)
            if (dataUrl == null) {
                _toastMessage.tryEmit("Fotoğraf işlenemedi")
                return@launch
            }
            val res = repository.addMemory(
                coupleId = coupleId,
                memberUids = members,
                photoDataUrl = dataUrl,
                caption = caption,
                location = location,
                dateEpochMillis = dateEpochMillis,
                levelId = levelId,
                isFavorite = isFavorite,
            )
            res.onSuccess { _toastMessage.tryEmit("Anı ortak albüme eklendi") }
                .onFailure { _toastMessage.tryEmit("Fotoğraf yüklenemedi") }
        }
    }

    fun updateMemory(
        memory: MemoryPhoto,
        caption: String,
        location: String,
        levelId: String?,
        dateEpochMillis: Long,
        isFavorite: Boolean,
    ) {
        val coupleId = uiState.value.coupleId.ifBlank { return }
        val cloudId = memory.cloudId.ifBlank { return }
        viewModelScope.launch {
            val res = repository.updateMemory(coupleId, cloudId, caption, location, levelId, dateEpochMillis, isFavorite)
            res.onSuccess { _toastMessage.tryEmit("Anı güncellendi") }
                .onFailure { _toastMessage.tryEmit("Anı güncellenemedi") }
        }
    }

    fun toggleMemoryFavorite(memory: MemoryPhoto) {
        val coupleId = uiState.value.coupleId.ifBlank { return }
        val cloudId = memory.cloudId.ifBlank { return }
        viewModelScope.launch {
            repository.setMemoryFavorite(coupleId, cloudId, !memory.isFavorite)
        }
    }

    fun deleteMemory(memory: MemoryPhoto) {
        val coupleId = uiState.value.coupleId.ifBlank { return }
        val cloudId = memory.cloudId.ifBlank { return }
        viewModelScope.launch {
            val res = repository.deleteMemory(coupleId, cloudId)
            res.onSuccess { _toastMessage.tryEmit("Fotoğraf ortak albümden kaldırıldı") }
                .onFailure { _toastMessage.tryEmit("Fotoğraf silinemedi") }
        }
    }

    fun downloadMemory(memory: MemoryPhoto) {
        viewModelScope.launch {
            val ok = photoStorage.savePhotoToGallery(memory.filePath, memory.caption)
            _toastMessage.tryEmit(
                if (ok) "Fotoğraf galeriye kaydedildi" else "Fotoğraf kaydedilemedi"
            )
        }
    }

    fun saveMemoryToUri(memory: MemoryPhoto, destUri: Uri) {
        viewModelScope.launch {
            val ok = photoStorage.savePhotoToUri(memory.filePath, destUri)
            _toastMessage.tryEmit(
                if (ok) "Fotoğraf kaydedildi" else "Fotoğraf kaydedilemedi"
            )
        }
    }

    fun exportFileNameFor(memory: MemoryPhoto): String =
        photoStorage.buildExportFileName(memory.caption)

    fun addNote(
        message: String,
        mood: NoteMood,
        durationMinutes: Long,
        isPinned: Boolean = false,
    ) {
        val clean = message.trim()
        if (clean.isEmpty()) return
        val coupleId = uiState.value.coupleId.ifBlank { return }
        val members = uiState.value.memberUids
        val authorName = currentUserDisplayName.ifBlank { "Sevgilim" }
        viewModelScope.launch {
            val res = repository.addNote(
                coupleId = coupleId,
                memberUids = members,
                authorName = authorName,
                message = clean,
                mood = mood,
                durationMinutes = durationMinutes,
                isPinned = isPinned,
            )
            res.onSuccess {
                _toastMessage.tryEmit(
                    if (durationMinutes <= 0L) "Kalıcı not bırakıldı" else "Süreli not sevgiline gönderildi"
                )
            }.onFailure {
                _toastMessage.tryEmit("Not gönderilemedi, bağlantınızı kontrol edin")
            }
        }
    }

    fun toggleNotePinned(note: CoupleNote) {
        val coupleId = uiState.value.coupleId.ifBlank { return }
        if (note.id.isBlank()) return
        viewModelScope.launch {
            repository.setNotePinned(coupleId, note.id, !note.isPinned)
        }
    }

    fun deleteNote(note: CoupleNote) {
        val coupleId = uiState.value.coupleId.ifBlank { return }
        if (note.id.isBlank()) return
        viewModelScope.launch {
            val res = repository.deleteNote(coupleId, note.id)
            res.onSuccess { _toastMessage.tryEmit("Not silindi") }
                .onFailure { _toastMessage.tryEmit("Not silinemedi") }
        }
    }

    fun addNoteReply(note: CoupleNote, message: String) {
        val clean = message.trim()
        if (clean.isEmpty() || note.id.isBlank()) return
        val coupleId = uiState.value.coupleId.ifBlank { return }
        val members = uiState.value.memberUids
        val authorName = currentUserDisplayName.ifBlank { "Sevgilim" }
        viewModelScope.launch {
            val res = repository.addNoteReply(
                coupleId = coupleId,
                memberUids = members,
                noteId = note.id,
                authorName = authorName,
                message = clean,
            )
            res.onSuccess {
                _toastMessage.tryEmit("Cevabın gönderildi")
            }.onFailure {
                _toastMessage.tryEmit("Cevap gönderilemedi")
            }
        }
    }

    fun deleteNoteReply(reply: NoteReply) {
        val coupleId = uiState.value.coupleId.ifBlank { return }
        if (reply.id.isBlank()) return
        viewModelScope.launch {
            val res = repository.deleteNoteReply(coupleId, reply.id)
            res.onFailure { _toastMessage.tryEmit("Cevap silinemedi") }
        }
    }

    private data class CoreSnapshot(
        val now: Long,
        val theme: AppThemeMode,
        val couple: CloudCoupleSpace?,
        val levels: List<MilestoneLevel>,
        val memories: List<MemoryPhoto>,
    )

    companion object {
        private const val TAG = "BizimHikayeVM"
    }
}
