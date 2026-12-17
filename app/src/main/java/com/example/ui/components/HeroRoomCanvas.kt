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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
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
import com.example.ui.theme.SportsSerifFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private fun blendColor(a: Color, b: Color, t: Float): Color {
    val k = t.coerceIn(0f, 1f)
    return Color(
        red = a.red + (b.red - a.red) * k,
        green = a.green + (b.green - a.green) * k,
        blue = a.blue + (b.blue - a.blue) * k,
        alpha = a.alpha + (b.alpha - a.alpha) * k
    )
}

@Composable
fun HeroRoomCanvas(
    isPro: Boolean,
    isDay: Boolean,
    role: String,
    pos: String,
    condition: Int,
    teamColor: Color? = null,
    teamSecondaryColor: Color? = null,
    jerseyNumber: Int = 7,
    teamCode: String = "",
    ovr: Int = 55,
    powerStat: Int = 50,
    weatherTopColor: Color? = null,
    weatherBottomColor: Color? = null,
    teamStyle: String = "defense",
    teamMotif: String = "",
    teamName: String = "",
    modifier: Modifier = Modifier
) {
    HeroPbrViewport(
        role = role,
        condition = condition,
        teamColor = teamColor,
        teamSecondaryColor = teamSecondaryColor,
        jerseyNumber = jerseyNumber,
        teamCode = teamCode,
        ovr = ovr,
        weatherTopColor = weatherTopColor,
        teamName = teamName,
        modifier = modifier
    )
    return
    val infiniteTransition = rememberInfiniteTransition(label = "hero_motion")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hero_phase"
    )
    val actionPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hero_action"
    )
    val textMeasurer = rememberTextMeasurer()

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val isPitcher = role == "pitcher"

        val clubPrimary = teamColor ?: Color(0xFF2563EB)
        val clubSecondary = teamSecondaryColor ?: Color(0xFFFACC15)
        val clubDark = blendColor(clubPrimary, Color(0xFF06080D), 0.62f)
        val clubBright = blendColor(clubPrimary, Color.White, 0.32f)

        val breath = sin(phase)
        val actionWave = sin(actionPhase)
        val secondaryWave = cos(actionPhase)
        val surgeWave = ((sin(actionPhase - 0.6f) + 1f) * 0.5f)

        // Balanced dead-center athletic body & pose kinematics framed above bottom HUD bar
        val cx = w * 0.50f + actionWave * (w * 0.008f)
        val stanceBounce = breath * (h * 0.006f)
        val groundY = h * 0.775f
        val torsoTiltDeg = if (isPitcher) -6.0f + actionWave * 5.0f else 4.8f + actionWave * 3.6f
        val bulkScale = (0.98f + ((powerStat - 50) / 100f) * 0.25f).coerceIn(0.98f, 1.24f)
        val capCode = teamCode.ifBlank { if (isPro) "PRO" else "HS" }.take(4)

        // 1. Dynamic 3D Stadium Atmosphere Backdrop & Floodlight Towers
        val skyTop = weatherTopColor ?: if (isDay) Color(0xFF142136) else Color(0xFF0A101D)
        val skyBot = weatherBottomColor ?: if (isDay) Color(0xFF090D16) else Color(0xFF05070C)
        val skyMid = blendColor(skyTop, skyBot, 0.45f)
        drawRect(brush = Brush.verticalGradient(listOf(skyTop, skyMid, skyBot)))

        // Distant stadium floodlight flares at upper left & right
        listOf(w * 0.14f to h * 0.08f, w * 0.86f to h * 0.08f).forEach { (fx, fy) ->
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x55FFFBEB), Color(0x1A93C5FD), Color.Transparent),
                    center = Offset(fx, fy),
                    radius = w * 0.12f
                ),
                radius = w * 0.12f,
                center = Offset(fx, fy)
            )
            drawCircle(color = Color(0x99FFFBEB), radius = 3.2f, center = Offset(fx, fy))
        }

        // Distant stadium upper deck silhouette & crowd lights
        val deckPath = Path().apply {
            moveTo(0f, h * 0.68f)
            quadraticTo(w * 0.5f, h * 0.35f, w, h * 0.68f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = deckPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0x28334155), Color(0x4805080F)),
                startY = h * 0.35f,
                endY = h
            )
        )
        // Outfield wall padding & neon trim
        val wallArc = Path().apply {
            moveTo(0f, h * 0.71f)
            quadraticTo(w * 0.5f, h * 0.58f, w, h * 0.71f)
        }
        drawPath(wallArc, color = clubPrimary.copy(alpha = 0.28f), style = Stroke(width = 3.5f))
        drawPath(wallArc, color = clubSecondary.copy(alpha = 0.22f), style = Stroke(width = 1.2f))

        // Dual Volumetric Stadium Floodlight Beams
        val beamL = Path().apply {
            moveTo(w * 0.14f, 0f)
            lineTo(w * 0.63f, groundY)
            lineTo(w * 0.33f, groundY)
            close()
        }
        drawPath(
            path = beamL,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0x24FFFBEB), Color(0x0B38BDF8), Color.Transparent)
            )
        )
        val beamR = Path().apply {
            moveTo(w * 0.86f, 0f)
            lineTo(w * 0.69f, groundY)
            lineTo(w * 0.37f, groundY)
            close()
        }
        drawPath(
            path = beamR,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0x20FFFBEB), Color(0x09B4F51E), Color.Transparent)
            )
        )

        // Club Aura Spotlight + Embossed 3D Stadium Crest Shield behind Player
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    clubPrimary.copy(alpha = if (ovr >= 75) 0.48f else 0.32f),
                    clubSecondary.copy(alpha = 0.12f),
                    Color.Transparent
                ),
                center = Offset(cx, h * 0.48f),
                radius = w * 0.45f
            )
        )
        run {
            val shieldR = h * 0.30f
            val shieldCy = h * 0.40f
            val bgShield = Path().apply {
                moveTo(cx, shieldCy - shieldR * 0.92f)
                lineTo(cx + shieldR * 0.86f, shieldCy - shieldR * 0.56f)
                lineTo(cx + shieldR * 0.72f, shieldCy + shieldR * 0.34f)
                quadraticTo(cx, shieldCy + shieldR * 1.02f, cx, shieldCy + shieldR * 1.02f)
                quadraticTo(cx, shieldCy + shieldR * 1.02f, cx - shieldR * 0.72f, shieldCy + shieldR * 0.34f)
                lineTo(cx - shieldR * 0.86f, shieldCy - shieldR * 0.56f)
                close()
            }
            drawPath(
                path = bgShield,
                brush = Brush.verticalGradient(
                    colors = listOf(clubPrimary.copy(alpha = 0.22f), clubDark.copy(alpha = 0.08f))
                )
            )
            drawPath(
                path = bgShield,
                color = clubSecondary.copy(alpha = 0.22f),
                style = Stroke(width = 2.0f)
            )
            drawPath(
                path = bgShield,
                color = Color.White.copy(alpha = 0.14f),
                style = Stroke(
                    width = 1.1f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f)
                )
            )
        }

        // Floating Stadium Dust / Energy Motes
        val moteOffsets = listOf(
            0.25f to 0.34f, 0.34f to 0.56f, 0.64f to 0.30f,
            0.60f to 0.61f, 0.41f to 0.24f, 0.72f to 0.48f
        )
        moteOffsets.forEachIndexed { idx, (mx, my) ->
            val driftY = sin(phase + idx * 1.1f) * (h * 0.024f)
            val driftX = cos(actionPhase + idx * 0.8f) * (w * 0.011f)
            val alpha = 0.22f + 0.18f * (0.5f + 0.5f * sin(phase + idx))
            drawCircle(
                color = if (idx % 2 == 0) clubSecondary.copy(alpha = alpha) else Color.White.copy(alpha = alpha),
                radius = if (idx % 3 == 0) 2.5f else 1.7f,
                center = Offset(w * mx + driftX, h * my + driftY)
            )
        }

        // 2. 3D Sculpted Mound / Batter's Box Pedestal
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF1D6639), Color(0xFF0E331D), Color(0xFF07130C)),
                center = Offset(cx, groundY + h * 0.02f),
                radius = w * 0.43f
            ),
            topLeft = Offset(cx - w * 0.41f, groundY - h * 0.056f),
            size = Size(w * 0.82f, h * 0.165f)
        )
        // Turf mowing stripe bands
        drawLine(
            color = Color(0x2234D399),
            start = Offset(cx - w * 0.32f, groundY + h * 0.02f),
            end = Offset(cx + w * 0.32f, groundY + h * 0.02f),
            strokeWidth = 6f,
            cap = StrokeCap.Round
        )
        // Sculpted 3D dirt mound/box bevel
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFA6622D), Color(0xFF6B3B18), Color(0xFF2B1709)),
                startY = groundY - h * 0.045f,
                endY = groundY + h * 0.075f
            ),
            topLeft = Offset(cx - w * 0.28f, groundY - h * 0.042f),
            size = Size(w * 0.56f, h * 0.115f)
        )
        // Glowing rim ring on stage
        drawOval(
            color = clubPrimary.copy(alpha = 0.58f),
            topLeft = Offset(cx - w * 0.28f, groundY - h * 0.042f),
            size = Size(w * 0.56f, h * 0.115f),
            style = Stroke(width = 2.4f)
        )
        // Chalk / Pitcher's rubber marker
        if (isPitcher) {
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFCBD5E1))),
                topLeft = Offset(cx - w * 0.06f, groundY + h * 0.008f),
                size = Size(w * 0.12f, h * 0.016f),
                cornerRadius = CornerRadius(3f, 3f)
            )
        } else {
            drawLine(
                color = Color(0xAAF8FAFC),
                start = Offset(cx - w * 0.16f, groundY + h * 0.035f),
                end = Offset(cx + w * 0.18f, groundY - h * 0.01f),
                strokeWidth = 2.4f
            )
        }

        // Dynamic Ground Contact Shadow beneath cleats
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xD8000000), Color.Transparent),
                center = Offset(cx, groundY + h * 0.018f),
                radius = w * 0.20f
            ),
            topLeft = Offset(cx - w * 0.18f, groundY - h * 0.012f),
            size = Size(w * 0.36f, h * 0.064f)
        )

        // Pro OVR aura halo rings
        if (ovr >= 75) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(AccentLime.copy(alpha = 0.24f), Color.Transparent),
                    center = Offset(cx, h * 0.44f),
                    radius = h * 0.37f
                ),
                radius = h * 0.37f,
                center = Offset(cx, h * 0.44f)
            )
        }

        // 3. Refined Heroic Proportions anchored to stadium ground
        val headRy = h * 0.106f
        val headRx = headRy * 0.84f
        val headCy = h * 0.205f + stanceBounce * 0.6f
        val shoulderY = headCy + headRy * 1.22f
        val hipY = groundY - h * 0.195f + stanceBounce * 0.35f
        val shoulderHalfW = h * 0.156f * bulkScale
        val waistHalfW = h * 0.108f * bulkScale

        val skinHighlight = Color(0xFFFFD8BD)
        val skinMid = Color(0xFFE7AD88)
        val skinShadow = Color(0xFFB3714D)
        val pantsTop = Color(0xFFFAFBFD)
        val pantsMid = Color(0xFFE2E8F0)
        val pantsShadow = Color(0xFF94A3B8)

        // Helper to draw a realistic 3D tapered baseball cleat with metal spikes & laces
        fun drawCleat(ankleX: Float, ankleY: Float, facingDir: Float, liftY: Float = 0f, tiltDeg: Float = 0f) {
            withTransform({
                rotate(degrees = tiltDeg, pivot = Offset(ankleX, ankleY - liftY))
            }) {
                val fy = ankleY - liftY
                val shoeW = h * 0.090f
                val shoeH = h * 0.046f
                val shoePath = Path().apply {
                    moveTo(ankleX - facingDir * shoeW * 0.28f, fy - shoeH * 0.56f)
                    lineTo(ankleX + facingDir * shoeW * 0.26f, fy - shoeH * 0.48f)
                    quadraticTo(
                        ankleX + facingDir * shoeW * 0.80f,
                        fy - shoeH * 0.10f,
                        ankleX + facingDir * shoeW * 0.82f,
                        fy + shoeH * 0.34f
                    )
                    lineTo(ankleX - facingDir * shoeW * 0.36f, fy + shoeH * 0.34f)
                    close()
                }
                drawPath(
                    path = shoePath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF333D52), Color(0xFF0D1119)),
                        startY = fy - shoeH * 0.56f,
                        endY = fy + shoeH * 0.35f
                    )
                )
                // Glossy toe cap highlight
                drawArc(
                    color = Color.White.copy(alpha = 0.28f),
                    startAngle = 210f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(ankleX + facingDir * shoeW * 0.22f, fy - shoeH * 0.22f),
                    size = Size(shoeW * 0.45f, shoeH * 0.35f),
                    style = Stroke(width = 1.6f, cap = StrokeCap.Round)
                )
                // Team stripe on cleat + crisp sole + metal cleat spikes
                drawLine(
                    color = clubPrimary,
                    start = Offset(ankleX - facingDir * shoeW * 0.18f, fy - shoeH * 0.06f),
                    end = Offset(ankleX + facingDir * shoeW * 0.50f, fy + shoeH * 0.13f),
                    strokeWidth = 3.2f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color(0xFFF1F5F9),
                    start = Offset(ankleX - facingDir * shoeW * 0.34f, fy + shoeH * 0.34f),
                    end = Offset(ankleX + facingDir * shoeW * 0.79f, fy + shoeH * 0.34f),
                    strokeWidth = 2.8f
                )
                listOf(-0.22f, 0.12f, 0.48f).forEach { spOff ->
                    drawLine(
                        color = Color(0xFFCBD5E1),
                        start = Offset(ankleX + facingDir * shoeW * spOff, fy + shoeH * 0.36f),
                        end = Offset(ankleX + facingDir * shoeW * spOff, fy + shoeH * 0.48f),
                        strokeWidth = 2.0f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        // Helper to draw a sculpted 3D pant leg (hip -> knee -> ankle)
        fun drawLeg(
            hipX: Float,
            hipStartY: Float,
            kneeX: Float,
            kneeY: Float,
            ankleX: Float,
            ankleY: Float,
            thighW: Float,
            calfW: Float,
            isBackLeg: Boolean
        ) {
            val shadeDark = if (isBackLeg) Color(0xFF7B8BA1) else pantsShadow
            val shadeLight = if (isBackLeg) Color(0xFFCBD5E1) else pantsTop

            val legPath = Path().apply {
                moveTo(hipX - thighW * 0.56f, hipStartY)
                quadraticTo(kneeX - calfW * 0.64f, kneeY, ankleX - calfW * 0.38f, ankleY)
                lineTo(ankleX + calfW * 0.38f, ankleY)
                quadraticTo(kneeX + calfW * 0.62f, kneeY, hipX + thighW * 0.56f, hipStartY)
                close()
            }
            drawPath(
                path = legPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(shadeDark, shadeLight, shadeDark),
                    startX = minOf(hipX, kneeX, ankleX) - thighW,
                    endX = maxOf(hipX, kneeX, ankleX) + thighW
                )
            )
            // Side uniform dual piping along pant leg
            drawLine(
                color = clubPrimary.copy(alpha = if (isBackLeg) 0.55f else 0.92f),
                start = Offset(hipX + thighW * 0.36f, hipStartY + 4f),
                end = Offset(ankleX + calfW * 0.25f, ankleY - 4f),
                strokeWidth = 2.6f
            )
            drawLine(
                color = clubSecondary.copy(alpha = if (isBackLeg) 0.35f else 0.72f),
                start = Offset(hipX + thighW * 0.31f, hipStartY + 4f),
                end = Offset(ankleX + calfW * 0.20f, ankleY - 4f),
                strokeWidth = 1.0f
            )
            // Sculpted knee crease & thigh fold shadows
            drawLine(
                color = Color(0x3E334155),
                start = Offset(kneeX - calfW * 0.28f, kneeY),
                end = Offset(kneeX + calfW * 0.28f, kneeY + 3f),
                strokeWidth = 2.3f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0x281E293B),
                start = Offset(kneeX - calfW * 0.18f, kneeY - h * 0.025f),
                end = Offset(kneeX + calfW * 0.22f, kneeY - h * 0.015f),
                strokeWidth = 1.5f,
                cap = StrokeCap.Round
            )
            // Stirrup / high baseball sock cuff at ankle
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(clubDark, clubPrimary, clubDark)),
                topLeft = Offset(ankleX - calfW * 0.42f, ankleY - h * 0.048f),
                size = Size(calfW * 0.84f, h * 0.050f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawLine(
                color = clubSecondary,
                start = Offset(ankleX - calfW * 0.40f, ankleY - h * 0.036f),
                end = Offset(ankleX + calfW * 0.40f, ankleY - h * 0.036f),
                strokeWidth = 2.2f
            )
            drawLine(
                color = Color.White.copy(alpha = 0.75f),
                start = Offset(ankleX - calfW * 0.38f, ankleY - h * 0.026f),
                end = Offset(ankleX + calfW * 0.38f, ankleY - h * 0.026f),
                strokeWidth = 1.1f
            )
        }

        // 4. Dynamic Athletic Legs & Cleats (Batter coiled stance vs Pitcher high-knee windup)
        val backLegLift = if (isPitcher) surgeWave * (h * 0.072f) else 0f
        if (isPitcher) {
            val pivotFootX = cx - waistHalfW * 0.72f
            val pivotKneeX = cx - waistHalfW * 0.86f
            val pivotKneeY = (hipY + groundY) * 0.52f
            drawLeg(
                hipX = cx - waistHalfW * 0.50f,
                hipStartY = hipY,
                kneeX = pivotKneeX,
                kneeY = pivotKneeY,
                ankleX = pivotFootX,
                ankleY = groundY - h * 0.014f,
                thighW = waistHalfW * 0.76f,
                calfW = waistHalfW * 0.58f,
                isBackLeg = true
            )
            drawCleat(pivotFootX, groundY - h * 0.01f, facingDir = 1f)

            val strideFootX = cx + waistHalfW * 0.82f + surgeWave * (w * 0.026f)
            val strideKneeX = cx + waistHalfW * 1.12f + surgeWave * (w * 0.028f)
            val strideKneeY = (hipY + groundY) * 0.48f - backLegLift * 1.15f
            drawLeg(
                hipX = cx + waistHalfW * 0.48f,
                hipStartY = hipY,
                kneeX = strideKneeX,
                kneeY = strideKneeY,
                ankleX = strideFootX,
                ankleY = groundY - h * 0.012f - backLegLift,
                thighW = waistHalfW * 0.80f,
                calfW = waistHalfW * 0.60f,
                isBackLeg = false
            )
            drawCleat(strideFootX, groundY - h * 0.008f, facingDir = 1f, liftY = backLegLift, tiltDeg = -backLegLift * 1.05f)
        } else {
            val weightShift = actionWave * (w * 0.020f)
            val backFootX = cx - waistHalfW * 1.06f
            val backKneeX = cx - waistHalfW * 0.94f + weightShift * 0.65f
            val kneeY = (hipY + groundY) * 0.52f + breath * (h * 0.005f)
            drawLeg(
                hipX = cx - waistHalfW * 0.54f,
                hipStartY = hipY,
                kneeX = backKneeX,
                kneeY = kneeY,
                ankleX = backFootX,
                ankleY = groundY - h * 0.012f,
                thighW = waistHalfW * 0.82f,
                calfW = waistHalfW * 0.62f,
                isBackLeg = true
            )
            drawCleat(backFootX, groundY - h * 0.008f, facingDir = 1f)

            val leadFootX = cx + waistHalfW * 1.00f
            val leadKneeX = cx + waistHalfW * 0.88f + weightShift * 0.85f
            drawLeg(
                hipX = cx + waistHalfW * 0.54f,
                hipStartY = hipY,
                kneeX = leadKneeX,
                kneeY = kneeY,
                ankleX = leadFootX,
                ankleY = groundY - h * 0.010f,
                thighW = waistHalfW * 0.82f,
                calfW = waistHalfW * 0.62f,
                isBackLeg = false
            )
            // Protective shin/ankle guard on lead batter leg with straps
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(clubDark, Color(0xFF0F172A))),
                topLeft = Offset(leadFootX - waistHalfW * 0.25f, groundY - h * 0.145f),
                size = Size(waistHalfW * 0.52f, h * 0.095f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawLine(
                color = clubSecondary.copy(alpha = 0.85f),
                start = Offset(leadFootX - waistHalfW * 0.20f, groundY - h * 0.125f),
                end = Offset(leadFootX + waistHalfW * 0.22f, groundY - h * 0.125f),
                strokeWidth = 2.2f
            )
            drawLine(
                color = clubPrimary.copy(alpha = 0.85f),
                start = Offset(leadFootX - waistHalfW * 0.20f, groundY - h * 0.075f),
                end = Offset(leadFootX + waistHalfW * 0.22f, groundY - h * 0.075f),
                strokeWidth = 2.0f
            )
            drawCleat(leadFootX, groundY - h * 0.006f, facingDir = 1f)
        }

        // Leather Belt, Belt Loops & Metallic 3D Buckle at waist
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF283448), Color(0xFF090D16))),
            topLeft = Offset(cx - waistHalfW * 1.04f, hipY - h * 0.020f),
            size = Size(waistHalfW * 2.08f, h * 0.038f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        // White pant belt loops flanking buckle
        listOf(-0.48f, 0.40f).forEach { lpOff ->
            drawRoundRect(
                color = Color(0xFFE2E8F0),
                topLeft = Offset(cx + waistHalfW * lpOff, hipY - h * 0.023f),
                size = Size(waistHalfW * 0.11f, h * 0.044f),
                cornerRadius = CornerRadius(2f, 2f)
            )
        }
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(clubSecondary, blendColor(clubSecondary, Color(0xFF422006), 0.45f))),
            topLeft = Offset(cx - waistHalfW * 0.18f, hipY - h * 0.023f),
            size = Size(waistHalfW * 0.36f, h * 0.044f),
            cornerRadius = CornerRadius(3f, 3f)
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.45f),
            topLeft = Offset(cx - waistHalfW * 0.13f, hipY - h * 0.017f),
            size = Size(waistHalfW * 0.26f, h * 0.014f),
            cornerRadius = CornerRadius(2f, 2f)
        )

        // 5. Realistic Sculpted Upper Torso & Raglan Pro Baseball Jersey
        withTransform({
            rotate(degrees = torsoTiltDeg, pivot = Offset(cx, hipY))
        }) {
            val jerseyLeft = if (isPro) Color(0xFFFAFBFD) else Color(0xFFF1F5F9)
            val jerseyMid = if (isPro) Color(0xFFE2E8F0) else Color(0xFFDCE4EE)
            val jerseyShade = Color(0xFF94A3B8)

            val torsoPath = Path().apply {
                moveTo(cx - shoulderHalfW * 0.89f, shoulderY + h * 0.014f)
                quadraticTo(cx, shoulderY - h * 0.038f, cx + shoulderHalfW * 0.89f, shoulderY + h * 0.014f)
                quadraticTo(cx + shoulderHalfW * 1.06f, shoulderY + h * 0.085f, cx + waistHalfW * 0.99f, hipY)
                lineTo(cx - waistHalfW * 0.99f, hipY)
                quadraticTo(cx - shoulderHalfW * 1.06f, shoulderY + h * 0.085f, cx - shoulderHalfW * 0.89f, shoulderY + h * 0.014f)
                close()
            }
            drawPath(
                path = torsoPath,
                brush = Brush.horizontalGradient(
                    colors = listOf(jerseyShade, jerseyLeft, jerseyMid, jerseyShade),
                    startX = cx - shoulderHalfW,
                    endX = cx + shoulderHalfW
                )
            )
            // Athletic side-gusset panels along waist flanks
            val gussetL = Path().apply {
                moveTo(cx - shoulderHalfW * 0.88f, shoulderY + h * 0.11f)
                lineTo(cx - waistHalfW * 0.98f, hipY)
                lineTo(cx - waistHalfW * 0.72f, hipY)
                lineTo(cx - shoulderHalfW * 0.66f, shoulderY + h * 0.12f)
                close()
            }
            val gussetR = Path().apply {
                moveTo(cx + shoulderHalfW * 0.88f, shoulderY + h * 0.11f)
                lineTo(cx + waistHalfW * 0.98f, hipY)
                lineTo(cx + waistHalfW * 0.72f, hipY)
                lineTo(cx + shoulderHalfW * 0.66f, shoulderY + h * 0.12f)
                close()
            }
            drawPath(gussetL, color = clubPrimary.copy(alpha = 0.24f))
            drawPath(gussetR, color = clubPrimary.copy(alpha = 0.24f))

            // Authentic Raglan Shoulder Panels with club sheen
            val raglanL = Path().apply {
                moveTo(cx - shoulderHalfW * 0.89f, shoulderY + h * 0.014f)
                quadraticTo(cx - shoulderHalfW * 0.50f, shoulderY - h * 0.012f, cx - shoulderHalfW * 0.28f, shoulderY - h * 0.004f)
                lineTo(cx - shoulderHalfW * 0.72f, shoulderY + h * 0.118f)
                quadraticTo(cx - shoulderHalfW * 0.99f, shoulderY + h * 0.068f, cx - shoulderHalfW * 0.89f, shoulderY + h * 0.014f)
                close()
            }
            val raglanR = Path().apply {
                moveTo(cx + shoulderHalfW * 0.89f, shoulderY + h * 0.014f)
                quadraticTo(cx + shoulderHalfW * 0.50f, shoulderY - h * 0.012f, cx + shoulderHalfW * 0.28f, shoulderY - h * 0.004f)
                lineTo(cx + shoulderHalfW * 0.72f, shoulderY + h * 0.118f)
                quadraticTo(cx + shoulderHalfW * 0.99f, shoulderY + h * 0.068f, cx + shoulderHalfW * 0.89f, shoulderY + h * 0.014f)
                close()
            }
            drawPath(raglanL, brush = Brush.verticalGradient(listOf(clubBright, clubPrimary, clubDark)))
            drawPath(raglanR, brush = Brush.verticalGradient(listOf(clubBright, clubPrimary, clubDark)))
            // Club rim specular highlight on shoulder arc
            drawPath(torsoPath, color = Color(0x48FFFFFF), style = Stroke(width = 1.9f))

            // Crisp pro pinstripes
            if (isPro) {
                for (i in -3..3) {
                    val px = cx + i * (shoulderHalfW * 0.22f)
                    drawLine(
                        color = clubPrimary.copy(alpha = 0.24f),
                        start = Offset(px, shoulderY + h * 0.01f),
                        end = Offset(px * 0.98f + cx * 0.02f, hipY - h * 0.015f),
                        strokeWidth = 1.4f
                    )
                }
            }

            // Realistic chest muscle / cloth fold shading
            drawArc(
                color = Color(0x2E1E293B),
                startAngle = 15f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - shoulderHalfW * 0.52f, shoulderY + h * 0.06f),
                size = Size(shoulderHalfW * 0.45f, h * 0.08f),
                style = Stroke(width = 2.6f, cap = StrokeCap.Round)
            )
            drawArc(
                color = Color(0x2E1E293B),
                startAngle = 25f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx + shoulderHalfW * 0.07f, shoulderY + h * 0.06f),
                size = Size(shoulderHalfW * 0.45f, h * 0.08f),
                style = Stroke(width = 2.6f, cap = StrokeCap.Round)
            )

            // Undershirt V-neck collar & layered placket
            val collarPath = Path().apply {
                moveTo(cx - shoulderHalfW * 0.28f, shoulderY - h * 0.004f)
                lineTo(cx, shoulderY + h * 0.078f)
                lineTo(cx + shoulderHalfW * 0.28f, shoulderY - h * 0.004f)
                close()
            }
            drawPath(
                path = collarPath,
                brush = Brush.verticalGradient(listOf(clubDark, clubPrimary))
            )
            drawLine(
                color = clubPrimary,
                start = Offset(cx - shoulderHalfW * 0.28f, shoulderY - h * 0.004f),
                end = Offset(cx, shoulderY + h * 0.078f),
                strokeWidth = 3.2f
            )
            drawLine(
                color = clubPrimary,
                start = Offset(cx + shoulderHalfW * 0.28f, shoulderY - h * 0.004f),
                end = Offset(cx, shoulderY + h * 0.078f),
                strokeWidth = 3.2f
            )
            drawLine(
                color = clubPrimary.copy(alpha = 0.85f),
                start = Offset(cx, shoulderY + h * 0.078f),
                end = Offset(cx, hipY - h * 0.018f),
                strokeWidth = 2.4f
            )
            listOf(0.11f, 0.16f, 0.21f).forEach { dy ->
                drawCircle(
                    color = Color(0xFF475569),
                    radius = 2.4f,
                    center = Offset(cx + 3f, shoulderY + h * dy)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.65f),
                    radius = 0.9f,
                    center = Offset(cx + 2.4f, shoulderY + h * dy - 0.6f)
                )
            }

            // Embroidered 3D Uniform Chest Team Shield Crest & Drop-Shadowed Jersey Number (Style-Adaptive)
            val crestCx = cx - shoulderHalfW * 0.44f
            val crestCy = shoulderY + h * 0.088f
            val crestR = (shoulderHalfW * 0.38f).coerceAtLeast(10.8f)
            fun buildUniformShield(scale: Float, dx: Float = 0f, dy: Float = 0f): Path = Path().apply {
                val sr = crestR * scale
                when (teamStyle) {
                    "power" -> {
                        moveTo(crestCx + dx, crestCy - sr * 0.94f + dy)
                        lineTo(crestCx + sr * 0.56f + dx, crestCy - sr * 0.80f + dy)
                        lineTo(crestCx + sr * 0.94f + dx, crestCy - sr * 0.50f + dy)
                        lineTo(crestCx + sr * 0.84f + dx, crestCy + sr * 0.24f + dy)
                        lineTo(crestCx + sr * 0.54f + dx, crestCy + sr * 0.64f + dy)
                        lineTo(crestCx + dx, crestCy + sr * 0.96f + dy)
                        lineTo(crestCx - sr * 0.54f + dx, crestCy + sr * 0.64f + dy)
                        lineTo(crestCx - sr * 0.84f + dx, crestCy + sr * 0.24f + dy)
                        lineTo(crestCx - sr * 0.94f + dx, crestCy - sr * 0.50f + dy)
                        lineTo(crestCx - sr * 0.56f + dx, crestCy - sr * 0.80f + dy)
                        close()
                    }
                    "speed" -> {
                        val lean = sr * 0.09f
                        moveTo(crestCx + lean + dx, crestCy - sr * 0.94f + dy)
                        lineTo(crestCx + sr * 0.92f + lean * 0.5f + dx, crestCy - sr * 0.56f + dy)
                        lineTo(crestCx + sr * 0.72f + dx, crestCy + sr * 0.26f + dy)
                        quadraticTo(crestCx + sr * 0.34f + dx, crestCy + sr * 0.74f + dy, crestCx - lean + dx, crestCy + sr * 0.96f + dy)
                        quadraticTo(crestCx - sr * 0.42f + dx, crestCy + sr * 0.74f + dy, crestCx - sr * 0.76f + dx, crestCy + sr * 0.26f + dy)
                        lineTo(crestCx - sr * 0.88f + lean * 0.5f + dx, crestCy - sr * 0.56f + dy)
                        close()
                    }
                    else -> {
                        moveTo(crestCx + dx, crestCy - sr * 0.92f + dy)
                        quadraticTo(crestCx + sr * 0.48f + dx, crestCy - sr * 0.86f + dy, crestCx + sr * 0.88f + dx, crestCy - sr * 0.60f + dy)
                        lineTo(crestCx + sr * 0.76f + dx, crestCy + sr * 0.24f + dy)
                        quadraticTo(crestCx + sr * 0.42f + dx, crestCy + sr * 0.78f + dy, crestCx + dx, crestCy + sr * 0.96f + dy)
                        quadraticTo(crestCx - sr * 0.42f + dx, crestCy + sr * 0.78f + dy, crestCx - sr * 0.76f + dx, crestCy + sr * 0.24f + dy)
                        lineTo(crestCx - sr * 0.88f + dx, crestCy - sr * 0.60f + dy)
                        quadraticTo(crestCx - sr * 0.48f + dx, crestCy - sr * 0.86f + dy, crestCx + dx, crestCy - sr * 0.92f + dy)
                        close()
                    }
                }
            }
            // Fabric drop shadow & dark outer silhouette
            drawPath(buildUniformShield(1.03f, dx = 1.2f, dy = 1.7f), color = Color(0x8804060B))
            drawPath(buildUniformShield(1.02f), color = Color(0xFF04070D))
            // Metallic outer embroidered rim
            drawPath(
                path = buildUniformShield(0.98f),
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFF8FAFC), clubSecondary, blendColor(clubSecondary, clubDark, 0.52f)),
                    start = Offset(crestCx - crestR, crestCy - crestR),
                    end = Offset(crestCx + crestR, crestCy + crestR)
                )
            )
            // Enamel club crest field
            val uniformInnerShield = buildUniformShield(0.84f)
            drawPath(
                path = uniformInnerShield,
                brush = Brush.radialGradient(
                    colors = listOf(clubBright, clubPrimary, clubDark),
                    center = Offset(crestCx - crestR * 0.16f, crestCy - crestR * 0.20f),
                    radius = crestR * 1.15f
                )
            )
            if (teamMotif.isNotBlank()) {
                clipPath(uniformInnerShield) {
                    drawTeamMotif(
                        motif = teamMotif,
                        cx = crestCx,
                        cy = crestCy - crestR * 0.10f,
                        r = crestR * 0.52f,
                        accent = Color.White,
                        secondary = clubSecondary,
                        alphaScale = 0.34f
                    )
                }
            }
            // Double satin embroidery stitch loop (dark under-thread + bright metallic yarn)
            drawPath(
                path = buildUniformShield(0.75f, dy = 0.6f),
                color = Color(0xAA030509),
                style = Stroke(
                    width = 1.25f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.5f, 1.7f), 0f)
                )
            )
            drawPath(
                path = buildUniformShield(0.75f),
                color = clubSecondary.copy(alpha = 0.92f),
                style = Stroke(
                    width = 1.0f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.5f, 1.7f), 0f)
                )
            )
            // Crown star above monogram inside uniform chest emblem
            drawStarMotif(
                scope = this,
                cx = crestCx,
                cy = crestCy - crestR * 0.48f,
                outerR = (crestR * 0.18f).coerceAtLeast(1.8f),
                colorTop = Color(0xFFFEF08A),
                colorBot = clubSecondary
            )
            val chestFontSize = when {
                capCode.length >= 4 -> 5.8f
                capCode.length == 3 -> 6.6f
                else -> 7.6f
            }.sp
            val chestTeamShadow = textMeasurer.measure(
                capCode,
                TextStyle(
                    color = Color(0xCC030508),
                    fontSize = chestFontSize,
                    fontWeight = FontWeight.Black,
                    fontFamily = SportsSerifFontFamily
                )
            )
            val chestTeamText = textMeasurer.measure(
                capCode,
                TextStyle(
                    color = Color.White,
                    fontSize = chestFontSize,
                    fontWeight = FontWeight.Black,
                    fontFamily = SportsSerifFontFamily
                )
            )
            val chestTx = crestCx - chestTeamText.size.width / 2f
            val chestTy = crestCy - chestTeamText.size.height / 2f + crestR * 0.14f
            drawText(chestTeamShadow, topLeft = Offset(chestTx + 0.9f, chestTy + 1.0f))
            drawText(chestTeamText, topLeft = Offset(chestTx, chestTy))

            val numShadow = textMeasurer.measure(
                jerseyNumber.toString(),
                TextStyle(
                    color = clubSecondary.copy(alpha = 0.65f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = JetBrainsMonoFamily
                )
            )
            val numLayout = textMeasurer.measure(
                jerseyNumber.toString(),
                TextStyle(
                    color = clubDark,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = JetBrainsMonoFamily
                )
            )
            val numX = cx + shoulderHalfW * 0.42f - numLayout.size.width / 2f
            val numY = shoulderY + h * 0.068f
            drawText(numShadow, topLeft = Offset(numX + 1.1f, numY + 1.1f))
            drawText(numLayout, topLeft = Offset(numX, numY))

            // 6. Anatomical Neck, Ears & High-Detail Sculpted Face
            val neckW = headRx * 0.72f
            val neckH = headRy * 0.52f
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(skinShadow, skinMid, skinShadow),
                    startX = cx - neckW * 0.5f,
                    endX = cx + neckW * 0.5f
                ),
                topLeft = Offset(cx - neckW * 0.5f, headCy + headRy * 0.66f),
                size = Size(neckW, neckH),
                cornerRadius = CornerRadius(6f, 6f)
            )
            // Neck tendon V-lines + chin cast shadow
            drawLine(
                color = Color(0x387A4024),
                start = Offset(cx - neckW * 0.30f, headCy + headRy * 0.80f),
                end = Offset(cx - neckW * 0.06f, shoulderY + h * 0.01f),
                strokeWidth = 1.6f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0x387A4024),
                start = Offset(cx + neckW * 0.30f, headCy + headRy * 0.80f),
                end = Offset(cx + neckW * 0.06f, shoulderY + h * 0.01f),
                strokeWidth = 1.6f,
                cap = StrokeCap.Round
            )
            drawOval(
                color = Color(0x586A3921),
                topLeft = Offset(cx - neckW * 0.46f, headCy + headRy * 0.68f),
                size = Size(neckW * 0.92f, neckH * 0.44f)
            )

            // Ears with inner concha shading
            listOf(-1f, 1f).forEach { dir ->
                val earLeft = cx + dir * headRx * 0.88f - headRx * 0.14f
                val earTop = headCy - headRy * 0.06f
                val earW = headRx * 0.28f
                val earH = headRy * 0.44f
                drawOval(
                    brush = Brush.verticalGradient(listOf(skinMid, skinShadow)),
                    topLeft = Offset(earLeft, earTop),
                    size = Size(earW, earH)
                )
                drawOval(
                    color = Color(0x45854D32),
                    topLeft = Offset(earLeft + earW * 0.28f, earTop + earH * 0.24f),
                    size = Size(earW * 0.44f, earH * 0.52f)
                )
            }

            // Sculpted Head / Jawline Path
            val facePath = Path().apply {
                moveTo(cx - headRx * 0.95f, headCy - headRy * 0.15f)
                quadraticTo(cx - headRx * 0.96f, headCy - headRy * 0.96f, cx, headCy - headRy * 0.98f)
                quadraticTo(cx + headRx * 0.96f, headCy - headRy * 0.96f, cx + headRx * 0.95f, headCy - headRy * 0.15f)
                lineTo(cx + headRx * 0.82f, headCy + headRy * 0.44f)
                quadraticTo(cx + headRx * 0.42f, headCy + headRy * 0.94f, cx, headCy + headRy * 0.96f)
                quadraticTo(cx - headRx * 0.42f, headCy + headRy * 0.94f, cx - headRx * 0.82f, headCy + headRy * 0.44f)
                close()
            }
            drawPath(
                path = facePath,
                brush = Brush.radialGradient(
                    colors = listOf(skinHighlight, skinMid, skinShadow),
                    center = Offset(cx - headRx * 0.20f, headCy - headRy * 0.08f),
                    radius = headRy * 1.48f
                )
            )
            // Soft jawline contour shadow
            drawPath(facePath, color = Color(0x286A3921), style = Stroke(width = 1.4f))

            // Cheekbone highlight & jaw hollow shading
            drawOval(
                color = Color(0x2A9F5C3B),
                topLeft = Offset(cx - headRx * 0.72f, headCy + headRy * 0.18f),
                size = Size(headRx * 0.34f, headRy * 0.36f)
            )
            drawOval(
                color = Color(0x2A9F5C3B),
                topLeft = Offset(cx + headRx * 0.42f, headCy + headRy * 0.18f),
                size = Size(headRx * 0.34f, headRy * 0.36f)
            )

            // Tapered Hair Sideburns under cap
            val hairCol = Color(0xFF141821)
            drawRoundRect(
                color = hairCol,
                topLeft = Offset(cx - headRx * 0.96f, headCy - headRy * 0.34f),
                size = Size(headRx * 0.19f, headRy * 0.42f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = hairCol,
                topLeft = Offset(cx + headRx * 0.77f, headCy - headRy * 0.34f),
                size = Size(headRx * 0.19f, headRy * 0.42f),
                cornerRadius = CornerRadius(4f, 4f)
            )

            // Under-brim shadow cast onto upper forehead
            drawOval(
                color = Color(0x5A1B1009),
                topLeft = Offset(cx - headRx * 0.86f, headCy - headRy * 0.45f),
                size = Size(headRx * 1.76f, headRy * 0.36f)
            )

            // Realistic Eyebrows & Layered Multi-Tone Eyes
            val eyeY = headCy - headRy * 0.02f
            val eyeOffsetX = headRx * 0.36f
            drawLine(
                color = Color(0xFF1A1D24),
                start = Offset(cx - eyeOffsetX - headRx * 0.18f, eyeY - headRy * 0.18f),
                end = Offset(cx - eyeOffsetX + headRx * 0.16f, eyeY - headRy * 0.13f),
                strokeWidth = 2.7f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF1A1D24),
                start = Offset(cx + eyeOffsetX - headRx * 0.16f, eyeY - headRy * 0.13f),
                end = Offset(cx + eyeOffsetX + headRx * 0.18f, eyeY - headRy * 0.18f),
                strokeWidth = 2.7f,
                cap = StrokeCap.Round
            )
            listOf(-1f, 1f).forEach { dir ->
                val ex = cx + dir * eyeOffsetX + headRx * 0.04f
                // Sclera
                drawOval(
                    color = Color(0xFFF8FAFC),
                    topLeft = Offset(ex - headRx * 0.15f, eyeY - headRy * 0.072f),
                    size = Size(headRx * 0.30f, headRy * 0.138f)
                )
                // Upper eyelid crease + dark lash rim
                drawArc(
                    color = Color(0xFF0F172A),
                    startAngle = 190f,
                    sweepAngle = 160f,
                    useCenter = false,
                    topLeft = Offset(ex - headRx * 0.155f, eyeY - headRy * 0.088f),
                    size = Size(headRx * 0.31f, headRy * 0.125f),
                    style = Stroke(width = 2.1f, cap = StrokeCap.Round)
                )
                // Iris ring + pupil + dual crisp catchlight
                drawCircle(
                    color = Color(0xFF3E2723),
                    radius = headRx * 0.084f,
                    center = Offset(ex + headRx * 0.022f, eyeY)
                )
                drawCircle(
                    color = Color(0xFF090D16),
                    radius = headRx * 0.048f,
                    center = Offset(ex + headRx * 0.025f, eyeY)
                )
                drawCircle(
                    color = Color.White,
                    radius = headRx * 0.026f,
                    center = Offset(ex - headRx * 0.008f, eyeY - headRy * 0.024f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.72f),
                    radius = headRx * 0.013f,
                    center = Offset(ex + headRx * 0.046f, eyeY + headRy * 0.018f)
                )
                // Pro matte eye-black strips under eyes
                drawRoundRect(
                    color = Color(0xDE111318),
                    topLeft = Offset(ex - headRx * 0.13f, eyeY + headRy * 0.125f),
                    size = Size(headRx * 0.26f, headRy * 0.072f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
            }

            // Sculpted Nose Bridge, Highlight & Nostril Curve
            val nosePath = Path().apply {
                moveTo(cx + headRx * 0.04f, headCy - headRy * 0.02f)
                lineTo(cx + headRx * 0.11f, headCy + headRy * 0.25f)
                lineTo(cx - headRx * 0.04f, headCy + headRy * 0.30f)
            }
            drawPath(
                path = nosePath,
                color = Color(0xFF9F6040),
                style = Stroke(width = 2.1f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawLine(
                color = Color(0x70FFF4EC),
                start = Offset(cx + headRx * 0.02f, headCy + headRy * 0.02f),
                end = Offset(cx + headRx * 0.07f, headCy + headRy * 0.22f),
                strokeWidth = 1.6f,
                cap = StrokeCap.Round
            )

            // Detailed Mouth & Chin Dimple Shadow
            val mouthY = headCy + headRy * 0.54f
            if (condition >= 75) {
                drawArc(
                    color = Color(0xFF8E4D37),
                    startAngle = 15f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(cx - headRx * 0.22f, mouthY - 4f),
                    size = Size(headRx * 0.44f, 9f),
                    style = Stroke(width = 2.5f, cap = StrokeCap.Round)
                )
            } else {
                drawLine(
                    color = Color(0xFF8E4D37),
                    start = Offset(cx - headRx * 0.17f, mouthY),
                    end = Offset(cx + headRx * 0.20f, mouthY),
                    strokeWidth = 2.5f,
                    cap = StrokeCap.Round
                )
            }
            drawLine(
                color = Color(0x407A4024),
                start = Offset(cx - headRx * 0.09f, mouthY + headRy * 0.13f),
                end = Offset(cx + headRx * 0.11f, mouthY + headRy * 0.13f),
                strokeWidth = 1.8f,
                cap = StrokeCap.Round
            )

            // 7. PRO 3D EMBROIDERED BASEBALL CAP & MULTI-STITCHED CURVED VISOR
            val capTopY = headCy - headRy * 1.19f
            val capBrimY = headCy - headRy * 0.33f
            val crownPath = Path().apply {
                moveTo(cx - headRx * 1.04f, capBrimY)
                cubicTo(
                    cx - headRx * 1.02f, capTopY - headRy * 0.05f,
                    cx + headRx * 1.02f, capTopY - headRy * 0.05f,
                    cx + headRx * 1.04f, capBrimY
                )
                quadraticTo(cx, capBrimY + headRy * 0.07f, cx - headRx * 1.04f, capBrimY)
                close()
            }
            drawPath(
                path = crownPath,
                brush = Brush.radialGradient(
                    colors = listOf(clubBright, clubPrimary, clubDark),
                    center = Offset(cx - headRx * 0.20f, capTopY + headRy * 0.36f),
                    radius = headRx * 1.48f
                )
            )
            drawPath(crownPath, color = Color(0x36FFFFFF), style = Stroke(width = 1.5f))

            // 6-Panel Stitched Seams following 3D Dome Curvature
            val seamL = Path().apply {
                moveTo(cx, capTopY + headRy * 0.02f)
                quadraticTo(cx - headRx * 0.45f, capTopY + headRy * 0.32f, cx - headRx * 0.62f, capBrimY + headRy * 0.02f)
            }
            val seamR = Path().apply {
                moveTo(cx, capTopY + headRy * 0.02f)
                quadraticTo(cx + headRx * 0.48f, capTopY + headRy * 0.32f, cx + headRx * 0.64f, capBrimY + headRy * 0.02f)
            }
            val seamCenter = Path().apply {
                moveTo(cx + headRx * 0.02f, capTopY + headRy * 0.02f)
                quadraticTo(cx + headRx * 0.14f, (capTopY + capBrimY) * 0.5f, cx + headRx * 0.10f, capBrimY + headRy * 0.03f)
            }
            drawPath(seamL, color = Color.White.copy(alpha = 0.24f), style = Stroke(width = 1.3f))
            drawPath(seamR, color = Color.White.copy(alpha = 0.24f), style = Stroke(width = 1.3f))
            drawPath(seamCenter, color = Color.Black.copy(alpha = 0.22f), style = Stroke(width = 1.1f))

            // Embroidered Eyelet Vents + Squatchee Top Button
            drawCircle(color = Color(0x66000000), radius = 1.9f, center = Offset(cx - headRx * 0.30f, capTopY + headRy * 0.26f))
            drawCircle(color = clubSecondary.copy(alpha = 0.78f), radius = 1.9f, center = Offset(cx - headRx * 0.30f, capTopY + headRy * 0.26f), style = Stroke(width = 1.0f))
            drawCircle(color = Color(0x66000000), radius = 1.9f, center = Offset(cx + headRx * 0.36f, capTopY + headRy * 0.26f))
            drawCircle(color = clubSecondary.copy(alpha = 0.78f), radius = 1.9f, center = Offset(cx + headRx * 0.36f, capTopY + headRy * 0.26f), style = Stroke(width = 1.0f))
            drawOval(
                brush = Brush.verticalGradient(listOf(clubSecondary, blendColor(clubSecondary, clubDark, 0.5f))),
                topLeft = Offset(cx - headRx * 0.14f, capTopY - headRy * 0.04f),
                size = Size(headRx * 0.28f, headRy * 0.11f)
            )

            // Naturally Embroidered 3D Puffy Cap Patch on Front Cap Crown
            val logoCx = cx + headRx * 0.12f
            val logoCy = (capTopY + capBrimY) * 0.54f + headRy * 0.05f
            withTransform({
                scale(scaleX = 0.92f, scaleY = 1.0f, pivot = Offset(logoCx, logoCy))
                rotate(degrees = -3.5f, pivot = Offset(logoCx, logoCy))
            }) {
                val capPatchR = headRx * 0.44f
                fun buildCapShield(scale: Float, dx: Float = 0f, dy: Float = 0f): Path = Path().apply {
                    val sr = capPatchR * scale
                    when (teamStyle) {
                        "power" -> {
                            moveTo(logoCx + dx, logoCy - sr * 0.90f + dy)
                            lineTo(logoCx + sr * 0.56f + dx, logoCy - sr * 0.74f + dy)
                            lineTo(logoCx + sr * 0.88f + dx, logoCy - sr * 0.44f + dy)
                            lineTo(logoCx + sr * 0.78f + dx, logoCy + sr * 0.28f + dy)
                            lineTo(logoCx + dx, logoCy + sr * 0.90f + dy)
                            lineTo(logoCx - sr * 0.78f + dx, logoCy + sr * 0.28f + dy)
                            lineTo(logoCx - sr * 0.88f + dx, logoCy - sr * 0.44f + dy)
                            lineTo(logoCx - sr * 0.56f + dx, logoCy - sr * 0.74f + dy)
                            close()
                        }
                        "speed" -> {
                            val lean = sr * 0.08f
                            moveTo(logoCx + lean + dx, logoCy - sr * 0.90f + dy)
                            lineTo(logoCx + sr * 0.88f + lean * 0.4f + dx, logoCy - sr * 0.50f + dy)
                            lineTo(logoCx + sr * 0.70f + dx, logoCy + sr * 0.28f + dy)
                            lineTo(logoCx - lean + dx, logoCy + sr * 0.90f + dy)
                            lineTo(logoCx - sr * 0.72f + dx, logoCy + sr * 0.28f + dy)
                            lineTo(logoCx - sr * 0.84f + lean * 0.4f + dx, logoCy - sr * 0.50f + dy)
                            close()
                        }
                        else -> {
                            moveTo(logoCx + dx, logoCy - sr * 0.88f + dy)
                            lineTo(logoCx + sr * 0.84f + dx, logoCy - sr * 0.52f + dy)
                            lineTo(logoCx + sr * 0.70f + dx, logoCy + sr * 0.28f + dy)
                            quadraticTo(logoCx + sr * 0.36f + dx, logoCy + sr * 0.76f + dy, logoCx + dx, logoCy + sr * 0.90f + dy)
                            quadraticTo(logoCx - sr * 0.36f + dx, logoCy + sr * 0.76f + dy, logoCx - sr * 0.70f + dx, logoCy + sr * 0.28f + dy)
                            lineTo(logoCx - sr * 0.84f + dx, logoCy - sr * 0.52f + dy)
                            close()
                        }
                    }
                }
                drawPath(buildCapShield(1.04f, dx = 1.0f, dy = 1.3f), color = Color(0x99020408))
                drawPath(buildCapShield(1.02f), color = Color(0xFF04070D))
                drawPath(
                    buildCapShield(0.96f),
                    brush = Brush.radialGradient(
                        colors = listOf(clubBright, clubPrimary, clubDark),
                        center = Offset(logoCx - capPatchR * 0.15f, logoCy - capPatchR * 0.2f),
                        radius = capPatchR * 1.1f
                    )
                )
                drawPath(
                    buildCapShield(0.96f),
                    brush = Brush.linearGradient(listOf(Color(0xFFF8FAFC), clubSecondary, blendColor(clubSecondary, clubDark, 0.5f))),
                    style = Stroke(width = 1.4f, join = StrokeJoin.Round)
                )
                drawPath(
                    buildCapShield(0.80f),
                    color = clubSecondary.copy(alpha = 0.86f),
                    style = Stroke(width = 0.85f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.2f, 1.5f), 0f))
                )

                val logoFontSize = when {
                    capCode.length >= 4 -> 6.5f
                    capCode.length == 3 -> 7.4f
                    else -> 8.6f
                }.sp
                val shadowTxt = textMeasurer.measure(
                    text = capCode,
                    style = TextStyle(
                        color = Color(0xAA04060B),
                        fontSize = logoFontSize,
                        fontWeight = FontWeight.Black,
                        fontFamily = SportsSerifFontFamily
                    )
                )
                drawText(
                    textLayoutResult = shadowTxt,
                    topLeft = Offset(
                        logoCx - shadowTxt.size.width / 2f + 1.2f,
                        logoCy - shadowTxt.size.height / 2f + 1.3f
                    )
                )
                val accentEdgeTxt = textMeasurer.measure(
                    text = capCode,
                    style = TextStyle(
                        color = clubSecondary.copy(alpha = 0.90f),
                        fontSize = logoFontSize,
                        fontWeight = FontWeight.Black,
                        fontFamily = SportsSerifFontFamily
                    )
                )
                drawText(
                    textLayoutResult = accentEdgeTxt,
                    topLeft = Offset(
                        logoCx - accentEdgeTxt.size.width / 2f + 0.6f,
                        logoCy - accentEdgeTxt.size.height / 2f + 0.6f
                    )
                )
                val mainLogoTxt = textMeasurer.measure(
                    text = capCode,
                    style = TextStyle(
                        color = Color(0xFFFAFDF9),
                        fontSize = logoFontSize,
                        fontWeight = FontWeight.Black,
                        fontFamily = SportsSerifFontFamily
                    )
                )
                drawText(
                    textLayoutResult = mainLogoTxt,
                    topLeft = Offset(
                        logoCx - mainLogoTxt.size.width / 2f,
                        logoCy - mainLogoTxt.size.height / 2f
                    )
                )
            }

            // Sculpted Curved 3D Cap Visor with Multi-Row Parallel Stitching & Anti-Glare Underbrim
            val visorUnderPath = Path().apply {
                moveTo(cx - headRx * 0.92f, capBrimY - headRy * 0.01f)
                quadraticTo(cx + headRx * 0.25f, capBrimY - headRy * 0.21f, cx + headRx * 1.52f, capBrimY + headRy * 0.06f)
                quadraticTo(cx + headRx * 0.42f, capBrimY + headRy * 0.22f, cx - headRx * 0.92f, capBrimY + headRy * 0.04f)
                close()
            }
            drawPath(visorUnderPath, color = Color(0xFF0A1412))

            val visorTopPath = Path().apply {
                moveTo(cx - headRx * 0.94f, capBrimY)
                quadraticTo(cx + headRx * 0.22f, capBrimY - headRy * 0.25f, cx + headRx * 1.50f, capBrimY + headRy * 0.04f)
                quadraticTo(cx + headRx * 0.40f, capBrimY + headRy * 0.11f, cx - headRx * 0.94f, capBrimY)
                close()
            }
            drawPath(
                path = visorTopPath,
                brush = Brush.linearGradient(
                    colors = listOf(clubPrimary, clubDark, clubBright),
                    start = Offset(cx - headRx * 0.8f, capBrimY),
                    end = Offset(cx + headRx * 1.48f, capBrimY)
                )
            )
            // Concentric curved brim stitch lines + club edge piping
            listOf(-0.08f, -0.02f).forEach { yShift ->
                drawLine(
                    color = Color.White.copy(alpha = 0.18f),
                    start = Offset(cx - headRx * 0.35f, capBrimY + headRy * yShift),
                    end = Offset(cx + headRx * 1.32f, capBrimY + headRy * (yShift + 0.06f)),
                    strokeWidth = 1.0f
                )
            }
            drawLine(
                color = clubSecondary.copy(alpha = 0.90f),
                start = Offset(cx + headRx * 0.10f, capBrimY + headRy * 0.07f),
                end = Offset(cx + headRx * 1.48f, capBrimY + headRy * 0.04f),
                strokeWidth = 1.9f,
                cap = StrokeCap.Round
            )

            // 8. Dynamic Sculpted Athletic Arms, Compression Sleeves & Pro Baseball Gear
            val armThick = h * 0.049f * bulkScale
            val leftShoulder = Offset(cx - shoulderHalfW * 0.88f, shoulderY + h * 0.042f)
            val rightShoulder = Offset(cx + shoulderHalfW * 0.88f, shoulderY + h * 0.042f)

            // Jersey short sleeves with double cuff stripe
            listOf(leftShoulder, rightShoulder).forEach { sh ->
                drawCircle(
                    brush = Brush.radialGradient(listOf(clubBright, clubPrimary, clubDark)),
                    radius = armThick * 0.88f,
                    center = sh
                )
                drawCircle(
                    color = clubSecondary.copy(alpha = 0.72f),
                    radius = armThick * 0.88f,
                    center = sh,
                    style = Stroke(width = 1.6f)
                )
            }

            if (isPitcher) {
                // Throwing Arm (winding/cocked with layered sleeve, wrist band, speed arcs & 3D baseball)
                val elbowR = Offset(
                    rightShoulder.x + h * 0.105f,
                    rightShoulder.y + h * 0.048f - actionWave * (h * 0.025f)
                )
                val handR = Offset(
                    elbowR.x - h * 0.022f + secondaryWave * (h * 0.020f),
                    elbowR.y - h * 0.125f + actionWave * (h * 0.032f)
                )
                // Dual velocity trails behind throwing hand
                drawArc(
                    color = clubSecondary.copy(alpha = 0.42f),
                    startAngle = 210f,
                    sweepAngle = 82f,
                    useCenter = false,
                    topLeft = Offset(handR.x - h * 0.068f, handR.y - h * 0.068f),
                    size = Size(h * 0.136f, h * 0.136f),
                    style = Stroke(width = 2.8f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = Color.White.copy(alpha = 0.25f),
                    startAngle = 222f,
                    sweepAngle = 58f,
                    useCenter = false,
                    topLeft = Offset(handR.x - h * 0.050f, handR.y - h * 0.050f),
                    size = Size(h * 0.100f, h * 0.100f),
                    style = Stroke(width = 1.6f, cap = StrokeCap.Round)
                )
                // Compression arm sleeve + forearm contour
                drawLine(clubPrimary, rightShoulder, elbowR, strokeWidth = armThick * 0.96f, cap = StrokeCap.Round)
                drawLine(clubDark, elbowR, handR, strokeWidth = armThick * 0.76f, cap = StrokeCap.Round)
                drawLine(Color.White.copy(alpha = 0.20f), elbowR, handR, strokeWidth = armThick * 0.22f, cap = StrokeCap.Round)

                // Wrist sweatband
                val wristR = Offset(
                    elbowR.x + (handR.x - elbowR.x) * 0.80f,
                    elbowR.y + (handR.y - elbowR.y) * 0.80f
                )
                drawCircle(color = clubSecondary, radius = armThick * 0.44f, center = wristR)

                // 3D Cowhide Stitched Baseball in throwing hand
                val ballR = h * 0.033f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, Color(0xFFE2E8F0), Color(0xFF94A3B8)),
                        center = Offset(handR.x - 3f, handR.y - 3f),
                        radius = ballR * 1.25f
                    ),
                    radius = ballR,
                    center = handR
                )
                // Double red horseshoe baseball seams
                drawArc(
                    color = Color(0xFFDC2626),
                    startAngle = 28f,
                    sweepAngle = 124f,
                    useCenter = false,
                    topLeft = Offset(handR.x - ballR * 0.65f, handR.y - ballR * 0.65f),
                    size = Size(ballR * 1.30f, ballR * 1.30f),
                    style = Stroke(width = 1.7f)
                )
                drawArc(
                    color = Color(0xFFDC2626),
                    startAngle = 212f,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = Offset(handR.x - ballR * 0.72f, handR.y - ballR * 0.72f),
                    size = Size(ballR * 1.44f, ballR * 1.44f),
                    style = Stroke(width = 1.5f)
                )

                // Glove Arm tucked dynamically in front of chest
                val elbowL = Offset(leftShoulder.x - h * 0.058f, leftShoulder.y + h * 0.088f)
                val handL = Offset(cx - shoulderHalfW * 0.14f, shoulderY + h * 0.162f + actionWave * (h * 0.010f))
                drawLine(clubDark, leftShoulder, elbowL, strokeWidth = armThick * 0.96f, cap = StrokeCap.Round)
                drawLine(skinMid, elbowL, handL, strokeWidth = armThick * 0.76f, cap = StrokeCap.Round)
                drawLine(skinHighlight.copy(alpha = 0.42f), elbowL, handL, strokeWidth = armThick * 0.24f, cap = StrokeCap.Round)

                // Pro Multi-Panel Leather Pitcher's Glove with Webbing & Finger Stalls
                val gloveR = h * 0.064f
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFE08519), Color(0xFF9A460D), Color(0xFF431904)),
                        center = Offset(handL.x - gloveR * 0.20f, handL.y - gloveR * 0.22f),
                        radius = gloveR * 1.42f
                    ),
                    topLeft = Offset(handL.x - gloveR * 0.98f, handL.y - gloveR * 0.88f),
                    size = Size(gloveR * 1.96f, gloveR * 1.80f)
                )
                // Inner glove pocket shadow
                drawOval(
                    color = Color(0x55290E02),
                    topLeft = Offset(handL.x - gloveR * 0.42f, handL.y - gloveR * 0.35f),
                    size = Size(gloveR * 0.86f, gloveR * 0.76f)
                )
                // Finger stall ridges
                listOf(-0.35f, -0.05f, 0.25f).forEach { fOff ->
                    drawLine(
                        color = Color(0xFF5C2808),
                        start = Offset(handL.x + gloveR * fOff, handL.y - gloveR * 0.76f),
                        end = Offset(handL.x + gloveR * (fOff * 0.65f), handL.y - gloveR * 0.26f),
                        strokeWidth = 1.6f,
                        cap = StrokeCap.Round
                    )
                }
                // Gold leather web pocket lacing & rim piping
                drawArc(
                    color = Color(0xFFFBBF24).copy(alpha = 0.80f),
                    startAngle = 206f,
                    sweepAngle = 128f,
                    useCenter = false,
                    topLeft = Offset(handL.x - gloveR * 0.68f, handL.y - gloveR * 0.68f),
                    size = Size(gloveR * 1.36f, gloveR * 1.15f),
                    style = Stroke(width = 1.9f)
                )
                drawLine(
                    color = Color(0xFFF59E0B),
                    start = Offset(handL.x - gloveR * 0.45f, handL.y - gloveR * 0.48f),
                    end = Offset(handL.x - gloveR * 0.10f, handL.y - gloveR * 0.16f),
                    strokeWidth = 1.4f
                )
                drawLine(
                    color = Color(0xFFF59E0B),
                    start = Offset(handL.x - gloveR * 0.12f, handL.y - gloveR * 0.50f),
                    end = Offset(handL.x - gloveR * 0.42f, handL.y - gloveR * 0.14f),
                    strokeWidth = 1.4f
                )
            } else {
                // Batter Dynamic Ready Stance with Muscular Forearms, Batting Gloves & Lathed Maple Bat
                val waggleDeg = actionWave * 7.5f
                val handsPos = Offset(
                    cx - shoulderHalfW * 0.64f,
                    shoulderY + h * 0.050f + actionWave * (h * 0.014f)
                )
                val elbowBack = Offset(leftShoulder.x - h * 0.078f, leftShoulder.y + h * 0.092f)
                val elbowFront = Offset(rightShoulder.x - h * 0.018f, rightShoulder.y + h * 0.104f)
                val frontHandPos = Offset(handsPos.x + h * 0.022f, handsPos.y + h * 0.016f)

                drawLine(clubDark, leftShoulder, elbowBack, strokeWidth = armThick * 0.96f, cap = StrokeCap.Round)
                drawLine(skinMid, elbowBack, handsPos, strokeWidth = armThick * 0.78f, cap = StrokeCap.Round)
                drawLine(skinHighlight.copy(alpha = 0.40f), elbowBack, handsPos, strokeWidth = armThick * 0.24f, cap = StrokeCap.Round)

                drawLine(clubDark, rightShoulder, elbowFront, strokeWidth = armThick * 0.96f, cap = StrokeCap.Round)
                drawLine(skinMid, elbowFront, frontHandPos, strokeWidth = armThick * 0.78f, cap = StrokeCap.Round)
                drawLine(skinHighlight.copy(alpha = 0.40f), elbowFront, frontHandPos, strokeWidth = armThick * 0.24f, cap = StrokeCap.Round)

                // Realistic Lathed 3D Maple/Ash Baseball Bat + Swing Timing Arc
                withTransform({
                    rotate(degrees = -26f + waggleDeg, pivot = handsPos)
                }) {
                    val batLen = h * 0.44f
                    drawArc(
                        color = clubSecondary.copy(alpha = 0.30f),
                        startAngle = -115f,
                        sweepAngle = 48f,
                        useCenter = false,
                        topLeft = Offset(handsPos.x - batLen * 0.42f, handsPos.y - batLen * 1.02f),
                        size = Size(batLen * 0.84f, batLen * 0.84f),
                        style = Stroke(width = 3.4f, cap = StrokeCap.Round)
                    )
                    val batPath = Path().apply {
                        moveTo(handsPos.x - 4.6f, handsPos.y + h * 0.042f)
                        lineTo(handsPos.x - 3.6f, handsPos.y - batLen * 0.35f)
                        lineTo(handsPos.x - 10.4f, handsPos.y - batLen)
                        quadraticTo(handsPos.x, handsPos.y - batLen - 6.8f, handsPos.x + 10.4f, handsPos.y - batLen)
                        lineTo(handsPos.x + 3.6f, handsPos.y - batLen * 0.35f)
                        lineTo(handsPos.x + 4.6f, handsPos.y + h * 0.042f)
                        close()
                    }
                    drawPath(
                        path = batPath,
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFF6B2D0B), Color(0xFFD97706), Color(0xFFFEF3C7), Color(0xFF85380C)),
                            startX = handsPos.x - 10.5f,
                            endX = handsPos.x + 10.5f
                        )
                    )
                    // Specular wood sheen along barrel
                    drawLine(
                        color = Color.White.copy(alpha = 0.42f),
                        start = Offset(handsPos.x + 1.5f, handsPos.y - batLen * 0.42f),
                        end = Offset(handsPos.x + 2.8f, handsPos.y - batLen * 0.94f),
                        strokeWidth = 2.0f,
                        cap = StrokeCap.Round
                    )
                    // Taped grip + pommel knob + club barrel ring
                    drawRoundRect(
                        color = Color(0xFF0F172A),
                        topLeft = Offset(handsPos.x - 5.6f, handsPos.y - h * 0.056f),
                        size = Size(11.2f, h * 0.098f),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                    drawOval(
                        color = Color(0xFF1E293B),
                        topLeft = Offset(handsPos.x - 7.5f, handsPos.y + h * 0.036f),
                        size = Size(15f, 6.5f)
                    )
                    drawLine(
                        color = clubPrimary,
                        start = Offset(handsPos.x - 6.8f, handsPos.y - batLen * 0.45f),
                        end = Offset(handsPos.x + 6.8f, handsPos.y - batLen * 0.45f),
                        strokeWidth = 3.5f
                    )
                    drawLine(
                        color = clubSecondary,
                        start = Offset(handsPos.x - 6.4f, handsPos.y - batLen * 0.47f),
                        end = Offset(handsPos.x + 6.4f, handsPos.y - batLen * 0.47f),
                        strokeWidth = 1.4f
                    )
                }

                // Pro Two-Tone Padded Batting Gloves
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White, Color(0xFFCBD5E1))),
                    radius = armThick * 0.66f,
                    center = handsPos
                )
                drawCircle(
                    color = clubPrimary,
                    radius = armThick * 0.66f,
                    center = handsPos,
                    style = Stroke(width = 2.2f)
                )
                drawCircle(
                    color = clubSecondary,
                    radius = armThick * 0.22f,
                    center = Offset(handsPos.x - 1.5f, handsPos.y)
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White, Color(0xFFCBD5E1))),
                    radius = armThick * 0.60f,
                    center = frontHandPos
                )
                drawCircle(
                    color = clubPrimary,
                    radius = armThick * 0.60f,
                    center = frontHandPos,
                    style = Stroke(width = 2.0f)
                )
            }
        }
    }
}

@Composable
fun RadarChart(
    axes: List<RadarAxis>,
    ovr: Int,
    modifier: Modifier = Modifier,
    showOvrCenter: Boolean = true,
    chartSize: Dp = 84.dp,
    canvasWidth: Dp = chartSize,
    canvasHeight: Dp = chartSize
) {
    val textMeasurer = rememberTextMeasurer()
    Canvas(modifier = modifier.size(width = canvasWidth, height = canvasHeight)) {
        val isCompactPod = size.minDimension < 78.dp.toPx()
        val cx = size.width / 2f
        val cy = size.height / 2f + if (isCompactPod) 1f else 1.5f
        val maxR = size.minDimension * if (isCompactPod) 0.285f else 0.335f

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
        drawPath(
            outerPath,
            brush = Brush.radialGradient(
                listOf(Color(0x3638BDF8), Color(0x140F172A)),
                center = Offset(cx, cy),
                radius = maxR
            )
        )
        drawPath(outerPath, color = Color(0x78FFFFFF), style = Stroke(width = 1.6f))

        listOf(0.75f, 0.50f, 0.25f).forEach { ring ->
            val ringPath = Path().apply {
                (0 until 5).forEach { i ->
                    val pt = point(i, ring)
                    if (i == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                }
                close()
            }
            drawPath(ringPath, color = Color(0x30FFFFFF), style = Stroke(width = 0.9f))
        }
        (0 until 5).forEach { i ->
            drawLine(color = Color(0x2EFFFFFF), start = Offset(cx, cy), end = point(i, 1f), strokeWidth = 1f)
        }

        if (axes.size == 5) {
            val statShadowPath = Path().apply {
                axes.forEachIndexed { i, axis ->
                    val r = (axis.value / 100f).coerceIn(0.18f, 1.0f)
                    val pt = point(i, r)
                    if (i == 0) moveTo(pt.x + 1.5f, pt.y + 2f) else lineTo(pt.x + 1.5f, pt.y + 2f)
                }
                close()
            }
            drawPath(statShadowPath, color = Color(0x66030509))

            val statPath = Path().apply {
                axes.forEachIndexed { i, axis ->
                    val r = (axis.value / 100f).coerceIn(0.18f, 1.0f)
                    val pt = point(i, r)
                    if (i == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                }
                close()
            }
            drawPath(
                statPath,
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x9CB4F51E), Color(0x4500D2FF)),
                    center = Offset(cx, cy),
                    radius = maxR
                )
            )
            drawPath(statPath, color = AccentLime, style = Stroke(width = 2.6f))

            axes.forEachIndexed { i, axis ->
                val r = (axis.value / 100f).coerceIn(0.18f, 1.0f)
                val vPt = point(i, r)
                drawCircle(color = AccentLime.copy(alpha = 0.45f), radius = if (isCompactPod) 3.6f else 4.6f, center = vPt)
                drawCircle(color = Color.White, radius = if (isCompactPod) 1.8f else 2.3f, center = vPt)

                val angle = (-90.0 + i * 72.0) * PI / 180.0
                val labelRadius = maxR + size.minDimension * if (isCompactPod) 0.145f else 0.13f
                val lx = cx + (labelRadius * cos(angle)).toFloat()
                val ly = cy + (labelRadius * sin(angle)).toFloat()
                val measured = textMeasurer.measure(
                    axis.label,
                    TextStyle(
                        color = Color(0xFFF3F4F6),
                        fontSize = if (isCompactPod) 7.sp else 8.4.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = OutfitFontFamily
                    )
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
            drawCircle(color = Color(0x55B4F51E), radius = 6.5f, center = Offset(cx, cy))
            drawCircle(color = AccentLime, radius = 2.8f, center = Offset(cx, cy))
        }
    }
}

@Composable
fun PlayerPortraitCanvas(
    teamName: String,
    modifier: Modifier = Modifier
) {
    val brand = remember(teamName) { GameCatalog.getTeamBrand(teamName) }
    val primary = Color(brand.accentHex)
    val secondary = Color(brand.secondaryHex)
    val textMeasurer = rememberTextMeasurer()
    val shortTeam = remember(brand, teamName) { brand.code.ifBlank { teamName.take(4) } }
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF1F2937), Color(0xFF0A0F1A)))
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(primary.copy(alpha = 0.34f), Color.Transparent), center = Offset(w * 0.5f, h * 0.36f), radius = w * 0.62f),
            radius = w * 0.62f,
            center = Offset(w * 0.5f, h * 0.36f)
        )

        val jersey = Path().apply {
            moveTo(w * 0.16f, h)
            quadraticTo(w * 0.2f, h * 0.70f, w * 0.5f, h * 0.70f)
            quadraticTo(w * 0.8f, h * 0.70f, w * 0.84f, h)
            close()
        }
        drawPath(jersey, brush = Brush.verticalGradient(listOf(Color(0xFFF8FAFC), Color(0xFFCBD5E1))))
        drawPath(jersey, color = Color(0xFF94A3B8), style = Stroke(width = 1.5f))

        val trim = Path().apply {
            moveTo(w * 0.36f, h * 0.70f)
            lineTo(w * 0.5f, h * 0.88f)
            lineTo(w * 0.64f, h * 0.70f)
        }
        drawPath(trim, color = primary, style = Stroke(width = 2.8f))

        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFC98B6A), Color(0xFFE0AC8B))),
            topLeft = Offset(w * 0.42f, h * 0.58f),
            size = Size(w * 0.16f, h * 0.14f)
        )
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFE4CE), Color(0xFFF3C5A8), Color(0xFFC28766)),
                center = Offset(w * 0.44f, h * 0.38f),
                radius = w * 0.30f
            ),
            topLeft = Offset(w * 0.28f, h * 0.21f),
            size = Size(w * 0.44f, h * 0.42f)
        )

        // Natural Embroidered Baseball Cap with Beveled Sports Serif Monogram
        drawArc(
            brush = Brush.verticalGradient(listOf(primary, Color(0xFF090D16))),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.25f, h * 0.12f),
            size = Size(w * 0.50f, h * 0.35f)
        )
        val portraitVisor = Path().apply {
            moveTo(w * 0.25f, h * 0.29f)
            quadraticTo(w * 0.54f, h * 0.24f, w * 0.84f, h * 0.31f)
            quadraticTo(w * 0.52f, h * 0.34f, w * 0.25f, h * 0.32f)
            close()
        }
        drawPath(portraitVisor, brush = Brush.horizontalGradient(listOf(primary, secondary.copy(alpha = 0.85f))))
        // Framed embroidered cap crest patch + beveled sports serif monogram
        val pPatchCx = w * 0.50f
        val pPatchCy = h * 0.205f
        val pPatchR = w * 0.115f
        val pPatch = Path().apply {
            moveTo(pPatchCx, pPatchCy - pPatchR * 0.88f)
            lineTo(pPatchCx + pPatchR * 0.86f, pPatchCy - pPatchR * 0.50f)
            lineTo(pPatchCx + pPatchR * 0.70f, pPatchCy + pPatchR * 0.34f)
            lineTo(pPatchCx, pPatchCy + pPatchR * 0.88f)
            lineTo(pPatchCx - pPatchR * 0.70f, pPatchCy + pPatchR * 0.34f)
            lineTo(pPatchCx - pPatchR * 0.86f, pPatchCy - pPatchR * 0.50f)
            close()
        }
        drawPath(pPatch, color = Color(0xCC04070D))
        drawPath(pPatch, color = secondary.copy(alpha = 0.92f), style = Stroke(width = 1.25f, join = StrokeJoin.Round))
        val capTxtShadow = textMeasurer.measure(
            shortTeam,
            TextStyle(color = Color(0xCC04060B), fontSize = 6.8.sp, fontWeight = FontWeight.Black, fontFamily = SportsSerifFontFamily)
        )
        val capTxtBevel = textMeasurer.measure(
            shortTeam,
            TextStyle(color = secondary, fontSize = 6.8.sp, fontWeight = FontWeight.Black, fontFamily = SportsSerifFontFamily)
        )
        val capTxt = textMeasurer.measure(
            shortTeam,
            TextStyle(color = Color.White, fontSize = 6.8.sp, fontWeight = FontWeight.Black, fontFamily = SportsSerifFontFamily)
        )
        val cTx = pPatchCx - capTxt.size.width / 2f
        val cTy = pPatchCy - capTxt.size.height / 2f
        drawText(capTxtShadow, topLeft = Offset(cTx + 1.0f, cTy + 1.1f))
        drawText(capTxtBevel, topLeft = Offset(cTx + 0.45f, cTy + 0.45f))
        drawText(capTxt, topLeft = Offset(cTx, cTy))

        drawCircle(color = Color(0xFF111827), radius = 3f, center = Offset(w * 0.41f, h * 0.43f))
        drawCircle(color = Color(0xFF111827), radius = 3f, center = Offset(w * 0.59f, h * 0.43f))
        drawArc(
            color = Color(0xFF9A5B42),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(w * 0.44f, h * 0.495f),
            size = Size(w * 0.12f, h * 0.06f),
            style = Stroke(width = 2f)
        )

        // Metallic Embroidered Crest Border Frame
        drawRoundRect(
            color = secondary.copy(alpha = 0.72f),
            topLeft = Offset(2f, 2f),
            size = Size(w - 4f, h - 4f),
            cornerRadius = CornerRadius(10f, 10f),
            style = Stroke(width = 2f)
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.42f),
            topLeft = Offset(5f, 5f),
            size = Size(w - 10f, h - 10f),
            cornerRadius = CornerRadius(8f, 8f),
            style = Stroke(
                width = 1.1f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 3f), 0f)
            )
        )
    }
}

internal fun drawStarMotif(
    scope: androidx.compose.ui.graphics.drawscope.DrawScope,
    cx: Float,
    cy: Float,
    outerR: Float,
    colorTop: Color,
    colorBot: Color
) {
    val star = Path().apply {
        val innerR = outerR * 0.44f
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) outerR else innerR
            val angle = (-90.0 + i * 36.0) * PI / 180.0
            val px = cx + (r * cos(angle)).toFloat()
            val py = cy + (r * sin(angle)).toFloat()
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
    scope.drawPath(star, brush = Brush.verticalGradient(listOf(Color.White, colorTop, colorBot)))
    scope.drawPath(star, color = Color(0xAA030508), style = Stroke(width = (outerR * 0.14f).coerceAtLeast(0.7f)))
}

@Composable
fun ClubLogoBadge(
    teamName: String,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier,
    showBanner: Boolean = size >= 30.dp,
    variant: CrestVariant = CrestVariant.AUTO,
    role: String = ""
) {
    ProClubCrestBadge(
        teamName = teamName,
        size = size,
        modifier = modifier,
        showBanner = showBanner,
        variant = variant,
        role = role
    )
}

/**
 * Integrated 3D Sports Emblem Crest Logo combining:
 * 1) Dynamic baseball character action silhouette + speed arcs
 * 2) Crossed 3D bats, stitched baseball & championship stars motif
 * 3) Multi-layered 3D beveled club shield frame + metallic embroidery stitching
 * 4) Flowing 3D folded position/grade ribbon banner
 * 5) 3D beveled Bold Sports Serif typography
 */
@Composable
fun SportsEmblemCrestCanvas(
    teamName: String,
    role: String,
    pos: String,
    gradeOrOvrLabel: String,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp
) {
    val brand = remember(teamName) { GameCatalog.getTeamBrand(teamName) }
    val code = remember(brand, teamName) { brand.code.ifBlank { teamName.take(3).uppercase() } }
    val textMeasurer = rememberTextMeasurer()
    val isPitcher = role == "pitcher"

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val cy = h * 0.46f
        val r = minOf(w, h) * 0.46f

        val primary = Color(brand.accentHex)
        val secondary = Color(brand.secondaryHex)
        val brightPrimary = blendColor(primary, Color.White, 0.28f)
        val darkPrimary = blendColor(primary, Color(0xFF04070E), 0.74f)
        val goldTop = Color(0xFFFEF08A)
        val goldMid = Color(0xFFFACC15)
        val goldBot = Color(0xFF92400E)

        // 0. Dark Carbon Medallion Glow + Stadium Floodlight Dual Rim
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xCC060912), primary.copy(alpha = 0.28f), secondary.copy(alpha = 0.10f), Color.Transparent),
                center = Offset(cx, cy),
                radius = r * 1.28f
            ),
            radius = r * 1.28f,
            center = Offset(cx, cy)
        )

        // 1. Style & Role-driven Flanks behind the Crest Shield
        when {
            brand.style == "speed" -> {
                listOf(-1f, 1f).forEach { dir ->
                    for (i in 0..1) {
                        val yBase = cy - r * (0.24f - i * 0.22f)
                        val span = r * (1.16f - i * 0.12f)
                        val wing = Path().apply {
                            moveTo(cx + dir * r * 0.60f, yBase)
                            lineTo(cx + dir * span, yBase - r * (0.24f - i * 0.04f))
                            lineTo(cx + dir * (span - r * 0.14f), yBase + r * 0.07f)
                            lineTo(cx + dir * r * 0.60f, yBase + r * 0.14f)
                            close()
                        }
                        drawPath(wing, brush = Brush.horizontalGradient(listOf(goldMid, Color.White, goldBot)))
                        drawPath(wing, color = Color(0xCC04060B), style = Stroke(width = 0.9f))
                    }
                }
            }
            brand.style == "power" -> {
                listOf(-1f, 1f).forEach { dir ->
                    val spark = Path().apply {
                        moveTo(cx + dir * r * 0.72f, cy - r * 0.42f)
                        lineTo(cx + dir * r * 1.12f, cy - r * 0.56f)
                        lineTo(cx + dir * r * 0.92f, cy - r * 0.18f)
                        lineTo(cx + dir * r * 1.08f, cy + r * 0.04f)
                        lineTo(cx + dir * r * 0.72f, cy + r * 0.10f)
                        close()
                    }
                    drawPath(spark, brush = Brush.horizontalGradient(listOf(secondary, Color(0xFFF97316), Color.Transparent)))
                }
            }
            else -> {
                listOf(-1f, 1f).forEach { dir ->
                    for (i in 0..1) {
                        val ly = cy + r * (0.20f - i * 0.26f)
                        val lx = cx + dir * r * (0.82f + i * 0.06f)
                        val leaf = Path().apply {
                            moveTo(lx, ly)
                            quadraticTo(lx + dir * r * 0.22f, ly - r * 0.14f, lx + dir * r * 0.18f, ly - r * 0.26f)
                            quadraticTo(lx - dir * r * 0.04f, ly - r * 0.14f, lx, ly)
                            close()
                        }
                        drawPath(leaf, brush = Brush.verticalGradient(listOf(goldTop, goldMid, goldBot)))
                        drawPath(leaf, color = Color(0xCC04060B), style = Stroke(width = 0.75f))
                    }
                }
            }
        }
        listOf(-40f, 40f).forEach { deg ->
            withTransform({ rotate(degrees = deg, pivot = Offset(cx, cy)) }) {
                val batPath = Path().apply {
                    moveTo(cx - r * 0.045f, cy + r * 0.96f)
                    lineTo(cx - r * 0.032f, cy - r * 0.10f)
                    lineTo(cx - r * 0.092f, cy - r * 0.96f)
                    quadraticTo(cx, cy - r * 1.05f, cx + r * 0.092f, cy - r * 0.96f)
                    lineTo(cx + r * 0.032f, cy - r * 0.10f)
                    lineTo(cx + r * 0.045f, cy + r * 0.96f)
                    close()
                }
                drawPath(
                    path = batPath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF78350F), Color(0xFFF59E0B), Color(0xFFFEF3C7), Color(0xFF78350F)),
                        startX = cx - r * 0.10f,
                        endX = cx + r * 0.10f
                    )
                )
                drawPath(batPath, color = Color(0xCC04060B), style = Stroke(width = 1.1f))
                drawCircle(color = Color(0xFF1E293B), radius = r * 0.068f, center = Offset(cx, cy + r * 0.98f))
            }
        }

        // 2. 3D Extruded Shield Crest Body + Bevel Rim + Metallic Embroidery (Style-Adaptive)
        fun buildShield(scale: Float, yShift: Float = 0f): Path = Path().apply {
            val sr = r * scale
            when (brand.style) {
                "power" -> {
                    moveTo(cx, cy - sr * 0.94f + yShift)
                    lineTo(cx + sr * 0.56f, cy - sr * 0.80f + yShift)
                    lineTo(cx + sr * 0.94f, cy - sr * 0.52f + yShift)
                    lineTo(cx + sr * 0.84f, cy + sr * 0.24f + yShift)
                    lineTo(cx + sr * 0.56f, cy + sr * 0.66f + yShift)
                    lineTo(cx, cy + sr * 0.98f + yShift)
                    lineTo(cx - sr * 0.56f, cy + sr * 0.66f + yShift)
                    lineTo(cx - sr * 0.84f, cy + sr * 0.24f + yShift)
                    lineTo(cx - sr * 0.94f, cy - sr * 0.52f + yShift)
                    lineTo(cx - sr * 0.56f, cy - sr * 0.80f + yShift)
                    close()
                }
                "speed" -> {
                    val lean = sr * 0.07f
                    moveTo(cx + lean, cy - sr * 0.94f + yShift)
                    lineTo(cx + sr * 0.92f + lean * 0.6f, cy - sr * 0.56f + yShift)
                    lineTo(cx + sr * 0.72f, cy + sr * 0.26f + yShift)
                    quadraticTo(cx + sr * 0.36f, cy + sr * 0.76f + yShift, cx - lean, cy + sr * 0.98f + yShift)
                    quadraticTo(cx - sr * 0.42f, cy + sr * 0.76f + yShift, cx - sr * 0.76f, cy + sr * 0.26f + yShift)
                    lineTo(cx - sr * 0.88f + lean * 0.6f, cy - sr * 0.56f + yShift)
                    close()
                }
                else -> {
                    moveTo(cx, cy - sr * 0.92f + yShift)
                    quadraticTo(cx + sr * 0.48f, cy - sr * 0.88f + yShift, cx + sr * 0.90f, cy - sr * 0.62f + yShift)
                    lineTo(cx + sr * 0.78f, cy + sr * 0.25f + yShift)
                    quadraticTo(cx + sr * 0.46f, cy + sr * 0.80f + yShift, cx, cy + sr * 0.98f + yShift)
                    quadraticTo(cx - sr * 0.46f, cy + sr * 0.80f + yShift, cx - sr * 0.78f, cy + sr * 0.25f + yShift)
                    lineTo(cx - sr * 0.90f, cy - sr * 0.62f + yShift)
                    quadraticTo(cx - sr * 0.48f, cy - sr * 0.88f + yShift, cx, cy - sr * 0.92f + yShift)
                    close()
                }
            }
        }

        // Extruded cast shadow, 3D dark steel side wall, and high-contrast outer silhouette
        drawPath(buildShield(0.97f, r * 0.12f), color = Color(0xDD020408))
        drawPath(buildShield(0.98f, r * 0.055f), color = Color(0xFF1E293B))
        drawPath(buildShield(1.00f), color = Color(0xFF020409))
        // Metallic PBR beveled outer rim + subtle battle scuff
        val outerShield = buildShield(0.94f)
        drawPath(
            path = outerShield,
            brush = Brush.linearGradient(
                colors = listOf(Color.White, goldTop, goldMid, secondary, Color(0xFF1E293B)),
                start = Offset(cx - r, cy - r),
                end = Offset(cx + r, cy + r)
            )
        )
        drawPath(outerShield, color = Color.White.copy(alpha = 0.72f), style = Stroke(width = 1.4f))

        // Inner sculpted PBR leather/twill enamel field
        val innerShield = buildShield(0.83f)
        drawPath(
            path = innerShield,
            brush = Brush.radialGradient(
                colors = listOf(brightPrimary, primary, darkPrimary),
                center = Offset(cx - r * 0.18f, cy - r * 0.24f),
                radius = r * 1.18f
            )
        )
        // Carbon/twill crosshatch weave + club identity motif watermark + battle scuff
        clipPath(innerShield) {
            val step = (r * 0.18f).coerceAtLeast(3.4f)
            var gx = cx - r * 1.4f
            while (gx < cx + r * 1.4f) {
                drawLine(
                    color = Color.White.copy(alpha = 0.05f),
                    start = Offset(gx, cy - r),
                    end = Offset(gx + r * 0.7f, cy + r),
                    strokeWidth = 0.9f
                )
                gx += step
            }
            drawTeamMotif(
                motif = brand.motif,
                cx = cx,
                cy = cy - r * 0.10f,
                r = r * 0.54f,
                accent = goldTop,
                secondary = secondary,
                alphaScale = 0.28f
            )
            drawLine(
                color = Color.White.copy(alpha = 0.18f),
                start = Offset(cx - r * 0.52f, cy + r * 0.28f),
                end = Offset(cx - r * 0.30f, cy + r * 0.16f),
                strokeWidth = 1.1f,
                cap = StrokeCap.Round
            )
        }
        val sheenHalf = Path().apply {
            moveTo(cx - r * 0.72f, cy - r * 0.50f)
            lineTo(cx + r * 0.72f, cy - r * 0.50f)
            lineTo(cx + r * 0.10f, cy + r * 0.15f)
            lineTo(cx - r * 0.66f, cy + r * 0.15f)
            close()
        }
        drawPath(sheenHalf, color = Color.White.copy(alpha = 0.14f))

        // Metallic Embroidery Double Stitch Thread inside shield border (shadow thread + bright metallic yarn)
        val stitchShield = buildShield(0.76f)
        drawPath(
            path = buildShield(0.76f, yShift = 0.8f),
            color = Color(0xBB030509),
            style = Stroke(
                width = (r * 0.048f).coerceAtLeast(1.1f),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(r * 0.15f, r * 0.09f), 0f)
            )
        )
        drawPath(
            path = stitchShield,
            color = goldTop.copy(alpha = 0.88f),
            style = Stroke(
                width = (r * 0.042f).coerceAtLeast(1.0f),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(r * 0.15f, r * 0.09f), 0f)
            )
        )

        // 3. Top Stitched 3D Baseball Emblem + Flanking Championship Stars
        val ballCenter = Offset(cx, cy - r * 0.68f)
        val ballR = (r * 0.17f).coerceAtLeast(4.2f)
        drawCircle(
            brush = Brush.radialGradient(listOf(Color.White, Color(0xFFE2E8F0), Color(0xFF94A3B8))),
            radius = ballR,
            center = ballCenter
        )
        drawCircle(color = goldMid, radius = ballR, center = ballCenter, style = Stroke(width = 1.1f))
        drawArc(
            color = Color(0xFFDC2626),
            startAngle = -55f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(ballCenter.x - ballR * 0.72f, ballCenter.y - ballR * 0.58f),
            size = Size(ballR * 0.72f, ballR * 1.16f),
            style = Stroke(width = 1.2f)
        )
        drawArc(
            color = Color(0xFFDC2626),
            startAngle = 125f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(ballCenter.x, ballCenter.y - ballR * 0.58f),
            size = Size(ballR * 0.72f, ballR * 1.16f),
            style = Stroke(width = 1.2f)
        )
        drawStarMotif(this, cx - r * 0.36f, cy - r * 0.56f, r * 0.095f, goldTop, goldBot)
        drawStarMotif(this, cx + r * 0.36f, cy - r * 0.56f, r * 0.095f, goldTop, goldBot)

        // 4. Dynamic Angled Action Character Silhouette + Velocity Arcs inside Crest Core
        drawArc(
            color = Color.White.copy(alpha = 0.50f),
            startAngle = 195f,
            sweepAngle = 125f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.54f, cy - r * 0.44f),
            size = Size(r * 1.08f, r * 0.84f),
            style = Stroke(width = (r * 0.06f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
        )
        drawArc(
            color = goldMid.copy(alpha = 0.68f),
            startAngle = 210f,
            sweepAngle = 92f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.44f, cy - r * 0.36f),
            size = Size(r * 0.88f, r * 0.70f),
            style = Stroke(width = (r * 0.04f).coerceAtLeast(1.0f), cap = StrokeCap.Round)
        )
        val silColor = Color(0xECF8FAFC)
        if (isPitcher) {
            // Dynamic high-kick pitcher silhouette
            drawCircle(color = silColor, radius = r * 0.11f, center = Offset(cx - r * 0.06f, cy - r * 0.30f))
            drawLine(silColor, Offset(cx - r * 0.06f, cy - r * 0.19f), Offset(cx - r * 0.12f, cy + r * 0.12f), strokeWidth = r * 0.11f, cap = StrokeCap.Round)
            drawLine(silColor, Offset(cx - r * 0.12f, cy + r * 0.12f), Offset(cx - r * 0.28f, cy + r * 0.40f), strokeWidth = r * 0.085f, cap = StrokeCap.Round)
            drawLine(silColor, Offset(cx - r * 0.10f, cy + r * 0.10f), Offset(cx + r * 0.24f, cy + r * 0.28f), strokeWidth = r * 0.085f, cap = StrokeCap.Round)
            drawLine(silColor, Offset(cx - r * 0.06f, cy - r * 0.16f), Offset(cx + r * 0.30f, cy - r * 0.36f), strokeWidth = r * 0.07f, cap = StrokeCap.Round)
        } else {
            // Dynamic coiled power-swing batter silhouette
            drawCircle(color = silColor, radius = r * 0.11f, center = Offset(cx + r * 0.04f, cy - r * 0.30f))
            drawLine(silColor, Offset(cx + r * 0.02f, cy - r * 0.19f), Offset(cx - r * 0.06f, cy + r * 0.12f), strokeWidth = r * 0.115f, cap = StrokeCap.Round)
            drawLine(silColor, Offset(cx - r * 0.06f, cy + r * 0.12f), Offset(cx - r * 0.26f, cy + r * 0.38f), strokeWidth = r * 0.085f, cap = StrokeCap.Round)
            drawLine(silColor, Offset(cx - r * 0.04f, cy + r * 0.12f), Offset(cx + r * 0.22f, cy + r * 0.38f), strokeWidth = r * 0.085f, cap = StrokeCap.Round)
            drawLine(goldTop, Offset(cx - r * 0.16f, cy - r * 0.14f), Offset(cx + r * 0.38f, cy - r * 0.42f), strokeWidth = r * 0.06f, cap = StrokeCap.Round)
        }

        // 5. 3D Beveled Bold Sports Serif Team Code across Crest Chest (4-way crisp outline)
        val codeFont = (size.value * (if (code.length >= 3) 0.19f else 0.23f)).coerceIn(8.5f, 22f).sp
        val codeShadow = textMeasurer.measure(
            code,
            TextStyle(color = Color(0xF0020409), fontSize = codeFont, fontWeight = FontWeight.Black, fontFamily = SportsSerifFontFamily)
        )
        val codeBevel = textMeasurer.measure(
            code,
            TextStyle(color = goldMid, fontSize = codeFont, fontWeight = FontWeight.Black, fontFamily = SportsSerifFontFamily)
        )
        val codeMain = textMeasurer.measure(
            code,
            TextStyle(color = Color.White, fontSize = codeFont, fontWeight = FontWeight.Black, fontFamily = SportsSerifFontFamily)
        )
        val codeX = cx - codeMain.size.width / 2f
        val codeY = cy + r * 0.06f
        drawText(codeShadow, topLeft = Offset(codeX - 0.8f, codeY))
        drawText(codeShadow, topLeft = Offset(codeX + 0.8f, codeY))
        drawText(codeShadow, topLeft = Offset(codeX + 1.8f, codeY + 2.2f))
        drawText(codeBevel, topLeft = Offset(codeX + 0.8f, codeY + 0.9f))
        drawText(codeMain, topLeft = Offset(codeX, codeY))

        // 6. Flowing 3D Folded Position/Grade Ribbon Banner at Lower Crest
        val ribTop = cy + r * 0.48f
        val ribBot = cy + r * 0.82f
        val ribW = r * 1.92f
        // Ribbon folded side tails
        val leftTail = Path().apply {
            moveTo(cx - ribW * 0.50f, ribTop + r * 0.06f)
            lineTo(cx - ribW * 0.58f, ribBot + r * 0.08f)
            lineTo(cx - ribW * 0.42f, ribBot + r * 0.08f)
            close()
        }
        val rightTail = Path().apply {
            moveTo(cx + ribW * 0.50f, ribTop + r * 0.06f)
            lineTo(cx + ribW * 0.58f, ribBot + r * 0.08f)
            lineTo(cx + ribW * 0.42f, ribBot + r * 0.08f)
            close()
        }
        drawPath(leftTail, color = goldBot)
        drawPath(rightTail, color = goldBot)

        val ribbonBody = Path().apply {
            moveTo(cx - ribW * 0.50f, ribTop)
            quadraticTo(cx, ribTop + r * 0.09f, cx + ribW * 0.50f, ribTop)
            lineTo(cx + ribW * 0.46f, ribBot)
            quadraticTo(cx, ribBot + r * 0.09f, cx - ribW * 0.46f, ribBot)
            close()
        }
        drawPath(
            path = ribbonBody,
            brush = Brush.verticalGradient(listOf(goldTop, goldMid, goldBot))
        )
        drawPath(ribbonBody, color = Color.White.copy(alpha = 0.72f), style = Stroke(width = 1.2f))

        val ribbonStr = "$pos · $gradeOrOvrLabel"
        val ribFont = (size.value * 0.115f).coerceIn(7.5f, 12.5f).sp
        val ribMeasured = textMeasurer.measure(
            ribbonStr,
            TextStyle(color = Color(0xFF0A0D16), fontSize = ribFont, fontWeight = FontWeight.Black, fontFamily = SportsSerifFontFamily)
        )
        drawText(
            ribMeasured,
            topLeft = Offset(cx - ribMeasured.size.width / 2f, (ribTop + ribBot) * 0.5f - ribMeasured.size.height / 2f + r * 0.03f)
        )
    }
}

