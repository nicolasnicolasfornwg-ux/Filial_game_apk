package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.model.FilterAdjustments
import com.example.model.FiltroCacaMode
import com.example.ui.components.FiltroCacaFloatingPanel
import com.example.ui.components.SaveProfileDialog
import com.example.ui.components.TacticalArenaCanvas
import com.example.ui.components.TelemetryHudBar
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TurboAmber
import com.example.ui.theme.TurboCrimson
import com.example.viewmodel.TurboUiState

@Composable
fun ArenaScreen(
    uiState: TurboUiState,
    onSelectMode: (FiltroCacaMode) -> Unit,
    onAdjustmentsChange: (FilterAdjustments) -> Unit,
    onResetAdjustments: () -> Unit,
    onComparePressChange: (Boolean) -> Unit,
    onToggleFineTune: () -> Unit,
    onSetPanelOpen: (Boolean) -> Unit,
    onSetFullscreen: (Boolean) -> Unit,
    onTargetHit: () -> Unit,
    onSaveProfile: (name: String, targetLabel: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showSaveDialog by remember { mutableStateOf(false) }

    if (uiState.isFullscreenArena) {
        BackHandler {
            onSetFullscreen(false)
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val isWideScreen = maxWidth >= 640.dp

        // Fullscreen Tactical Battlefield Canvas behind the Game Turbo HUD
        TacticalArenaCanvas(
            mode = uiState.persisted.activeMode,
            adjustments = uiState.persisted.adjustments,
            crosshair = uiState.persisted.crosshair,
            isComparingOriginal = uiState.isComparingOriginal,
            onTargetHit = onTargetHit,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle vignette top gradient for HUD legibility
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xAA0A0D12), Color.Transparent)
                    )
                )
        )

        // Top HUD Bar: Telemetry + Active Filter Badge + Quick Save & Fullscreen
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TelemetryHudBar(
                    telemetry = uiState.telemetry,
                    modifier = Modifier.weight(1f, fill = false)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xCC0D1119),
                        border = BorderStroke(1.dp, SubtleBorder)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { showSaveDialog = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("arena_save_profile_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BookmarkAdd,
                                    contentDescription = "Salvar filtro atual como perfil",
                                    tint = TurboAmber
                                )
                            }
                            IconButton(
                                onClick = { onSetFullscreen(!uiState.isFullscreenArena) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("arena_fullscreen_button")
                            ) {
                                Icon(
                                    imageVector = if (uiState.isFullscreenArena) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                                    contentDescription = if (uiState.isFullscreenArena) "Sair da tela cheia" else "Modo tela cheia",
                                    tint = TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Active mode & target acquisition pill
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val activeMode = uiState.persisted.activeMode
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xCC0D1119),
                    border = BorderStroke(
                        1.dp,
                        if (uiState.isComparingOriginal) Color.White else activeMode.badgeColor
                    )
                ) {
                    Text(
                        text = if (uiState.isComparingOriginal) {
                            "COMPARANDO: ORIGINAL"
                        } else {
                            "MODO: ${stringResource(activeMode.titleRes).uppercase()}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (uiState.isComparingOriginal) Color.White else activeMode.badgeColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                if (uiState.targetsMarked > 0) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xCC0D1119),
                        border = BorderStroke(1.dp, TurboCrimson)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CenterFocusStrong,
                                contentDescription = null,
                                tint = TurboCrimson,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "ALVOS: ${uiState.targetsMarked}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }

        // Game Turbo Dock Handle on the left edge when the floating panel is minimized
        AnimatedVisibility(
            visible = !uiState.isPanelOpen,
            enter = fadeIn() + slideInHorizontally { -it },
            exit = fadeOut() + slideOutHorizontally { -it },
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 0.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp),
                color = Color(0xE6141923),
                border = BorderStroke(1.5.dp, TurboCrimson),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .testTag("open_turbo_dock_button")
                    .clip(RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp))
                    .clickable { onSetPanelOpen(true) }
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Abrir painel filtro-de-caça",
                        tint = TurboCrimson,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "CAÇA",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary
                    )
                }
            }
        }

        // Floating "filtro-de-caça" Game Turbo Drawer matching screenshot
        AnimatedVisibility(
            visible = uiState.isPanelOpen,
            enter = fadeIn() + slideInHorizontally { -it / 2 },
            exit = fadeOut() + slideOutHorizontally { -it / 2 },
            modifier = Modifier
                .align(if (isWideScreen) Alignment.CenterStart else Alignment.BottomCenter)
                .padding(
                    start = 12.dp,
                    end = 12.dp,
                    top = if (isWideScreen) 76.dp else 108.dp,
                    bottom = 12.dp
                )
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxHeight(if (isWideScreen) 0.92f else 0.72f)
                    .verticalScroll(rememberScrollState())
            ) {
                FiltroCacaFloatingPanel(
                    activeMode = uiState.persisted.activeMode,
                    adjustments = uiState.persisted.adjustments,
                    isComparingOriginal = uiState.isComparingOriginal,
                    isFineTuneExpanded = uiState.isFineTuneExpanded,
                    onSelectMode = onSelectMode,
                    onAdjustmentsChange = onAdjustmentsChange,
                    onResetAdjustments = onResetAdjustments,
                    onComparePressChange = onComparePressChange,
                    onToggleFineTune = onToggleFineTune,
                    onClosePanel = { onSetPanelOpen(false) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showSaveDialog) {
        SaveProfileDialog(
            activeMode = uiState.persisted.activeMode,
            onDismiss = { showSaveDialog = false },
            onSave = { name, target ->
                onSaveProfile(name, target)
                showSaveDialog = false
            }
        )
    }
}
