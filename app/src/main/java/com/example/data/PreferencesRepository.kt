package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.avaDataStore by preferencesDataStore(name = "ava_ambient_prefs")

data class UserPreferences(
    val masterVolume: Float = 0.80f,
    val fadeOutEnabled: Boolean = true,
    val favoriteIds: Set<SoundId> = emptySet(),
    val selectedYogaTrackId: String = YogaMusicCatalog.defaultTrackId,
    val savedMixes: List<SavedMix> = emptyList()
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val MASTER_VOLUME = floatPreferencesKey("master_volume")
        val FADE_OUT = booleanPreferencesKey("fade_out_enabled")
        val FAVORITES = stringSetPreferencesKey("favorite_sounds")
        val SELECTED_YOGA_TRACK = stringPreferencesKey("selected_yoga_track")
        val SAVED_MIXES = stringPreferencesKey("saved_mixes_json")
    }

    val preferencesFlow: Flow<UserPreferences> = context.avaDataStore.data.map { prefs ->
        val master = prefs[Keys.MASTER_VOLUME] ?: 0.80f
        val fadeOut = prefs[Keys.FADE_OUT] ?: true
        val favorites = (prefs[Keys.FAVORITES] ?: emptySet())
            .mapNotNull { SoundId.fromKey(it) }
            .toSet()
        val yogaTrack = prefs[Keys.SELECTED_YOGA_TRACK]?.takeIf { YogaMusicCatalog.byId.containsKey(it) }
            ?: YogaMusicCatalog.defaultTrackId
        val mixes = decodeMixes(prefs[Keys.SAVED_MIXES])
        UserPreferences(
            masterVolume = master,
            fadeOutEnabled = fadeOut,
            favoriteIds = favorites,
            selectedYogaTrackId = yogaTrack,
            savedMixes = mixes
        )
    }

    suspend fun setMasterVolume(volume: Float) {
        context.avaDataStore.edit { it[Keys.MASTER_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setFadeOutEnabled(enabled: Boolean) {
        context.avaDataStore.edit { it[Keys.FADE_OUT] = enabled }
    }

    suspend fun toggleFavorite(id: SoundId) {
        context.avaDataStore.edit { prefs ->
            val current = (prefs[Keys.FAVORITES] ?: emptySet()).toMutableSet()
            if (!current.add(id.key)) current.remove(id.key)
            prefs[Keys.FAVORITES] = current
        }
    }

    suspend fun setSelectedYogaTrack(trackId: String) {
        context.avaDataStore.edit { prefs -> prefs[Keys.SELECTED_YOGA_TRACK] = trackId }
    }

    suspend fun saveMixes(mixes: List<SavedMix>) {
        context.avaDataStore.edit { prefs -> prefs[Keys.SAVED_MIXES] = encodeMixes(mixes) }
    }

    private fun encodeMixes(mixes: List<SavedMix>): String {
        val array = JSONArray()
        mixes.forEach { mix ->
            val layersObj = JSONObject()
            mix.layers.forEach { (id, vol) -> layersObj.put(id.key, vol.toDouble()) }
            val obj = JSONObject()
                .put("id", mix.id)
                .put("name", mix.name)
                .put("createdAt", mix.createdAt)
                .put("layers", layersObj)
            mix.yogaTrackId?.let { obj.put("yogaTrackId", it) }
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodeMixes(raw: String?): List<SavedMix> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val layersObj = obj.getJSONObject("layers")
                    val layers = mutableMapOf<SoundId, Float>()
                    val keys = layersObj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        SoundId.fromKey(k)?.let { id ->
                            layers[id] = layersObj.optDouble(k, 0.6).toFloat().coerceIn(0f, 1f)
                        }
                    }
                    val yogaId = obj.optString("yogaTrackId").takeIf { it.isNotEmpty() && YogaMusicCatalog.byId.containsKey(it) }
                    if (layers.isNotEmpty()) {
                        add(
                            SavedMix(
                                id = obj.getString("id"),
                                name = obj.getString("name"),
                                layers = layers,
                                yogaTrackId = yogaId,
                                createdAt = obj.optLong("createdAt", 0L)
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }
}
