package com.example.ui.modals

import android.app.Activity
import android.view.WindowManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.*
import com.example.engine.BaseballEngine
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun MatchSimulationModal(
    state: GameState,
    sim: MatchSimState,
    simSpeed: Int,
    onToggleAutoPlay: () -> Unit,
    onSetSpeed: (Int) -> Unit,
    onSkipToEnd: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
    FullScreenModalOverlay(backgroundColor = Color(0xF5050608)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Compact Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f).padding(end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ClubLogoBadge(teamName = sim.oppTeam, size = 24.dp)
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(sim.leagueName, fontSize = 9.sp, lineHeight = 10.5.sp, color = AccentLime, fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = "${sim.oppTeam} vs ${sim.myTeam}",
                            fontSize = 12.5.sp,
                            lineHeight = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    ClubLogoBadge(teamName = sim.myTeam, size = 24.dp)
                }
                Surface3D(
                    cornerRadius = 7.dp,
                    topColor = Color(0xFF1A2233),
                    bottomColor = Color(0xFF0D1119),
                    borderColor = AccentCyan.copy(alpha = 0.55f),
                    lipDepth = 2.dp,
                    elevation = 3.dp
                ) {
                    Text(
                        text = "동기 ${state.resources.motivation}% · 컨디션 ${state.resources.condition}%",
                        fontSize = 8.5.sp,
                        fontFamily = NumericFontFamily,
                        color = AccentCyan,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            // Adaptive Broadcast Body (2x linescore & win prob/BSO + dual lineup/pitcher + live text broadcast right below pitcher)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 10.dp)
            ) {
                val isPitcherRole = state.player.role == "pitcher"
                val isCompactBody = maxHeight < 520.dp
                if (isCompactBody) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        InningLinescoreTable(sim)
                        WinProbabilityAndBsoHud(sim = sim, state = state)
                        MatchLineupSplitPanel(
                            sim = sim,
                            isPitcherRole = isPitcherRole,
                            modifier = Modifier.fillMaxWidth().heightIn(max = 235.dp)
                        )
                        TextBroadcastSection(
                            sim = sim,
                            isPitcherRole = isPitcherRole,
                            modifier = Modifier.fillMaxWidth().height(115.dp)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        InningLinescoreTable(sim)
                        WinProbabilityAndBsoHud(sim = sim, state = state)
                        MatchLineupSplitPanel(
                            sim = sim,
                            isPitcherRole = isPitcherRole,
                            modifier = Modifier.fillMaxWidth().heightIn(max = 265.dp)
                        )
                        TextBroadcastSection(
                            sim = sim,
                            isPitcherRole = isPitcherRole,
                            modifier = Modifier.fillMaxWidth().weight(1f)
                        )
                    }
                }
            }

            // Dedicated Sticky Footer (always pinned and visible above system navigation bar)
            HorizontalDivider(color = BorderColor, modifier = Modifier.padding(top = 4.dp))
            Surface3D(
                cornerRadius = 12.dp,
                topColor = Color(0xFF131926),
                bottomColor = Color(0xFF080B12),
                borderColor = BorderColor,
                lipColor = Color(0xFF04060A),
                lipDepth = 2.dp,
                elevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    if (sim.finished) {
                        val resultWord = when {
                            sim.myScore > sim.oppScore -> "승리"
                            sim.myScore == sim.oppScore -> "무승부"
                            else -> "패배"
                        }
                        Surface3D(
                            cornerRadius = 10.dp,
                            topColor = Color(0xFF1F2736),
                            bottomColor = Color(0xFF10141D),
                            borderColor = AccentLime,
                            lipColor = Color(0xFF476407),
                            lipDepth = 3.dp,
                            elevation = 6.dp,
                            metallicStitch = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("match_result_settlement_card")
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text("경기 결과 정산 ($resultWord)", fontSize = 11.5.sp, fontWeight = FontWeight.Black, color = AccentLime)
                                Spacer(Modifier.height(2.dp))
                                Text("• 개인 성적: ${sim.summaryStr}", fontSize = 10.5.sp, color = Color(0xFFE5E7EB))
                                Text(
                                    text = "• 획득 경험치: +${sim.expGained} EXP ${if (sim.raisedStats.isNotEmpty()) "(상승: ${sim.raisedStats.joinToString(", ")})" else ""}",
                                    fontSize = 10.5.sp,
                                    color = Color(0xFFE5E7EB)
                                )
                                if (sim.matchPay > 0L) {
                                    Text("• 경기 승리/출전 수당: +${GameCatalog.formatNumber(sim.matchPay)}원", fontSize = 10.5.sp, color = AccentGold)
                                }
                                sim.postMatchInterviewMsg?.let { interview ->
                                    Spacer(Modifier.height(4.dp))
                                    Surface3D(
                                        cornerRadius = 7.dp,
                                        topColor = Color(0xFF14273D),
                                        bottomColor = Color(0xFF0A1420),
                                        borderColor = AccentCyan.copy(alpha = 0.7f),
                                        lipDepth = 2.dp,
                                        elevation = 3.dp,
                                        modifier = Modifier.fillMaxWidth().testTag("match_post_interview_banner")
                                    ) {
                                        Text(
                                            text = "🎙️ 돌발 인터뷰: $interview",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AccentCyan,
                                            lineHeight = 13.sp,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        PrimaryLimeButton(
                            text = "경기 종료 및 복귀",
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("match_finish_close_button"),
                            onClick = onClose
                        )
                    } else {
                        MyRecordAndSpeedControls(
                            sim = sim,
                            simSpeed = simSpeed,
                            isBatter = state.player.role == "batter",
                            onSetSpeed = onSetSpeed,
                            onToggleAutoPlay = onToggleAutoPlay,
                            onSkipToEnd = onSkipToEnd
                        )
                    }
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
    onCreatePlayer: (
        name: String,
        role: String,
        pos: String,
        school: String,
        trait: String,
        jerseyNumber: Int,
        initialStats: Map<String, Int>
    ) -> Unit,
    onDeleteCharacterClick: () -> Unit = {}
) {
    var name by remember { mutableStateOf("이제한") }
    var jerseyInput by remember { mutableStateOf("7") }
    var role by remember { mutableStateOf("batter") }
    var pos by remember { mutableStateOf("1B") }
    var school by remember { mutableStateOf("RANDOM") }
    val trait = remember { GameCatalog.TRAIT_ORIGINS.random().first }
    var statSeed by remember { mutableIntStateOf(1) }

    val posList = if (role == "batter") GameCatalog.BATTER_POSITIONS else GameCatalog.PITCHER_POSITIONS
    val rolledStats = remember(role, trait, statSeed) {
        val rng = kotlin.random.Random(statSeed * 997 + role.hashCode() * 31 + trait.hashCode())
        BaseballEngine.rollRealisticDraftStats(role = role, trait = trait, random = rng)
    }
    val draftOvr = remember(rolledStats, role) {
        val keys = if (role == "batter") {
            listOf("contact", "power", "eye", "speed", "handling", "throwAcc", "clutch")
        } else {
            listOf("velocity", "control", "movement", "breaking", "kRate", "pitchStamina", "mental")
        }
        (keys.sumOf { rolledStats[it] ?: 34 }.toDouble() / keys.size).roundToInt().coerceIn(1, 99)
    }
    val previewStats = remember(rolledStats, role) {
        if (role == "batter") {
            listOf(
                "컨택" to (rolledStats["contact"] ?: 34),
                "파워" to (rolledStats["power"] ?: 34),
                "선구안" to (rolledStats["eye"] ?: 34),
                "주력" to (rolledStats["speed"] ?: 34),
                "핸들링" to (rolledStats["handling"] ?: 34),
                "클러치" to (rolledStats["clutch"] ?: 34)
            )
        } else {
            listOf(
                "구속" to (rolledStats["velocity"] ?: 34),
                "제구" to (rolledStats["control"] ?: 34),
                "구위" to (rolledStats["movement"] ?: 34),
                "체력" to (rolledStats["pitchStamina"] ?: 34),
                "탈삼진" to (rolledStats["kRate"] ?: 34),
                "멘탈" to (rolledStats["mental"] ?: 34)
            )
        }
    }

    FullScreenModalOverlay(backgroundColor = Color(0xF5070A10)) {
        Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val previewSchool = if (school == "RANDOM") "휘문고" else (GameCatalog.SCHOOLS.firstOrNull { it.first == school }?.second ?: "휘문고")
                        SportsEmblemCrestCanvas(
                            teamName = previewSchool,
                            role = role,
                            pos = pos,
                            gradeOrOvrLabel = "OVR $draftOvr",
                            size = 46.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CHARACTER SLOTS & NEW HERO",
                                fontSize = 9.5.sp,
                                fontFamily = SportsSerifFontFamily,
                                color = AccentLime,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "캐릭터 슬롯 & 신규 생성",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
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
                                onCreatePlayer(name, role, pos, school, trait, jerseyNum, rolledStats)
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
                                    Surface3D(
                                        cornerRadius = 9.dp,
                                        topColor = if (isCurrent) Color(0xFF233217) else Color(0xFF171E2C),
                                        bottomColor = if (isCurrent) Color(0xFF121B0A) else Color(0xFF0B0F18),
                                        borderColor = if (isCurrent) AccentLime else BorderColor,
                                        lipColor = Color(0xFF05070B),
                                        lipDepth = 2.5.dp,
                                        elevation = if (isCurrent) 5.dp else 3.dp,
                                        modifier = Modifier.fillMaxWidth()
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
                    }

                    // v16 Randomizer Controls & Live 1:1 Stat Preview Grid
                    SectionBox(borderColor = AccentCyan.copy(alpha = 0.6f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🎲 초기 능력치 (1:1 실제 반영)", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = AccentCyan)
                            Surface3D(
                                cornerRadius = 7.dp,
                                topColor = Color(0xFF233215),
                                bottomColor = Color(0xFF111A09),
                                borderColor = AccentLime.copy(alpha = 0.7f),
                                lipDepth = 2.dp,
                                elevation = 3.dp
                            ) {
                                Text(
                                    text = "예상 OVR $draftOvr",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Black,
                                    color = AccentLime,
                                    fontFamily = JetBrainsMonoFamily,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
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
                                text = "🎲 포지션 랜덤",
                                modifier = Modifier.weight(1.1f).testTag("create_pos_trait_random_btn")
                            ) {
                                val nextRole = if (kotlin.random.Random.nextBoolean()) "batter" else "pitcher"
                                role = nextRole
                                val pList = if (nextRole == "batter") GameCatalog.BATTER_POSITIONS else GameCatalog.PITCHER_POSITIONS
                                pos = pList.random().first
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
                                        Surface3D(
                                            cornerRadius = 9.dp,
                                            topColor = Color(0xFF1A202D),
                                            bottomColor = Color(0xFF0D111A),
                                            borderColor = BorderColor,
                                            lipColor = Color(0xFF05070B),
                                            lipDepth = 2.dp,
                                            elevation = 3.dp,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp, horizontal = 8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Text(label, fontSize = 9.5.sp, color = TextSecondary)
                                                Text(
                                                    text = "$valNum",
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Black,
                                                    fontFamily = JetBrainsMonoFamily,
                                                    color = if (valNum >= 40) AccentLime else Color.White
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
                Surface3D(
                    cornerRadius = 0.dp,
                    topColor = Color(0xFF131926),
                    bottomColor = Color(0xFF090C13),
                    borderColor = BorderColor,
                    lipDepth = 0.dp,
                    elevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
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
                                onCreatePlayer(name, role, pos, school, trait, jerseyNum, rolledStats)
                            }
                        )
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
        Surface3D(
            cornerRadius = 16.dp,
            topColor = Color(0xFF1D2230),
            bottomColor = Color(0xFF0E1119),
            borderColor = AccentRed.copy(alpha = 0.7f),
            lipColor = Color(0xFF3D0C0F),
            lipDepth = 4.dp,
            elevation = 8.dp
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

