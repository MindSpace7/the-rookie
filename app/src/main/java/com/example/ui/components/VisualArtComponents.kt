package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.example.data.GameCatalog
import com.example.data.OwnedSkill
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun skillBannerBrush(grade: String): Brush = when (grade) {
    "SS", "레전드" -> Brush.linearGradient(listOf(Color(0xFF854D0E), Color(0xFF3A1F05), Color(0xFF140D04)))
    "S", "플래티넘" -> Brush.linearGradient(listOf(Color(0xFF6B21A8), Color(0xFF2B1247), Color(0xFF120A1E)))
    "A" -> Brush.linearGradient(listOf(Color(0xFF0C4A6E), Color(0xFF10243C), Color(0xFF0A111D)))
    "골드" -> Brush.linearGradient(listOf(Color(0xFF78350F), Color(0xFF38230A), Color(0xFF141008)))
    "B" -> Brush.linearGradient(listOf(Color(0xFF064E3B), Color(0xFF0A2420), Color(0xFF091217)))
    "실버" -> Brush.linearGradient(listOf(Color(0xFF475569), Color(0xFF1E293B), Color(0xFF0F172A)))
    "브론즈" -> Brush.linearGradient(listOf(Color(0xFF7C2D12), Color(0xFF33180C), Color(0xFF140C08)))
    else -> Brush.linearGradient(listOf(Color(0xFF252B3B), Color(0xFF161A25), Color(0xFF0E1017)))
}

fun getSkillStatPillText(sk: OwnedSkill): String = when (sk.type) {
    "income" -> "+${sk.value}% 수익"
    "train" -> when (sk.stat) {
        "expPct" -> "EXP +${sk.value}%"
        "hpSave" -> "체력 -${sk.value}%"
        else -> "${GameCatalog.getStatKoreanName(sk.stat)} +${sk.value}"
    }
    else -> "${GameCatalog.getStatKoreanName(sk.stat)} +${sk.value}"
}

private fun gradePalette(grade: String): Pair<Color, Color> = when (grade) {
    "SS", "레전드" -> GradeSS to Color(0xFFB45309)
    "S", "플래티넘" -> GradeS to Color(0xFF6B21A8)
    "A" -> GradeA to Color(0xFF0369A1)
    "골드" -> Color(0xFFF59E0B) to Color(0xFF92400E)
    "B" -> GradeB to Color(0xFF047857)
    "실버" -> Color(0xFFCBD5E1) to Color(0xFF475569)
    "브론즈" -> Color(0xFFCD7F32) to Color(0xFF7C2D12)
    else -> GradeC to Color(0xFF475569)
}

@Composable
fun SkillCardArtCanvas(
    grade: String,
    iconType: String,
    modifier: Modifier = Modifier
) {
    val (cLight, cDark) = gradePalette(grade)
    val textMeasurer = rememberTextMeasurer()

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(skillBannerBrush(grade))
    ) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.52f

        // 3D Studio Radial Spotlight & Perspective Floor Grid
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(cLight.copy(alpha = 0.45f), cDark.copy(alpha = 0.16f), Color.Transparent),
                center = Offset(cx, cy),
                radius = w * 0.50f
            )
        )
        for (gx in 1..3) {
            val px = w * (gx / 4f)
            drawLine(
                color = Color.White.copy(alpha = 0.05f),
                start = Offset(cx + (px - cx) * 0.65f, 0f),
                end = Offset(px, h),
                strokeWidth = 1f
            )
        }
        drawLine(
            color = cLight.copy(alpha = 0.24f),
            start = Offset(0f, h * 0.88f),
            end = Offset(w, h * 0.14f),
            strokeWidth = 2.6f
        )
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color.White.copy(alpha = 0.16f), Color.Transparent, Color.Black.copy(alpha = 0.36f)),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )
        drawRect(
            color = cLight.copy(alpha = 0.58f),
            topLeft = Offset(1.5f, 1.5f),
            size = Size(w - 3f, h - 3f),
            style = Stroke(width = 2.0f)
        )
        drawRect(
            color = Color.White.copy(alpha = 0.30f),
            topLeft = Offset(4.5f, 4.5f),
            size = Size((w - 9f).coerceAtLeast(4f), (h - 9f).coerceAtLeast(4f)),
            style = Stroke(
                width = 1.2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f)
            )
        )

        // Contact floor shadow under emblem
        drawOval(
            color = Color(0x9904060B),
            topLeft = Offset(cx - h * 0.28f, h * 0.80f),
            size = Size(h * 0.56f, h * 0.12f)
        )

        when (iconType) {
            "fireball", "flame" -> {
                // 3D Blazing Comet Baseball
                val trail = Path().apply {
                    moveTo(cx - w * 0.22f, cy - h * 0.12f)
                    lineTo(cx + w * 0.02f, cy - h * 0.24f)
                    lineTo(cx - w * 0.04f, cy)
                    lineTo(cx + w * 0.02f, cy + h * 0.24f)
                    lineTo(cx - w * 0.22f, cy + h * 0.12f)
                    lineTo(cx - w * 0.12f, cy)
                    close()
                }
                drawPath(trail, brush = Brush.horizontalGradient(listOf(Color.Transparent, cLight.copy(alpha = 0.85f), Color.White)))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, cLight, cDark),
                        center = Offset(cx + w * 0.04f, cy - h * 0.06f),
                        radius = h * 0.32f
                    ),
                    radius = h * 0.26f,
                    center = Offset(cx + w * 0.06f, cy)
                )
                drawArc(
                    color = Color(0xFFEF4444),
                    startAngle = -55f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(cx + w * 0.02f, cy - h * 0.18f),
                    size = Size(h * 0.24f, h * 0.36f),
                    style = Stroke(width = 1.6f)
                )
            }
            "bat_hit", "clutch" -> {
                // 3D Extruded Bat Barrel + Impact Starburst + Baseball
                val batShadow = Path().apply {
                    moveTo(cx - w * 0.16f, h * 0.80f)
                    lineTo(cx + w * 0.10f, h * 0.22f)
                    lineTo(cx + w * 0.15f, h * 0.32f)
                    lineTo(cx - w * 0.12f, h * 0.86f)
                    close()
                }
                drawPath(batShadow, color = Color(0xAA04060B))
                val bat = Path().apply {
                    moveTo(cx - w * 0.17f, h * 0.76f)
                    lineTo(cx + w * 0.09f, h * 0.18f)
                    lineTo(cx + w * 0.14f, h * 0.28f)
                    lineTo(cx - w * 0.13f, h * 0.82f)
                    close()
                }
                drawPath(bat, brush = Brush.linearGradient(listOf(cDark, cLight, Color.White)))
                drawPath(bat, color = Color.White.copy(alpha = 0.55f), style = Stroke(width = 1.2f))
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White, Color(0xFFE2E8F0), Color(0xFF64748B))),
                    radius = h * 0.14f,
                    center = Offset(cx + w * 0.14f, cy - h * 0.06f)
                )
                drawLine(color = GradeSS, start = Offset(cx + w * 0.08f, h * 0.18f), end = Offset(cx + w * 0.21f, h * 0.48f), strokeWidth = 2.4f)
            }
            "target", "eye" -> {
                // 3D Precision Optic Reticle
                drawCircle(color = cDark.copy(alpha = 0.65f), radius = h * 0.32f, center = Offset(cx, cy))
                drawCircle(color = cLight, radius = h * 0.32f, center = Offset(cx, cy), style = Stroke(width = 2.6f))
                drawCircle(color = Color.White.copy(alpha = 0.85f), radius = h * 0.18f, center = Offset(cx, cy), style = Stroke(width = 1.8f))
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White, cLight)),
                    radius = h * 0.09f,
                    center = Offset(cx, cy)
                )
                listOf(
                    Offset(cx - h * 0.38f, cy) to Offset(cx - h * 0.22f, cy),
                    Offset(cx + h * 0.22f, cy) to Offset(cx + h * 0.38f, cy),
                    Offset(cx, cy - h * 0.38f) to Offset(cx, cy - h * 0.22f),
                    Offset(cx, cy + h * 0.22f) to Offset(cx, cy + h * 0.38f)
                ).forEach { (s, e) ->
                    drawLine(color = Color.White.copy(alpha = 0.85f), start = s, end = e, strokeWidth = 1.8f, cap = StrokeCap.Round)
                }
            }
            "glove", "shield" -> {
                // 3D Beveled Crest Shield
                val shield = Path().apply {
                    moveTo(cx, h * 0.18f)
                    lineTo(cx + w * 0.12f, h * 0.30f)
                    lineTo(cx + w * 0.095f, h * 0.66f)
                    quadraticTo(cx, h * 0.86f, cx, h * 0.86f)
                    quadraticTo(cx, h * 0.86f, cx - w * 0.095f, h * 0.66f)
                    lineTo(cx - w * 0.12f, h * 0.30f)
                    close()
                }
                drawPath(shield, brush = Brush.verticalGradient(listOf(cLight, cDark, Color(0xFF0A0F1A))))
                drawPath(shield, color = Color.White.copy(alpha = 0.72f), style = Stroke(width = 2f, join = StrokeJoin.Round))
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White, Color(0xFFCBD5E1))),
                    radius = h * 0.11f,
                    center = Offset(cx, cy)
                )
            }
            "coin", "crown", "contract" -> {
                // 3D Embossed Gold Coin Crest
                drawCircle(color = Color(0xFF78350F), radius = h * 0.29f, center = Offset(cx, cy + 2f))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFEF08A), GradeSS, Color(0xFFB45309)),
                        center = Offset(cx - h * 0.08f, cy - h * 0.08f),
                        radius = h * 0.38f
                    ),
                    radius = h * 0.29f,
                    center = Offset(cx, cy)
                )
                drawCircle(color = Color(0xFFFEF9C3), radius = h * 0.29f, center = Offset(cx, cy), style = Stroke(width = 2f))
                val wonTxt = textMeasurer.measure(
                    "₩",
                    TextStyle(color = Color(0xFF78350F), fontSize = 13.sp, fontWeight = FontWeight.Black)
                )
                drawText(wonTxt, topLeft = Offset(cx - wonTxt.size.width / 2f, cy - wonTxt.size.height / 2f))
            }
            "bolt" -> {
                // 3D Extruded Lightning Bolt
                val bolt = Path().apply {
                    moveTo(cx + w * 0.03f, h * 0.18f)
                    lineTo(cx - w * 0.07f, h * 0.52f)
                    lineTo(cx + w * 0.01f, h * 0.52f)
                    lineTo(cx - w * 0.04f, h * 0.84f)
                    lineTo(cx + w * 0.09f, h * 0.45f)
                    lineTo(cx + w * 0.00f, h * 0.45f)
                    close()
                }
                drawPath(bolt, brush = Brush.verticalGradient(listOf(Color.White, cLight, cDark)))
                drawPath(bolt, color = Color.White, style = Stroke(width = 1.4f, join = StrokeJoin.Round))
            }
            "curve" -> {
                // 3D Breaking Ball + Spin Arc
                drawArc(
                    color = cLight,
                    startAngle = 155f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(cx - w * 0.16f, h * 0.24f),
                    size = Size(w * 0.28f, h * 0.52f),
                    style = Stroke(width = 2.4f, cap = StrokeCap.Round)
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White, Color(0xFFE2E8F0), cDark)),
                    radius = h * 0.21f,
                    center = Offset(cx + w * 0.06f, cy + h * 0.05f)
                )
                drawArc(
                    color = AccentRed,
                    startAngle = -50f,
                    sweepAngle = 100f,
                    useCenter = false,
                    topLeft = Offset(cx + w * 0.01f, cy - h * 0.10f),
                    size = Size(h * 0.22f, h * 0.30f),
                    style = Stroke(width = 1.6f)
                )
            }
            "heart" -> {
                val heart = Path().apply {
                    moveTo(cx, h * 0.78f)
                    cubicTo(cx - w * 0.18f, h * 0.56f, cx - w * 0.16f, h * 0.22f, cx, h * 0.34f)
                    cubicTo(cx + w * 0.16f, h * 0.22f, cx + w * 0.18f, h * 0.56f, cx, h * 0.78f)
                    close()
                }
                drawPath(heart, brush = Brush.verticalGradient(listOf(Color(0xFFFDA4AF), AccentRed, Color(0xFF9F1239))))
                drawPath(heart, color = Color.White.copy(alpha = 0.65f), style = Stroke(width = 1.4f))
            }
            "up" -> {
                listOf(-h * 0.12f, h * 0.08f).forEachIndexed { idx, dy ->
                    val chev = Path().apply {
                        moveTo(cx - w * 0.09f, cy + dy + h * 0.10f)
                        lineTo(cx, cy + dy - h * 0.10f)
                        lineTo(cx + w * 0.09f, cy + dy + h * 0.10f)
                    }
                    drawPath(
                        chev,
                        color = if (idx == 0) Color.White else cLight,
                        style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }
            else -> {
                val star = Path().apply {
                    val outerR = h * 0.32f
                    val innerR = h * 0.14f
                    for (i in 0 until 10) {
                        val r = if (i % 2 == 0) outerR else innerR
                        val angle = (-90.0 + i * 36.0) * PI / 180.0
                        val px = cx + (r * cos(angle)).toFloat()
                        val py = cy + (r * sin(angle)).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(star, brush = Brush.verticalGradient(listOf(Color.White, cLight, cDark)))
                drawPath(star, color = Color.White, style = Stroke(width = 1.5f))
            }
        }
    }
}

@Composable
fun EquipArtCanvas(
    slot: String,
    grade: String,
    modifier: Modifier = Modifier
) {
    val (cLight, cDark) = gradePalette(grade)
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.52f

        // 3D Equipment Vault Spotlight
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF1A2234), Color(0xFF0A0D15)))
        )
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(cLight.copy(alpha = 0.28f), Color.Transparent),
                center = Offset(cx, cy),
                radius = w * 0.46f
            )
        )
        drawRect(
            color = cLight.copy(alpha = 0.44f),
            topLeft = Offset(1.5f, 1.5f),
            size = Size(w - 3f, h - 3f),
            style = Stroke(width = 1.8f)
        )
        drawRect(
            color = Color.White.copy(alpha = 0.24f),
            topLeft = Offset(4.5f, 4.5f),
            size = Size((w - 9f).coerceAtLeast(4f), (h - 9f).coerceAtLeast(4f)),
            style = Stroke(width = 1.1f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 3.5f), 0f))
        )
        drawOval(
            color = Color(0x99030508),
            topLeft = Offset(cx - h * 0.32f, h * 0.80f),
            size = Size(h * 0.64f, h * 0.12f)
        )

        when (slot) {
            "배트" -> {
                val batShadow = Path().apply {
                    moveTo(cx - w * 0.19f, h * 0.83f)
                    lineTo(cx + w * 0.15f, h * 0.20f)
                    lineTo(cx + w * 0.19f, h * 0.34f)
                    lineTo(cx - w * 0.15f, h * 0.90f)
                    close()
                }
                drawPath(batShadow, color = Color(0xAA020408))
                val bat = Path().apply {
                    moveTo(cx - w * 0.20f, h * 0.79f)
                    lineTo(cx + w * 0.14f, h * 0.16f)
                    lineTo(cx + w * 0.18f, h * 0.30f)
                    lineTo(cx - w * 0.16f, h * 0.86f)
                    close()
                }
                drawPath(bat, brush = Brush.linearGradient(listOf(cDark, cLight, Color.White)))
                drawPath(bat, color = Color.White.copy(alpha = 0.65f), style = Stroke(width = 1.4f))
                drawLine(color = Color(0xFF111827), start = Offset(cx - w * 0.18f, h * 0.82f), end = Offset(cx - w * 0.08f, h * 0.63f), strokeWidth = 4.5f, cap = StrokeCap.Round)
            }
            "글러브" -> {
                val glv = Path().apply {
                    moveTo(cx - w * 0.12f, h * 0.28f)
                    quadraticTo(cx, h * 0.12f, cx + w * 0.12f, h * 0.28f)
                    lineTo(cx + w * 0.10f, h * 0.78f)
                    quadraticTo(cx, h * 0.92f, cx - w * 0.10f, h * 0.78f)
                    close()
                }
                drawPath(
                    glv,
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFF59E0B), Color(0xFFB45309), Color(0xFF451A03)),
                        center = Offset(cx - w * 0.03f, cy - h * 0.08f),
                        radius = h * 0.58f
                    )
                )
                drawPath(glv, color = cLight, style = Stroke(width = 2.2f))
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White, Color(0xFFCBD5E1))),
                    radius = h * 0.15f,
                    center = Offset(cx, cy + h * 0.04f)
                )
                drawArc(
                    color = AccentRed,
                    startAngle = -55f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(cx - h * 0.08f, cy - h * 0.08f),
                    size = Size(h * 0.16f, h * 0.24f),
                    style = Stroke(width = 1.3f)
                )
            }
            "고글" -> {
                val gBrush = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.9f), cLight, cDark))
                drawRoundRect(
                    brush = gBrush,
                    topLeft = Offset(cx - w * 0.17f, h * 0.30f),
                    size = Size(w * 0.14f, h * 0.36f),
                    cornerRadius = CornerRadius(7f, 7f)
                )
                drawRoundRect(
                    brush = gBrush,
                    topLeft = Offset(cx + w * 0.03f, h * 0.30f),
                    size = Size(w * 0.14f, h * 0.36f),
                    cornerRadius = CornerRadius(7f, 7f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.65f),
                    topLeft = Offset(cx - w * 0.17f, h * 0.30f),
                    size = Size(w * 0.14f, h * 0.36f),
                    cornerRadius = CornerRadius(7f, 7f),
                    style = Stroke(width = 1.4f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.65f),
                    topLeft = Offset(cx + w * 0.03f, h * 0.30f),
                    size = Size(w * 0.14f, h * 0.36f),
                    cornerRadius = CornerRadius(7f, 7f),
                    style = Stroke(width = 1.4f)
                )
                drawLine(color = Color.White, start = Offset(cx - w * 0.03f, h * 0.44f), end = Offset(cx + w * 0.03f, h * 0.44f), strokeWidth = 2.6f)
            }
            "스파이크" -> {
                val shoe = Path().apply {
                    moveTo(cx - w * 0.16f, h * 0.72f)
                    lineTo(cx - w * 0.02f, h * 0.32f)
                    lineTo(cx + w * 0.16f, h * 0.60f)
                    lineTo(cx + w * 0.16f, h * 0.78f)
                    lineTo(cx - w * 0.16f, h * 0.78f)
                    close()
                }
                drawPath(shoe, brush = Brush.verticalGradient(listOf(Color.White, cLight, cDark)))
                drawPath(shoe, color = Color.White.copy(alpha = 0.6f), style = Stroke(width = 1.3f))
                listOf(-w * 0.11f, 0f, w * 0.11f).forEach { dx ->
                    drawLine(
                        color = Color(0xFFE2E8F0),
                        start = Offset(cx + dx, h * 0.78f),
                        end = Offset(cx + dx, h * 0.90f),
                        strokeWidth = 2.6f,
                        cap = StrokeCap.Round
                    )
                }
            }
            "배팅글러브" -> {
                // 3D Knuckle-armored Batting Glove
                val hand = Path().apply {
                    moveTo(cx - w * 0.10f, h * 0.80f)
                    lineTo(cx - w * 0.12f, h * 0.38f)
                    lineTo(cx - w * 0.06f, h * 0.22f)
                    lineTo(cx + w * 0.06f, h * 0.22f)
                    lineTo(cx + w * 0.12f, h * 0.42f)
                    lineTo(cx + w * 0.09f, h * 0.80f)
                    close()
                }
                drawPath(hand, brush = Brush.verticalGradient(listOf(cLight, cDark, Color(0xFF0F172A))))
                drawPath(hand, color = Color.White.copy(alpha = 0.6f), style = Stroke(width = 1.5f))
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.8f),
                    topLeft = Offset(cx - w * 0.08f, h * 0.68f),
                    size = Size(w * 0.16f, h * 0.10f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
            }
            "투수용품" -> {
                // 3D Rosin Bag + Crimson-Seamed Pro Ball
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFF8FAFC), Color(0xFF94A3B8))),
                    topLeft = Offset(cx - w * 0.15f, h * 0.38f),
                    size = Size(w * 0.16f, h * 0.42f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White, Color(0xFFE2E8F0), cDark)),
                    radius = h * 0.23f,
                    center = Offset(cx + w * 0.08f, cy + h * 0.02f)
                )
                drawArc(
                    color = AccentRed,
                    startAngle = -50f,
                    sweepAngle = 100f,
                    useCenter = false,
                    topLeft = Offset(cx + w * 0.01f, cy - h * 0.14f),
                    size = Size(h * 0.22f, h * 0.32f),
                    style = Stroke(width = 1.8f)
                )
            }
            else -> {
                // "특수장비" — 3D Titanium Ring & Power Core Gem
                drawCircle(color = cDark, radius = h * 0.30f, center = Offset(cx, cy + 2f), style = Stroke(width = 4.5f))
                drawCircle(
                    brush = Brush.linearGradient(listOf(Color.White, cLight, cDark)),
                    radius = h * 0.30f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 3.8f)
                )
                val diamond = Path().apply {
                    moveTo(cx, cy - h * 0.19f)
                    lineTo(cx + h * 0.16f, cy)
                    lineTo(cx, cy + h * 0.19f)
                    lineTo(cx - h * 0.16f, cy)
                    close()
                }
                drawPath(diamond, brush = Brush.radialGradient(listOf(Color.White, cLight, cDark)))
                drawPath(diamond, color = Color.White, style = Stroke(width = 1.2f))
            }
        }
    }
}

@Composable
fun FacilityArtCanvas(
    index: Int,
    modifier: Modifier = Modifier
) {
    val accents = listOf(AccentCyan, AccentLime, GradeSS, GradeS, GradeB, AccentSky, AccentTeal, AccentGold, AccentIndigo, AccentRose)
    val c = accents[index % accents.size]
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.52f

        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF182235), Color(0xFF0A0E17)))
        )
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(c.copy(alpha = 0.26f), Color.Transparent),
                center = Offset(cx, cy * 0.85f),
                radius = w * 0.45f
            )
        )
        drawRect(
            color = c.copy(alpha = 0.42f),
            topLeft = Offset(1.5f, 1.5f),
            size = Size(w - 3f, h - 3f),
            style = Stroke(width = 1.6f)
        )
        // Isometric 3D Floor Platform
        val floor = Path().apply {
            moveTo(cx, h * 0.94f)
            lineTo(cx + w * 0.30f, h * 0.78f)
            lineTo(cx, h * 0.64f)
            lineTo(cx - w * 0.30f, h * 0.78f)
            close()
        }
        drawPath(floor, brush = Brush.verticalGradient(listOf(Color(0xFF28354E), Color(0xFF121928))))
        drawPath(floor, color = c.copy(alpha = 0.55f), style = Stroke(width = 1.3f))

        when (index % 10) {
            0 -> { // 실내 배팅케이지
                drawArc(
                    color = c,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(cx - w * 0.22f, h * 0.20f),
                    size = Size(w * 0.44f, h * 0.56f),
                    style = Stroke(width = 2.4f)
                )
                for (dx in -2..2) {
                    drawLine(color = c.copy(alpha = 0.45f), start = Offset(cx + dx * w * 0.07f, h * 0.30f), end = Offset(cx + dx * w * 0.08f, h * 0.76f), strokeWidth = 1f)
                }
                drawCircle(color = Color.White, radius = h * 0.08f, center = Offset(cx, h * 0.55f))
            }
            1 -> { // 변화구 피칭머신
                drawCircle(color = Color(0xFF1E293B), radius = h * 0.16f, center = Offset(cx - w * 0.05f, h * 0.42f))
                drawCircle(color = c, radius = h * 0.16f, center = Offset(cx - w * 0.05f, h * 0.42f), style = Stroke(width = 2.2f))
                drawLine(color = Color(0xFF94A3B8), start = Offset(cx - w * 0.05f, h * 0.58f), end = Offset(cx - w * 0.13f, h * 0.82f), strokeWidth = 2.2f)
                drawLine(color = Color(0xFF94A3B8), start = Offset(cx - w * 0.05f, h * 0.58f), end = Offset(cx + w * 0.03f, h * 0.82f), strokeWidth = 2.2f)
                drawArc(color = AccentLime, startAngle = 210f, sweepAngle = 120f, useCenter = false, topLeft = Offset(cx + w * 0.02f, h * 0.26f), size = Size(w * 0.20f, h * 0.34f), style = Stroke(width = 2.2f))
            }
            2 -> { // 전신 웨이트 랙
                drawLine(color = Color(0xFFE2E8F0), start = Offset(cx - w * 0.24f, h * 0.45f), end = Offset(cx + w * 0.24f, h * 0.45f), strokeWidth = 3f)
                listOf(-w * 0.19f, w * 0.19f).forEach { dx ->
                    drawRoundRect(color = c, topLeft = Offset(cx + dx - 5f, h * 0.24f), size = Size(10f, h * 0.42f), cornerRadius = CornerRadius(3f, 3f))
                    drawRoundRect(color = Color.White.copy(alpha = 0.55f), topLeft = Offset(cx + dx - 5f, h * 0.24f), size = Size(10f, h * 0.42f), cornerRadius = CornerRadius(3f, 3f), style = Stroke(width = 1f))
                }
            }
            3 -> { // 스피드 레이더 건
                drawRoundRect(brush = Brush.verticalGradient(listOf(c, Color(0xFF0F172A))), topLeft = Offset(cx - w * 0.12f, h * 0.26f), size = Size(w * 0.18f, h * 0.24f), cornerRadius = CornerRadius(5f, 5f))
                drawLine(color = Color(0xFFCBD5E1), start = Offset(cx - w * 0.04f, h * 0.50f), end = Offset(cx - w * 0.10f, h * 0.78f), strokeWidth = 2.2f)
                drawLine(color = Color(0xFFCBD5E1), start = Offset(cx - w * 0.04f, h * 0.50f), end = Offset(cx + w * 0.04f, h * 0.78f), strokeWidth = 2.2f)
                drawArc(color = AccentLime, startAngle = -45f, sweepAngle = 90f, useCenter = false, topLeft = Offset(cx + w * 0.04f, h * 0.24f), size = Size(h * 0.28f, h * 0.28f), style = Stroke(width = 2f))
                drawArc(color = c, startAngle = -45f, sweepAngle = 90f, useCenter = false, topLeft = Offset(cx + w * 0.08f, h * 0.18f), size = Size(h * 0.40f, h * 0.40f), style = Stroke(width = 1.8f))
            }
            4 -> { // 1000fps 고속 카메라
                drawRoundRect(brush = Brush.verticalGradient(listOf(Color(0xFF334155), Color(0xFF0F172A))), topLeft = Offset(cx - w * 0.16f, h * 0.26f), size = Size(w * 0.32f, h * 0.46f), cornerRadius = CornerRadius(7f, 7f))
                drawCircle(color = c, radius = h * 0.16f, center = Offset(cx, cy - h * 0.02f), style = Stroke(width = 2.4f))
                drawCircle(color = Color.White, radius = h * 0.06f, center = Offset(cx, cy - h * 0.02f))
                drawCircle(color = AccentRed, radius = 3.5f, center = Offset(cx + w * 0.10f, h * 0.34f))
            }
            5 -> { // 랩소도 트래킹
                drawRoundRect(color = c, topLeft = Offset(cx - w * 0.10f, h * 0.44f), size = Size(w * 0.20f, h * 0.24f), cornerRadius = CornerRadius(4f, 4f))
                drawArc(color = AccentCyan, startAngle = 210f, sweepAngle = 120f, useCenter = false, topLeft = Offset(cx - w * 0.18f, h * 0.16f), size = Size(w * 0.36f, h * 0.34f), style = Stroke(width = 2.2f))
                drawCircle(color = Color.White, radius = h * 0.07f, center = Offset(cx, h * 0.24f))
            }
            6 -> { // 고압 산소 캡슐 회복실
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(Color(0xFF0EA5E9), Color(0xFFBAE6FD), Color(0xFF0369A1))),
                    topLeft = Offset(cx - w * 0.22f, h * 0.30f),
                    size = Size(w * 0.44f, h * 0.38f),
                    cornerRadius = CornerRadius(18f, 18f)
                )
                drawRoundRect(color = Color.White.copy(alpha = 0.7f), topLeft = Offset(cx - w * 0.10f, h * 0.36f), size = Size(w * 0.20f, h * 0.22f), cornerRadius = CornerRadius(8f, 8f))
            }
            7 -> { // 트랙맨 3D 스튜디오
                drawCircle(brush = Brush.radialGradient(listOf(Color.White, c, Color(0xFF0F172A))), radius = h * 0.28f, center = Offset(cx, cy))
                drawOval(color = AccentLime, topLeft = Offset(cx - h * 0.36f, cy - h * 0.12f), size = Size(h * 0.72f, h * 0.24f), style = Stroke(width = 1.8f))
            }
            8 -> { // 프라이빗 실내 돔 구장
                drawArc(
                    brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.85f), c, Color(0xFF0F172A))),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(cx - w * 0.26f, h * 0.18f),
                    size = Size(w * 0.52f, h * 0.76f)
                )
                drawLine(color = AccentLime, start = Offset(cx - w * 0.26f, h * 0.56f), end = Offset(cx + w * 0.26f, h * 0.56f), strokeWidth = 2.4f)
            }
            else -> { // 월드 클래스 아카데미 본부
                val roof = Path().apply {
                    moveTo(cx, h * 0.12f)
                    lineTo(cx + w * 0.24f, h * 0.42f)
                    lineTo(cx + w * 0.24f, h * 0.82f)
                    lineTo(cx - w * 0.24f, h * 0.82f)
                    lineTo(cx - w * 0.24f, h * 0.42f)
                    close()
                }
                drawPath(roof, brush = Brush.verticalGradient(listOf(Color(0xFF334155), Color(0xFF0F172A))))
                drawPath(roof, color = c, style = Stroke(width = 2.2f))
                drawRect(color = c.copy(alpha = 0.78f), topLeft = Offset(cx - w * 0.06f, h * 0.42f), size = Size(w * 0.12f, h * 0.40f))
                drawCircle(color = GradeSS, radius = h * 0.08f, center = Offset(cx, h * 0.28f))
            }
        }
    }
}

@Composable
fun TrainingIcon3DCanvas(
    kind: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.34f), Color(0xFF0E1320))),
            cornerRadius = CornerRadius(w * 0.24f, w * 0.24f)
        )
        drawRoundRect(
            color = accentColor.copy(alpha = 0.78f),
            cornerRadius = CornerRadius(w * 0.24f, w * 0.24f),
            style = Stroke(width = 1.8f)
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.30f),
            topLeft = Offset(3f, 3f),
            size = Size((w - 6f).coerceAtLeast(4f), (h - 6f).coerceAtLeast(4f)),
            cornerRadius = CornerRadius((w * 0.20f).coerceAtLeast(2f), (w * 0.20f).coerceAtLeast(2f)),
            style = Stroke(width = 1.0f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 3f), 0f))
        )
        when (kind) {
            "event" -> {
                // 3D Star Medal
                val star = Path().apply {
                    val outerR = w * 0.32f
                    val innerR = w * 0.15f
                    for (i in 0 until 10) {
                        val r = if (i % 2 == 0) outerR else innerR
                        val a = (-90.0 + i * 36.0) * PI / 180.0
                        val px = cx + (r * cos(a)).toFloat()
                        val py = cy + (r * sin(a)).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(star, brush = Brush.verticalGradient(listOf(Color(0xFFFEF08A), accentColor)))
            }
            "money" -> {
                // 3D Gold Coin Stack
                drawCircle(brush = Brush.radialGradient(listOf(Color(0xFFFEF08A), AccentGold, Color(0xFFB45309))), radius = w * 0.28f, center = Offset(cx, cy))
                drawCircle(color = Color.White.copy(alpha = 0.65f), radius = w * 0.28f, center = Offset(cx, cy), style = Stroke(width = 1.4f))
                drawLine(color = Color(0xFF78350F), start = Offset(cx, cy - w * 0.14f), end = Offset(cx, cy + w * 0.14f), strokeWidth = 2f)
                drawLine(color = Color(0xFF78350F), start = Offset(cx - w * 0.11f, cy - w * 0.04f), end = Offset(cx + w * 0.11f, cy - w * 0.04f), strokeWidth = 1.8f)
            }
            "heal" -> {
                // 3D Recovery Cross / Pulse Core
                drawCircle(color = accentColor.copy(alpha = 0.28f), radius = w * 0.30f, center = Offset(cx, cy))
                drawRoundRect(color = Color.White, topLeft = Offset(cx - w * 0.07f, cy - w * 0.22f), size = Size(w * 0.14f, w * 0.44f), cornerRadius = CornerRadius(3f, 3f))
                drawRoundRect(color = accentColor, topLeft = Offset(cx - w * 0.22f, cy - w * 0.07f), size = Size(w * 0.44f, w * 0.14f), cornerRadius = CornerRadius(3f, 3f))
            }
            else -> {
                // 3D Stitched Baseball
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White, Color(0xFFE2E8F0), Color(0xFF64748B)), center = Offset(cx - w * 0.08f, cy - h * 0.08f), radius = w * 0.38f),
                    radius = w * 0.29f,
                    center = Offset(cx, cy)
                )
                drawArc(
                    color = AccentRed,
                    startAngle = -55f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(cx - w * 0.24f, cy - h * 0.18f),
                    size = Size(w * 0.24f, h * 0.36f),
                    style = Stroke(width = 1.8f)
                )
                drawArc(
                    color = AccentRed,
                    startAngle = 125f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(cx, cy - h * 0.18f),
                    size = Size(w * 0.24f, h * 0.36f),
                    style = Stroke(width = 1.8f)
                )
            }
        }
    }
}

@Composable
fun MatchBadgeIcon3DCanvas(
    isMatchToday: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        drawRoundRect(
            brush = Brush.verticalGradient(
                if (isMatchToday) listOf(Color(0xFFD6FF47), AccentLime, Color(0xFF65A30D))
                else listOf(Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFF0C4A6E))
            ),
            cornerRadius = CornerRadius(w * 0.24f, w * 0.24f)
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.55f),
            cornerRadius = CornerRadius(w * 0.24f, w * 0.24f),
            style = Stroke(width = 1.5f)
        )
        if (isMatchToday) {
            val play = Path().apply {
                moveTo(cx - w * 0.14f, cy - h * 0.22f)
                lineTo(cx + w * 0.24f, cy)
                lineTo(cx - w * 0.14f, cy + h * 0.22f)
                close()
            }
            drawPath(play, color = BgMain)
        } else {
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(w * 0.22f, h * 0.26f),
                size = Size(w * 0.56f, h * 0.50f),
                cornerRadius = CornerRadius(4f, 4f),
                style = Stroke(width = 2f)
            )
            drawLine(color = Color.White, start = Offset(w * 0.22f, h * 0.42f), end = Offset(w * 0.78f, h * 0.42f), strokeWidth = 2f)
            drawCircle(color = AccentLime, radius = w * 0.08f, center = Offset(cx, h * 0.58f))
        }
    }
}

@Composable
fun BondAvatarCanvas(
    index: Int,
    modifier: Modifier = Modifier
) {
    val hairs = listOf(
        Color(0xFF1E293B), Color(0xFF7C2D12), Color(0xFF111827), Color(0xFF4C1D95),
        Color(0xFF374151), Color(0xFF0F172A), Color(0xFF78350F), Color(0xFF1F2937)
    )
    val shirts = listOf(
        Color(0xFFDC2626), Color(0xFF2563EB), Color(0xFF059669), Color(0xFFD97706),
        Color(0xFF4F46E5), Color(0xFF0891B2), Color(0xFF9333EA), Color(0xFFE11D48)
    )
    val hairCol = hairs[index % hairs.size]
    val shirtCol = shirts[index % shirts.size]

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(shirtCol.copy(alpha = 0.34f), Color(0xFF0A0E17)),
                center = Offset(w * 0.5f, h * 0.35f),
                radius = w * 0.62f
            )
        )
        val shoulders = Path().apply {
            moveTo(w * 0.14f, h)
            quadraticTo(w * 0.23f, h * 0.68f, w * 0.50f, h * 0.68f)
            quadraticTo(w * 0.77f, h * 0.68f, w * 0.86f, h)
            close()
        }
        drawPath(
            shoulders,
            brush = Brush.verticalGradient(listOf(shirtCol, Color(0xFF0F172A)), startY = h * 0.68f, endY = h)
        )
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFC98B6A), Color(0xFFE0AC8B))),
            topLeft = Offset(w * 0.43f, h * 0.57f),
            size = Size(w * 0.14f, h * 0.14f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFE5D0), Color(0xFFF3C5A8), Color(0xFFC28766)),
                center = Offset(w * 0.43f, h * 0.37f),
                radius = w * 0.28f
            ),
            radius = w * 0.22f,
            center = Offset(w * 0.50f, h * 0.43f)
        )
        drawArc(
            brush = Brush.radialGradient(
                colors = listOf(hairCol.copy(alpha = 0.95f), Color(0xFF090D16)),
                center = Offset(w * 0.45f, h * 0.24f),
                radius = w * 0.28f
            ),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.26f, h * 0.15f),
            size = Size(w * 0.48f, h * 0.36f)
        )
        drawCircle(color = Color(0xFF111111), radius = w * 0.032f, center = Offset(w * 0.415f, h * 0.43f))
        drawCircle(color = Color(0xFF111111), radius = w * 0.032f, center = Offset(w * 0.585f, h * 0.43f))
        drawCircle(color = Color.White, radius = w * 0.011f, center = Offset(w * 0.408f, h * 0.422f))
        drawCircle(color = Color.White, radius = w * 0.011f, center = Offset(w * 0.578f, h * 0.422f))
        drawArc(
            color = Color(0xFF9A5B42),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(w * 0.43f, h * 0.50f),
            size = Size(w * 0.14f, h * 0.08f),
            style = Stroke(width = 2f)
        )
    }
}
