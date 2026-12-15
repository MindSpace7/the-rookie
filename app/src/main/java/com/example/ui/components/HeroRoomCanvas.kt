package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCatalog
import com.example.data.RadarAxis
import com.example.ui.theme.AccentLime
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OutfitFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HeroRoomCanvas(
    isPro: Boolean,
    isDay: Boolean,
    role: String,
    pos: String,
    condition: Int,
    teamColor: Color? = null,
    jerseyNumber: Int = 7,
    teamCode: String = "",
    ovr: Int = 55,
    powerStat: Int = 50,
    weatherTopColor: Color? = null,
    weatherBottomColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "hero_breath")
    val breath by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "breath_phase"
    )
    val textMeasurer = rememberTextMeasurer()

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val isPitcher = role == "pitcher"
        val cx = w * 0.48f
        val cy = h * 0.56f + sin(breath) * (h * 0.01f)
        val armSwayDeg = (sin(breath * 0.8f) * 2.2f)
        val clubPrimary = teamColor ?: Color(0xFF2563EB)
        val bulkScale = (0.96f + ((powerStat - 50) / 100f) * 0.26f).coerceIn(0.96f, 1.24f)

        // 1. v14 Weather & venue sky gradient backdrop
        val skyTop = weatherTopColor ?: if (isDay) Color(0xFF131B2A) else Color(0xFF0E1420)
        val skyBot = weatherBottomColor ?: if (isDay) Color(0xFF090C12) else Color(0xFF07090D)
        val skyMid = Color(
            red = (skyTop.red * 0.55f + skyBot.red * 0.45f),
            green = (skyTop.green * 0.55f + skyBot.green * 0.45f),
            blue = (skyTop.blue * 0.55f + skyBot.blue * 0.45f),
            alpha = 1f
        )
        drawRect(
            brush = Brush.verticalGradient(listOf(skyTop, skyMid, skyBot))
        )

        // Soft stadium silhouette arc across background
        val arcPath = Path().apply {
            moveTo(0f, h * 0.72f)
            quadraticTo(w * 0.5f, h * 0.40f, w, h * 0.72f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = arcPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0x18FFFFFF), Color(0x28000000)),
                startY = h * 0.40f,
                endY = h
            )
        )

        // Soft ambient rim spotlight behind player
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    clubPrimary.copy(alpha = 0.28f),
                    Color.Transparent
                ),
                center = Offset(cx, h * 0.48f),
                radius = w * 0.46f
            )
        )

        // Arena turf/mound stage disc under the player
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF1E3A2F).copy(alpha = 0.78f),
                    Color(0xFF0D1B17).copy(alpha = 0.45f),
                    Color.Transparent
                ),
                center = Offset(cx, h * 0.87f),
                radius = w * 0.36f
            ),
            topLeft = Offset(cx - w * 0.34f, h * 0.79f),
            size = Size(w * 0.68f, h * 0.17f)
        )
        drawOval(
            color = clubPrimary.copy(alpha = 0.24f),
            topLeft = Offset(cx - w * 0.22f * bulkScale, h * 0.835f),
            size = Size(w * 0.44f * bulkScale, h * 0.085f),
            style = Stroke(width = 1.6f)
        )

        // Dynamic Superstar Aura (OVR >= 75: Blue glow, OVR >= 88: Golden glow)
        if (ovr >= 75) {
            val auraAlpha = ((ovr - 70) / 25f).coerceIn(0.18f, 0.62f) + (sin(breath) * 0.06f)
            val auraColor = if (ovr >= 88) Color(0xFFF59E0B) else Color(0xFF3B82F6)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(auraColor.copy(alpha = auraAlpha), Color.Transparent),
                    center = Offset(cx, cy - h * 0.05f),
                    radius = h * 0.50f
                ),
                radius = h * 0.50f,
                center = Offset(cx, cy - h * 0.05f)
            )
        }

        // Ground contact drop shadow
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xB8000000), Color.Transparent),
                center = Offset(cx, h * 0.90f),
                radius = w * 0.16f * bulkScale
            ),
            topLeft = Offset(cx - w * 0.14f * bulkScale, h * 0.86f),
            size = Size(w * 0.28f * bulkScale, h * 0.075f)
        )

        // 2. Stylized 2.5D character with power-linked torso bulk scaling
        val sleeveTop = if (isPro) clubPrimary else Color(0xFFEBE5D8)
        val sleeveBottom = if (isPro) Color(0xFF0F172A) else Color(0xFFB8AFA0)
        val armW = w * 0.046f * (0.95f + (bulkScale - 0.9f) * 0.4f)
        val armH = h * 0.23f
        val shoulderOffset = w * 0.096f * bulkScale
        val armTopY = cy + h * 0.055f

        // Left arm + leather glove
        withTransform({
            translate(left = cx - shoulderOffset, top = armTopY)
            rotate(degrees = armSwayDeg, pivot = Offset.Zero)
        }) {
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(sleeveTop, sleeveBottom), startY = -h * 0.02f, endY = armH),
                topLeft = Offset(-armW / 2f, -h * 0.02f),
                size = Size(armW, armH),
                cornerRadius = CornerRadius(18f, 18f)
            )
            val glvRx = w * 0.032f
            val glvRy = h * 0.058f
            val glvCy = armH - h * 0.005f
            rotate(degrees = -12f, pivot = Offset(0f, glvCy)) {
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFD97706), Color(0xFF92400E), Color(0xFF451A03)),
                        center = Offset(-glvRx * 0.2f, glvCy - glvRy * 0.15f),
                        radius = glvRy * 1.15f
                    ),
                    topLeft = Offset(-glvRx, glvCy - glvRy),
                    size = Size(glvRx * 2f, glvRy * 2f)
                )
                drawOval(
                    color = Color(0xFFFBBF24),
                    topLeft = Offset(-glvRx, glvCy - glvRy),
                    size = Size(glvRx * 2f, glvRy * 2f),
                    style = Stroke(width = 2f)
                )
            }
        }

        // Right arm + Bat (batter) or Stitched Ball (pitcher)
        withTransform({
            translate(left = cx + shoulderOffset, top = armTopY)
            rotate(degrees = -armSwayDeg, pivot = Offset.Zero)
        }) {
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(sleeveTop, sleeveBottom), startY = -h * 0.02f, endY = armH),
                topLeft = Offset(-armW / 2f, -h * 0.02f),
                size = Size(armW, armH),
                cornerRadius = CornerRadius(18f, 18f)
            )

            val handY = armH - h * 0.015f
            if (!isPitcher) {
                withTransform({
                    translate(left = w * 0.012f, top = handY)
                    rotate(degrees = -27f + sin(breath) * 1.8f, pivot = Offset.Zero)
                }) {
                    val batLen = h * 0.30f
                    val batPath = Path().apply {
                        moveTo(-w * 0.007f, h * 0.02f)
                        lineTo(-w * 0.015f, -batLen)
                        quadraticTo(0f, -batLen - h * 0.022f, w * 0.015f, -batLen)
                        lineTo(w * 0.007f, h * 0.02f)
                        close()
                    }
                    drawPath(
                        batPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFFFBBF24), Color(0xFFD97706), Color(0xFF78350F)),
                            startY = -batLen,
                            endY = h * 0.02f
                        )
                    )
                }
            } else {
                val ballR = w * 0.021f
                val ballCenter = Offset(w * 0.006f, handY + h * 0.01f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, Color(0xFF9CA3AF)),
                        center = Offset(ballCenter.x - ballR * 0.25f, ballCenter.y - ballR * 0.25f),
                        radius = ballR * 1.15f
                    ),
                    radius = ballR,
                    center = ballCenter
                )
                drawArc(
                    color = Color(0xFFDC2626),
                    startAngle = -45f,
                    sweepAngle = 90f,
                    useCenter = false,
                    topLeft = Offset(ballCenter.x - ballR * 0.85f, ballCenter.y - ballR * 0.65f),
                    size = Size(ballR * 1.3f, ballR * 1.3f),
                    style = Stroke(width = 2f)
                )
            }
        }

        // Torso with power-scaled width & clean club placket (no jersey # on chest)
        val torsoW = w * 0.175f * bulkScale
        val torsoH = h * 0.36f
        val torsoLeft = cx - torsoW / 2f
        val torsoTop = cy - h * 0.018f
        drawRoundRect(
            brush = Brush.radialGradient(
                colors = if (isPro) {
                    listOf(clubPrimary, Color(0xFF1E293B), Color(0xFF090D16))
                } else {
                    listOf(Color.White, Color(0xFFDCD3C4), Color(0xFF8C8273))
                },
                center = Offset(cx - torsoW * 0.16f, torsoTop + torsoH * 0.2f),
                radius = torsoH * 0.85f
            ),
            topLeft = Offset(torsoLeft, torsoTop),
            size = Size(torsoW, torsoH),
            cornerRadius = CornerRadius(30f, 30f)
        )
        drawRoundRect(
            color = if (isPro) Color(0x73B4F51E) else (teamColor?.copy(alpha = 0.65f) ?: Color(0x59FFFFFF)),
            topLeft = Offset(torsoLeft, torsoTop),
            size = Size(torsoW, torsoH),
            cornerRadius = CornerRadius(30f, 30f),
            style = Stroke(width = 2.2f)
        )

        // Subtle center placket + buttons
        drawLine(
            color = if (isPro) Color(0x40FFFFFF) else Color(0x330F172A),
            start = Offset(cx, torsoTop + 6f),
            end = Offset(cx, torsoTop + torsoH - 4f),
            strokeWidth = 2f
        )
        listOf(0.28f, 0.50f, 0.72f).forEach { frac ->
            drawCircle(
                color = if (isPro) Color.White.copy(alpha = 0.65f) else Color(0xFF334155),
                radius = 2f,
                center = Offset(cx, torsoTop + torsoH * frac)
            )
        }

        // Club emblem text on left chest (no #jerseyNumber)
        val displayCode = teamCode.ifBlank { if (isPro) "PRO" else "" }.take(3)
        if (displayCode.isNotEmpty()) {
            val codeTxt = textMeasurer.measure(
                displayCode,
                TextStyle(
                    color = if (isPro) Color.White else (teamColor ?: Color(0xFF1E293B)),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = OutfitFontFamily
                )
            )
            drawText(
                codeTxt,
                topLeft = Offset(
                    cx - torsoW * 0.25f - codeTxt.size.width / 2f,
                    torsoTop + torsoH * 0.26f
                )
            )
        }

        if (!isPro) {
            val collar = Path().apply {
                moveTo(cx - torsoW * 0.18f, torsoTop)
                lineTo(cx, torsoTop + h * 0.055f)
                lineTo(cx + torsoW * 0.18f, torsoTop)
                close()
            }
            drawPath(collar, color = teamColor ?: Color(0xFF1E293B))
        }

        // 3D Neck + chin shadow
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFEAB392), Color(0xFFB87D5C))),
            topLeft = Offset(cx - w * 0.021f, torsoTop - h * 0.068f),
            size = Size(w * 0.042f, h * 0.075f)
        )

        // 3D Head with radial skin shading + cheek highlight
        val headRx = w * 0.062f
        val headRy = h * 0.125f
        val headCy = cy - h * 0.195f
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFE7D4), Color(0xFFF2C1A2), Color(0xFFCF9A7A), Color(0xFFA87456)),
                center = Offset(cx - headRx * 0.32f, headCy - headRy * 0.22f),
                radius = headRy * 1.18f
            ),
            topLeft = Offset(cx - headRx, headCy - headRy),
            size = Size(headRx * 2f, headRy * 2f)
        )
        drawOval(
            color = Color(0x40FFFFFF),
            topLeft = Offset(cx - headRx * 0.56f, headCy + headRy * 0.06f),
            size = Size(headRx * 0.42f, headRy * 0.22f)
        )

        // Pro Cap or High School volumetric hair
        if (isPro) {
            drawArc(
                brush = Brush.radialGradient(
                    colors = listOf(clubPrimary, Color(0xFF0F172A)),
                    center = Offset(cx - headRx * 0.25f, headCy - headRy * 0.7f),
                    radius = headRx * 1.2f
                ),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - headRx * 1.05f, headCy - headRy * 1.24f),
                size = Size(headRx * 2.1f, headRy * 1.3f)
            )
            drawArc(
                color = Color(0xFF090D16),
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - headRx * 1.12f, headCy - headRy * 0.75f),
                size = Size(headRx * 2.24f, headRy * 0.44f)
            )
            val rBadge = textMeasurer.measure(
                teamCode.take(2).ifBlank { "R" },
                TextStyle(color = AccentLime, fontSize = 8.5.sp, fontWeight = FontWeight.Black, fontFamily = OutfitFontFamily)
            )
            drawText(rBadge, topLeft = Offset(cx - rBadge.size.width / 2f, headCy - headRy * 1.02f))
        } else {
            drawArc(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF3F3F46), Color(0xFF09090B)),
                    center = Offset(cx - headRx * 0.2f, headCy - headRy * 0.72f),
                    radius = headRx * 1.2f
                ),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - headRx * 1.08f, headCy - headRy * 1.22f),
                size = Size(headRx * 2.16f, headRy * 1.4f)
            )
            val bangs = Path().apply {
                moveTo(cx - headRx * 1.04f, headCy - headRy * 0.42f)
                quadraticTo(cx - headRx * 0.38f, headCy - headRy * 0.08f, cx - headRx * 0.08f, headCy - headRy * 0.44f)
                quadraticTo(cx + headRx * 0.38f, headCy - headRy * 0.12f, cx + headRx * 1.04f, headCy - headRy * 0.42f)
                lineTo(cx + headRx * 0.96f, headCy - headRy * 0.85f)
                lineTo(cx - headRx * 0.96f, headCy - headRy * 0.85f)
                close()
            }
            drawPath(bangs, color = Color(0xFF18181B))
        }

        // Eyebrows, eyes + white catchlights
        val eyeOffsetX = headRx * 0.41f
        val eyeY = headCy + headRy * 0.06f
        drawRect(
            color = Color(0xFF111827),
            topLeft = Offset(cx - eyeOffsetX - headRx * 0.18f, headCy - headRy * 0.17f),
            size = Size(headRx * 0.36f, 3.2f)
        )
        drawRect(
            color = Color(0xFF111827),
            topLeft = Offset(cx + eyeOffsetX - headRx * 0.18f, headCy - headRy * 0.17f),
            size = Size(headRx * 0.36f, 3.2f)
        )
        drawCircle(color = Color(0xFF111827), radius = 4f, center = Offset(cx - eyeOffsetX, eyeY))
        drawCircle(color = Color(0xFF111827), radius = 4f, center = Offset(cx + eyeOffsetX, eyeY))
        drawCircle(color = Color.White, radius = 1.5f, center = Offset(cx - eyeOffsetX - 1.2f, eyeY - 1.2f))
        drawCircle(color = Color.White, radius = 1.5f, center = Offset(cx + eyeOffsetX - 1.2f, eyeY - 1.2f))

        // Glasses when high schooler
        if (!isPro) {
            val gW = headRx * 0.56f
            val gH = headRy * 0.32f
            val gTop = eyeY - gH / 2f
            drawRect(
                color = Color(0xE01E293B),
                topLeft = Offset(cx - eyeOffsetX - gW / 2f, gTop),
                size = Size(gW, gH),
                style = Stroke(width = 2.5f)
            )
            drawRect(
                color = Color(0xE01E293B),
                topLeft = Offset(cx + eyeOffsetX - gW / 2f, gTop),
                size = Size(gW, gH),
                style = Stroke(width = 2.5f)
            )
            drawLine(
                color = Color(0xE01E293B),
                start = Offset(cx - eyeOffsetX + gW / 2f, eyeY),
                end = Offset(cx + eyeOffsetX - gW / 2f, eyeY),
                strokeWidth = 2.5f
            )
        }

        // Mouth expression
        val mouthY = headCy + headRy * 0.48f
        if (condition >= 70) {
            drawArc(
                color = Color(0xFF9A5B42),
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - headRx * 0.22f, mouthY - 5f),
                size = Size(headRx * 0.44f, 10f),
                style = Stroke(width = 2.4f, cap = StrokeCap.Round)
            )
        } else {
            drawLine(
                color = Color(0xFF9A5B42),
                start = Offset(cx - headRx * 0.18f, mouthY),
                end = Offset(cx + headRx * 0.18f, mouthY),
                strokeWidth = 2.4f
            )
        }
    }
}

@Composable
fun RadarChart(
    axes: List<RadarAxis>,
    ovr: Int,
    modifier: Modifier = Modifier,
    showOvrCenter: Boolean = true
) {
    val textMeasurer = rememberTextMeasurer()
    Canvas(modifier = modifier.size(88.dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f + 2f
        val maxR = size.minDimension * 0.30f

        fun point(idx: Int, ratio: Float): Offset {
            val angle = (-90.0 + idx * 72.0) * PI / 180.0
            return Offset(
                x = cx + (maxR * ratio * cos(angle)).toFloat(),
                y = cy + (maxR * ratio * sin(angle)).toFloat()
            )
        }

        val outerPath = Path().apply {
            (0 until 5).forEach { i ->
                val pt = point(i, 1f)
                if (i == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
            }
            close()
        }
        drawPath(outerPath, color = Color(0x0FFFFFFF))
        drawPath(outerPath, color = Color(0x38FFFFFF), style = Stroke(width = 1.4f))

        val midPath = Path().apply {
            (0 until 5).forEach { i ->
                val pt = point(i, 0.5f)
                if (i == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
            }
            close()
        }
        drawPath(midPath, color = Color(0x1FFFFFFF), style = Stroke(width = 1f))

        if (axes.size == 5) {
            val statPath = Path().apply {
                axes.forEachIndexed { i, axis ->
                    val r = (axis.value / 100f).coerceIn(0.18f, 1f)
                    val pt = point(i, r)
                    if (i == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                }
                close()
            }
            drawPath(statPath, color = Color(0x47B4F51E))
            drawPath(statPath, color = AccentLime, style = Stroke(width = 2f))

            axes.forEachIndexed { i, axis ->
                val angle = (-90.0 + i * 72.0) * PI / 180.0
                val lx = cx + ((maxR + size.minDimension * 0.135f) * cos(angle)).toFloat()
                val ly = cy + ((maxR + size.minDimension * 0.125f) * sin(angle)).toFloat()
                val measured = textMeasurer.measure(
                    axis.label,
                    TextStyle(color = Color(0xFFD1D5DB), fontSize = 7.sp, fontWeight = FontWeight.Bold, fontFamily = OutfitFontFamily)
                )
                drawText(
                    measured,
                    topLeft = Offset(lx - measured.size.width / 2f, ly - measured.size.height / 2f)
                )
            }
        }

        if (showOvrCenter) {
            val ovrText = textMeasurer.measure(
                ovr.toString(),
                TextStyle(color = AccentLime, fontSize = 14.sp, fontWeight = FontWeight.Black, fontFamily = JetBrainsMonoFamily)
            )
            val lblText = textMeasurer.measure(
                "OVR",
                TextStyle(color = Color(0xFF9CA3AF), fontSize = 6.sp, fontWeight = FontWeight.ExtraBold, fontFamily = OutfitFontFamily)
            )
            drawText(ovrText, topLeft = Offset(cx - ovrText.size.width / 2f, cy - ovrText.size.height / 2f - 2f))
            drawText(lblText, topLeft = Offset(cx - lblText.size.width / 2f, cy + ovrText.size.height * 0.34f))
        } else {
            drawCircle(color = Color(0x44B4F51E), radius = 6f, center = Offset(cx, cy))
            drawCircle(color = AccentLime, radius = 2.6f, center = Offset(cx, cy))
        }
    }
}

@Composable
fun PlayerPortraitCanvas(
    teamName: String,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val shortTeam = remember(teamName) { teamName.take(4) }
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFE5E7EB), Color(0xFF9CA3AF)))
        )

        val jersey = Path().apply {
            moveTo(w * 0.18f, h)
            quadraticTo(w * 0.2f, h * 0.71f, w * 0.5f, h * 0.71f)
            quadraticTo(w * 0.8f, h * 0.71f, w * 0.82f, h)
            close()
        }
        drawPath(jersey, color = Color(0xFFF8FAFC))
        drawPath(jersey, color = Color(0xFFCBD5E1), style = Stroke(width = 1.5f))

        val trim = Path().apply {
            moveTo(w * 0.36f, h * 0.71f)
            lineTo(w * 0.5f, h * 0.88f)
            lineTo(w * 0.64f, h * 0.71f)
        }
        drawPath(trim, color = Color(0xFFDC2626), style = Stroke(width = 2.5f))

        val teamTxt = textMeasurer.measure(
            shortTeam,
            TextStyle(color = Color(0xFF1E293B), fontSize = 8.sp, fontWeight = FontWeight.Black, fontFamily = OutfitFontFamily)
        )
        drawText(teamTxt, topLeft = Offset(w * 0.5f - teamTxt.size.width / 2f, h * 0.86f))

        drawRect(
            color = Color(0xFFE0AC8B),
            topLeft = Offset(w * 0.42f, h * 0.59f),
            size = Size(w * 0.16f, h * 0.14f)
        )
        drawOval(
            color = Color(0xFFF3C5A8),
            topLeft = Offset(w * 0.28f, h * 0.20f),
            size = Size(w * 0.44f, h * 0.43f)
        )

        drawArc(
            color = Color(0xFF1E293B),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.26f, h * 0.15f),
            size = Size(w * 0.48f, h * 0.34f)
        )
        drawRoundRect(
            color = Color(0xFFDC2626),
            topLeft = Offset(w * 0.27f, h * 0.295f),
            size = Size(w * 0.46f, h * 0.055f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        drawCircle(color = Color(0xFF111827), radius = 3f, center = Offset(w * 0.41f, h * 0.425f))
        drawCircle(color = Color(0xFF111827), radius = 3f, center = Offset(w * 0.59f, h * 0.425f))
        drawArc(
            color = Color(0xFF9A5B42),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(w * 0.44f, h * 0.49f),
            size = Size(w * 0.12f, h * 0.06f),
            style = Stroke(width = 2f)
        )
    }
}

@Composable
fun ClubLogoBadge(
    teamName: String,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    val brand = remember(teamName) { GameCatalog.getTeamBrand(teamName) }
    val textMeasurer = rememberTextMeasurer()
    val code = brand.code.ifBlank { "PRO" }
    val codeFontSize = remember(size, code) {
        val ratio = when {
            code.length >= 3 -> 0.28f
            code.length == 2 -> 0.34f
            else -> 0.38f
        }
        (size.value * ratio).coerceIn(6f, 18f).sp
    }

    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension / 2f
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val primary = Color(brand.accentHex)
        val secondary = Color(brand.secondaryHex)

        // Subtle outer drop shadow
        drawCircle(
            color = Color(0x88000000),
            radius = r,
            center = Offset(cx, cy + r * 0.08f)
        )

        // 3D two-tone badge fill
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primary, primary.copy(alpha = 0.85f), Color(0xFF090D16)),
                center = Offset(cx - r * 0.22f, cy - r * 0.28f),
                radius = r * 1.35f
            ),
            radius = r * 0.94f,
            center = Offset(cx, cy)
        )

        // Secondary rim ring
        drawCircle(
            color = secondary,
            radius = r * 0.90f,
            center = Offset(cx, cy),
            style = Stroke(width = (r * 0.12f).coerceAtLeast(1.4f))
        )

        // Top glossy highlight arc
        drawArc(
            color = Color.White.copy(alpha = 0.34f),
            startAngle = 210f,
            sweepAngle = 120f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.64f, cy - r * 0.68f),
            size = Size(r * 1.28f, r * 0.85f),
            style = Stroke(width = (r * 0.08f).coerceAtLeast(1f), cap = StrokeCap.Round)
        )

        // Centered bold club code
        val measured = textMeasurer.measure(
            text = code,
            style = TextStyle(
                color = Color.White,
                fontSize = codeFontSize,
                fontWeight = FontWeight.Black,
                fontFamily = OutfitFontFamily
            )
        )
        drawText(
            textLayoutResult = measured,
            topLeft = Offset(cx - measured.size.width / 2f, cy - measured.size.height / 2f - r * 0.05f)
        )

        // Bottom accent gem
        drawCircle(
            color = secondary,
            radius = (r * 0.11f).coerceAtLeast(1.5f),
            center = Offset(cx, cy + r * 0.56f)
        )
    }
}
