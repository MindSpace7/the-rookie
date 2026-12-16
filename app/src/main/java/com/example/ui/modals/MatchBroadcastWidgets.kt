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
import com.example.ui.theme.*
import java.util.Locale

@Composable
internal fun InningLinescoreTable(sim: MatchSimState) {
    val maxCols = maxOf(9, sim.awayInnings.size, sim.homeInnings.size).coerceAtMost(12)
    Surface(
        color = Color(0xFF0B0F19),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, Color(0xFF1E293B)),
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
        "bb" -> Color(0xFF3B82F6) to Color.White
        else -> Color(0xFF1E293B) to Color(0xFFCBD5E1)
    }
    Surface(color = bg, shape = RoundedCornerShape(4.dp)) {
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
internal fun WinProbabilityAndBsoHud(sim: MatchSimState) {
    val awayWinPct = (50 + (sim.oppScore - sim.myScore) * 11 + (sim.oppTeamOvr - sim.myTeamOvr) / 2).coerceIn(4, 96)
    val homeWinPct = 100 - awayWinPct
    val numStyle = androidx.compose.ui.text.TextStyle(
        fontFamily = NumericFontFamily,
        fontFeatureSettings = "tnum"
    )

    Surface(
        color = Color(0xFF0B0F19),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, Color(0xFF1E293B)),
        modifier = Modifier.fillMaxWidth().testTag("win_prob_hud")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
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
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF334155))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(awayWinPct / 100f)
                                .background(AccentCyan)
                        )
                    }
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
    Canvas(modifier = Modifier.size(width = 38.dp, height = 28.dp)) {
        val bSize = 8.5.dp.toPx()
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

    Surface(
        color = Color(0xFF090D16),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, Color(0xFF1E293B)),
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
            Surface(
                color = when {
                    isActive -> Color(0x24A3E635)
                    lp.isHero -> Color(0x14B4F51E)
                    else -> Color.Transparent
                },
                shape = RoundedCornerShape(4.dp),
                border = if (isActive) BorderStroke(1.dp, Color(0xFFA3E635)) else null
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 3.dp, vertical = 1.5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(color = tagBg.first, shape = RoundedCornerShape(3.dp)) {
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
        Surface(
            color = if (isPitchingNow) Color(0x1A38BDF8) else Color(0xFF0E1422),
            shape = RoundedCornerShape(5.dp),
            border = BorderStroke(1.dp, if (isPitchingNow) AccentCyan.copy(alpha = 0.6f) else Color(0xFF1E293B)),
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

    Surface(
        color = Color(0xFF090D16),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, Color(0xFF1E293B)),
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
                Surface(
                    color = Color(0xFF131B2E),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, Color(0xFF23304A))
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
            Surface(
                color = Color(0xFF111827),
                shape = RoundedCornerShape(5.dp),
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
                        "score-event" -> Triple(Color(0x18FACC15), AccentGold, FontWeight.ExtraBold)
                        "hero-event" -> Triple(Color(0x1438BDF8), AccentCyan, FontWeight.Bold)
                        else -> Triple(Color.Transparent, Color(0xFFCBD5E1), FontWeight.Normal)
                    }
                    Surface(
                        color = bgColor,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.fillMaxWidth()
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
        Surface(
            color = Color(0xFF0B0F19),
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(1.dp, Color(0xFF1E293B)),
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
                    text = if (isBatter) "${sim.hero.ab}타수 ${sim.hero.hits}안타" else "${sim.hero.ipOuts / 3}.${sim.hero.ipOuts % 3}이닝 ${sim.hero.so}K",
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
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 44.dp),
        shape = RoundedCornerShape(8.dp),
        color = if (active) Color(0xFF1A2512) else Color(0xFF222634),
        border = BorderStroke(1.dp, if (active) AccentLime else Color(0xFF32384B))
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
