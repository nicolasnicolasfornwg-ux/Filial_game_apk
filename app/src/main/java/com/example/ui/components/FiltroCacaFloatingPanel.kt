package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.FilterAdjustments
import com.example.model.FiltroCacaMode
import com.example.ui.theme.CarbonCardGlass
import com.example.ui.theme.CarbonSurfaceElevated
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TurboCrimson
import com.example.ui.theme.TurboCrimsonDim
import kotlin.math.roundToInt

@Composable
fun FiltroCacaFloatingPanel(
    activeMode: FiltroCacaMode,
    adjustments: FilterAdjustments,
    isComparingOriginal: Boolean,
    isFineTuneExpanded: Boolean,
    onSelectMode: (FiltroCacaMode) -> Unit,
    onAdjustmentsChange: (FilterAdjustments) -> Unit,
    onResetAdjustments: () -> Unit,
    onComparePressChange: (Boolean) -> Unit,
    onToggleFineTune: () -> Unit,
    onClosePanel: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.testTag("filtro_caca_panel"),
        shape = RoundedCornerShape(18.dp),
        color = CarbonCardGlass,
        border = BorderStroke(1.dp, SubtleBorder.copy(alpha = 0.85f)),
        tonalElevation = 8.dp,
        shadowElevation = 14.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            // Game Turbo Header Row ("filtro-de-caça" + A/B + Tune + X)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.panel_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    // Quick Original Reset Pill
                    val isOriginal = activeMode == FiltroCacaMode.ORIGINAL
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isOriginal) TurboCrimsonDim else CarbonSurfaceElevated,
                        border = BorderStroke(
                            1.dp,
                            if (isOriginal) TurboCrimson else SubtleBorder
                        ),
                        modifier = Modifier
                            .testTag("filter_original_chip")
                            .clip(RoundedCornerShape(50))
                            .clickable { onSelectMode(FiltroCacaMode.ORIGINAL) }
                    ) {
                        Text(
                            text = "Original",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isOriginal) TurboCrimson else TextSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Hold-to-Compare A/B Pill
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isComparingOriginal) TurboCrimson else CarbonSurfaceElevated,
                        border = BorderStroke(1.dp, if (isComparingOriginal) TurboCrimson else SubtleBorder),
                        modifier = Modifier
                            .testTag("compare_ab_button")
                            .clip(RoundedCornerShape(50))
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onPress = {
                                        onComparePressChange(true)
                                        tryAwaitRelease()
                                        onComparePressChange(false)
                                    }
                                )
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Compare,
                                contentDescription = "Segurar para comparar original",
                                tint = if (isComparingOriginal) Color.White else TextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "A/B",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isComparingOriginal) Color.White else TextSecondary
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleFineTune,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("toggle_fine_tune_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Ajuste fino do filtro",
                            tint = if (isFineTuneExpanded) TurboCrimson else TextSecondary
                        )
                    }

                    IconButton(
                        onClick = onClosePanel,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("close_panel_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Minimizar painel filtro-de-caça",
                            tint = TextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // The 4 Signature Filter Cards matching the Xiaomi Game Turbo screenshot
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FiltroCacaMode.panelFilters.forEach { mode ->
                    FilterModeRow(
                        mode = mode,
                        adjustments = adjustments,
                        isSelected = activeMode == mode,
                        onClick = { onSelectMode(mode) }
                    )
                }
            }

            // Expandable Fine-Tuning Controls
            AnimatedVisibility(
                visible = isFineTuneExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HorizontalDivider(color = SubtleBorder)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "AJUSTE FINO DO FILTRO",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = CarbonSurfaceElevated,
                            modifier = Modifier
                                .testTag("reset_adjustments_button")
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onResetAdjustments() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RestartAlt,
                                    contentDescription = "Redefinir ajustes",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Padrão",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    AdjustmentSliderRow(
                        label = "Intensidade",
                        valueText = "${(adjustments.intensity * 100).roundToInt()}%",
                        value = adjustments.intensity,
                        range = 0f..1f,
                        testTag = "slider_intensity",
                        onValueChange = { onAdjustmentsChange(adjustments.copy(intensity = it)) }
                    )
                    AdjustmentSliderRow(
                        label = "Contraste",
                        valueText = "${"%.2f".format(adjustments.contrast)}x",
                        value = adjustments.contrast,
                        range = 0.6f..1.6f,
                        testTag = "slider_contrast",
                        onValueChange = { onAdjustmentsChange(adjustments.copy(contrast = it)) }
                    )
                    AdjustmentSliderRow(
                        label = "Saturação",
                        valueText = "${"%.2f".format(adjustments.saturation)}x",
                        value = adjustments.saturation,
                        range = 0.2f..1.8f,
                        testTag = "slider_saturation",
                        onValueChange = { onAdjustmentsChange(adjustments.copy(saturation = it)) }
                    )
                    AdjustmentSliderRow(
                        label = "Brilho Visual",
                        valueText = "${if (adjustments.brightnessBoost >= 0f) "+" else ""}${(adjustments.brightnessBoost * 100).roundToInt()}%",
                        value = adjustments.brightnessBoost,
                        range = -0.25f..0.35f,
                        testTag = "slider_brightness",
                        onValueChange = { onAdjustmentsChange(adjustments.copy(brightnessBoost = it)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterModeRow(
    mode: FiltroCacaMode,
    adjustments: FilterAdjustments,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val titleColor = if (isSelected) TurboCrimson else TextPrimary
    val descColor = if (isSelected) TurboCrimson.copy(alpha = 0.88f) else TextSecondary
    val cardBg = if (isSelected) TurboCrimsonDim.copy(alpha = 0.35f) else Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("filter_card_${mode.id}")
            .clip(RoundedCornerShape(12.dp))
            .background(cardBg)
            .clickable(onClick = onClick)
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Landscape Miniature Preview with signature Crimson selection border
        Box(
            modifier = Modifier
                .width(126.dp)
                .height(66.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(
                    width = if (isSelected) 2.5.dp else 1.dp,
                    color = if (isSelected) TurboCrimson else SubtleBorder,
                    shape = RoundedCornerShape(10.dp)
                )
        ) {
            FilterThumbnailPreview(
                mode = mode,
                adjustments = adjustments,
                modifier = Modifier.matchParentSize()
            )
            // Tiny mode tag pill in corner
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
                    .background(Color(0xAA0A0D12), RoundedCornerShape(4.dp))
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(
                    text = mode.shortTag,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = if (isSelected) TurboCrimson else mode.badgeColor
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(mode.titleRes),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 17.sp
                ),
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = stringResource(mode.descRes),
                style = MaterialTheme.typography.bodyMedium,
                color = descColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AdjustmentSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    testTag: String,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                color = TurboCrimson
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .testTag(testTag),
            colors = SliderDefaults.colors(
                thumbColor = TurboCrimson,
                activeTrackColor = TurboCrimson,
                inactiveTrackColor = SubtleBorder
            )
        )
    }
}
