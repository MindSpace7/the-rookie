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
    "SS" -> Brush.linearGradient(listOf(Color(0xFF78350F), Color(0xFF1C1305)))
    "S" -> Brush.linearGradient(listOf(Color(0xFF581C87), Color(0xFF171026)))
    "A" -> Brush.linearGradient(listOf(Color(0xFF0C4A6E), Color(0xFF111827)))
    "B" -> Brush.linearGradient(listOf(Color(0xFF064E3B), Color(0xFF0F172A)))
    else -> Brush.linearGradient(listOf(Color(0xFF1F2430), Color(0xFF11131A)))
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
    "SS" -> GradeSS to Color(0xFFD97706)
    "S" -> GradeS to Color(0xFF7E22CE)
    "A" -> GradeA to Color(0xFF0284C7)
    "B" -> GradeB to Color(0xFF059669)
    else -> GradeC to Color(0xFF4B5563)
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

        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(cLight.copy(alpha = 0.34f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.5f),
                radius = w * 0.45f
            )
        )
        drawLine(
            color = cLight.copy(alpha = 0.24f),
            start = Offset(0f, h * 0.85f),
            end = Offset(w, h * 0.18f),
            strokeWidth = 2f
        )

        val cx = w * 0.5f
        val cy = h * 0.5f
        when (iconType) {
            "fireball", "flame" -> {
                val tail = Path().apply {
                    moveTo(w * 0.30f, cy)
                    lineTo(w * 0.45f, cy - h * 0.14f)
                    lineTo(w * 0.42f, cy)
                    lineTo(w * 0.45f, cy + h * 0.14f)
                    close()
                }
                drawPath(tail, color = Color.White.copy(alpha = 0.8f))
                drawCircle(color = cLight.copy(alpha = 0.9f), radius = h * 0.25f, center = Offset(cx + w * 0.03f, cy))
                drawCircle(color = Color.White, radius = h * 0.13f, center = Offset(cx + w * 0.03f, cy))
            }
            "bat_hit", "clutch" -> {
                val bat = Path().apply {
                    moveTo(w * 0.34f, h * 0.78f)
                    lineTo(w * 0.60f, h * 0.22f)
                    lineTo(w * 0.63f, h * 0.32f)
                    lineTo(w * 0.37f, h * 0.84f)
                    close()
                }
                drawPath(bat, color = cLight)
                drawCircle(color = Color.White, radius = h * 0.12f, center = Offset(w * 0.64f, h * 0.38f))
                drawLine(
                    color = GradeSS,
                    start = Offset(w * 0.58f, h * 0.19f),
                    end = Offset(w * 0.68f, h * 0.52f),
                    strokeWidth = 3f
                )
            }
            "target", "eye" -> {
                drawCircle(color = cLight, radius = h * 0.30f, center = Offset(cx, cy), style = Stroke(width = 3f))
                drawCircle(color = Color.White, radius = h * 0.17f, center = Offset(cx, cy), style = Stroke(width = 2f))
                drawCircle(color = cLight, radius = h * 0.07f, center = Offset(cx, cy))
            }
            "glove", "shield" -> {
                val shield = Path().apply {
                    moveTo(cx - w * 0.09f, h * 0.32f)
                    quadraticTo(cx, h * 0.18f, cx + w * 0.09f, h * 0.32f)
                    lineTo(cx + w * 0.075f, h * 0.68f)
                    quadraticTo(cx, h * 0.82f, cx - w * 0.075f, h * 0.68f)
                    close()
                }
                drawPath(shield, color = cDark)
                drawPath(shield, color = cLight, style = Stroke(width = 2.5f))
                drawCircle(color = Color.White, radius = h * 0.10f, center = Offset(cx, cy))
            }
            "coin", "crown", "contract" -> {
                drawCircle(color = GradeSS, radius = h * 0.27f, center = Offset(cx, cy))
                drawCircle(color = Color(0xFFFEF08A), radius = h * 0.27f, center = Offset(cx, cy), style = Stroke(width = 2.5f))
                val wonTxt = textMeasurer.measure(
                    "₩",
                    TextStyle(color = Color(0xFF78350F), fontSize = 13.sp, fontWeight = FontWeight.Black)
                )
                drawText(wonTxt, topLeft = Offset(cx - wonTxt.size.width / 2f, cy - wonTxt.size.height / 2f))
            }
            else -> {
                val star = Path().apply {
                    val outerR = h * 0.30f
                    val innerR = h * 0.13f
                    for (i in 0 until 10) {
                        val r = if (i % 2 == 0) outerR else innerR
                        val angle = (-90.0 + i * 36.0) * PI / 180.0
                        val px = cx + (r * cos(angle)).toFloat()
                        val py = cy + (r * sin(angle)).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(star, color = cLight)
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
        val cy = h * 0.5f

        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(cLight.copy(alpha = 0.24f), Color.Transparent),
                center = Offset(cx, cy),
                radius = w * 0.45f
            )
        )

        when (slot) {
            "배트" -> {
                val bat = Path().apply {
                    moveTo(w * 0.30f, h * 0.80f)
                    lineTo(w * 0.65f, h * 0.18f)
                    lineTo(w * 0.69f, h * 0.32f)
                    lineTo(w * 0.34f, h * 0.88f)
                    close()
                }
                drawPath(bat, brush = Brush.linearGradient(listOf(cDark, cLight, Color.White.copy(alpha = 0.8f))))
                drawPath(bat, color = Color.White.copy(alpha = 0.6f), style = Stroke(width = 1.4f))
            }
            "글러브" -> {
                val glv = Path().apply {
                    moveTo(cx - w * 0.11f, h * 0.30f)
                    quadraticTo(cx, h * 0.14f, cx + w * 0.11f, h * 0.30f)
                    lineTo(cx + w * 0.09f, h * 0.78f)
                    quadraticTo(cx, h * 0.92f, cx - w * 0.09f, h * 0.78f)
                    close()
                }
                drawPath(
                    glv,
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFD97706), Color(0xFF78350F)),
                        center = Offset(cx - w * 0.03f, cy - h * 0.08f),
                        radius = h * 0.55f
                    )
                )
                drawPath(glv, color = cLight, style = Stroke(width = 2.2f))
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White, Color(0xFF94A3B8))),
                    radius = h * 0.13f,
                    center = Offset(cx, cy + h * 0.04f)
                )
            }
            "고글" -> {
                val gBrush = Brush.linearGradient(listOf(cLight, cDark))
                drawRoundRect(
                    brush = gBrush,
                    topLeft = Offset(cx - w * 0.16f, h * 0.32f),
                    size = Size(w * 0.13f, h * 0.34f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    brush = gBrush,
                    topLeft = Offset(cx + w * 0.03f, h * 0.32f),
                    size = Size(w * 0.13f, h * 0.34f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.85f),
                    start = Offset(cx - w * 0.14f, h * 0.39f),
                    end = Offset(cx - w * 0.06f, h * 0.52f),
                    strokeWidth = 2f
                )
                drawLine(
                    color = Color.White,
                    start = Offset(cx - w * 0.03f, h * 0.46f),
                    end = Offset(cx + w * 0.03f, h * 0.46f),
                    strokeWidth = 2.4f
                )
            }
            "스파이크" -> {
                val shoe = Path().apply {
                    moveTo(cx - w * 0.15f, h * 0.72f)
                    lineTo(cx - w * 0.01f, h * 0.36f)
                    lineTo(cx + w * 0.15f, h * 0.62f)
                    lineTo(cx + w * 0.15f, h * 0.78f)
                    lineTo(cx - w * 0.15f, h * 0.78f)
                    close()
                }
                drawPath(shoe, brush = Brush.verticalGradient(listOf(cLight, cDark)))
                drawPath(shoe, color = Color.White.copy(alpha = 0.5f), style = Stroke(width = 1.2f))
                listOf(-w * 0.11f, 0f, w * 0.11f).forEach { dx ->
                    drawLine(
                        color = Color.White,
                        start = Offset(cx + dx, h * 0.78f),
                        end = Offset(cx + dx, h * 0.89f),
                        strokeWidth = 2.4f
                    )
                }
            }
            else -> {
                drawCircle(color = cLight, radius = h * 0.28f, center = Offset(cx, cy), style = Stroke(width = 3.2f))
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White, cLight)),
                    radius = h * 0.14f,
                    center = Offset(cx, cy)
                )
            }
        }
    }
}

@Composable
fun FacilityArtCanvas(
    index: Int,
    modifier: Modifier = Modifier
) {
    val accents = listOf(AccentCyan, AccentLime, GradeSS, GradeS, GradeB)
    val c = accents[index % accents.size]
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(c.copy(alpha = 0.22f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.4f),
                radius = w * 0.42f
            )
        )
        val roof = Path().apply {
            moveTo(w * 0.50f, h * 0.12f)
            lineTo(w * 0.82f, h * 0.44f)
            lineTo(w * 0.82f, h * 0.88f)
            lineTo(w * 0.18f, h * 0.88f)
            lineTo(w * 0.18f, h * 0.44f)
            close()
        }
        drawPath(
            roof,
            brush = Brush.verticalGradient(listOf(Color(0xFF334155), Color(0xFF0F172A)))
        )
        drawPath(roof, color = c, style = Stroke(width = 2f))
        drawRect(color = c.copy(alpha = 0.35f), topLeft = Offset(w * 0.28f, h * 0.52f), size = Size(w * 0.12f, h * 0.36f))
        drawRect(color = c.copy(alpha = 0.72f), topLeft = Offset(w * 0.44f, h * 0.44f), size = Size(w * 0.12f, h * 0.44f))
        drawRect(color = c.copy(alpha = 0.35f), topLeft = Offset(w * 0.60f, h * 0.52f), size = Size(w * 0.12f, h * 0.36f))
        drawCircle(color = Color.White, radius = h * 0.06f, center = Offset(w * 0.50f, h * 0.28f))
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
                colors = listOf(shirtCol.copy(alpha = 0.28f), Color(0xFF0B0F19)),
                center = Offset(w * 0.5f, h * 0.35f),
                radius = w * 0.6f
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
        // Neck & chin shadow
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFC98B6A), Color(0xFFE0AC8B))),
            topLeft = Offset(w * 0.43f, h * 0.57f),
            size = Size(w * 0.14f, h * 0.14f)
        )
        // 3D Head with radial skin gradient
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFE5D0), Color(0xFFF3C5A8), Color(0xFFC28766)),
                center = Offset(w * 0.43f, h * 0.37f),
                radius = w * 0.28f
            ),
            radius = w * 0.22f,
            center = Offset(w * 0.50f, h * 0.43f)
        )
        // Hair crown + highlight
        drawArc(
            brush = Brush.radialGradient(
                colors = listOf(hairCol.copy(alpha = 0.9f), Color(0xFF090D16)),
                center = Offset(w * 0.45f, h * 0.24f),
                radius = w * 0.28f
            ),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.26f, h * 0.15f),
            size = Size(w * 0.48f, h * 0.36f)
        )
        // Eyes + subtle catchlights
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
