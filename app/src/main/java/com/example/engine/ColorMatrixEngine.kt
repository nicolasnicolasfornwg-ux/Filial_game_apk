package com.example.engine

import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import com.example.model.FilterAdjustments
import com.example.model.FiltroCacaMode

object ColorMatrixEngine {

    private val identity = floatArrayOf(
        1f, 0f, 0f, 0f, 0f,
        0f, 1f, 0f, 0f, 0f,
        0f, 0f, 1f, 0f, 0f,
        0f, 0f, 0f, 1f, 0f
    )

    private val cacadorMatrix = floatArrayOf(
        1.15f, 0.55f, -0.95f, 0f, 60f,
        0.65f, 0.75f, -0.75f, 0f, 50f,
        -0.25f, -0.10f, 0.45f, 0f, 35f,
        0f, 0f, 0f, 1f, 0f
    )

    private val visaoNoturnaMatrix = floatArrayOf(
        0.28f, 0.25f, 0.10f, 0f, 12f,
        0.15f, 0.58f, 0.28f, 0f, 28f,
        0.10f, 0.45f, 0.95f, 0f, 52f,
        0f, 0f, 0f, 1f, 0f
    )

    private val olhoDeAguiaMatrix = floatArrayOf(
        1.05f, -0.08f, -0.05f, 0f, -8f,
        -0.05f, 1.32f, 0.05f, 0f, -12f,
        -0.05f, 0.12f, 1.25f, 0f, -10f,
        0f, 0f, 0f, 1f, 0f
    )

    private val ultratransparenteMatrix = floatArrayOf(
        1.22f, 0.15f, -0.08f, 0f, 10f,
        0.05f, 1.15f, -0.04f, 0f, 6f,
        -0.04f, 0.02f, 0.95f, 0f, -6f,
        0f, 0f, 0f, 1f, 0f
    )

    fun buildColorMatrix(
        mode: FiltroCacaMode,
        adjustments: FilterAdjustments = FilterAdjustments()
    ): ColorMatrix {
        val target = when (mode) {
            FiltroCacaMode.ORIGINAL -> identity
            FiltroCacaMode.CACADOR -> cacadorMatrix
            FiltroCacaMode.VISAO_NOTURNA -> visaoNoturnaMatrix
            FiltroCacaMode.OLHO_DE_AGUIA -> olhoDeAguiaMatrix
            FiltroCacaMode.ULTRATRANSPARENTE -> ultratransparenteMatrix
        }

        val t = adjustments.intensity.coerceIn(0f, 1f)
        val blended = FloatArray(20) { idx ->
            identity[idx] + (target[idx] - identity[idx]) * t
        }

        val result = ColorMatrix(blended)

        if (adjustments.saturation != 1.0f) {
            val satMatrix = ColorMatrix().apply { setToSaturation(adjustments.saturation) }
            result.timesAssign(satMatrix)
        }

        val c = adjustments.contrast.coerceIn(0.5f, 1.8f)
        val bOffset = adjustments.brightnessBoost.coerceIn(-0.4f, 0.4f) * 255f
        if (c != 1.0f || bOffset != 0f) {
            val translate = (1f - c) * 127.5f + bOffset
            val cbMatrix = ColorMatrix(
                floatArrayOf(
                    c, 0f, 0f, 0f, translate,
                    0f, c, 0f, 0f, translate,
                    0f, 0f, c, 0f, translate,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            result.timesAssign(cbMatrix)
        }

        return result
    }

    fun buildColorFilter(
        mode: FiltroCacaMode,
        adjustments: FilterAdjustments = FilterAdjustments()
    ): ColorFilter = ColorFilter.colorMatrix(buildColorMatrix(mode, adjustments))
}
