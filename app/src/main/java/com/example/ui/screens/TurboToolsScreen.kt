package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.ScreenLockPortrait
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.CrosshairColorOption
import com.example.model.CrosshairConfig
import com.example.model.CrosshairStyle
import com.example.ui.components.drawCrosshair
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CarbonSurfaceElevated
import com.example.ui.theme.EagleEmerald
import com.example.ui.theme.NightCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TurboAmber
import com.example.ui.theme.TurboCrimson
import com.example.ui.theme.TurboCrimsonDim
import com.example.viewmodel.TurboUiState
import kotlin.math.roundToInt

@Composable
fun TurboToolsScreen(
    uiState: TurboUiState,
    onCrosshairChange: (CrosshairConfig) -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onTacticalBrightnessChange: (Boolean, Float) -> Unit,
    onTrimMemory: () -> Unit,
    onLaunchGame: (String) -> Unit,
    onOpenArena: () -> Unit,
    modifier: Modifier = Modifier
) {
    val telemetry = uiState.telemetry
    val crosshair = uiState.persisted.crosshair

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "GAME TURBO & TELEMETRIA",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = "Leitura real do dispositivo, mira tática e ajustes rápidos de tela.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            // 1. Hardware Telemetry Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Memory, contentDescription = null, tint = NightCyan)
                                Text(
                                    text = "DESEMPENHO EM TEMPO REAL",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = CarbonSurfaceElevated,
                                border = BorderStroke(1.dp, SubtleBorder)
                            ) {
                                Text(
                                    text = "${telemetry.refreshRateHz} Hz • ${telemetry.thermalStatusLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EagleEmerald,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TelemetryMetricTile(
                                title = "FPS ATUAL",
                                value = "${telemetry.fps}",
                                accent = if (telemetry.fps >= 50) EagleEmerald else TurboAmber,
                                icon = Icons.Default.Bolt,
                                modifier = Modifier.weight(1f)
                            )
                            TelemetryMetricTile(
                                title = "BATERIA / TEMP",
                                value = "${telemetry.batteryPercent}% • ${"%.1f".format(telemetry.batteryTempC)}°C",
                                accent = if (telemetry.batteryTempC >= 40f) TurboCrimson else TurboAmber,
                                icon = Icons.Default.Thermostat,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // RAM Usage Bar
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Memória RAM Livre",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                                Text(
                                    text = "${telemetry.availableRamMb} / ${telemetry.totalRamMb} MB (${100 - telemetry.usedRamPercent}% livre)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NightCyan
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (telemetry.usedRamPercent / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = TurboCrimson,
                                trackColor = CarbonSurfaceElevated
                            )
                        }

                        Button(
                            onClick = onTrimMemory,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("trim_cache_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TurboCrimsonDim,
                                contentColor = Color.White
                            ),
                            border = BorderStroke(1.dp, TurboCrimson),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CleaningServices,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = "Limpar Cache Temporário & Otimizar RAM",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        uiState.cacheTrimStatus?.let { status ->
                            Text(
                                text = status,
                                style = MaterialTheme.typography.labelMedium,
                                color = EagleEmerald
                            )
                        }
                    }
                }
            }

            // 2. Mira Tática (Crosshair Customizer)
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "MIRA TÁTICA NA ARENA",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Retícula sobreposta sobre o filtro visual",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                            Switch(
                                checked = crosshair.enabled,
                                onCheckedChange = { onCrosshairChange(crosshair.copy(enabled = it)) },
                                modifier = Modifier.testTag("crosshair_switch"),
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = TurboCrimson
                                )
                            )
                        }

                        // Live Crosshair Preview Box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(92.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF0E141D))
                                .border(1.dp, SubtleBorder, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                if (crosshair.enabled) {
                                    drawCrosshair(crosshair)
                                }
                            }
                            if (!crosshair.enabled) {
                                Text(
                                    text = "Mira desativada",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }
                        }

                        // Crosshair Style Chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CrosshairStyle.entries.forEach { style ->
                                FilterChip(
                                    selected = crosshair.style == style,
                                    onClick = { onCrosshairChange(crosshair.copy(style = style)) },
                                    label = {
                                        Text(
                                            text = style.label,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("crosshair_style_${style.id}"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = TurboCrimsonDim,
                                        selectedLabelColor = TurboCrimson
                                    )
                                )
                            }
                        }

                        // Crosshair Color Swatches
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Cor da Mira",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                CrosshairColorOption.entries.forEach { option ->
                                    val selected = crosshair.colorOption == option
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(option.color)
                                            .border(
                                                width = if (selected) 3.dp else 1.dp,
                                                color = if (selected) Color.White else SubtleBorder,
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                onCrosshairChange(crosshair.copy(colorOption = option))
                                            }
                                            .testTag("crosshair_color_${option.id}")
                                    )
                                }
                            }
                        }

                        // Size Slider
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Tamanho", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                Text("${crosshair.sizeDp.roundToInt()} dp", style = MaterialTheme.typography.labelMedium, color = TurboCrimson)
                            }
                            Slider(
                                value = crosshair.sizeDp,
                                onValueChange = { onCrosshairChange(crosshair.copy(sizeDp = it)) },
                                valueRange = 14f..44f,
                                colors = SliderDefaults.colors(
                                    thumbColor = TurboCrimson,
                                    activeTrackColor = TurboCrimson,
                                    inactiveTrackColor = SubtleBorder
                                )
                            )
                        }
                    }
                }
            }

            // 3. Real Display & Window Controls
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "CONTROLES DE TELA & SESSÃO",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.ScreenLockPortrait, contentDescription = null, tint = TurboAmber)
                                Column {
                                    Text("Manter Tela Sempre Ligada", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                                    Text("Impede bloqueio automático durante treinos", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                }
                            }
                            Switch(
                                checked = uiState.persisted.keepScreenOn,
                                onCheckedChange = onKeepScreenOnChange,
                                modifier = Modifier.testTag("keep_screen_on_switch"),
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = TurboCrimson
                                )
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.BrightnessHigh, contentDescription = null, tint = TurboAmber)
                                Column {
                                    Text("Brilho Tático do Painel", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                                    Text("Substitui brilho da janela no app", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                }
                            }
                            Switch(
                                checked = uiState.persisted.tacticalBrightnessEnabled,
                                onCheckedChange = { enabled ->
                                    onTacticalBrightnessChange(enabled, uiState.persisted.tacticalBrightnessLevel)
                                },
                                modifier = Modifier.testTag("tactical_brightness_switch"),
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = TurboCrimson
                                )
                            )
                        }

                        if (uiState.persisted.tacticalBrightnessEnabled) {
                            Slider(
                                value = uiState.persisted.tacticalBrightnessLevel,
                                onValueChange = { level ->
                                    onTacticalBrightnessChange(true, level)
                                },
                                valueRange = 0.2f..1.0f,
                                colors = SliderDefaults.colors(
                                    thumbColor = TurboAmber,
                                    activeTrackColor = TurboAmber,
                                    inactiveTrackColor = SubtleBorder
                                )
                            )
                        }
                    }
                }
            }

            // 4. Quick Settings Tile & Installed Games Launcher
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                    border = BorderStroke(1.dp, SubtleBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.SportsEsports, contentDescription = null, tint = TurboCrimson)
                            Text(
                                text = "ATALHOS E JOGOS DETECTADOS",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }

                        Text(
                            text = "Dica: Adicione o bloco \"Filtro Caça\" nas Configurações Rápidas do Android para alternar modos rapidamente.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        if (uiState.installedGames.isNotEmpty()) {
                            uiState.installedGames.forEach { game ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = CarbonSurfaceElevated,
                                    border = BorderStroke(1.dp, SubtleBorder)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(Icons.Default.Gamepad, contentDescription = null, tint = EagleEmerald)
                                            Text(
                                                text = game.displayName,
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = TextPrimary
                                            )
                                        }
                                        Button(
                                            onClick = { onLaunchGame(game.packageName) },
                                            colors = ButtonDefaults.buttonColors(containerColor = TurboCrimson)
                                        ) {
                                            Text("Abrir")
                                        }
                                    }
                                }
                            }
                        } else {
                            Button(
                                onClick = onOpenArena,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = CarbonSurfaceElevated),
                                border = BorderStroke(1.dp, SubtleBorder),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Tune, contentDescription = null, tint = TurboCrimson)
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(
                                    text = "Testar Filtros na Arena Tática",
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryMetricTile(
    title: String,
    value: String,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = CarbonSurfaceElevated,
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = accent
            )
        }
    }
}
