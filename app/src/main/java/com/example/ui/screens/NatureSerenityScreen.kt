package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.NatureTrack
import com.example.data.NatureTracksCatalog
import com.example.ui.MainUiState
import com.example.ui.components.toPersianDigits
import kotlin.math.roundToInt

@Composable
fun NatureSerenityScreen(
    uiState: MainUiState,
    bottomPadding: Dp,
    onToggleTrack: (NatureTrack) -> Unit,
    onSeekTrack: (Int) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onDownloadTrack: (NatureTrack) -> Unit,
    onCancelDownload: (NatureTrack) -> Unit,
    onDeleteTrack: (NatureTrack) -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeTrack = uiState.activeNatureTrackId?.let { NatureTracksCatalog.byId[it] }

    LazyColumn(
        contentPadding = PaddingValues(top = 12.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // Screen Header
        item(key = "nature_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp)
            ) {
                Text(
                    text = stringResource(R.string.nature_serenity_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.nature_serenity_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Atmospheric Hero Card
        item(key = "nature_hero") {
            Surface(
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .padding(horizontal = 16.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_day_forest_meadow_1798555498473),
                        contentDescription = stringResource(R.string.nature_serenity_title),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xDA0B1216), Color(0x780B1216), Color(0x1E0B1216))
                                )
                            )
                    )
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp)
                    ) {
                        val offlineCount = uiState.downloadedNatureIds.size
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0x660B1014),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = if (offlineCount > 0) Icons.Rounded.CloudDone else Icons.Rounded.CloudQueue,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${NatureTracksCatalog.tracks.size.toPersianDigits()} قطعه طولانی • ${offlineCount.toPersianDigits()} دانلود شده",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFEAF6EE)
                                )
                            }
                        }
                        Text(
                            text = activeTrack?.title ?: "گوش دادن آنلاین یا دانلود روی دستگاه",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFF3F7FA),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Error Banner if streaming/download fails
        item(key = "nature_error") {
            AnimatedVisibility(visible = uiState.natureErrorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = uiState.natureErrorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onDismissError) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.delete),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Active Seek + Volume Card when a track is loaded
        if (activeTrack != null) {
            item(key = "active_nature_player") {
                ActiveNaturePlayerCard(
                    track = activeTrack,
                    isPlaying = uiState.isNaturePlaying,
                    isBuffering = uiState.isNatureBuffering,
                    positionMs = uiState.naturePositionMs,
                    durationMs = uiState.natureDurationMs,
                    volume = uiState.natureVolume,
                    isOffline = uiState.downloadedNatureIds.contains(activeTrack.id),
                    onTogglePlay = { onToggleTrack(activeTrack) },
                    onSeek = onSeekTrack,
                    onVolumeChange = onVolumeChange,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Track Cards List
        items(NatureTracksCatalog.tracks, key = { it.id }) { track ->
            val isActive = uiState.activeNatureTrackId == track.id
            val isPlaying = isActive && uiState.isNaturePlaying
            val isBuffering = isActive && uiState.isNatureBuffering
            val isDownloaded = uiState.downloadedNatureIds.contains(track.id)
            val downloadProgress = uiState.natureDownloadProgress[track.id]

            NatureTrackCard(
                track = track,
                isActive = isActive,
                isPlaying = isPlaying,
                isBuffering = isBuffering,
                isDownloaded = isDownloaded,
                downloadProgress = downloadProgress,
                onTogglePlay = { onToggleTrack(track) },
                onDownload = { onDownloadTrack(track) },
                onCancelDownload = { onCancelDownload(track) },
                onDelete = { onDeleteTrack(track) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
internal fun ActiveNaturePlayerCard(
    track: NatureTrack,
    isPlaying: Boolean,
    isBuffering: Boolean,
    positionMs: Int,
    durationMs: Int,
    volume: Float,
    isOffline: Boolean,
    onTogglePlay: () -> Unit,
    onSeek: (Int) -> Unit,
    onVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, track.accent.copy(alpha = 0.55f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when {
                            isBuffering -> stringResource(R.string.nature_status_buffering)
                            isOffline -> stringResource(R.string.nature_status_offline)
                            else -> stringResource(R.string.nature_status_online)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = track.accent
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(track.accent)
                        .clickable(onClick = onTogglePlay)
                        .testTag("nature_now_play_pause")
                ) {
                    if (isBuffering) {
                        CircularProgressIndicator(
                            color = Color(0xFF0B1014),
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(R.string.cd_play_pause),
                            tint = Color(0xFF0B1014),
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            if (durationMs > 0) {
                Slider(
                    value = positionMs.toFloat().coerceIn(0f, durationMs.toFloat()),
                    onValueChange = { onSeek(it.roundToInt()) },
                    valueRange = 0f..durationMs.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = track.accent,
                        activeTrackColor = track.accent,
                        inactiveTrackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("nature_seek_slider")
                )
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = formatMsPersian(positionMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatMsPersian(durationMs),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = track.accent,
                    modifier = Modifier.size(18.dp)
                )
                Slider(
                    value = volume,
                    onValueChange = onVolumeChange,
                    valueRange = 0.05f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = track.accent,
                        activeTrackColor = track.accent,
                        inactiveTrackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nature_volume_slider")
                )
                Text(
                    text = "${(volume * 100).roundToInt().toPersianDigits()}٪",
                    style = MaterialTheme.typography.labelSmall,
                    color = track.accent
                )
            }
        }
    }
}

@Composable
internal fun NatureTrackCard(
    track: NatureTrack,
    isActive: Boolean,
    isPlaying: Boolean,
    isBuffering: Boolean,
    isDownloaded: Boolean,
    downloadProgress: Float?,
    onTogglePlay: () -> Unit,
    onDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        if (isActive) track.accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainer,
        label = "nature_card_bg"
    )
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = bgColor,
        border = BorderStroke(
            width = if (isActive) 1.5.dp else 1.dp,
            color = if (isActive) track.accent else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onTogglePlay)
            .testTag("nature_track_${track.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Thumbnail with play overlay
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    Image(
                        painter = painterResource(id = track.coverRes),
                        contentDescription = track.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0x660B1014))
                    )
                    if (isBuffering) {
                        CircularProgressIndicator(
                            color = track.accent,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(if (isPlaying) track.accent else Color(0xCC0B1014))
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = stringResource(R.string.cd_play_pause),
                                tint = if (isPlaying) Color(0xFF0B1014) else track.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = track.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${track.durationLabel} • ${formatMbPersian(track.sizeMb)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = track.accent
                        )
                        if (isDownloaded) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = stringResource(R.string.nature_status_offline),
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                // Action button: Cancel download / Delete offline file / Download offline
                when {
                    downloadProgress != null -> {
                        IconButton(
                            onClick = onCancelDownload,
                            modifier = Modifier.testTag("cancel_dl_${track.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.nature_cancel_download),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    isDownloaded -> {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_dl_${track.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.nature_delete_file),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    else -> {
                        IconButton(
                            onClick = onDownload,
                            modifier = Modifier.testTag("download_${track.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = stringResource(R.string.nature_download),
                                tint = track.accent
                            )
                        }
                    }
                }
            }

            if (downloadProgress != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    LinearProgressIndicator(
                        progress = { downloadProgress.coerceIn(0f, 1f) },
                        color = track.accent,
                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                    Text(
                        text = "${(downloadProgress * 100).roundToInt().toPersianDigits()}٪",
                        style = MaterialTheme.typography.labelSmall,
                        color = track.accent
                    )
                }
            }
        }
    }
}

internal fun formatMbPersian(mb: Double): String {
    val digits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    val raw = if (mb >= 100.0) {
        mb.roundToInt().toString()
    } else if (mb >= 10.0) {
        "%.1f".format(mb).removeSuffix(".0")
    } else {
        "%.1f".format(mb)
    }
    val persian = buildString {
        for (ch in raw) when {
            ch in '0'..'9' -> append(digits[ch - '0'])
            ch == '.' -> append('٫')
            else -> append(ch)
        }
    }
    return "$persian مگابایت"
}

private fun formatMsPersian(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    val digits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    val raw = if (h > 0) {
        "%d:%02d:%02d".format(h, m, s)
    } else {
        "%02d:%02d".format(m, s)
    }
    return buildString {
        for (ch in raw) if (ch in '0'..'9') append(digits[ch - '0']) else append(ch)
    }
}
