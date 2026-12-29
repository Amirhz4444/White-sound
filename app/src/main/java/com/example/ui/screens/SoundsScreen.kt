package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AmbientSound
import com.example.data.SoundCatalog
import com.example.data.SoundCategory
import com.example.data.SoundId
import com.example.data.SoundPreset
import com.example.data.YogaMood
import com.example.data.YogaMusicCatalog
import com.example.data.YogaTrackProfile
import com.example.ui.MainUiState
import com.example.ui.components.AmbientSoundIcon
import com.example.ui.components.MiniVisualizerBars
import com.example.ui.components.formatTimerPersian
import com.example.ui.components.toPersianDigits
import com.example.ui.components.yogaMusicExplorerItems

@Composable
fun SoundsScreen(
    uiState: MainUiState,
    bottomPadding: Dp,
    onSelectCategory: (SoundCategory) -> Unit,
    onSelectYogaMood: (YogaMood) -> Unit,
    onYogaSearchChange: (String) -> Unit,
    onSelectYogaTrack: (YogaTrackProfile) -> Unit,
    onRandomYogaTrack: () -> Unit,
    onToggleSound: (SoundId) -> Unit,
    onVolumeChange: (SoundId, Float) -> Unit,
    onToggleFavorite: (SoundId) -> Unit,
    onApplyPreset: (SoundPreset) -> Unit,
    onTogglePlayPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columnCount = when {
            maxWidth >= 840.dp -> 3
            else -> 2
        }
        val soundRows = uiState.filteredSounds.chunked(columnCount)

        LazyColumn(
            contentPadding = PaddingValues(top = 12.dp, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Header
            item(key = "header") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp)
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = stringResource(R.string.app_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            MiniVisualizerBars(
                                color = if (uiState.isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                isPlaying = uiState.isPlaying,
                                height = 14.dp
                            )
                            Text(
                                text = if (uiState.isPlaying && uiState.elapsedFreshSeconds > 0) {
                                    formatTimerPersian(uiState.elapsedFreshSeconds)
                                } else if (uiState.activeLayers.isEmpty()) "آماده"
                                else "${uiState.activeLayers.size.toPersianDigits()} فعال",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Atmospheric Hero Banner Card
            item(key = "hero") {
                HeroSanctuaryCard(
                    isPlaying = uiState.isPlaying,
                    activeCount = uiState.activeLayers.size,
                    activePresetTitle = uiState.activePresetTitle,
                    elapsedFreshSeconds = uiState.elapsedFreshSeconds,
                    onQuickPlay = onTogglePlayPause,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Quick Scenes Row
            item(key = "scenes_row") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.quick_scenes),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(SoundCatalog.quickPresets, key = { it.id }) { preset ->
                            QuickPresetChip(
                                preset = preset,
                                isSelected = uiState.activePresetTitle == preset.title && uiState.isPlaying,
                                onClick = { onApplyPreset(preset) }
                            )
                        }
                    }
                }
            }

            // Category Filter Strip
            item(key = "categories") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 2.dp)
                ) {
                    SoundCategory.entries.forEach { category ->
                        val selected = uiState.selectedCategory == category
                        val bgColor by animateColorAsState(
                            targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                            label = "cat_bg"
                        )
                        val textColor by animateColorAsState(
                            targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            label = "cat_fg"
                        )
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = bgColor,
                            border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelectCategory(category) }
                                .testTag("category_${category.name.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            ) {
                                Text(
                                    text = stringResource(category.labelRes),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = textColor
                                )
                            }
                        }
                    }
                }
            }

            // Sound Cards Grid
            items(
                items = soundRows,
                key = { row -> row.joinToString("_") { it.id.key } }
            ) { row ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    row.forEach { sound ->
                        val vol = uiState.activeLayers[sound.id]
                        val customSubtitle = when (sound.id) {
                            SoundId.YOGA_MUSIC -> YogaMusicCatalog.byId[uiState.selectedYogaTrackId]?.title ?: sound.subtitle
                            else -> sound.subtitle
                        }
                        SoundTileCard(
                            sound = sound,
                            subtitleText = customSubtitle,
                            volume = vol,
                            isPlaying = uiState.isPlaying,
                            isFavorite = uiState.favoriteIds.contains(sound.id),
                            onToggle = { onToggleSound(sound.id) },
                            onVolumeChange = { onVolumeChange(sound.id, it) },
                            onToggleFavorite = { onToggleFavorite(sound.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(columnCount - row.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            if (uiState.selectedCategory == SoundCategory.MUSIC) {
                yogaMusicExplorerItems(
                    uiState = uiState,
                    columnCount = columnCount,
                    onSelectMood = onSelectYogaMood,
                    onSearchChange = onYogaSearchChange,
                    onSelectTrack = onSelectYogaTrack,
                    onRandomTrack = onRandomYogaTrack
                )
            }

            // Guardian Owl rectangular footer credit
            item(key = "guardian_owl_footer") {
                GuardianOwlFooterBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun GuardianOwlFooterBox(modifier: Modifier = Modifier) {
    val accent = MaterialTheme.colorScheme.primary
    val context = LocalContext.current
    val instagramUrl = stringResource(R.string.guardian_owl_instagram_url)
    val openInstagram = {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(instagramUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.38f)),
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable { openInstagram() }
            .testTag("guardian_owl_footer")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF0F181E),
                            Color(0xFF14222A),
                            Color(0xFF0F181E)
                        )
                    )
                )
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Minimalist Guardian Owl crest mark
                Canvas(modifier = Modifier.size(26.dp)) {
                    val w = size.width
                    val h = size.height
                    val stroke = Stroke(width = w * 0.075f, cap = StrokeCap.Round)
                    val head = Path().apply {
                        moveTo(w * 0.22f, h * 0.22f)
                        lineTo(w * 0.34f, h * 0.34f)
                        lineTo(w * 0.66f, h * 0.34f)
                        lineTo(w * 0.78f, h * 0.22f)
                        cubicTo(w * 0.86f, h * 0.56f, w * 0.78f, h * 0.82f, w * 0.50f, h * 0.90f)
                        cubicTo(w * 0.22f, h * 0.82f, w * 0.14f, h * 0.56f, w * 0.22f, h * 0.22f)
                        close()
                    }
                    drawPath(head, color = accent.copy(alpha = 0.18f))
                    drawPath(head, color = accent, style = stroke)
                    // Eyes
                    drawCircle(color = accent, radius = w * 0.075f, center = Offset(w * 0.38f, h * 0.52f))
                    drawCircle(color = accent, radius = w * 0.075f, center = Offset(w * 0.62f, h * 0.52f))
                    // Beak
                    drawArc(
                        color = accent,
                        startAngle = 20f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(w * 0.44f, h * 0.58f),
                        size = Size(w * 0.12f, h * 0.14f),
                        style = stroke
                    )
                }

                Text(
                    text = stringResource(R.string.guardian_owl_credit),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun HeroSanctuaryCard(
    isPlaying: Boolean,
    activeCount: Int,
    activePresetTitle: String?,
    elapsedFreshSeconds: Int,
    onQuickPlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .height(184.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_sanctuary_1797631249685),
                contentDescription = stringResource(R.string.cd_hero_art),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xDE0B1014), Color(0x900B1014), Color(0x450B1014))
                        )
                    )
            )

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0x550B1014),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AllInclusive,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isPlaying) {
                                    "تازه و بی‌تکرار • ${formatTimerPersian(elapsedFreshSeconds)}"
                                } else {
                                    stringResource(R.string.non_repeating_badge)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFE6F6F5)
                            )
                        }
                    }
                    Text(
                        text = activePresetTitle ?: stringResource(R.string.hero_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color(0xFFF3F7FA),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (activeCount > 0) {
                            "${activeCount.toPersianDigits()} لایه صوتی در حال ترکیب"
                        } else {
                            stringResource(R.string.hero_subtitle)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD0DCE5),
                        maxLines = 2
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    tonalElevation = 6.dp,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onQuickPlay)
                        .testTag("hero_play_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(R.string.cd_play_pause),
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickPresetChip(
    preset: SoundPreset,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) preset.accent.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) preset.accent else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .height(54.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("preset_${preset.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(preset.accent)
            )
            Column {
                Text(
                    text = preset.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = preset.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SoundTileCard(
    sound: AmbientSound,
    subtitleText: String,
    volume: Float?,
    isPlaying: Boolean,
    isFavorite: Boolean,
    onToggle: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isActive = volume != null
    val borderWidth by animateDpAsState(
        targetValue = if (isActive) 1.5.dp else 1.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "card_border"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isActive) sound.accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainer,
        label = "card_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isActive) sound.accent.copy(alpha = 0.85f) else MaterialTheme.colorScheme.outlineVariant,
        label = "card_border_color"
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = bgColor,
        border = BorderStroke(borderWidth, borderColor),
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onToggle)
            .testTag("sound_card_${sound.id.key}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .size(62.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    sound.accent.copy(alpha = if (isActive) 0.24f else 0.10f),
                                    MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.45f)
                                )
                            )
                        )
                ) {
                    AmbientSoundIcon(
                        soundId = sound.id,
                        accent = sound.accent,
                        isActive = isActive,
                        isPlaying = isPlaying,
                        contentDescriptionText = stringResource(R.string.cd_sound_icon, sound.title),
                        size = 46.dp
                    )
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("fav_${sound.id.key}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = stringResource(R.string.cd_favorite),
                        tint = if (isFavorite) sound.accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier.padding(end = 6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = sound.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            AnimatedVisibility(
                visible = isActive,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, end = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = sound.accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Slider(
                        value = volume ?: 0.5f,
                        onValueChange = onVolumeChange,
                        valueRange = 0.05f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = sound.accent,
                            activeTrackColor = sound.accent,
                            inactiveTrackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .testTag("slider_${sound.id.key}")
                    )
                }
            }
        }
    }
}
