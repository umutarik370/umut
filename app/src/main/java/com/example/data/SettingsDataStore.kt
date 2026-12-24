package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppThemeMode
import com.example.model.RelationshipSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.relationshipDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "relationship_settings"
)

class SettingsDataStore(private val context: Context) {
    private val keyPartnerOne = stringPreferencesKey("partner_one")
    private val keyPartnerTwo = stringPreferencesKey("partner_two")
    private val keyMotto = stringPreferencesKey("motto")
    private val keyStartEpoch = longPreferencesKey("start_epoch_millis")
    private val keyCoverPath = stringPreferencesKey("cover_photo_path")
    private val keyThemeMode = stringPreferencesKey("theme_mode")
    private val keyCustomizedDate = booleanPreferencesKey("has_customized_date")

    private val defaultStartEpoch: Long = RelationshipSettings.defaultStartEpochMillis()

    val settingsFlow: Flow<RelationshipSettings> = context.relationshipDataStore.data.map { prefs ->
        val themeStr = prefs[keyThemeMode] ?: AppThemeMode.SYSTEM.name
        val themeMode = runCatching { AppThemeMode.valueOf(themeStr) }.getOrDefault(AppThemeMode.SYSTEM)
        RelationshipSettings(
            partnerOne = prefs[keyPartnerOne] ?: "Sen",
            partnerTwo = prefs[keyPartnerTwo] ?: "Ben",
            motto = prefs[keyMotto] ?: "Her geçen saniye, seninle daha güzel.",
            startEpochMillis = prefs[keyStartEpoch] ?: defaultStartEpoch,
            coverPhotoPath = prefs[keyCoverPath]?.takeIf { it.isNotBlank() },
            themeMode = themeMode,
            hasCustomizedDate = prefs[keyCustomizedDate] ?: false,
        )
    }

    suspend fun saveProfile(
        partnerOne: String,
        partnerTwo: String,
        motto: String,
        startEpochMillis: Long,
        hasCustomizedDate: Boolean = true,
    ) {
        context.relationshipDataStore.edit { prefs ->
            prefs[keyPartnerOne] = partnerOne.trim().ifBlank { "Sen" }
            prefs[keyPartnerTwo] = partnerTwo.trim().ifBlank { "Ben" }
            prefs[keyMotto] = motto.trim().ifBlank { "Her geçen saniye, seninle daha güzel." }
            prefs[keyStartEpoch] = startEpochMillis
            prefs[keyCustomizedDate] = hasCustomizedDate
        }
    }

    suspend fun saveStartEpoch(startEpochMillis: Long) {
        context.relationshipDataStore.edit { prefs ->
            prefs[keyStartEpoch] = startEpochMillis
            prefs[keyCustomizedDate] = true
        }
    }

    suspend fun saveCoverPhotoPath(path: String?) {
        context.relationshipDataStore.edit { prefs ->
            if (path.isNullOrBlank()) {
                prefs.remove(keyCoverPath)
            } else {
                prefs[keyCoverPath] = path
            }
        }
    }

    suspend fun saveThemeMode(themeMode: AppThemeMode) {
        context.relationshipDataStore.edit { prefs ->
            prefs[keyThemeMode] = themeMode.name
        }
    }
}
