package com.example.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LineupPlayer
import com.example.data.MatchSimState
import com.example.data.PlateHistoryPill
import com.example.ui.components.ClubLogoBadge
import com.example.ui.components.SecondaryDarkButton
import com.example.ui.theme.*
import java.util.Locale

@Composable
internal fun InningLinescoreTable(sim: MatchSimState) {
    val maxCols = maxOf(9, sim.awayInnings.size, sim.homeInnings.size).coerceAtMost(12)
    Surface(
        color = Color(0xFF0B0F19),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, Color(0xFF1E293B)),
        modifier = Modifier.fillMaxWidth().testTag("linescore_table")
    ) {
        Column(modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("팀", Modifier.width(66.dp), fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                for (i in 1..maxCols) {
                    val active = i == sim.inning && !sim.finished
                    Text(
                        text = "$i",
                        modifier = Modifier.weight(1f),
                        fontSize = 9.sp,
                        color = if (active) AccentGold else TextSecondary,
                        fontWeight = if (active) FontWeight.Black else FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
                listOf("R", "H", "E", "B").forEach { col ->
                    Text(col, Modifier.width(18.dp), fontSize = 9.sp, color = AccentGold, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                }
            }
            HorizontalDivider(color = Color(0xFF1E293B), modifier = Modifier.padding(vertical = 2.dp))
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
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = teamName,
            modifier = Modifier.width(66.dp),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (isHeroTeam) AccentLime else Color(0xFFE2E8F0),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        for (i in 1..maxCols) {
            val valStr = if (i <= innings.size) "${innings[i - 1]}" else "0"
            val isActive = i == curInning
            Text(
                text = valStr,
                modifier = Modifier.weight(1f),
                fontSize = 10.sp,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = if (isActive) FontWeight.Black else FontWeight.Medium,
                color = if (isActive) AccentGold else TextPrimary,
                textAlign = TextAlign.Center
            )
        }
        Text("$r", Modifier.width(18.dp), fontSize = 11.sp, fontWeight = FontWeight.Black, color = AccentGold, textAlign = TextAlign.Center, fontFamily = JetBrainsMonoFamily)
        Text("$h", Modifier.width(18.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center, fontFamily = JetBrainsMonoFamily)
        Text("$e", Modifier.width(18.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextSecondary, textAlign = TextAlign.Center, fontFamily = JetBrainsMonoFamily)
        Text("$b", Modifier.width(18.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextSecondary, textAlign = TextAlign.Center, fontFamily = JetBrainsMonoFamily)
    }
}

@Composable
internal fun PreviousBatterStrip(sim: MatchSimState) {
    val activeName = if (!sim.isBottom) {
        sim.awayLineup.getOrNull(sim.awayBatterIdx % maxOf(1, sim.awayLineup.size))?.name ?: sim.oppTeam
    } else {
        sim.homeLineup.getOrNull(sim.homeBatterIdx % maxOf(1, sim.homeLineup.size))?.name ?: sim.myTeam
    }
    Surface(
        color = Color(0xFF0C101A),
        shape = RoundedCornerShape(7.dp),
        border = BorderStroke(1.dp, Color(0xFF1E293B)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("최근", fontSize = 10.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                if (sim.recentPills.isEmpty()) {
                    PlayBadgePill(PlateHistoryPill("플레이볼 대기", ""))
                } else {
                    sim.recentPills.forEach { PlayBadgePill(it) }
                }
            }
            Spacer(Modifier.width(6.dp))
            Text(
                text = "${sim.inning}회${if (sim.isBottom) "말" else "초"} $activeName",
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

@Composable
internal fun PlayBadgePill(pill: PlateHistoryPill) {
    val (bg, fg) = when (pill.type) {
        "hr" -> AccentGold to Color.Black
        "hit" -> Color(0xFF22C55E) to Color.Black
        "bb" -> Color(0xFF3B82F6) to Color.White
        else -> Color(0xFF1E293B) to Color(0xFFCBD5E1)
    }
    Surface(color = bg, shape = RoundedCornerShape(4.dp)) {
        Text(
            text = pill.label,
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            color = fg,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp),
            maxLines = 1
        )
    }
}

@Composable
internal fun WinProbabilityAndBsoHud(sim: MatchSimState) {
    val awayWinPct = (50 + (sim.oppScore - sim.myScore) * 11 + (sim.oppTeamOvr - sim.myTeamOvr) / 2).coerceIn(4, 96)
    val homeWinPct = 100 - awayWinPct

    Surface(
        color = Color(0xFF0B0F19),
        shape = RoundedCornerShape(9.dp),
        border = BorderStroke(1.dp, Color(0xFF1E293B)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.width(88.dp), horizontalAlignment = Alignment.Start) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    ClubLogoBadge(teamName = sim.oppTeam, size = 18.dp)
                    Text(sim.oppTeam, fontSize = 10.sp, color = TextSecondary, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text("${sim.oppScore}", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color.White, fontFamily = JetBrainsMonoFamily)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(2) { i ->
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (i < sim.outs) Color(0xFFEF4444) else Color(0xFF334155))
                        )
                    }
                    Text("${sim.outs}OUT", fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                }
            }

            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text("$awayWinPct%", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = AccentCyan)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0xFF334155))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(awayWinPct / 100f)
                                .background(AccentCyan)
                        )
                    }
                    Text("$homeWinPct%", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = AccentLime)
                }
                Spacer(Modifier.height(3.dp))
                Text("${sim.inning}회${if (sim.isBottom) "말" else "초"}", fontSize = 11.sp, fontWeight = FontWeight.Black, color = AccentGold)
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        HudLedRow("B", sim.balls, 3, Color(0xFF22C55E))
                        HudLedRow("S", sim.strikes, 2, AccentGold)
                        HudLedRow("O", sim.outs, 2, Color(0xFFEF4444))
                    }
                    MiniDiamondGraphic(sim.bases)
                }
            }

            Column(modifier = Modifier.width(88.dp), horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(sim.myTeam, fontSize = 10.sp, color = AccentLime, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                    ClubLogoBadge(teamName = sim.myTeam, size = 18.dp)
                }
                Text("${sim.myScore}", fontSize = 24.sp, fontWeight = FontWeight.Black, color = AccentLime, fontFamily = JetBrainsMonoFamily)
                Text(
                    text = sim.lastPlayBanner,
                    fontSize = 9.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HudLedRow(label: String, count: Int, maxDots: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.5.dp)) {
        Text(label, fontSize = 9.sp, fontWeight = FontWeight.Black, color = color, modifier = Modifier.width(9.dp))
        repeat(maxDots) { idx ->
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (idx < count) color else Color(0xFF282D3A))
            )
        }
    }
}

@Composable
private fun MiniDiamondGraphic(bases: List<Boolean>) {
    Canvas(modifier = Modifier.size(width = 44.dp, height = 34.dp)) {
        val bSize = 9.dp.toPx()
        fun drawDiamondBase(cx: Float, cy: Float, active: Boolean) {
            rotate(degrees = 45f, pivot = Offset(cx, cy)) {
                if (active) {
                    drawRect(color = AccentGold, topLeft = Offset(cx - bSize / 2, cy - bSize / 2), size = Size(bSize, bSize))
                } else {
                    drawRect(
                        color = Color(0xFF64748B),
                        topLeft = Offset(cx - bSize / 2, cy - bSize / 2),
                        size = Size(bSize, bSize),
                        style = Stroke(width = 1.6.dp.toPx())
                    )
                }
            }
        }
        drawDiamondBase(size.width * 0.50f, size.height * 0.22f, bases.getOrElse(1) { false }) // 2B
        drawDiamondBase(size.width * 0.22f, size.height * 0.62f, bases.getOrElse(2) { false }) // 3B
        drawDiamondBase(size.width * 0.78f, size.height * 0.62f, bases.getOrElse(0) { false }) // 1B
    }
}

@Composable
internal fun MatchLineupSplitPanel(
    sim: MatchSimState,
    modifier: Modifier = Modifier.fillMaxSize()
) {
    Surface(
        color = Color(0xFF090D16),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, Color(0xFF1E293B)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LineupColumn(
                title = sim.oppTeam,
                lineup = sim.awayLineup,
                activeIdx = if (!sim.isBottom) sim.awayBatterIdx else -1,
                modifier = Modifier.weight(1f)
            )
            LineupColumn(
                title = sim.myTeam,
                lineup = sim.homeLineup,
                activeIdx = if (sim.isBottom) sim.homeBatterIdx else -1,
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
    modifier: Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = title,
            fontSize = 10.sp,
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
                lp.lastTag in listOf("안타", "2루타") -> Color(0xFF22C55E) to Color.Black
                lp.lastTag == "볼넷" -> Color(0xFF3B82F6) to Color.White
                else -> Color(0xFF1E293B) to Color(0xFF94A3B8)
            }
            Surface(
                color = when {
                    isActive -> Color(0x2222C55E)
                    lp.isHero -> Color(0x14B4F51E)
                    else -> Color.Transparent
                },
                shape = RoundedCornerShape(4.dp),
                border = if (isActive) BorderStroke(1.dp, Color(0xFF22C55E)) else null
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(color = tagBg.first, shape = RoundedCornerShape(3.dp)) {
                        Text(
                            text = lp.lastTag,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = tagBg.second,
                            modifier = Modifier.widthIn(min = 24.dp).padding(horizontal = 3.dp, vertical = 1.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                    Text(
                        text = "${lp.pos} ${lp.name}",
                        fontSize = 9.5.sp,
                        fontWeight = if (lp.isHero || isActive) FontWeight.ExtraBold else FontWeight.Medium,
                        color = if (lp.isHero) AccentLime else Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                    )
                    Text(
                        text = String.format(Locale.US, "%.3f", lp.avg),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentGold,
                        fontFamily = JetBrainsMonoFamily
                    )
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
    onSkipToEnd: () -> Unit,
    onPitchClick: () -> Unit,
    onAtBatClick: () -> Unit
) {
    Surface(
        color = Color(0xFF0B0F19),
        shape = RoundedCornerShape(7.dp),
        border = BorderStroke(1.dp, Color(0xFF1E293B)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("내 기록", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color(0xFF22C55E))
                if (sim.myTodayBadges.isEmpty()) {
                    Text("타석 대기중", fontSize = 10.sp, color = TextSecondary)
                } else {
                    sim.myTodayBadges.forEach { PlayBadgePill(it) }
                }
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (isBatter) "${sim.hero.ab}타수 ${sim.hero.hits}안타" else "${sim.hero.ipOuts / 3}.${sim.hero.ipOuts % 3}이닝 ${sim.hero.so}K",
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                fontFamily = JetBrainsMonoFamily
            )
        }
    }
    Spacer(Modifier.height(6.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        listOf(1, 2, 5).forEach { spd ->
            SecondaryDarkButton(
                text = "x$spd",
                active = sim.autoPlay && simSpeed == spd,
                enabled = !sim.finished,
                modifier = Modifier.weight(1f).testTag("speed_${spd}_button"),
                onClick = { onSetSpeed(spd) }
            )
        }
        SecondaryDarkButton(
            text = if (sim.autoPlay) "||" else "▶",
            active = !sim.autoPlay,
            enabled = !sim.finished,
            modifier = Modifier.weight(1f).testTag("auto_play_button"),
            onClick = onToggleAutoPlay
        )
        SecondaryDarkButton(
            text = "SKIP",
            enabled = !sim.finished,
            modifier = Modifier.weight(1.1f).testTag("skip_match_button"),
            onClick = onSkipToEnd
        )
    }
    Spacer(Modifier.height(5.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        SecondaryDarkButton(
            text = "⚾ 1구 투구",
            enabled = !sim.finished,
            modifier = Modifier.weight(1f).testTag("pitch_button"),
            onClick = onPitchClick
        )
        SecondaryDarkButton(
            text = "⚡ 1타석 진행",
            enabled = !sim.finished,
            modifier = Modifier.weight(1f).testTag("at_bat_button"),
            onClick = onAtBatClick
        )
    }
}
