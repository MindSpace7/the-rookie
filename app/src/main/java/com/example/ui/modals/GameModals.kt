package com.example.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.*
import com.example.engine.BaseballEngine
import com.example.ui.components.*
import com.example.ui.theme.*
import java.util.Locale
import kotlin.math.roundToInt

private enum class MatchDeckTab { BROADCAST, LINEUPS }

@Composable
fun MatchSimulationModal(
    state: GameState,
    sim: MatchSimState,
    simSpeed: Int,
    onPitchClick: () -> Unit,
    onAtBatClick: () -> Unit,
    onToggleAutoPlay: () -> Unit,
    onSetSpeed: (Int) -> Unit,
    onSkipToEnd: () -> Unit,
    onClose: () -> Unit
) {
    var deckTab by remember { mutableStateOf(MatchDeckTab.BROADCAST) }
    val logListState = rememberLazyListState()
    LaunchedEffect(sim.logs.size) {
        if (sim.logs.isNotEmpty() && deckTab == MatchDeckTab.BROADCAST) {
            logListState.animateScrollToItem(sim.logs.lastIndex)
        }
    }

    Dialog(
        onDismissRequest = { if (sim.finished) onClose() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xEB050608)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .padding(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(sim.leagueName, fontSize = 10.sp, color = AccentLime, fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = "${sim.oppTeam} vs ${sim.myTeam}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        color = Color(0xFF151922),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, BorderColor)
                    ) {
                        Text(
                            text = "동기부여 ${state.resources.motivation}% · 컨디션 ${state.resources.condition}%",
                            fontSize = 9.5.sp,
                            color = AccentCyan,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))

                // 1. 9-Inning Linescore Table (R H E B)
                InningLinescoreTable(sim)
                Spacer(Modifier.height(5.dp))

                // 2. Previous Batter & Recent Result Strip
                PreviousBatterStrip(sim)
                Spacer(Modifier.height(5.dp))

                // 3. Broadcast Live Score + Win Probability + BSO + Diamond Runners
                WinProbabilityAndBsoHud(sim)
                Spacer(Modifier.height(6.dp))

                // 4. Split BATTER vs PITCHER Matchup HUD
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val s = state.seasonStats
                    val seasonAvg = if (s.ab > 0) String.format(Locale.US, "%.3f", s.hits.toDouble() / s.ab) else ".000"
                    val conVal = state.stats["contact"] ?: 50
                    val powVal = state.stats["power"] ?: 50
                    val velVal = state.stats["velocity"] ?: 50
                    val h = sim.hero
                    val curBatter = if (!sim.isBottom) {
                        sim.awayLineup.getOrNull(sim.awayBatterIdx % maxOf(1, sim.awayLineup.size))
                    } else {
                        sim.homeLineup.getOrNull(sim.homeBatterIdx % maxOf(1, sim.homeLineup.size))
                    }
                    val isHeroBatterNow = curBatter?.isHero == true && state.player.role == "batter"
                    val batterConPow = if (isHeroBatterNow) {
                        "$conVal/$powVal"
                    } else {
                        val base = if (!sim.isBottom) sim.oppTeamOvr else sim.myTeamOvr
                        "${(base + 4).coerceIn(35, 95)}/${(base + 1).coerceIn(32, 95)}"
                    }

                    Surface(
                        color = Color(0xFF151922),
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, Color(0x44EAB308)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(7.dp)) {
                            Text(
                                text = if (isHeroBatterNow) "BATTER · 내 타석" else "BATTER · 타석 타자",
                                fontSize = 9.sp,
                                color = AccentGold,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = curBatter?.let { "${it.name} (${it.pos})" } ?: "${state.player.name} (${state.player.pos})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isHeroBatterNow) AccentLime else Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "타율 ${curBatter?.let { String.format(Locale.US, "%.3f", it.avg) } ?: seasonAvg} · 컨/파 $batterConPow",
                                fontSize = 9.5.sp,
                                color = TextSecondary,
                                fontFamily = JetBrainsMonoFamily
                            )
                            Text(
                                text = sim.batterLog,
                                fontSize = 9.5.sp,
                                color = Color(0xFFFEF08A),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    val isHeroPitchingNow = !sim.isBottom && state.player.role == "pitcher"
                    val pitcherTitle = when {
                        isHeroPitchingNow -> "${state.player.name} (마운드)"
                        !sim.isBottom -> "${sim.myTeam} 투수진"
                        else -> sim.oppPitcherName
                    }
                    val speedKmh = when {
                        isHeroPitchingNow -> (126 + velVal * 0.35).roundToInt()
                        !sim.isBottom -> (128 + sim.myTeamOvr * 0.28).roundToInt()
                        else -> (128 + sim.oppPitcherVel * 0.28).roundToInt()
                    }
                    val displayIpOuts = when {
                        isHeroPitchingNow -> h.ipOuts
                        !sim.isBottom -> sim.myStaffOuts
                        else -> sim.oppPitcherOuts
                    }
                    val displayPitches = when {
                        isHeroPitchingNow -> h.pitches
                        !sim.isBottom -> sim.myStaffPitches
                        else -> sim.oppPitcherPitches
                    }
                    val displaySo = when {
                        isHeroPitchingNow -> h.so
                        !sim.isBottom -> sim.myStaffSo
                        else -> sim.oppPitcherSo
                    }
                    val pitcherStatLine = "${speedKmh}km · ${displayIpOuts / 3}.${displayIpOuts % 3}IP · ${displayPitches}구 · ${displaySo}K"
                    Surface(
                        color = Color(0xFF151922),
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, Color(0x4438BDF8)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(7.dp)) {
                            Text(
                                text = if (isHeroPitchingNow) "PITCHER · 내 투구" else "PITCHER · 마운드",
                                fontSize = 9.sp,
                                color = AccentCyan,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = pitcherTitle,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isHeroPitchingNow) AccentLime else Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = pitcherStatLine,
                                fontSize = 9.5.sp,
                                color = TextSecondary,
                                fontFamily = JetBrainsMonoFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = sim.pitcherLog,
                                fontSize = 9.5.sp,
                                color = Color(0xFFBAE6FD),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))

                // 5. Streamlined 2-View Switcher: [실전 중계 (타자·피처)] | [양팀 선발 타순]
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChipPill("📡 실전 중계 (타자·피처)", deckTab == MatchDeckTab.BROADCAST, Modifier.weight(1f)) {
                        deckTab = MatchDeckTab.BROADCAST
                    }
                    FilterChipPill("📋 양팀 선발 타순", deckTab == MatchDeckTab.LINEUPS, Modifier.weight(1f)) {
                        deckTab = MatchDeckTab.LINEUPS
                    }
                }
                Spacer(Modifier.height(6.dp))

                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    when (deckTab) {
                        MatchDeckTab.BROADCAST -> {
                            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                MatchFieldCanvas(
                                    bases = sim.bases,
                                    ballAnimActive = sim.ballAnimActive,
                                    ballAnimType = sim.ballAnimType,
                                    animTriggerKey = sim.logs.size + sim.balls + sim.strikes,
                                    modifier = Modifier.height(136.dp)
                                )
                                Surface(
                                    color = Color(0xFF0B0D11),
                                    shape = RoundedCornerShape(9.dp),
                                    border = BorderStroke(1.dp, BorderColor),
                                    modifier = Modifier.fillMaxWidth().weight(1f)
                                ) {
                                    LazyColumn(
                                        state = logListState,
                                        contentPadding = PaddingValues(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        items(sim.logs) { line ->
                                            val col = when (line.kind) {
                                                "hero-event" -> AccentLime
                                                "score-event" -> AccentGold
                                                else -> TextPrimary
                                            }
                                            Text(
                                                text = line.text,
                                                fontSize = 11.5.sp,
                                                color = col,
                                                fontWeight = if (line.kind.isNotEmpty()) FontWeight.Bold else FontWeight.Normal,
                                                lineHeight = 15.sp
                                            )
                                            HorizontalDivider(color = Color(0xFF1D212B))
                                        }
                                    }
                                }
                            }
                        }
                        MatchDeckTab.LINEUPS -> MatchLineupSplitPanel(sim)
                    }
                }

                Spacer(Modifier.height(6.dp))

                // 6. Finish Footer OR Broadcast Controls
                if (sim.finished) {
                    val resultWord = when {
                        sim.myScore > sim.oppScore -> "승리"
                        sim.myScore == sim.oppScore -> "무승부"
                        else -> "패배"
                    }
                    Surface(
                        color = Color(0xFF161B24),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, AccentLime),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("경기 결과 정산 ($resultWord)", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = AccentLime)
                            Spacer(Modifier.height(4.dp))
                            Text("• 개인 성적: ${sim.summaryStr}", fontSize = 11.5.sp, color = Color(0xFFE5E7EB))
                            Text(
                                text = "• 획득 경험치: +${sim.expGained} EXP ${if (sim.raisedStats.isNotEmpty()) "(상승: ${sim.raisedStats.joinToString(", ")})" else ""}",
                                fontSize = 11.5.sp,
                                color = Color(0xFFE5E7EB)
                            )
                            if (sim.matchPay > 0L) {
                                Text("• 경기 승리/출전 수당: +${GameCatalog.formatNumber(sim.matchPay)}원", fontSize = 11.5.sp, color = AccentGold)
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    PrimaryLimeButton(
                        text = "경기 종료 및 복귀",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onClose
                    )
                } else {
                    MyRecordAndSpeedControls(
                        sim = sim,
                        simSpeed = simSpeed,
                        isBatter = state.player.role == "batter",
                        onSetSpeed = onSetSpeed,
                        onToggleAutoPlay = onToggleAutoPlay,
                        onSkipToEnd = onSkipToEnd,
                        onPitchClick = onPitchClick,
                        onAtBatClick = onAtBatClick
                    )
                }
            }
        }
    }
}

@Composable
fun CreatePlayerModal(
    characterSlots: List<CharacterSlot>,
    activeSlotId: String,
    onSelectSlot: (String) -> Unit,
    onDismiss: () -> Unit,
    onCreatePlayer: (name: String, role: String, pos: String, school: String, trait: String) -> Unit
) {
    var name by remember { mutableStateOf("이제한") }
    var role by remember { mutableStateOf("batter") }
    var pos by remember { mutableStateOf("1B") }
    var school by remember { mutableStateOf("덕상고") }
    var trait by remember { mutableStateOf("balanced") }

    val posList = if (role == "batter") GameCatalog.BATTER_POSITIONS else GameCatalog.PITCHER_POSITIONS

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xEB050608)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("CHARACTER SLOTS & NEW HERO", fontSize = 11.sp, color = AccentLime, fontWeight = FontWeight.ExtraBold)
                        Text("캐릭터 슬롯 전환 & 신규 생성", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }
                    SecondaryDarkButton("닫기", onClick = onDismiss)
                }
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = BorderColor)
                Spacer(Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (characterSlots.isNotEmpty()) {
                        SectionBox(borderColor = AccentCyan) {
                            Text("저장된 캐릭터 슬롯 (${characterSlots.size})", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = AccentCyan)
                            Spacer(Modifier.height(6.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                characterSlots.forEach { slot ->
                                    val isCurrent = slot.slotId == activeSlotId
                                    Surface(
                                        color = if (isCurrent) Color(0xFF1A2412) else Color(0xFF0E131D),
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, if (isCurrent) AccentLime else BorderColor)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 7.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${slot.name} (${slot.pos} · OVR ${slot.ovr})",
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (isCurrent) AccentLime else Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${slot.team} · ${slot.leagueName}",
                                                    fontSize = 10.sp,
                                                    color = TextSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            SecondaryDarkButton(
                                                text = if (isCurrent) "플레이중" else "선택",
                                                active = isCurrent,
                                                enabled = !isCurrent,
                                                onClick = { onSelectSlot(slot.slotId) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    SectionBox {
                        Text("선수 이름", fontSize = 12.sp, color = TextSecondary)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = name,
                            onValueChange = { if (it.length <= 10) name = it },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFF0D0F14),
                                unfocusedContainerColor = Color(0xFF0D0F14),
                                focusedBorderColor = AccentLime,
                                unfocusedBorderColor = BorderColor,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }

                    SectionBox {
                        Text("포지션 유형", fontSize = 12.sp, color = TextSecondary)
                        Spacer(Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SecondaryDarkButton("타자 (야수)", active = role == "batter", modifier = Modifier.weight(1f)) {
                                role = "batter"
                                pos = GameCatalog.BATTER_POSITIONS.first().first
                            }
                            SecondaryDarkButton("투수", active = role == "pitcher", modifier = Modifier.weight(1f)) {
                                role = "pitcher"
                                pos = GameCatalog.PITCHER_POSITIONS.first().first
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Text("세부 포지션 / 투구폼", fontSize = 12.sp, color = TextSecondary)
                        Spacer(Modifier.height(6.dp))
                        posList.chunked(2).forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                row.forEach { (code, label) ->
                                    SecondaryDarkButton(label, active = pos == code, modifier = Modifier.weight(1f)) {
                                        pos = code
                                    }
                                }
                            }
                        }
                    }

                    SectionBox {
                        Text("출신 고교", fontSize = 12.sp, color = TextSecondary)
                        Spacer(Modifier.height(6.dp))
                        GameCatalog.SCHOOLS.chunked(2).forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                row.forEach { (code, label) ->
                                    SecondaryDarkButton(label, active = school == code, modifier = Modifier.weight(1f)) {
                                        school = code
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Text("유망주 배경", fontSize = 12.sp, color = TextSecondary)
                        Spacer(Modifier.height(6.dp))
                        GameCatalog.TRAIT_ORIGINS.forEach { (code, label) ->
                            SecondaryDarkButton(
                                text = label,
                                active = trait == code,
                                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                            ) {
                                trait = code
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                PrimaryLimeButton(
                    text = "✅ 캐릭터 생성 수락 (고교 1학년 시작)",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onCreatePlayer(name, role, pos, school, trait) }
                )
            }
        }
    }
}
