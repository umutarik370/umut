package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.PhotoStorageManager
import com.example.data.RelationshipRepository
import com.example.data.SettingsDataStore
import com.example.model.AppThemeMode
import com.example.model.ElapsedBreakdown
import com.example.model.LevelStatus
import com.example.model.LevelUiModel
import com.example.model.MemoryPhoto
import com.example.model.MilestoneLevel
import com.example.model.RelationshipSettings
import com.example.model.TimeCalculator
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BizimHikayeUiState(
    val isLoading: Boolean = true,
    val nowEpochMillis: Long = System.currentTimeMillis(),
    val settings: RelationshipSettings = RelationshipSettings(),
    val elapsed: ElapsedBreakdown = TimeCalculator.calculateElapsed(
        RelationshipSettings.defaultStartEpochMillis(),
        System.currentTimeMillis(),
    ),
    val levels: List<LevelUiModel> = emptyList(),
    val memories: List<MemoryPhoto> = emptyList(),
    val currentLevel: LevelUiModel? = null,
    val nextLockedLevel: LevelUiModel? = null,
    val readyToClaimLevels: List<LevelUiModel> = emptyList(),
    val unlockedCount: Int = 0,
    val favoriteCount: Int = 0,
    val daysToNextAnniversary: Long = 0L,
    val nextAnniversaryEpochMillis: Long = 0L,
)

class BizimHikayeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = RelationshipRepository(
        database = AppDatabase.getInstance(application),
        settingsStore = SettingsDataStore(application),
        photoStorage = PhotoStorageManager(application),
    )

    private val nowTicker = MutableStateFlow(System.currentTimeMillis())

    private val _celebrationLevel = MutableStateFlow<LevelUiModel?>(null)
    val celebrationLevel: StateFlow<LevelUiModel?> = _celebrationLevel

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage = _toastMessage.asSharedFlow()

    val uiState: StateFlow<BizimHikayeUiState> = combine(
        nowTicker,
        repository.settingsFlow,
        repository.levelsFlow,
        repository.memoriesFlow,
    ) { now, settings, levels, memories ->
        val photoCounts = memories
            .mapNotNull { it.levelId }
            .groupingBy { it }
            .eachCount()

        val evaluated = TimeCalculator.evaluateLevels(
            levels = levels,
            startEpochMillis = settings.startEpochMillis,
            nowEpochMillis = now,
            photoCountByLevel = photoCounts,
        )

        val elapsed = TimeCalculator.calculateElapsed(settings.startEpochMillis, now)
        val unlockedOrReady = evaluated.filter { it.status != LevelStatus.LOCKED }
        val current = unlockedOrReady.lastOrNull() ?: evaluated.firstOrNull()
        val nextLocked = evaluated.firstOrNull { it.status == LevelStatus.LOCKED }
        val ready = evaluated.filter { it.status == LevelStatus.READY_TO_CLAIM }
        val (annivDays, annivEpoch) = TimeCalculator.daysUntilNextAnniversary(settings.startEpochMillis, now)

        BizimHikayeUiState(
            isLoading = false,
            nowEpochMillis = now,
            settings = settings,
            elapsed = elapsed,
            levels = evaluated,
            memories = memories,
            currentLevel = current,
            nextLockedLevel = nextLocked,
            readyToClaimLevels = ready,
            unlockedCount = evaluated.count { it.status == LevelStatus.UNLOCKED },
            favoriteCount = memories.count { it.isFavorite },
            daysToNextAnniversary = annivDays,
            nextAnniversaryEpochMillis = annivEpoch,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BizimHikayeUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                nowTicker.value = System.currentTimeMillis()
            }
        }
    }

    fun claimLevel(levelUi: LevelUiModel) {
        viewModelScope.launch {
            repository.setLevelClaimed(levelUi.level.id, true)
            _celebrationLevel.value = levelUi.copy(
                status = LevelStatus.UNLOCKED,
                level = levelUi.level.copy(isClaimed = true),
            )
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
        viewModelScope.launch {
            repository.saveProfile(partnerOne, partnerTwo, motto, startEpochMillis)
            nowTicker.value = System.currentTimeMillis()
            _toastMessage.tryEmit("Hikaye bilgileriniz kaydedildi")
        }
    }

    fun updateStartDate(startEpochMillis: Long) {
        viewModelScope.launch {
            repository.updateStartDate(startEpochMillis)
            nowTicker.value = System.currentTimeMillis()
            _toastMessage.tryEmit("Başlangıç tarihi güncellendi")
        }
    }

    fun updateThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            repository.updateThemeMode(mode)
        }
    }

    fun updateCoverPhoto(uri: Uri?) {
        val currentCover = uiState.value.settings.coverPhotoPath
        viewModelScope.launch {
            val saved = repository.updateCoverPhoto(uri, currentCover)
            if (uri == null) {
                _toastMessage.tryEmit("Varsayılan kapak görseline dönüldü")
            } else if (saved != null) {
                _toastMessage.tryEmit("Kapak fotoğrafı güncellendi")
            } else {
                _toastMessage.tryEmit("Fotoğraf yüklenemedi")
            }
        }
    }

    fun updateLevelCustomNote(levelId: String, note: String) {
        viewModelScope.launch {
            repository.updateLevelCustomNote(levelId, note)
            _toastMessage.tryEmit("Seviye notu kaydedildi")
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
        viewModelScope.launch {
            repository.addCustomLevel(title, requiredDays, subtitle, loveLetter, iconKey)
            _toastMessage.tryEmit("Yeni özel seviye eklendi")
        }
    }

    fun deleteCustomLevel(levelId: String) {
        viewModelScope.launch {
            repository.deleteCustomLevel(levelId)
            _toastMessage.tryEmit("Özel seviye silindi")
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
        viewModelScope.launch {
            val ok = repository.addMemory(
                photoUri = photoUri,
                caption = caption,
                location = location,
                dateEpochMillis = dateEpochMillis,
                levelId = levelId,
                isFavorite = isFavorite,
            )
            if (ok) {
                _toastMessage.tryEmit("Anı albüme eklendi")
            } else {
                _toastMessage.tryEmit("Fotoğraf kaydedilirken bir sorun oluştu")
            }
        }
    }

    fun updateMemory(
        id: Long,
        caption: String,
        location: String,
        levelId: String?,
        dateEpochMillis: Long,
        isFavorite: Boolean,
    ) {
        viewModelScope.launch {
            repository.updateMemory(id, caption, location, levelId, dateEpochMillis, isFavorite)
            _toastMessage.tryEmit("Anı güncellendi")
        }
    }

    fun toggleMemoryFavorite(memory: MemoryPhoto) {
        viewModelScope.launch {
            repository.setMemoryFavorite(memory.id, !memory.isFavorite)
        }
    }

    fun deleteMemory(id: Long) {
        viewModelScope.launch {
            repository.deleteMemory(id)
            _toastMessage.tryEmit("Fotoğraf albümden kaldırıldı")
        }
    }
}
