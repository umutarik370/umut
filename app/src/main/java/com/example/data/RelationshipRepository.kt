package com.example.data

import android.net.Uri
import com.example.model.AppThemeMode
import com.example.model.MemoryPhoto
import com.example.model.MilestoneLevel
import com.example.model.RelationshipSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class RelationshipRepository(
    private val database: AppDatabase,
    private val settingsStore: SettingsDataStore,
    private val photoStorage: PhotoStorageManager,
) {
    private val levelDao = database.levelDao()
    private val memoryDao = database.memoryDao()

    val settingsFlow: Flow<RelationshipSettings> = settingsStore.settingsFlow

    val levelsFlow: Flow<List<MilestoneLevel>> = levelDao.observeAll().map { entities ->
        entities.map { it.toDomain() }
    }

    val memoriesFlow: Flow<List<MemoryPhoto>> = memoryDao.observeAll().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun ensureSeeded() {
        if (levelDao.count() == 0) {
            levelDao.insertAll(DefaultLevels.createSeedLevels())
        }
    }

    suspend fun saveProfile(
        partnerOne: String,
        partnerTwo: String,
        motto: String,
        startEpochMillis: Long,
    ) {
        settingsStore.saveProfile(partnerOne, partnerTwo, motto, startEpochMillis, hasCustomizedDate = true)
    }

    suspend fun updateStartDate(startEpochMillis: Long) {
        settingsStore.saveStartEpoch(startEpochMillis)
    }

    suspend fun updateThemeMode(mode: AppThemeMode) {
        settingsStore.saveThemeMode(mode)
    }

    suspend fun updateCoverPhoto(uri: Uri?, previousPath: String?): String? {
        if (uri == null) {
            photoStorage.deleteFileIfExists(previousPath)
            settingsStore.saveCoverPhotoPath(null)
            return null
        }
        val saved = photoStorage.importPhotoFromUri(uri, prefix = "cover")
        if (saved != null) {
            photoStorage.deleteFileIfExists(previousPath)
            settingsStore.saveCoverPhotoPath(saved)
        }
        return saved
    }

    suspend fun setLevelClaimed(levelId: String, claimed: Boolean) {
        levelDao.setClaimed(levelId, claimed)
    }

    suspend fun updateLevelCustomNote(levelId: String, note: String) {
        levelDao.updateCustomNote(levelId, note.trim())
    }

    suspend fun addCustomLevel(
        title: String,
        requiredDays: Long,
        subtitle: String,
        loveLetter: String,
        iconKey: String,
    ) {
        val currentCount = levelDao.count()
        val id = "custom_${UUID.randomUUID().toString().take(8)}"
        levelDao.upsert(
            LevelEntity(
                id = id,
                levelNumber = currentCount + 1,
                title = title.trim(),
                requiredSeconds = requiredDays.coerceAtLeast(0L) * 86_400L,
                subtitle = subtitle.trim().ifBlank { "$requiredDays. gün özel anımız" },
                loveLetter = loveLetter.trim().ifBlank { "Bu özel günü birlikte kutlamak için sabırsızlanıyorum." },
                iconKey = iconKey,
                isCustom = true,
                isClaimed = false,
                customNote = "",
            )
        )
    }

    suspend fun deleteCustomLevel(levelId: String) {
        memoryDao.unlinkLevel(levelId)
        levelDao.deleteCustom(levelId)
    }

    suspend fun addMemory(
        photoUri: Uri,
        caption: String,
        location: String,
        dateEpochMillis: Long,
        levelId: String?,
        isFavorite: Boolean,
    ): Boolean {
        val savedPath = photoStorage.importPhotoFromUri(photoUri, prefix = "mem") ?: return false
        memoryDao.insert(
            MemoryEntity(
                filePath = savedPath,
                caption = caption.trim(),
                location = location.trim(),
                dateEpochMillis = dateEpochMillis,
                levelId = levelId,
                isFavorite = isFavorite,
            )
        )
        return true
    }

    suspend fun updateMemory(
        id: Long,
        caption: String,
        location: String,
        levelId: String?,
        dateEpochMillis: Long,
        isFavorite: Boolean,
    ) {
        memoryDao.update(
            id = id,
            caption = caption.trim(),
            location = location.trim(),
            levelId = levelId,
            dateEpochMillis = dateEpochMillis,
            isFavorite = isFavorite,
        )
    }

    suspend fun setMemoryFavorite(id: Long, isFavorite: Boolean) {
        memoryDao.setFavorite(id, isFavorite)
    }

    suspend fun deleteMemory(id: Long) {
        val existing = memoryDao.getById(id)
        memoryDao.deleteById(id)
        photoStorage.deleteFileIfExists(existing?.filePath)
    }

    private fun LevelEntity.toDomain() = MilestoneLevel(
        id = id,
        levelNumber = levelNumber,
        title = title,
        requiredSeconds = requiredSeconds,
        subtitle = subtitle,
        loveLetter = loveLetter,
        iconKey = iconKey,
        isCustom = isCustom,
        isClaimed = isClaimed,
        customNote = customNote,
    )

    private fun MemoryEntity.toDomain() = MemoryPhoto(
        id = id,
        filePath = filePath,
        caption = caption,
        location = location,
        dateEpochMillis = dateEpochMillis,
        levelId = levelId,
        isFavorite = isFavorite,
        createdAt = createdAt,
    )
}
