package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.engine.ColorMatrixEngine
import com.example.model.CrosshairConfig
import com.example.model.CrosshairStyle
import com.example.model.FilterAdjustments
import com.example.model.FiltroCacaMode
import kotlin.math.abs

@Composable
fun TacticalArenaCanvas(
    mode: FiltroCacaMode,
    adjustments: FilterAdjustments,
    crosshair: CrosshairConfig,
    isComparingOriginal: Boolean,
    onTargetHit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "arena_patrol")
    val patrolProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "patrol_progress"
    )

    var hitFlashPos by remember { mutableStateOf<Offset?>(null) }
    var hitPulse by remember { mutableStateOf(0) }

    val effectiveMode = if (isComparingOriginal) FiltroCacaMode.ORIGINAL else mode
    val effectiveAdjustments = if (isComparingOriginal) FilterAdjustments() else adjustments

    val filterPaint = remember(effectiveMode, effectiveAdjustments) {
        Paint().apply {
            colorFilter = ColorMatrixEngine.buildColorFilter(effectiveMode, effectiveAdjustments)
        }
    }

    Box(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("tactical_arena_canvas")
                .pointerInput(patrolProgress) {
                    detectTapGestures { tapOffset ->
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        val target1 = Offset(w * (0.28f + patrolProgress * 0.22f), h * 0.62f)
                        val target2 = Offset(w * (0.76f - patrolProgress * 0.14f), h * 0.56f)
                        val threshold = minOf(w, h) * 0.12f
                        if (abs(tapOffset.x - target1.x) < threshold && abs(tapOffset.y - target1.y) < threshold ||
                            abs(tapOffset.x - target2.x) < threshold && abs(tapOffset.y - target2.y) < threshold
                        ) {
                            hitFlashPos = tapOffset
                            hitPulse++
                            onTargetHit()
                        } else {
                            hitFlashPos = tapOffset
                        }
                    }
                }
        ) {
            val layerRect = Rect(Offset.Zero, size)
            drawContext.canvas.saveLayer(layerRect, filterPaint)
            drawTacticalBattlefieldScene(
                patrolProgress = patrolProgress,
                includeTargets = true
            )
            drawContext.canvas.restore()

            // Crisp tactical hit marker outside color filter
            hitFlashPos?.let { pos ->
                drawHitMarker(pos)
            }

            if (crosshair.enabled) {
                drawCrosshair(crosshair)
            }
        }
    }
}

@Composable
fun FilterThumbnailPreview(
    mode: FiltroCacaMode,
    adjustments: FilterAdjustments,
    modifier: Modifier = Modifier
) {
    val filterPaint = remember(mode, adjustments) {
        Paint().apply {
            colorFilter = ColorMatrixEngine.buildColorFilter(mode, adjustments)
        }
    }

    Canvas(modifier = modifier) {
        val layerRect = Rect(Offset.Zero, size)
        drawContext.canvas.saveLayer(layerRect, filterPaint)
        drawTacticalBattlefieldScene(
            patrolProgress = 0.35f,
            includeTargets = false
        )
        drawContext.canvas.restore()
    }
}

private fun DrawScope.drawTacticalBattlefieldScene(
    patrolProgress: Float,
    includeTargets: Boolean
) {
    val w = size.width
    val h = size.height

    // 1. Vibrant Sky Gradient
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF1E78D6),
                Color(0xFF56B3EB),
                Color(0xFFC2E7FA)
            ),
            startY = 0f,
            endY = h * 0.56f
        ),
        size = Size(w, h * 0.58f)
    )

    // Sun glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF8D6), Color(0x55FFD166), Color.Transparent),
            center = Offset(w * 0.72f, h * 0.24f),
            radius = w * 0.22f
        ),
        radius = w * 0.22f,
        center = Offset(w * 0.72f, h * 0.24f)
    )

    // Soft clouds
    drawOval(
        color = Color(0x88FFFFFF),
        topLeft = Offset(w * 0.14f, h * 0.12f),
        size = Size(w * 0.26f, h * 0.08f)
    )
    drawOval(
        color = Color(0x66FFFFFF),
        topLeft = Offset(w * 0.44f, h * 0.16f),
        size = Size(w * 0.20f, h * 0.06f)
    )

    // 2. Distant Ridge Mountains
    val mountainPath = Path().apply {
        moveTo(0f, h * 0.56f)
        lineTo(w * 0.14f, h * 0.38f)
        lineTo(w * 0.29f, h * 0.49f)
        lineTo(w * 0.48f, h * 0.34f)
        lineTo(w * 0.68f, h * 0.50f)
        lineTo(w * 0.85f, h * 0.37f)
        lineTo(w, h * 0.47f)
        lineTo(w, h * 0.62f)
        lineTo(0f, h * 0.62f)
        close()
    }
    drawPath(
        path = mountainPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF2D4B63), Color(0xFF3E6A63)),
            startY = h * 0.34f,
            endY = h * 0.60f
        )
    )

    // 3. Rolling Battlefield Terrain (Bermuda-style sunlit grass & dirt path)
    val groundPath = Path().apply {
        moveTo(0f, h * 0.52f)
        quadraticTo(w * 0.30f, h * 0.46f, w * 0.58f, h * 0.54f)
        quadraticTo(w * 0.80f, h * 0.60f, w, h * 0.50f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(
        path = groundPath,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF7CB342),
                Color(0xFF9E9D24),
                Color(0xFF558B2F)
            ),
            startY = h * 0.48f,
            endY = h
        )
    )

    // Sunlit ridge highlight & dirt road
    val roadPath = Path().apply {
        moveTo(w * 0.42f, h)
        quadraticTo(w * 0.50f, h * 0.74f, w * 0.64f, h * 0.56f)
        lineTo(w * 0.69f, h * 0.56f)
        quadraticTo(w * 0.59f, h * 0.74f, w * 0.56f, h)
        close()
    }
    drawPath(path = roadPath, color = Color(0xFF9C7A4C))

    // 4. Stylized Pine Trees & Foliage
    drawPineTree(cx = w * 0.12f, baseY = h * 0.64f, treeHeight = h * 0.24f, leafColor = Color(0xFF1F5431))
    drawPineTree(cx = w * 0.21f, baseY = h * 0.60f, treeHeight = h * 0.19f, leafColor = Color(0xFF26673B))
    drawPineTree(cx = w * 0.88f, baseY = h * 0.62f, treeHeight = h * 0.26f, leafColor = Color(0xFF1B4B2B))
    drawPineTree(cx = w * 0.78f, baseY = h * 0.58f, treeHeight = h * 0.16f, leafColor = Color(0xFF2B7042))

    // Tactical cover crate & rock in foreground
    drawRoundRect(
        color = Color(0xFF4B5563),
        topLeft = Offset(w * 0.08f, h * 0.76f),
        size = Size(w * 0.11f, h * 0.10f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        color = Color(0xFF6B5335),
        topLeft = Offset(w * 0.77f, h * 0.74f),
        size = Size(w * 0.09f, h * 0.09f),
        cornerRadius = CornerRadius(3f, 3f)
    )

    // 5. Moving Tactical Silhouettes (for testing target contrast!)
    if (includeTargets) {
        val t1x = w * (0.28f + patrolProgress * 0.22f)
        val t1y = h * 0.62f
        drawTargetSilhouette(center = Offset(t1x, t1y), scale = h * 0.11f, jacketColor = Color(0xFF2A313D))

        val t2x = w * (0.76f - patrolProgress * 0.14f)
        val t2y = h * 0.56f
        drawTargetSilhouette(center = Offset(t2x, t2y), scale = h * 0.085f, jacketColor = Color(0xFF3E2723))
    }
}

private fun DrawScope.drawPineTree(
    cx: Float,
    baseY: Float,
    treeHeight: Float,
    leafColor: Color
) {
    // Trunk
    drawRect(
        color = Color(0xFF3E2723),
        topLeft = Offset(cx - treeHeight * 0.06f, baseY - treeHeight * 0.18f),
        size = Size(treeHeight * 0.12f, treeHeight * 0.20f)
    )
    // Crown layers
    val crown1 = Path().apply {
        moveTo(cx, baseY - treeHeight)
        lineTo(cx - treeHeight * 0.26f, baseY - treeHeight * 0.45f)
        lineTo(cx + treeHeight * 0.26f, baseY - treeHeight * 0.45f)
        close()
    }
    val crown2 = Path().apply {
        moveTo(cx, baseY - treeHeight * 0.72f)
        lineTo(cx - treeHeight * 0.34f, baseY - treeHeight * 0.18f)
        lineTo(cx + treeHeight * 0.34f, baseY - treeHeight * 0.18f)
        close()
    }
    drawPath(crown2, color = leafColor)
    drawPath(crown1, color = leafColor.copy(alpha = 0.92f))
}

private fun DrawScope.drawTargetSilhouette(
    center: Offset,
    scale: Float,
    jacketColor: Color
) {
    // Shadow
    drawOval(
        color = Color(0x55000000),
        topLeft = Offset(center.x - scale * 0.35f, center.y + scale * 0.42f),
        size = Size(scale * 0.7f, scale * 0.16f)
    )
    // Legs
    drawLine(
        color = Color(0xFF1B1F26),
        start = Offset(center.x - scale * 0.12f, center.y + scale * 0.15f),
        end = Offset(center.x - scale * 0.16f, center.y + scale * 0.48f),
        strokeWidth = scale * 0.11f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = Color(0xFF1B1F26),
        start = Offset(center.x + scale * 0.12f, center.y + scale * 0.15f),
        end = Offset(center.x + scale * 0.16f, center.y + scale * 0.48f),
        strokeWidth = scale * 0.11f,
        cap = StrokeCap.Round
    )
    // Torso
    drawRoundRect(
        color = jacketColor,
        topLeft = Offset(center.x - scale * 0.22f, center.y - scale * 0.22f),
        size = Size(scale * 0.44f, scale * 0.42f),
        cornerRadius = CornerRadius(scale * 0.1f, scale * 0.1f)
    )
    // Helmet/Head
    drawCircle(
        color = Color(0xFFD6A888),
        radius = scale * 0.16f,
        center = Offset(center.x, center.y - scale * 0.36f)
    )
    drawArc(
        color = Color(0xFF232B35),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(center.x - scale * 0.17f, center.y - scale * 0.54f),
        size = Size(scale * 0.34f, scale * 0.30f)
    )
}

private fun DrawScope.drawHitMarker(center: Offset) {
    val d = 12.dp.toPx()
    val gap = 4.dp.toPx()
    val color = Color(0xFFFF2E3B)
    val stroke = 2.dp.toPx()
    drawLine(color, Offset(center.x - d, center.y - d), Offset(center.x - gap, center.y - gap), stroke, StrokeCap.Round)
    drawLine(color, Offset(center.x + gap, center.y - gap), Offset(center.x + d, center.y - d), stroke, StrokeCap.Round)
    drawLine(color, Offset(center.x - d, center.y + d), Offset(center.x - gap, center.y + gap), stroke, StrokeCap.Round)
    drawLine(color, Offset(center.x + gap, center.y + gap), Offset(center.x + d, center.y + d), stroke, StrokeCap.Round)
}

fun DrawScope.drawCrosshair(config: CrosshairConfig, centerOverride: Offset? = null) {
    val c = centerOverride ?: Offset(size.width / 2f, size.height / 2f)
    val radius = (config.sizeDp / 2f).dp.toPx()
    val color = config.colorOption.color.copy(alpha = config.opacity)
    val stroke = 2.dp.toPx()

    when (config.style) {
        CrosshairStyle.DOT -> {
            drawCircle(color = Color.Black.copy(alpha = config.opacity * 0.5f), radius = (radius * 0.32f) + 1.5f, center = c)
            drawCircle(color = color, radius = radius * 0.28f, center = c)
        }
        CrosshairStyle.CLASSIC_CROSS -> {
            val gap = radius * 0.32f
            drawLine(color, Offset(c.x - radius, c.y), Offset(c.x - gap, c.y), stroke, StrokeCap.Round)
            drawLine(color, Offset(c.x + gap, c.y), Offset(c.x + radius, c.y), stroke, StrokeCap.Round)
            drawLine(color, Offset(c.x, c.y - radius), Offset(c.x, c.y - gap), stroke, StrokeCap.Round)
            drawLine(color, Offset(c.x, c.y + gap), Offset(c.x, c.y + radius), stroke, StrokeCap.Round)
            drawCircle(color = color, radius = 2.dp.toPx(), center = c)
        }
        CrosshairStyle.TACTICAL_CIRCLE -> {
            drawCircle(color = color, radius = radius * 0.78f, center = c, style = Stroke(width = stroke))
            drawCircle(color = color, radius = 2.5.dp.toPx(), center = c)
            val tick = radius * 0.35f
            drawLine(color, Offset(c.x - radius, c.y), Offset(c.x - radius + tick, c.y), stroke, StrokeCap.Round)
            drawLine(color, Offset(c.x + radius - tick, c.y), Offset(c.x + radius, c.y), stroke, StrokeCap.Round)
        }
        CrosshairStyle.TRIANGLE -> {
            val path = Path().apply {
                moveTo(c.x, c.y - radius * 0.55f)
                lineTo(c.x - radius * 0.55f, c.y + radius * 0.45f)
                lineTo(c.x, c.y + radius * 0.15f)
                lineTo(c.x + radius * 0.55f, c.y + radius * 0.45f)
                close()
            }
            drawPath(path, color = color, style = Stroke(width = stroke))
            drawCircle(color = color, radius = 2.dp.toPx(), center = c)
        }
    }
}
