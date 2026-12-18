package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AmbientAudioEngine
import com.example.data.PreferencesRepository
import com.example.data.SavedMix
import com.example.data.SoundCatalog
import com.example.data.SoundCategory
import com.example.data.SoundId
import com.example.data.SoundPreset
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class MainUiState(
    val selectedCategory: SoundCategory = SoundCategory.ALL,
    val activeLayers: Map<SoundId, Float> = emptyMap(),
    val isPlaying: Boolean = false,
    val masterVolume: Float = 0.80f,
    val favoriteIds: Set<SoundId> = emptySet(),
    val savedMixes: List<SavedMix> = emptyList(),
    val fadeOutEnabled: Boolean = true,
    val timerTotalSeconds: Int = 0,
    val timerRemainingSeconds: Int = 0,
    val activePresetTitle: String? = null
) {
    val isTimerActive: Boolean get() = timerRemainingSeconds > 0
    val hasActiveSounds: Boolean get() = activeLayers.isNotEmpty()
    val filteredSounds
        get() = if (selectedCategory == SoundCategory.ALL) {
            SoundCatalog.allSounds
        } else {
            SoundCatalog.allSounds.filter { it.category == selectedCategory }
        }
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val audioEngine = AmbientAudioEngine(application.applicationContext)
    private val repository = PreferencesRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.preferencesFlow.collect { prefs ->
                _uiState.update { state ->
                    state.copy(
                        masterVolume = prefs.masterVolume,
                        fadeOutEnabled = prefs.fadeOutEnabled,
                        favoriteIds = prefs.favoriteIds,
                        savedMixes = prefs.savedMixes
                    )
                }
                pushMixToEngine()
            }
        }
    }

    fun selectCategory(category: SoundCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun toggleSound(soundId: SoundId) {
        val defaultVol = SoundCatalog.byId[soundId]?.defaultVolume ?: 0.65f
        _uiState.update { state ->
            val updated = state.activeLayers.toMutableMap()
            val turningOn = !updated.containsKey(soundId)
            if (turningOn) {
                updated[soundId] = defaultVol
            } else {
                updated.remove(soundId)
            }
            val nowPlaying = if (updated.isEmpty()) false else if (turningOn) true else state.isPlaying
            state.copy(
                activeLayers = updated,
                isPlaying = nowPlaying,
                activePresetTitle = null
            )
        }
        pushMixToEngine()
    }

    fun setSoundVolume(soundId: SoundId, volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _uiState.update { state ->
            val updated = state.activeLayers.toMutableMap()
            if (clamped <= 0.01f) {
                updated.remove(soundId)
            } else {
                updated[soundId] = clamped
            }
            state.copy(
                activeLayers = updated,
                isPlaying = if (updated.isEmpty()) false else state.isPlaying,
                activePresetTitle = null
            )
        }
        pushMixToEngine()
    }

    fun setMasterVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _uiState.update { it.copy(masterVolume = clamped) }
        pushMixToEngine()
        viewModelScope.launch { repository.setMasterVolume(clamped) }
    }

    fun togglePlayPause() {
        _uiState.update { state ->
            if (state.activeLayers.isEmpty()) {
                // Start a serene default combination if user taps play directly
                val defaultMix = SoundCatalog.quickPresets.first()
                state.copy(
                    activeLayers = defaultMix.layers,
                    isPlaying = true,
                    activePresetTitle = defaultMix.title
                )
            } else {
                state.copy(isPlaying = !state.isPlaying)
            }
        }
        pushMixToEngine()
    }

    fun clearAllSounds() {
        cancelTimer()
        _uiState.update {
            it.copy(
                activeLayers = emptyMap(),
                isPlaying = false,
                activePresetTitle = null
            )
        }
        pushMixToEngine()
    }

    fun applyPreset(preset: SoundPreset) {
        _uiState.update {
            it.copy(
                activeLayers = preset.layers,
                isPlaying = true,
                activePresetTitle = preset.title
            )
        }
        pushMixToEngine()
    }

    fun applySavedMix(mix: SavedMix) {
        _uiState.update {
            it.copy(
                activeLayers = mix.layers,
                isPlaying = true,
                activePresetTitle = mix.name
            )
        }
        pushMixToEngine()
    }

    fun saveCurrentMix(rawName: String) {
        val trimmed = rawName.trim()
        val layers = _uiState.value.activeLayers
        if (trimmed.isEmpty() || layers.isEmpty()) return

        val newMix = SavedMix(
            id = UUID.randomUUID().toString(),
            name = trimmed,
            layers = layers.toMap()
        )
        val updatedList = listOf(newMix) + _uiState.value.savedMixes
        _uiState.update { it.copy(savedMixes = updatedList, activePresetTitle = trimmed) }
        viewModelScope.launch { repository.saveMixes(updatedList) }
    }

    fun deleteSavedMix(mixId: String) {
        val updatedList = _uiState.value.savedMixes.filterNot { it.id == mixId }
        _uiState.update { it.copy(savedMixes = updatedList) }
        viewModelScope.launch { repository.saveMixes(updatedList) }
    }

    fun toggleFavorite(soundId: SoundId) {
        viewModelScope.launch { repository.toggleFavorite(soundId) }
    }

    fun setFadeOutEnabled(enabled: Boolean) {
        _uiState.update { it.copy(fadeOutEnabled = enabled) }
        viewModelScope.launch { repository.setFadeOutEnabled(enabled) }
    }

    fun startTimerMinutes(minutes: Int) {
        timerJob?.cancel()
        val total = minutes * 60
        _uiState.update { state ->
            val ensurePlaying = if (state.activeLayers.isEmpty()) {
                val defaultMix = SoundCatalog.quickPresets.first()
                state.copy(
                    activeLayers = defaultMix.layers,
                    isPlaying = true,
                    activePresetTitle = defaultMix.title,
                    timerTotalSeconds = total,
                    timerRemainingSeconds = total
                )
            } else {
                state.copy(
                    isPlaying = true,
                    timerTotalSeconds = total,
                    timerRemainingSeconds = total
                )
            }
            ensurePlaying
        }
        pushMixToEngine(timerFade = 1.0f)

        timerJob = viewModelScope.launch {
            while (_uiState.value.timerRemainingSeconds > 0) {
                delay(1000L)
                val nextRemaining = (_uiState.value.timerRemainingSeconds - 1).coerceAtLeast(0)
                _uiState.update { it.copy(timerRemainingSeconds = nextRemaining) }

                val fade = if (_uiState.value.fadeOutEnabled && nextRemaining in 1..20) {
                    nextRemaining / 20f
                } else {
                    1.0f
                }
                audioEngine.setTimerFade(fade)

                if (nextRemaining == 0) {
                    _uiState.update {
                        it.copy(
                            isPlaying = false,
                            timerTotalSeconds = 0,
                            timerRemainingSeconds = 0
                        )
                    }
                    pushMixToEngine(timerFade = 1.0f)
                }
            }
        }
    }

    fun cancelTimer() {
        timerJob?.cancel()
        timerJob = null
        _uiState.update {
            it.copy(timerTotalSeconds = 0, timerRemainingSeconds = 0)
        }
        audioEngine.setTimerFade(1.0f)
    }

    private fun pushMixToEngine(timerFade: Float? = null) {
        val state = _uiState.value
        val fade = timerFade ?: if (state.fadeOutEnabled && state.timerRemainingSeconds in 1..20) {
            state.timerRemainingSeconds / 20f
        } else {
            1.0f
        }
        audioEngine.updateMix(
            layers = state.activeLayers,
            master = state.masterVolume,
            shouldPlay = state.isPlaying,
            timerFade = fade
        )
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        audioEngine.release()
    }
}
