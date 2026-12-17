package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCatalog
import com.example.data.GameState
import com.example.data.OwnedSkill
import com.example.data.StatDefinition
import com.example.engine.BaseballEngine
import com.example.ui.components.ClubLogoBadge
import com.example.ui.components.CrestVariant
import com.example.ui.components.GradeBadge
import com.example.ui.components.HudActionIcon3D
import com.example.ui.components.ProgressBar3D
import com.example.ui.components.SectionBox
import com.example.ui.components.SkillCardArtCanvas
import com.example.ui.components.SkillCardTooltipDialog
import com.example.ui.components.SkillTriggerBadge
import com.example.ui.components.SportsEmblemCrestCanvas
import com.example.ui.components.StatIcon3D
import com.example.ui.components.SubTabsBar
import com.example.ui.components.Surface3D
import com.example.ui.components.YearlySegmentedBar3D
import com.example.ui.components.getSkillStatPillText
import com.example.ui.components.rememberClubHudPalette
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
    onToggleTwoWay: () -> Unit = {},
    onOpenNatRankPopup: () -> Unit = {},
    onUpgradeCoreFacility: (String) -> Unit = {},
    onRunCoreFacilityTraining: (String) -> Unit = {}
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
                onOpenSkillsTab = { onSelectSubTab(InfoSubTab.SKILLS) },
                onRunMentoring = onRunMentoring,
                onToggleFuturesCallup = onToggleFuturesCallup,
                onReinforceRoster = onReinforceRoster,
                onNegotiateClause = onNegotiateClause,
                onRestRotation = onRestRotation,
                onCyclePitchingRole = onCyclePitchingRole,
                onToggleTwoWay = onToggleTwoWay,
                onOpenNatRankPopup = onOpenNatRankPopup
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
                onRunFanEvent = onRunFanEvent,
                onUpgradeCoreFacility = onUpgradeCoreFacility,
                onRunCoreFacilityTraining = onRunCoreFacilityTraining
            )
        }
    }
}

@Composable
private fun StatsSubContent(
    state: GameState,
    onOpenSkillsTab: () -> Unit,
    onRunMentoring: () -> Unit,
    onToggleFuturesCallup: () -> Unit,
    onReinforceRoster: () -> Unit,
    onNegotiateClause: (String) -> Unit,
    onRestRotation: () -> Unit,
    onCyclePitchingRole: () -> Unit,
    onToggleTwoWay: () -> Unit,
    onOpenNatRankPopup: () -> Unit
) {
    val p = state.player
    val clubPalette = rememberClubHudPalette(state)
    var inspectedSkill by remember { mutableStateOf<OwnedSkill?>(null) }
    val equippedSkills = remember(state.skills) { state.skills.filter { it.equipped }.take(4) }
    inspectedSkill?.let { target ->
        SkillCardTooltipDialog(
            skill = target,
            isActivatedNow = target.equipped,
            onDismiss = { inspectedSkill = null }
        )
    }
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
    val myNatPos = remember(p.role, p.pos, state.pitchingRole) {
        BaseballEngine.resolvePlayerNationalPosition(state)
    }
    val allNatRanking = remember(ovr, state.seasonStats, p.leagueIdx, p.worldLeagueId, p.role, p.name, p.team) {
        BaseballEngine.computeNationalTeamRanking(state, ovr, positionFilter = "ALL")
    }
    val posNatRanking = remember(ovr, state.seasonStats, p.leagueIdx, p.worldLeagueId, p.role, p.name, p.team, myNatPos) {
        BaseballEngine.computeNationalTeamRanking(state, ovr, positionFilter = myNatPos)
    }
    val myAllNatRank = allNatRanking.firstOrNull { it.isMe }?.rank ?: allNatRanking.size
    val myPosNatRank = posNatRanking.firstOrNull { it.isMe }?.rank ?: posNatRanking.size
    val natStatus = "${myAllNatRank}위 / ${myNatPos} ${myPosNatRank}위"
    val opsValue = remember(state.seasonStats, ovr, p.role) { BaseballEngine.calculatePlayerOPS(state) }
    val warValue = remember(state.seasonStats, ovr, p.role) { BaseballEngine.calculatePlayerWAR(state, ovr) }
    val fandomTier = remember(state.fans) { BaseballEngine.getFandomTierInfo(state.fans) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("info_stats_lazy_column"),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 3.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        // 1. v18 재구성된 컴팩트 기본정보 카드 (profile-compact-card)
        item {
            SectionBox(borderColor = clubPalette.borderAccent.copy(alpha = 0.72f)) {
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    ClubLogoBadge(teamName = p.team, size = 18.dp, variant = CrestVariant.CARD_MARK)
                                    Text(
                                        text = "${p.team}$squadSuffix · ${track.fullName}",
                                        fontSize = 11.sp,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        val ovrBadge = getSubdividedStatGrade(ovr)
                        Column(horizontalAlignment = Alignment.End) {
                            Text("종합 OVR", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color(0xFFE5EAF5))
                            Spacer(Modifier.height(1.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 34.dp, height = 24.dp)
                                        .background(ovrBadge.bgColor, RoundedCornerShape(6.dp))
                                        .border(1.5.dp, ovrBadge.color, RoundedCornerShape(6.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = ovrBadge.grade,
                                        style = TextStyle(
                                            fontSize = 11.sp,
                                            lineHeight = 11.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = JetBrainsMonoFamily,
                                            color = ovrBadge.color,
                                            textAlign = TextAlign.Center,
                                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                                        ),
                                        maxLines = 1,
                                        softWrap = false
                                    )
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

                    Spacer(Modifier.height(5.dp))

                    val metaRows = listOf(
                        listOf(
                            "포지션" to if (p.role == "batter") "${p.pos} (${state.battingOrder}번)" else "${p.pos} 투수",
                            "투타 유형" to p.battingThrowing,
                            "소속 구분" to gradeLabel
                        ),
                        listOf(
                            "국적" to "🇰🇷 대한민국",
                            "리그 경기수" to "${track.gamesPerSeason}경기제",
                            "전체 / 포지션 랭킹" to natStatus
                        )
                    )
                    metaRows.forEachIndexed { rIdx, rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = if (rIdx == 0) 3.dp else 0.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            rowItems.forEachIndexed { cIdx, (label, value) ->
                                val isHighlight = rIdx == 1 && cIdx == 2
                                Surface3D(
                                    cornerRadius = 8.dp,
                                    topColor = if (isHighlight) Color(0xFF132C3D) else Color(0xFF1A1F2B),
                                    bottomColor = if (isHighlight) Color(0xFF091722) else Color(0xFF0E1118),
                                    borderColor = if (isHighlight) AccentCyan.copy(alpha = 0.7f) else BorderColor,
                                    lipColor = Color(0xFF05070B),
                                    lipDepth = 2.dp,
                                    elevation = 3.dp,
                                    onClick = if (isHighlight) onOpenNatRankPopup else null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .then(
                                            if (isHighlight) Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("info_nat_rank_cell")
                                            else Modifier
                                        )
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)) {
                                        Text(
                                            text = label,
                                            fontSize = 9.sp,
                                            color = if (isHighlight) AccentCyan else TextMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.height(1.dp))
                                        Text(
                                            text = if (isHighlight) "$value ▸" else value,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isHighlight) AccentLime else Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(4.dp))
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
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${p.height}cm · ${p.weight}kg (${p.bodyType}) · 팬 ${GameCatalog.formatNumber(state.fans)}명 (${fandomTier.tierName.substringBefore(" ")})",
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

                    Spacer(Modifier.height(4.dp))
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
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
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

        // 장착 중인 스킬카드 실시간 3D 스트립 (터치 시 상세 툴팁)
        item {
            SectionBox(
                borderColor = clubPalette.borderAccent.copy(alpha = 0.65f),
                modifier = Modifier.testTag("info_equipped_skills_strip")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        HudActionIcon3D(kind = "diamond", tint = AccentGold, size = 14.dp)
                        Text(
                            text = "장착 스킬카드 (${equippedSkills.size}/4)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                    Surface3D(
                        onClick = onOpenSkillsTab,
                        cornerRadius = 6.dp,
                        topColor = clubPalette.panelTop,
                        bottomColor = clubPalette.panelBottom,
                        borderColor = clubPalette.borderAccent.copy(alpha = 0.75f),
                        lipDepth = 1.dp,
                        elevation = 2.dp,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("info_manage_skills_button")
                    ) {
                        Text(
                            text = "스킬 관리 ▸",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = clubPalette.rimBright,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                if (equippedSkills.isEmpty()) {
                    Text(
                        text = "장착된 스킬카드가 없습니다. 스킬 탭에서 카드를 장착하세요.",
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        equippedSkills.forEach { sk ->
                            val grade = remember(sk.grade) { GameCatalog.normalizeSkillGrade(sk.grade) }
                            val cat = remember(sk) { GameCatalog.resolveSkillTriggerCategory(sk) }
                            val borderTint = when (grade) {
                                "레전드" -> GradeSS
                                "플래티넘" -> GradeS
                                "골드" -> Color(0xFFF59E0B)
                                else -> clubPalette.borderAccent
                            }
                            Surface3D(
                                onClick = { inspectedSkill = sk },
                                cornerRadius = 8.dp,
                                topColor = clubPalette.panelTop,
                                bottomColor = clubPalette.panelBottom,
                                borderColor = borderTint,
                                lipColor = clubPalette.lipShadow,
                                lipDepth = 2.dp,
                                elevation = 3.dp,
                                metallicStitch = grade == "레전드" || grade == "플래티넘",
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("info_equipped_skill_${sk.uid}")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(62.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                ) {
                                    SkillCardArtCanvas(
                                        grade = grade,
                                        iconType = sk.icon,
                                        motif = cat.motif,
                                        modifier = Modifier.matchParentSize()
                                    )
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color(0x7806080D))
                                            .padding(horizontal = 3.dp, vertical = 3.dp),
                                        verticalArrangement = Arrangement.SpaceBetween,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            GradeBadge(grade)
                                            SkillTriggerBadge(
                                                triggerLabel = cat.label,
                                                motif = cat.motif,
                                                activeNow = true,
                                                compact = true
                                            )
                                        }
                                        Text(
                                            text = sk.name,
                                            fontSize = 8.6.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = getSkillStatPillText(sk),
                                            fontSize = 7.6.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = AccentLime,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                        repeat((4 - equippedSkills.size).coerceAtLeast(0)) {
                            Spacer(Modifier.weight(1f))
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
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        HudActionIcon3D(kind = "target", tint = AccentSky, size = 14.dp)
                        Text("세부 능력치 (8항목 정밀 수치)", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                    Text("실시간 반영", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF38BDF8))
                }
                Spacer(Modifier.height(4.dp))
                subItems.chunked(2).forEachIndexed { idx, pair ->
                    val subIconKeys = mapOf(
                        "타구 속도" to "exitVelo",
                        "선구안" to "eyeDiscipline",
                        "직구 구속/위력" to "fastballVelo",
                        "변화구 커맨드" to "breakingBall",
                        "수비 범위" to "rangeFactor",
                        "어깨 송구력" to "armStrength",
                        "도루 센스" to "stealSense",
                        "승부처 집중력" to "clutchFocus"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = if (idx < 3) 3.dp else 0.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        pair.forEach { (label, value) ->
                            val animRatio by animateFloatAsState(
                                targetValue = (value / 100f).coerceIn(0.05f, 1f),
                                label = "subStat_$label"
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        StatIcon3D(statKey = subIconKeys[label] ?: "clutchFocus", size = 12.dp)
                                        Text(label, fontSize = 10.5.sp, color = TextSecondary, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Text(
                                        text = "$value",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = JetBrainsMonoFamily,
                                        color = if (value >= 70) Color(0xFF38BDF8) else Color(0xFF7DD3FC)
                                    )
                                }
                                Spacer(Modifier.height(1.5.dp))
                                ProgressBar3D(
                                    progress = animRatio,
                                    fillColors = listOf(Color(0xFF0284C7), Color(0xFF38BDF8)),
                                    height = 6.dp,
                                    cornerRadius = 3.dp,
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
                    Text("구종", fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = AccentIndigo)
                    Spacer(Modifier.height(4.dp))
                    state.pitches.forEach { pt ->
                        Surface3D(
                            cornerRadius = 10.dp,
                            topColor = Color(0xFF1D2338),
                            bottomColor = Color(0xFF101320),
                            borderColor = AccentIndigo.copy(alpha = 0.55f),
                            lipColor = Color(0xFF060810),
                            lipDepth = 2.5.dp,
                            elevation = 4.dp,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 3.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 6.dp),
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
        Spacer(Modifier.height(2.dp))
        // Compact yearly growth color legend row: baseline is always previous year (yearStartStats)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(accentColor))
                Text("초기/기본(직전년도)", fontSize = 9.sp, color = TextSecondary)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(CurrentYearGrowthColor))
                Text("올해", fontSize = 9.sp, color = CurrentYearGrowthColor, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(3.dp))
        Column(verticalArrangement = Arrangement.spacedBy(2.5.dp)) {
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
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.width(108.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 30.dp, height = 19.dp)
                                .background(gradeBadge.bgColor, RoundedCornerShape(5.dp))
                                .border(1.5.dp, gradeBadge.color, RoundedCornerShape(5.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = gradeBadge.grade,
                                style = TextStyle(
                                    fontSize = 10.sp,
                                    lineHeight = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = gradeBadge.color,
                                    textAlign = TextAlign.Center,
                                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                                ),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        StatIcon3D(statKey = def.key, size = 12.dp)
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
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        YearlySegmentedBar3D(
                            baseRatio = animOriginRatio,
                            yearlySegments = segments,
                            bonusRatio = (equipBonus / 100f).coerceAtLeast(0f),
                            baseColors = barGradient,
                            height = 10.dp,
                            cornerRadius = 5.dp,
                            modifier = Modifier.weight(0.76f)
                        )
                        Row(
                            modifier = Modifier.weight(0.30f).widthIn(min = 66.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                text = "$eff",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (eff > 100) Color(0xFFFDE047) else gradeBadge.color,
                                fontFamily = JetBrainsMonoFamily,
                                maxLines = 1,
                                softWrap = false
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = gainText,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Black,
                                color = gainColor,
                                fontFamily = JetBrainsMonoFamily,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                    Text(
                        text = if (baseVal >= 100) "MAX" else "$expPct%",
                        modifier = Modifier.width(30.dp),
                        fontSize = 8.5.sp,
                        color = if (baseVal >= 100) AccentGold else AccentSky.copy(alpha = 0.85f),
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = if (baseVal >= 100) FontWeight.Black else FontWeight.Normal,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}
