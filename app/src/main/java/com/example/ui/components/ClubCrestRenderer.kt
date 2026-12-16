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
import com.example.ui.theme.SportsSerifFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Target UI application context for the pro sports crest:
 * - AUTO: adapts detail level cleanly based on rendered size
 * - MAIN_EMBLEM: full centerpiece shield with flanking bats/wings/laurels, motif, watermark & ribbon banner
 * - CAP_PATCH: raised puffy embroidery & double-satin stitch patch without wide flanks
 * - CARD_MARK: high-contrast compact crest mark for player cards, standings rows & lists
 * - SCOREBOARD: high-legibility broadcast/jumbotron badge with stadium LED rim glow
 */
enum class CrestVariant {
    AUTO,
    MAIN_EMBLEM,
    CAP_PATCH,
    CARD_MARK,
    SCOREBOARD
}

private fun nationalCrestDrawableRes(motif: String): Int? = when (motif) {
    "flag_kr" -> R.drawable.img_crest_kor_1797450672555
    "flag_jp" -> R.drawable.img_crest_jpn_1797450672219
    "flag_us" -> R.drawable.img_crest_usa_1797450674865
    "flag_tw" -> R.drawable.img_crest_tpe_1797450673669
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
            painter = painterResource(id = R.drawable.img_crest_pro_league_1797450672588),
            contentDescription = "리그 챔피언십 엠블럼",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * Pro sports 3D beveled & embroidered crest renderer supporting:
 * - Generated 3D metallic drawables for National Teams (KOR/JPN/USA/TPE)
 * - Style-specific silhouettes: power (heavy octagonal bevel), speed (streamlined tilted wings), defense (symmetrical heraldic shield & laurels)
 * - Multi-layered die-cast metallic bevels, recessed dark channel, twill & double-satin embroidery stitching, background team initial watermark, faceted 3D motifs, bold sports serif monogram, and folded ribbon banner
 * - Variant adaptation for Main Emblem, Cap Patch, Card Mark, and Scoreboard Broadcast contexts
 */
@Composable
fun ProClubCrestBadge(
    teamName: String,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier,
    showBanner: Boolean = size >= 30.dp,
    variant: CrestVariant = CrestVariant.AUTO,
    role: String = ""
) {
    val brand = remember(teamName) { GameCatalog.getTeamBrand(teamName) }
    val natRes = remember(brand.motif) { nationalCrestDrawableRes(brand.motif) }

    if (natRes != null) {
        val rimWidth = (size * 0.055f).coerceIn(1.0.dp, 2.6.dp)
        val clipShape = when {
            variant == CrestVariant.CAP_PATCH -> CircleShape
            size >= 24.dp -> RoundedCornerShape(size * 0.22f)
            else -> CircleShape
        }
        Box(
            modifier = modifier
                .size(size)
                .shadow(elevation = (size * 0.12f).coerceAtMost(6.dp), shape = clipShape, clip = false)
                .clip(clipShape)
                .background(Color(0xFF050810))
                .border(
                    width = rimWidth,
                    brush = Brush.linearGradient(
                        listOf(
                            Color(0xFFFEF9C3),
                            Color(brand.secondaryHex),
                            Color(0xFF0F172A),
                            Color(brand.accentHex),
                            Color(0xFFF8FAFC)
                        )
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
            // Subtle PBR floodlight specular sheen across metallic crest surface
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.linearGradient(
                        0.0f to Color.White.copy(alpha = 0.20f),
                        0.38f to Color.Transparent,
                        1.0f to Color(0x2802050A)
                    )
                )
            }
        }
        return
    }

    val textMeasurer = rememberTextMeasurer()
    val code = brand.code.ifBlank { teamName.take(2).uppercase().ifBlank { "PRO" } }
    val watermarkInitial = remember(code) { code.take(1) }
    val bannerLabel = remember(brand, teamName) {
        brand.bannerText.ifBlank { teamName.takeLast(min(8, teamName.length)).uppercase() }
    }
    val codeFontSize = remember(size, code, variant) {
        val ratio = when {
            code.length >= 4 -> 0.185f
            code.length == 3 -> 0.225f
            code.length == 2 -> 0.285f
            else -> 0.35f
        } * when (variant) {
            CrestVariant.SCOREBOARD, CrestVariant.CARD_MARK -> 1.08f
            CrestVariant.CAP_PATCH -> 1.04f
            else -> 1.0f
        }
        (size.value * ratio).coerceIn(5.4f, 24f).sp
    }
    val watermarkFontSize = remember(size) {
        (size.value * 0.50f).coerceIn(11f, 38f).sp
    }
    val bannerFontSize = remember(size, bannerLabel) {
        val ratio = when {
            bannerLabel.length >= 9 -> 0.086f
            bannerLabel.length >= 7 -> 0.098f
            else -> 0.110f
        }
        (size.value * ratio).coerceIn(4.8f, 11.8f).sp
    }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w * 0.5f

        val isCompact = w < 44f
        val isLarge = w >= 84f
        val resolvedVariant = if (variant == CrestVariant.AUTO) {
            when {
                w >= 110f -> CrestVariant.MAIN_EMBLEM
                w <= 36f -> CrestVariant.CARD_MARK
                else -> CrestVariant.MAIN_EMBLEM
            }
        } else variant

        val hasBanner = when (resolvedVariant) {
            CrestVariant.MAIN_EMBLEM -> showBanner && w >= 54f
            CrestVariant.CARD_MARK -> showBanner && w >= 92f
            CrestVariant.CAP_PATCH, CrestVariant.SCOREBOARD -> false
            CrestVariant.AUTO -> showBanner && w >= 56f
        }
        val showFlanks = when (resolvedVariant) {
            CrestVariant.MAIN_EMBLEM -> !isCompact
            CrestVariant.CAP_PATCH, CrestVariant.SCOREBOARD -> false
            CrestVariant.CARD_MARK -> w >= 72f
            CrestVariant.AUTO -> !isCompact
        }

        val cy = if (hasBanner) h * 0.44f else h * 0.50f
        val r = min(w, h) * (if (hasBanner) 0.435f else 0.475f)

        val primary = Color(brand.accentHex)
        val secondary = Color(brand.secondaryHex)
        val primaryLight = blendCrestColor(primary, Color.White, 0.36f)
        val primaryMidLight = blendCrestColor(primary, Color.White, 0.14f)
        val primaryDark = blendCrestColor(primary, Color(0xFF02040A), 0.74f)
        val metalHighlight = blendCrestColor(secondary, Color.White, 0.62f)
        val metalShadow = blendCrestColor(secondary, Color(0xFF070B14), 0.66f)

        // 0. Console-grade PBR Dark Carbon Medallion Backdrop & Stadium Floodlight Dual Rim Glow
        if (resolvedVariant == CrestVariant.MAIN_EMBLEM || resolvedVariant == CrestVariant.SCOREBOARD || isLarge) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xCC070B14),
                        primary.copy(alpha = if (resolvedVariant == CrestVariant.SCOREBOARD) 0.36f else 0.22f),
                        secondary.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = r * 1.34f
                ),
                radius = r * 1.34f,
                center = Offset(cx, cy)
            )
            // Stadium dual opposing floodlight rim arcs (cool sky rim top-left, warm gold bounce bottom-right)
            if (isLarge) {
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(Color.Transparent, Color(0x55E0F2FE), Color.Transparent)
                    ),
                    startAngle = 195f,
                    sweepAngle = 115f,
                    useCenter = false,
                    topLeft = Offset(cx - r * 1.06f, cy - r * 1.06f),
                    size = Size(r * 2.12f, r * 2.12f),
                    style = Stroke(width = (r * 0.045f).coerceAtLeast(1.2f), cap = StrokeCap.Round)
                )
            }
        }

        // 1. Style & Role-driven Crest Flanks (Crossed Bats / Speed Chrome Wings / Symmetrical Laurels)
        if (showFlanks) {
            drawStyleFlanks(brand.style, cx, cy, r, metalHighlight, secondary, metalShadow, isLarge, role)
        }

        // 2. Style-driven Shield Silhouette Builder
        fun crestPath(scale: Float, yOff: Float = 0f, xOff: Float = 0f): Path =
            buildStyleCrestPath(brand.style, cx + xOff, cy + yOff, r * scale)

        // Deep 3D cast drop-shadow for thick plaque/patch volume
        drawPath(
            path = crestPath(0.98f, yOff = r * (if (isCompact) 0.07f else 0.125f), xOff = r * 0.028f),
            color = Color(0xE0020408)
        )

        // Extruded 3D dark steel plaque side wall (creates physical metallic depth below main face)
        if (!isCompact || resolvedVariant == CrestVariant.CAP_PATCH) {
            drawPath(
                path = crestPath(0.985f, yOff = r * 0.052f),
                brush = Brush.linearGradient(
                    listOf(Color(0xFF334155), Color(0xFF090D16), Color(0xFF1E293B))
                )
            )
        }

        // High-contrast crisp dark silhouette keyline (prevents edge blur on tiny sizes or busy backgrounds)
        drawPath(path = crestPath(1.00f), color = Color(0xFF020409))

        // Outer heavy die-cast PBR chrome/gold metallic bevel frame
        val outerMetal = crestPath(0.945f)
        drawPath(
            path = outerMetal,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White,
                    metalHighlight,
                    secondary,
                    Color(0xFF1E293B),
                    metalHighlight,
                    metalShadow
                ),
                start = Offset(cx - r * 0.94f, cy - r * 0.94f),
                end = Offset(cx + r * 0.94f, cy + r * 0.94f)
            )
        )

        // Directional floodlight specular bevel rim, chamfer shadow, and subtle battle scuffs
        val topBevel = crestPath(0.935f, yOff = -r * 0.014f, xOff = -r * 0.010f)
        clipPath(outerMetal) {
            drawPath(
                path = topBevel,
                color = Color.White.copy(alpha = if (isCompact) 0.68f else 0.85f),
                style = Stroke(width = (r * 0.055f).coerceAtLeast(0.9f), join = StrokeJoin.Round)
            )
            // Bottom-right secondary stadium bounce rim light
            drawPath(
                path = crestPath(0.935f, yOff = r * 0.018f, xOff = r * 0.014f),
                color = Color.Black.copy(alpha = 0.48f),
                style = Stroke(width = (r * 0.050f).coerceAtLeast(0.85f), join = StrokeJoin.Round)
            )
            // Subtle battle-worn metallic scuffs along outer bevel frame
            if (!isCompact) {
                drawLine(
                    color = Color.White.copy(alpha = 0.28f),
                    start = Offset(cx - r * 0.68f, cy - r * 0.46f),
                    end = Offset(cx - r * 0.48f, cy - r * 0.62f),
                    strokeWidth = (r * 0.024f).coerceAtLeast(0.75f),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color.Black.copy(alpha = 0.34f),
                    start = Offset(cx + r * 0.50f, cy + r * 0.22f),
                    end = Offset(cx + r * 0.72f, cy + r * 0.08f),
                    strokeWidth = (r * 0.024f).coerceAtLeast(0.75f),
                    cap = StrokeCap.Round
                )
            }
        }

        // Recessed dark bevel groove channel separating metallic frame from core
        drawPath(
            path = crestPath(0.845f),
            color = Color(0xFF03060C)
        )

        // Inner sculpted PBR leather / carbon-twill enamel field
        val innerField = crestPath(0.795f)
        drawPath(
            path = innerField,
            brush = Brush.radialGradient(
                colors = listOf(primaryLight, primaryMidLight, primary, primaryDark),
                center = Offset(cx - r * 0.22f, cy - r * 0.30f),
                radius = r * 1.18f
            )
        )

        // Clipped inner textures (carbon-fiber & leather grain), style energy accents, stitched baseball seams, motif, and gloss
        clipPath(innerField) {
            // Micro woven carbon-fiber / embroidered twill crosshatch grain
            if (!isCompact || resolvedVariant == CrestVariant.CAP_PATCH) {
                val step = (r * 0.145f).coerceAtLeast(3.1f)
                var gx = cx - r * 1.6f
                while (gx < cx + r * 1.6f) {
                    drawLine(
                        color = Color.White.copy(alpha = if (resolvedVariant == CrestVariant.CAP_PATCH) 0.08f else 0.052f),
                        start = Offset(gx, cy - r * 1.1f),
                        end = Offset(gx + r * 0.78f, cy + r * 1.1f),
                        strokeWidth = 1f
                    )
                    drawLine(
                        color = Color.Black.copy(alpha = 0.075f),
                        start = Offset(gx + step * 0.45f, cy - r * 1.1f),
                        end = Offset(gx + step * 0.45f + r * 0.78f, cy + r * 1.1f),
                        strokeWidth = 1f
                    )
                    // Opposing cross-weave fiber for authentic carbon/embroidery depth on medium/large shields
                    if (isLarge || resolvedVariant == CrestVariant.CAP_PATCH) {
                        drawLine(
                            color = Color.Black.copy(alpha = 0.045f),
                            start = Offset(gx + r * 0.78f, cy - r * 1.1f),
                            end = Offset(gx, cy + r * 1.1f),
                            strokeWidth = 0.9f
                        )
                    }
                    gx += step
                }
            }

            // Style-specific inner bevel facet geometry & kinetic energy accents
            when (brand.style) {
                "power" -> {
                    val wedge = Path().apply {
                        moveTo(cx, cy - r * 0.90f)
                        lineTo(cx + r * 0.84f, cy - r * 0.46f)
                        lineTo(cx + r * 0.20f, cy + r * 0.94f)
                        lineTo(cx, cy + r * 0.94f)
                        close()
                    }
                    drawPath(wedge, color = Color.Black.copy(alpha = 0.26f))
                    drawLine(
                        brush = Brush.linearGradient(listOf(secondary.copy(alpha = 0.36f), Color(0x44FF5722))),
                        start = Offset(cx - r * 0.84f, cy + r * 0.40f),
                        end = Offset(cx + r * 0.84f, cy - r * 0.44f),
                        strokeWidth = (r * 0.14f).coerceAtLeast(2f)
                    )
                }
                "speed" -> {
                    listOf(-0.24f, 0.06f).forEachIndexed { idx, offsetY ->
                        val slash = Path().apply {
                            moveTo(cx - r * 0.94f, cy + r * (0.50f + offsetY))
                            lineTo(cx + r * 0.94f, cy + r * (-0.38f + offsetY))
                            lineTo(cx + r * 0.94f, cy + r * (-0.18f + offsetY))
                            lineTo(cx - r * 0.94f, cy + r * (0.68f + offsetY))
                            close()
                        }
                        drawPath(
                            slash,
                            color = (if (idx == 0) metalHighlight else secondary).copy(alpha = if (idx == 0) 0.26f else 0.18f)
                        )
                    }
                }
                else -> {
                    drawRect(
                        color = Color.Black.copy(alpha = 0.20f),
                        topLeft = Offset(cx, cy - r),
                        size = Size(r, r * 2f)
                    )
                    drawLine(
                        color = metalHighlight.copy(alpha = 0.22f),
                        start = Offset(cx, cy - r * 0.9f),
                        end = Offset(cx, cy + r * 0.9f),
                        strokeWidth = (r * 0.065f).coerceAtLeast(1f)
                    )
                }
            }

            // Subtle stitched baseball red-lace seam curves along flank edges (ties crest to baseball identity)
            if (!isCompact || resolvedVariant == CrestVariant.CAP_PATCH) {
                val seamDash = floatArrayOf((r * 0.085f).coerceAtLeast(1.8f), (r * 0.055f).coerceAtLeast(1.2f))
                drawArc(
                    color = Color(0x55EF4444),
                    startAngle = -52f,
                    sweepAngle = 104f,
                    useCenter = false,
                    topLeft = Offset(cx - r * 1.10f, cy - r * 0.42f),
                    size = Size(r * 0.68f, r * 0.84f),
                    style = Stroke(width = (r * 0.032f).coerceAtLeast(0.85f), pathEffect = PathEffect.dashPathEffect(seamDash, 0f))
                )
                drawArc(
                    color = Color(0x55EF4444),
                    startAngle = 128f,
                    sweepAngle = 104f,
                    useCenter = false,
                    topLeft = Offset(cx + r * 0.42f, cy - r * 0.42f),
                    size = Size(r * 0.68f, r * 0.84f),
                    style = Stroke(width = (r * 0.032f).coerceAtLeast(0.85f), pathEffect = PathEffect.dashPathEffect(seamDash, 0f))
                )
            }

            // Subtle Background Team Initial Watermark
            if (!isCompact || resolvedVariant == CrestVariant.CAP_PATCH) {
                val wmMeasured = textMeasurer.measure(
                    text = watermarkInitial,
                    style = TextStyle(
                        color = metalHighlight.copy(alpha = 0.14f),
                        fontSize = watermarkFontSize,
                        fontWeight = FontWeight.Black,
                        fontFamily = SportsSerifFontFamily
                    )
                )
                drawText(
                    textLayoutResult = wmMeasured,
                    topLeft = Offset(cx - wmMeasured.size.width / 2f, cy - wmMeasured.size.height / 2f - r * 0.02f)
                )
            }

            // Custom Multi-Layered Faceted 3D Team Identity Motif
            drawTeamMotif(
                motif = brand.motif,
                cx = cx,
                cy = cy - r * (if (isCompact) 0.05f else 0.17f),
                r = r * (if (isCompact) 0.54f else 0.52f),
                accent = metalHighlight,
                secondary = secondary,
                alphaScale = when {
                    resolvedVariant == CrestVariant.SCOREBOARD && isCompact -> 0.48f
                    isCompact -> 0.44f
                    else -> 0.72f
                }
            )

            // Upper-left metallic crystal floodlight gloss sweep + subtle battle scuff
            val gloss = Path().apply {
                moveTo(cx - r * 0.92f, cy - r * 0.92f)
                lineTo(cx + r * 0.80f, cy - r * 0.92f)
                lineTo(cx + r * 0.08f, cy + r * 0.04f)
                lineTo(cx - r * 0.92f, cy + r * 0.22f)
                close()
            }
            drawPath(
                gloss,
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.24f), Color.Transparent)
                )
            )
            if (isLarge) {
                drawLine(
                    color = Color.White.copy(alpha = 0.16f),
                    start = Offset(cx - r * 0.46f, cy + r * 0.34f),
                    end = Offset(cx - r * 0.26f, cy + r * 0.20f),
                    strokeWidth = 1.2f,
                    cap = StrokeCap.Round
                )
            }
        }

        // 3. Double-layered Satin Embroidery Stitch Inner Frame
        val stitchScale = if (resolvedVariant == CrestVariant.CAP_PATCH) 0.72f else 0.71f
        val stitchW = if (resolvedVariant == CrestVariant.CAP_PATCH) {
            (r * 0.056f).coerceAtLeast(1.05f)
        } else {
            (r * 0.044f).coerceAtLeast(0.80f)
        }
        val stitchDash = floatArrayOf((r * 0.15f).coerceAtLeast(2.0f), (r * 0.085f).coerceAtLeast(1.2f))
        drawPath(
            path = crestPath(stitchScale, yOff = stitchW * 0.45f),
            color = Color(0xD9020408),
            style = Stroke(width = stitchW * 1.18f, pathEffect = PathEffect.dashPathEffect(stitchDash, 0f))
        )
        drawPath(
            path = crestPath(stitchScale),
            color = metalHighlight.copy(alpha = if (resolvedVariant == CrestVariant.CAP_PATCH) 0.95f else 0.86f),
            style = Stroke(width = stitchW, pathEffect = PathEffect.dashPathEffect(stitchDash, 0f))
        )

        // 4. Role-Aware Apex Emblem (Stitched Baseball for Pitcher / Crossed Diamond Star for Batter) & Rivets
        if (!isCompact) {
            if (role == "pitcher") {
                val apexC = Offset(cx, cy - r * 0.59f)
                val apexR = (r * 0.132f).coerceAtLeast(2.4f)
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White, Color(0xFFE2E8F0), Color(0xFF94A3B8))),
                    radius = apexR,
                    center = apexC
                )
                drawCircle(color = Color(0xFF03060C), radius = apexR, center = apexC, style = Stroke(width = 0.85f))
                drawArc(
                    color = Color(0xFFDC2626),
                    startAngle = -55f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(apexC.x - apexR * 0.72f, apexC.y - apexR * 0.55f),
                    size = Size(apexR * 0.70f, apexR * 1.10f),
                    style = Stroke(width = (apexR * 0.22f).coerceAtLeast(0.8f))
                )
                drawArc(
                    color = Color(0xFFDC2626),
                    startAngle = 125f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(apexC.x, apexC.y - apexR * 0.55f),
                    size = Size(apexR * 0.70f, apexR * 1.10f),
                    style = Stroke(width = (apexR * 0.22f).coerceAtLeast(0.8f))
                )
            } else {
                drawStarMotif(
                    scope = this,
                    cx = cx,
                    cy = cy - r * 0.59f,
                    outerR = (r * 0.138f).coerceAtLeast(2.3f),
                    colorTop = metalHighlight,
                    colorBot = metalShadow
                )
            }
            if (isLarge && brand.style != "speed") {
                drawStarMotif(this, cx - r * 0.31f, cy - r * 0.53f, r * 0.080f, metalHighlight, metalShadow)
                drawStarMotif(this, cx + r * 0.31f, cy - r * 0.53f, r * 0.080f, metalHighlight, metalShadow)
            }
            // Sculpted chrome corner rivets
            listOf(-0.62f, 0.62f).forEach { sx ->
                drawCircle(color = Color(0xFF03050A), radius = (r * 0.058f).coerceAtLeast(1.1f), center = Offset(cx + r * sx, cy - r * 0.44f))
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White, metalHighlight, metalShadow)),
                    radius = (r * 0.038f).coerceAtLeast(0.8f),
                    center = Offset(cx + r * sx, cy - r * 0.44f)
                )
            }
        }

        // 5. Bold 3D Raised/Beveled Sports Serif Monogram with 4-way Contrast Keyline
        drawBeveledCrestText(
            textMeasurer = textMeasurer,
            text = code,
            cx = cx,
            cy = cy + r * (if (isCompact) 0.02f else 0.085f),
            styleBase = TextStyle(
                fontSize = codeFontSize,
                fontWeight = FontWeight.Black,
                fontFamily = SportsSerifFontFamily,
                letterSpacing = if (code.length >= 3) (-0.5).sp else 0.2.sp
            ),
            bevelColor = secondary,
            topColor = Color.White,
            shadowOffset = (r * 0.072f).coerceIn(0.9f, 2.9f)
        )

        // 6. Folded 3D Team-Name Ribbon Banner
        if (hasBanner) {
            drawCrestRibbonBanner(
                textMeasurer = textMeasurer,
                label = bannerLabel,
                style = brand.style,
                cx = cx,
                cy = cy + r * 0.69f,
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
            // Heavy octagonal angular battle crest with flared power shoulders
            moveTo(cx, cy - sr * 0.96f)
            lineTo(cx + sr * 0.56f, cy - sr * 0.80f)
            lineTo(cx + sr * 0.94f, cy - sr * 0.52f)
            lineTo(cx + sr * 0.85f, cy + sr * 0.22f)
            lineTo(cx + sr * 0.56f, cy + sr * 0.64f)
            lineTo(cx, cy + sr * 0.98f)
            lineTo(cx - sr * 0.56f, cy + sr * 0.64f)
            lineTo(cx - sr * 0.85f, cy + sr * 0.22f)
            lineTo(cx - sr * 0.94f, cy - sr * 0.52f)
            lineTo(cx - sr * 0.56f, cy - sr * 0.80f)
            close()
        }
        "speed" -> {
            // Sleek streamlined dynamic tilted chevron shield
            val lean = sr * 0.09f
            moveTo(cx + lean, cy - sr * 0.96f)
            lineTo(cx + sr * 0.93f + lean * 0.6f, cy - sr * 0.56f)
            lineTo(cx + sr * 0.72f - lean * 0.1f, cy + sr * 0.26f)
            quadraticTo(cx + sr * 0.34f - lean * 0.4f, cy + sr * 0.74f, cx - lean, cy + sr * 0.98f)
            quadraticTo(cx - sr * 0.42f - lean * 0.4f, cy + sr * 0.74f, cx - sr * 0.76f - lean * 0.1f, cy + sr * 0.26f)
            lineTo(cx - sr * 0.88f + lean * 0.6f, cy - sr * 0.56f)
            close()
        }
        else -> {
            // Monumental symmetrical heraldic shield
            moveTo(cx, cy - sr * 0.95f)
            quadraticTo(cx + sr * 0.42f, cy - sr * 0.88f, cx + sr * 0.89f, cy - sr * 0.63f)
            lineTo(cx + sr * 0.80f, cy + sr * 0.18f)
            quadraticTo(cx + sr * 0.52f, cy + sr * 0.78f, cx, cy + sr * 0.98f)
            quadraticTo(cx - sr * 0.52f, cy + sr * 0.78f, cx - sr * 0.80f, cy + sr * 0.18f)
            lineTo(cx - sr * 0.89f, cy - sr * 0.63f)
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
    isLarge: Boolean,
    role: String = ""
) {
    when {
        style == "speed" -> {
            // Sweeping dual aerodynamic chrome velocity wings
            listOf(-1f, 1f).forEach { dir ->
                for (i in 0..2) {
                    val yBase = cy - r * (0.28f - i * 0.20f)
                    val span = r * (1.20f - i * 0.12f)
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
                    drawPath(wing, color = Color(0xCC03060C), style = Stroke(width = 0.85f))
                }
            }
        }
        style == "power" || role == "batter" -> {
            // Heavy crossed 3D power baseball bats behind crest + fiery impact sparks for power clubs
            if (style == "power") {
                listOf(-1f, 1f).forEach { dir ->
                    val spark = Path().apply {
                        moveTo(cx + dir * r * 0.72f, cy - r * 0.44f)
                        lineTo(cx + dir * r * 1.14f, cy - r * 0.62f)
                        lineTo(cx + dir * r * 0.94f, cy - r * 0.22f)
                        lineTo(cx + dir * r * 1.10f, cy + r * 0.02f)
                        lineTo(cx + dir * r * 0.72f, cy + r * 0.08f)
                        close()
                    }
                    drawPath(spark, brush = Brush.horizontalGradient(listOf(secondary, Color(0xFFF97316), Color.Transparent)))
                }
            }
            listOf(-42f, 42f).forEach { ang ->
                withTransform({ rotate(degrees = ang, pivot = Offset(cx, cy)) }) {
                    val bat = Path().apply {
                        moveTo(cx - r * 0.055f, cy + r * 1.04f)
                        lineTo(cx - r * 0.040f, cy - r * 0.10f)
                        lineTo(cx - r * 0.118f, cy - r * 0.98f)
                        quadraticTo(cx, cy - r * 1.10f, cx + r * 0.118f, cy - r * 0.98f)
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
            // Symmetrical crossed heraldic guard bats + flanking metallic laurel sprigs
            listOf(-36f, 36f).forEach { ang ->
                withTransform({ rotate(degrees = ang, pivot = Offset(cx, cy)) }) {
                    drawLine(
                        brush = Brush.verticalGradient(listOf(metalHighlight, Color(0xFFD97706), Color(0xFF78350F))),
                        start = Offset(cx, cy - r * 0.96f),
                        end = Offset(cx, cy + r * 0.96f),
                        strokeWidth = (r * 0.12f).coerceAtLeast(1.5f),
                        cap = StrokeCap.Round
                    )
                }
            }
            listOf(-1f, 1f).forEach { dir ->
                for (i in 0..2) {
                    val ly = cy + r * (0.28f - i * 0.24f)
                    val lx = cx + dir * r * (0.86f + i * 0.06f)
                    val leaf = Path().apply {
                        moveTo(lx, ly)
                        quadraticTo(lx + dir * r * 0.22f, ly - r * 0.14f, lx + dir * r * 0.18f, ly - r * 0.26f)
                        quadraticTo(lx - dir * r * 0.04f, ly - r * 0.14f, lx, ly)
                        close()
                    }
                    drawPath(
                        leaf,
                        brush = Brush.verticalGradient(listOf(metalHighlight, secondary, metalShadow))
                    )
                    drawPath(leaf, color = Color(0xBB03060C), style = Stroke(width = 0.7f))
                }
            }
        }
    }
}

/**
 * Multi-layered faceted 3D motif renderer (dark cast layer + illuminated facet + metallic accent rim)
 * covering all pro/college/high-school/national motifs cleanly at all scales.
 */
internal fun DrawScope.drawTeamMotif(
    motif: String,
    cx: Float,
    cy: Float,
    r: Float,
    accent: Color,
    secondary: Color,
    alphaScale: Float
) {
    val fill = accent.copy(alpha = (alphaScale * 0.88f).coerceAtMost(1f))
    val subFill = secondary.copy(alpha = (alphaScale * 0.78f).coerceAtMost(1f))
    val shade = Color(0xFF04070E).copy(alpha = (alphaScale * 0.72f).coerceAtMost(0.85f))
    val rimStroke = Color.White.copy(alpha = (alphaScale * 0.48f).coerceAtMost(0.65f))
    val strokeBase = (r * 0.055f).coerceAtLeast(0.85f)

    fun drawFaceted(path: Path, isSub: Boolean = false) {
        withTransform({ translate(left = r * 0.035f, top = r * 0.045f) }) {
            drawPath(path, shade)
        }
        drawPath(
            path,
            brush = Brush.verticalGradient(
                if (isSub) listOf(subFill, shade) else listOf(Color.White.copy(alpha = alphaScale * 0.86f), fill, subFill)
            )
        )
        drawPath(path, rimStroke, style = Stroke(width = strokeBase, join = StrokeJoin.Round))
    }

    when (motif) {
        "bear" -> {
            drawCircle(shade, radius = r * 0.25f, center = Offset(cx - r * 0.43f, cy - r * 0.34f))
            drawCircle(shade, radius = r * 0.25f, center = Offset(cx + r * 0.45f, cy - r * 0.34f))
            drawCircle(fill, radius = r * 0.23f, center = Offset(cx - r * 0.44f, cy - r * 0.36f))
            drawCircle(fill, radius = r * 0.23f, center = Offset(cx + r * 0.44f, cy - r * 0.36f))
            val head = Path().apply {
                moveTo(cx, cy - r * 0.52f)
                lineTo(cx + r * 0.58f, cy - r * 0.16f)
                lineTo(cx + r * 0.46f, cy + r * 0.36f)
                lineTo(cx, cy + r * 0.58f)
                lineTo(cx - r * 0.46f, cy + r * 0.36f)
                lineTo(cx - r * 0.58f, cy - r * 0.16f)
                close()
            }
            drawFaceted(head)
            drawPath(
                Path().apply {
                    moveTo(cx - r * 0.28f, cy - r * 0.08f)
                    lineTo(cx, cy + r * 0.07f)
                    lineTo(cx + r * 0.28f, cy - r * 0.08f)
                },
                subFill,
                style = Stroke(width = (r * 0.11f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
            )
        }
        "tiger" -> {
            val head = Path().apply {
                moveTo(cx - r * 0.56f, cy - r * 0.50f)
                lineTo(cx - r * 0.22f, cy - r * 0.26f)
                lineTo(cx + r * 0.22f, cy - r * 0.26f)
                lineTo(cx + r * 0.56f, cy - r * 0.50f)
                lineTo(cx + r * 0.64f, cy + r * 0.10f)
                lineTo(cx, cy + r * 0.58f)
                lineTo(cx - r * 0.64f, cy + r * 0.10f)
                close()
            }
            drawFaceted(head)
            listOf(-1f, 1f).forEach { dir ->
                drawLine(shade, Offset(cx + dir * r * 0.18f, cy - r * 0.06f), Offset(cx + dir * r * 0.54f, cy - r * 0.14f), strokeWidth = (r * 0.10f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
                drawLine(shade, Offset(cx + dir * r * 0.14f, cy + r * 0.16f), Offset(cx + dir * r * 0.48f, cy + r * 0.10f), strokeWidth = (r * 0.10f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
            }
        }
        "lion" -> {
            val mane = Path().apply {
                val pts = 14
                for (i in 0 until pts) {
                    val rad = if (i % 2 == 0) r * 0.74f else r * 0.46f
                    val ang = (-90.0 + i * (360.0 / pts)) * PI / 180.0
                    val px = cx + (rad * cos(ang)).toFloat()
                    val py = cy + (rad * sin(ang)).toFloat()
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawFaceted(mane, isSub = true)
            drawCircle(fill, radius = r * 0.35f, center = Offset(cx, cy))
            drawCircle(rimStroke, radius = r * 0.35f, center = Offset(cx, cy), style = Stroke(width = strokeBase))
        }
        "eagle", "bird", "wing" -> {
            listOf(-1f, 1f).forEach { dir ->
                val wing = Path().apply {
                    moveTo(cx, cy + r * 0.06f)
                    lineTo(cx + dir * r * 0.90f, cy - r * 0.46f)
                    lineTo(cx + dir * r * 0.72f, cy - r * 0.06f)
                    lineTo(cx + dir * r * 0.54f, cy + r * 0.14f)
                    lineTo(cx + dir * r * 0.24f, cy + r * 0.34f)
                    close()
                }
                drawFaceted(wing)
            }
            drawCircle(subFill, radius = r * 0.16f, center = Offset(cx, cy - r * 0.06f))
        }
        "dragon", "dino" -> {
            val crest = Path().apply {
                moveTo(cx - r * 0.50f, cy - r * 0.56f)
                lineTo(cx - r * 0.18f, cy - r * 0.20f)
                lineTo(cx, cy - r * 0.60f)
                lineTo(cx + r * 0.18f, cy - r * 0.20f)
                lineTo(cx + r * 0.50f, cy - r * 0.56f)
                lineTo(cx + r * 0.48f, cy + r * 0.18f)
                lineTo(cx, cy + r * 0.58f)
                lineTo(cx - r * 0.48f, cy + r * 0.18f)
                close()
            }
            drawFaceted(crest)
        }
        "wizard" -> {
            // Mystic pointed wizard hat + soaring crescent/spark crest
            val hat = Path().apply {
                moveTo(cx + r * 0.10f, cy - r * 0.64f)
                quadraticTo(cx + r * 0.32f, cy - r * 0.24f, cx + r * 0.42f, cy + r * 0.24f)
                lineTo(cx + r * 0.74f, cy + r * 0.38f)
                quadraticTo(cx, cy + r * 0.50f, cx - r * 0.74f, cy + r * 0.38f)
                lineTo(cx - r * 0.40f, cy + r * 0.22f)
                quadraticTo(cx - r * 0.24f, cy - r * 0.26f, cx + r * 0.10f, cy - r * 0.64f)
                close()
            }
            drawFaceted(hat)
            drawLine(subFill, Offset(cx - r * 0.36f, cy + r * 0.16f), Offset(cx + r * 0.36f, cy + r * 0.16f), strokeWidth = (r * 0.10f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
            drawStarMotif(this, cx - r * 0.04f, cy - r * 0.14f, r * 0.18f, accent, secondary)
        }
        "hero" -> {
            // Crested knight/spartan helmet with sculpted V-visor
            val helm = Path().apply {
                moveTo(cx, cy - r * 0.64f)
                lineTo(cx + r * 0.46f, cy - r * 0.40f)
                lineTo(cx + r * 0.52f, cy + r * 0.18f)
                lineTo(cx + r * 0.18f, cy + r * 0.56f)
                lineTo(cx - r * 0.18f, cy + r * 0.56f)
                lineTo(cx - r * 0.52f, cy + r * 0.18f)
                lineTo(cx - r * 0.46f, cy - r * 0.40f)
                close()
            }
            drawFaceted(helm)
            val visor = Path().apply {
                moveTo(cx - r * 0.36f, cy - r * 0.12f)
                lineTo(cx, cy - r * 0.02f)
                lineTo(cx + r * 0.36f, cy - r * 0.12f)
                lineTo(cx + r * 0.28f, cy + r * 0.06f)
                lineTo(cx + r * 0.08f, cy + r * 0.42f)
                lineTo(cx - r * 0.08f, cy + r * 0.42f)
                lineTo(cx - r * 0.28f, cy + r * 0.06f)
                close()
            }
            drawPath(visor, shade)
        }
        "twin" -> {
            // Interlocking twin beveled stars + orbital velocity ellipse
            drawArc(
                color = subFill,
                startAngle = 15f,
                sweepAngle = 330f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.68f, cy - r * 0.30f),
                size = Size(r * 1.36f, r * 0.60f),
                style = Stroke(width = (r * 0.09f).coerceAtLeast(1.2f), cap = StrokeCap.Round)
            )
            drawStarMotif(this, cx - r * 0.26f, cy - r * 0.05f, r * 0.34f, accent, secondary)
            drawStarMotif(this, cx + r * 0.26f, cy + r * 0.08f, r * 0.34f, accent, secondary)
        }
        "lander" -> {
            // Sweeping aerospace delta wing + comet trajectory arc
            val shuttle = Path().apply {
                moveTo(cx + r * 0.64f, cy - r * 0.56f)
                lineTo(cx + r * 0.28f, cy + r * 0.48f)
                lineTo(cx - r * 0.06f, cy + r * 0.16f)
                lineTo(cx - r * 0.68f, cy + r * 0.06f)
                close()
            }
            drawFaceted(shuttle)
            drawArc(
                color = subFill,
                startAngle = 140f,
                sweepAngle = 145f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.72f, cy - r * 0.42f),
                size = Size(r * 1.38f, r * 0.92f),
                style = Stroke(width = (r * 0.10f).coerceAtLeast(1.3f), cap = StrokeCap.Round)
            )
        }
        "giant" -> {
            // Monumental 3-spike titan crown & diamond anvil shield
            val titanCrown = Path().apply {
                moveTo(cx - r * 0.62f, cy + r * 0.32f)
                lineTo(cx - r * 0.70f, cy - r * 0.34f)
                lineTo(cx - r * 0.26f, cy - r * 0.02f)
                lineTo(cx, cy - r * 0.62f)
                lineTo(cx + r * 0.26f, cy - r * 0.02f)
                lineTo(cx + r * 0.70f, cy - r * 0.34f)
                lineTo(cx + r * 0.62f, cy + r * 0.32f)
                lineTo(cx, cy + r * 0.56f)
                close()
            }
            drawFaceted(titanCrown)
            drawRect(subFill, topLeft = Offset(cx - r * 0.52f, cy + r * 0.16f), size = Size(r * 1.04f, r * 0.13f))
        }
        "rail" -> {
            // Armored high-speed locomotive front grille + horizontal speed bars
            val front = Path().apply {
                moveTo(cx - r * 0.36f, cy - r * 0.52f)
                lineTo(cx + r * 0.36f, cy - r * 0.52f)
                lineTo(cx + r * 0.58f, cy + r * 0.36f)
                lineTo(cx - r * 0.58f, cy + r * 0.36f)
                close()
            }
            drawFaceted(front)
            listOf(-0.18f, 0.10f).forEach { barY ->
                drawLine(shade, Offset(cx - r * 0.68f, cy + r * barY), Offset(cx + r * 0.68f, cy + r * barY), strokeWidth = (r * 0.09f).coerceAtLeast(1.3f), cap = StrokeCap.Round)
            }
            drawCircle(subFill, radius = r * 0.16f, center = Offset(cx, cy - r * 0.30f))
        }
        "pirate" -> {
            // Crossed faceted cutlasses + skull/compass crest diamond
            listOf(-38f, 38f).forEach { deg ->
                withTransform({ rotate(deg, Offset(cx, cy)) }) {
                    val blade = Path().apply {
                        moveTo(cx - r * 0.07f, cy + r * 0.56f)
                        lineTo(cx - r * 0.09f, cy - r * 0.42f)
                        lineTo(cx, cy - r * 0.64f)
                        lineTo(cx + r * 0.09f, cy - r * 0.42f)
                        lineTo(cx + r * 0.07f, cy + r * 0.56f)
                        close()
                    }
                    drawFaceted(blade)
                }
            }
            drawCircle(subFill, radius = r * 0.24f, center = Offset(cx, cy - r * 0.06f))
        }
        "ray" -> {
            // Aerodynamic sweeping manta ray silhouette
            val manta = Path().apply {
                moveTo(cx, cy - r * 0.44f)
                quadraticTo(cx + r * 0.56f, cy - r * 0.36f, cx + r * 0.84f, cy - r * 0.04f)
                lineTo(cx + r * 0.20f, cy + r * 0.24f)
                lineTo(cx, cy + r * 0.64f)
                lineTo(cx - r * 0.20f, cy + r * 0.24f)
                lineTo(cx - r * 0.84f, cy - r * 0.04f)
                quadraticTo(cx - r * 0.56f, cy - r * 0.36f, cx, cy - r * 0.44f)
                close()
            }
            drawFaceted(manta)
        }
        "marlin" -> {
            // Leaping swordfish marlin arc over crest wave
            val sword = Path().apply {
                moveTo(cx - r * 0.72f, cy - r * 0.24f)
                lineTo(cx - r * 0.16f, cy - r * 0.36f)
                lineTo(cx + r * 0.12f, cy - r * 0.58f)
                lineTo(cx + r * 0.38f, cy - r * 0.10f)
                quadraticTo(cx + r * 0.68f, cy + r * 0.26f, cx + r * 0.48f, cy + r * 0.48f)
                quadraticTo(cx + r * 0.04f, cy + r * 0.16f, cx - r * 0.34f, cy - r * 0.08f)
                close()
            }
            drawFaceted(sword)
            drawArc(
                color = subFill,
                startAngle = 200f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.60f, cy + r * 0.12f),
                size = Size(r * 1.20f, r * 0.54f),
                style = Stroke(width = (r * 0.12f).coerceAtLeast(1.6f), cap = StrokeCap.Round)
            )
        }
        "anchor" -> {
            drawCircle(fill, radius = r * 0.17f, center = Offset(cx, cy - r * 0.40f), style = Stroke(width = (r * 0.11f).coerceAtLeast(1.4f)))
            drawLine(fill, Offset(cx, cy - r * 0.26f), Offset(cx, cy + r * 0.50f), strokeWidth = (r * 0.13f).coerceAtLeast(1.6f), cap = StrokeCap.Round)
            drawLine(fill, Offset(cx - r * 0.36f, cy - r * 0.08f), Offset(cx + r * 0.36f, cy - r * 0.08f), strokeWidth = (r * 0.11f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
            drawArc(
                color = fill,
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.52f, cy - r * 0.06f),
                size = Size(r * 1.04f, r * 0.62f),
                style = Stroke(width = (r * 0.13f).coerceAtLeast(1.6f), cap = StrokeCap.Round)
            )
        }
        "flame" -> {
            val flame = Path().apply {
                moveTo(cx, cy - r * 0.68f)
                quadraticTo(cx + r * 0.60f, cy - r * 0.06f, cx + r * 0.46f, cy + r * 0.44f)
                quadraticTo(cx, cy + r * 0.72f, cx - r * 0.46f, cy + r * 0.44f)
                quadraticTo(cx - r * 0.60f, cy - r * 0.06f, cx, cy - r * 0.68f)
                close()
            }
            drawFaceted(flame)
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
                moveTo(cx + r * 0.18f, cy - r * 0.68f)
                lineTo(cx - r * 0.38f, cy + r * 0.06f)
                lineTo(cx + r * 0.04f, cy + r * 0.06f)
                lineTo(cx - r * 0.18f, cy + r * 0.68f)
                lineTo(cx + r * 0.40f, cy - r * 0.10f)
                lineTo(cx - r * 0.02f, cy - r * 0.10f)
                close()
            }
            drawFaceted(bolt)
        }
        "crown" -> {
            val crown = Path().apply {
                moveTo(cx - r * 0.60f, cy + r * 0.34f)
                lineTo(cx - r * 0.66f, cy - r * 0.30f)
                lineTo(cx - r * 0.24f, cy + r * 0.04f)
                lineTo(cx, cy - r * 0.54f)
                lineTo(cx + r * 0.24f, cy + r * 0.04f)
                lineTo(cx + r * 0.66f, cy - r * 0.30f)
                lineTo(cx + r * 0.60f, cy + r * 0.34f)
                close()
            }
            drawFaceted(crown)
            drawRect(subFill, topLeft = Offset(cx - r * 0.60f, cy + r * 0.36f), size = Size(r * 1.20f, r * 0.14f))
        }
        "star" -> {
            val star = Path().apply {
                val outerR = r * 0.66f
                val innerR = r * 0.28f
                for (i in 0 until 10) {
                    val rad = if (i % 2 == 0) outerR else innerR
                    val ang = (-90.0 + i * 36.0) * PI / 180.0
                    val px = cx + (rad * cos(ang)).toFloat()
                    val py = cy + (rad * sin(ang)).toFloat()
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawFaceted(star)
        }
        "bull" -> {
            val horns = Path().apply {
                moveTo(cx - r * 0.82f, cy - r * 0.36f)
                quadraticTo(cx - r * 0.42f, cy + r * 0.02f, cx, cy - r * 0.14f)
                quadraticTo(cx + r * 0.42f, cy + r * 0.02f, cx + r * 0.82f, cy - r * 0.36f)
                quadraticTo(cx + r * 0.52f, cy + r * 0.26f, cx, cy + r * 0.48f)
                quadraticTo(cx - r * 0.52f, cy + r * 0.26f, cx - r * 0.82f, cy - r * 0.36f)
                close()
            }
            drawFaceted(horns)
        }
        "wolf" -> {
            val wolf = Path().apply {
                moveTo(cx - r * 0.54f, cy - r * 0.58f)
                lineTo(cx - r * 0.16f, cy - r * 0.22f)
                lineTo(cx + r * 0.16f, cy - r * 0.22f)
                lineTo(cx + r * 0.54f, cy - r * 0.58f)
                lineTo(cx + r * 0.46f, cy + r * 0.06f)
                lineTo(cx, cy + r * 0.58f)
                lineTo(cx - r * 0.46f, cy + r * 0.06f)
                close()
            }
            drawFaceted(wolf)
        }
        "wave" -> {
            drawArc(
                color = fill,
                startAngle = 190f,
                sweepAngle = 210f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.58f, cy - r * 0.36f),
                size = Size(r * 1.16f, r * 0.78f),
                style = Stroke(width = (r * 0.18f).coerceAtLeast(2.0f), cap = StrokeCap.Round)
            )
            drawArc(
                color = subFill,
                startAngle = 210f,
                sweepAngle = 175f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.34f, cy - r * 0.12f),
                size = Size(r * 0.68f, r * 0.48f),
                style = Stroke(width = (r * 0.14f).coerceAtLeast(1.6f), cap = StrokeCap.Round)
            )
        }
        "mountain" -> {
            val peaks = Path().apply {
                moveTo(cx - r * 0.74f, cy + r * 0.44f)
                lineTo(cx - r * 0.22f, cy - r * 0.38f)
                lineTo(cx + r * 0.04f, cy + r * 0.08f)
                lineTo(cx + r * 0.34f, cy - r * 0.50f)
                lineTo(cx + r * 0.76f, cy + r * 0.44f)
                close()
            }
            drawFaceted(peaks)
        }
        "snake" -> {
            val sCurve = Path().apply {
                moveTo(cx - r * 0.40f, cy - r * 0.42f)
                cubicTo(cx + r * 0.62f, cy - r * 0.42f, cx - r * 0.62f, cy + r * 0.16f, cx + r * 0.42f, cy + r * 0.46f)
            }
            drawPath(sCurve, shade, style = Stroke(width = (r * 0.23f).coerceAtLeast(2.4f), cap = StrokeCap.Round))
            drawPath(sCurve, fill, style = Stroke(width = (r * 0.19f).coerceAtLeast(2.0f), cap = StrokeCap.Round))
        }
        "leaf" -> {
            val leaf = Path().apply {
                moveTo(cx, cy - r * 0.62f)
                quadraticTo(cx + r * 0.64f, cy - r * 0.12f, cx, cy + r * 0.58f)
                quadraticTo(cx - r * 0.64f, cy - r * 0.12f, cx, cy - r * 0.62f)
                close()
            }
            drawFaceted(leaf)
            drawLine(subFill, Offset(cx, cy - r * 0.42f), Offset(cx, cy + r * 0.52f), strokeWidth = 1.6f)
        }
        else -> {
            // Classic stitched baseball diamond crest motif
            val dmd = Path().apply {
                moveTo(cx, cy - r * 0.58f)
                lineTo(cx + r * 0.58f, cy)
                lineTo(cx, cy + r * 0.58f)
                lineTo(cx - r * 0.58f, cy)
                close()
            }
            drawPath(dmd, shade, style = Stroke(width = (r * 0.15f).coerceAtLeast(1.8f)))
            drawPath(dmd, fill, style = Stroke(width = (r * 0.11f).coerceAtLeast(1.3f)))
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
    val shadowMeasured = textMeasurer.measure(text, styleBase.copy(color = Color(0xF0020408)))
    val bevelMeasured = textMeasurer.measure(text, styleBase.copy(color = bevelColor))
    val mainMeasured = textMeasurer.measure(text, styleBase.copy(color = topColor))
    val tx = cx - mainMeasured.size.width / 2f
    val ty = cy - mainMeasured.size.height / 2f
    val halo = (shadowOffset * 0.45f).coerceAtLeast(0.75f)
    // 4-way crisp dark keyline ensures zero blur when scaled down to 16dp-24dp icons
    drawText(shadowMeasured, topLeft = Offset(tx - halo, ty))
    drawText(shadowMeasured, topLeft = Offset(tx + halo, ty))
    drawText(shadowMeasured, topLeft = Offset(tx, ty - halo))
    drawText(shadowMeasured, topLeft = Offset(tx + shadowOffset, ty + shadowOffset * 1.22f))
    drawText(bevelMeasured, topLeft = Offset(tx + shadowOffset * 0.50f, ty + shadowOffset * 0.55f))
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
    val halfW = r * 1.05f
    val halfH = r * (if (style == "power") 0.205f else 0.185f)
    val curve = if (style == "power") r * 0.03f else r * 0.085f
    val ribbonDark = blendCrestColor(primary, Color(0xFF04070E), 0.74f)
    val ribbonTop = blendCrestColor(primary, Color.White, 0.10f)

    // Folded rear swallowtail ends with metallic shadow
    listOf(-1f, 1f).forEach { dir ->
        val tail = Path().apply {
            moveTo(cx + dir * (halfW - r * 0.06f), cy - halfH * 0.55f)
            lineTo(cx + dir * (halfW + r * 0.15f), cy - halfH * 0.35f)
            lineTo(cx + dir * (halfW + r * 0.04f), cy + halfH * 0.25f)
            lineTo(cx + dir * (halfW + r * 0.15f), cy + halfH * 0.90f)
            lineTo(cx + dir * (halfW - r * 0.12f), cy + halfH * 0.85f)
            close()
        }
        drawPath(tail, color = metalShadow)
        drawPath(tail, color = Color(0xCC03060C), style = Stroke(width = 0.85f))
    }

    // Main curved/angular ribbon body with 3D metallic edge bevel
    val body = Path().apply {
        moveTo(cx - halfW, cy - halfH)
        quadraticTo(cx, cy - halfH + curve, cx + halfW, cy - halfH)
        lineTo(cx + halfW * 0.96f, cy + halfH)
        quadraticTo(cx, cy + halfH + curve, cx - halfW * 0.96f, cy + halfH)
        close()
    }
    drawPath(body, color = Color(0xCC020408), style = Stroke(width = 2.6f))
    drawPath(
        path = body,
        brush = Brush.verticalGradient(listOf(ribbonTop, ribbonDark))
    )
    drawPath(
        path = body,
        brush = Brush.horizontalGradient(listOf(metalShadow, metalHighlight, secondary, metalHighlight, metalShadow)),
        style = Stroke(width = (r * 0.046f).coerceAtLeast(0.95f), join = StrokeJoin.Round)
    )

    // Crisp uppercase team name lettering on ribbon
    val measured = textMeasurer.measure(
        text = label,
        style = TextStyle(
            color = Color.White,
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            fontFamily = SportsSerifFontFamily,
            letterSpacing = 0.35.sp
        )
    )
    val shadow = textMeasurer.measure(
        text = label,
        style = TextStyle(
            color = Color(0xE0020408),
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            fontFamily = SportsSerifFontFamily,
            letterSpacing = 0.35.sp
        )
    )
    val lx = cx - measured.size.width / 2f
    val ly = cy - measured.size.height / 2f + curve * 0.45f
    drawText(shadow, topLeft = Offset(lx + 0.85f, ly + 0.95f))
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
