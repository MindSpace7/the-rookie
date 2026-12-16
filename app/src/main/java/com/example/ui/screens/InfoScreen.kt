package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.graphics.Brush
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCatalog
import com.example.data.GameState
import com.example.data.StatDefinition
import com.example.engine.BaseballEngine
import com.example.ui.components.SectionBox
import com.example.ui.components.SubTabsBar
import com.example.ui.theme.*
import com.example.viewmodel.InfoSubTab
import com.example.viewmodel.ItemSubMode
import com.example.viewmodel.SkillSubMode
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun InfoScreen(
    state: GameState,
    subTab: InfoSubTab,
    skillSubMode: SkillSubMode,
    skillFilterGrade: String,
    selectedCombineUids: List<String>,
    itemSubMode: ItemSubMode,
    onSelectSubTab: (InfoSubTab) -> Unit,
    onSelectSkillMode: (SkillSubMode) -> Unit,
    onSelectSkillGrade: (String) -> Unit,
    onToggleEquipSkill: (String) -> Unit,
    onDrawSkillCards: (Int) -> Unit,
    onOpenGachaModal: () -> Unit,
    onToggleCombine: (String) -> Unit,
    onSelectAllCombine: () -> Unit,
    onClearCombine: () -> Unit,
    onExecuteCombine: () -> Unit,
    onSelectItemMode: (ItemSubMode) -> Unit,
    onBuyEquipment: (String) -> Unit,
    onToggleEquipItem: (String) -> Unit,
    onBuyFacility: (String) -> Unit,
    onRunFanEvent: (String) -> Unit,
    onRunMentoring: () -> Unit = {},
    onToggleFuturesCallup: () -> Unit = {},
    onReinforceRoster: () -> Unit = {},
    onNegotiateClause: (String) -> Unit = {},
    onRestRotation: () -> Unit = {},
    onCyclePitchingRole: () -> Unit = {},
    onToggleTwoWay: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMain)
    ) {
        SubTabsBar(
            tabs = listOf(
                InfoSubTab.STATS to "능력치",
                InfoSubTab.SKILLS to "스킬",
                InfoSubTab.ITEMS to "아이템"
            ),
            selected = subTab,
            onSelect = onSelectSubTab
        )

        when (subTab) {
            InfoSubTab.STATS -> StatsSubContent(
                state = state,
                onRunMentoring = onRunMentoring,
                onToggleFuturesCallup = onToggleFuturesCallup,
                onReinforceRoster = onReinforceRoster,
                onNegotiateClause = onNegotiateClause,
                onRestRotation = onRestRotation,
                onCyclePitchingRole = onCyclePitchingRole,
                onToggleTwoWay = onToggleTwoWay
            )
            InfoSubTab.SKILLS -> SkillsSubContent(
                state = state,
                mode = skillSubMode,
                filterGrade = skillFilterGrade,
                selectedCombineUids = selectedCombineUids,
                onSelectMode = onSelectSkillMode,
                onSelectGrade = onSelectSkillGrade,
                onToggleEquip = onToggleEquipSkill,
                onDraw = onDrawSkillCards,
                onOpenGachaModal = onOpenGachaModal,
                onToggleCombine = onToggleCombine,
                onSelectAllCombine = onSelectAllCombine,
                onClearCombine = onClearCombine,
                onExecuteCombine = onExecuteCombine
            )
            InfoSubTab.ITEMS -> ItemsSubContent(
                state = state,
                mode = itemSubMode,
                onSelectMode = onSelectItemMode,
                onBuyEquipment = onBuyEquipment,
                onToggleEquipItem = onToggleEquipItem,
                onBuyFacility = onBuyFacility,
                onRunFanEvent = onRunFanEvent
            )
        }
    }
}

@Composable
private fun StatsSubContent(
    state: GameState,
    onRunMentoring: () -> Unit,
    onToggleFuturesCallup: () -> Unit,
    onReinforceRoster: () -> Unit,
    onNegotiateClause: (String) -> Unit,
    onRestRotation: () -> Unit,
    onCyclePitchingRole: () -> Unit,
    onToggleTwoWay: () -> Unit
) {
    val p = state.player
    val effStatsMap = remember(state.stats, state.equippedItems, state.skills, state.activeBuffId) {
        BaseballEngine.computeEffectiveStatsMap(state)
    }
    val ovr = remember(effStatsMap, p.role) {
        BaseballEngine.calculateOVR(state, effStatsMap)
    }
    val subStats = remember(effStatsMap) {
        BaseballEngine.computeSubStats(state, effStatsMap)
    }
    val track = remember(p.leagueIdx, p.worldLeagueId, p.gradeYear) {
        GameCatalog.resolveWorldLeagueTrack(state)
    }
    val gradeLabel = remember(p.leagueIdx, p.worldLeagueId, p.gradeYear, p.age) { BaseballEngine.getGradeOrCareerLabel(state) }
    val natRanking = remember(ovr, state.seasonStats, p.leagueIdx, p.worldLeagueId, p.role, p.name, p.team) {
        BaseballEngine.computeNationalTeamRanking(state, ovr)
    }
    val myNatRank = natRanking.firstOrNull { it.isMe }?.rank ?: natRanking.size
    val natStatus = if (myNatRank <= 3) "대표팀 선발" else "후보 ${myNatRank}위"
    val opsValue = remember(state.seasonStats, ovr, p.role) { BaseballEngine.calculatePlayerOPS(state) }
    val warValue = remember(state.seasonStats, ovr, p.role) { BaseballEngine.calculatePlayerWAR(state, ovr) }
    val fandomTier = remember(state.fans) { BaseballEngine.getFandomTierInfo(state.fans) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("info_stats_lazy_column"),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. v18 재구성된 컴팩트 기본정보 카드 (profile-compact-card)
        item {
            SectionBox(borderColor = Color(0xFF283044)) {
                Column(modifier = Modifier.fillMaxWidth().testTag("info_compact_profile_card")) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                color = AccentLime,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "#${p.jerseyNumber}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = BgMain,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = p.name,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                                val squadSuffix = if (state.isFuturesLeague) " · 2군 퓨처스" else ""
                                Text(
                                    text = "${p.team}$squadSuffix · ${track.fullName}",
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("종합 OVR", fontSize = 9.5.sp, color = TextMuted)
                            Text(
                                text = "$ovr",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = JetBrainsMonoFamily,
                                color = AccentLime
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    val metaRows = listOf(
                        listOf(
                            "포지션" to if (p.role == "batter") "${p.pos} (${state.battingOrder}번)" else "${p.pos} 투수",
                            "투타 유형" to if (p.role == "batter") "우투좌타" else "${p.pos} 투수",
                            "소속 구분" to gradeLabel
                        ),
                        listOf(
                            "국적" to "🇰🇷 대한민국",
                            "리그 경기수" to "${track.gamesPerSeason}경기제",
                            "대표팀 상태" to natStatus
                        )
                    )
                    metaRows.forEachIndexed { rIdx, rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = if (rIdx == 0) 6.dp else 0.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowItems.forEachIndexed { cIdx, (label, value) ->
                                val isHighlight = rIdx == 1 && cIdx == 2
                                Surface(
                                    color = BgSub,
                                    shape = RoundedCornerShape(7.dp),
                                    border = BorderStroke(1.dp, BorderColor),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                                        Text(label, fontSize = 9.5.sp, color = TextMuted)
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = value,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isHighlight) AccentCyan else Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = Color(0xFF13101D),
                        shape = RoundedCornerShape(7.dp),
                        border = BorderStroke(1.dp, Color(0x44F472B6)),
                        modifier = Modifier.fillMaxWidth().testTag("info_fandom_tier_card")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${p.height}cm · ${p.weight}kg · 팬 ${GameCatalog.formatNumber(state.fans)}명 (${fandomTier.tierName.substringBefore(" ")})",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFBCFE8),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "커리어 Lv.${state.careerLevel}",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = JetBrainsMonoFamily,
                                color = AccentLime
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Surface(
                        color = BgSub,
                        shape = RoundedCornerShape(7.dp),
                        border = BorderStroke(1.dp, BorderColor),
                        modifier = Modifier.fillMaxWidth().testTag("info_v28_reputation_card")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "여론 ${state.publicOpinion} · 구단신뢰 ${state.clubTrust}",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = JetBrainsMonoFamily,
                                color = AccentCyan
                            )
                            Text(
                                text = "라이벌 ${state.rivalTeam} (${state.derbyWins}승) · ${if (state.injuryWeeks > 0) "재활 ${state.injuryWeeks}주" else "건강 양호"}",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (state.injuryWeeks > 0) AccentRed else TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // v15 세부 능력치 8항목 (홈화면에서 정보 탭으로 이동)
        item {
            val subItems = remember(subStats) {
                listOf(
                    "타구 속도" to subStats.exitVelo,
                    "선구안" to subStats.eyeDiscipline,
                    "직구 구속/위력" to subStats.fastballVelo,
                    "변화구 커맨드" to subStats.breakingBall,
                    "수비 범위" to subStats.rangeFactor,
                    "어깨 송구력" to subStats.armStrength,
                    "도루 센스" to subStats.stealSense,
                    "승부처 집중력" to subStats.clutchFocus
                )
            }
            SectionBox(borderColor = Color(0x5538BDF8)) {
                Row(
                    modifier = Modifier.fillMaxWidth().testTag("info_substats_card"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🔬 세부 능력치 (8항목 정밀 수치)", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text("실시간 반영", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF38BDF8))
                }
                Spacer(Modifier.height(8.dp))
                subItems.chunked(2).forEachIndexed { idx, pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = if (idx < 3) 6.dp else 0.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { (label, value) ->
                            val animRatio by animateFloatAsState(
                                targetValue = (value / 99f).coerceIn(0.05f, 1f),
                                label = "subStat_$label"
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(label, fontSize = 10.5.sp, color = TextSecondary, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = "$value",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = JetBrainsMonoFamily,
                                        color = if (value >= 70) Color(0xFF38BDF8) else Color(0xFF7DD3FC)
                                    )
                                }
                                Spacer(Modifier.height(3.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(Color(0xFF0A0F1C))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(animRatio)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(Brush.horizontalGradient(listOf(Color(0xFF0284C7), Color(0xFF38BDF8))))
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }



        if (p.role == "batter") {
            item {
                StatGroupBox(
                    title = "타격 능력",
                    rightNote = "경험치",
                    defs = GameCatalog.BATTER_BATTING_STATS,
                    state = state,
                    effStatsMap = effStatsMap,
                    accentColor = Color(0xFFFBBF24),
                    barGradient = listOf(Color(0xFFD97706), Color(0xFFFBBF24))
                )
            }
            item {
                StatGroupBox(
                    title = "패시브",
                    rightNote = "",
                    defs = GameCatalog.BATTER_PASSIVE_STATS,
                    state = state,
                    effStatsMap = effStatsMap,
                    accentColor = Color(0xFFC084FC),
                    barGradient = listOf(Color(0xFF7E22CE), Color(0xFFC084FC))
                )
            }
            item {
                StatGroupBox(
                    title = "수비 능력",
                    rightNote = "",
                    defs = GameCatalog.BATTER_FIELDING_STATS,
                    state = state,
                    effStatsMap = effStatsMap,
                    accentColor = Color(0xFF34D399),
                    barGradient = listOf(Color(0xFF059669), Color(0xFF34D399))
                )
            }
        } else {
            item {
                SectionBox {
                    Text("구종", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Spacer(Modifier.height(10.dp))
                    state.pitches.forEach { pt ->
                        Surface(
                            color = BgSub,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BorderColor),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(pt.name, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                    Spacer(Modifier.width(6.dp))
                                    Text(pt.tag, fontSize = 11.sp, color = TextSecondary)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(color = Color(0xFF262A36), shape = RoundedCornerShape(4.dp)) {
                                        Text(pt.grade, fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                    }
                                    Text("숙련 ${pt.mastery}%", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
            item {
                StatGroupBox(
                    title = "투구 능력",
                    rightNote = "경험치",
                    defs = GameCatalog.PITCHER_PITCHING_STATS,
                    state = state,
                    effStatsMap = effStatsMap,
                    accentColor = Color(0xFFFBBF24),
                    barGradient = listOf(Color(0xFFD97706), Color(0xFFFBBF24))
                )
            }
            item {
                StatGroupBox(
                    title = "패시브",
                    rightNote = "",
                    defs = GameCatalog.PITCHER_PASSIVE_STATS,
                    state = state,
                    effStatsMap = effStatsMap,
                    accentColor = Color(0xFFC084FC),
                    barGradient = listOf(Color(0xFF7E22CE), Color(0xFFC084FC))
                )
            }
        }

        // 4. v17 시즌 및 통산 누적 성적 8칸 그리드 + WAR 태그
        item {
            val s = state.seasonStats
            val c = state.careerStats
            val cells = if (p.role == "batter") {
                val avgStr = if (s.ab > 0) String.format(Locale.US, "%.3f", s.hits.toDouble() / s.ab) else "0.000"
                listOf(
                    "시즌 타율" to avgStr,
                    "시즌 홈런" to "${s.hr}개",
                    "시즌 타점" to "${s.rbi}점",
                    "시즌 OPS" to String.format(Locale.US, "%.3f", opsValue),
                    "통산 경기" to "${c.games}G",
                    "통산 안타" to "${c.hits}안타",
                    "통산 홈런" to "${c.hr}홈런",
                    "통산 타점" to "${c.rbi}타점"
                )
            } else {
                val eraStr = if (s.ipOuts > 0) String.format(Locale.US, "%.2f", (s.er * 27.0) / s.ipOuts) else "0.00"
                val sInnings = "${s.ipOuts / 3}.${s.ipOuts % 3}"
                val cInnings = "${c.ipOuts / 3}.${c.ipOuts % 3}"
                listOf(
                    "시즌 ERA" to eraStr,
                    "시즌 승리" to "${s.wins}승",
                    "시즌 삼진" to "${s.soPit}K",
                    "시즌 이닝" to "${sInnings}이닝",
                    "통산 경기" to "${c.games}G",
                    "통산 승리" to "${c.wins}승",
                    "통산 이닝" to "${cInnings}이닝",
                    "통산 삼진" to "${c.soPit}K"
                )
            }
            SectionBox(borderColor = AccentCyan.copy(alpha = 0.45f)) {
                Column(modifier = Modifier.fillMaxWidth().testTag("info_season_career_grid")) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("시즌 및 통산 누적 성적", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Surface(
                            color = Color(0xFF0D2530),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = "WAR ${String.format(Locale.US, "%.1f", warValue)}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = JetBrainsMonoFamily,
                                color = AccentCyan,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(9.dp))
                    cells.chunked(4).forEachIndexed { rowIdx, chunk ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = if (rowIdx == 0) 6.dp else 0.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            chunk.forEach { (label, value) ->
                                Surface(
                                    color = BgSub,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, BorderColor),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 9.5.sp,
                                            color = TextMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = value,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = JetBrainsMonoFamily,
                                            color = if (rowIdx == 0) AccentLime else Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. v27 코칭스태프 & 베테랑 멘토링
        item {
            SectionBox(borderColor = AccentLime.copy(alpha = 0.4f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("🎓 코칭스태프 & 베테랑 멘토링", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = AccentLime)
                        Text(
                            text = "누적 ${state.mentoringSessions}회 · 슬럼프 해제, HP+15, 컨디션·동기 100% 및 핵심 능력 +1",
                            fontSize = 10.sp,
                            color = TextSecondary
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        onClick = onRunMentoring,
                        color = AccentLime,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("mentoring_session_button")
                    ) {
                        Text(
                            text = "1:1 멘토링",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = BgMain,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        // 6. v26 2군 퓨처스 콜업 전환 · 구단 전력 보강 & 팀 케미스트리
        item {
            SectionBox(borderColor = AccentGold.copy(alpha = 0.45f)) {
                Text("🤝 로스터 콜업 · 구단 전력 보강 & 팀 케미스트리", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = AccentGold)
                Spacer(Modifier.height(4.dp))
                val boostPct = ((state.teamChemistry - 70).coerceAtLeast(0) * 0.7).roundToInt().coerceAtMost(25)
                Text(
                    text = "팀 케미스트리 ${state.teamChemistry}점 (단기전 전력 +$boostPct%) · 보강: ${if (state.rosterReinforcements.isEmpty()) "없음" else state.rosterReinforcements.joinToString(", ")}",
                    fontSize = 10.sp,
                    color = TextSecondary
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = onToggleFuturesCallup,
                        color = Color(0xFF1B152B),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Color(0xFF7C3AED)),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("toggle_futures_button")
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = if (state.isFuturesLeague) "🚀 1군 콜업 승격" else "📉 2군(퓨처스) 조정",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFDDD6FE),
                                maxLines = 1
                            )
                        }
                    }
                    Surface(
                        onClick = onReinforceRoster,
                        color = Color(0xFF1F1A10),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, AccentGold),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("reinforce_roster_button")
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = "💎 구단 전력 보강",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AccentGold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // 7. v25~v27 에이전트 옵션 협상 & 투수 로테이션/이도류 관리
        item {
            SectionBox(borderColor = AccentCyan.copy(alpha = 0.45f)) {
                Text("💼 에이전트 옵션 & 투수 로테이션/이도류 관리", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = AccentCyan)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "계약 조항: ${state.agentClauseType} | 보직: ${state.pitchingRole} · 피로도 ${state.pitcherFatigue}% (휴식 ${state.pitcherRestDays}일) · 이도류 ${if (state.twoWayEnabled) "ON" else "OFF"}",
                    fontSize = 10.sp,
                    color = TextSecondary
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        onClick = { onNegotiateClause("INCENTIVE") },
                        color = Color(0xFF122418),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, AccentLime.copy(alpha = 0.6f)),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("agent_incentive_button")
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp), contentAlignment = Alignment.Center) {
                            Text("💰 인센티브 (+3천만)", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = AccentLime, maxLines = 1)
                        }
                    }
                    Surface(
                        onClick = { onNegotiateClause("OPTOUT") },
                        color = Color(0xFF101D2A),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.6f)),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("agent_optout_button")
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp), contentAlignment = Alignment.Center) {
                            Text("🌏 옵트아웃 (+400팬)", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = AccentCyan, maxLines = 1)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        onClick = onRestRotation,
                        color = BgSub,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, BorderColor),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("rest_rotation_button")
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 4.dp, vertical = 7.dp), contentAlignment = Alignment.Center) {
                            Text("🩺 로테이션 휴식", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                        }
                    }
                    Surface(
                        onClick = onCyclePitchingRole,
                        color = BgSub,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, BorderColor),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("cycle_pitch_role_button")
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 4.dp, vertical = 7.dp), contentAlignment = Alignment.Center) {
                            Text("보직: ${state.pitchingRole}", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = AccentGold, maxLines = 1)
                        }
                    }
                    Surface(
                        onClick = onToggleTwoWay,
                        color = if (state.twoWayEnabled) Color(0xFF1A2812) else BgSub,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (state.twoWayEnabled) AccentLime else BorderColor),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("toggle_twoway_button")
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 4.dp, vertical = 7.dp), contentAlignment = Alignment.Center) {
                            Text("⚡ 이도류 ${if (state.twoWayEnabled) "ON" else "OFF"}", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = if (state.twoWayEnabled) AccentLime else TextSecondary, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetaCell(label: String, value: String, modifier: Modifier, valueColor: Color = Color.White) {
    Column(modifier = modifier) {
        Text(label, fontSize = 10.sp, color = TextSecondary)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = valueColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun StatGroupBox(
    title: String,
    rightNote: String,
    defs: List<StatDefinition>,
    state: GameState,
    effStatsMap: Map<String, Int>,
    accentColor: Color,
    barGradient: List<Color>
) {
    SectionBox(borderColor = accentColor.copy(alpha = 0.45f)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = accentColor)
            if (rightNote.isNotEmpty()) Text(rightNote, fontSize = 10.sp, color = TextSecondary)
        }
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            defs.forEach { def ->
                val eff = effStatsMap[def.key] ?: (state.stats[def.key] ?: 20)
                val baseVal = state.stats[def.key] ?: 20
                val exp = state.statExp[def.key] ?: 0
                val req = BaseballEngine.getRequiredStatExp(baseVal).coerceAtLeast(1)
                val expPct = ((exp.toDouble() / req) * 100).roundToInt().coerceIn(0, 99)
                val animatedRatio by animateFloatAsState(
                    targetValue = (eff / 100f).coerceIn(0.03f, 1f),
                    label = "statBar_${def.key}"
                )
                val gradeBadge = getSubdividedStatGrade(eff)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.width(104.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = def.name,
                            fontSize = 11.5.sp,
                            color = Color(0xFFD1D5DB),
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            color = gradeBadge.bgColor,
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.dp, gradeBadge.color.copy(alpha = 0.65f))
                        ) {
                            Text(
                                text = gradeBadge.grade,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = JetBrainsMonoFamily,
                                color = gradeBadge.color,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF0A0F1C))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedRatio)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Brush.horizontalGradient(barGradient))
                        )
                    }
                    Text(
                        text = "$eff",
                        modifier = Modifier.width(26.dp),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = gradeBadge.color,
                        fontFamily = JetBrainsMonoFamily
                    )
                    Text("$expPct%", modifier = Modifier.width(34.dp), fontSize = 9.sp, color = TextMuted, fontFamily = JetBrainsMonoFamily)
                }
            }
        }
    }
}
