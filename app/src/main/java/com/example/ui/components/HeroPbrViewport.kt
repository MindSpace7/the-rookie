package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AccentLime
import com.example.ui.theme.SportsSerifFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private fun blendPbrColor(a: Color, b: Color, t: Float): Color {
    val k = t.coerceIn(0f, 1f)
    return Color(
        red = a.red + (b.red - a.red) * k,
        green = a.green + (b.green - a.green) * k,
        blue = a.blue + (b.blue - a.blue) * k,
        alpha = a.alpha + (b.alpha - a.alpha) * k
    )
}

private data class HeroCropFrame(
    val imgLeftPx: Float,
    val imgTopPx: Float,
    val imgWidthPx: Float,
    val imgHeightPx: Float
) {
    fun pointPx(nx: Float, ny: Float): Offset = Offset(
        x = imgLeftPx + nx * imgWidthPx,
        y = imgTopPx + ny * imgHeightPx
    )
}

private fun computeHeroCropFrame(boxW: Float, boxH: Float): HeroCropFrame {
    val srcAspect = 16f / 9f
    val safeW = boxW.coerceAtLeast(1f)
    val safeH = boxH.coerceAtLeast(1f)
    val boxAspect = safeW / safeH
    return if (boxAspect > srcAspect) {
        val imgW = safeW
        val imgH = safeW / srcAspect
        HeroCropFrame(
            imgLeftPx = 0f,
            imgTopPx = 0f, // Matches Alignment.TopCenter so cap/helmet stays framed on wide screens
            imgWidthPx = imgW,
            imgHeightPx = imgH
        )
    } else {
        val imgH = safeH
        val imgW = safeH * srcAspect
        HeroCropFrame(
            imgLeftPx = (safeW - imgW) * 0.5f,
            imgTopPx = 0f,
            imgWidthPx = imgW,
            imgHeightPx = imgH
        )
    }
}

/**
 * Console-grade Unreal Engine 5 / PBR 3D Hero Viewport:
 * - Auto-switches bust-up pose & gear between Pitcher (set stance, glove + stitched ball, baseball cap)
 *   and Batter/Fielder (three-quarter coiled bat, batting gloves, matte batting helmet).
 * - Preserves photorealistic skin pores, sweat sheen, leather, and night stadium bokeh while dynamically
 *   tinting the uniform fabric, cap/helmet shell, embroidered club crests, and stitched jersey number.
 */
@Composable
fun HeroPbrViewport(
    role: String,
    condition: Int,
    teamColor: Color? = null,
    teamSecondaryColor: Color? = null,
    jerseyNumber: Int = 7,
    teamCode: String = "",
    ovr: Int = 55,
    weatherTopColor: Color? = null,
    teamName: String = "",
    modifier: Modifier = Modifier
) {
    val isPitcher = role == "pitcher"
    val clubPrimary = teamColor ?: Color(0xFF1D4ED8)
    val clubSecondary = teamSecondaryColor ?: Color(0xFFFACC15)
    val activeClubTeam = remember(teamName, teamCode) {
        teamName.ifBlank { teamCode.ifBlank { "대한민국 대표팀" } }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "hero_pbr_motion")
    val breathPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hero_breath_phase"
    )
    val ambientPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hero_ambient_phase"
    )

    val breathScale = 1.008f + 0.008f * sin(breathPhase)
    val breathShiftDp = (sin(breathPhase) * 1.4f).dp

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF04070D))
            .clipToBounds()
    ) {
        val density = LocalDensity.current
        val boxWPx = with(density) { maxWidth.toPx() }
        val boxHPx = with(density) { maxHeight.toPx() }
        val cropFrame = remember(boxWPx, boxHPx) { computeHeroCropFrame(boxWPx, boxHPx) }

        Crossfade(
            targetState = isPitcher,
            animationSpec = tween(durationMillis = 280),
            label = "hero_role_crossfade",
            modifier = Modifier.fillMaxSize()
        ) { pitcherMode ->
            val heroResId = if (pitcherMode) {
                R.drawable.img_hero_pitcher_1797453109143
            } else {
                R.drawable.img_hero_batter_1797453110319
            }
            val heroTag = if (pitcherMode) "hero_pbr_pitcher" else "hero_pbr_batter"

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = breathScale
                        scaleY = breathScale
                        translationY = breathShiftDp.toPx()
                    }
                    .testTag(heroTag)
            ) {
                // Layer 1: Offscreen composited UE5 PBR hero render + anatomical uniform & headgear dye
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                ) {
                    Image(
                        painter = painterResource(id = heroResId),
                        contentDescription = if (pitcherMode) "투수 3D 실사 캐릭터" else "타자 3D 실사 캐릭터",
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize()
                    )

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val jerseyTint = blendPbrColor(clubPrimary, Color.White, 0.24f)
                        val jerseyTrimTint = blendPbrColor(clubSecondary, Color.White, 0.18f)

                        if (pitcherMode) {
                            // Structured baseball cap crown tint (strictly above eyebrows/visor)
                            val capCenter = cropFrame.pointPx(0.50f, 0.135f)
                            val capR = cropFrame.imgWidthPx * 0.102f
                            drawOval(
                                brush = Brush.radialGradient(
                                    colorStops = arrayOf(
                                        0.0f to clubPrimary.copy(alpha = 0.86f),
                                        0.68f to clubPrimary.copy(alpha = 0.70f),
                                        1.0f to Color.Transparent
                                    ),
                                    center = capCenter,
                                    radius = capR
                                ),
                                topLeft = Offset(capCenter.x - capR * 1.05f, capCenter.y - capR * 0.96f),
                                size = Size(capR * 2.10f, capR * 1.92f),
                                blendMode = BlendMode.Color
                            )
                            drawOval(
                                brush = Brush.radialGradient(
                                    colorStops = arrayOf(
                                        0.0f to clubPrimary.copy(alpha = 0.56f),
                                        0.72f to clubPrimary.copy(alpha = 0.34f),
                                        1.0f to Color.Transparent
                                    ),
                                    center = capCenter,
                                    radius = capR
                                ),
                                topLeft = Offset(capCenter.x - capR * 1.02f, capCenter.y - capR * 0.92f),
                                size = Size(capR * 2.04f, capR * 1.84f),
                                blendMode = BlendMode.Overlay
                            )
                            val visorCenter = cropFrame.pointPx(0.50f, 0.238f)
                            drawOval(
                                brush = Brush.radialGradient(
                                    colors = listOf(clubPrimary.copy(alpha = 0.55f), Color.Transparent),
                                    center = visorCenter,
                                    radius = cropFrame.imgWidthPx * 0.088f
                                ),
                                topLeft = Offset(visorCenter.x - cropFrame.imgWidthPx * 0.088f, visorCenter.y - cropFrame.imgHeightPx * 0.036f),
                                size = Size(cropFrame.imgWidthPx * 0.176f, cropFrame.imgHeightPx * 0.072f),
                                blendMode = BlendMode.Color
                            )

                            // Jersey shoulders & upper chest panels (avoiding face, glove & stitched ball)
                            val leftShoulder = cropFrame.pointPx(0.355f, 0.515f)
                            val rightShoulder = cropFrame.pointPx(0.645f, 0.515f)
                            val leftChest = cropFrame.pointPx(0.415f, 0.50f)
                            val rightChest = cropFrame.pointPx(0.585f, 0.50f)

                            listOf(
                                Triple(leftShoulder, cropFrame.imgWidthPx * 0.115f, cropFrame.imgHeightPx * 0.155f),
                                Triple(rightShoulder, cropFrame.imgWidthPx * 0.115f, cropFrame.imgHeightPx * 0.155f),
                                Triple(leftChest, cropFrame.imgWidthPx * 0.058f, cropFrame.imgHeightPx * 0.105f),
                                Triple(rightChest, cropFrame.imgWidthPx * 0.058f, cropFrame.imgHeightPx * 0.105f)
                            ).forEach { (pt, rx, ry) ->
                                drawOval(
                                    brush = Brush.radialGradient(
                                        colorStops = arrayOf(
                                            0.0f to jerseyTint.copy(alpha = 0.78f),
                                            0.70f to jerseyTint.copy(alpha = 0.45f),
                                            1.0f to Color.Transparent
                                        ),
                                        center = pt,
                                        radius = maxOf(rx, ry)
                                    ),
                                    topLeft = Offset(pt.x - rx, pt.y - ry),
                                    size = Size(rx * 2f, ry * 2f),
                                    blendMode = BlendMode.Multiply
                                )
                            }
                            drawLine(
                                color = jerseyTrimTint.copy(alpha = 0.42f),
                                start = cropFrame.pointPx(0.41f, 0.45f),
                                end = cropFrame.pointPx(0.46f, 0.56f),
                                strokeWidth = 5.5f,
                                cap = StrokeCap.Round,
                                blendMode = BlendMode.Color
                            )
                            drawLine(
                                color = jerseyTrimTint.copy(alpha = 0.42f),
                                start = cropFrame.pointPx(0.59f, 0.45f),
                                end = cropFrame.pointPx(0.54f, 0.56f),
                                strokeWidth = 5.5f,
                                cap = StrokeCap.Round,
                                blendMode = BlendMode.Color
                            )
                        } else {
                            // Sleek matte batting helmet shell tint (above visor)
                            val helmetCenter = cropFrame.pointPx(0.505f, 0.172f)
                            val helmetR = cropFrame.imgWidthPx * 0.100f
                            drawOval(
                                brush = Brush.radialGradient(
                                    colorStops = arrayOf(
                                        0.0f to clubPrimary.copy(alpha = 0.88f),
                                        0.72f to clubPrimary.copy(alpha = 0.72f),
                                        1.0f to Color.Transparent
                                    ),
                                    center = helmetCenter,
                                    radius = helmetR
                                ),
                                topLeft = Offset(helmetCenter.x - helmetR * 1.04f, helmetCenter.y - helmetR * 0.94f),
                                size = Size(helmetR * 2.08f, helmetR * 1.88f),
                                blendMode = BlendMode.Color
                            )
                            drawOval(
                                brush = Brush.radialGradient(
                                    colorStops = arrayOf(
                                        0.0f to clubPrimary.copy(alpha = 0.62f),
                                        0.74f to clubPrimary.copy(alpha = 0.36f),
                                        1.0f to Color.Transparent
                                    ),
                                    center = helmetCenter,
                                    radius = helmetR
                                ),
                                topLeft = Offset(helmetCenter.x - helmetR * 1.00f, helmetCenter.y - helmetR * 0.90f),
                                size = Size(helmetR * 2.00f, helmetR * 1.80f),
                                blendMode = BlendMode.Overlay
                            )
                            val earFlapCenter = cropFrame.pointPx(0.428f, 0.335f)
                            drawOval(
                                brush = Brush.radialGradient(
                                    colors = listOf(clubPrimary.copy(alpha = 0.76f), Color.Transparent),
                                    center = earFlapCenter,
                                    radius = cropFrame.imgWidthPx * 0.032f
                                ),
                                topLeft = Offset(earFlapCenter.x - cropFrame.imgWidthPx * 0.025f, earFlapCenter.y - cropFrame.imgHeightPx * 0.085f),
                                size = Size(cropFrame.imgWidthPx * 0.050f, cropFrame.imgHeightPx * 0.170f),
                                blendMode = BlendMode.Color
                            )

                            // Three-quarter batter jersey torso & front sleeve (avoiding face & bare forearm)
                            val torsoCenter = cropFrame.pointPx(0.435f, 0.715f)
                            val torsoRx = cropFrame.imgWidthPx * 0.118f
                            val torsoRy = cropFrame.imgHeightPx * 0.235f
                            drawOval(
                                brush = Brush.radialGradient(
                                    colorStops = arrayOf(
                                        0.0f to jerseyTint.copy(alpha = 0.80f),
                                        0.72f to jerseyTint.copy(alpha = 0.48f),
                                        1.0f to Color.Transparent
                                    ),
                                    center = torsoCenter,
                                    radius = maxOf(torsoRx, torsoRy)
                                ),
                                topLeft = Offset(torsoCenter.x - torsoRx, torsoCenter.y - torsoRy),
                                size = Size(torsoRx * 2f, torsoRy * 2f),
                                blendMode = BlendMode.Multiply
                            )
                            val upperChestCenter = cropFrame.pointPx(0.515f, 0.56f)
                            val upperRx = cropFrame.imgWidthPx * 0.070f
                            val upperRy = cropFrame.imgHeightPx * 0.088f
                            drawOval(
                                brush = Brush.radialGradient(
                                    colorStops = arrayOf(
                                        0.0f to jerseyTint.copy(alpha = 0.70f),
                                        0.70f to jerseyTint.copy(alpha = 0.36f),
                                        1.0f to Color.Transparent
                                    ),
                                    center = upperChestCenter,
                                    radius = maxOf(upperRx, upperRy)
                                ),
                                topLeft = Offset(upperChestCenter.x - upperRx, upperChestCenter.y - upperRy),
                                size = Size(upperRx * 2f, upperRy * 2f),
                                blendMode = BlendMode.Multiply
                            )
                            drawLine(
                                color = jerseyTrimTint.copy(alpha = 0.46f),
                                start = cropFrame.pointPx(0.42f, 0.49f),
                                end = cropFrame.pointPx(0.56f, 0.58f),
                                strokeWidth = 5f,
                                cap = StrokeCap.Round,
                                blendMode = BlendMode.Color
                            )
                        }
                    }
                }

                // Layer 2: Cinematic Stadium Floodlight Rim Beams, Dust Motes & Dark Side HUD Scrim
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val weatherRim = weatherTopColor ?: Color(0xFF38BDF8)

                    val beamL = Path().apply {
                        moveTo(w * 0.06f, 0f)
                        lineTo(w * 0.52f, h * 0.72f)
                        lineTo(w * 0.28f, h * 0.72f)
                        close()
                    }
                    drawPath(
                        path = beamL,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                blendPbrColor(Color(0x28FFFBEB), weatherRim, 0.35f),
                                clubPrimary.copy(alpha = 0.08f),
                                Color.Transparent
                            )
                        )
                    )
                    val beamR = Path().apply {
                        moveTo(w * 0.94f, 0f)
                        lineTo(w * 0.72f, h * 0.72f)
                        lineTo(w * 0.48f, h * 0.72f)
                        close()
                    }
                    drawPath(
                        path = beamR,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                blendPbrColor(Color(0x24FFFBEB), clubSecondary, 0.30f),
                                clubSecondary.copy(alpha = 0.07f),
                                Color.Transparent
                            )
                        )
                    )

                    if (ovr >= 75) {
                        val auraC = cropFrame.pointPx(0.50f, 0.42f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    clubSecondary.copy(alpha = 0.16f),
                                    AccentLime.copy(alpha = 0.10f),
                                    Color.Transparent
                                ),
                                center = auraC,
                                radius = w * 0.30f
                            ),
                            radius = w * 0.30f,
                            center = auraC
                        )
                    }

                    val moteSeeds = listOf(
                        0.28f to 0.26f, 0.36f to 0.62f, 0.64f to 0.22f,
                        0.70f to 0.56f, 0.44f to 0.16f, 0.58f to 0.38f,
                        0.22f to 0.48f, 0.77f to 0.32f
                    )
                    moteSeeds.forEachIndexed { idx, (mx, my) ->
                        val driftX = cos(ambientPhase + idx * 0.9f) * (w * 0.012f)
                        val driftY = sin(breathPhase + idx * 1.15f) * (h * 0.022f)
                        val moteAlpha = 0.24f + 0.22f * (0.5f + 0.5f * sin(ambientPhase + idx))
                        drawCircle(
                            color = if (idx % 2 == 0) clubSecondary.copy(alpha = moteAlpha) else Color.White.copy(alpha = moteAlpha),
                            radius = if (idx % 3 == 0) 2.2f else 1.5f,
                            center = Offset(w * mx + driftX, h * my + driftY)
                        )
                    }

                    // Side HUD negative-space vignette + top/bottom contrast scrim
                    drawRect(
                        brush = Brush.horizontalGradient(
                            0.0f to Color(0xC804070D),
                            0.24f to Color(0x78050912),
                            0.36f to Color.Transparent,
                            0.64f to Color.Transparent,
                            0.76f to Color(0x78050912),
                            1.0f to Color(0xC804070D)
                        )
                    )
                    drawRect(
                        brush = Brush.verticalGradient(
                            0.0f to Color(0xA603060B),
                            0.14f to Color.Transparent,
                            0.74f to Color.Transparent,
                            1.0f to Color(0xD804070D)
                        )
                    )

                    if (condition >= 80) {
                        drawLine(
                            brush = Brush.horizontalGradient(
                                listOf(Color.Transparent, AccentLime.copy(alpha = 0.55f), Color.Transparent)
                            ),
                            start = Offset(w * 0.20f, h - 1.5f),
                            end = Offset(w * 0.80f, h - 1.5f),
                            strokeWidth = 2.5f
                        )
                    }
                }

                // Layer 3: Embroidered Custom Team Crest on Cap/Helmet & Jersey Chest + Stitched Number
                val capAnchor = if (pitcherMode) cropFrame.pointPx(0.500f, 0.132f) else cropFrame.pointPx(0.506f, 0.174f)
                val capBadgeDp = with(density) { (cropFrame.imgHeightPx * (if (pitcherMode) 0.090f else 0.085f)).toDp() }
                    .coerceIn(18.dp, 28.dp)
                val capBadgeHalfPx = with(density) { (capBadgeDp * 0.5f).toPx() }

                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (capAnchor.x - capBadgeHalfPx).roundToInt(),
                                y = (capAnchor.y - capBadgeHalfPx).roundToInt()
                            )
                        }
                        .graphicsLayer {
                            if (!pitcherMode) {
                                rotationY = -10f
                                rotationX = 6f
                            } else {
                                rotationX = 8f
                            }
                        }
                        .testTag("hero_cap_crest")
                ) {
                    ClubLogoBadge(
                        teamName = activeClubTeam,
                        size = capBadgeDp,
                        showBanner = false,
                        variant = CrestVariant.CAP_PATCH,
                        role = role
                    )
                }

                val chestAnchor = if (pitcherMode) cropFrame.pointPx(0.602f, 0.510f) else cropFrame.pointPx(0.452f, 0.650f)
                val chestBadgeDp = with(density) { (cropFrame.imgHeightPx * 0.086f).toDp() }
                    .coerceIn(17.dp, 27.dp)
                val chestBadgeHalfPx = with(density) { (chestBadgeDp * 0.5f).toPx() }

                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (chestAnchor.x - chestBadgeHalfPx).roundToInt(),
                                y = (chestAnchor.y - chestBadgeHalfPx).roundToInt()
                            )
                        }
                        .graphicsLayer {
                            if (!pitcherMode) {
                                rotationY = -14f
                                rotationZ = -2f
                            } else {
                                rotationY = 12f
                                rotationZ = 2f
                            }
                        }
                        .testTag("hero_chest_crest")
                ) {
                    ClubLogoBadge(
                        teamName = activeClubTeam,
                        size = chestBadgeDp,
                        showBanner = false,
                        variant = CrestVariant.CARD_MARK,
                        role = role
                    )
                }

                val numAnchor = if (pitcherMode) cropFrame.pointPx(0.392f, 0.525f) else cropFrame.pointPx(0.448f, 0.775f)
                val numText = jerseyNumber.toString()
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (numAnchor.x - 14f).roundToInt(),
                                y = (numAnchor.y - 12f).roundToInt()
                            )
                        }
                        .graphicsLayer {
                            if (!pitcherMode) {
                                rotationY = -14f
                            } else {
                                rotationY = -10f
                            }
                        }
                        .testTag("hero_jersey_number")
                ) {
                    Text(
                        text = numText,
                        style = TextStyle(
                            color = Color(0xCC03050A),
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = SportsSerifFontFamily
                        ),
                        modifier = Modifier.offset(1.2.dp, 1.2.dp)
                    )
                    Text(
                        text = numText,
                        style = TextStyle(
                            color = clubSecondary,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = SportsSerifFontFamily
                        ),
                        modifier = Modifier.offset(0.5.dp, 0.5.dp)
                    )
                    Text(
                        text = numText,
                        style = TextStyle(
                            color = clubPrimary,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = SportsSerifFontFamily
                        )
                    )
                }
            }
        }
    }
}
