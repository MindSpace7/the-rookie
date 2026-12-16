package com.example.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameState
import com.example.data.LineupPlayer
import com.example.data.MatchSimState
import com.example.data.PlateHistoryPill
import com.example.engine.BaseballEngine
import com.example.engine.MatchEngine
import com.example.ui.components.ClubLogoBadge
import com.example.ui.components.ProgressBar3D
import com.example.ui.components.Surface3D
import com.example.ui.theme.*
import java.util.Locale
import kotlin.math.roundToInt

@Composable
internal fun InningLinescoreTable(sim: MatchSimState) {
    val maxCols = maxOf(9, sim.awayInnings.size, sim.homeInnings.size).coerceAtMost(12)
    Surface3D(
        cornerRadius = 11.dp,
        topColor = Color(0xFF151C2C),
        bottomColor = Color(0xFF090D16),
        borderColor = Color(0xFF283750),
        lipColor = Color(0xFF04060A),
        lipDepth = 3.dp,
        elevation = 5.dp,
        modifier = Modifier.fillMaxWidth().testTag("linescore_table")
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "팀",
                    modifier = Modifier.width(44.dp),
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    color = TextSecondary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
                for (i in 1..maxCols) {
                    val active = i == sim.inning && !sim.finished
                    Text(
                        text = "$i",
                        modifier = Modifier.weight(1f),
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                        fontFamily = NumericFontFamily,
                        color = if (active) AccentGold else TextSecondary,
                        fontWeight = if (active) FontWeight.Black else FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                listOf("R", "H", "E", "B").forEach { col ->
                    Text(
                        text = col,
                        modifier = Modifier.width(16.dp),
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                        fontFamily = NumericFontFamily,
                        color = AccentGold,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
            HorizontalDivider(color = Color(0xFF1E293B), thickness = 1.dp, modifier = Modifier.padding(vertical = 3.dp))
            LinescoreRow(
                teamName = sim.oppTeam,
                innings = sim.awayInnings,
                maxCols = maxCols,
                curInning = if (!sim.isBottom && !sim.finished) sim.inning else -1,
                r = sim.oppScore,
                h = sim.oppHits,
                e = sim.oppErrors,
                b = sim.oppWalks,
                isHeroTeam = false
            )
            LinescoreRow(
                teamName = sim.myTeam,
                innings = sim.homeInnings,
                maxCols = maxCols,
                curInning = if (sim.isBottom && !sim.finished) sim.inning else -1,
                r = sim.myScore,
                h = sim.myHits,
                e = sim.myErrors,
                b = sim.myWalks,
                isHeroTeam = true
            )
        }
    }
}

@Composable
private fun LinescoreRow(
    teamName: String,
    innings: List<Int>,
    maxCols: Int,
    curInning: Int,
    r: Int,
    h: Int,
    e: Int,
    b: Int,
    isHeroTeam: Boolean
) {
    val numStyle = androidx.compose.ui.text.TextStyle(
        fontFamily = NumericFontFamily,
        fontFeatureSettings = "tnum"
    )
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = teamName,
            modifier = Modifier.width(44.dp),
            fontSize = 10.5.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Bold,
            color = if (isHeroTeam) AccentLime else Color(0xFFE2E8F0),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
        for (i in 1..maxCols) {
            val valStr = if (i <= innings.size) "${innings[i - 1]}" else "0"
            val isActive = i == curInning
            Text(
                text = valStr,
                modifier = Modifier.weight(1f),
                style = numStyle,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                fontWeight = if (isActive) FontWeight.Black else FontWeight.Medium,
                color = if (isActive) AccentGold else TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false
            )
        }
        Text("$r", Modifier.width(16.dp), style = numStyle, fontSize = 12.5.sp, lineHeight = 15.sp, fontWeight = FontWeight.Black, color = AccentGold, textAlign = TextAlign.Center, maxLines = 1, softWrap = false)
        Text("$h", Modifier.width(16.dp), style = numStyle, fontSize = 11.sp, lineHeight = 15.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center, maxLines = 1, softWrap = false)
        Text("$e", Modifier.width(16.dp), style = numStyle, fontSize = 11.sp, lineHeight = 15.sp, fontWeight = FontWeight.Bold, color = TextSecondary, textAlign = TextAlign.Center, maxLines = 1, softWrap = false)
        Text("$b", Modifier.width(16.dp), style = numStyle, fontSize = 11.sp, lineHeight = 15.sp, fontWeight = FontWeight.Bold, color = TextSecondary, textAlign = TextAlign.Center, maxLines = 1, softWrap = false)
    }
}

@Composable
internal fun PlayBadgePill(pill: PlateHistoryPill) {
    val (bg, fg) = when (pill.type) {
        "hr" -> AccentGold to Color.Black
        "hit" -> Color(0xFF22C55E) to Color.Black
        "sb" -> AccentCyan to Color.Black
        "bb" -> Color(0xFF3B82F6) to Color.White
        else -> Color(0xFF1E293B) to Color(0xFFCBD5E1)
    }
    Surface3D(
        cornerRadius = 5.dp,
        topColor = bg,
        bottomColor = Color(bg.red * 0.68f, bg.green * 0.68f, bg.blue * 0.68f, 1f),
        borderColor = Color.White.copy(alpha = 0.28f),
        lipColor = Color(0xFF04060A),
        lipDepth = 1.5.dp,
        elevation = 2.dp
    ) {
        Text(
            text = pill.label,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = fg,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
            maxLines = 1
        )
    }
}

@Composable
internal fun WinProbabilityAndBsoHud(sim: MatchSimState, state: GameState? = null) {
    val awayWinPct = (50 + (sim.oppScore - sim.myScore) * 11 + (sim.oppTeamOvr - sim.myTeamOvr) / 2).coerceIn(4, 96)
    val homeWinPct = 100 - awayWinPct
    val numStyle = androidx.compose.ui.text.TextStyle(
        fontFamily = NumericFontFamily,
        fontFeatureSettings = "tnum"
    )

    Surface3D(
        cornerRadius = 11.dp,
        topColor = Color(0xFF182236),
        bottomColor = Color(0xFF090D16),
        borderColor = Color(0xFF2C3F5E),
        lipColor = Color(0xFF04060A),
        lipDepth = 3.dp,
        elevation = 6.dp,
        metallicStitch = true,
        modifier = Modifier.fillMaxWidth().testTag("win_prob_hud")
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 5.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.width(68.dp), horizontalAlignment = Alignment.Start) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        ClubLogoBadge(teamName = sim.oppTeam, size = 20.dp)
                        Text(
                            text = sim.oppTeam,
                            fontSize = 10.5.sp,
                            lineHeight = 13.sp,
                            color = TextSecondary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${sim.oppScore}",
                        style = numStyle,
                        fontSize = 26.sp,
                        lineHeight = 30.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Column(
                    modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "$awayWinPct%",
                            style = numStyle,
                            fontSize = 11.sp,
                            lineHeight = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AccentCyan,
                            maxLines = 1,
                            softWrap = false
                        )
                        ProgressBar3D(
                            progress = awayWinPct / 100f,
                            fillColors = listOf(Color(0xFF7DD3FC), AccentCyan, Color(0xFF0284C7)),
                            height = 9.dp,
                            cornerRadius = 4.5.dp,
                            trackColor = Color(0xFF3F6212),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "$homeWinPct%",
                            style = numStyle,
                            fontSize = 11.sp,
                            lineHeight = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AccentLime,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "${sim.inning}회${if (sim.isBottom) "말" else "초"}",
                            style = numStyle,
                            fontSize = 13.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = AccentGold,
                            maxLines = 1,
                            softWrap = false
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            HudLedRow("B", sim.balls, 4, Color(0xFF22C55E))
                            HudLedRow("S", sim.strikes, 3, AccentGold)
                            HudLedRow("O", sim.outs, 3, Color(0xFFEF4444))
                        }
                        MiniDiamondGraphic(sim.bases)
                    }
                }

                Column(modifier = Modifier.width(68.dp), horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = sim.myTeam,
                            fontSize = 10.5.sp,
                            lineHeight = 13.sp,
                            color = AccentLime,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        ClubLogoBadge(teamName = sim.myTeam, size = 20.dp)
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${sim.myScore}",
                        style = numStyle,
                        fontSize = 26.sp,
                        lineHeight = 30.sp,
                        fontWeight = FontWeight.Black,
                        color = AccentLime,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            if (state != null) {
                val eff = androidx.compose.runtime.remember(state.stats, state.equippedItems, state.skills, state.activeBuffId) {
                    BaseballEngine.computeEffectiveStatsMap(state)
                }
                val isBat = state.player.role == "batter"
                val hasRisp = sim.bases.getOrElse(1) { false } || sim.bases.getOrElse(2) { false }
                val formBonus = ((state.resources.condition - 50) + (state.resources.motivation - 50)) * 0.0009
                val (myScore, oppScore, titleLabel, probSummary) = if (isBat) {
                    val bp = MatchEngine.computeBatterMatchupProbs(
                        eff = eff,
                        oppPitcherVel = sim.oppPitcherVel,
                        oppPitcherCtrl = sim.oppPitcherCtrl,
                        formBonus = formBonus,
                        hasRisp = hasRisp
                    )
                    listOf(
                        bp.myBatScore.roundToInt().toString(),
                        bp.oppPitScore.roundToInt().toString(),
                        "⚔️ 내 타격 vs 상대투수 (OVR ${sim.oppTeamOvr})",
                        "예상 타율 .${((bp.hitProb) * 1000).roundToInt().coerceIn(100, 450)} · HR ${(bp.hrProb * 100).roundToInt()}% · K ${(bp.kProb * 100).roundToInt()}%"
                    )
                } else {
                    val pp = MatchEngine.computePitcherMatchupProbs(
                        eff = eff,
                        oppTeamOvr = sim.oppTeamOvr,
                        formBonus = formBonus,
                        tiredPenalty = MatchEngine.getPitcherFatiguePenalty(sim.hero.pitches)
                    )
                    listOf(
                        pp.myPitScore.roundToInt().toString(),
                        pp.oppBatScore.roundToInt().toString(),
                        "🛡️ 내 투구 vs 상대타선 (OVR ${sim.oppTeamOvr})",
                        "삼진 ${(pp.kProb * 100).roundToInt()}% · 피안타 .${(pp.hitProb * 1000).roundToInt().coerceIn(100, 450)} · 볼넷 ${(pp.bbProb * 100).roundToInt()}%"
                    )
                }
                val myVal = myScore.toIntOrNull() ?: 50
                val oppVal = oppScore.toIntOrNull() ?: 50
                val diff = myVal - oppVal
                val diffText = if (diff >= 0) "+$diff 우위" else "$diff 열세"
                val diffColor = when {
                    diff >= 6 -> AccentLime
                    diff >= 0 -> AccentCyan
                    diff >= -6 -> AccentGold
                    else -> AccentRed
                }
                val ratio = (0.5f + diff / 48f).coerceIn(0.12f, 0.88f)
                Spacer(Modifier.height(6.dp))
                Surface3D(
                    cornerRadius = 8.dp,
                    topColor = Color(0xFF101828),
                    bottomColor = Color(0xFF070B13),
                    borderColor = diffColor.copy(alpha = 0.45f),
                    lipColor = Color(0xFF030508),
                    lipDepth = 2.dp,
                    elevation = 2.dp,
                    modifier = Modifier.fillMaxWidth().testTag("match_stat_comparison_strip")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = titleLabel,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFE2E8F0),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "내 $myVal vs $oppVal ($diffText)",
                                    style = numStyle,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    color = diffColor,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            Spacer(Modifier.height(3.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ProgressBar3D(
                                    progress = ratio,
                                    fillColors = if (diff >= 0) listOf(AccentCyan, AccentLime) else listOf(AccentRed, AccentGold),
                                    height = 5.dp,
                                    cornerRadius = 2.5.dp,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = probSummary,
                                    style = numStyle,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = "⚾ ${sim.lastPitchType} ${sim.lastPitchSpeedKmh}km/h · ${sim.lastPitchCourse}",
                                style = numStyle,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("pitch_telemetry_label")
                            )
                        }
                        MiniStrikeZoneGrid3D(zoneIdx = sim.lastPitchZoneIdx)
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStrikeZoneGrid3D(zoneIdx: Int) {
    Canvas(
        modifier = Modifier
            .size(26.dp)
            .testTag("mini_strike_zone_grid")
    ) {
        val pad = 4.dp.toPx()
        val zw = size.width - pad * 2f
        val zh = size.height - pad * 2f
        val cellW = zw / 3f
        val cellH = zh / 3f
        // Outer chase backdrop
        drawRect(color = Color(0xFF0B1220), topLeft = Offset.Zero, size = size)
        // 3x3 strike zone box
        drawRect(
            color = Color(0xFF1E293B),
            topLeft = Offset(pad, pad),
            size = Size(zw, zh)
        )
        drawRect(
            color = Color(0xFF64748B),
            topLeft = Offset(pad, pad),
            size = Size(zw, zh),
            style = Stroke(width = 1.dp.toPx())
        )
        for (i in 1..2) {
            drawLine(
                color = Color(0xFF334155),
                start = Offset(pad + cellW * i, pad),
                end = Offset(pad + cellW * i, pad + zh),
                strokeWidth = 0.7.dp.toPx()
            )
            drawLine(
                color = Color(0xFF334155),
                start = Offset(pad, pad + cellH * i),
                end = Offset(pad + zw, pad + cellH * i),
                strokeWidth = 0.7.dp.toPx()
            )
        }
        val (dotCenter, dotColor) = when (zoneIdx) {
            in 0..8 -> {
                val r = zoneIdx / 3
                val c = zoneIdx % 3
                val col = if (zoneIdx == 4) AccentGold else AccentRed
                Offset(pad + cellW * (c + 0.5f), pad + cellH * (r + 0.5f)) to col
            }
            9 -> Offset(size.width * 0.5f, pad * 0.45f) to AccentCyan
            10 -> Offset(size.width - pad * 0.45f, size.height * 0.5f) to AccentCyan
            11 -> Offset(size.width * 0.5f, size.height - pad * 0.45f) to AccentCyan
            else -> Offset(pad * 0.45f, size.height * 0.5f) to AccentCyan
        }
        drawCircle(color = dotColor.copy(alpha = 0.35f), radius = 5.dp.toPx(), center = dotCenter)
        drawCircle(color = dotColor, radius = 2.6.dp.toPx(), center = dotCenter)
        drawCircle(color = Color.White, radius = 1.dp.toPx(), center = dotCenter)
    }
}

@Composable
private fun HudLedRow(label: String, count: Int, maxDots: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = label,
            fontSize = 9.5.sp,
            lineHeight = 11.sp,
            fontWeight = FontWeight.Black,
            fontFamily = NumericFontFamily,
            color = color,
            modifier = Modifier.width(10.dp)
        )
        repeat(maxDots) { idx ->
            val lit = idx < count
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .shadow(if (lit) 3.dp else 0.dp, CircleShape, spotColor = color)
                    .clip(CircleShape)
                    .background(
                        if (lit) {
                            Brush.radialGradient(
                                listOf(Color.White, color, Color(color.red * 0.4f, color.green * 0.4f, color.blue * 0.4f))
                            )
                        } else {
                            Brush.verticalGradient(listOf(Color(0xFF1A1F2B), Color(0xFF2D3548)))
                        }
                    )
            )
        }
    }
}

@Composable
private fun MiniDiamondGraphic(bases: List<Boolean>) {
    Canvas(modifier = Modifier.size(width = 38.dp, height = 28.dp)) {
        val bSize = 9.dp.toPx()
        fun drawDiamondBase(cx: Float, cy: Float, active: Boolean) {
            rotate(degrees = 45f, pivot = Offset(cx, cy)) {
                drawRect(
                    color = Color(0x88030508),
                    topLeft = Offset(cx - bSize / 2 + 1.5f, cy - bSize / 2 + 1.5f),
                    size = Size(bSize, bSize)
                )
                if (active) {
                    drawRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFFFEF08A), AccentGold, Color(0xFFB45309))),
                        topLeft = Offset(cx - bSize / 2, cy - bSize / 2),
                        size = Size(bSize, bSize)
                    )
                    drawRect(
                        color = Color.White.copy(alpha = 0.6f),
                        topLeft = Offset(cx - bSize / 2, cy - bSize / 2),
                        size = Size(bSize, bSize),
                        style = Stroke(width = 1.dp.toPx())
                    )
                } else {
                    drawRect(
                        color = Color(0xFF1E293B),
                        topLeft = Offset(cx - bSize / 2, cy - bSize / 2),
                        size = Size(bSize, bSize)
                    )
                    drawRect(
                        color = Color(0xFF64748B),
                        topLeft = Offset(cx - bSize / 2, cy - bSize / 2),
                        size = Size(bSize, bSize),
                        style = Stroke(width = 1.4.dp.toPx())
                    )
                }
            }
        }
        drawDiamondBase(size.width * 0.50f, size.height * 0.22f, bases.getOrElse(1) { false }) // 2B
        drawDiamondBase(size.width * 0.22f, size.height * 0.64f, bases.getOrElse(2) { false }) // 3B
        drawDiamondBase(size.width * 0.78f, size.height * 0.64f, bases.getOrElse(0) { false }) // 1B
    }
}

@Composable
internal fun MatchLineupSplitPanel(
    sim: MatchSimState,
    isPitcherRole: Boolean = false,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    val oppPitcherShort = sim.oppPitcherName.substringAfterLast(" ").ifBlank { sim.oppPitcherName }
    val myPitcherRelieved = if (isPitcherRole) {
        sim.myStaffPitches > sim.hero.pitches && sim.hero.pitches > 0
    } else {
        sim.myStaffPitches > 95
    }
    val bullpenPool = listOf("김택연", "박영현", "정해영")
    val relieverName = bullpenPool[(sim.inning + sim.myStaffPitches / 10).coerceAtLeast(0) % bullpenPool.size]
    val myActivePitcherName = if (myPitcherRelieved) "$relieverName (불펜)" else sim.myPitcherName
    val myActivePitchCount = if (isPitcherRole && !myPitcherRelieved) {
        sim.hero.pitches
    } else if (isPitcherRole && myPitcherRelieved) {
        (sim.myStaffPitches - sim.hero.pitches).coerceAtLeast(1)
    } else {
        sim.myStaffPitches
    }

    Surface3D(
        cornerRadius = 11.dp,
        topColor = Color(0xFF121928),
        bottomColor = Color(0xFF080C14),
        borderColor = Color(0xFF25324B),
        lipColor = Color(0xFF04060A),
        lipDepth = 3.dp,
        elevation = 5.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LineupColumn(
                title = sim.oppTeam,
                lineup = sim.awayLineup,
                activeIdx = if (!sim.isBottom) sim.awayBatterIdx else -1,
                pitcherName = oppPitcherShort,
                pitchCount = sim.oppPitcherPitches,
                isPitchingNow = sim.isBottom && !sim.finished,
                pitcherFooterTag = "away_pitcher_footer",
                modifier = Modifier.weight(1f)
            )
            LineupColumn(
                title = sim.myTeam,
                lineup = sim.homeLineup,
                activeIdx = if (sim.isBottom) sim.homeBatterIdx else -1,
                pitcherName = myActivePitcherName,
                pitchCount = myActivePitchCount,
                isPitchingNow = !sim.isBottom && !sim.finished,
                pitcherFooterTag = "home_pitcher_footer",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun LineupColumn(
    title: String,
    lineup: List<LineupPlayer>,
    activeIdx: Int,
    pitcherName: String,
    pitchCount: Int,
    isPitchingNow: Boolean,
    pitcherFooterTag: String,
    modifier: Modifier
) {
    val numStyle = androidx.compose.ui.text.TextStyle(
        fontFamily = NumericFontFamily,
        fontFeatureSettings = "tnum"
    )
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextSecondary,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        HorizontalDivider(color = Color(0xFF1E293B))
        lineup.forEachIndexed { idx, lp ->
            val isActive = idx == activeIdx
            val tagBg = when {
                lp.lastTag == "홈런" -> AccentGold to Color.Black
                lp.lastTag in listOf("안타", "2루타", "3루타") -> Color(0xFF22C55E) to Color.Black
                lp.lastTag == "볼넷" -> Color(0xFF3B82F6) to Color.White
                else -> Color(0xFF1E293B) to Color(0xFF94A3B8)
            }
            val rowShape = RoundedCornerShape(5.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(rowShape)
                    .background(
                        when {
                            isActive -> Brush.verticalGradient(listOf(Color(0x33A3E635), Color(0x1465A30D)))
                            lp.isHero -> Brush.verticalGradient(listOf(Color(0x22B4F51E), Color(0x0A3F6212)))
                            else -> Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                        }
                    )
                    .then(
                        if (isActive) {
                            Modifier.background(Color.Transparent).clip(rowShape)
                        } else Modifier
                    )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 3.dp, vertical = 1.5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface3D(
                        cornerRadius = 3.5.dp,
                        topColor = tagBg.first,
                        bottomColor = Color(tagBg.first.red * 0.7f, tagBg.first.green * 0.7f, tagBg.first.blue * 0.7f, 1f),
                        borderColor = Color.White.copy(alpha = 0.25f),
                        lipDepth = 1.dp,
                        elevation = 1.dp
                    ) {
                        Text(
                            text = lp.lastTag,
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = NumericFontFamily,
                            color = tagBg.second,
                            modifier = Modifier.widthIn(min = 21.dp).padding(horizontal = 2.5.dp, vertical = 0.5.dp),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Text(
                        text = "${lp.pos} ${lp.name}",
                        fontSize = 8.5.sp,
                        fontWeight = if (lp.isHero || isActive) FontWeight.ExtraBold else FontWeight.Medium,
                        color = if (lp.isHero) AccentLime else Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(horizontal = 3.dp)
                    )
                    Text(
                        text = "${lp.todayAb} - ${lp.todayHits}",
                        style = numStyle,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (lp.todayHits > 0) AccentCyan else TextSecondary,
                        maxLines = 1,
                        softWrap = false
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = String.format(Locale.US, "%.3f", lp.avg),
                        style = numStyle,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentGold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
        HorizontalDivider(color = Color(0xFF1E293B), modifier = Modifier.padding(top = 2.dp))
        Surface3D(
            cornerRadius = 6.dp,
            topColor = if (isPitchingNow) Color(0xFF162C44) else Color(0xFF121826),
            bottomColor = Color(0xFF080C15),
            borderColor = if (isPitchingNow) AccentCyan.copy(alpha = 0.7f) else Color(0xFF23304A),
            lipColor = Color(0xFF04060A),
            lipDepth = 2.dp,
            elevation = if (isPitchingNow) 4.dp else 2.dp,
            modifier = Modifier.fillMaxWidth().testTag(pitcherFooterTag)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 5.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    if (isPitchingNow) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(AccentCyan)
                        )
                    }
                    Text(
                        text = "투수 $pitcherName",
                        fontSize = 8.5.sp,
                        fontWeight = if (isPitchingNow) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (isPitchingNow) Color.White else TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "${pitchCount}구",
                    style = numStyle,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Black,
                    color = if (isPitchingNow) AccentCyan else AccentGold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
internal fun TextBroadcastSection(
    sim: MatchSimState,
    isPitcherRole: Boolean,
    modifier: Modifier = Modifier
) {
    val activeCommentary = when {
        sim.finished -> sim.lastPlayBanner
        !sim.isBottom && isPitcherRole -> sim.pitcherLog
        sim.isBottom && !isPitcherRole -> sim.batterLog
        else -> sim.lastPlayBanner
    }.ifBlank { "경기 상황 중계 대기 중" }

    val halfInningText = "${sim.inning}회${if (sim.isBottom) "말" else "초"}"
    val statusBadge = if (sim.finished) {
        "경기 종료"
    } else if (sim.isBottom) {
        "$halfInningText · ${sim.myTeam} 공격"
    } else {
        "$halfInningText · ${sim.oppTeam} 공격"
    }

    Surface3D(
        cornerRadius = 11.dp,
        topColor = Color(0xFF121928),
        bottomColor = Color(0xFF080C14),
        borderColor = Color(0xFF25324B),
        lipColor = Color(0xFF04060A),
        lipDepth = 3.dp,
        elevation = 5.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("text_broadcast_section")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📡 실시간 문자 중계",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AccentCyan,
                    maxLines = 1
                )
                Surface3D(
                    cornerRadius = 5.dp,
                    topColor = Color(0xFF1A253D),
                    bottomColor = Color(0xFF0E1422),
                    borderColor = Color(0xFF2E3F60),
                    lipDepth = 1.5.dp,
                    elevation = 2.dp
                ) {
                    Text(
                        text = statusBadge,
                        fontSize = 8.5.sp,
                        fontFamily = NumericFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = if (sim.finished) AccentLime else AccentGold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
            Spacer(Modifier.height(3.dp))
            Surface3D(
                cornerRadius = 6.dp,
                topColor = Color(0xFF1A2334),
                bottomColor = Color(0xFF0D131F),
                borderColor = AccentLime.copy(alpha = 0.4f),
                lipDepth = 1.5.dp,
                elevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "▶ $activeCommentary",
                    fontSize = 9.5.sp,
                    lineHeight = 12.sp,
                    fontFamily = NumericFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = AccentLime,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }
            Spacer(Modifier.height(4.dp))
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("text_broadcast_log_list"),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(sim.logs.asReversed()) { entry ->
                    val (bgColor, textColor, weight) = when (entry.kind) {
                        "score-event" -> Triple(Color(0x1EFACC15), AccentGold, FontWeight.ExtraBold)
                        "hero-event" -> Triple(Color(0x1838BDF8), AccentCyan, FontWeight.Bold)
                        else -> Triple(Color.Transparent, Color(0xFFCBD5E1), FontWeight.Normal)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .background(bgColor)
                    ) {
                        Text(
                            text = entry.text,
                            fontSize = 9.5.sp,
                            lineHeight = 13.sp,
                            fontFamily = NumericFontFamily,
                            fontWeight = weight,
                            color = textColor,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun MyRecordAndSpeedControls(
    sim: MatchSimState,
    simSpeed: Int,
    isBatter: Boolean,
    onSetSpeed: (Int) -> Unit,
    onToggleAutoPlay: () -> Unit,
    onSkipToEnd: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Surface3D(
            cornerRadius = 8.dp,
            topColor = Color(0xFF131926),
            bottomColor = Color(0xFF0A0D15),
            borderColor = Color(0xFF25324B),
            lipColor = Color(0xFF04060A),
            lipDepth = 2.dp,
            elevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("내 기록", fontSize = 9.sp, fontWeight = FontWeight.Black, color = Color(0xFF22C55E))
                    if (sim.myTodayBadges.isEmpty()) {
                        Text("타석 대기중", fontSize = 9.sp, color = TextSecondary)
                    } else {
                        sim.myTodayBadges.forEach { PlayBadgePill(it) }
                    }
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isBatter) {
                        val sbPart = if (sim.hero.sb > 0) " ${sim.hero.sb}도루" else ""
                        "${sim.hero.ab}타수 ${sim.hero.hits}안타$sbPart"
                    } else {
                        "${sim.hero.ipOuts / 3}.${sim.hero.ipOuts % 3}이닝 ${sim.hero.so}K"
                    },
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    fontFamily = NumericFontFamily
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth().testTag("match_speed_controls_row"),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(1, 2, 5).forEach { spd ->
                MatchSpeedButton(
                    text = "x$spd",
                    active = sim.autoPlay && simSpeed == spd,
                    enabled = !sim.finished,
                    modifier = Modifier.weight(1f).testTag("speed_${spd}_button"),
                    onClick = { onSetSpeed(spd) }
                )
            }
            MatchSpeedButton(
                text = if (sim.autoPlay) "||" else "▶",
                active = !sim.autoPlay,
                enabled = !sim.finished,
                modifier = Modifier.weight(1f).testTag("auto_play_button"),
                onClick = onToggleAutoPlay
            )
            MatchSpeedButton(
                text = "SKIP",
                active = false,
                enabled = !sim.finished,
                modifier = Modifier.weight(1.25f).testTag("skip_match_button"),
                onClick = onSkipToEnd
            )
        }
    }
}

@Composable
private fun MatchSpeedButton(
    text: String,
    active: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface3D(
        onClick = if (enabled) onClick else null,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 44.dp),
        cornerRadius = 9.dp,
        topColor = if (active) Color(0xFF293814) else Color(0xFF2A3042),
        bottomColor = if (active) Color(0xFF151D0A) else Color(0xFF161A25),
        borderColor = if (active) AccentLime else Color(0xFF3A435B),
        lipColor = if (active) Color(0xFF476407) else Color(0xFF07090E),
        lipDepth = if (enabled) 2.5.dp else 1.dp,
        elevation = if (enabled) 4.dp else 1.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = NumericFontFamily,
                color = if (!enabled) TextMuted else if (active) AccentLime else Color.White,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.Center
            )
        }
    }
}
