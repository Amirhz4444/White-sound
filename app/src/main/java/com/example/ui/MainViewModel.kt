package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AmbientAudioEngine
import com.example.audio.NatureTrackPlayer
import com.example.data.MeditationFilter
import com.example.data.MeditationTracksCatalog
import com.example.data.NatureTrack
import com.example.data.NatureTracksCatalog
import com.example.data.PreferencesRepository
import com.example.data.SavedMix
import com.example.data.SoundCatalog
import com.example.data.SoundCategory
import com.example.data.SoundId
import com.example.data.SoundPreset
import com.example.data.YogaMood
import com.example.data.YogaMusicCatalog
import com.example.data.YogaTrackProfile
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
    val selectedYogaMood: YogaMood = YogaMood.ALL,
    val yogaSearchQuery: String = "",
    val selectedYogaTrackId: String = YogaMusicCatalog.defaultTrackId,
    val activeLayers: Map<SoundId, Float> = emptyMap(),
    val isPlaying: Boolean = false,
    val masterVolume: Float = 0.80f,
    val favoriteIds: Set<SoundId> = emptySet(),
    val savedMixes: List<SavedMix> = emptyList(),
    val fadeOutEnabled: Boolean = true,
    val timerTotalSeconds: Int = 0,
    val timerRemainingSeconds: Int = 0,
    val elapsedFreshSeconds: Int = 0,
    val activePresetTitle: String? = null,
    // Nature Serenity external MP3 tracks (stream + offline cache)
    val activeNatureTrackId: String? = null,
    val isNaturePlaying: Boolean = false,
    val isNatureBuffering: Boolean = false,
    val naturePositionMs: Int = 0,
    val natureDurationMs: Int = 0,
    val natureVolume: Float = 0.85f,
    val downloadedNatureIds: Set<String> = emptySet(),
    val natureDownloadProgress: Map<String, Float> = emptyMap(),
    val natureErrorMessage: String? = null,
    // Meditation section filter and search
    val selectedMeditationFilter: MeditationFilter = MeditationFilter.ALL,
    val meditationSearchQuery: String = ""
) {
    val isTimerActive: Boolean get() = timerRemainingSeconds > 0
    val hasActiveSounds: Boolean get() = activeLayers.isNotEmpty()
    val filteredSounds
        get() = if (selectedCategory == SoundCategory.ALL) {
            SoundCatalog.allSounds
        } else {
            SoundCatalog.allSounds.filter { it.category == selectedCategory }
        }
    val filteredYogaTracks
        get() = YogaMusicCatalog.allTracks.filter { track ->
            val moodMatch = selectedYogaMood == YogaMood.ALL || track.mood == selectedYogaMood
            val queryMatch = yogaSearchQuery.isBlank() ||
                track.title.contains(yogaSearchQuery.trim(), ignoreCase = true) ||
                track.subtitle.contains(yogaSearchQuery.trim(), ignoreCase = true)
            moodMatch && queryMatch
        }
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val audioEngine = AmbientAudioEngine(application.applicationContext)
    private val naturePlayer = NatureTrackPlayer(application.applicationContext)
    private val repository = PreferencesRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(
        MainUiState(
            downloadedNatureIds = naturePlayer.getDownloadedIds(
                NatureTracksCatalog.tracks + MeditationTracksCatalog.tracks
            )
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var elapsedJob: Job? = null
    private var natureProgressJob: Job? = null
    private val downloadJobs = mutableMapOf<String, Job>()

    init {
        viewModelScope.launch {
            repository.preferencesFlow.collect { prefs ->
                _uiState.update { state ->
                    state.copy(
                        masterVolume = prefs.masterVolume,
                        fadeOutEnabled = prefs.fadeOutEnabled,
                        favoriteIds = prefs.favoriteIds,
                        selectedYogaTrackId = prefs.selectedYogaTrackId,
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

    fun selectYogaMood(mood: YogaMood) {
        _uiState.update { it.copy(selectedYogaMood = mood) }
    }

    fun updateYogaSearchQuery(query: String) {
        _uiState.update { it.copy(yogaSearchQuery = query) }
    }

    fun selectYogaTrack(track: YogaTrackProfile) {
        _uiState.update { state ->
            val alreadyThis = state.selectedYogaTrackId == track.id && state.activeLayers.containsKey(SoundId.YOGA_MUSIC)
            val updatedLayers = state.activeLayers.toMutableMap()
            val shouldPlay = if (alreadyThis) {
                !state.isPlaying
            } else {
                updatedLayers[SoundId.YOGA_MUSIC] = updatedLayers[SoundId.YOGA_MUSIC]
                    ?: (SoundCatalog.byId[SoundId.YOGA_MUSIC]?.defaultVolume ?: 0.64f)
                true
            }
            state.copy(
                selectedYogaTrackId = track.id,
                activeLayers = updatedLayers,
                isPlaying = shouldPlay,
                activePresetTitle = track.title
            )
        }
        syncElapsedTimer()
        pushMixToEngine()
        viewModelScope.launch { repository.setSelectedYogaTrack(track.id) }
    }

    fun selectRandomYogaTrack() {
        val pool = _uiState.value.filteredYogaTracks.ifEmpty { YogaMusicCatalog.allTracks }
        val chosen = pool.random()
        selectYogaTrack(chosen)
    }

    fun toggleSound(soundId: SoundId) {
        val defaultVol = SoundCatalog.byId[soundId]?.defaultVolume ?: 0.65f
        _uiState.update { state ->
            val updated = state.activeLayers.toMutableMap()
            val turningOn = !updated.containsKey(soundId)
            if (turningOn) updated[soundId] = defaultVol else updated.remove(soundId)
            val nowPlaying = if (updated.isEmpty()) false else if (turningOn) true else state.isPlaying
            state.copy(
                activeLayers = updated,
                isPlaying = nowPlaying,
                activePresetTitle = null
            )
        }
        syncElapsedTimer()
        pushMixToEngine()
    }

    fun setSoundVolume(soundId: SoundId, volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _uiState.update { state ->
            val updated = state.activeLayers.toMutableMap()
            if (clamped <= 0.01f) updated.remove(soundId) else updated[soundId] = clamped
            state.copy(
                activeLayers = updated,
                isPlaying = if (updated.isEmpty()) false else state.isPlaying,
                activePresetTitle = null
            )
        }
        syncElapsedTimer()
        pushMixToEngine()
    }

    fun setMasterVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _uiState.update { it.copy(masterVolume = clamped) }
        pushMixToEngine()
        updateNatureEffectiveVolume()
        viewModelScope.launch { repository.setMasterVolume(clamped) }
    }

    // === Nature Serenity (Stream + Offline Download) ===
    fun toggleNatureTrack(track: NatureTrack) {
        _uiState.update { it.copy(natureErrorMessage = null) }
        val effectiveVol = effectiveNatureVolume()
        naturePlayer.playOrToggle(
            track = track,
            volume = effectiveVol,
            callbacks = object : NatureTrackPlayer.Callbacks {
                override fun onBuffering(isBuffering: Boolean) {
                    _uiState.update { it.copy(isNatureBuffering = isBuffering) }
                }

                override fun onPrepared(durationMs: Int) {
                    _uiState.update {
                        it.copy(
                            activeNatureTrackId = track.id,
                            natureDurationMs = durationMs,
                            naturePositionMs = 0
                        )
                    }
                    startNaturePositionPolling()
                }

                override fun onPlayingChanged(isPlaying: Boolean) {
                    _uiState.update {
                        it.copy(
                            activeNatureTrackId = track.id,
                            isNaturePlaying = isPlaying
                        )
                    }
                    if (isPlaying) startNaturePositionPolling() else stopNaturePositionPolling()
                }

                override fun onError() {
                    _uiState.update {
                        it.copy(
                            isNatureBuffering = false,
                            isNaturePlaying = false,
                            natureErrorMessage = "خطا در اتصال یا پخش. اینترنت خود را بررسی کنید یا دوباره تلاش کنید."
                        )
                    }
                    stopNaturePositionPolling()
                }
            }
        )
        _uiState.update { it.copy(activeNatureTrackId = track.id) }
    }

    fun seekNatureTrack(positionMs: Int) {
        naturePlayer.seekTo(positionMs)
        _uiState.update { it.copy(naturePositionMs = positionMs) }
    }

    fun setNatureVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _uiState.update { it.copy(natureVolume = clamped) }
        updateNatureEffectiveVolume()
    }

    fun downloadNatureTrack(track: NatureTrack) {
        if (downloadJobs.containsKey(track.id)) return
        _uiState.update {
            it.copy(
                natureErrorMessage = null,
                natureDownloadProgress = it.natureDownloadProgress + (track.id to 0.01f)
            )
        }
        val job = viewModelScope.launch {
            val result = naturePlayer.downloadTrack(track) { progress ->
                _uiState.update { state ->
                    state.copy(natureDownloadProgress = state.natureDownloadProgress + (track.id to progress))
                }
            }
            downloadJobs.remove(track.id)
            _uiState.update { state ->
                val remaining = state.natureDownloadProgress - track.id
                if (result.isSuccess) {
                    state.copy(
                        natureDownloadProgress = remaining,
                        downloadedNatureIds = state.downloadedNatureIds + track.id
                    )
                } else {
                    state.copy(
                        natureDownloadProgress = remaining,
                        natureErrorMessage = "دانلود ناموفق بود. اتصال اینترنت را بررسی کنید."
                    )
                }
            }
        }
        downloadJobs[track.id] = job
    }

    fun cancelNatureDownload(track: NatureTrack) {
        downloadJobs.remove(track.id)?.cancel()
        _uiState.update { it.copy(natureDownloadProgress = it.natureDownloadProgress - track.id) }
    }

    fun deleteNatureTrackFile(track: NatureTrack) {
        cancelNatureDownload(track)
        naturePlayer.deleteTrack(track)
        _uiState.update { state ->
            val wasActive = state.activeNatureTrackId == track.id
            state.copy(
                downloadedNatureIds = state.downloadedNatureIds - track.id,
                activeNatureTrackId = if (wasActive) null else state.activeNatureTrackId,
                isNaturePlaying = if (wasActive) false else state.isNaturePlaying,
                naturePositionMs = if (wasActive) 0 else state.naturePositionMs,
                natureDurationMs = if (wasActive) 0 else state.natureDurationMs
            )
        }
        if (naturePlayer.durationMs() == 0) stopNaturePositionPolling()
    }

    fun dismissNatureError() {
        _uiState.update { it.copy(natureErrorMessage = null) }
    }

    fun selectMeditationFilter(filter: MeditationFilter) {
        _uiState.update { it.copy(selectedMeditationFilter = filter) }
    }

    fun updateMeditationSearchQuery(query: String) {
        _uiState.update { it.copy(meditationSearchQuery = query) }
    }

    private fun startNaturePositionPolling() {
        if (natureProgressJob?.isActive == true) return
        natureProgressJob = viewModelScope.launch {
            while (_uiState.value.isNaturePlaying || _uiState.value.isNatureBuffering) {
                val pos = naturePlayer.currentPositionMs()
                val dur = naturePlayer.durationMs()
                _uiState.update {
                    it.copy(
                        naturePositionMs = pos,
                        natureDurationMs = if (dur > 0) dur else it.natureDurationMs
                    )
                }
                delay(500L)
            }
        }
    }

    private fun stopNaturePositionPolling() {
        natureProgressJob?.cancel()
        natureProgressJob = null
    }

    private fun effectiveNatureVolume(timerFade: Float? = null): Float {
        val state = _uiState.value
        val fade = timerFade ?: if (state.fadeOutEnabled && state.timerRemainingSeconds in 1..20) {
            state.timerRemainingSeconds / 20f
        } else 1.0f
        return (state.natureVolume * state.masterVolume * fade).coerceIn(0f, 1f)
    }

    private fun updateNatureEffectiveVolume(timerFade: Float? = null) {
        naturePlayer.setVolume(effectiveNatureVolume(timerFade))
    }

    fun togglePlayPause() {
        _uiState.update { state ->
            if (state.activeLayers.isEmpty()) {
                val defaultMix = SoundCatalog.quickPresets.first()
                state.copy(
                    activeLayers = defaultMix.layers,
                    selectedYogaTrackId = defaultMix.yogaTrackId ?: state.selectedYogaTrackId,
                    isPlaying = true,
                    activePresetTitle = defaultMix.title
                )
            } else {
                state.copy(isPlaying = !state.isPlaying)
            }
        }
        syncElapsedTimer()
        pushMixToEngine()
    }

    fun clearAllSounds() {
        cancelTimer()
        _uiState.update {
            it.copy(
                activeLayers = emptyMap(),
                isPlaying = false,
                elapsedFreshSeconds = 0,
                activePresetTitle = null
            )
        }
        syncElapsedTimer()
        pushMixToEngine()
    }

    fun applyPreset(preset: SoundPreset) {
        _uiState.update { state ->
            state.copy(
                activeLayers = preset.layers,
                selectedYogaTrackId = preset.yogaTrackId ?: state.selectedYogaTrackId,
                isPlaying = true,
                activePresetTitle = preset.title
            )
        }
        preset.yogaTrackId?.let { id ->
            viewModelScope.launch { repository.setSelectedYogaTrack(id) }
        }
        syncElapsedTimer()
        pushMixToEngine()
    }

    fun applySavedMix(mix: SavedMix) {
        _uiState.update { state ->
            state.copy(
                activeLayers = mix.layers,
                selectedYogaTrackId = mix.yogaTrackId ?: state.selectedYogaTrackId,
                isPlaying = true,
                activePresetTitle = mix.name
            )
        }
        syncElapsedTimer()
        pushMixToEngine()
    }

    fun saveCurrentMix(rawName: String) {
        val trimmed = rawName.trim()
        val state = _uiState.value
        if (trimmed.isEmpty() || state.activeLayers.isEmpty()) return

        val newMix = SavedMix(
            id = UUID.randomUUID().toString(),
            name = trimmed,
            layers = state.activeLayers.toMap(),
            yogaTrackId = if (state.activeLayers.containsKey(SoundId.YOGA_MUSIC)) state.selectedYogaTrackId else null
        )
        val updatedList = listOf(newMix) + state.savedMixes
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
            if (state.activeLayers.isEmpty()) {
                val defaultMix = SoundCatalog.quickPresets.first()
                state.copy(
                    activeLayers = defaultMix.layers,
                    selectedYogaTrackId = defaultMix.yogaTrackId ?: state.selectedYogaTrackId,
                    isPlaying = true,
                    activePresetTitle = defaultMix.title,
                    timerTotalSeconds = total,
                    timerRemainingSeconds = total
                )
            } else {
                state.copy(isPlaying = true, timerTotalSeconds = total, timerRemainingSeconds = total)
            }
        }
        syncElapsedTimer()
        pushMixToEngine(timerFade = 1.0f)

        timerJob = viewModelScope.launch {
            while (_uiState.value.timerRemainingSeconds > 0) {
                delay(1000L)
                val nextRemaining = (_uiState.value.timerRemainingSeconds - 1).coerceAtLeast(0)
                _uiState.update { it.copy(timerRemainingSeconds = nextRemaining) }

                val fade = if (_uiState.value.fadeOutEnabled && nextRemaining in 1..20) nextRemaining / 20f else 1.0f
                audioEngine.setTimerFade(fade)
                updateNatureEffectiveVolume(fade)

                if (nextRemaining == 0) {
                    naturePlayer.pause()
                    stopNaturePositionPolling()
                    _uiState.update {
                        it.copy(
                            isPlaying = false,
                            isNaturePlaying = false,
                            timerTotalSeconds = 0,
                            timerRemainingSeconds = 0
                        )
                    }
                    syncElapsedTimer()
                    pushMixToEngine(timerFade = 1.0f)
                    updateNatureEffectiveVolume(1.0f)
                }
            }
        }
    }

    fun cancelTimer() {
        timerJob?.cancel()
        timerJob = null
        _uiState.update { it.copy(timerTotalSeconds = 0, timerRemainingSeconds = 0) }
        audioEngine.setTimerFade(1.0f)
    }

    private fun syncElapsedTimer() {
        val shouldTick = _uiState.value.isPlaying && _uiState.value.activeLayers.isNotEmpty()
        if (shouldTick && elapsedJob == null) {
            elapsedJob = viewModelScope.launch {
                while (_uiState.value.isPlaying && _uiState.value.activeLayers.isNotEmpty()) {
                    delay(1000L)
                    _uiState.update { it.copy(elapsedFreshSeconds = it.elapsedFreshSeconds + 1) }
                }
                elapsedJob = null
            }
        } else if (!shouldTick) {
            elapsedJob?.cancel()
            elapsedJob = null
        }
    }

    private fun pushMixToEngine(timerFade: Float? = null) {
        val state = _uiState.value
        val fade = timerFade ?: if (state.fadeOutEnabled && state.timerRemainingSeconds in 1..20) {
            state.timerRemainingSeconds / 20f
        } else 1.0f
        audioEngine.updateMix(
            layers = state.activeLayers,
            selectedYogaTrackId = state.selectedYogaTrackId,
            master = state.masterVolume,
            shouldPlay = state.isPlaying,
            timerFade = fade
        )
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        elapsedJob?.cancel()
        natureProgressJob?.cancel()
        downloadJobs.values.forEach { it.cancel() }
        audioEngine.release()
        naturePlayer.release()
    }
}
