package com.example.model

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.EagleEmerald
import com.example.ui.theme.NightCyan
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TurboAmber
import com.example.ui.theme.UltraGold

enum class FiltroCacaMode(
    val id: String,
    @StringRes val titleRes: Int,
    @StringRes val descRes: Int,
    val badgeColor: Color,
    val shortTag: String
) {
    ORIGINAL(
        id = "original",
        titleRes = R.string.filter_normal_title,
        descRes = R.string.filter_normal_desc,
        badgeColor = TextSecondary,
        shortTag = "STD"
    ),
    CACADOR(
        id = "cacador",
        titleRes = R.string.filter_cacador_title,
        descRes = R.string.filter_cacador_desc,
        badgeColor = TurboAmber,
        shortTag = "TERM"
    ),
    VISAO_NOTURNA(
        id = "visao_noturna",
        titleRes = R.string.filter_visao_noturna_title,
        descRes = R.string.filter_visao_noturna_desc,
        badgeColor = NightCyan,
        shortTag = "NVG"
    ),
    OLHO_DE_AGUIA(
        id = "olho_de_aguia",
        titleRes = R.string.filter_olho_aguia_title,
        descRes = R.string.filter_olho_aguia_desc,
        badgeColor = EagleEmerald,
        shortTag = "EAGLE"
    ),
    ULTRATRANSPARENTE(
        id = "ultratransparente",
        titleRes = R.string.filter_ultratransparente_title,
        descRes = R.string.filter_ultratransparente_desc,
        badgeColor = UltraGold,
        shortTag = "ULTRA"
    );

    companion object {
        fun fromId(id: String?): FiltroCacaMode =
            entries.firstOrNull { it.id == id } ?: OLHO_DE_AGUIA

        val panelFilters: List<FiltroCacaMode>
            get() = listOf(CACADOR, VISAO_NOTURNA, OLHO_DE_AGUIA, ULTRATRANSPARENTE)
    }
}

data class FilterAdjustments(
    val intensity: Float = 1.0f,       // 0.0f .. 1.0f
    val contrast: Float = 1.0f,        // 0.6f .. 1.6f
    val saturation: Float = 1.0f,      // 0.2f .. 1.8f
    val brightnessBoost: Float = 0.0f  // -0.25f .. 0.35f
)

enum class CrosshairStyle(val id: String, val label: String) {
    DOT("dot", "Ponto"),
    CLASSIC_CROSS("classic", "Cruz"),
    TACTICAL_CIRCLE("circle", "Círculo"),
    TRIANGLE("triangle", "Seta");

    companion object {
        fun fromId(id: String?): CrosshairStyle =
            entries.firstOrNull { it.id == id } ?: CLASSIC_CROSS
    }
}

enum class CrosshairColorOption(val id: String, val label: String, val color: Color) {
    CRIMSON("crimson", "Vermelho", Color(0xFFFF2E3B)),
    NEON_GREEN("green", "Verde", Color(0xFF00FF66)),
    CYAN("cyan", "Ciano", Color(0xFF00E5FF)),
    AMBER("amber", "Âmbar", Color(0xFFFFC107));

    companion object {
        fun fromId(id: String?): CrosshairColorOption =
            entries.firstOrNull { it.id == id } ?: NEON_GREEN
    }
}

data class CrosshairConfig(
    val enabled: Boolean = true,
    val style: CrosshairStyle = CrosshairStyle.CLASSIC_CROSS,
    val colorOption: CrosshairColorOption = CrosshairColorOption.NEON_GREEN,
    val sizeDp: Float = 24f,
    val opacity: Float = 0.9f
)

data class DeviceTelemetry(
    val fps: Int = 60,
    val refreshRateHz: Int = 60,
    val availableRamMb: Long = 0L,
    val totalRamMb: Long = 0L,
    val batteryPercent: Int = 100,
    val batteryTempC: Float = 0f,
    val isCharging: Boolean = false,
    val thermalStatusLabel: String = "Normal"
) {
    val usedRamPercent: Int
        get() = if (totalRamMb > 0L) {
            (((totalRamMb - availableRamMb).toFloat() / totalRamMb.toFloat()) * 100f)
                .toInt()
                .coerceIn(0, 100)
        } else 0
}

data class GameProfile(
    val id: String,
    val name: String,
    val targetLabel: String,
    val mode: FiltroCacaMode,
    val adjustments: FilterAdjustments,
    val crosshair: CrosshairConfig,
    val keepScreenOn: Boolean,
    val tacticalBrightness: Boolean
)

data class InstalledGameInfo(
    val packageName: String,
    val displayName: String
)
