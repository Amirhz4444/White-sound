package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.data.MeditationFilter
import com.example.data.MeditationTracksCatalog
import com.example.data.NatureTrack
import com.example.ui.MainUiState
import com.example.ui.components.toPersianDigits

@Composable
fun MeditationScreen(
    uiState: MainUiState,
    bottomPadding: Dp,
    onSelectFilter: (MeditationFilter) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleTrack: (NatureTrack) -> Unit,
    onSeekTrack: (Int) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onDownloadTrack: (NatureTrack) -> Unit,
    onCancelDownload: (NatureTrack) -> Unit,
    onDeleteTrack: (NatureTrack) -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeTrack = uiState.activeNatureTrackId?.let { MeditationTracksCatalog.byId[it] }
    val filteredTracks = MeditationTracksCatalog.filterTracks(
        filter = uiState.selectedMeditationFilter,
        query = uiState.meditationSearchQuery
    )
    val offlineCount = MeditationTracksCatalog.tracks.count { uiState.downloadedNatureIds.contains(it.id) }

    LazyColumn(
        contentPadding = PaddingValues(top = 12.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // Screen Header
        item(key = "meditation_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp)
            ) {
                Text(
                    text = stringResource(R.string.meditation_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.meditation_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Atmospheric Hero Card
        item(key = "meditation_hero") {
            Surface(
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
                    .padding(horizontal = 16.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_day_forest_meadow_1798555498473),
                        contentDescription = stringResource(R.string.meditation_title),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xD8091216), Color(0x72091216), Color(0x1A091216))
                                )
                            )
                    )
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0x660B1014),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = if (offlineCount > 0) Icons.Rounded.CloudDone else Icons.Rounded.SelfImprovement,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${MeditationTracksCatalog.tracks.size.toPersianDigits()} قطعه مدیتیشن • ${offlineCount.toPersianDigits()} دانلود شده",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFEAF6F6)
                                )
                            }
                        }
                        Text(
                            text = activeTrack?.title ?: "جریان آب، امواج دریا و سکوت ذهن",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFF3F7FA),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Error Banner
        item(key = "meditation_error") {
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

        // Active Player Card (when one of the Meditation tracks is loaded)
        if (activeTrack != null) {
            item(key = "active_meditation_player") {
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

        // Search input
        item(key = "meditation_search") {
            OutlinedTextField(
                value = uiState.meditationSearchQuery,
                onValueChange = onSearchChange,
                singleLine = true,
                placeholder = {
                    Text(
                        text = stringResource(R.string.meditation_search_hint),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (uiState.meditationSearchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.delete),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("meditation_search_input")
            )
        }

        // Filter Chips
        item(key = "meditation_filters") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                MeditationFilter.entries.forEach { filter ->
                    val selected = uiState.selectedMeditationFilter == filter
                    val bgColor by animateColorAsState(
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                        label = "med_filter_bg"
                    )
                    val fgColor by animateColorAsState(
                        if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        label = "med_filter_fg"
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = bgColor,
                        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectFilter(filter) }
                            .testTag("meditation_filter_${filter.name.lowercase()}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = stringResource(filter.labelRes),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = fgColor
                            )
                        }
                    }
                }
            }
        }

        // Track list
        items(filteredTracks, key = { it.id }) { track ->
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
