package com.spiderybook.tunerlucky.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class LibraryManager(
    context: Context
) {
    private val appContext = context.applicationContext

    companion object {
        private val LIBRARY_APPS = stringPreferencesKey("library_apps")
        private val FAVORITES = stringPreferencesKey("favorite_apps")
        private val GAME_PROFILES = stringPreferencesKey("game_profiles")
        private val GAME_TUNING = stringPreferencesKey("game_tuning")
        private val LAST_PLAYED = stringPreferencesKey("last_played")
        private val LOGS = stringPreferencesKey("logs")

        val FPS_COUNTER = booleanPreferencesKey("fps_counter")
        val AUTO_DETECTION = booleanPreferencesKey("auto_detection")
        val AUTO_OVERLAY = booleanPreferencesKey("auto_overlay")

        internal fun decodeList(raw: String?): List<String> {
            if (raw.isNullOrBlank()) return emptyList()
            val trimmed = raw.trim()
            if (trimmed.startsWith("[")) {
                return runCatching {
                    val array = JSONArray(trimmed)
                    List(array.length()) { index -> array.optString(index) }
                        .filter { it.isNotBlank() }
                }.getOrDefault(emptyList())
            }
            return trimmed.split("|").filter { it.isNotBlank() }
        }

        internal fun encodeList(items: Collection<String>): String {
            val array = JSONArray()
            items.filter { it.isNotBlank() }.forEach { array.put(it) }
            return array.toString()
        }

        internal fun decodeMap(raw: String?): Map<String, String> {
            if (raw.isNullOrBlank()) return emptyMap()
            val trimmed = raw.trim()
            if (trimmed.startsWith("{")) {
                return runCatching {
                    val obj = JSONObject(trimmed)
                    buildMap {
                        val keys = obj.keys()
                        while (keys.hasNext()) {
                            val key = keys.next()
                            put(key, obj.optString(key))
                        }
                    }
                }.getOrDefault(emptyMap())
            }
            return decodeList(trimmed).mapNotNull { item ->
                val separator = item.indexOf("=")
                if (separator <= 0) null
                else item.substring(0, separator) to item.substring(separator + 1)
            }.toMap()
        }

        internal fun encodeMap(map: Map<String, String>): String {
            val obj = JSONObject()
            map.forEach { (k, v) -> obj.put(k, v) }
            return obj.toString()
        }
    }

    val libraryApps: Flow<List<String>>
        get() = appContext.dataStore.data.map { preferences ->
            decodeList(preferences[LIBRARY_APPS])
        }

    val favoriteApps: Flow<Set<String>>
        get() = appContext.dataStore.data.map { preferences ->
            decodeList(preferences[FAVORITES]).toSet()
        }

    val gameProfiles: Flow<Map<String, PerformanceProfile>>
        get() = appContext.dataStore.data.map { preferences ->
            decodeMap(preferences[GAME_PROFILES]).mapValues { entry ->
                runCatching { PerformanceProfile.valueOf(entry.value) }
                    .getOrDefault(PerformanceProfile.BALANCED)
            }
        }

    val gameTuningConfigs: Flow<Map<String, GameTuningConfig>>
        get() = appContext.dataStore.data.map { preferences ->
            decodeMap(preferences[GAME_TUNING]).mapValues { entry ->
                GameTuningConfig.fromJson(entry.value)
            }
        }

    val lastPlayed: Flow<Map<String, Long>>
        get() = appContext.dataStore.data.map { preferences ->
            decodeMap(preferences[LAST_PLAYED]).mapValues { entry ->
                entry.value.toLongOrNull() ?: 0L
            }
        }

    val logs: Flow<List<String>>
        get() = appContext.dataStore.data.map { preferences ->
            decodeList(preferences[LOGS]).ifEmpty {
                preferences[LOGS]?.lines()?.filter { it.isNotBlank() } ?: emptyList()
            }
        }

    val fpsCounter: Flow<Boolean>
        get() = appContext.dataStore.data.map { it[FPS_COUNTER] ?: true }

    val autoDetection: Flow<Boolean>
        get() = appContext.dataStore.data.map { it[AUTO_DETECTION] ?: false }

    val autoOverlay: Flow<Boolean>
        get() = appContext.dataStore.data.map { it[AUTO_OVERLAY] ?: true }

    suspend fun addApp(packageName: String) {
        appContext.dataStore.edit { preferences ->
            val current = decodeList(preferences[LIBRARY_APPS]).toMutableSet()
            current.add(packageName)
            preferences[LIBRARY_APPS] = encodeList(current)
        }
    }

    suspend fun removeApp(packageName: String) {
        appContext.dataStore.edit { preferences ->
            val current = decodeList(preferences[LIBRARY_APPS]).toMutableSet()
            current.remove(packageName)
            preferences[LIBRARY_APPS] = encodeList(current)

            val favs = decodeList(preferences[FAVORITES]).filterNot { it == packageName }
            preferences[FAVORITES] = encodeList(favs)

            val profiles = decodeMap(preferences[GAME_PROFILES]).filterKeys { it != packageName }
            preferences[GAME_PROFILES] = encodeMap(profiles)

            val played = decodeMap(preferences[LAST_PLAYED]).filterKeys { it != packageName }
            preferences[LAST_PLAYED] = encodeMap(played)
        }
    }

    suspend fun toggleFavorite(packageName: String) {
        appContext.dataStore.edit { preferences ->
            val current = decodeList(preferences[FAVORITES]).toMutableSet()
            if (!current.add(packageName)) {
                current.remove(packageName)
            }
            preferences[FAVORITES] = encodeList(current)
        }
    }

    suspend fun setProfile(packageName: String, profile: PerformanceProfile) {
        appContext.dataStore.edit { preferences ->
            val current = decodeMap(preferences[GAME_PROFILES]).toMutableMap()
            current[packageName] = profile.name
            preferences[GAME_PROFILES] = encodeMap(current)
        }
    }

    suspend fun setGameTuning(packageName: String, config: GameTuningConfig) {
        appContext.dataStore.edit { preferences ->
            val current = decodeMap(preferences[GAME_TUNING]).toMutableMap()
            current[packageName] = config.toJson()
            preferences[GAME_TUNING] = encodeMap(current)
        }
    }

    suspend fun markPlayed(packageName: String) {
        appContext.dataStore.edit { preferences ->
            val current = decodeMap(preferences[LAST_PLAYED]).toMutableMap()
            current[packageName] = System.currentTimeMillis().toString()
            preferences[LAST_PLAYED] = encodeMap(current)
        }
    }

    suspend fun setFpsCounter(enabled: Boolean) {
        appContext.dataStore.edit { it[FPS_COUNTER] = enabled }
    }

    suspend fun setAutoDetection(enabled: Boolean) {
        appContext.dataStore.edit { it[AUTO_DETECTION] = enabled }
    }

    suspend fun setAutoOverlay(enabled: Boolean) {
        appContext.dataStore.edit { it[AUTO_OVERLAY] = enabled }
    }

    suspend fun addLog(message: String) {
        appContext.dataStore.edit { preferences ->
            val time = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                .format(java.util.Date())
            val existing = decodeList(preferences[LOGS]).ifEmpty {
                preferences[LOGS]?.lines()?.filter { it.isNotBlank() } ?: emptyList()
            }
            val next = (listOf("$time  $message") + existing).take(80)
            preferences[LOGS] = encodeList(next)
        }
    }

    suspend fun clearLibrary() {
        appContext.dataStore.edit { preferences ->
            preferences.remove(LIBRARY_APPS)
        }
    }
}
