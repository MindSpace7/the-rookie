package com.example.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.data.TriggeredSkillInfo
import com.example.ui.components.ClubHudPalette
import com.example.ui.components.ClubLogoBadge
import com.example.ui.components.CrestVariant
import com.example.ui.components.GradeBadge
import com.example.ui.components.HudActionIcon3D
import com.example.ui.components.ProgressBar3D
import com.example.ui.components.SkillMotifIcon3D
import com.example.ui.components.Surface3D
import com.example.ui.theme.*
import java.util.Locale

@Composable
internal fun InningLinescoreTable(
    sim: MatchSimState,
    clubPalette: ClubHudPalette? = null
) {
    val maxCols = maxOf(9, sim.awayInnings.size, sim.homeInnings.size).coerceAtMost(12)
    Surface3D(
        cornerRadius = 9.dp,
        topColor = clubPalette?.panelTop ?: Color(0xFF151C2C),
        bottomColor = clubPalette?.panelBottom ?: Color(0xFF090D16),
        borderColor = clubPalette?.borderAccent?.copy(alpha = 0.55f) ?: Color(0xFF283750),
        lipColor = clubPalette?.lipShadow ?: Color(0xFF04060A),
        lipDepth = 2.dp,
        elevation = 4.dp,
        modifier = Modifier.fillMaxWidth().testTag("linescore_table")
    ) {
        Column(modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "팀",
                    modifier = Modifier.width(52.dp),
                    fontSize = 8.5.sp,
                    lineHeight = 10.sp,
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
                        fontSize = 8.5.sp,
                        lineHeight = 10.sp,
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
                        modifier = Modifier.width(14.dp),
                        fontSize = 8.5.sp,
                        lineHeight = 10.sp,
                        fontFamily = NumericFontFamily,
                        color = AccentGold,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
            HorizontalDivider(color = Color(0xFF1E293B), thickness = 1.dp, modifier = Modifier.padding(vertical = 1.5.dp))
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
        modifier = Modifier.fillMaxWidth().padding(vertical = 1.5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.width(52.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            ClubLogoBadge(teamName = teamName, size = 12.dp, variant = CrestVariant.SCOREBOARD)
            Text(
                text = teamName,
                fontSize = 8.5.sp,
                lineHeight = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isHeroTeam) AccentLime else Color(0xFFE2E8F0),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
        for (i in 1..maxCols) {
            val valStr = if (i <= innings.size) "${innings[i - 1]}" else "0"
            val isActive = i == curInning
            Text(
                text = valStr,
                modifier = Modifier.weight(1f),
                style = numStyle,
                fontSize = 9.5.sp,
                lineHeight = 12.sp,
                fontWeight = if (isActive) FontWeight.Black else FontWeight.Medium,
                color = if (isActive) AccentGold else TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false
            )
        }
        Text("$r", Modifier.width(14.dp), style = numStyle, fontSize = 10.5.sp, lineHeight = 12.sp, fontWeight = FontWeight.Black, color = AccentGold, textAlign = TextAlign.Center, maxLines = 1, softWrap = false)
        Text("$h", Modifier.width(14.dp), style = numStyle, fontSize = 9.5.sp, lineHeight = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center, maxLines = 1, softWrap = false)
        Text("$e", Modifier.width(14.dp), style = numStyle, fontSize = 9.5.sp, lineHeight = 12.sp, fontWeight = FontWeight.Bold, color = TextSecondary, textAlign = TextAlign.Center, maxLines = 1, softWrap = false)
        Text("$b", Modifier.width(14.dp), style = numStyle, fontSize = 9.5.sp, lineHeight = 12.sp, fontWeight = FontWeight.Bold, color = TextSecondary, textAlign = TextAlign.Center, maxLines = 1, softWrap = false)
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
internal fun WinProbabilityAndBsoHud(
    sim: MatchSimState,
    state: GameState? = null,
    clubPalette: ClubHudPalette? = null
) {
    val awayWinPct = (50 + (sim.oppScore - sim.myScore) * 11 + (sim.oppTeamOvr - sim.myTeamOvr) / 2).coerceIn(4, 96)
    val homeWinPct = 100 - awayWinPct
    val numStyle = androidx.compose.ui.text.TextStyle(
        fontFamily = NumericFontFamily,
        fontFeatureSettings = "tnum"
    )

    Surface3D(
        cornerRadius = 9.dp,
        topColor = clubPalette?.surfaceTop ?: Color(0xFF182236),
        bottomColor = clubPalette?.surfaceBottom ?: Color(0xFF090D16),
        borderColor = clubPalette?.borderAccent?.copy(alpha = 0.6f) ?: Color(0xFF2C3F5E),
        lipColor = clubPalette?.lipShadow ?: Color(0xFF04060A),
        lipDepth = 2.dp,
        elevation = 4.dp,
        metallicStitch = false,
        modifier = Modifier.fillMaxWidth().testTag("win_prob_hud")
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 3.5.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.width(62.dp), horizontalAlignment = Alignment.Start) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        ClubLogoBadge(teamName = sim.oppTeam, size = 18.dp, variant = CrestVariant.SCOREBOARD)
                        Text(
                            text = sim.oppTeam,
                            fontSize = 9.sp,
                            lineHeight = 11.sp,
                            color = TextSecondary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "${sim.oppScore}",
                        style = numStyle,
                        fontSize = 19.sp,
                        lineHeight = 22.sp,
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
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "$awayWinPct%",
                            style = numStyle,
                            fontSize = 9.5.sp,
                            lineHeight = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AccentCyan,
                            maxLines = 1,
                            softWrap = false
                        )
                        ProgressBar3D(
                            progress = awayWinPct / 100f,
                            fillColors = listOf(Color(0xFF7DD3FC), AccentCyan, Color(0xFF0284C7)),
                            height = 6.dp,
                            cornerRadius = 3.dp,
                            trackColor = Color(0xFF3F6212),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "$homeWinPct%",
                            style = numStyle,
                            fontSize = 9.5.sp,
                            lineHeight = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AccentLime,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${sim.inning}회${if (sim.isBottom) "말" else "초"}",
                            style = numStyle,
                            fontSize = 11.sp,
                            lineHeight = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = AccentGold,
                            maxLines = 1,
                            softWrap = false
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            HudLedRow("B", sim.balls, 4, Color(0xFF22C55E))
                            HudLedRow("S", sim.strikes, 3, AccentGold)
                            HudLedRow("O", sim.outs, 3, Color(0xFFEF4444))
                        }
                        MiniDiamondGraphic(sim.bases)
                    }
                }

                Column(modifier = Modifier.width(62.dp), horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = sim.myTeam,
                            fontSize = 9.sp,
                            lineHeight = 11.sp,
                            color = AccentLime,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        ClubLogoBadge(teamName = sim.myTeam, size = 18.dp, variant = CrestVariant.SCOREBOARD)
                    }
                    Text(
                        text = "${sim.myScore}",
                        style = numStyle,
                        fontSize = 19.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = AccentLime,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            if (state != null) {
                Spacer(Modifier.height(3.dp))
                Surface3D(
                    cornerRadius = 6.dp,
                    topColor = Color(0xFF101828),
                    bottomColor = Color(0xFF070B13),
                    borderColor = AccentCyan.copy(alpha = 0.35f),
                    lipColor = Color(0xFF030508),
                    lipDepth = 1.dp,
                    elevation = 1.dp,
                    modifier = Modifier.fillMaxWidth().testTag("match_stat_comparison_strip")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 7.dp, vertical = 2.5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f).padding(end = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            HudActionIcon3D(kind = "pitch", tint = AccentCyan, size = 12.dp)
                            Text(
                                text = "투구 정보 · ${sim.lastPitchType} ${sim.lastPitchSpeedKmh}km/h · ${sim.lastPitchCourse}",
                                style = numStyle,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f).testTag("pitch_telemetry_label")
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
internal fun LiveTriggeredSkillsBar(
    skills: List<TriggeredSkillInfo>,
    clubPalette: ClubHudPalette? = null,
    onInspectSkill: (TriggeredSkillInfo) -> Unit
) {
    if (skills.isEmpty()) return
    Surface3D(
        cornerRadius = 8.dp,
        topColor = clubPalette?.panelTop ?: Color(0xFF131B2B),
        bottomColor = clubPalette?.panelBottom ?: Color(0xFF080C15),
        borderColor = clubPalette?.borderAccent?.copy(alpha = 0.58f) ?: Color(0xFF283750),
        lipColor = clubPalette?.lipShadow ?: Color(0xFF04060A),
        lipDepth = 1.5.dp,
        elevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("match_active_skills_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                HudActionIcon3D(kind = "diamond", tint = AccentGold, size = 12.dp)
                Text(
                    text = "스킬",
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Black,
                    color = AccentGold,
                    maxLines = 1
                )
            }
            skills.forEach { sk ->
                val active = sk.isActivatedNow
                val triggerAccent = when (sk.triggerLabel) {
                    "상시" -> Color(0xFF10B981)
                    "상황" -> Color(0xFFF59E0B)
                    "코스/구종" -> AccentCyan
                    else -> Color(0xFFE879F9)
                }
                Surface3D(
                    onClick = { onInspectSkill(sk) },
                    cornerRadius = 6.dp,
                    topColor = if (active) Color(0xFF233814) else Color(0xFF161D2C),
                    bottomColor = if (active) Color(0xFF101C08) else Color(0xFF0B0F18),
                    borderColor = if (active) AccentLime else triggerAccent.copy(alpha = 0.55f),
                    lipDepth = 1.dp,
                    elevation = if (active) 3.dp else 1.dp,
                    glowColor = if (active) AccentLime else null,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("match_skill_chip_${sk.uid}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        SkillMotifIcon3D(
                            motif = sk.motif,
                            primary = if (active) AccentLime else triggerAccent,
                            size = 11.dp
                        )
                        GradeBadge(sk.grade)
                        Text(
                            text = if (active) "⚡${sk.name}" else sk.name,
                            fontSize = 8.5.sp,
                            fontWeight = if (active) FontWeight.Black else FontWeight.SemiBold,
                            color = if (active) AccentLime else Color.White,
                            maxLines = 1
                        )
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
            .size(21.dp)
            .testTag("mini_strike_zone_grid")
    ) {
        val pad = 3.dp.toPx()
        val zw = size.width - pad * 2f
        val zh = size.height - pad * 2f
        val cellW = zw / 3f
        val cellH = zh / 3f
        drawRect(color = Color(0xFF0B1220), topLeft = Offset.Zero, size = size)
        drawRect(
            color = Color(0xFF1E293B),
            topLeft = Offset(pad, pad),
            size = Size(zw, zh)
        )
        drawRect(
            color = Color(0xFF64748B),
            topLeft = Offset(pad, pad),
            size = Size(zw, zh),
            style = Stroke(width = 0.9.dp.toPx())
        )
        for (i in 1..2) {
            drawLine(
                color = Color(0xFF334155),
                start = Offset(pad + cellW * i, pad),
                end = Offset(pad + cellW * i, pad + zh),
                strokeWidth = 0.6.dp.toPx()
            )
            drawLine(
                color = Color(0xFF334155),
                start = Offset(pad, pad + cellH * i),
                end = Offset(pad + zw, pad + cellH * i),
                strokeWidth = 0.6.dp.toPx()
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
        drawCircle(color = dotColor.copy(alpha = 0.35f), radius = 4.dp.toPx(), center = dotCenter)
        drawCircle(color = dotColor, radius = 2.2.dp.toPx(), center = dotCenter)
        drawCircle(color = Color.White, radius = 0.9.dp.toPx(), center = dotCenter)
    }
}

@Composable
private fun HudLedRow(label: String, count: Int, maxDots: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.5.dp)) {
        Text(
            text = label,
            fontSize = 8.sp,
            lineHeight = 9.sp,
            fontWeight = FontWeight.Black,
            fontFamily = NumericFontFamily,
            color = color,
            modifier = Modifier.width(8.dp)
        )
        repeat(maxDots) { idx ->
            val lit = idx < count
            Box(
                modifier = Modifier
                    .size(6.5.dp)
                    .shadow(if (lit) 2.dp else 0.dp, CircleShape, spotColor = color)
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
    Canvas(modifier = Modifier.size(width = 30.dp, height = 22.dp)) {
        val bSize = 7.dp.toPx()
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
                        style = Stroke(width = 1.2.dp.toPx())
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
    equippedSkills: List<TriggeredSkillInfo> = emptyList(),
    clubPalette: ClubHudPalette? = null,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    val oppPitcherShort = sim.oppPitcherName.substringAfterLast(" ").ifBlank { sim.oppPitcherName }
    val myPitcherRelieved = if (isPitcherRole) {
        sim.myStaffPitches > sim.hero.pitches && sim.hero.pitches > 0
    } else {
        sim.myStaffPitches > 95
    }
    val bullpenPool = listOf("김택윤", "박영훈", "정해윤")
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
        cornerRadius = 10.dp,
        topColor = clubPalette?.panelTop ?: Color(0xFF121928),
        bottomColor = clubPalette?.panelBottom ?: Color(0xFF080C14),
        borderColor = clubPalette?.borderAccent?.copy(alpha = 0.55f) ?: Color(0xFF25324B),
        lipColor = clubPalette?.lipShadow ?: Color(0xFF04060A),
        lipDepth = 2.dp,
        elevation = 4.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 5.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            LineupColumn(
                title = sim.oppTeam,
                lineup = sim.awayLineup,
                activeIdx = if (!sim.isBottom) sim.awayBatterIdx else -1,
                pitcherName = oppPitcherShort,
                pitchCount = sim.oppPitcherPitches,
                isPitchingNow = sim.isBottom && !sim.finished,
                pitcherFooterTag = "away_pitcher_footer",
                heroSkills = emptyList(),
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
                heroSkills = equippedSkills,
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
    heroSkills: List<TriggeredSkillInfo> = emptyList(),
    modifier: Modifier
) {
    val numStyle = androidx.compose.ui.text.TextStyle(
        fontFamily = NumericFontFamily,
        fontFeatureSettings = "tnum"
    )
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
            text = title,
            fontSize = 8.5.sp,
            lineHeight = 10.sp,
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
            val rowShape = RoundedCornerShape(4.dp)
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
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 1.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface3D(
                        cornerRadius = 3.dp,
                        topColor = tagBg.first,
                        bottomColor = Color(tagBg.first.red * 0.7f, tagBg.first.green * 0.7f, tagBg.first.blue * 0.7f, 1f),
                        borderColor = Color.White.copy(alpha = 0.25f),
                        lipDepth = 0.5.dp,
                        elevation = 1.dp
                    ) {
                        Text(
                            text = lp.lastTag,
                            fontSize = 6.8.sp,
                            lineHeight = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = NumericFontFamily,
                            color = tagBg.second,
                            modifier = Modifier.widthIn(min = 19.dp).padding(horizontal = 2.dp, vertical = 0.5.dp),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    val tierShort = when (lp.yr) {
                        "1군 주전" -> "주전"
                        "후보" -> "후보"
                        "2군" -> "2군"
                        else -> ""
                    }
                    Text(
                        text = if (tierShort.isNotEmpty()) "[$tierShort] ${lp.pos} ${lp.name}" else "${lp.pos} ${lp.name}",
                        fontSize = 7.8.sp,
                        lineHeight = 9.5.sp,
                        fontWeight = if (lp.isHero || isActive) FontWeight.ExtraBold else FontWeight.Medium,
                        color = if (lp.isHero) AccentLime else Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(horizontal = 2.dp)
                    )
                    if (lp.isHero && heroSkills.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .padding(end = 2.dp)
                                .testTag("lineup_hero_skills"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(1.5.dp)
                        ) {
                            heroSkills.take(3).forEach { sk ->
                                SkillMotifIcon3D(
                                    motif = sk.motif,
                                    primary = if (sk.isActivatedNow) AccentLime else AccentCyan,
                                    size = 8.5.dp
                                )
                            }
                        }
                    }
                    Text(
                        text = "${lp.todayAb}-${lp.todayHits}",
                        style = numStyle,
                        fontSize = 7.2.sp,
                        lineHeight = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (lp.todayHits > 0) AccentCyan else TextSecondary,
                        maxLines = 1,
                        softWrap = false
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = String.format(Locale.US, "%.3f", lp.avg),
                        style = numStyle,
                        fontSize = 7.2.sp,
                        lineHeight = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentGold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
        HorizontalDivider(color = Color(0xFF1E293B), modifier = Modifier.padding(top = 1.dp))
        Surface3D(
            cornerRadius = 5.dp,
            topColor = if (isPitchingNow) Color(0xFF162C44) else Color(0xFF121826),
            bottomColor = Color(0xFF080C15),
            borderColor = if (isPitchingNow) AccentCyan.copy(alpha = 0.7f) else Color(0xFF23304A),
            lipColor = Color(0xFF04060A),
            lipDepth = 1.dp,
            elevation = if (isPitchingNow) 3.dp else 1.dp,
            modifier = Modifier.fillMaxWidth().testTag(pitcherFooterTag)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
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
                                .size(4.5.dp)
                                .clip(CircleShape)
                                .background(AccentCyan)
                        )
                    }
                    Text(
                        text = "투수 $pitcherName",
                        fontSize = 7.8.sp,
                        lineHeight = 9.5.sp,
                        fontWeight = if (isPitchingNow) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (isPitchingNow) Color.White else TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(3.dp))
                Text(
                    text = "${pitchCount}구",
                    style = numStyle,
                    fontSize = 7.8.sp,
                    lineHeight = 9.5.sp,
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
    clubPalette: ClubHudPalette? = null,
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
        topColor = clubPalette?.panelTop ?: Color(0xFF121928),
        bottomColor = clubPalette?.panelBottom ?: Color(0xFF080C14),
        borderColor = clubPalette?.borderAccent?.copy(alpha = 0.55f) ?: Color(0xFF25324B),
        lipColor = clubPalette?.lipShadow ?: Color(0xFF04060A),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    HudActionIcon3D(kind = "news", tint = AccentCyan, size = 12.dp)
                    Text(
                        text = "실시간 문자 중계",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AccentCyan,
                        maxLines = 1
                    )
                }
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
    clubPalette: ClubHudPalette? = null,
    onManualPlay: ((String) -> Unit)? = null,
    onSetSpeed: (Int) -> Unit,
    onToggleAutoPlay: () -> Unit,
    onSkipToEnd: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Surface3D(
            cornerRadius = 8.dp,
            topColor = clubPalette?.panelTop ?: Color(0xFF131926),
            bottomColor = clubPalette?.panelBottom ?: Color(0xFF0A0D15),
            borderColor = clubPalette?.borderAccent?.copy(alpha = 0.55f) ?: Color(0xFF25324B),
            lipColor = clubPalette?.lipShadow ?: Color(0xFF04060A),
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
        if (onManualPlay != null && !sim.finished) {
            Spacer(Modifier.height(2.dp))
            val tactics = if (isBatter) {
                listOf(
                    Triple("power", "스윙(파워)", "swing" to AccentOrange),
                    Triple("contact", "컨택(작전)", "tactic" to AccentCyan),
                    Triple("steal", "도루/진루", "steal" to AccentLime)
                )
            } else {
                listOf(
                    Triple("fastball", "강속구", "flame" to AccentOrange),
                    Triple("slider", "결정구", "curve" to AccentSky),
                    Triple("changeup", "유인구", "pitch" to AccentLime)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("match_tactic_controls_row"),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tactics.forEach { (modeKey, label, iconPair) ->
                    val (iconKind, tint) = iconPair
                    Surface3D(
                        onClick = { onManualPlay(modeKey) },
                        cornerRadius = 7.dp,
                        topColor = clubPalette?.panelTop ?: Color(0xFF1A2233),
                        bottomColor = clubPalette?.panelBottom ?: Color(0xFF0B101A),
                        borderColor = tint.copy(alpha = 0.65f),
                        lipColor = clubPalette?.lipShadow ?: Color(0xFF04060A),
                        lipDepth = 1.5.dp,
                        elevation = 2.dp,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("match_tactic_${modeKey}_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            HudActionIcon3D(kind = iconKind, tint = tint, size = 12.dp)
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = label,
                                fontSize = 8.8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(3.dp))
        Row(
            modifier = Modifier.fillMaxWidth().testTag("match_speed_controls_row"),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(1, 2, 5).forEach { spd ->
                MatchSpeedButton(
                    text = "x$spd",
                    iconKind = "speed",
                    active = sim.autoPlay && simSpeed == spd,
                    enabled = !sim.finished,
                    modifier = Modifier.weight(1f).testTag("speed_${spd}_button"),
                    onClick = { onSetSpeed(spd) }
                )
            }
            MatchSpeedButton(
                text = if (sim.autoPlay) "정지" else "자동",
                iconKind = if (sim.autoPlay) "pause" else "play",
                active = !sim.autoPlay,
                enabled = !sim.finished,
                modifier = Modifier.weight(1f).testTag("auto_play_button"),
                onClick = onToggleAutoPlay
            )
            MatchSpeedButton(
                text = "SKIP",
                iconKind = "skip",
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
    iconKind: String,
    active: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface3D(
        onClick = if (enabled) onClick else null,
        modifier = modifier.height(33.dp),
        cornerRadius = 7.dp,
        topColor = if (active) Color(0xFF293814) else Color(0xFF2A3042),
        bottomColor = if (active) Color(0xFF151D0A) else Color(0xFF161A25),
        borderColor = if (active) AccentLime else Color(0xFF3A435B),
        lipColor = if (active) Color(0xFF476407) else Color(0xFF07090E),
        lipDepth = if (enabled) 1.5.dp else 1.dp,
        elevation = if (enabled) 3.dp else 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            HudActionIcon3D(
                kind = iconKind,
                tint = if (!enabled) TextMuted else if (active) AccentLime else Color.White,
                size = 11.dp,
                active = enabled
            )
            Spacer(Modifier.width(3.dp))
            Text(
                text = text,
                fontSize = 10.sp,
                lineHeight = 11.5.sp,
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
