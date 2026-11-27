package com.example

import com.example.engine.ColorMatrixEngine
import com.example.model.FilterAdjustments
import com.example.model.FiltroCacaMode
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun originalModeProducesIdentityMatrix() {
        val matrix = ColorMatrixEngine.buildColorMatrix(
            mode = FiltroCacaMode.ORIGINAL,
            adjustments = FilterAdjustments()
        )
        val expectedIdentity = floatArrayOf(
            1f, 0f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f, 0f,
            0f, 0f, 1f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
        assertArrayEquals(expectedIdentity, matrix.values, 0.0001f)
    }

    @Test
    fun zeroIntensityBlendsBackToIdentity() {
        val matrix = ColorMatrixEngine.buildColorMatrix(
            mode = FiltroCacaMode.CACADOR,
            adjustments = FilterAdjustments(intensity = 0f)
        )
        val expectedIdentity = floatArrayOf(
            1f, 0f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f, 0f,
            0f, 0f, 1f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
        assertArrayEquals(expectedIdentity, matrix.values, 0.0001f)
    }

    @Test
    fun tacticalFiltersModifyColorChannels() {
        val original = ColorMatrixEngine.buildColorMatrix(FiltroCacaMode.ORIGINAL).values
        FiltroCacaMode.panelFilters.forEach { mode ->
            val filtered = ColorMatrixEngine.buildColorMatrix(mode).values
            assertFalse("Expected $mode to differ from original", original.contentEquals(filtered))
        }
    }
}
