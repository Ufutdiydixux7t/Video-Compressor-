package com.example.videocompressor.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

val Context.settingsDataStore by preferencesDataStore(name = "settings")

object SettingsKeys {
    val LANGUAGE = stringPreferencesKey("language")
    val THEME = stringPreferencesKey("theme")
    val DEFAULT_PRESET = stringPreferencesKey("default_preset")
    val DEFAULT_FORMAT = stringPreferencesKey("default_format")
    val DEFAULT_SPEED = stringPreferencesKey("default_speed")
    val WELCOME_SHOWN = booleanPreferencesKey("welcome_shown")
    val AUDIO_PRESERVE = booleanPreferencesKey("audio_preserve")
    val NOTIFICATIONS = booleanPreferencesKey("notifications")
}

class SettingsDataStore(private val context: Context) {
    val language: Flow<String> = context.settingsDataStore.data.map { it[SettingsKeys.LANGUAGE] ?: "system" }
    val theme: Flow<String> = context.settingsDataStore.data.map { it[SettingsKeys.THEME] ?: "system" }
    val defaultPreset: Flow<String> = context.settingsDataStore.data.map { it[SettingsKeys.DEFAULT_PRESET] ?: "BALANCED" }
    val defaultFormat: Flow<String> = context.settingsDataStore.data.map { it[SettingsKeys.DEFAULT_FORMAT] ?: "MP4" }
    val defaultSpeed: Flow<String> = context.settingsDataStore.data.map { it[SettingsKeys.DEFAULT_SPEED] ?: "NORMAL" }
    val welcomeShown: Flow<Boolean?> = context.settingsDataStore.data
        .map { it[SettingsKeys.WELCOME_SHOWN] ?: false }
        .catch { emit(false) }
    val audioPreserve: Flow<Boolean> = context.settingsDataStore.data.map { it[SettingsKeys.AUDIO_PRESERVE] ?: true }
    val notifications: Flow<Boolean> = context.settingsDataStore.data.map { it[SettingsKeys.NOTIFICATIONS] ?: true }

    suspend fun setLanguage(v: String) { context.settingsDataStore.edit { it[SettingsKeys.LANGUAGE] = v } }
    suspend fun setTheme(v: String) { context.settingsDataStore.edit { it[SettingsKeys.THEME] = v } }
    suspend fun setDefaultPreset(v: String) { context.settingsDataStore.edit { it[SettingsKeys.DEFAULT_PRESET] = v } }
    suspend fun setDefaultFormat(v: String) { context.settingsDataStore.edit { it[SettingsKeys.DEFAULT_FORMAT] = v } }
    suspend fun setDefaultSpeed(v: String) { context.settingsDataStore.edit { it[SettingsKeys.DEFAULT_SPEED] = v } }
    suspend fun setWelcomeShown(v: Boolean) { context.settingsDataStore.edit { it[SettingsKeys.WELCOME_SHOWN] = v } }
    suspend fun setAudioPreserve(v: Boolean) { context.settingsDataStore.edit { it[SettingsKeys.AUDIO_PRESERVE] = v } }
    suspend fun setNotifications(v: Boolean) { context.settingsDataStore.edit { it[SettingsKeys.NOTIFICATIONS] = v } }
}
