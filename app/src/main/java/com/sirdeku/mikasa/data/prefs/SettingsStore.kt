package com.sirdeku.mikasa.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "mikasa_settings")

data class MikasaSettings(
    val language: String = "hi",
    val cloudEnabled: Boolean = false,
    val cloudProvider: String = "",
    val cloudKeyConfigured: Boolean = false,
    val allowMemoryInCloud: Boolean = false,
    val greetingEnabled: Boolean = true
)

class SettingsStore(private val context: Context) {

    private object Keys {
        val language = stringPreferencesKey("language")
        val cloudEnabled = booleanPreferencesKey("cloud_enabled")
        val cloudProvider = stringPreferencesKey("cloud_provider")
        val cloudKeyConfigured = booleanPreferencesKey("cloud_key_configured")
        val allowMemoryInCloud = booleanPreferencesKey("allow_memory_in_cloud")
        val greetingEnabled = booleanPreferencesKey("greeting_enabled")
    }

    val settings: Flow<MikasaSettings> = context.dataStore.data.map { prefs ->
        MikasaSettings(
            language = prefs[Keys.language] ?: "hi",
            cloudEnabled = prefs[Keys.cloudEnabled] ?: false,
            cloudProvider = prefs[Keys.cloudProvider] ?: "",
            cloudKeyConfigured = prefs[Keys.cloudKeyConfigured] ?: false,
            allowMemoryInCloud = prefs[Keys.allowMemoryInCloud] ?: false,
            greetingEnabled = prefs[Keys.greetingEnabled] ?: true
        )
    }

    suspend fun setLanguage(value: String) = context.dataStore.edit { it[Keys.language] = value }

    suspend fun setCloudEnabled(value: Boolean) = context.dataStore.edit { it[Keys.cloudEnabled] = value }

    suspend fun setCloudProvider(value: String) = context.dataStore.edit { it[Keys.cloudProvider] = value }

    suspend fun setCloudKeyConfigured(value: Boolean) =
        context.dataStore.edit { it[Keys.cloudKeyConfigured] = value }

    suspend fun setAllowMemoryInCloud(value: Boolean) =
        context.dataStore.edit { it[Keys.allowMemoryInCloud] = value }

    suspend fun setGreetingEnabled(value: Boolean) =
        context.dataStore.edit { it[Keys.greetingEnabled] = value }
}
