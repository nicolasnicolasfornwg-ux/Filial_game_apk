package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.DeviceTelemetry
import com.example.ui.theme.EagleEmerald
import com.example.ui.theme.NightCyan
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TurboAmber
import com.example.ui.theme.TurboCrimson

@Composable
fun TelemetryHudBar(
    telemetry: DeviceTelemetry,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.testTag("telemetry_hud_bar"),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xCC0D1119),
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TelemetryStatChip(
                icon = Icons.Default.Speed,
                label = "${telemetry.fps} FPS",
                tint = if (telemetry.fps >= 50) EagleEmerald else TurboAmber
            )
            TelemetryStatChip(
                icon = Icons.Default.Memory,
                label = "${telemetry.availableRamMb} MB",
                tint = NightCyan
            )
            val tempColor = when {
                telemetry.batteryTempC >= 41f -> TurboCrimson
                telemetry.batteryTempC >= 36f -> TurboAmber
                else -> TextPrimary
            }
            TelemetryStatChip(
                icon = Icons.Default.Thermostat,
                label = "${"%.1f".format(telemetry.batteryTempC)}°C",
                tint = tempColor
            )
            TelemetryStatChip(
                icon = Icons.Default.BatteryChargingFull,
                label = "${telemetry.batteryPercent}%",
                tint = if (telemetry.batteryPercent <= 20) TurboCrimson else EagleEmerald
            )
        }
    }
}

@Composable
private fun TelemetryStatChip(
    icon: ImageVector,
    label: String,
    tint: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextPrimary
        )
    }
}
