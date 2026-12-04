package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.Source
import com.example.ui.i18n.AppLang
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val Context.bablaDataStore: DataStore<Preferences> by preferencesDataStore(name = "babla_tv_prefs")

class LocalPreferencesStore(context: Context) {
    private val dataStore = context.applicationContext.bablaDataStore

    companion object {
        private val KEY_LANG = stringPreferencesKey("babla_lang")
        private val KEY_SOURCES = stringPreferencesKey("babla_sources")
        private val KEY_INSTALL_ID = stringPreferencesKey("babla_install_id")
        private val KEY_INSTALL_RECORDED = booleanPreferencesKey("babla_install_recorded")
        private val KEY_DEAD_URLS = stringSetPreferencesKey("babla_dead_stream_urls")
        private val KEY_LAST_NOTIFIED_VERSION = intPreferencesKey("babla_last_notified_version")
        private val KEY_NOTIFICATION_PERMISSION_ASKED = booleanPreferencesKey("babla_notif_perm_asked")
    }

    val selectedLang: Flow<AppLang> = dataStore.data.map { prefs ->
        AppLang.fromCodeOrSystem(prefs[KEY_LANG])
    }

    val localSources: Flow<List<Source>> = dataStore.data.map { prefs ->
        decodeSources(prefs[KEY_SOURCES].orEmpty())
    }

    val deadStreamUrls: Flow<Set<String>> = dataStore.data.map { prefs ->
        prefs[KEY_DEAD_URLS].orEmpty()
    }

    suspend fun setLang(lang: AppLang) {
        dataStore.edit { prefs ->
            prefs[KEY_LANG] = lang.code
        }
    }

    suspend fun getOrCreateInstallId(): String {
        val existing = dataStore.data.first()[KEY_INSTALL_ID]?.trim().orEmpty()
        if (existing.length in 8..64) return existing
        val generated = UUID.randomUUID().toString()
        dataStore.edit { prefs ->
            val current = prefs[KEY_INSTALL_ID]?.trim().orEmpty()
            if (current.length !in 8..64) {
                prefs[KEY_INSTALL_ID] = generated
            }
        }
        return dataStore.data.first()[KEY_INSTALL_ID] ?: generated
    }

    suspend fun isInstallRecorded(): Boolean =
        dataStore.data.first()[KEY_INSTALL_RECORDED] == true

    suspend fun markInstallRecorded() {
        dataStore.edit { prefs ->
            prefs[KEY_INSTALL_RECORDED] = true
        }
    }

    suspend fun getLastNotifiedVersion(): Int =
        dataStore.data.first()[KEY_LAST_NOTIFIED_VERSION] ?: 0

    suspend fun setLastNotifiedVersion(versionCode: Int) {
        dataStore.edit { prefs ->
            val current = prefs[KEY_LAST_NOTIFIED_VERSION] ?: 0
            if (versionCode > current) {
                prefs[KEY_LAST_NOTIFIED_VERSION] = versionCode
            }
        }
    }

    suspend fun hasAskedNotificationPermission(): Boolean =
        dataStore.data.first()[KEY_NOTIFICATION_PERMISSION_ASKED] == true

    suspend fun markNotificationPermissionAsked() {
        dataStore.edit { prefs ->
            prefs[KEY_NOTIFICATION_PERMISSION_ASKED] = true
        }
    }

    suspend fun saveLocalSources(sources: List<Source>) {
        val customOnly = sources.filterNot { it.isBuiltIn }
        dataStore.edit { prefs ->
            prefs[KEY_SOURCES] = encodeSources(customOnly)
        }
    }

    suspend fun addLocalSource(source: Source) {
        dataStore.edit { prefs ->
            val current = decodeSources(prefs[KEY_SOURCES].orEmpty())
                .filterNot { it.id == source.id }
            prefs[KEY_SOURCES] = encodeSources(current + source)
        }
    }

    suspend fun removeLocalSource(sourceId: String) {
        dataStore.edit { prefs ->
            val current = decodeSources(prefs[KEY_SOURCES].orEmpty())
                .filterNot { it.id == sourceId }
            prefs[KEY_SOURCES] = encodeSources(current)
        }
    }

    suspend fun addDeadStreamUrls(urls: Collection<String>) {
        val cleaned = urls.asSequence()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .toList()
        if (cleaned.isEmpty()) return
        dataStore.edit { prefs ->
            val current = prefs[KEY_DEAD_URLS].orEmpty().toMutableSet()
            current.addAll(cleaned)
            prefs[KEY_DEAD_URLS] = if (current.size > 4_000) {
                current.toList().takeLast(4_000).toSet()
            } else {
                current
            }
        }
    }

    suspend fun clearDeadStreamUrls() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_DEAD_URLS)
        }
    }

    private fun encodeSources(sources: List<Source>): String {
        val arr = JSONArray()
        for (src in sources) {
            val obj = JSONObject()
            obj.put("id", src.id)
            obj.put("name", src.name)
            when (src) {
                is Source.M3u -> {
                    obj.put("type", "m3u")
                    obj.put("url", src.url)
                }
                is Source.Xtream -> {
                    obj.put("type", "xtream")
                    obj.put("server", src.server)
                    obj.put("username", src.username)
                    obj.put("password", src.password)
                }
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun decodeSources(raw: String): List<Source> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            val result = ArrayList<Source>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id").trim()
                val name = obj.optString("name").trim()
                val type = obj.optString("type").trim()
                if (id.isEmpty() || name.isEmpty()) continue
                when (type) {
                    "m3u" -> {
                        val url = obj.optString("url").trim()
                        if (url.isNotEmpty()) {
                            result.add(Source.M3u(id = id, name = name, url = url))
                        }
                    }
                    "xtream" -> {
                        val server = obj.optString("server").trim()
                        val username = obj.optString("username").trim()
                        val password = obj.optString("password")
                        if (server.isNotEmpty() && username.isNotEmpty()) {
                            result.add(
                                Source.Xtream(
                                    id = id,
                                    name = name,
                                    server = server,
                                    username = username,
                                    password = password
                                )
                            )
                        }
                    }
                }
            }
            result
        }.getOrDefault(emptyList())
    }
}
