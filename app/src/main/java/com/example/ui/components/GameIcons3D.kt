package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.data.GameState
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Dynamic club-themed broadcast HUD color palette derived from the active club's primary/secondary
 * brand colors while guaranteeing dark broadcast contrast and readable metallic rims.
 */
data class ClubHudPalette(
    val teamName: String,
    val primary: Color,
    val secondary: Color,
    val rimBright: Color,
    val surfaceTop: Color,
    val surfaceBottom: Color,
    val panelTop: Color,
    val panelBottom: Color,
    val borderAccent: Color,
    val lipShadow: Color,
    val badgeText: Color
)

private fun mixColors(a: Color, b: Color, t: Float): Color {
    val k = t.coerceIn(0f, 1f)
    return Color(
        red = a.red * (1f - k) + b.red * k,
        green = a.green * (1f - k) + b.green * k,
        blue = a.blue * (1f - k) + b.blue * k,
        alpha = 1f
    )
}

fun buildClubHudPalette(teamName: String): ClubHudPalette {
    val brand = GameCatalog.getTeamBrand(teamName)
    val primary = Color(brand.accentHex)
    val secondary = Color(brand.secondaryHex)
    val rimCandidate = when {
        primary.luminance() >= 0.24f -> mixColors(primary, Color.White, 0.22f)
        secondary.luminance() >= 0.28f -> mixColors(secondary, Color.White, 0.16f)
        else -> mixColors(primary, AccentCyan, 0.58f)
    }
    val surfaceTop = mixColors(Color(0xFF151C2B), primary, 0.22f)
    val surfaceBottom = mixColors(Color(0xFF080B13), secondary, 0.14f)
    val panelTop = mixColors(Color(0xFF1B2335), primary, 0.18f)
    val panelBottom = mixColors(Color(0xFF0B0F18), primary, 0.09f)
    val borderAccent = mixColors(rimCandidate, Color(0xFF94A3B8), 0.25f)
    val lipShadow = mixColors(Color(0xFF04060A), primary, 0.16f)
    val badgeText = if (rimCandidate.luminance() > 0.45f) Color(0xFF070A10) else Color.White

    return ClubHudPalette(
        teamName = teamName,
        primary = primary,
        secondary = secondary,
        rimBright = rimCandidate,
        surfaceTop = surfaceTop,
        surfaceBottom = surfaceBottom,
        panelTop = panelTop,
        panelBottom = panelBottom,
        borderAccent = borderAccent,
        lipShadow = lipShadow,
        badgeText = badgeText
    )
}

@Composable
fun rememberClubHudPalette(state: GameState): ClubHudPalette {
    val teamName = if (state.activeIntlEvent != null) "대한민국 대표팀" else state.player.team
    return remember(teamName) { buildClubHudPalette(teamName) }
}

@Composable
fun rememberClubHudPalette(teamName: String): ClubHudPalette =
    remember(teamName) { buildClubHudPalette(teamName) }

/**
 * Crisp 3D beveled baseball motif emblem used for skill card trigger badges and overlays:
 * "diamond" (상시), "bat" (상황), "seam" (코스/구종), "shield" (상성).
 */
@Composable
fun SkillMotifIcon3D(
    motif: String,
    primary: Color,
    secondary: Color = Color.White,
    size: Dp = 14.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val outline = Color(0xFF05070B)

        when (motif) {
            "diamond" -> {
                val p = Path().apply {
                    moveTo(cx, h * 0.08f)
                    lineTo(w * 0.92f, cy)
                    lineTo(cx, h * 0.92f)
                    lineTo(w * 0.08f, cy)
                    close()
                }
                drawPath(p, color = outline, style = Stroke(width = w * 0.16f, join = StrokeJoin.Round))
                drawPath(p, brush = Brush.linearGradient(listOf(secondary, primary, mixColors(primary, outline, 0.45f))))
                drawPath(p, color = Color.White.copy(alpha = 0.85f), style = Stroke(width = w * 0.07f, join = StrokeJoin.Round))
                drawCircle(color = Color.White.copy(alpha = 0.9f), radius = w * 0.11f, center = Offset(cx, cy))
            }
            "bat" -> {
                val bat = Path().apply {
                    moveTo(w * 0.16f, h * 0.84f)
                    lineTo(w * 0.72f, h * 0.14f)
                    lineTo(w * 0.88f, h * 0.28f)
                    lineTo(w * 0.26f, h * 0.90f)
                    close()
                }
                drawPath(bat, color = outline, style = Stroke(width = w * 0.14f, join = StrokeJoin.Round))
                drawPath(bat, brush = Brush.linearGradient(listOf(secondary, primary)))
                drawCircle(color = outline, radius = w * 0.20f, center = Offset(w * 0.74f, h * 0.72f))
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White, primary)),
                    radius = w * 0.15f,
                    center = Offset(w * 0.74f, h * 0.72f)
                )
            }
            "seam" -> {
                drawCircle(color = outline, radius = w * 0.44f, center = Offset(cx, cy))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, Color(0xFFE2E8F0), mixColors(primary, outline, 0.35f)),
                        center = Offset(w * 0.36f, h * 0.34f),
                        radius = w * 0.56f
                    ),
                    radius = w * 0.39f,
                    center = Offset(cx, cy)
                )
                drawArc(
                    color = AccentRed,
                    startAngle = -55f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(w * 0.10f, h * 0.18f),
                    size = Size(w * 0.36f, h * 0.64f),
                    style = Stroke(width = w * 0.09f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = AccentRed,
                    startAngle = 125f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(w * 0.54f, h * 0.18f),
                    size = Size(w * 0.36f, h * 0.64f),
                    style = Stroke(width = w * 0.09f, cap = StrokeCap.Round)
                )
            }
            else -> { // "shield"
                val shield = Path().apply {
                    moveTo(cx, h * 0.08f)
                    lineTo(w * 0.88f, h * 0.24f)
                    lineTo(w * 0.80f, h * 0.68f)
                    lineTo(cx, h * 0.94f)
                    lineTo(w * 0.20f, h * 0.68f)
                    lineTo(w * 0.12f, h * 0.24f)
                    close()
                }
                drawPath(shield, color = outline, style = Stroke(width = w * 0.15f, join = StrokeJoin.Round))
                drawPath(shield, brush = Brush.verticalGradient(listOf(secondary, primary, mixColors(primary, outline, 0.5f))))
                drawPath(shield, color = Color.White.copy(alpha = 0.85f), style = Stroke(width = w * 0.06f, join = StrokeJoin.Round))
                drawLine(
                    color = outline,
                    start = Offset(cx, h * 0.24f),
                    end = Offset(cx, h * 0.76f),
                    strokeWidth = w * 0.07f
                )
            }
        }
    }
}

/**
 * High-contrast 3D sports icon for every pitcher/batter stat so small rows and cards remain sharp.
 */
@Composable
fun StatIcon3D(
    statKey: String,
    size: Dp = 15.dp,
    modifier: Modifier = Modifier
) {
    val motif = when (statKey) {
        "velocity", "fastballVelo" -> "flame"
        "control", "pitchCtrl", "eye", "eyeDiscipline", "patience" -> "target"
        "breaking", "movement", "pitchMix", "breakingBall" -> "curve"
        "contact", "power", "launchAngle", "exitVelo" -> "bat"
        "speed", "stealSense" -> "bolt"
        "range", "handling", "throwAcc", "arm", "reaction", "teamwork", "rangeFactor", "armStrength" -> "glove"
        "stamina", "pitchStamina" -> "heart"
        "vsLHP", "vsRHP", "vsLHB", "vsRHB", "gbRate", "hrSuppress", "hitSuppress" -> "shield"
        else -> "diamond" // clutch, kRate, mental, momentum, clutchFocus
    }
    val tint = when (statKey) {
        "velocity", "power", "launchAngle", "fastballVelo", "exitVelo" -> AccentOrange
        "control", "pitchCtrl", "eye", "eyeDiscipline", "patience" -> AccentCyan
        "breaking", "movement", "pitchMix", "breakingBall" -> AccentSky
        "contact" -> AccentGold
        "speed", "stealSense" -> AccentLime
        "range", "handling", "throwAcc", "arm", "reaction", "teamwork", "rangeFactor", "armStrength" -> AccentEmerald
        "stamina", "pitchStamina" -> AccentRose
        "vsLHP", "vsRHP", "vsLHB", "vsRHB", "gbRate", "hrSuppress", "hitSuppress" -> AccentPurple
        else -> AccentGold
    }
    HudActionIcon3D(kind = motif, tint = tint, size = size, modifier = modifier)
}

/**
 * Unified console-grade 3D beveled icon for HUD controls, actions, and stats.
 * Built with dark outer silhouette strokes and bright top specular rims so it never muddies at 12.dp~20.dp.
 */
@Composable
fun HudActionIcon3D(
    kind: String,
    tint: Color = AccentLime,
    size: Dp = 16.dp,
    active: Boolean = true,
    modifier: Modifier = Modifier
) {
    val activeTint = if (active) tint else Color(0xFF94A3B8)
    val hi = mixColors(activeTint, Color.White, 0.55f)
    val lo = mixColors(activeTint, Color(0xFF06090F), 0.52f)
    val outline = Color(0xFF04060B)

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val cy = h * 0.5f

        when (kind) {
            "pitch", "seam" -> {
                drawCircle(color = outline, radius = w * 0.45f, center = Offset(cx, cy))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, Color(0xFFE2E8F0), lo),
                        center = Offset(w * 0.36f, h * 0.34f),
                        radius = w * 0.58f
                    ),
                    radius = w * 0.40f,
                    center = Offset(cx, cy)
                )
                drawArc(
                    color = AccentRed,
                    startAngle = -52f,
                    sweepAngle = 104f,
                    useCenter = false,
                    topLeft = Offset(w * 0.12f, h * 0.20f),
                    size = Size(w * 0.34f, h * 0.60f),
                    style = Stroke(width = w * 0.085f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = AccentRed,
                    startAngle = 128f,
                    sweepAngle = 104f,
                    useCenter = false,
                    topLeft = Offset(w * 0.54f, h * 0.20f),
                    size = Size(w * 0.34f, h * 0.60f),
                    style = Stroke(width = w * 0.085f, cap = StrokeCap.Round)
                )
            }
            "swing", "bat" -> {
                val bat = Path().apply {
                    moveTo(w * 0.14f, h * 0.86f)
                    lineTo(w * 0.72f, h * 0.12f)
                    lineTo(w * 0.88f, h * 0.26f)
                    lineTo(w * 0.24f, h * 0.92f)
                    close()
                }
                drawPath(bat, color = outline, style = Stroke(width = w * 0.15f, join = StrokeJoin.Round))
                drawPath(bat, brush = Brush.linearGradient(listOf(hi, activeTint, lo)))
                drawCircle(color = outline, radius = w * 0.19f, center = Offset(w * 0.75f, h * 0.74f))
                drawCircle(brush = Brush.radialGradient(listOf(Color.White, Color(0xFFE2E8F0))), radius = w * 0.14f, center = Offset(w * 0.75f, h * 0.74f))
            }
            "steal", "bolt" -> {
                val bolt = Path().apply {
                    moveTo(w * 0.58f, h * 0.08f)
                    lineTo(w * 0.20f, h * 0.54f)
                    lineTo(w * 0.48f, h * 0.54f)
                    lineTo(w * 0.36f, h * 0.92f)
                    lineTo(w * 0.82f, h * 0.44f)
                    lineTo(w * 0.54f, h * 0.44f)
                    close()
                }
                drawPath(bolt, color = outline, style = Stroke(width = w * 0.15f, join = StrokeJoin.Round))
                drawPath(bolt, brush = Brush.verticalGradient(listOf(hi, activeTint, lo)))
                drawPath(bolt, color = Color.White.copy(alpha = 0.75f), style = Stroke(width = w * 0.05f, join = StrokeJoin.Round))
            }
            "flame" -> {
                val trail = Path().apply {
                    moveTo(w * 0.08f, h * 0.36f)
                    lineTo(w * 0.56f, h * 0.18f)
                    lineTo(w * 0.42f, cy)
                    lineTo(w * 0.56f, h * 0.82f)
                    lineTo(w * 0.08f, h * 0.64f)
                    lineTo(w * 0.24f, cy)
                    close()
                }
                drawPath(trail, brush = Brush.horizontalGradient(listOf(Color.Transparent, activeTint)))
                drawCircle(color = outline, radius = w * 0.30f, center = Offset(w * 0.66f, cy))
                drawCircle(brush = Brush.radialGradient(listOf(Color.White, activeTint, lo)), radius = w * 0.25f, center = Offset(w * 0.66f, cy))
            }
            "target" -> {
                drawCircle(color = outline, radius = w * 0.44f, center = Offset(cx, cy))
                drawCircle(color = activeTint, radius = w * 0.38f, center = Offset(cx, cy), style = Stroke(width = w * 0.13f))
                drawCircle(color = Color.White, radius = w * 0.18f, center = Offset(cx, cy), style = Stroke(width = w * 0.08f))
                drawCircle(color = activeTint, radius = w * 0.09f, center = Offset(cx, cy))
            }
            "curve" -> {
                drawArc(
                    color = outline,
                    startAngle = 150f,
                    sweepAngle = 160f,
                    useCenter = false,
                    topLeft = Offset(w * 0.12f, h * 0.16f),
                    size = Size(w * 0.66f, h * 0.68f),
                    style = Stroke(width = w * 0.20f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = hi,
                    startAngle = 150f,
                    sweepAngle = 160f,
                    useCenter = false,
                    topLeft = Offset(w * 0.12f, h * 0.16f),
                    size = Size(w * 0.66f, h * 0.68f),
                    style = Stroke(width = w * 0.11f, cap = StrokeCap.Round)
                )
                drawCircle(color = outline, radius = w * 0.25f, center = Offset(w * 0.66f, h * 0.64f))
                drawCircle(brush = Brush.radialGradient(listOf(Color.White, activeTint, lo)), radius = w * 0.20f, center = Offset(w * 0.66f, h * 0.64f))
            }
            "glove" -> {
                val g = Path().apply {
                    moveTo(w * 0.20f, h * 0.32f)
                    quadraticTo(cx, h * 0.10f, w * 0.80f, h * 0.32f)
                    lineTo(w * 0.74f, h * 0.82f)
                    quadraticTo(cx, h * 0.94f, w * 0.26f, h * 0.82f)
                    close()
                }
                drawPath(g, color = outline, style = Stroke(width = w * 0.14f, join = StrokeJoin.Round))
                drawPath(g, brush = Brush.verticalGradient(listOf(hi, activeTint, lo)))
                drawCircle(color = Color.White, radius = w * 0.15f, center = Offset(cx, h * 0.56f))
            }
            "heart", "heal", "recover" -> {
                drawRoundRect(
                    color = outline,
                    topLeft = Offset(w * 0.12f, h * 0.12f),
                    size = Size(w * 0.76f, h * 0.76f),
                    cornerRadius = CornerRadius(w * 0.22f, w * 0.22f)
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(activeTint.copy(alpha = 0.45f), lo)),
                    topLeft = Offset(w * 0.15f, h * 0.15f),
                    size = Size(w * 0.70f, h * 0.70f),
                    cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
                )
                drawRoundRect(color = Color.White, topLeft = Offset(cx - w * 0.10f, h * 0.24f), size = Size(w * 0.20f, h * 0.52f), cornerRadius = CornerRadius(2f, 2f))
                drawRoundRect(color = Color.White, topLeft = Offset(w * 0.24f, cy - h * 0.10f), size = Size(w * 0.52f, h * 0.20f), cornerRadius = CornerRadius(2f, 2f))
            }
            "shield" -> SkillMotifIcon3DCanvasDraw(this, "shield", activeTint, hi, lo, outline)
            "diamond", "match" -> SkillMotifIcon3DCanvasDraw(this, "diamond", activeTint, hi, lo, outline)
            "tactic" -> {
                drawRoundRect(
                    color = outline,
                    topLeft = Offset(w * 0.14f, h * 0.12f),
                    size = Size(w * 0.72f, h * 0.78f),
                    cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(hi, activeTint, lo)),
                    topLeft = Offset(w * 0.18f, h * 0.16f),
                    size = Size(w * 0.64f, h * 0.70f),
                    cornerRadius = CornerRadius(w * 0.11f, w * 0.11f)
                )
                drawLine(color = outline, start = Offset(w * 0.30f, h * 0.38f), end = Offset(w * 0.70f, h * 0.38f), strokeWidth = w * 0.10f, cap = StrokeCap.Round)
                drawLine(color = outline, start = Offset(w * 0.30f, h * 0.56f), end = Offset(w * 0.62f, h * 0.56f), strokeWidth = w * 0.10f, cap = StrokeCap.Round)
                drawCircle(color = outline, radius = w * 0.10f, center = Offset(w * 0.66f, h * 0.70f))
            }
            "sub" -> {
                val topArr = Path().apply {
                    moveTo(w * 0.14f, h * 0.36f)
                    lineTo(w * 0.68f, h * 0.36f)
                    lineTo(w * 0.58f, h * 0.18f)
                    lineTo(w * 0.88f, h * 0.36f)
                    lineTo(w * 0.58f, h * 0.54f)
                    lineTo(w * 0.68f, h * 0.36f)
                }
                val botArr = Path().apply {
                    moveTo(w * 0.86f, h * 0.66f)
                    lineTo(w * 0.32f, h * 0.66f)
                    lineTo(w * 0.42f, h * 0.48f)
                    lineTo(w * 0.12f, h * 0.66f)
                    lineTo(w * 0.42f, h * 0.84f)
                    lineTo(w * 0.32f, h * 0.66f)
                }
                drawPath(topArr, color = hi, style = Stroke(width = w * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawPath(botArr, color = activeTint, style = Stroke(width = w * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            "speed" -> {
                val p1 = Path().apply {
                    moveTo(w * 0.14f, h * 0.22f)
                    lineTo(w * 0.48f, cy)
                    lineTo(w * 0.14f, h * 0.78f)
                    close()
                }
                val p2 = Path().apply {
                    moveTo(w * 0.50f, h * 0.22f)
                    lineTo(w * 0.86f, cy)
                    lineTo(w * 0.50f, h * 0.78f)
                    close()
                }
                drawPath(p1, color = outline, style = Stroke(width = w * 0.12f, join = StrokeJoin.Round))
                drawPath(p2, color = outline, style = Stroke(width = w * 0.12f, join = StrokeJoin.Round))
                drawPath(p1, brush = Brush.verticalGradient(listOf(hi, activeTint)))
                drawPath(p2, brush = Brush.verticalGradient(listOf(hi, activeTint)))
            }
            "play" -> {
                val tri = Path().apply {
                    moveTo(w * 0.24f, h * 0.16f)
                    lineTo(w * 0.84f, cy)
                    lineTo(w * 0.24f, h * 0.84f)
                    close()
                }
                drawPath(tri, color = outline, style = Stroke(width = w * 0.14f, join = StrokeJoin.Round))
                drawPath(tri, brush = Brush.verticalGradient(listOf(hi, activeTint, lo)))
            }
            "pause" -> {
                drawRoundRect(color = outline, topLeft = Offset(w * 0.20f, h * 0.16f), size = Size(w * 0.24f, h * 0.68f), cornerRadius = CornerRadius(3f, 3f))
                drawRoundRect(color = outline, topLeft = Offset(w * 0.56f, h * 0.16f), size = Size(w * 0.24f, h * 0.68f), cornerRadius = CornerRadius(3f, 3f))
                drawRoundRect(brush = Brush.verticalGradient(listOf(hi, activeTint)), topLeft = Offset(w * 0.23f, h * 0.19f), size = Size(w * 0.18f, h * 0.62f), cornerRadius = CornerRadius(2f, 2f))
                drawRoundRect(brush = Brush.verticalGradient(listOf(hi, activeTint)), topLeft = Offset(w * 0.59f, h * 0.19f), size = Size(w * 0.18f, h * 0.62f), cornerRadius = CornerRadius(2f, 2f))
            }
            "skip" -> {
                val tri = Path().apply {
                    moveTo(w * 0.16f, h * 0.18f)
                    lineTo(w * 0.62f, cy)
                    lineTo(w * 0.16f, h * 0.82f)
                    close()
                }
                drawPath(tri, color = outline, style = Stroke(width = w * 0.12f, join = StrokeJoin.Round))
                drawPath(tri, brush = Brush.verticalGradient(listOf(hi, activeTint)))
                drawRoundRect(color = outline, topLeft = Offset(w * 0.68f, h * 0.18f), size = Size(w * 0.18f, h * 0.64f), cornerRadius = CornerRadius(2f, 2f))
                drawRoundRect(brush = Brush.verticalGradient(listOf(hi, activeTint)), topLeft = Offset(w * 0.70f, h * 0.21f), size = Size(w * 0.14f, h * 0.58f), cornerRadius = CornerRadius(2f, 2f))
            }
            "sound_on" -> {
                val spk = Path().apply {
                    moveTo(w * 0.12f, h * 0.36f)
                    lineTo(w * 0.32f, h * 0.36f)
                    lineTo(w * 0.56f, h * 0.16f)
                    lineTo(w * 0.56f, h * 0.84f)
                    lineTo(w * 0.32f, h * 0.64f)
                    lineTo(w * 0.12f, h * 0.64f)
                    close()
                }
                drawPath(spk, color = outline, style = Stroke(width = w * 0.12f, join = StrokeJoin.Round))
                drawPath(spk, brush = Brush.verticalGradient(listOf(hi, activeTint, lo)))
                drawArc(color = activeTint, startAngle = -45f, sweepAngle = 90f, useCenter = false, topLeft = Offset(w * 0.44f, h * 0.28f), size = Size(w * 0.28f, h * 0.44f), style = Stroke(width = w * 0.10f, cap = StrokeCap.Round))
                drawArc(color = hi, startAngle = -52f, sweepAngle = 104f, useCenter = false, topLeft = Offset(w * 0.52f, h * 0.16f), size = Size(w * 0.38f, h * 0.68f), style = Stroke(width = w * 0.09f, cap = StrokeCap.Round))
            }
            "sound_off" -> {
                val spk = Path().apply {
                    moveTo(w * 0.12f, h * 0.36f)
                    lineTo(w * 0.32f, h * 0.36f)
                    lineTo(w * 0.56f, h * 0.16f)
                    lineTo(w * 0.56f, h * 0.84f)
                    lineTo(w * 0.32f, h * 0.64f)
                    lineTo(w * 0.12f, h * 0.64f)
                    close()
                }
                drawPath(spk, color = outline, style = Stroke(width = w * 0.12f, join = StrokeJoin.Round))
                drawPath(spk, brush = Brush.verticalGradient(listOf(Color(0xFF94A3B8), Color(0xFF475569))))
                drawLine(color = outline, start = Offset(w * 0.62f, h * 0.32f), end = Offset(w * 0.88f, h * 0.68f), strokeWidth = w * 0.16f, cap = StrokeCap.Round)
                drawLine(color = AccentRed, start = Offset(w * 0.62f, h * 0.32f), end = Offset(w * 0.88f, h * 0.68f), strokeWidth = w * 0.10f, cap = StrokeCap.Round)
                drawLine(color = AccentRed, start = Offset(w * 0.88f, h * 0.32f), end = Offset(w * 0.62f, h * 0.68f), strokeWidth = w * 0.10f, cap = StrokeCap.Round)
            }
            "reroll" -> {
                drawArc(
                    color = outline,
                    startAngle = -30f,
                    sweepAngle = 275f,
                    useCenter = false,
                    topLeft = Offset(w * 0.16f, h * 0.16f),
                    size = Size(w * 0.68f, h * 0.68f),
                    style = Stroke(width = w * 0.20f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = hi,
                    startAngle = -30f,
                    sweepAngle = 275f,
                    useCenter = false,
                    topLeft = Offset(w * 0.16f, h * 0.16f),
                    size = Size(w * 0.68f, h * 0.68f),
                    style = Stroke(width = w * 0.12f, cap = StrokeCap.Round)
                )
                val head = Path().apply {
                    moveTo(w * 0.88f, h * 0.38f)
                    lineTo(w * 0.64f, h * 0.36f)
                    lineTo(w * 0.80f, h * 0.14f)
                    close()
                }
                drawPath(head, color = activeTint)
            }
            "save" -> {
                drawRoundRect(color = outline, topLeft = Offset(w * 0.12f, h * 0.12f), size = Size(w * 0.76f, h * 0.76f), cornerRadius = CornerRadius(w * 0.14f, w * 0.14f))
                drawRoundRect(brush = Brush.verticalGradient(listOf(hi, activeTint, lo)), topLeft = Offset(w * 0.16f, h * 0.16f), size = Size(w * 0.68f, h * 0.68f), cornerRadius = CornerRadius(w * 0.10f, w * 0.10f))
                drawRect(color = Color.White, topLeft = Offset(w * 0.28f, h * 0.18f), size = Size(w * 0.44f, h * 0.22f))
                drawRoundRect(color = outline, topLeft = Offset(w * 0.26f, h * 0.52f), size = Size(w * 0.48f, h * 0.24f), cornerRadius = CornerRadius(2f, 2f))
            }
            "load" -> {
                val folder = Path().apply {
                    moveTo(w * 0.12f, h * 0.22f)
                    lineTo(w * 0.42f, h * 0.22f)
                    lineTo(w * 0.52f, h * 0.32f)
                    lineTo(w * 0.88f, h * 0.32f)
                    lineTo(w * 0.88f, h * 0.82f)
                    lineTo(w * 0.12f, h * 0.82f)
                    close()
                }
                drawPath(folder, color = outline, style = Stroke(width = w * 0.14f, join = StrokeJoin.Round))
                drawPath(folder, brush = Brush.verticalGradient(listOf(hi, activeTint, lo)))
                drawLine(color = Color.White, start = Offset(w * 0.24f, h * 0.48f), end = Offset(w * 0.76f, h * 0.48f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
            }
            "delete" -> {
                drawRoundRect(color = outline, topLeft = Offset(w * 0.22f, h * 0.28f), size = Size(w * 0.56f, h * 0.60f), cornerRadius = CornerRadius(w * 0.10f, w * 0.10f))
                drawRoundRect(brush = Brush.verticalGradient(listOf(hi, activeTint, lo)), topLeft = Offset(w * 0.26f, h * 0.32f), size = Size(w * 0.48f, h * 0.52f), cornerRadius = CornerRadius(w * 0.08f, w * 0.08f))
                drawLine(color = hi, start = Offset(w * 0.16f, h * 0.24f), end = Offset(w * 0.84f, h * 0.24f), strokeWidth = w * 0.11f, cap = StrokeCap.Round)
                drawLine(color = outline, start = Offset(w * 0.40f, h * 0.44f), end = Offset(w * 0.40f, h * 0.72f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
                drawLine(color = outline, start = Offset(w * 0.60f, h * 0.44f), end = Offset(w * 0.60f, h * 0.72f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
            }
            "profile" -> {
                drawCircle(color = outline, radius = w * 0.20f, center = Offset(cx, h * 0.32f))
                drawCircle(brush = Brush.radialGradient(listOf(hi, activeTint)), radius = w * 0.16f, center = Offset(cx, h * 0.32f))
                val body = Path().apply {
                    moveTo(w * 0.18f, h * 0.88f)
                    quadraticTo(cx, h * 0.50f, w * 0.82f, h * 0.88f)
                    close()
                }
                drawPath(body, color = outline, style = Stroke(width = w * 0.12f, join = StrokeJoin.Round))
                drawPath(body, brush = Brush.verticalGradient(listOf(hi, activeTint, lo)))
            }
            "trophy" -> {
                val cup = Path().apply {
                    moveTo(w * 0.22f, h * 0.18f)
                    lineTo(w * 0.78f, h * 0.18f)
                    lineTo(w * 0.66f, h * 0.56f)
                    lineTo(w * 0.34f, h * 0.56f)
                    close()
                }
                drawPath(cup, color = outline, style = Stroke(width = w * 0.14f, join = StrokeJoin.Round))
                drawPath(cup, brush = Brush.verticalGradient(listOf(Color(0xFFFEF08A), activeTint, lo)))
                drawLine(color = activeTint, start = Offset(cx, h * 0.56f), end = Offset(cx, h * 0.78f), strokeWidth = w * 0.14f)
                drawRoundRect(color = activeTint, topLeft = Offset(w * 0.28f, h * 0.76f), size = Size(w * 0.44f, h * 0.12f), cornerRadius = CornerRadius(2f, 2f))
            }
            "coin" -> {
                drawCircle(color = outline, radius = w * 0.43f, center = Offset(cx, cy))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFEF9C3), AccentGold, Color(0xFFB45309)),
                        center = Offset(w * 0.36f, h * 0.34f),
                        radius = w * 0.54f
                    ),
                    radius = w * 0.38f,
                    center = Offset(cx, cy)
                )
                drawCircle(color = Color.White.copy(alpha = 0.65f), radius = w * 0.27f, center = Offset(cx, cy), style = Stroke(width = w * 0.06f))
            }
            "facility" -> {
                val dome = Path().apply {
                    moveTo(w * 0.14f, h * 0.56f)
                    quadraticTo(cx, h * 0.12f, w * 0.86f, h * 0.56f)
                    lineTo(w * 0.86f, h * 0.84f)
                    lineTo(w * 0.14f, h * 0.84f)
                    close()
                }
                drawPath(dome, color = outline, style = Stroke(width = w * 0.14f, join = StrokeJoin.Round))
                drawPath(dome, brush = Brush.verticalGradient(listOf(hi, activeTint, lo)))
                drawLine(color = Color.White, start = Offset(w * 0.20f, h * 0.58f), end = Offset(w * 0.80f, h * 0.58f), strokeWidth = w * 0.08f)
            }
            else -> { // news / generic
                drawRoundRect(color = outline, topLeft = Offset(w * 0.14f, h * 0.16f), size = Size(w * 0.72f, h * 0.68f), cornerRadius = CornerRadius(w * 0.12f, w * 0.12f))
                drawRoundRect(brush = Brush.verticalGradient(listOf(hi, activeTint, lo)), topLeft = Offset(w * 0.18f, h * 0.20f), size = Size(w * 0.64f, h * 0.60f), cornerRadius = CornerRadius(w * 0.09f, w * 0.09f))
                drawLine(color = outline, start = Offset(w * 0.28f, h * 0.40f), end = Offset(w * 0.72f, h * 0.40f), strokeWidth = w * 0.10f, cap = StrokeCap.Round)
                drawLine(color = outline, start = Offset(w * 0.28f, h * 0.60f), end = Offset(w * 0.60f, h * 0.60f), strokeWidth = w * 0.10f, cap = StrokeCap.Round)
            }
        }
    }
}

private fun SkillMotifIcon3DCanvasDraw(
    scope: androidx.compose.ui.graphics.drawscope.DrawScope,
    motif: String,
    primary: Color,
    hi: Color,
    lo: Color,
    outline: Color
) {
    val w = scope.size.width
    val h = scope.size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    if (motif == "diamond") {
        val p = Path().apply {
            moveTo(cx, h * 0.08f)
            lineTo(w * 0.92f, cy)
            lineTo(cx, h * 0.92f)
            lineTo(w * 0.08f, cy)
            close()
        }
        scope.drawPath(p, color = outline, style = Stroke(width = w * 0.14f, join = StrokeJoin.Round))
        scope.drawPath(p, brush = Brush.verticalGradient(listOf(hi, primary, lo)))
        scope.drawPath(p, color = Color.White.copy(alpha = 0.78f), style = Stroke(width = w * 0.05f, join = StrokeJoin.Round))
    } else {
        val shield = Path().apply {
            moveTo(cx, h * 0.08f)
            lineTo(w * 0.88f, h * 0.24f)
            lineTo(w * 0.80f, h * 0.68f)
            lineTo(cx, h * 0.92f)
            lineTo(w * 0.20f, h * 0.68f)
            lineTo(w * 0.12f, h * 0.24f)
            close()
        }
        scope.drawPath(shield, color = outline, style = Stroke(width = w * 0.14f, join = StrokeJoin.Round))
        scope.drawPath(shield, brush = Brush.verticalGradient(listOf(hi, primary, lo)))
        scope.drawPath(shield, color = Color.White.copy(alpha = 0.75f), style = Stroke(width = w * 0.05f, join = StrokeJoin.Round))
    }
}
