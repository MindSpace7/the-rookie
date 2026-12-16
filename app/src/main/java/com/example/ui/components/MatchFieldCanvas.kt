package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AccentLime

@Composable
fun MatchFieldCanvas(
    bases: List<Boolean>,
    ballAnimActive: Boolean,
    ballAnimType: String,
    animTriggerKey: Int = 0,
    modifier: Modifier = Modifier
) {
    val flightProgress = remember { Animatable(0f) }

    LaunchedEffect(ballAnimActive, ballAnimType, animTriggerKey) {
        if (ballAnimActive) {
            flightProgress.snapTo(0f)
            flightProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
            )
        } else {
            flightProgress.snapTo(0f)
        }
    }

    Surface3D(
        modifier = modifier
            .fillMaxWidth()
            .height(190.dp),
        cornerRadius = 13.dp,
        topColor = Color(0xFF0E1B16),
        bottomColor = Color(0xFF070D0A),
        borderColor = Color(0xFF31543E),
        lipColor = Color(0xFF040705),
        lipDepth = 4.dp,
        elevation = 7.dp
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(186.dp)) {
            val w = size.width
            val h = size.height

            // Perspective 3D field projection helper: xNorm in [-1, 1], depth in [0 (home) .. 1 (fence)]
            fun project3D(xNorm: Float, depth: Float, lift: Float = 0f): Offset {
                val t = depth.coerceIn(0f, 1.15f)
                val perspectiveScale = 1f - t * 0.56f
                val px = w * 0.5f + xNorm * (w * 0.44f) * perspectiveScale
                val py = h * 0.90f - t * (h * 0.52f) - lift
                return Offset(px, py)
            }

            // 1. Night Sky & 3D Stadium Tiered Crowd Dome Backdrop
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF050811), Color(0xFF0F1D32), Color(0xFF132924))),
                topLeft = Offset.Zero,
                size = Size(w, h * 0.46f)
            )
            // Tiered outfield grandstands & scoreboard tower
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF1E293B), Color(0xFF0B111E))),
                topLeft = Offset(w * 0.14f, h * 0.23f),
                size = Size(w * 0.72f, h * 0.14f)
            )
            drawRect(
                color = Color(0xFF0F172A),
                topLeft = Offset(w * 0.42f, h * 0.08f),
                size = Size(w * 0.16f, h * 0.15f)
            )
            drawRect(
                color = AccentLime.copy(alpha = 0.7f),
                topLeft = Offset(w * 0.43f, h * 0.10f),
                size = Size(w * 0.14f, h * 0.04f)
            )

            // Dual Stadium Floodlights + Light Beams
            listOf(w * 0.16f, w * 0.84f).forEach { lx ->
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xF2FFFDE7), Color(0x55CCFBF1), Color.Transparent),
                        center = Offset(lx, h * 0.13f),
                        radius = w * 0.19f
                    ),
                    radius = w * 0.19f,
                    center = Offset(lx, h * 0.13f)
                )
                drawCircle(
                    color = Color(0xFFFEF9C3),
                    radius = 4.5f,
                    center = Offset(lx, h * 0.13f)
                )
            }

            // 2. Outfield Grass Gradient + Mowing Stripes
            val outfieldPath = Path().apply {
                val leftFence = project3D(-1.05f, 0.98f)
                val topFence = project3D(0f, 1.06f)
                val rightFence = project3D(1.05f, 0.98f)
                moveTo(0f, h * 0.40f)
                lineTo(leftFence.x, leftFence.y)
                quadraticTo(topFence.x, topFence.y - h * 0.08f, rightFence.x, rightFence.y)
                lineTo(w, h * 0.40f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = outfieldPath,
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF1E7E43), Color(0xFF14532D), Color(0xFF0C351C)),
                    center = Offset(w * 0.5f, h * 0.78f),
                    radius = w * 0.72f
                )
            )

            // Golden Outfield Wall & Lime Top Rail
            val fenceArc = Path().apply {
                val pL = project3D(-1.05f, 0.98f)
                val pMid = project3D(0f, 1.08f)
                val pR = project3D(1.05f, 0.98f)
                moveTo(pL.x, pL.y)
                quadraticTo(pMid.x, pMid.y - h * 0.07f, pR.x, pR.y)
            }
            drawPath(fenceArc, color = Color(0xFFF59E0B), style = Stroke(width = 6f))
            drawPath(fenceArc, color = AccentLime, style = Stroke(width = 2f))

            // Foul lines
            val homePt = project3D(0f, 0.02f)
            drawLine(Color(0x88FFFFFF), homePt, project3D(-0.98f, 0.95f), strokeWidth = 2f)
            drawLine(Color(0x88FFFFFF), homePt, project3D(0.98f, 0.95f), strokeWidth = 2f)

            // 3. Perspective Dirt Diamond & Inner Grass Diamond
            val pHome = project3D(0f, 0.02f)
            val p1B = project3D(0.56f, 0.36f)
            val p2B = project3D(0f, 0.68f)
            val p3B = project3D(-0.56f, 0.36f)

            val dirtDiamond = Path().apply {
                moveTo(pHome.x, pHome.y + 8f)
                lineTo(p1B.x + 14f, p1B.y)
                lineTo(p2B.x, p2B.y - 8f)
                lineTo(p3B.x - 14f, p3B.y)
                close()
            }
            drawPath(dirtDiamond, color = Color(0xFF92400E))

            val innerGrass = Path().apply {
                moveTo(pHome.x, pHome.y - 8f)
                lineTo(p1B.x - 12f, p1B.y)
                lineTo(p2B.x, p2B.y + 8f)
                lineTo(p3B.x + 12f, p3B.y)
                close()
            }
            drawPath(innerGrass, color = Color(0xFF15803D))

            // Pitcher's Mound
            val pMound = project3D(0f, 0.35f)
            drawOval(
                color = Color(0xFFB45309),
                topLeft = Offset(pMound.x - 16f, pMound.y - 7f),
                size = Size(32f, 14f)
            )
            drawLine(
                color = Color.White,
                start = Offset(pMound.x - 6f, pMound.y),
                end = Offset(pMound.x + 6f, pMound.y),
                strokeWidth = 2.5f
            )

            // Home Plate
            drawRect(
                color = Color.White,
                topLeft = Offset(pHome.x - 5f, pHome.y - 3f),
                size = Size(10f, 6f)
            )

            // Glowing Bases (1B, 2B, 3B) + Blue Runner Indicators
            fun drawBaseAndRunner(pos: Offset, occupied: Boolean) {
                if (occupied) {
                    drawCircle(
                        color = Color(0x66FBBF24),
                        radius = 13f,
                        center = pos
                    )
                }
                drawRect(
                    color = if (occupied) Color(0xFFFBBF24) else Color.White,
                    topLeft = Offset(pos.x - 5.5f, pos.y - 5.5f),
                    size = Size(11f, 11f)
                )
                if (occupied) {
                    drawCircle(
                        color = Color(0xFF38BDF8),
                        radius = 5f,
                        center = Offset(pos.x, pos.y - 8f)
                    )
                }
            }
            drawBaseAndRunner(p1B, bases.getOrElse(0) { false })
            drawBaseAndRunner(p2B, bases.getOrElse(1) { false })
            drawBaseAndRunner(p3B, bases.getOrElse(2) { false })

            // 4. 3D Pitcher & Batter Silhouettes
            drawCircle(color = Color(0xFF0EA5E9), radius = 5.5f, center = Offset(pMound.x, pMound.y - 8f))
            drawCircle(color = Color(0xFFE0F2FE), radius = 3.2f, center = Offset(pMound.x, pMound.y - 15f))

            val batterPos = Offset(pHome.x - 14f, pHome.y - 2f)
            drawCircle(color = AccentLime, radius = 5.5f, center = Offset(batterPos.x, batterPos.y - 7f))
            drawCircle(color = Color(0xFFF7FEE7), radius = 3.2f, center = Offset(batterPos.x, batterPos.y - 14f))

            // 5. Animated Parabolic Glowing Ball Trajectory
            if (ballAnimActive) {
                val p = flightProgress.value.coerceIn(0f, 1f)
                val (startPt, ctrlPt, endPt, ballColor) = when (ballAnimType) {
                    "pitch" -> QuadTuple(
                        Offset(pMound.x, pMound.y - 12f),
                        Offset((pMound.x + pHome.x) * 0.5f + 8f, (pMound.y + pHome.y) * 0.5f - 10f),
                        Offset(pHome.x, pHome.y - 6f),
                        Color(0xFFF8FAFC)
                    )
                    "hr" -> {
                        val target = project3D(0.45f, 1.09f, lift = 22f)
                        QuadTuple(
                            Offset(pHome.x, pHome.y - 8f),
                            Offset(w * 0.58f, h * 0.08f),
                            target,
                            Color(0xFFFBBF24)
                        )
                    }
                    "triple" -> {
                        val target = project3D(0.58f, 0.96f, lift = 8f)
                        QuadTuple(
                            Offset(pHome.x, pHome.y - 8f),
                            Offset(w * 0.65f, h * 0.18f),
                            target,
                            Color(0xFF38BDF8)
                        )
                    }
                    "hit" -> {
                        val target = project3D(-0.42f, 0.82f)
                        QuadTuple(
                            Offset(pHome.x, pHome.y - 8f),
                            Offset(w * 0.36f, h * 0.35f),
                            target,
                            AccentLime
                        )
                    }
                    else -> {
                        val target = project3D(0.18f, 0.52f)
                        QuadTuple(
                            Offset(pHome.x, pHome.y - 8f),
                            Offset(w * 0.53f, h * 0.45f),
                            target,
                            Color(0xFF94A3B8)
                        )
                    }
                }

                val traj = Path().apply {
                    moveTo(startPt.x, startPt.y)
                    quadraticTo(ctrlPt.x, ctrlPt.y, endPt.x, endPt.y)
                }
                drawPath(
                    path = traj,
                    color = ballColor.copy(alpha = 0.65f),
                    style = Stroke(
                        width = 3f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 6f), 0f)
                    )
                )

                val inv = 1f - p
                val bx = inv * inv * startPt.x + 2f * inv * p * ctrlPt.x + p * p * endPt.x
                val by = inv * inv * startPt.y + 2f * inv * p * ctrlPt.y + p * p * endPt.y
                drawCircle(color = ballColor.copy(alpha = 0.35f), radius = 10f, center = Offset(bx, by))
                drawCircle(color = ballColor, radius = 4.5f, center = Offset(bx, by))
            }
        }
    }
}

private data class QuadTuple(
    val start: Offset,
    val ctrl: Offset,
    val end: Offset,
    val color: Color
)
