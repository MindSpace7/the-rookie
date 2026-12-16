package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.window.Dialog
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember

private fun darkenColor(color: Color, factor: Float = 0.45f): Color = Color(
    red = (color.red * factor).coerceIn(0f, 1f),
    green = (color.green * factor).coerceIn(0f, 1f),
    blue = (color.blue * factor).coerceIn(0f, 1f),
    alpha = color.alpha
)

private fun lightenColor(color: Color, amount: Float = 0.16f): Color = Color(
    red = (color.red + (1f - color.red) * amount).coerceIn(0f, 1f),
    green = (color.green + (1f - color.green) * amount).coerceIn(0f, 1f),
    blue = (color.blue + (1f - color.blue) * amount).coerceIn(0f, 1f),
    alpha = color.alpha
)

/**
 * Reusable 3D tactile container with outer elevation shadow, extruded bottom 3D lip,
 * glossy top-to-bottom metallic gradient face, bevel highlights, and optional metallic embroidery stitching.
 */
@Composable
fun Surface3D(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp,
    topColor: Color = Surface3DTop,
    bottomColor: Color = Surface3DBottom,
    borderColor: Color = BorderColor,
    lipColor: Color = Color(0xFF06070B),
    lipDepth: Dp = 3.dp,
    elevation: Dp = 5.dp,
    glowColor: Color? = null,
    perspectiveTiltX: Float = 0f,
    metallicStitch: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val clickModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    val shadowSpot = glowColor ?: Color.Black
    Box(
        modifier = modifier
            .then(
                if (perspectiveTiltX != 0f) {
                    Modifier.graphicsLayer {
                        cameraDistance = 14f * density
                        rotationX = perspectiveTiltX
                    }
                } else Modifier
            )
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = shadowSpot,
                spotColor = shadowSpot
            )
            .drawBehind {
                val rPx = cornerRadius.toPx()
                val lipPx = lipDepth.toPx()
                if (lipPx > 0f) {
                    drawRoundRect(
                        color = lipColor,
                        topLeft = Offset(0f, lipPx * 0.65f),
                        size = Size(size.width, size.height),
                        cornerRadius = CornerRadius(rPx, rPx)
                    )
                }
            }
            .padding(bottom = lipDepth)
            .clip(shape)
            .then(clickModifier)
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(
                width = 1.1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        lightenColor(borderColor, 0.44f),
                        borderColor,
                        darkenColor(borderColor, 0.42f)
                    )
                ),
                shape = shape
            )
            .drawBehind {
                // Specular top inner rim sheen + diagonal metallic highlight + bottom inner shade
                val rPx = cornerRadius.toPx()
                val rHalf = (rPx * 0.55f).coerceAtMost(size.width * 0.25f)
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.White.copy(alpha = 0.09f), Color.Transparent, Color.Black.copy(alpha = 0.20f)),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height)
                    )
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.30f),
                    start = Offset(rHalf, 1.5f),
                    end = Offset(size.width - rHalf, 1.5f),
                    strokeWidth = 1.8f
                )
                drawLine(
                    color = Color.Black.copy(alpha = 0.44f),
                    start = Offset(rHalf, size.height - 1.2f),
                    end = Offset(size.width - rHalf, size.height - 1.2f),
                    strokeWidth = 1.5f
                )
                if (metallicStitch && size.width > 24f && size.height > 20f) {
                    val inset = 3.dp.toPx()
                    val innerR = (rPx - inset).coerceAtLeast(2f)
                    drawRoundRect(
                        color = lightenColor(borderColor, 0.45f).copy(alpha = 0.36f),
                        topLeft = Offset(inset, inset),
                        size = Size((size.width - inset * 2f).coerceAtLeast(4f), (size.height - inset * 2f).coerceAtLeast(4f)),
                        cornerRadius = CornerRadius(innerR, innerR),
                        style = Stroke(
                            width = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 3.5.dp.toPx()), 0f)
                        )
                    )
                }
            },
        content = content
    )
}

/**
 * Recessed 3D groove track with convex glossy fill bar and specular top sheen.
 */
@Composable
fun ProgressBar3D(
    progress: Float,
    fillColors: List<Color>,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
    cornerRadius: Dp = 4.dp,
    trackColor: Color = TrackGrooveDark
) {
    val ratio = progress.coerceIn(0f, 1f)
    val shape = RoundedCornerShape(cornerRadius)
    val safeColors = when {
        fillColors.isEmpty() -> listOf(AccentLime, darkenColor(AccentLime, 0.65f))
        fillColors.size == 1 -> listOf(lightenColor(fillColors[0], 0.25f), fillColors[0], darkenColor(fillColors[0], 0.65f))
        else -> fillColors
    }
    Box(
        modifier = modifier
            .height(height)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(trackColor, TrackGrooveLight)))
            .border(0.75.dp, Color(0x33FFFFFF), shape)
            .drawBehind {
                drawLine(
                    color = Color.Black.copy(alpha = 0.65f),
                    start = Offset(0f, 1f),
                    end = Offset(size.width, 1f),
                    strokeWidth = 1.6f
                )
            }
    ) {
        if (ratio > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(ratio)
                    .clip(shape)
                    .background(Brush.horizontalGradient(safeColors))
                    .drawBehind {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.White.copy(alpha = 0.42f), Color.Transparent, Color.Black.copy(alpha = 0.30f))
                            )
                        )
                    }
            )
        }
    }
}

/**
 * 3D Segmented Stat Progress Bar displaying baseline capability + per-year stat growth blocks
 * with convex beveled highlights, crisp dividers, and recessed groove track.
 */
@Composable
fun YearlySegmentedBar3D(
    baseRatio: Float,
    yearlySegments: List<Pair<Float, Color>>,
    bonusRatio: Float = 0f,
    baseColors: List<Color>,
    modifier: Modifier = Modifier,
    height: Dp = 11.dp,
    cornerRadius: Dp = 5.dp,
    trackColor: Color = TrackGrooveDark
) {
    val shape = RoundedCornerShape(cornerRadius)
    val safeBaseColors = when {
        baseColors.isEmpty() -> listOf(AccentAmberOrGold(AccentGold), darkenColor(AccentGold, 0.65f))
        baseColors.size == 1 -> listOf(lightenColor(baseColors[0], 0.25f), baseColors[0], darkenColor(baseColors[0], 0.65f))
        else -> baseColors
    }
    val safeBase = baseRatio.coerceIn(0f, 1f)
    var remaining = (1f - safeBase).coerceAtLeast(0f)
    val clampedSegments = yearlySegments.mapNotNull { (r, col) ->
        if (r <= 0f || remaining <= 0f) null
        else {
            val take = r.coerceAtMost(remaining)
            remaining -= take
            take to col
        }
    }
    val clampedBonus = bonusRatio.coerceIn(0f, remaining)

    Box(
        modifier = modifier
            .height(height)
            .shadow(3.dp, shape, spotColor = Color.Black)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(trackColor, TrackGrooveLight)))
            .border(0.9.dp, Color(0x3DFFFFFF), shape)
            .drawBehind {
                drawLine(
                    color = Color.Black.copy(alpha = 0.70f),
                    start = Offset(0f, 1.2f),
                    end = Offset(size.width, 1.2f),
                    strokeWidth = 1.8f
                )
            }
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (safeBase > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(safeBase)
                        .background(Brush.horizontalGradient(safeBaseColors))
                        .drawBehind {
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color.White.copy(alpha = 0.40f), Color.Transparent, Color.Black.copy(alpha = 0.34f))
                                )
                            )
                        }
                )
            }
            clampedSegments.forEach { (segWeight, segColor) ->
                // 3D etched seam notch between segments
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.5.dp)
                        .background(Color(0xCC05070B))
                )
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(segWeight)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    lightenColor(segColor, 0.35f),
                                    segColor,
                                    darkenColor(segColor, 0.55f)
                                )
                            )
                        )
                        .drawBehind {
                            drawLine(
                                color = Color.White.copy(alpha = 0.58f),
                                start = Offset(0f, 1.5f),
                                end = Offset(size.width, 1.5f),
                                strokeWidth = 1.5f
                            )
                        }
                )
            }
            if (clampedBonus > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.dp)
                        .background(Color(0x9905070B))
                )
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(clampedBonus)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xCC7DD3FC), Color(0x990284C7))
                            )
                        )
                )
            }
            val totalUsed = safeBase + clampedSegments.sumOf { it.first.toDouble() }.toFloat() + clampedBonus
            val emptyWeight = (1f - totalUsed).coerceAtLeast(0f)
            if (emptyWeight > 0.001f) {
                Spacer(modifier = Modifier.weight(emptyWeight))
            }
        }
    }
}

private fun AccentAmberOrGold(c: Color): Color = c

@Composable
fun FullScreenModalOverlay(
    backgroundColor: Color = Color(0xF5070A10),
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = backgroundColor
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 3D volumetric stadium spotlight backdrop + diagonal metallic sheen
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF0A1220), Color(0xFF060910), Color(0xFF030508))
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x2238BDF8), Color(0x0A1D4ED8), Color.Transparent),
                        center = Offset(size.width * 0.22f, size.height * 0.10f),
                        radius = size.width * 0.72f
                    ),
                    radius = size.width * 0.72f,
                    center = Offset(size.width * 0.22f, size.height * 0.10f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x1AB4F51E), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.24f),
                        radius = size.width * 0.58f
                    ),
                    radius = size.width * 0.58f,
                    center = Offset(size.width * 0.85f, size.height * 0.24f)
                )
            }
            // Consumes unhandled backdrop touches without creating a clickable semantics node that merges descendants
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                awaitPointerEvent().changes.forEach { it.consume() }
                            }
                        }
                    }
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 520.dp),
                    content = content
                )
            }
        }
    }
}

@Composable
fun SectionBox(
    modifier: Modifier = Modifier,
    borderColor: Color = BorderColor,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface3D(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 14.dp,
        topColor = Color(0xFF1F2638),
        bottomColor = Color(0xFF0E121B),
        borderColor = borderColor,
        lipColor = Color(0xFF05070B),
        lipDepth = 3.dp,
        elevation = 7.dp,
        metallicStitch = true
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x1638BDF8), Color.Transparent),
                        center = Offset(size.width * 0.14f, 0f),
                        radius = size.width * 0.52f
                    ),
                    radius = size.width * 0.52f,
                    center = Offset(size.width * 0.14f, 0f)
                )
            }
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp), content = content)
        }
    }
}

@Composable
fun <T> SubTabsBar(
    tabs: List<Pair<T, String>>,
    selected: T,
    badgeKeys: Set<T> = emptySet(),
    onSelect: (T) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, spotColor = Color.Black)
            .background(Brush.verticalGradient(listOf(Color(0xFF111622), Color(0xFF090C13))))
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { (key, label) ->
                    val isSel = key == selected
                    val hasBadge = key in badgeKeys
                    val shape = RoundedCornerShape(10.dp)
                    val lipColor = if (isSel) Color(0xFF476407) else Color(0xFF05070B)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .graphicsLayer {
                                cameraDistance = 14f * density
                                rotationX = if (isSel) -3f else 0f
                                translationY = if (isSel) -1.5.dp.toPx() else 0f
                            }
                            .shadow(
                                elevation = if (isSel) 7.dp else 2.dp,
                                shape = shape,
                                spotColor = if (isSel) AccentLime else Color.Black
                            )
                            .drawBehind {
                                val rPx = 10.dp.toPx()
                                val lipPx = if (isSel) 3.dp.toPx() else 2.dp.toPx()
                                drawRoundRect(
                                    color = lipColor,
                                    topLeft = Offset(0f, lipPx * 0.65f),
                                    size = Size(size.width, size.height),
                                    cornerRadius = CornerRadius(rPx, rPx)
                                )
                            }
                            .padding(bottom = if (isSel) 3.dp else 2.dp)
                            .clip(shape)
                            .clickable { onSelect(key) }
                            .background(
                                if (isSel) {
                                    Brush.verticalGradient(listOf(Color(0xFF2D3C17), Color(0xFF151E0B)))
                                } else {
                                    Brush.verticalGradient(listOf(Color(0xFF1C2130), Color(0xFF10131C)))
                                }
                            )
                            .border(
                                width = 1.dp,
                                brush = Brush.verticalGradient(
                                    if (isSel) {
                                        listOf(Color(0xFFE4FF8A), AccentLime, Color(0xFF537808))
                                    } else {
                                        listOf(Color(0xFF2E364D), Color(0xFF1E2434), Color(0xFF0E121B))
                                    }
                                ),
                                shape = shape
                            )
                            .drawBehind {
                                drawLine(
                                    color = Color.White.copy(alpha = if (isSel) 0.28f else 0.14f),
                                    start = Offset(6.dp.toPx(), 1.5f),
                                    end = Offset(size.width - 6.dp.toPx(), 1.5f),
                                    strokeWidth = 1.5f
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 5.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSel) FontWeight.Black else FontWeight.Bold,
                                    color = if (isSel) AccentLime else TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (hasBadge) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(AccentRed)
                                    )
                                }
                            }
                            Spacer(Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.55f)
                                    .height(2.5.dp)
                                    .background(if (isSel) AccentLime else Color.Transparent, RoundedCornerShape(2.dp))
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = BorderColor)
        }
    }
}

@Composable
fun GradeBadge(grade: String) {
    val bg = when (grade) {
        "SS", "레전드" -> GradeSS
        "S", "플래티넘" -> GradeS
        "A", "골드" -> Color(0xFFF59E0B)
        "B", "실버" -> Color(0xFF94A3B8)
        "브론즈" -> Color(0xFFCD7F32)
        else -> GradeC
    }
    val isKorean = grade.any { it.code in 0xAC00..0xD7A3 }
    val shape = RoundedCornerShape(6.dp)
    val fontSizeSp = if (isKorean && grade.length >= 4) 8.sp else if (isKorean) 9.sp else 10.sp
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = if (isKorean) 40.dp else 30.dp)
            .height(21.dp)
            .shadow(5.dp, shape, spotColor = bg)
            .drawBehind {
                val rPx = 6.dp.toPx()
                val faceH = (size.height - 2.dp.toPx()).coerceAtLeast(1f)
                drawRoundRect(
                    color = darkenColor(bg, 0.30f),
                    topLeft = Offset(0f, 2.dp.toPx()),
                    size = Size(size.width, faceH),
                    cornerRadius = CornerRadius(rPx, rPx)
                )
            }
            .padding(bottom = 2.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxHeight()
                .clip(shape)
                .background(Brush.verticalGradient(listOf(lightenColor(bg, 0.42f), bg, darkenColor(bg, 0.54f))))
                .border(1.dp, Color.White.copy(alpha = 0.65f), shape)
                .drawBehind {
                    drawLine(
                        color = Color.White.copy(alpha = 0.60f),
                        start = Offset(2f, 1.2f),
                        end = Offset(size.width - 2f, 1.2f),
                        strokeWidth = 1.3f
                    )
                }
                .padding(horizontal = if (isKorean) 5.dp else 4.dp)
        ) {
            Text(
                text = grade,
                style = TextStyle(
                    color = BgMain,
                    fontSize = fontSizeSp,
                    lineHeight = fontSizeSp,
                    fontFamily = if (isKorean) androidx.compose.ui.text.font.FontFamily.Default else SportsSerifFontFamily,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                ),
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

@Composable
fun PrimaryLimeButton(
    text: String,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(11.dp)
    val lipColor = if (enabled) Color(0xFF5A8008) else Color(0xFF283509)
    val faceBrush = if (enabled) {
        Brush.verticalGradient(listOf(Color(0xFFD6FF47), AccentLime, Color(0xFF8CC910)))
    } else {
        Brush.verticalGradient(listOf(AccentLime.copy(alpha = 0.35f), AccentLime.copy(alpha = 0.25f)))
    }
    Box(
        propagateMinConstraints = true,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .shadow(if (enabled) 6.dp else 1.dp, shape, spotColor = AccentLime.copy(alpha = 0.45f))
            .drawBehind {
                drawRoundRect(
                    color = lipColor,
                    topLeft = Offset(0f, 3.dp.toPx()),
                    size = Size(size.width, size.height - 1.dp.toPx()),
                    cornerRadius = CornerRadius(11.dp.toPx(), 11.dp.toPx())
                )
            }
            .padding(bottom = 3.dp)
            .clip(shape)
            .background(faceBrush)
            .border(1.dp, if (enabled) Color(0xFFEFFF9E) else Color(0x33FFFFFF), shape)
    ) {
        Button(
            onClick = onClick,
            enabled = enabled,
            shape = shape,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                contentColor = BgMain,
                disabledContainerColor = Color.Transparent,
                disabledContentColor = BgMain.copy(alpha = 0.65f)
            ),
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Text(
                text = text,
                fontSize = 12.5.sp,
                lineHeight = 15.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SecondaryDarkButton(
    text: String,
    active: Boolean = false,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(11.dp)
    val lipColor = if (active) Color(0xFF4B6B08) else Color(0xFF0A0C12)
    val borderCol = if (active) AccentLime else Color(0xFF394159)
    val faceBrush = if (active) {
        Brush.verticalGradient(listOf(Color(0xFF283516), Color(0xFF18200D)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFF2B3143), Color(0xFF191D28)))
    }
    Box(
        propagateMinConstraints = true,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .shadow(4.dp, shape, spotColor = Color.Black)
            .drawBehind {
                drawRoundRect(
                    color = lipColor,
                    topLeft = Offset(0f, 3.dp.toPx()),
                    size = Size(size.width, size.height - 1.dp.toPx()),
                    cornerRadius = CornerRadius(11.dp.toPx(), 11.dp.toPx())
                )
            }
            .padding(bottom = 3.dp)
            .clip(shape)
            .background(faceBrush)
            .border(1.dp, borderCol, shape)
    ) {
        OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            shape = shape,
            border = null,
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.Transparent,
                contentColor = if (active) AccentLime else Color.White
            ),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp)
        ) {
            Text(
                text = text,
                fontSize = 11.5.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun FilterChipPill(
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface3D(
        modifier = modifier.minimumInteractiveComponentSize(),
        cornerRadius = 16.dp,
        topColor = if (active) Color(0xFF2B3B12) else Color(0xFF222736),
        bottomColor = if (active) Color(0xFF18220A) else Color(0xFF13161F),
        borderColor = if (active) AccentLime else BorderColor,
        lipColor = if (active) Color(0xFF476407) else Color(0xFF07090E),
        lipDepth = 2.dp,
        elevation = if (active) 4.dp else 2.dp,
        onClick = onClick
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (active) AccentLime else TextSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ToastBanner(message: String?, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = message != null,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
        modifier = modifier
    ) {
        Surface3D(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 11.dp,
            topColor = Color(0xFF202636),
            bottomColor = Color(0xFF10131C),
            borderColor = AccentLime,
            lipColor = Color(0xFF476407),
            lipDepth = 3.dp,
            elevation = 8.dp
        ) {
            Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text(
                    text = message.orEmpty(),
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun MajorEventPopupDialog(
    alert: com.example.data.MajorEventAlert,
    remainingCount: Int,
    onDismiss: () -> Unit
) {
    val accent = Color(alert.accentHex)
    val scaleAnim = remember(alert.id) { Animatable(0.84f) }
    val tiltAnim = remember(alert.id) { Animatable(-14f) }
    LaunchedEffect(alert.id) {
        scaleAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
        )
    }
    LaunchedEffect(alert.id) {
        tiltAnim.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    cameraDistance = 16f * density
                    scaleX = scaleAnim.value
                    scaleY = scaleAnim.value
                    rotationX = tiltAnim.value
                }
                .testTag("major_event_popup_dialog")
        ) {
            Surface3D(
                cornerRadius = 18.dp,
                topColor = Color(0xFF1E2538),
                bottomColor = Color(0xFF0C101A),
                borderColor = accent.copy(alpha = 0.85f),
                lipColor = darkenColor(accent, 0.35f),
                lipDepth = 5.dp,
                elevation = 14.dp,
                glowColor = accent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Volumetric stadium spotlight & bevel highlight background
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(accent.copy(alpha = 0.24f), Color.Transparent),
                                center = Offset(size.width * 0.5f, 38.dp.toPx()),
                                radius = size.width * 0.65f
                            ),
                            center = Offset(size.width * 0.5f, 38.dp.toPx()),
                            radius = size.width * 0.65f
                        )
                        drawLine(
                            color = Color.White.copy(alpha = 0.14f),
                            start = Offset(0f, size.height * 0.25f),
                            end = Offset(size.width, 0f),
                            strokeWidth = 2.2f
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // 3D Orb Emblem
                        Surface3D(
                            cornerRadius = 28.dp,
                            topColor = accent.copy(alpha = 0.30f),
                            bottomColor = Color(0xFF0B0F1A),
                            borderColor = accent,
                            lipColor = darkenColor(accent, 0.40f),
                            lipDepth = 3.dp,
                            elevation = 8.dp,
                            glowColor = accent
                        ) {
                            Box(
                                modifier = Modifier.size(56.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = alert.emoji, fontSize = 26.sp)
                            }
                        }

                        // Category Badge Pill
                        Surface3D(
                            cornerRadius = 12.dp,
                            topColor = accent.copy(alpha = 0.24f),
                            bottomColor = Color(0xFF0A0D16),
                            borderColor = accent.copy(alpha = 0.75f),
                            lipDepth = 1.5.dp,
                            elevation = 3.dp
                        ) {
                            Text(
                                text = alert.category,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Black,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }

                        Text(
                            text = alert.title,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            lineHeight = 22.sp
                        )

                        Surface3D(
                            cornerRadius = 11.dp,
                            topColor = Color(0xFF131927),
                            bottomColor = Color(0xFF090C13),
                            borderColor = Color(0xFF283349),
                            lipDepth = 2.dp,
                            elevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = alert.message,
                                fontSize = 12.5.sp,
                                color = Color(0xFFE2E8F0),
                                lineHeight = 18.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }

                        Spacer(Modifier.height(2.dp))
                        PrimaryLimeButton(
                            text = if (remainingCount > 0) "확인 (다음 알림 ${remainingCount}건)" else "확인",
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("major_event_popup_confirm"),
                            onClick = onDismiss
                        )
                    }
                }
            }
        }
    }
}

