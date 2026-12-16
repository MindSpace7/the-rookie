package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GameCatalog
import com.example.data.TeamBrand
import com.example.ui.theme.SportsSerifFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private fun nationalCrestDrawableRes(motif: String): Int? = when (motif) {
    "flag_kr" -> R.drawable.img_crest_kor
    "flag_jp" -> R.drawable.img_crest_jpn
    "flag_us" -> R.drawable.img_crest_usa
    "flag_tw" -> R.drawable.img_crest_tpe
    else -> null
}

/**
 * Championship league 3D metallic crest emblem (generated asset) for headers & trophies.
 */
@Composable
fun ChampionshipCrestImage(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(size * 0.24f)
    Box(
        modifier = modifier
            .size(size)
            .shadow(elevation = (size * 0.14f).coerceAtMost(8.dp), shape = shape, clip = false)
            .clip(shape)
            .background(Color(0xFF070A12))
            .border(
                width = (size * 0.04f).coerceIn(1.dp, 2.dp),
                brush = Brush.linearGradient(listOf(Color(0xFFFEF08A), Color(0xFFD97706), Color(0xFFE2E8F0))),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_crest_pro_league),
            contentDescription = "리그 챔피언십 엠블럼",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * Pro sports 3D beveled crest renderer supporting:
 * - Generated 3D metallic drawables for National Teams (KOR/JPN/USA/TPE)
 * - Style-specific silhouettes: power (angular heavy bevel), speed (streamlined tilted wings), defense (symmetrical heraldic shield)
 * - Metallic frames, recessed bevel grooves, embroidery double-stitching, custom vector motifs, 3D sports serif monogram, and folded team-name ribbon banner
 */
@Composable
fun ProClubCrestBadge(
    teamName: String,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier,
    showBanner: Boolean = size >= 30.dp
) {
    val brand = remember(teamName) { GameCatalog.getTeamBrand(teamName) }
    val natRes = remember(brand.motif) { nationalCrestDrawableRes(brand.motif) }

    if (natRes != null) {
        val rimWidth = (size * 0.045f).coerceIn(0.8.dp, 2.2.dp)
        val clipShape = if (size >= 24.dp) RoundedCornerShape(size * 0.22f) else CircleShape
        Box(
            modifier = modifier
                .size(size)
                .clip(clipShape)
                .background(Color(0xFF070A12))
                .border(
                    width = rimWidth,
                    brush = Brush.linearGradient(
                        listOf(Color(0xFFFEF3C7), Color(brand.secondaryHex), Color(brand.accentHex))
                    ),
                    shape = clipShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = natRes),
                contentDescription = "$teamName 엠블럼",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        return
    }

    val textMeasurer = rememberTextMeasurer()
    val code = brand.code.ifBlank { teamName.take(2).uppercase().ifBlank { "PRO" } }
    val bannerLabel = remember(brand, teamName) {
        brand.bannerText.ifBlank { teamName.takeLast(min(8, teamName.length)).uppercase() }
    }
    val codeFontSize = remember(size, code) {
        val ratio = when {
            code.length >= 4 -> 0.19f
            code.length == 3 -> 0.23f
            code.length == 2 -> 0.29f
            else -> 0.36f
        }
        (size.value * ratio).coerceIn(5.5f, 22f).sp
    }
    val bannerFontSize = remember(size, bannerLabel) {
        val ratio = when {
            bannerLabel.length >= 9 -> 0.088f
            bannerLabel.length >= 7 -> 0.100f
            else -> 0.112f
        }
        (size.value * ratio).coerceIn(4.8f, 11.5f).sp
    }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f
        val hasBanner = showBanner && w >= 56f
        val cy = if (hasBanner) h * 0.45f else h * 0.50f
        val r = min(w, h) * (if (hasBanner) 0.44f else 0.47f)

        val primary = Color(brand.accentHex)
        val secondary = Color(brand.secondaryHex)
        val primaryLight = blendCrestColor(primary, Color.White, 0.34f)
        val primaryDark = blendCrestColor(primary, Color(0xFF03060D), 0.72f)
        val metalHighlight = blendCrestColor(secondary, Color.White, 0.58f)
        val metalShadow = blendCrestColor(secondary, Color(0xFF080D18), 0.62f)
        val isCompact = w < 42f
        val isLarge = w >= 84f

        // 1. Style-driven Crest Backing (Crossed Bats / Aerodynamic Speed Wings / Regal Laurels)
        if (!isCompact) {
            drawStyleFlanks(brand.style, cx, cy, r, metalHighlight, secondary, metalShadow, isLarge)
        }

        // 2. Style-driven Shield Silhouette Builder
        fun crestPath(scale: Float, yOff: Float = 0f): Path =
            buildStyleCrestPath(brand.style, cx, cy + yOff, r * scale)

        // Heavy cast shadow for 3D volume
        drawPath(
            path = crestPath(0.96f, r * (if (isCompact) 0.06f else 0.11f)),
            color = Color(0xCC020408)
        )

        // High-contrast dark silhouette rim so crest never blends into backgrounds
        val silhouettePath = crestPath(1.00f)
        drawPath(path = silhouettePath, color = Color(0xFF03060C))

        // Outer heavy beveled metallic frame (die-cast 5-stop reflection)
        val outerMetal = crestPath(0.94f)
        val metalBrush = Brush.linearGradient(
            colors = listOf(
                metalHighlight,
                secondary,
                Color(0xFF1F2937),
                metalHighlight,
                metalShadow
            ),
            start = Offset(cx - r * 0.9f, cy - r * 0.9f),
            end = Offset(cx + r * 0.9f, cy + r * 0.9f)
        )
        drawPath(path = outerMetal, brush = metalBrush)
        // Bright specular top bevel rim stroke
        drawPath(
            path = outerMetal,
            color = Color.White.copy(alpha = if (isCompact) 0.55f else 0.72f),
            style = Stroke(width = (r * 0.038f).coerceAtLeast(0.75f), join = StrokeJoin.Round)
        )

        // Recessed dark bevel channel between metal rim and enamel field
        val groovePath = crestPath(0.84f)
        drawPath(
            path = groovePath,
            color = Color(0xFF050810)
        )

        // Inner sculpted enamel field
        val innerField = crestPath(0.79f)
        drawPath(
            path = innerField,
            brush = Brush.radialGradient(
                colors = listOf(primaryLight, primary, primaryDark),
                center = Offset(cx - r * 0.18f, cy - r * 0.28f),
                radius = r * 1.15f
            )
        )

        // Clipped inner textures, style accents, metallic sheen & team motif
        clipPath(innerField) {
            // Subtle diagonal fabric/embroidery twill texture lines
            if (!isCompact) {
                val step = (r * 0.19f).coerceAtLeast(4f)
                var gx = cx - r * 1.6f
                while (gx < cx + r * 1.6f) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.045f),
                        start = Offset(gx, cy - r * 1.1f),
                        end = Offset(gx + r * 0.8f, cy + r * 1.1f),
                        strokeWidth = 1f
                    )
                    gx += step
                }
            }

            // Style-specific inner geometric accent
            when (brand.style) {
                "power" -> {
                    // Bold vertical split / energy wedge behind motif
                    val wedge = Path().apply {
                        moveTo(cx, cy - r * 0.90f)
                        lineTo(cx + r * 0.82f, cy - r * 0.45f)
                        lineTo(cx + r * 0.16f, cy + r * 0.92f)
                        lineTo(cx, cy + r * 0.92f)
                        close()
                    }
                    drawPath(wedge, color = Color.Black.copy(alpha = 0.22f))
                    drawLine(
                        color = secondary.copy(alpha = 0.28f),
                        start = Offset(cx - r * 0.82f, cy + r * 0.38f),
                        end = Offset(cx + r * 0.82f, cy - r * 0.42f),
                        strokeWidth = (r * 0.12f).coerceAtLeast(2f)
                    )
                }
                "speed" -> {
                    // Sweeping dual velocity slashes across crest
                    listOf(-0.22f, 0.08f).forEachIndexed { idx, offsetY ->
                        val slash = Path().apply {
                            moveTo(cx - r * 0.92f, cy + r * (0.48f + offsetY))
                            lineTo(cx + r * 0.92f, cy + r * (-0.36f + offsetY))
                            lineTo(cx + r * 0.92f, cy + r * (-0.18f + offsetY))
                            lineTo(cx - r * 0.92f, cy + r * (0.64f + offsetY))
                            close()
                        }
                        drawPath(
                            slash,
                            color = (if (idx == 0) metalHighlight else secondary).copy(alpha = if (idx == 0) 0.20f else 0.14f)
                        )
                    }
                }
                else -> {
                    // Symmetrical heraldic vertical split & subtle radial rays
                    drawRect(
                        color = Color.Black.copy(alpha = 0.16f),
                        topLeft = Offset(cx, cy - r),
                        size = Size(r, r * 2f)
                    )
                }
            }

            // Custom Team Identity Motif (watermark-strength at small sizes, bold & faceted at large sizes)
            drawTeamMotif(
                motif = brand.motif,
                cx = cx,
                cy = cy - r * (if (isCompact) 0.04f else 0.16f),
                r = r * (if (isCompact) 0.56f else 0.52f),
                accent = metalHighlight,
                secondary = secondary,
                alphaScale = if (isCompact) 0.36f else 0.58f
            )

            // Upper-left metallic gloss arc sheen
            val gloss = Path().apply {
                moveTo(cx - r * 0.92f, cy - r * 0.92f)
                lineTo(cx + r * 0.78f, cy - r * 0.92f)
                lineTo(cx + r * 0.06f, cy + r * 0.04f)
                lineTo(cx - r * 0.92f, cy + r * 0.20f)
                close()
            }
            drawPath(
                gloss,
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.20f), Color.Transparent)
                )
            )
        }

        // 3. Double-stitched metallic embroidery inner rim
        val stitchPath = crestPath(0.71f)
        drawPath(
            path = stitchPath,
            color = metalHighlight.copy(alpha = 0.80f),
            style = Stroke(
                width = (r * 0.040f).coerceAtLeast(0.7f),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(r * 0.16f, r * 0.09f), 0f)
            )
        )

        // 4. Championship Apex Star(s) & Corner Rivets
        if (!isCompact) {
            drawStarMotif(
                scope = this,
                cx = cx,
                cy = cy - r * 0.58f,
                outerR = (r * 0.13f).coerceAtLeast(2.0f),
                colorTop = metalHighlight,
                colorBot = metalShadow
            )
            if (isLarge && brand.style != "speed") {
                drawStarMotif(this, cx - r * 0.30f, cy - r * 0.52f, r * 0.075f, metalHighlight, metalShadow)
                drawStarMotif(this, cx + r * 0.30f, cy - r * 0.52f, r * 0.075f, metalHighlight, metalShadow)
            }
            // Subtle metallic rivets on shield shoulders
            listOf(-0.62f, 0.62f).forEach { sx ->
                drawCircle(color = Color(0xFF05080F), radius = (r * 0.052f).coerceAtLeast(1.1f), center = Offset(cx + r * sx, cy - r * 0.44f))
                drawCircle(color = metalHighlight, radius = (r * 0.032f).coerceAtLeast(0.8f), center = Offset(cx + r * sx, cy - r * 0.44f))
            }
        }

        // 5. Bold 3D Beveled Sports Serif Monogram
        drawBeveledCrestText(
            textMeasurer = textMeasurer,
            text = code,
            cx = cx,
            cy = cy + r * (if (isCompact) 0.02f else 0.08f),
            styleBase = TextStyle(
                fontSize = codeFontSize,
                fontWeight = FontWeight.Black,
                fontFamily = SportsSerifFontFamily,
                letterSpacing = if (code.length >= 3) (-0.5).sp else 0.sp
            ),
            bevelColor = secondary,
            topColor = Color.White,
            shadowOffset = (r * 0.065f).coerceIn(0.8f, 2.6f)
        )

        // 6. Folded 3D Team-Name Ribbon Banner (only on medium/large crests so tiny badges stay razor clean)
        if (hasBanner) {
            drawCrestRibbonBanner(
                textMeasurer = textMeasurer,
                label = bannerLabel,
                style = brand.style,
                cx = cx,
                cy = cy + r * 0.68f,
                r = r,
                fontSize = bannerFontSize,
                primary = primary,
                secondary = secondary,
                metalHighlight = metalHighlight,
                metalShadow = metalShadow
            )
        }
    }
}

private fun buildStyleCrestPath(style: String, cx: Float, cy: Float, sr: Float): Path = Path().apply {
    when (style) {
        "power" -> {
            // Heavy octagonal angular battle crest with strong flared shoulders
            moveTo(cx, cy - sr * 0.96f)
            lineTo(cx + sr * 0.56f, cy - sr * 0.80f)
            lineTo(cx + sr * 0.94f, cy - sr * 0.52f)
            lineTo(cx + sr * 0.84f, cy + sr * 0.22f)
            lineTo(cx + sr * 0.56f, cy + sr * 0.64f)
            lineTo(cx, cy + sr * 0.98f)
            lineTo(cx - sr * 0.56f, cy + sr * 0.64f)
            lineTo(cx - sr * 0.84f, cy + sr * 0.22f)
            lineTo(cx - sr * 0.94f, cy - sr * 0.52f)
            lineTo(cx - sr * 0.56f, cy - sr * 0.80f)
            close()
        }
        "speed" -> {
            // Sleek dynamic slanted aerodynamic chevron/diamond shield
            val lean = sr * 0.08f
            moveTo(cx + lean, cy - sr * 0.96f)
            lineTo(cx + sr * 0.92f + lean * 0.6f, cy - sr * 0.56f)
            lineTo(cx + sr * 0.72f - lean * 0.1f, cy + sr * 0.26f)
            quadraticTo(cx + sr * 0.34f - lean * 0.4f, cy + sr * 0.74f, cx - lean, cy + sr * 0.98f)
            quadraticTo(cx - sr * 0.42f - lean * 0.4f, cy + sr * 0.74f, cx - sr * 0.76f - lean * 0.1f, cy + sr * 0.26f)
            lineTo(cx - sr * 0.88f + lean * 0.6f, cy - sr * 0.56f)
            close()
        }
        else -> {
            // Classic symmetrical monumental heraldic shield
            moveTo(cx, cy - sr * 0.95f)
            quadraticTo(cx + sr * 0.42f, cy - sr * 0.88f, cx + sr * 0.88f, cy - sr * 0.64f)
            lineTo(cx + sr * 0.80f, cy + sr * 0.18f)
            quadraticTo(cx + sr * 0.52f, cy + sr * 0.78f, cx, cy + sr * 0.98f)
            quadraticTo(cx - sr * 0.52f, cy + sr * 0.78f, cx - sr * 0.80f, cy + sr * 0.18f)
            lineTo(cx - sr * 0.88f, cy - sr * 0.64f)
            quadraticTo(cx - sr * 0.42f, cy - sr * 0.88f, cx, cy - sr * 0.95f)
            close()
        }
    }
}

private fun DrawScope.drawStyleFlanks(
    style: String,
    cx: Float,
    cy: Float,
    r: Float,
    metalHighlight: Color,
    secondary: Color,
    metalShadow: Color,
    isLarge: Boolean
) {
    when (style) {
        "speed" -> {
            // Sweeping dual aerodynamic chrome velocity wings
            listOf(-1f, 1f).forEach { dir ->
                for (i in 0..2) {
                    val yBase = cy - r * (0.28f - i * 0.20f)
                    val span = r * (1.16f - i * 0.12f)
                    val wing = Path().apply {
                        moveTo(cx + dir * r * 0.62f, yBase)
                        lineTo(cx + dir * span, yBase - r * (0.28f - i * 0.04f))
                        lineTo(cx + dir * (span - r * 0.16f), yBase + r * 0.06f)
                        lineTo(cx + dir * r * 0.62f, yBase + r * 0.13f)
                        close()
                    }
                    drawPath(
                        wing,
                        brush = Brush.horizontalGradient(
                            if (dir > 0) listOf(metalShadow, secondary, metalHighlight)
                            else listOf(metalHighlight, secondary, metalShadow)
                        )
                    )
                    drawPath(wing, color = Color(0xCC03060C), style = Stroke(width = 0.8f))
                }
            }
        }
        "power" -> {
            // Heavy crossed 3D power baseball bats behind crest
            listOf(-42f, 42f).forEach { ang ->
                withTransform({ rotate(degrees = ang, pivot = Offset(cx, cy)) }) {
                    val bat = Path().apply {
                        moveTo(cx - r * 0.055f, cy + r * 1.04f)
                        lineTo(cx - r * 0.040f, cy - r * 0.10f)
                        lineTo(cx - r * 0.115f, cy - r * 0.98f)
                        quadraticTo(cx, cy - r * 1.09f, cx + r * 0.115f, cy - r * 0.98f)
                        lineTo(cx + r * 0.040f, cy - r * 0.10f)
                        lineTo(cx + r * 0.055f, cy + r * 1.04f)
                        close()
                    }
                    drawPath(
                        bat,
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFF78350F), Color(0xFFF59E0B), Color(0xFFFEF3C7), Color(0xFF78350F)),
                            startX = cx - r * 0.12f,
                            endX = cx + r * 0.12f
                        )
                    )
                    drawPath(bat, color = Color(0xDD03060C), style = Stroke(width = if (isLarge) 1.4f else 0.9f))
                    drawCircle(color = metalHighlight, radius = (r * 0.07f).coerceAtLeast(1.2f), center = Offset(cx, cy + r * 1.05f))
                }
            }
        }
        else -> {
            // Classic symmetrical crossed bats + subtle shield crest collar
            listOf(-36f, 36f).forEach { ang ->
                withTransform({ rotate(degrees = ang, pivot = Offset(cx, cy)) }) {
                    drawLine(
                        brush = Brush.verticalGradient(listOf(metalHighlight, Color(0xFFD97706), Color(0xFF78350F))),
                        start = Offset(cx, cy - r * 0.96f),
                        end = Offset(cx, cy + r * 0.96f),
                        strokeWidth = (r * 0.12f).coerceAtLeast(1.5f),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color(0x9903060C),
                        start = Offset(cx, cy - r * 0.96f),
                        end = Offset(cx, cy + r * 0.96f),
                        strokeWidth = (r * 0.03f).coerceAtLeast(0.5f)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawTeamMotif(
    motif: String,
    cx: Float,
    cy: Float,
    r: Float,
    accent: Color,
    secondary: Color,
    alphaScale: Float
) {
    val fill = accent.copy(alpha = alphaScale * 0.80f)
    val subFill = secondary.copy(alpha = alphaScale * 0.65f)
    val outline = Color.Black.copy(alpha = alphaScale * 0.45f)

    when (motif) {
        "bear" -> {
            // Fierce faceted bear head silhouette
            drawCircle(fill, radius = r * 0.24f, center = Offset(cx - r * 0.44f, cy - r * 0.36f))
            drawCircle(fill, radius = r * 0.24f, center = Offset(cx + r * 0.44f, cy - r * 0.36f))
            val head = Path().apply {
                moveTo(cx, cy - r * 0.50f)
                lineTo(cx + r * 0.56f, cy - r * 0.16f)
                lineTo(cx + r * 0.46f, cy + r * 0.36f)
                lineTo(cx, cy + r * 0.56f)
                lineTo(cx - r * 0.46f, cy + r * 0.36f)
                lineTo(cx - r * 0.56f, cy - r * 0.16f)
                close()
            }
            drawPath(head, fill)
            drawPath(head, outline, style = Stroke(width = 1.2f))
            drawPath(
                Path().apply {
                    moveTo(cx - r * 0.28f, cy - r * 0.08f)
                    lineTo(cx, cy + r * 0.06f)
                    lineTo(cx + r * 0.28f, cy - r * 0.08f)
                },
                subFill,
                style = Stroke(width = (r * 0.11f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
            )
        }
        "tiger" -> {
            // Sharp roaring tiger head + diagonal cheek stripes
            val head = Path().apply {
                moveTo(cx - r * 0.54f, cy - r * 0.48f)
                lineTo(cx - r * 0.22f, cy - r * 0.26f)
                lineTo(cx + r * 0.22f, cy - r * 0.26f)
                lineTo(cx + r * 0.54f, cy - r * 0.48f)
                lineTo(cx + r * 0.62f, cy + r * 0.10f)
                lineTo(cx, cy + r * 0.56f)
                lineTo(cx - r * 0.62f, cy + r * 0.10f)
                close()
            }
            drawPath(head, fill)
            listOf(-1f, 1f).forEach { dir ->
                drawLine(subFill, Offset(cx + dir * r * 0.18f, cy - r * 0.06f), Offset(cx + dir * r * 0.52f, cy - r * 0.14f), strokeWidth = (r * 0.09f).coerceAtLeast(1.3f))
                drawLine(subFill, Offset(cx + dir * r * 0.14f, cy + r * 0.16f), Offset(cx + dir * r * 0.46f, cy + r * 0.10f), strokeWidth = (r * 0.09f).coerceAtLeast(1.3f))
            }
        }
        "lion" -> {
            // Regal sunburst lion mane
            val mane = Path().apply {
                val pts = 14
                for (i in 0 until pts) {
                    val rad = if (i % 2 == 0) r * 0.72f else r * 0.46f
                    val ang = (-90.0 + i * (360.0 / pts)) * PI / 180.0
                    val px = cx + (rad * cos(ang)).toFloat()
                    val py = cy + (rad * sin(ang)).toFloat()
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawPath(mane, subFill)
            drawCircle(fill, radius = r * 0.36f, center = Offset(cx, cy))
        }
        "eagle", "bird", "wing" -> {
            // Swept twin-winged soaring crest
            listOf(-1f, 1f).forEach { dir ->
                val wing = Path().apply {
                    moveTo(cx, cy + r * 0.06f)
                    lineTo(cx + dir * r * 0.88f, cy - r * 0.44f)
                    lineTo(cx + dir * r * 0.70f, cy - r * 0.06f)
                    lineTo(cx + dir * r * 0.52f, cy + r * 0.14f)
                    lineTo(cx + dir * r * 0.24f, cy + r * 0.32f)
                    close()
                }
                drawPath(wing, fill)
                drawPath(wing, outline, style = Stroke(width = 1f))
            }
            drawCircle(subFill, radius = r * 0.16f, center = Offset(cx, cy - r * 0.06f))
        }
        "dragon", "dino" -> {
            // Fierce horned angular dragon/dino crest
            val crest = Path().apply {
                moveTo(cx - r * 0.48f, cy - r * 0.54f)
                lineTo(cx - r * 0.18f, cy - r * 0.20f)
                lineTo(cx, cy - r * 0.58f)
                lineTo(cx + r * 0.18f, cy - r * 0.20f)
                lineTo(cx + r * 0.48f, cy - r * 0.54f)
                lineTo(cx + r * 0.46f, cy + r * 0.18f)
                lineTo(cx, cy + r * 0.56f)
                lineTo(cx - r * 0.46f, cy + r * 0.18f)
                close()
            }
            drawPath(crest, fill)
            drawPath(crest, outline, style = Stroke(width = 1.2f))
        }
        "anchor" -> {
            // Maritime steel anchor
            drawCircle(fill, radius = r * 0.16f, center = Offset(cx, cy - r * 0.40f), style = Stroke(width = (r * 0.11f).coerceAtLeast(1.4f)))
            drawLine(fill, Offset(cx, cy - r * 0.26f), Offset(cx, cy + r * 0.50f), strokeWidth = (r * 0.13f).coerceAtLeast(1.6f), cap = StrokeCap.Round)
            drawLine(fill, Offset(cx - r * 0.34f, cy - r * 0.08f), Offset(cx + r * 0.34f, cy - r * 0.08f), strokeWidth = (r * 0.11f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
            drawArc(
                color = fill,
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.50f, cy - r * 0.06f),
                size = Size(r * 1.00f, r * 0.60f),
                style = Stroke(width = (r * 0.13f).coerceAtLeast(1.6f), cap = StrokeCap.Round)
            )
        }
        "flame" -> {
            val flame = Path().apply {
                moveTo(cx, cy - r * 0.66f)
                quadraticTo(cx + r * 0.58f, cy - r * 0.06f, cx + r * 0.44f, cy + r * 0.44f)
                quadraticTo(cx, cy + r * 0.72f, cx - r * 0.44f, cy + r * 0.44f)
                quadraticTo(cx - r * 0.58f, cy - r * 0.06f, cx, cy - r * 0.66f)
                close()
            }
            drawPath(flame, fill)
            val innerFlame = Path().apply {
                moveTo(cx, cy - r * 0.26f)
                quadraticTo(cx + r * 0.26f, cy + r * 0.12f, cx, cy + r * 0.50f)
                quadraticTo(cx - r * 0.26f, cy + r * 0.12f, cx, cy - r * 0.26f)
                close()
            }
            drawPath(innerFlame, subFill)
        }
        "lightning" -> {
            val bolt = Path().apply {
                moveTo(cx + r * 0.16f, cy - r * 0.66f)
                lineTo(cx - r * 0.36f, cy + r * 0.06f)
                lineTo(cx + r * 0.04f, cy + r * 0.06f)
                lineTo(cx - r * 0.18f, cy + r * 0.68f)
                lineTo(cx + r * 0.38f, cy - r * 0.10f)
                lineTo(cx - r * 0.02f, cy - r * 0.10f)
                close()
            }
            drawPath(bolt, fill)
            drawPath(bolt, outline, style = Stroke(width = 1.1f))
        }
        "crown" -> {
            val crown = Path().apply {
                moveTo(cx - r * 0.58f, cy + r * 0.34f)
                lineTo(cx - r * 0.64f, cy - r * 0.28f)
                lineTo(cx - r * 0.24f, cy + r * 0.04f)
                lineTo(cx, cy - r * 0.52f)
                lineTo(cx + r * 0.24f, cy + r * 0.04f)
                lineTo(cx + r * 0.64f, cy - r * 0.28f)
                lineTo(cx + r * 0.58f, cy + r * 0.34f)
                close()
            }
            drawPath(crown, fill)
            drawRect(subFill, topLeft = Offset(cx - r * 0.58f, cy + r * 0.36f), size = Size(r * 1.16f, r * 0.14f))
        }
        "star" -> {
            val star = Path().apply {
                val outerR = r * 0.64f
                val innerR = r * 0.27f
                for (i in 0 until 10) {
                    val rad = if (i % 2 == 0) outerR else innerR
                    val ang = (-90.0 + i * 36.0) * PI / 180.0
                    val px = cx + (rad * cos(ang)).toFloat()
                    val py = cy + (rad * sin(ang)).toFloat()
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawPath(star, fill)
            drawPath(star, outline, style = Stroke(width = 1.1f))
        }
        "bull" -> {
            // Sweeping longhorn bull crest
            val horns = Path().apply {
                moveTo(cx - r * 0.80f, cy - r * 0.34f)
                quadraticTo(cx - r * 0.42f, cy + r * 0.02f, cx, cy - r * 0.14f)
                quadraticTo(cx + r * 0.42f, cy + r * 0.02f, cx + r * 0.80f, cy - r * 0.34f)
                quadraticTo(cx + r * 0.50f, cy + r * 0.26f, cx, cy + r * 0.48f)
                quadraticTo(cx - r * 0.50f, cy + r * 0.26f, cx - r * 0.80f, cy - r * 0.34f)
                close()
            }
            drawPath(horns, fill)
        }
        "wolf" -> {
            val wolf = Path().apply {
                moveTo(cx - r * 0.52f, cy - r * 0.56f)
                lineTo(cx - r * 0.16f, cy - r * 0.22f)
                lineTo(cx + r * 0.16f, cy - r * 0.22f)
                lineTo(cx + r * 0.52f, cy - r * 0.56f)
                lineTo(cx + r * 0.44f, cy + r * 0.06f)
                lineTo(cx, cy + r * 0.58f)
                lineTo(cx - r * 0.44f, cy + r * 0.06f)
                close()
            }
            drawPath(wolf, fill)
        }
        "wave" -> {
            drawArc(
                color = fill,
                startAngle = 190f,
                sweepAngle = 210f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.56f, cy - r * 0.36f),
                size = Size(r * 1.12f, r * 0.78f),
                style = Stroke(width = (r * 0.18f).coerceAtLeast(2.0f), cap = StrokeCap.Round)
            )
            drawArc(
                color = subFill,
                startAngle = 210f,
                sweepAngle = 175f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.32f, cy - r * 0.12f),
                size = Size(r * 0.64f, r * 0.48f),
                style = Stroke(width = (r * 0.14f).coerceAtLeast(1.6f), cap = StrokeCap.Round)
            )
        }
        "mountain" -> {
            val peaks = Path().apply {
                moveTo(cx - r * 0.72f, cy + r * 0.42f)
                lineTo(cx - r * 0.22f, cy - r * 0.38f)
                lineTo(cx + r * 0.04f, cy + r * 0.08f)
                lineTo(cx + r * 0.32f, cy - r * 0.48f)
                lineTo(cx + r * 0.74f, cy + r * 0.42f)
                close()
            }
            drawPath(peaks, fill)
        }
        "snake" -> {
            val sCurve = Path().apply {
                moveTo(cx - r * 0.38f, cy - r * 0.42f)
                cubicTo(cx + r * 0.60f, cy - r * 0.42f, cx - r * 0.60f, cy + r * 0.16f, cx + r * 0.40f, cy + r * 0.46f)
            }
            drawPath(sCurve, fill, style = Stroke(width = (r * 0.20f).coerceAtLeast(2.2f), cap = StrokeCap.Round))
        }
        "leaf" -> {
            val leaf = Path().apply {
                moveTo(cx, cy - r * 0.60f)
                quadraticTo(cx + r * 0.62f, cy - r * 0.12f, cx, cy + r * 0.56f)
                quadraticTo(cx - r * 0.62f, cy - r * 0.12f, cx, cy - r * 0.60f)
                close()
            }
            drawPath(leaf, fill)
            drawLine(subFill, Offset(cx, cy - r * 0.42f), Offset(cx, cy + r * 0.52f), strokeWidth = 1.6f)
        }
        else -> {
            // Classic stitched baseball diamond crest motif
            val dmd = Path().apply {
                moveTo(cx, cy - r * 0.56f)
                lineTo(cx + r * 0.56f, cy)
                lineTo(cx, cy + r * 0.56f)
                lineTo(cx - r * 0.56f, cy)
                close()
            }
            drawPath(dmd, fill, style = Stroke(width = (r * 0.12f).coerceAtLeast(1.4f)))
            drawCircle(subFill, radius = r * 0.22f, center = Offset(cx, cy))
        }
    }
}

private fun DrawScope.drawBeveledCrestText(
    textMeasurer: TextMeasurer,
    text: String,
    cx: Float,
    cy: Float,
    styleBase: TextStyle,
    bevelColor: Color,
    topColor: Color,
    shadowOffset: Float
) {
    val shadowMeasured = textMeasurer.measure(text, styleBase.copy(color = Color(0xE0020408)))
    val bevelMeasured = textMeasurer.measure(text, styleBase.copy(color = bevelColor))
    val mainMeasured = textMeasurer.measure(text, styleBase.copy(color = topColor))
    val tx = cx - mainMeasured.size.width / 2f
    val ty = cy - mainMeasured.size.height / 2f
    drawText(shadowMeasured, topLeft = Offset(tx + shadowOffset, ty + shadowOffset * 1.15f))
    drawText(shadowMeasured, topLeft = Offset(tx - shadowOffset * 0.35f, ty - shadowOffset * 0.2f))
    drawText(bevelMeasured, topLeft = Offset(tx + shadowOffset * 0.48f, ty + shadowOffset * 0.52f))
    drawText(mainMeasured, topLeft = Offset(tx, ty))
}

private fun DrawScope.drawCrestRibbonBanner(
    textMeasurer: TextMeasurer,
    label: String,
    style: String,
    cx: Float,
    cy: Float,
    r: Float,
    fontSize: androidx.compose.ui.unit.TextUnit,
    primary: Color,
    secondary: Color,
    metalHighlight: Color,
    metalShadow: Color
) {
    val halfW = r * 1.04f
    val halfH = r * (if (style == "power") 0.20f else 0.18f)
    val curve = if (style == "power") r * 0.03f else r * 0.08f
    val ribbonDark = blendCrestColor(primary, Color(0xFF04070E), 0.72f)
    val ribbonTop = blendCrestColor(primary, Color.White, 0.08f)

    // Folded rear swallowtail ends
    listOf(-1f, 1f).forEach { dir ->
        val tail = Path().apply {
            moveTo(cx + dir * (halfW - r * 0.06f), cy - halfH * 0.55f)
            lineTo(cx + dir * (halfW + r * 0.14f), cy - halfH * 0.35f)
            lineTo(cx + dir * (halfW + r * 0.04f), cy + halfH * 0.25f)
            lineTo(cx + dir * (halfW + r * 0.14f), cy + halfH * 0.90f)
            lineTo(cx + dir * (halfW - r * 0.12f), cy + halfH * 0.85f)
            close()
        }
        drawPath(tail, color = metalShadow)
        drawPath(tail, color = Color(0xBB03060C), style = Stroke(width = 0.8f))
    }

    // Main curved/angular ribbon body
    val body = Path().apply {
        moveTo(cx - halfW, cy - halfH)
        quadraticTo(cx, cy - halfH + curve, cx + halfW, cy - halfH)
        lineTo(cx + halfW * 0.96f, cy + halfH)
        quadraticTo(cx, cy + halfH + curve, cx - halfW * 0.96f, cy + halfH)
        close()
    }
    drawPath(body, color = Color(0xBB020408), style = Stroke(width = 2.4f))
    drawPath(
        path = body,
        brush = Brush.verticalGradient(listOf(ribbonTop, ribbonDark))
    )
    drawPath(
        path = body,
        brush = Brush.horizontalGradient(listOf(metalShadow, metalHighlight, secondary, metalHighlight, metalShadow)),
        style = Stroke(width = (r * 0.045f).coerceAtLeast(0.9f), join = StrokeJoin.Round)
    )

    // Crisp uppercase team name lettering on ribbon
    val measured = textMeasurer.measure(
        text = label,
        style = TextStyle(
            color = Color.White,
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            fontFamily = SportsSerifFontFamily,
            letterSpacing = 0.3.sp
        )
    )
    val shadow = textMeasurer.measure(
        text = label,
        style = TextStyle(
            color = Color(0xDD020408),
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            fontFamily = SportsSerifFontFamily,
            letterSpacing = 0.3.sp
        )
    )
    val lx = cx - measured.size.width / 2f
    val ly = cy - measured.size.height / 2f + curve * 0.45f
    drawText(shadow, topLeft = Offset(lx + 0.8f, ly + 0.9f))
    drawText(measured, topLeft = Offset(lx, ly))
}

private fun blendCrestColor(a: Color, b: Color, t: Float): Color {
    val ratio = t.coerceIn(0f, 1f)
    return Color(
        red = a.red + (b.red - a.red) * ratio,
        green = a.green + (b.green - a.green) * ratio,
        blue = a.blue + (b.blue - a.blue) * ratio,
        alpha = a.alpha + (b.alpha - a.alpha) * ratio
    )
}
