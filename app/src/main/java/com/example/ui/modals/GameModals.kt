package com.example.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import com.example.data.*
import com.example.engine.BaseballEngine
import java.util.Locale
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
    onClose: () -> Unit,
    onManualPlay: (String) -> Unit = {},
    onToggleSound: () -> Unit = {}
) {
    val clubPalette = rememberClubHudPalette(sim.myTeam)
    var inspectedMatchSkill by remember { mutableStateOf<TriggeredSkillInfo?>(null) }
    inspectedMatchSkill?.let { info ->
        SkillCardTooltipDialog(
            info = info,
            isEquipped = true,
            onDismiss = { inspectedMatchSkill = null }
        )
    }

    FullScreenModalOverlay(backgroundColor = Color(0xF5050608)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Compact Header with Club HUD Styling & Sound Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f).padding(end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    ClubLogoBadge(teamName = sim.oppTeam, size = 24.dp, variant = CrestVariant.SCOREBOARD)
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = sim.leagueName,
                            fontSize = 8.sp,
                            lineHeight = 9.5.sp,
                            color = clubPalette.rimBright,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${sim.oppTeam} vs ${sim.myTeam}",
                            fontSize = 11.5.sp,
                            lineHeight = 13.5.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    ClubLogoBadge(teamName = sim.myTeam, size = 24.dp, variant = CrestVariant.SCOREBOARD)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface3D(
                        onClick = onToggleSound,
                        cornerRadius = 6.dp,
                        topColor = clubPalette.panelTop,
                        bottomColor = clubPalette.panelBottom,
                        borderColor = if (state.soundEnabled) AccentLime.copy(alpha = 0.7f) else BorderColor,
                        lipDepth = 1.dp,
                        elevation = 2.dp,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("match_sound_toggle")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            HudActionIcon3D(
                                kind = if (state.soundEnabled) "sound_on" else "sound_off",
                                tint = if (state.soundEnabled) AccentLime else TextMuted,
                                size = 13.dp,
                                active = state.soundEnabled
                            )
                        }
                    }
                    Surface3D(
                        cornerRadius = 6.dp,
                        topColor = clubPalette.panelTop,
                        bottomColor = clubPalette.panelBottom,
                        borderColor = clubPalette.borderAccent.copy(alpha = 0.65f),
                        lipDepth = 1.5.dp,
                        elevation = 2.dp
                    ) {
                        Text(
                            text = "동기 ${state.resources.motivation}% · 컨디션 ${state.resources.condition}%",
                            fontSize = 8.sp,
                            fontFamily = NumericFontFamily,
                            color = AccentCyan,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // Adaptive Broadcast Body
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 10.dp)
            ) {
                val isPitcherRole = state.player.role == "pitcher"
                val isCompactBody = maxHeight < 500.dp
                if (isCompactBody) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        InningLinescoreTable(sim = sim, clubPalette = clubPalette)
                        WinProbabilityAndBsoHud(sim = sim, state = state, clubPalette = clubPalette)
                        LiveTriggeredSkillsBar(
                            skills = sim.activeTriggeredSkills,
                            clubPalette = clubPalette,
                            onInspectSkill = { inspectedMatchSkill = it }
                        )
                        MatchLineupSplitPanel(
                            sim = sim,
                            isPitcherRole = isPitcherRole,
                            equippedSkills = sim.activeTriggeredSkills,
                            clubPalette = clubPalette,
                            modifier = Modifier.fillMaxWidth()
                        )
                        TextBroadcastSection(
                            sim = sim,
                            isPitcherRole = isPitcherRole,
                            clubPalette = clubPalette,
                            modifier = Modifier.fillMaxWidth().height(110.dp)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        InningLinescoreTable(sim = sim, clubPalette = clubPalette)
                        WinProbabilityAndBsoHud(sim = sim, state = state, clubPalette = clubPalette)
                        LiveTriggeredSkillsBar(
                            skills = sim.activeTriggeredSkills,
                            clubPalette = clubPalette,
                            onInspectSkill = { inspectedMatchSkill = it }
                        )
                        MatchLineupSplitPanel(
                            sim = sim,
                            isPitcherRole = isPitcherRole,
                            equippedSkills = sim.activeTriggeredSkills,
                            clubPalette = clubPalette,
                            modifier = Modifier.fillMaxWidth()
                        )
                        TextBroadcastSection(
                            sim = sim,
                            isPitcherRole = isPitcherRole,
                            clubPalette = clubPalette,
                            modifier = Modifier.fillMaxWidth().weight(1f)
                        )
                    }
                }
            }

            // Dedicated Sticky Footer (always pinned and visible above system navigation bar)
            HorizontalDivider(color = clubPalette.borderAccent.copy(alpha = 0.5f), modifier = Modifier.padding(top = 2.dp))
            Surface3D(
                cornerRadius = 10.dp,
                topColor = clubPalette.surfaceTop,
                bottomColor = clubPalette.surfaceBottom,
                borderColor = clubPalette.borderAccent.copy(alpha = 0.6f),
                lipColor = clubPalette.lipShadow,
                lipDepth = 2.dp,
                elevation = 5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 3.dp)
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
                            clubPalette = clubPalette,
                            onManualPlay = onManualPlay,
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
        initialStats: Map<String, Int>,
        height: Int,
        weight: Int,
        battingThrowing: String
    ) -> Unit,
    onDeleteCharacterClick: () -> Unit = {}
) {
    fun rollBodyOptions(r: String, rng: kotlin.random.Random): List<Pair<Int, Int>> {
        val templates = if (r == "pitcher") {
            listOf(
                rng.nextInt(188, 197) to rng.nextInt(88, 100), // 장신·거구/힘형
                rng.nextInt(174, 181) to rng.nextInt(65, 74),  // 경량·기교형
                rng.nextInt(180, 187) to rng.nextInt(76, 84)   // 균형형
            )
        } else {
            listOf(
                rng.nextInt(186, 194) to rng.nextInt(87, 98),  // 거포 체형
                rng.nextInt(171, 178) to rng.nextInt(64, 72),  // 호리호리·스피드형
                rng.nextInt(178, 185) to rng.nextInt(75, 83)   // 5툴 균형형
            )
        }
        return templates.map { (h, w) -> h.coerceIn(168, 202) to w.coerceIn(60, 108) }
    }

    var name by remember { mutableStateOf("이제한") }
    var jerseyInput by remember { mutableStateOf("7") }
    var role by remember { mutableStateOf("batter") }
    var pos by remember { mutableStateOf("1B") }
    var battingThrowing by remember { mutableStateOf("우투우타") }

    var originSeed by remember { mutableIntStateOf(kotlin.random.Random.nextInt(1, 99999)) }
    var schoolRerollsLeft by remember { mutableIntStateOf(5) }
    var schoolOptions by remember {
        mutableStateOf(GameCatalog.SCHOOLS.shuffled(kotlin.random.Random(originSeed)).take(3).map { it.first })
    }
    var school by remember {
        mutableStateOf(schoolOptions.first())
    }
    var bodyOptions by remember {
        mutableStateOf(rollBodyOptions("batter", kotlin.random.Random(originSeed)))
    }
    var selectedBodyIdx by remember { mutableIntStateOf(0) }
    val height = bodyOptions.getOrElse(selectedBodyIdx) { bodyOptions.first() }.first
    val weight = bodyOptions.getOrElse(selectedBodyIdx) { bodyOptions.first() }.second

    var traitRerollsLeft by remember { mutableIntStateOf(5) }
    var traitChoices by remember {
        mutableStateOf(GameCatalog.getTraitPoolForRole("batter").shuffled().take(3))
    }
    var selectedTraitId by remember { mutableStateOf(traitChoices.first().id) }
    var statSeed by remember { mutableIntStateOf(1) }
    var showProfileSummary by remember { mutableStateOf(false) }

    val selectedTrait = traitChoices.firstOrNull { it.id == selectedTraitId } ?: traitChoices.first()
    val schoolBonus = remember(school) { GameCatalog.getSchoolBonus(school) }
    val schoolLabel = remember(school) {
        GameCatalog.SCHOOLS.firstOrNull { it.first == school }?.second ?: school
    }
    val bodyProfile = remember(height, weight, role) {
        GameCatalog.resolveBodyGrowthProfile(height, weight, role)
    }
    val posList = if (role == "batter") GameCatalog.BATTER_POSITIONS else GameCatalog.PITCHER_POSITIONS
    val btList = if (role == "batter") GameCatalog.BATTING_THROWING_BATTER else GameCatalog.BATTING_THROWING_PITCHER

    val rolledStats = remember(role, selectedTrait.id, school, height, weight, battingThrowing, statSeed) {
        val rng = kotlin.random.Random(statSeed * 997 + role.hashCode() * 31 + selectedTrait.id.hashCode() + school.hashCode() + battingThrowing.hashCode())
        BaseballEngine.rollRealisticDraftStats(
            role = role,
            trait = selectedTrait.id,
            random = rng,
            school = school,
            height = height,
            weight = weight,
            battingThrowing = battingThrowing
        )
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
                "수비" to (rolledStats["handling"] ?: 34),
                "클러치" to (rolledStats["clutch"] ?: 34)
            )
        } else {
            listOf(
                "구속" to (rolledStats["velocity"] ?: 34),
                "제구" to (rolledStats["control"] ?: 34),
                "구위" to (rolledStats["movement"] ?: 34),
                "변화구" to (rolledStats["breaking"] ?: 34),
                "탈삼진" to (rolledStats["kRate"] ?: 34),
                "체력" to (rolledStats["pitchStamina"] ?: 34)
            )
        }
    }

    fun submitCreate() {
        val safeName = name.trim().ifEmpty { GameCatalog.RANDOM_PLAYER_NAMES.random() }
        val jerseyNum = jerseyInput.toIntOrNull()?.coerceIn(1, 99) ?: 7
        onCreatePlayer(
            safeName,
            role,
            pos,
            school,
            selectedTrait.id,
            jerseyNum,
            rolledStats,
            height,
            weight,
            battingThrowing
        )
    }

    FullScreenModalOverlay(backgroundColor = Color(0xF5070A10)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Compact Top Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SportsEmblemCrestCanvas(
                        teamName = school,
                        role = role,
                        pos = pos,
                        gradeOrOvrLabel = "OVR $draftOvr",
                        size = 34.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (showProfileSummary) "PROFILE CONFIRMATION" else "CHARACTER SLOTS & NEW HERO",
                            fontSize = 8.sp,
                            lineHeight = 9.sp,
                            fontFamily = SportsSerifFontFamily,
                            color = AccentLime,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (showProfileSummary) "선수 생성 프로필 확인" else "캐릭터 슬롯 & 신규 생성",
                            fontSize = 13.sp,
                            lineHeight = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (!showProfileSummary) {
                        OutlinedButton(
                            onClick = onDeleteCharacterClick,
                            shape = RoundedCornerShape(7.dp),
                            border = BorderStroke(1.dp, AccentRed.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color(0xFF281216),
                                contentColor = AccentRed
                            ),
                            contentPadding = PaddingValues(horizontal = 7.dp, vertical = 3.dp),
                            modifier = Modifier.height(28.dp).testTag("create_player_top_delete")
                        ) {
                            Text("🗑️ 삭제", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 1)
                        }
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(7.dp),
                        border = BorderStroke(1.dp, BorderColor),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 3.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("닫기", fontSize = 9.5.sp, color = Color.White, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 1)
                    }
                }
            }
            HorizontalDivider(color = BorderColor)

            if (showProfileSummary) {
                // Step 2: 생성 완료 프로필 확인 화면 (컴팩트)
                val safeName = name.trim().ifEmpty { "신인선수" }
                val safeJersey = jerseyInput.toIntOrNull()?.coerceIn(1, 99) ?: 7
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface3D(
                        cornerRadius = 10.dp,
                        topColor = Color(0xFF1D283A),
                        bottomColor = Color(0xFF0D131E),
                        borderColor = AccentLime.copy(alpha = 0.8f),
                        lipColor = Color(0xFF06080D),
                        lipDepth = 2.dp,
                        elevation = 4.dp,
                        glowColor = AccentLime,
                        metallicStitch = true,
                        modifier = Modifier.fillMaxWidth().testTag("create_profile_summary_card")
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    SportsEmblemCrestCanvas(
                                        teamName = school,
                                        role = role,
                                        pos = pos,
                                        gradeOrOvrLabel = "OVR $draftOvr",
                                        size = 44.dp
                                    )
                                    Column {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .background(AccentLime, RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 5.dp, vertical = 1.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("#$safeJersey", fontSize = 9.5.sp, fontWeight = FontWeight.Black, color = BgMain, textAlign = TextAlign.Center)
                                            }
                                            Text(safeName, fontSize = 15.sp, fontWeight = FontWeight.Black, color = Color.White)
                                        }
                                        Text(
                                            text = "${if (role == "pitcher") "투수" else "야수"} · $pos · $battingThrowing",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AccentCyan
                                        )
                                        Text(
                                            text = "${height}cm · ${weight}kg (BMI ${String.format(Locale.US, "%.1f", bodyProfile.bmi)} · ${bodyProfile.bodyType})",
                                            fontSize = 9.5.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("초기 OVR", fontSize = 8.5.sp, fontWeight = FontWeight.Black, color = TextPrimary, textAlign = TextAlign.Center)
                                    Text("$draftOvr", fontSize = 20.sp, fontWeight = FontWeight.Black, fontFamily = SportsSerifFontFamily, color = AccentLime, textAlign = TextAlign.Center)
                                }
                            }

                            HorizontalDivider(color = BorderColor.copy(alpha = 0.55f))

                            CreateProfileRow(
                                badge = "선택 특성",
                                title = "${selectedTrait.name} (${selectedTrait.grade})",
                                detail = selectedTrait.effect,
                                accent = GradeSS
                            )
                            CreateProfileRow(
                                badge = "출신 학교",
                                title = "$schoolLabel · ${schoolBonus.archetype}",
                                detail = schoolBonus.effectLabel,
                                accent = AccentCyan
                            )
                            CreateProfileRow(
                                badge = "육성 스타일",
                                title = "${bodyProfile.growthStyle} (${bodyProfile.bodyType})",
                                detail = bodyProfile.bonusLabel,
                                accent = AccentLime
                            )
                        }
                    }

                    CompactCreateSection(borderColor = AccentCyan.copy(alpha = 0.55f)) {
                        Text("📊 초기 핵심 능력치 요약", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = AccentCyan)
                        Spacer(Modifier.height(4.dp))
                        previewStats.chunked(3).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 3.dp),
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                rowItems.forEach { (label, valNum) ->
                                    Surface3D(
                                        cornerRadius = 6.dp,
                                        topColor = Color(0xFF1A202D),
                                        bottomColor = Color(0xFF0D111A),
                                        borderColor = BorderColor,
                                        lipDepth = 1.dp,
                                        elevation = 1.dp,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(label, fontSize = 8.5.sp, color = TextSecondary, textAlign = TextAlign.Center)
                                            Text(
                                                text = "$valNum",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = JetBrainsMonoFamily,
                                                color = if (valNum >= 42) AccentLime else Color.White,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Step 1: 캐릭터 생성 입력 화면 (여백 제거 & 컴팩트 사이즈)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (characterSlots.isNotEmpty()) {
                        CompactCreateSection(borderColor = AccentCyan) {
                            Text("저장된 캐릭터 슬롯 (${characterSlots.size})", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = AccentCyan)
                            Spacer(Modifier.height(3.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                characterSlots.forEach { slot ->
                                    val isCurrent = slot.slotId == activeSlotId
                                    Surface3D(
                                        cornerRadius = 6.dp,
                                        topColor = if (isCurrent) Color(0xFF233217) else Color(0xFF171E2C),
                                        bottomColor = if (isCurrent) Color(0xFF121B0A) else Color(0xFF0B0F18),
                                        borderColor = if (isCurrent) AccentLime else BorderColor,
                                        lipColor = Color(0xFF05070B),
                                        lipDepth = 1.dp,
                                        elevation = 2.dp,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 6.dp, vertical = 3.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "#${slot.jerseyNumber} ${slot.name} (${slot.pos} · OVR ${slot.ovr})",
                                                    fontSize = 10.5.sp,
                                                    lineHeight = 12.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (isCurrent) AccentLime else Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${slot.team} · ${slot.leagueName}",
                                                    fontSize = 8.5.sp,
                                                    lineHeight = 10.sp,
                                                    color = TextSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Spacer(Modifier.width(4.dp))
                                            CompactOptionChip(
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

                    // 1. 선수 이름 & 등번호
                    CompactCreateSection {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("1. 선수 이름 & 등번호", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            CompactRerollButton(
                                text = "🎲 랜덤생성",
                                enabled = true,
                                modifier = Modifier.testTag("create_name_jersey_random_btn")
                            ) {
                                name = GameCatalog.RANDOM_PLAYER_NAMES.random()
                                jerseyInput = kotlin.random.Random.nextInt(1, 100).toString()
                            }
                        }
                        Spacer(Modifier.height(3.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Column(modifier = Modifier.weight(1.9f)) {
                                Text("이름", fontSize = 8.5.sp, color = TextSecondary)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(32.dp)
                                        .background(Color(0xFF0D0F14), RoundedCornerShape(6.dp))
                                        .border(1.dp, BorderColor, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    BasicTextField(
                                        value = name,
                                        onValueChange = { if (it.length <= 10) name = it },
                                        singleLine = true,
                                        cursorBrush = SolidColor(AccentLime),
                                        textStyle = TextStyle(
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.fillMaxWidth().testTag("create_name_input")
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(0.95f)) {
                                Text("등번호", fontSize = 8.5.sp, color = TextSecondary)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(32.dp)
                                        .background(Color(0xFF0D0F14), RoundedCornerShape(6.dp))
                                        .border(1.dp, BorderColor, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (jerseyInput.isEmpty()) {
                                        Text(
                                            text = "7",
                                            color = TextMuted,
                                            fontSize = 12.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    BasicTextField(
                                        value = jerseyInput,
                                        onValueChange = { input ->
                                            jerseyInput = input.filter { it.isDigit() }.take(2)
                                        },
                                        singleLine = true,
                                        cursorBrush = SolidColor(AccentLime),
                                        textStyle = TextStyle(
                                            color = AccentGold,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Black,
                                            textAlign = TextAlign.Center
                                        ),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.fillMaxWidth().testTag("create_jersey_input")
                                    )
                                }
                            }
                        }
                    }

                    // 2. 포지션 유형 / 세부 포지션 / 투타 (좌우 넓이 최소화)
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CompactCreateSection(
                            modifier = Modifier.fillMaxWidth(0.84f).widthIn(max = 310.dp),
                            horizontalPadding = 5.dp
                        ) {
                            Text("2. 포지션 & 투타 유형", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Spacer(Modifier.height(2.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                CompactOptionChip(
                                    text = "⚾ 야수",
                                    active = role == "batter",
                                    modifier = Modifier.weight(1f).testTag("create_role_batter")
                                ) {
                                    if (role != "batter") {
                                        role = "batter"
                                        pos = GameCatalog.BATTER_POSITIONS.first().first
                                        bodyOptions = rollBodyOptions("batter", kotlin.random.Random(originSeed))
                                        val newTraits = GameCatalog.getTraitPoolForRole("batter").shuffled().take(3)
                                        traitChoices = newTraits
                                        selectedTraitId = newTraits.first().id
                                        traitRerollsLeft = 5
                                    }
                                }
                                CompactOptionChip(
                                    text = "🔥 투수",
                                    active = role == "pitcher",
                                    modifier = Modifier.weight(1f).testTag("create_role_pitcher")
                                ) {
                                    if (role != "pitcher") {
                                        role = "pitcher"
                                        pos = GameCatalog.PITCHER_POSITIONS.first().first
                                        if (battingThrowing !in GameCatalog.BATTING_THROWING_PITCHER) {
                                            battingThrowing = "우투우타"
                                        }
                                        bodyOptions = rollBodyOptions("pitcher", kotlin.random.Random(originSeed))
                                        val newTraits = GameCatalog.getTraitPoolForRole("pitcher").shuffled().take(3)
                                        traitChoices = newTraits
                                        selectedTraitId = newTraits.first().id
                                        traitRerollsLeft = 5
                                    }
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            posList.chunked(3).forEach { row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    row.forEach { (code, label) ->
                                        CompactOptionChip(
                                            text = label,
                                            active = pos == code,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            pos = code
                                            if (role == "pitcher") {
                                                battingThrowing = when {
                                                    code.startsWith("좌완") -> "좌투좌타"
                                                    battingThrowing == "좌투좌타" -> "우투우타"
                                                    else -> battingThrowing
                                                }
                                            }
                                        }
                                    }
                                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth().testTag("create_batting_throwing_row"),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                btList.forEach { bt ->
                                    CompactOptionChip(
                                        text = bt,
                                        active = battingThrowing == bt,
                                        modifier = Modifier.weight(1f).testTag("create_bt_$bt")
                                    ) {
                                        battingThrowing = bt
                                    }
                                }
                            }
                        }
                    }

                    // 3. 투수·야수 전용 특성 (좌우 넓이 최소화 + 다시뽑기 5회)
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CompactCreateSection(
                            borderColor = GradeSS.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth(0.84f).widthIn(max = 310.dp),
                            horizontalPadding = 5.dp
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (role == "pitcher") "3. 투수 전용 특성" else "3. 야수 전용 특성",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AccentGold
                                )
                                CompactRerollButton(
                                    text = "🎲 다시뽑기 $traitRerollsLeft/5",
                                    enabled = traitRerollsLeft > 0,
                                    modifier = Modifier.testTag("create_trait_reroll_btn")
                                ) {
                                    if (traitRerollsLeft > 0) {
                                        traitRerollsLeft -= 1
                                        val pool = GameCatalog.getTraitPoolForRole(role)
                                        val fresh = pool.filter { it.id !in traitChoices.map { c -> c.id } }.shuffled()
                                        val nextTraits = if (fresh.size >= 3) fresh.take(3) else pool.shuffled().take(3)
                                        traitChoices = nextTraits
                                        selectedTraitId = nextTraits.first().id
                                    }
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.testTag("create_trait_choice_list")) {
                                traitChoices.forEach { tr ->
                                    val picked = tr.id == selectedTrait.id
                                    val gColor = when (tr.grade) {
                                        "SS" -> GradeSS
                                        "S" -> GradeS
                                        else -> AccentCyan
                                    }
                                    Surface3D(
                                        onClick = { selectedTraitId = tr.id },
                                        cornerRadius = 6.dp,
                                        topColor = if (picked) Color(0xFF2B2814) else Color(0xFF171D2A),
                                        bottomColor = if (picked) Color(0xFF141208) else Color(0xFF0C1018),
                                        borderColor = if (picked) gColor else BorderColor,
                                        lipDepth = 1.dp,
                                        elevation = if (picked) 3.dp else 1.dp,
                                        glowColor = if (picked) gColor else null,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("create_trait_option_${tr.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 5.dp, vertical = 3.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                GradeBadge(tr.grade)
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = tr.name,
                                                        fontSize = 10.sp,
                                                        lineHeight = 11.5.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = if (picked) Color.White else TextPrimary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = tr.effect,
                                                        fontSize = 8.2.sp,
                                                        lineHeight = 9.5.sp,
                                                        color = if (picked) gColor else TextSecondary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .background(
                                                        if (picked) AccentLime.copy(alpha = 0.16f) else Color.Transparent,
                                                        RoundedCornerShape(4.dp)
                                                    )
                                                    .padding(horizontal = 3.dp, vertical = 1.5.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = if (picked) "✔선택" else "선택",
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (picked) AccentLime else TextMuted,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. 출신 학교 & 신체 정보 (각 3가지 추천 중 1개 선택 · 다시뽑기 5회)
                    CompactCreateSection(borderColor = AccentCyan.copy(alpha = 0.65f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("4. 출신 학교 & 신체 정보 (3추천 · 택1)", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = AccentCyan)
                            CompactRerollButton(
                                text = "🎲 다시뽑기 $schoolRerollsLeft/5",
                                enabled = schoolRerollsLeft > 0,
                                modifier = Modifier.testTag("create_school_body_reroll_btn")
                            ) {
                                if (schoolRerollsLeft > 0) {
                                    schoolRerollsLeft -= 1
                                    originSeed += 137
                                    val rng = kotlin.random.Random(originSeed)
                                    val newSchools = GameCatalog.SCHOOLS.shuffled(rng).take(3).map { it.first }
                                    schoolOptions = newSchools
                                    school = newSchools.first()
                                    bodyOptions = rollBodyOptions(role, rng)
                                    selectedBodyIdx = 0
                                }
                            }
                        }
                        Spacer(Modifier.height(3.dp))
                        Text("출신 학교 추천 (3곳 중 1곳 선택)", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                        Spacer(Modifier.height(2.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().testTag("create_school_options_row"),
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            schoolOptions.forEach { schCode ->
                                val picked = schCode == school
                                val sBonus = GameCatalog.getSchoolBonus(schCode)
                                val sName = GameCatalog.SCHOOLS.firstOrNull { it.first == schCode }?.second ?: schCode
                                Surface3D(
                                    onClick = { school = schCode },
                                    cornerRadius = 6.dp,
                                    topColor = if (picked) Color(0xFF153247) else Color(0xFF141B26),
                                    bottomColor = if (picked) Color(0xFF0A1924) else Color(0xFF0A0F16),
                                    borderColor = if (picked) AccentCyan else BorderColor,
                                    lipDepth = 1.dp,
                                    elevation = if (picked) 3.dp else 1.dp,
                                    modifier = Modifier.weight(1f).testTag("create_school_opt_$schCode")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 3.dp),
                                        verticalArrangement = Arrangement.spacedBy(1.dp)
                                    ) {
                                        Text(
                                            text = if (picked) "✔$sName" else sName,
                                            fontSize = 9.sp,
                                            lineHeight = 10.5.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (picked) AccentCyan else Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = sBonus.archetype,
                                            fontSize = 7.5.sp,
                                            lineHeight = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = sBonus.effectLabel,
                                            fontSize = 7.2.sp,
                                            lineHeight = 8.5.sp,
                                            color = AccentLime,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(3.dp))
                        Text("신체 정보 추천 (3안 중 1안 선택)", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                        Spacer(Modifier.height(2.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().testTag("create_body_options_row"),
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            bodyOptions.forEachIndexed { idx, (bh, bw) ->
                                val picked = idx == selectedBodyIdx
                                val prof = GameCatalog.resolveBodyGrowthProfile(bh, bw, role)
                                Surface3D(
                                    onClick = { selectedBodyIdx = idx },
                                    cornerRadius = 6.dp,
                                    topColor = if (picked) Color(0xFF1F3017) else Color(0xFF141B26),
                                    bottomColor = if (picked) Color(0xFF0F190B) else Color(0xFF0A0F16),
                                    borderColor = if (picked) AccentLime else BorderColor,
                                    lipDepth = 1.dp,
                                    elevation = if (picked) 3.dp else 1.dp,
                                    modifier = Modifier.weight(1f).testTag("create_body_opt_$idx")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 3.dp),
                                        verticalArrangement = Arrangement.spacedBy(1.dp)
                                    ) {
                                        Text(
                                            text = if (picked) "✔${bh}/${bw}" else "${bh}/${bw}",
                                            fontSize = 9.sp,
                                            lineHeight = 10.5.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = JetBrainsMonoFamily,
                                            color = if (picked) AccentLime else Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = prof.growthStyle,
                                            fontSize = 7.5.sp,
                                            lineHeight = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (picked) Color.White else AccentCyan,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = prof.bonusLabel,
                                            fontSize = 7.2.sp,
                                            lineHeight = 8.5.sp,
                                            color = TextSecondary,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 5. 초기 능력치 (괄호 제거)
                    CompactCreateSection(borderColor = BorderColor) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("5. 초기 능력치", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Surface3D(
                                cornerRadius = 5.dp,
                                topColor = Color(0xFF233215),
                                bottomColor = Color(0xFF111A09),
                                borderColor = AccentLime.copy(alpha = 0.7f),
                                lipDepth = 1.dp,
                                elevation = 1.dp
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "예상 OVR $draftOvr",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = AccentLime,
                                        fontFamily = JetBrainsMonoFamily,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(3.dp))
                        Column(
                            modifier = Modifier.fillMaxWidth().testTag("create_stats_preview"),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            previewStats.chunked(3).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    rowItems.forEach { (label, valNum) ->
                                        Surface3D(
                                            cornerRadius = 6.dp,
                                            topColor = Color(0xFF1A202D),
                                            bottomColor = Color(0xFF0D111A),
                                            borderColor = BorderColor,
                                            lipColor = Color(0xFF05070B),
                                            lipDepth = 1.dp,
                                            elevation = 1.dp,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp, horizontal = 4.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(label, fontSize = 8.sp, lineHeight = 9.sp, color = TextSecondary, textAlign = TextAlign.Center)
                                                Text(
                                                    text = "$valNum",
                                                    fontSize = 12.sp,
                                                    lineHeight = 14.sp,
                                                    fontWeight = FontWeight.Black,
                                                    fontFamily = JetBrainsMonoFamily,
                                                    color = if (valNum >= 42) AccentLime else Color.White,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Compact Sticky Footer
            HorizontalDivider(color = BorderColor)
            Surface3D(
                cornerRadius = 0.dp,
                topColor = Color(0xFF131926),
                bottomColor = Color(0xFF090C13),
                borderColor = BorderColor,
                lipDepth = 0.dp,
                elevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (showProfileSummary) {
                        SecondaryDarkButton(
                            text = "‹ 다시 수정",
                            modifier = Modifier.weight(0.9f),
                            onClick = { showProfileSummary = false }
                        )
                        PrimaryLimeButton(
                            text = "🚀 커리어 시작!",
                            modifier = Modifier.weight(1.5f).testTag("create_player_confirm"),
                            onClick = { submitCreate() }
                        )
                    } else {
                        SecondaryDarkButton(
                            text = "취소",
                            modifier = Modifier.weight(0.75f),
                            onClick = onDismiss
                        )
                        PrimaryLimeButton(
                            text = "프로필 확인 ›",
                            modifier = Modifier.weight(1.5f).testTag("create_player_next_profile"),
                            onClick = { showProfileSummary = true }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactCreateSection(
    borderColor: Color = BorderColor,
    modifier: Modifier = Modifier.fillMaxWidth(),
    horizontalPadding: androidx.compose.ui.unit.Dp = 7.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface3D(
        cornerRadius = 8.dp,
        topColor = Color(0xFF1A2130),
        bottomColor = Color(0xFF0D111A),
        borderColor = borderColor,
        lipColor = Color(0xFF05070B),
        lipDepth = 1.5.dp,
        elevation = 2.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = horizontalPadding, vertical = 4.dp),
            content = content
        )
    }
}

@Composable
private fun CompactOptionChip(
    text: String,
    active: Boolean,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface3D(
        cornerRadius = 6.dp,
        topColor = if (active) Color(0xFF283516) else Color(0xFF222836),
        bottomColor = if (active) Color(0xFF161F0B) else Color(0xFF121620),
        borderColor = if (active) AccentLime else Color(0xFF394159),
        lipColor = if (active) Color(0xFF476407) else Color(0xFF07090E),
        lipDepth = 1.dp,
        elevation = 1.dp,
        onClick = if (enabled) onClick else null,
        modifier = modifier.height(25.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize().padding(horizontal = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = 9.sp,
                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                color = if (active) AccentLime else if (enabled) Color(0xFFE5EAF5) else TextMuted,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CompactRerollButton(
    text: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface3D(
        cornerRadius = 5.dp,
        topColor = if (enabled) Color(0xFF1B3042) else Color(0xFF181C24),
        bottomColor = if (enabled) Color(0xFF0E1B26) else Color(0xFF0E1015),
        borderColor = if (enabled) AccentCyan.copy(alpha = 0.75f) else BorderColor.copy(alpha = 0.5f),
        lipDepth = 1.dp,
        elevation = 1.dp,
        onClick = if (enabled) onClick else null,
        modifier = modifier.height(21.dp)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = 8.2.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (enabled) AccentCyan else TextMuted,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun CreateProfileRow(
    badge: String,
    title: String,
    detail: String,
    accent: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF111722), RoundedCornerShape(6.dp))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(56.dp)
                .background(accent.copy(alpha = 0.16f), RoundedCornerShape(4.dp))
                .padding(horizontal = 3.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = badge,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(detail, fontSize = 8.8.sp, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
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

