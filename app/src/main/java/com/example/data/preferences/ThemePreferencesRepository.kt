package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AiGeneratedVideoRecord
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "fitsphere_prefs")

class ThemePreferencesRepository(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme_mode")
    private val favoriteVideosKey = stringSetPreferencesKey("favorite_video_ids")
    private val offlinePacksKey = stringSetPreferencesKey("offline_video_packs")
    private val customVideosJsonKey = stringPreferencesKey("custom_video_uris_json")
    private val generatedAiVideosJsonKey = stringPreferencesKey("generated_ai_videos_json")

    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        val raw = prefs[themeKey]
        ThemeMode.entries.firstOrNull { it.name == raw } ?: ThemeMode.DARK
    }

    val favoriteVideoIds: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[favoriteVideosKey] ?: emptySet()
    }

    val offlineVideoPackIds: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[offlinePacksKey] ?: emptySet()
    }

    val customVideoUris: Flow<Map<String, String>> = context.dataStore.data.map { prefs ->
        val raw = prefs[customVideosJsonKey] ?: return@map emptyMap()
        try {
            val json = JSONObject(raw)
            buildMap {
                json.keys().forEach { k ->
                    val v = json.optString(k, "")
                    if (v.isNotBlank()) put(k, v)
                }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    val generatedAiVideos: Flow<List<AiGeneratedVideoRecord>> = context.dataStore.data.map { prefs ->
        val raw = prefs[generatedAiVideosJsonKey] ?: return@map emptyList()
        decodeAiVideoRecords(raw)
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[themeKey] = mode.name
        }
    }

    suspend fun toggleFavoriteVideo(videoId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[favoriteVideosKey]?.toMutableSet() ?: mutableSetOf()
            if (videoId in current) current.remove(videoId) else current.add(videoId)
            prefs[favoriteVideosKey] = current
        }
    }

    suspend fun toggleOfflinePack(videoId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[offlinePacksKey]?.toMutableSet() ?: mutableSetOf()
            if (videoId in current) current.remove(videoId) else current.add(videoId)
            prefs[offlinePacksKey] = current
        }
    }

    suspend fun saveCustomVideoUri(videoId: String, uriOrUrl: String?) {
        context.dataStore.edit { prefs ->
            val existing = prefs[customVideosJsonKey]?.let {
                try { JSONObject(it) } catch (_: Exception) { JSONObject() }
            } ?: JSONObject()
            if (uriOrUrl.isNullOrBlank()) {
                existing.remove(videoId)
            } else {
                existing.put(videoId, uriOrUrl.trim())
            }
            prefs[customVideosJsonKey] = existing.toString()
        }
    }

    suspend fun saveGeneratedAiVideo(record: AiGeneratedVideoRecord) {
        context.dataStore.edit { prefs ->
            val existing = prefs[generatedAiVideosJsonKey]?.let { decodeAiVideoRecords(it) }.orEmpty()
            val updated = (listOf(record) + existing.filterNot { it.id == record.id })
                .sortedByDescending { it.createdAtMs }
            prefs[generatedAiVideosJsonKey] = encodeAiVideoRecords(updated)
        }
    }

    suspend fun deleteGeneratedAiVideo(videoId: String) {
        var fileToDelete: String? = null
        context.dataStore.edit { prefs ->
            val existing = prefs[generatedAiVideosJsonKey]?.let { decodeAiVideoRecords(it) }.orEmpty()
            fileToDelete = existing.firstOrNull { it.id == videoId }?.localMp4Path
            val updated = existing.filterNot { it.id == videoId }
            prefs[generatedAiVideosJsonKey] = encodeAiVideoRecords(updated)
        }
        fileToDelete?.let { path ->
            try {
                val f = File(path)
                if (f.exists()) f.delete()
            } catch (_: Exception) {
                // Best effort file cleanup
            }
        }
    }

    companion object {
        fun encodeAiVideoRecords(list: List<AiGeneratedVideoRecord>): String {
            val arr = JSONArray()
            list.forEach { rec ->
                arr.put(
                    JSONObject().apply {
                        put("id", rec.id)
                        put("title", rec.title)
                        put("subjectType", rec.subjectType)
                        put("category", rec.category)
                        put("actionPrompt", rec.actionPrompt)
                        put("techniqueSafetyReview", rec.techniqueSafetyReview)
                        put("subtitlesSteps", JSONArray(rec.subtitlesSteps))
                        put("customizationSummary", rec.customizationSummary)
                        put("languageLabel", rec.languageLabel)
                        put("cameraAngle", rec.cameraAngle)
                        put("durationSeconds", rec.durationSeconds)
                        put("localMp4Path", rec.localMp4Path)
                        put("remoteVideoUri", rec.remoteVideoUri)
                        put("modelUsed", rec.modelUsed)
                        put("createdAtMs", rec.createdAtMs)
                    }
                )
            }
            return arr.toString()
        }

        fun decodeAiVideoRecords(raw: String): List<AiGeneratedVideoRecord> {
            return try {
                val arr = JSONArray(raw)
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val subsArr = obj.optJSONArray("subtitlesSteps")
                        val subs = buildList {
                            if (subsArr != null) {
                                for (j in 0 until subsArr.length()) {
                                    val line = subsArr.optString(j, "")
                                    if (line.isNotBlank()) add(line)
                                }
                            }
                        }
                        val path = obj.optString("localMp4Path", "")
                        val id = obj.optString("id", "")
                        if (id.isNotBlank() && path.isNotBlank()) {
                            add(
                                AiGeneratedVideoRecord(
                                    id = id,
                                    title = obj.optString("title", "AI Video"),
                                    subjectType = obj.optString("subjectType", "WORKOUT"),
                                    category = obj.optString("category", "Fitness"),
                                    actionPrompt = obj.optString("actionPrompt", ""),
                                    techniqueSafetyReview = obj.optString("techniqueSafetyReview", ""),
                                    subtitlesSteps = subs,
                                    customizationSummary = obj.optString("customizationSummary", ""),
                                    languageLabel = obj.optString("languageLabel", "English"),
                                    cameraAngle = obj.optString("cameraAngle", "Side View"),
                                    durationSeconds = obj.optInt("durationSeconds", 6),
                                    localMp4Path = path,
                                    remoteVideoUri = obj.optString("remoteVideoUri", ""),
                                    modelUsed = obj.optString("modelUsed", "veo"),
                                    createdAtMs = obj.optLong("createdAtMs", 0L)
                                )
                            )
                        }
                    }
                }
            } catch (_: Exception) {
                emptyList()
            }
        }
    }
}
