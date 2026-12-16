package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCatalog
import com.example.data.GameState
import com.example.data.StatDefinition
import com.example.engine.BaseballEngine
import com.example.ui.components.ProgressBar3D
import com.example.ui.components.SectionBox
import com.example.ui.components.SportsEmblemCrestCanvas
import com.example.ui.components.SubTabsBar
import com.example.ui.components.Surface3D
import com.example.ui.components.YearlySegmentedBar3D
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
                            SportsEmblemCrestCanvas(
                                teamName = p.team,
                                role = p.role,
                                pos = p.pos,
                                gradeOrOvrLabel = getSubdividedStatGrade(ovr).grade,
                                size = 60.dp
                            )
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface3D(
                                        cornerRadius = 6.dp,
                                        topColor = Color(0xFFD6FF47),
                                        bottomColor = Color(0xFF8CC910),
                                        borderColor = Color(0xFFEFFF9E),
                                        lipColor = Color(0xFF4F7007),
                                        lipDepth = 1.5.dp,
                                        elevation = 3.dp,
                                        glowColor = AccentLime
                                    ) {
                                        Text(
                                            text = "#${p.jerseyNumber}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = SportsSerifFontFamily,
                                            color = BgMain,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = p.name,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                                val squadSuffix = if (state.isFuturesLeague && !BaseballEngine.isAmateurLeague(state)) " · 2군 퓨처스" else ""
                                Text(
                                    text = "${p.team}$squadSuffix · ${track.fullName}",
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        val ovrBadge = getSubdividedStatGrade(ovr)
                        Column(horizontalAlignment = Alignment.End) {
                            Text("종합 OVR", fontSize = 9.5.sp, color = TextMuted)
                            Spacer(Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Surface3D(
                                    cornerRadius = 5.dp,
                                    topColor = ovrBadge.bgColor,
                                    bottomColor = Color(0xFF0C0F18),
                                    borderColor = ovrBadge.color.copy(alpha = 0.85f),
                                    lipDepth = 1.dp,
                                    elevation = 2.dp,
                                    modifier = Modifier.size(width = 32.dp, height = 20.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = ovrBadge.grade,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = JetBrainsMonoFamily,
                                            color = ovrBadge.color,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                                Text(
                                    text = "$ovr",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = SportsSerifFontFamily,
                                    color = AccentLime
                                )
                            }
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
                                Surface3D(
                                    cornerRadius = 8.dp,
                                    topColor = Color(0xFF1A1F2B),
                                    bottomColor = Color(0xFF0E1118),
                                    borderColor = BorderColor,
                                    lipColor = Color(0xFF05070B),
                                    lipDepth = 2.dp,
                                    elevation = 3.dp,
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
                    Surface3D(
                        cornerRadius = 9.dp,
                        topColor = Color(0xFF2D162E),
                        bottomColor = Color(0xFF170B18),
                        borderColor = AccentPink.copy(alpha = 0.72f),
                        lipColor = Color(0xFF0A050B),
                        lipDepth = 2.dp,
                        elevation = 4.dp,
                        glowColor = AccentPink,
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
                    Surface3D(
                        cornerRadius = 9.dp,
                        topColor = Color(0xFF142438),
                        bottomColor = Color(0xFF0A121D),
                        borderColor = AccentSky.copy(alpha = 0.65f),
                        lipColor = Color(0xFF04080F),
                        lipDepth = 2.dp,
                        elevation = 4.dp,
                        glowColor = AccentSky,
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
                                color = AccentSky
                            )
                            Text(
                                text = "라이벌 ${state.rivalTeam} (${state.derbyWins}승) · ${if (state.injuryWeeks > 0) "재활 ${state.injuryWeeks}주" else "건강 양호"}",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (state.injuryWeeks > 0) AccentRose else Color(0xFFBAE6FD),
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
                                targetValue = (value / 100f).coerceIn(0.05f, 1f),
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
                                ProgressBar3D(
                                    progress = animRatio,
                                    fillColors = listOf(Color(0xFF0284C7), Color(0xFF38BDF8)),
                                    height = 7.dp,
                                    cornerRadius = 4.dp,
                                    modifier = Modifier.fillMaxWidth()
                                )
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
                SectionBox(borderColor = AccentIndigo.copy(alpha = 0.55f)) {
                    Text("구종", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = AccentIndigo)
                    Spacer(Modifier.height(10.dp))
                    state.pitches.forEach { pt ->
                        Surface3D(
                            cornerRadius = 10.dp,
                            topColor = Color(0xFF1D2338),
                            bottomColor = Color(0xFF101320),
                            borderColor = AccentIndigo.copy(alpha = 0.55f),
                            lipColor = Color(0xFF060810),
                            lipDepth = 3.dp,
                            elevation = 4.dp,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(pt.name, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                    Spacer(Modifier.width(6.dp))
                                    Text(pt.tag, fontSize = 11.sp, color = AccentSky)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface3D(
                                        cornerRadius = 5.dp,
                                        topColor = Color(0xFF333C58),
                                        bottomColor = Color(0xFF1D2234),
                                        borderColor = AccentIndigo,
                                        lipDepth = 1.dp,
                                        elevation = 2.dp
                                    ) {
                                        Text(pt.grade, fontSize = 12.sp, fontWeight = FontWeight.Black, color = AccentGold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                    }
                                    Text("숙련 ${pt.mastery}%", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = AccentEmerald)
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
                        Surface3D(
                            cornerRadius = 7.dp,
                            topColor = Color(0xFF143547),
                            bottomColor = Color(0xFF091B26),
                            borderColor = AccentCyan.copy(alpha = 0.8f),
                            lipColor = Color(0xFF040D14),
                            lipDepth = 2.dp,
                            elevation = 3.dp,
                            glowColor = AccentCyan
                        ) {
                            Text(
                                text = "WAR ${String.format(Locale.US, "%.1f", warValue)}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = JetBrainsMonoFamily,
                                color = AccentCyan,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(9.dp))
                    cells.chunked(4).forEachIndexed { rowIdx, chunk ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = if (rowIdx == 0) 6.dp else 0.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            chunk.forEachIndexed { colIdx, (label, value) ->
                                val tileAccent = when {
                                    rowIdx == 0 && colIdx == 0 -> AccentLime
                                    rowIdx == 0 && colIdx == 1 -> AccentGold
                                    rowIdx == 0 && colIdx == 2 -> AccentSky
                                    rowIdx == 0 -> AccentEmerald
                                    else -> AccentIndigo
                                }
                                Surface3D(
                                    cornerRadius = 9.dp,
                                    topColor = Color(0xFF1D2333),
                                    bottomColor = Color(0xFF0E121A),
                                    borderColor = tileAccent.copy(alpha = if (rowIdx == 0) 0.55f else 0.35f),
                                    lipColor = Color(0xFF05070B),
                                    lipDepth = 2.dp,
                                    elevation = 4.dp,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 9.5.sp,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = value,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = JetBrainsMonoFamily,
                                            color = if (rowIdx == 0) tileAccent else Color.White,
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
            SectionBox(borderColor = AccentEmerald.copy(alpha = 0.55f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("🎓 코칭스태프 & 베테랑 멘토링", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = AccentEmerald)
                        Text(
                            text = "누적 ${state.mentoringSessions}회 · 슬럼프 해제, HP+15, 컨디션·동기 100% 및 핵심 능력 +1",
                            fontSize = 10.sp,
                            color = TextSecondary
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Surface3D(
                        cornerRadius = 9.dp,
                        topColor = Color(0xFF34D399),
                        bottomColor = Color(0xFF059669),
                        borderColor = Color(0xFFA7F3D0),
                        lipColor = Color(0xFF064E3B),
                        lipDepth = 3.dp,
                        elevation = 5.dp,
                        glowColor = AccentEmerald,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("mentoring_session_button"),
                        onClick = onRunMentoring
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = "1:1 멘토링",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = BgMain
                            )
                        }
                    }
                }
            }
        }

        // 6. v26 2군 퓨처스 콜업 전환 · 구단 전력 보강 & 팀 케미스트리
        item {
            SectionBox(borderColor = AccentGold.copy(alpha = 0.55f)) {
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
                    if (!BaseballEngine.isAmateurLeague(state)) {
                        Surface3D(
                            cornerRadius = 9.dp,
                            topColor = Color(0xFF2E1E59),
                            bottomColor = Color(0xFF191033),
                            borderColor = AccentPurple,
                            lipColor = Color(0xFF0C061C),
                            lipDepth = 3.dp,
                            elevation = 4.dp,
                            glowColor = AccentPurple,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("toggle_futures_button"),
                            onClick = onToggleFuturesCallup
                        ) {
                            Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 9.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (state.isFuturesLeague) "🚀 1군 콜업 승격" else "📉 2군(퓨처스) 조정",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFE9D5FF),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Surface3D(
                        cornerRadius = 9.dp,
                        topColor = Color(0xFF3A2B12),
                        bottomColor = Color(0xFF1F1607),
                        borderColor = AccentGold,
                        lipColor = Color(0xFF0F0A03),
                        lipDepth = 3.dp,
                        elevation = 4.dp,
                        glowColor = AccentGold,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("reinforce_roster_button"),
                        onClick = onReinforceRoster
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 9.dp), contentAlignment = Alignment.Center) {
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
            SectionBox(borderColor = AccentCyan.copy(alpha = 0.55f)) {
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
                    Surface3D(
                        cornerRadius = 9.dp,
                        topColor = Color(0xFF1C3515),
                        bottomColor = Color(0xFF0E1D0B),
                        borderColor = AccentLime.copy(alpha = 0.8f),
                        lipColor = Color(0xFF060E04),
                        lipDepth = 3.dp,
                        elevation = 4.dp,
                        glowColor = AccentLime,
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("agent_incentive_button"),
                        onClick = { onNegotiateClause("INCENTIVE") }
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text("💰 인센티브 (+3천만)", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = AccentLime, maxLines = 1)
                        }
                    }
                    Surface3D(
                        cornerRadius = 9.dp,
                        topColor = Color(0xFF132D44),
                        bottomColor = Color(0xFF091826),
                        borderColor = AccentCyan.copy(alpha = 0.8f),
                        lipColor = Color(0xFF040C14),
                        lipDepth = 3.dp,
                        elevation = 4.dp,
                        glowColor = AccentCyan,
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("agent_optout_button"),
                        onClick = { onNegotiateClause("OPTOUT") }
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text("🌏 옵트아웃 (+400팬)", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = AccentCyan, maxLines = 1)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface3D(
                        cornerRadius = 9.dp,
                        topColor = Color(0xFF192B3D),
                        bottomColor = Color(0xFF0D1723),
                        borderColor = AccentTeal.copy(alpha = 0.7f),
                        lipColor = Color(0xFF050A10),
                        lipDepth = 2.dp,
                        elevation = 3.dp,
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("rest_rotation_button"),
                        onClick = onRestRotation
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text("🩺 로테이션 휴식", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = AccentTeal, maxLines = 1)
                        }
                    }
                    Surface3D(
                        cornerRadius = 9.dp,
                        topColor = Color(0xFF2D2514),
                        bottomColor = Color(0xFF181409),
                        borderColor = AccentOrange.copy(alpha = 0.75f),
                        lipColor = Color(0xFF0A0804),
                        lipDepth = 2.dp,
                        elevation = 3.dp,
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("cycle_pitch_role_button"),
                        onClick = onCyclePitchingRole
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text("보직: ${state.pitchingRole}", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = AccentOrange, maxLines = 1)
                        }
                    }
                    Surface3D(
                        cornerRadius = 9.dp,
                        topColor = if (state.twoWayEnabled) Color(0xFF223613) else Color(0xFF212636),
                        bottomColor = if (state.twoWayEnabled) Color(0xFF111C08) else Color(0xFF11141E),
                        borderColor = if (state.twoWayEnabled) AccentLime else AccentIndigo.copy(alpha = 0.6f),
                        lipColor = Color(0xFF05070B),
                        lipDepth = 2.dp,
                        elevation = 3.dp,
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("toggle_twoway_button"),
                        onClick = onToggleTwoWay
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text("⚡ 이도류 ${if (state.twoWayEnabled) "ON" else "OFF"}", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = if (state.twoWayEnabled) AccentLime else AccentIndigo, maxLines = 1)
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

@OptIn(ExperimentalLayoutApi::class)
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
    SectionBox(borderColor = accentColor.copy(alpha = 0.55f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = accentColor)
            if (rightNote.isNotEmpty()) Text(rightNote, fontSize = 10.sp, color = TextSecondary)
        }
        Spacer(Modifier.height(6.dp))
        // Compact yearly growth color legend row: baseline is always previous year (yearStartStats)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(accentColor))
                Text("초기/기본(직전년도)", fontSize = 9.sp, color = TextSecondary)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(CurrentYearGrowthColor))
                Text("올해(${state.date.year % 100}년)", fontSize = 9.sp, color = CurrentYearGrowthColor, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
            defs.forEach { def ->
                val baseVal = (state.stats[def.key] ?: 20).coerceIn(1, 100)
                val eff = effStatsMap[def.key] ?: baseVal
                val prevYearBase = (state.yearStartStats[def.key] ?: baseVal).coerceIn(0, 100)
                val curYearGain = (baseVal - prevYearBase).coerceAtLeast(0)
                val equipBonus = (eff - baseVal).coerceAtLeast(0)

                val exp = state.statExp[def.key] ?: 0
                val req = BaseballEngine.getRequiredStatExp(baseVal).coerceAtLeast(1)
                val expPct = ((exp.toDouble() / req) * 100).roundToInt().coerceIn(0, 99)

                val animOriginRatio by animateFloatAsState(
                    targetValue = (prevYearBase / 100f).coerceIn(0.02f, 1f),
                    label = "statOrigin_${def.key}"
                )
                val segments = if (curYearGain > 0) {
                    listOf((curYearGain / 100f) to CurrentYearGrowthColor)
                } else {
                    emptyList()
                }
                val gradeBadge = getSubdividedStatGrade(eff)
                val raisedAmount = eff - prevYearBase
                val gainText = when {
                    raisedAmount > 0 -> "+$raisedAmount"
                    raisedAmount < 0 -> "$raisedAmount"
                    else -> "+0"
                }
                val gainColor = when {
                    raisedAmount > 0 -> if (gradeBadge.color == AccentGold || gradeBadge.color == AccentOrange) AccentCyan else AccentGold
                    raisedAmount < 0 -> AccentRed
                    else -> TextMuted
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.width(104.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Surface3D(
                            cornerRadius = 5.dp,
                            topColor = gradeBadge.bgColor,
                            bottomColor = Color(0xFF0C0F18),
                            borderColor = gradeBadge.color.copy(alpha = 0.85f),
                            lipDepth = 1.dp,
                            elevation = 2.dp,
                            modifier = Modifier.size(width = 32.dp, height = 20.dp)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = gradeBadge.grade,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = gradeBadge.color,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                        Text(
                            text = def.name,
                            fontSize = 11.sp,
                            color = Color(0xFFE2E8F0),
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        YearlySegmentedBar3D(
                            baseRatio = animOriginRatio,
                            yearlySegments = segments,
                            bonusRatio = (equipBonus / 100f).coerceAtLeast(0f),
                            baseColors = barGradient,
                            height = 11.dp,
                            cornerRadius = 5.dp,
                            modifier = Modifier.weight(0.76f)
                        )
                        Row(
                            modifier = Modifier.weight(0.26f).widthIn(min = 58.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                text = "$eff",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = gradeBadge.color,
                                fontFamily = JetBrainsMonoFamily,
                                maxLines = 1,
                                softWrap = false
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = gainText,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = gainColor,
                                fontFamily = JetBrainsMonoFamily,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                    Text(
                        text = "$expPct%",
                        modifier = Modifier.width(28.dp),
                        fontSize = 8.5.sp,
                        color = AccentSky.copy(alpha = 0.85f),
                        fontFamily = JetBrainsMonoFamily,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}
