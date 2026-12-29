package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Forest
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MainViewModel
import com.example.ui.components.FloatingMiniPlayer
import com.example.ui.screens.MeditationScreen
import com.example.ui.screens.MixerScreen
import com.example.ui.screens.NatureSerenityScreen
import com.example.ui.screens.SoundsScreen
import com.example.ui.screens.TimerScreen
import com.example.ui.theme.AvaTheme

private enum class AppTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    SOUNDS(R.string.nav_sounds, Icons.Rounded.GraphicEq, Icons.Outlined.GraphicEq, "nav_sounds"),
    NATURE(R.string.category_nature, Icons.Rounded.Forest, Icons.Outlined.Forest, "nav_nature"),
    MEDITATION(R.string.nav_meditation, Icons.Rounded.SelfImprovement, Icons.Outlined.SelfImprovement, "nav_meditation"),
    MIXER(R.string.nav_mixer, Icons.Rounded.Tune, Icons.Outlined.Tune, "nav_mixer"),
    TIMER(R.string.nav_timer, Icons.Rounded.Timer, Icons.Outlined.Timer, "nav_timer")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            AvaTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    AvaAppRoot()
                }
            }
        }
    }
}

@Composable
private fun AvaAppRoot(viewModel: MainViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentTab by rememberSaveable { mutableStateOf(AppTab.SOUNDS) }

    // Return to primary Sounds screen on back press from secondary tabs
    BackHandler(enabled = currentTab != AppTab.SOUNDS) {
        currentTab = AppTab.SOUNDS
    }

    val ambientBackdrop = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0E171E),
            MaterialTheme.colorScheme.background,
            Color(0xFF090D11)
        )
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ambientBackdrop)
    ) {
        val useRail = maxWidth >= 600.dp
        val bottomListPad = if (uiState.hasActiveSounds) 104.dp else 28.dp

        if (useRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    AppTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = stringResource(tab.labelRes)
                                )
                            },
                            label = { Text(stringResource(tab.labelRes)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag(tab.tag)
                        )
                    }
                }

                Box(
                    contentAlignment = Alignment.TopCenter,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Box(modifier = Modifier.widthIn(max = 860.dp).fillMaxSize()) {
                        TabContent(
                            currentTab = currentTab,
                            uiState = uiState,
                            bottomListPad = bottomListPad,
                            viewModel = viewModel,
                            onNavigate = { currentTab = it }
                        )
                        FloatingMiniPlayer(
                            activeLayers = uiState.activeLayers,
                            activePresetTitle = uiState.activePresetTitle,
                            isPlaying = uiState.isPlaying,
                            timerRemainingSeconds = uiState.timerRemainingSeconds,
                            onTogglePlay = viewModel::togglePlayPause,
                            onOpenMixer = { currentTab = AppTab.MIXER },
                            onClear = viewModel::clearAllSounds,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 14.dp)
                                .widthIn(max = 600.dp)
                        )
                    }
                }
            }
        } else {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                        tonalElevation = 0.dp
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    TabContent(
                        currentTab = currentTab,
                        uiState = uiState,
                        bottomListPad = bottomListPad,
                        viewModel = viewModel,
                        onNavigate = { currentTab = it }
                    )

                    FloatingMiniPlayer(
                        activeLayers = uiState.activeLayers,
                        activePresetTitle = uiState.activePresetTitle,
                        isPlaying = uiState.isPlaying,
                        timerRemainingSeconds = uiState.timerRemainingSeconds,
                        onTogglePlay = viewModel::togglePlayPause,
                        onOpenMixer = { currentTab = AppTab.MIXER },
                        onClear = viewModel::clearAllSounds,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TabContent(
    currentTab: AppTab,
    uiState: com.example.ui.MainUiState,
    bottomListPad: androidx.compose.ui.unit.Dp,
    viewModel: MainViewModel,
    onNavigate: (AppTab) -> Unit
) {
    Crossfade(targetState = currentTab, label = "tab_crossfade") { tab ->
        when (tab) {
            AppTab.SOUNDS -> SoundsScreen(
                uiState = uiState,
                bottomPadding = bottomListPad,
                onSelectCategory = viewModel::selectCategory,
                onSelectYogaMood = viewModel::selectYogaMood,
                onYogaSearchChange = viewModel::updateYogaSearchQuery,
                onSelectYogaTrack = viewModel::selectYogaTrack,
                onRandomYogaTrack = viewModel::selectRandomYogaTrack,
                onToggleSound = viewModel::toggleSound,
                onVolumeChange = viewModel::setSoundVolume,
                onToggleFavorite = viewModel::toggleFavorite,
                onApplyPreset = viewModel::applyPreset,
                onTogglePlayPause = viewModel::togglePlayPause
            )

            AppTab.NATURE -> NatureSerenityScreen(
                uiState = uiState,
                bottomPadding = bottomListPad,
                onToggleTrack = viewModel::toggleNatureTrack,
                onSeekTrack = viewModel::seekNatureTrack,
                onVolumeChange = viewModel::setNatureVolume,
                onDownloadTrack = viewModel::downloadNatureTrack,
                onCancelDownload = viewModel::cancelNatureDownload,
                onDeleteTrack = viewModel::deleteNatureTrackFile,
                onDismissError = viewModel::dismissNatureError
            )

            AppTab.MEDITATION -> MeditationScreen(
                uiState = uiState,
                bottomPadding = bottomListPad,
                onSelectFilter = viewModel::selectMeditationFilter,
                onSearchChange = viewModel::updateMeditationSearchQuery,
                onToggleTrack = viewModel::toggleNatureTrack,
                onSeekTrack = viewModel::seekNatureTrack,
                onVolumeChange = viewModel::setNatureVolume,
                onDownloadTrack = viewModel::downloadNatureTrack,
                onCancelDownload = viewModel::cancelNatureDownload,
                onDeleteTrack = viewModel::deleteNatureTrackFile,
                onDismissError = viewModel::dismissNatureError
            )

            AppTab.MIXER -> MixerScreen(
                uiState = uiState,
                bottomPadding = bottomListPad,
                onVolumeChange = viewModel::setSoundVolume,
                onMasterVolumeChange = viewModel::setMasterVolume,
                onRemoveSound = viewModel::toggleSound,
                onClearAll = viewModel::clearAllSounds,
                onSaveMix = viewModel::saveCurrentMix,
                onApplyPreset = viewModel::applyPreset,
                onNavigateToSounds = { onNavigate(AppTab.SOUNDS) }
            )

            AppTab.TIMER -> TimerScreen(
                uiState = uiState,
                bottomPadding = bottomListPad,
                onStartTimer = viewModel::startTimerMinutes,
                onCancelTimer = viewModel::cancelTimer,
                onToggleFadeOut = viewModel::setFadeOutEnabled,
                onApplySavedMix = { mix ->
                    viewModel.applySavedMix(mix)
                    onNavigate(AppTab.MIXER)
                },
                onDeleteSavedMix = viewModel::deleteSavedMix
            )
        }
    }
}
