package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.data.NatureTrack
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * Handles streaming and local offline MP3 playback via Android MediaPlayer,
 * plus on-demand HTTP downloading into internal app storage (filesDir/nature_tracks).
 */
class NatureTrackPlayer(context: Context) {

    private val storageDir = File(context.filesDir, "nature_tracks").apply { mkdirs() }
    private var mediaPlayer: MediaPlayer? = null
    private var currentTrackId: String? = null
    private var isPrepared = false
    private var currentVolume = 0.8f

    interface Callbacks {
        fun onBuffering(isBuffering: Boolean)
        fun onPrepared(durationMs: Int)
        fun onPlayingChanged(isPlaying: Boolean)
        fun onError()
    }

    fun localFile(track: NatureTrack): File = File(storageDir, track.fileName)

    fun isDownloaded(track: NatureTrack): Boolean {
        val f = localFile(track)
        return f.exists() && f.length() > 100_000L
    }

    fun getDownloadedIds(tracks: List<NatureTrack>): Set<String> =
        tracks.filter { isDownloaded(it) }.map { it.id }.toSet()

    fun deleteTrack(track: NatureTrack): Boolean {
        if (currentTrackId == track.id) stop()
        val f = localFile(track)
        val tmp = File(storageDir, "${track.fileName}.part")
        if (tmp.exists()) tmp.delete()
        return if (f.exists()) f.delete() else true
    }

    suspend fun downloadTrack(
        track: NatureTrack,
        onProgress: (Float) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val targetFile = localFile(track)
        val tempFile = File(storageDir, "${track.fileName}.part")
        var conn: HttpURLConnection? = null
        try {
            val url = URL(track.streamUrl)
            conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 20_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "Mozilla/5.0")
            }
            conn.connect()
            if (conn.responseCode !in 200..299) {
                return@withContext Result.failure(IllegalStateException("HTTP ${conn.responseCode}"))
            }

            val totalBytes = conn.contentLengthLong.takeIf { it > 0 }
                ?: (track.sizeMb * 1024 * 1024).toLong()
            var downloaded = 0L
            var lastReported = -1f

            conn.inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        val progress = (downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 0.99f)
                        if (progress - lastReported >= 0.01f) {
                            lastReported = progress
                            onProgress(progress)
                        }
                    }
                    output.flush()
                }
            }

            if (targetFile.exists()) targetFile.delete()
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }
            onProgress(1f)
            Result.success(targetFile)
        } catch (e: CancellationException) {
            if (tempFile.exists()) tempFile.delete()
            throw e
        } catch (e: Exception) {
            if (tempFile.exists()) tempFile.delete()
            Result.failure(e)
        } finally {
            conn?.disconnect()
        }
    }

    fun playOrToggle(track: NatureTrack, volume: Float, callbacks: Callbacks) {
        currentVolume = volume.coerceIn(0f, 1f)
        val mp = mediaPlayer
        if (currentTrackId == track.id && mp != null && isPrepared) {
            if (mp.isPlaying) {
                mp.pause()
                callbacks.onPlayingChanged(false)
            } else {
                mp.setVolume(currentVolume, currentVolume)
                mp.start()
                callbacks.onPlayingChanged(true)
            }
            return
        }

        stop()
        currentTrackId = track.id
        isPrepared = false
        callbacks.onBuffering(true)

        val player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            isLooping = true
            setVolume(currentVolume, currentVolume)
            setOnPreparedListener { prepared ->
                isPrepared = true
                callbacks.onBuffering(false)
                callbacks.onPrepared(prepared.duration.coerceAtLeast(0))
                prepared.setVolume(currentVolume, currentVolume)
                prepared.start()
                callbacks.onPlayingChanged(true)
            }
            setOnErrorListener { _, _, _ ->
                callbacks.onBuffering(false)
                callbacks.onPlayingChanged(false)
                callbacks.onError()
                true
            }
            setOnInfoListener { _, what, _ ->
                when (what) {
                    MediaPlayer.MEDIA_INFO_BUFFERING_START -> callbacks.onBuffering(true)
                    MediaPlayer.MEDIA_INFO_BUFFERING_END -> callbacks.onBuffering(false)
                }
                false
            }
        }

        mediaPlayer = player
        try {
            val file = localFile(track)
            if (isDownloaded(track)) {
                player.setDataSource(file.absolutePath)
            } else {
                player.setDataSource(track.streamUrl)
            }
            player.prepareAsync()
        } catch (_: Exception) {
            callbacks.onBuffering(false)
            callbacks.onPlayingChanged(false)
            callbacks.onError()
            stop()
        }
    }

    fun pause() {
        mediaPlayer?.let {
            if (isPrepared && it.isPlaying) it.pause()
        }
    }

    fun resume() {
        mediaPlayer?.let {
            if (isPrepared && !it.isPlaying) {
                it.setVolume(currentVolume, currentVolume)
                it.start()
            }
        }
    }

    fun setVolume(volume: Float) {
        currentVolume = volume.coerceIn(0f, 1f)
        try {
            mediaPlayer?.setVolume(currentVolume, currentVolume)
        } catch (_: Exception) {
            // Safe guard during release
        }
    }

    fun seekTo(positionMs: Int) {
        try {
            if (isPrepared) mediaPlayer?.seekTo(positionMs.coerceAtLeast(0))
        } catch (_: Exception) {
            // Safe guard
        }
    }

    fun currentPositionMs(): Int = try {
        if (isPrepared) mediaPlayer?.currentPosition ?: 0 else 0
    } catch (_: Exception) {
        0
    }

    fun durationMs(): Int = try {
        if (isPrepared) mediaPlayer?.duration ?: 0 else 0
    } catch (_: Exception) {
        0
    }

    fun stop() {
        try {
            mediaPlayer?.let {
                it.setOnPreparedListener(null)
                it.setOnErrorListener(null)
                it.setOnInfoListener(null)
                it.stop()
                it.reset()
                it.release()
            }
        } catch (_: Exception) {
            // Safe teardown
        }
        mediaPlayer = null
        currentTrackId = null
        isPrepared = false
    }

    fun release() {
        stop()
    }
}
