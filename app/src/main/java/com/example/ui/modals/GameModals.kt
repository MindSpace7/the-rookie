package com.example.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.*
import com.example.engine.BaseballEngine
import com.example.engine.MatchEngine
import com.example.ui.components.*
import com.example.ui.theme.*
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun MatchSimulationModal(
    state: GameState,
    sim: MatchSimState,
    simSpeed: Int,
    onPitchClick: () -> Unit,
    onAtBatClick: () -> Unit,
    onManualPlay: (String) -> Unit,
    onToggleAutoPlay: () -> Unit,
    onSetSpeed: (Int) -> Unit,
    onSkipToEnd: () -> Unit,
    onClose: () -> Unit
) {
    val logListState = rememberLazyListState()
    LaunchedEffect(sim.logs.size) {
        if (sim.logs.isNotEmpty()) {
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

                    val effConVal = remember(state.stats, state.equippedItems, state.skills) {
                        BaseballEngine.getEffectiveStat(state, "contact")
                    }
                    val effPowVal = remember(state.stats, state.equippedItems, state.skills) {
                        BaseballEngine.getEffectiveStat(state, "power")
                    }
                    val statBonusPct = ((effConVal * 0.5 + effPowVal * 0.5 - 20.0) * 0.45).roundToInt().coerceAtLeast(0)

                    Surface(
                        color = Color(0xFF151922),
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, Color(0x44EAB308)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(7.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isHeroBatterNow) "BATTER · 내 타석" else "BATTER · 타석 타자",
                                    fontSize = 9.sp,
                                    color = AccentGold,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Surface(
                                    color = Color(0x28B4F51E),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = "보정 +${statBonusPct}%",
                                        fontSize = 8.sp,
                                        color = AccentLime,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                text = curBatter?.let {
                                    val prefix = if (it.isHero) "#${state.player.jerseyNumber} " else ""
                                    "$prefix${it.name} (${it.pos})"
                                } ?: "#${state.player.jerseyNumber} ${state.player.name} (${state.player.pos})",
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
                        isHeroPitchingNow -> "#${state.player.jerseyNumber} ${state.player.name} (마운드)"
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
                    val staminaPct = (100 - (displayPitches * 0.85).roundToInt()).coerceIn(10, 100)
                    val pitcherStatLine = "${speedKmh}km · ${displayIpOuts / 3}.${displayIpOuts % 3}IP · ${displayPitches}구(${staminaPct}%) · ${displaySo}K"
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
                Spacer(Modifier.height(5.dp))

                // 4.5. v10 실시간 수동 작전 지시 & 구종·코스 볼배합 박스
                if (!sim.finished) {
                    val activePitchCount = if (!sim.isBottom && state.player.role == "pitcher") {
                        sim.hero.pitches
                    } else if (!sim.isBottom) {
                        sim.myStaffPitches
                    } else {
                        sim.oppPitcherPitches
                    }
                    val fatiguePenPct = (MatchEngine.getPitcherFatiguePenalty(activePitchCount) * 100).roundToInt()
                    val (fatigueLabel, fatigueColor) = when {
                        activePitchCount > 95 -> "피로 위험 -${fatiguePenPct}%" to AccentRed
                        activePitchCount > 75 -> "피로 주의 -${fatiguePenPct}%" to AccentGold
                        else -> "피로도 정상" to TextSecondary
                    }

                    Surface(
                        color = Color(0xFF111827),
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, Color(0x5538BDF8)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "⚡ 타석 작전 & 마운드 구종·코스 볼배합",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AccentCyan,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = fatigueLabel,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = fatigueColor,
                                    modifier = Modifier.testTag("pitcher_fatigue_badge")
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val actions = listOf(
                                    Triple("💥 강공", "power", "manual_play_power"),
                                    Triple("🎯 컨택", "contact", "manual_play_contact"),
                                    Triple("🔥 하이볼", "fastball", "manual_play_fastball"),
                                    Triple("🌀 슬라", "slider", "manual_play_slider")
                                )
                                actions.forEach { (label, key, tag) ->
                                    OutlinedButton(
                                        onClick = { onManualPlay(key) },
                                        enabled = !sim.finished,
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag(tag),
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, Color(0xFF32384B)),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = Color(0xFF222634),
                                            contentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 3.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(5.dp))
                }

                // 5. v8 Unified Broadcast View: Field Canvas + Both Starting Lineups + Live Play Log (No tab switching)
                Column(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    MatchFieldCanvas(
                        bases = sim.bases,
                        ballAnimActive = sim.ballAnimActive,
                        ballAnimType = sim.ballAnimType,
                        animTriggerKey = sim.logs.size + sim.balls + sim.strikes,
                        modifier = Modifier.fillMaxWidth().height(92.dp)
                    )
                    MatchLineupSplitPanel(
                        sim = sim,
                        modifier = Modifier.fillMaxWidth().weight(1.05f)
                    )
                    Surface(
                        color = Color(0xFF0B0D11),
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, BorderColor),
                        modifier = Modifier.fillMaxWidth().weight(0.95f)
                    ) {
                        LazyColumn(
                            state = logListState,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            items(sim.logs) { line ->
                                val col = when (line.kind) {
                                    "hero-event" -> AccentLime
                                    "score-event" -> AccentGold
                                    else -> TextPrimary
                                }
                                Text(
                                    text = line.text,
                                    fontSize = 11.sp,
                                    color = col,
                                    fontWeight = if (line.kind.isNotEmpty()) FontWeight.Bold else FontWeight.Normal,
                                    lineHeight = 14.sp
                                )
                                HorizontalDivider(color = Color(0xFF1D212B))
                            }
                        }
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
    onCreatePlayer: (name: String, role: String, pos: String, school: String, trait: String, jerseyNumber: Int) -> Unit,
    onDeleteCharacterClick: () -> Unit = {}
) {
    var name by remember { mutableStateOf("이제한") }
    var jerseyInput by remember { mutableStateOf("7") }
    var role by remember { mutableStateOf("batter") }
    var pos by remember { mutableStateOf("1B") }
    var school by remember { mutableStateOf("RANDOM") }
    var trait by remember { mutableStateOf("balanced") }
    var statSeed by remember { mutableIntStateOf(1) }

    val posList = if (role == "batter") GameCatalog.BATTER_POSITIONS else GameCatalog.PITCHER_POSITIONS
    val previewStats = remember(role, trait, statSeed) {
        val rng = kotlin.random.Random(statSeed * 997 + role.hashCode() * 31 + trait.hashCode())
        val base = if (role == "batter") {
            listOf("컨택", "파워", "선구안", "주력", "수비범위", "어깨")
        } else {
            listOf("구속", "제구", "변화구", "체력", "탈삼진", "멘탈")
        }
        base.mapIndexed { idx, label ->
            val bonus = when {
                trait == "power" && idx in listOf(1, 0) -> 6
                trait == "speed" && idx in listOf(3, 4) -> 6
                trait == "control" && idx in listOf(1, 2) -> 6
                trait == "stamina" && idx in listOf(3, 5) -> 6
                else -> 2
            }
            label to (46 + bonus + rng.nextInt(0, 14)).coerceIn(40, 68)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xF5070A10)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .imePadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("CHARACTER SLOTS & NEW HERO", fontSize = 10.sp, color = AccentLime, fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = "캐릭터 슬롯 & 신규 생성",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = onDeleteCharacterClick,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, AccentRed.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color(0xFF281216),
                                contentColor = AccentRed
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 36.dp).testTag("create_player_top_delete")
                        ) {
                            Text("🗑️ 삭제", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        Button(
                            onClick = {
                                val jerseyNum = jerseyInput.toIntOrNull()?.coerceIn(1, 99) ?: 7
                                onCreatePlayer(name, role, pos, school, trait, jerseyNum)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentLime, contentColor = BgMain),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 36.dp).testTag("create_player_top_confirm")
                        ) {
                            Text("✅ 생성 수락", fontSize = 11.sp, fontWeight = FontWeight.Black, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, BorderColor),
                            contentPadding = PaddingValues(horizontal = 9.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 36.dp)
                        ) {
                            Text("닫기", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
                HorizontalDivider(color = BorderColor)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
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
                                                    text = "#${slot.jerseyNumber} ${slot.name} (${slot.pos} · OVR ${slot.ovr})",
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1.8f)) {
                                Text("선수 이름", fontSize = 12.sp, color = TextSecondary)
                                Spacer(Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { if (it.length <= 10) name = it },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("create_name_input"),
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text("등번호 (1~99)", fontSize = 12.sp, color = TextSecondary)
                                Spacer(Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = jerseyInput,
                                    onValueChange = { input ->
                                        val digits = input.filter { it.isDigit() }.take(2)
                                        jerseyInput = digits
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    placeholder = { Text("7", color = TextMuted) },
                                    modifier = Modifier.fillMaxWidth().testTag("create_jersey_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color(0xFF0D0F14),
                                        unfocusedContainerColor = Color(0xFF0D0F14),
                                        focusedBorderColor = AccentLime,
                                        unfocusedBorderColor = BorderColor,
                                        focusedTextColor = AccentGold,
                                        unfocusedTextColor = AccentGold
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                )
                            }
                        }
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
                        Text("출신 고교 (v13 랜덤 배정 지원)", fontSize = 12.sp, color = TextSecondary)
                        Spacer(Modifier.height(6.dp))
                        SecondaryDarkButton(
                            text = "🎲 전국 12개 명문고 무작위(랜덤) 자동 배정",
                            active = school == "RANDOM",
                            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp).testTag("create_school_random")
                        ) {
                            school = "RANDOM"
                        }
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

                    // v14 Randomizer Controls & Live 6-Stat Preview Grid
                    SectionBox(borderColor = AccentCyan.copy(alpha = 0.6f)) {
                        Text("🎲 빠른 랜덤 설정 & 초기 능력치 미리보기", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = AccentCyan)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SecondaryDarkButton(
                                text = "🎲 학교 랜덤",
                                modifier = Modifier.weight(1f).testTag("create_school_random_btn")
                            ) {
                                val picked = GameCatalog.SCHOOLS.random()
                                school = picked.first
                            }
                            SecondaryDarkButton(
                                text = "🎲 포지션·특성",
                                modifier = Modifier.weight(1.1f).testTag("create_pos_trait_random_btn")
                            ) {
                                val nextRole = if (kotlin.random.Random.nextBoolean()) "batter" else "pitcher"
                                role = nextRole
                                val pList = if (nextRole == "batter") GameCatalog.BATTER_POSITIONS else GameCatalog.PITCHER_POSITIONS
                                pos = pList.random().first
                                trait = GameCatalog.TRAIT_ORIGINS.random().first
                                statSeed += 1
                            }
                            SecondaryDarkButton(
                                text = "🎲 능력치",
                                modifier = Modifier.weight(0.9f).testTag("create_stats_random_btn")
                            ) {
                                statSeed += 1
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Column(
                            modifier = Modifier.fillMaxWidth().testTag("create_stats_preview"),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            previewStats.chunked(3).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    rowItems.forEach { (label, valNum) ->
                                        Surface(
                                            color = Color(0xFF0D111A),
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, BorderColor),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(vertical = 6.dp, horizontal = 8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(label, fontSize = 9.5.sp, color = TextSecondary)
                                                Text(
                                                    text = "$valNum",
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Black,
                                                    fontFamily = JetBrainsMonoFamily,
                                                    color = if (valNum >= 60) AccentLime else Color.White
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Dedicated Sticky Footer (always visible on mobile)
                HorizontalDivider(color = BorderColor)
                Surface(color = Color(0xFF0E131D)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SecondaryDarkButton(
                            text = "취소",
                            modifier = Modifier.weight(0.75f),
                            onClick = onDismiss
                        )
                        PrimaryLimeButton(
                            text = "✅ 캐릭터 생성 수락",
                            modifier = Modifier.weight(1.5f).testTag("create_player_confirm"),
                            onClick = {
                                val jerseyNum = jerseyInput.toIntOrNull()?.coerceIn(1, 99) ?: 7
                                onCreatePlayer(name, role, pos, school, trait, jerseyNum)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DeleteCharacterConfirmModal(
    playerName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = Color(0xFF10141D),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, AccentRed.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "🗑️ 캐릭터 삭제 확인",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = AccentRed
                )
                Text(
                    text = "'$playerName' 캐릭터 슬롯과 모든 커리어 기록을 영구적으로 삭제하시겠습니까?\n삭제된 데이터는 복구할 수 없습니다.",
                    fontSize = 12.5.sp,
                    color = TextPrimary,
                    lineHeight = 18.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SecondaryDarkButton(
                        text = "취소",
                        modifier = Modifier
                            .weight(1f)
                            .testTag("delete_character_cancel_button"),
                        onClick = onDismiss
                    )
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentRed,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("delete_character_confirm_button")
                    ) {
                        Text(
                            text = "영구 삭제",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

