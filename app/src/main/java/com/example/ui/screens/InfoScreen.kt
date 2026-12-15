package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Brush
import androidx.compose.runtime.Composable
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
import com.example.ui.components.HeroRoomCanvas
import com.example.ui.components.SectionBox
import com.example.ui.components.SubTabsBar
import com.example.ui.theme.*
import com.example.viewmodel.InfoSubTab
import com.example.viewmodel.ItemSubMode
import com.example.viewmodel.SkillSubMode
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
    onTrainCoreFacility: (String) -> Unit,
    onUpgradeCoreFacility: (String) -> Unit,
    onBuyInvestment: (String) -> Unit,
    onRunFanEvent: (String) -> Unit,
    onRunRomanceTraining: () -> Unit,
    onRunPartTimeJob: (String) -> Unit,
    onInteractBond: (String) -> Unit,
    onOpenCreateModal: () -> Unit = {},
    onDeleteCharacterClick: () -> Unit = {},
    onRequestTrade: () -> Unit = {}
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
                InfoSubTab.ITEMS to "아이템",
                InfoSubTab.BONDS to "교우"
            ),
            selected = subTab,
            onSelect = onSelectSubTab
        )

        when (subTab) {
            InfoSubTab.STATS -> StatsSubContent(
                state = state,
                onOpenCreateModal = onOpenCreateModal,
                onDeleteCharacterClick = onDeleteCharacterClick,
                onRequestTrade = onRequestTrade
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
                onTrainCoreFacility = onTrainCoreFacility,
                onUpgradeCoreFacility = onUpgradeCoreFacility,
                onBuyInvestment = onBuyInvestment,
                onRunFanEvent = onRunFanEvent,
                onRunRomanceTraining = onRunRomanceTraining,
                onRunPartTimeJob = onRunPartTimeJob
            )
            InfoSubTab.BONDS -> BondsSubContent(
                state = state,
                onInteractBond = onInteractBond,
                onRunRomanceTraining = onRunRomanceTraining
            )
        }
    }
}

@Composable
private fun StatsSubContent(
    state: GameState,
    onOpenCreateModal: () -> Unit,
    onDeleteCharacterClick: () -> Unit,
    onRequestTrade: () -> Unit
) {
    val p = state.player
    val ovr = remember(state.stats, state.equippedItems, state.skills, p.role, state.activeBuffId) {
        BaseballEngine.calculateOVR(state)
    }
    val subStats = remember(state.stats, state.equippedItems, state.skills, state.activeBuffId) {
        BaseballEngine.computeSubStats(state)
    }
    val league = GameCatalog.LEAGUES.getOrElse(p.leagueIdx) { GameCatalog.LEAGUES[0] }
    val leagueAvgOvr = BaseballEngine.getLeagueAverageOvr(p.leagueIdx)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // v15 캐릭터 관리 바 (새 유망주 생성 / 캐릭터 삭제)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenCreateModal,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB), contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1.2f).heightIn(min = 44.dp).testTag("info_create_player_button")
                ) {
                    Text("✨ 새 유망주 생성", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
                Button(
                    onClick = onDeleteCharacterClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626), contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 44.dp).testTag("info_delete_character_button")
                ) {
                    Text("🗑️ 캐릭터 삭제", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        item {
            SectionBox {
                Text("기본 정보", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(width = 100.dp, height = 114.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFF374151))
                    ) {
                        val brand = remember(state.activeIntlEvent, p.team) {
                            GameCatalog.getTeamBrand(if (state.activeIntlEvent != null) "대한민국 대표팀" else p.team)
                        }
                        val powerStatVal = remember(state.stats, state.equippedItems, state.skills) {
                            BaseballEngine.getEffectiveStat(state, "power")
                        }
                        val weatherOpt = remember(state.weatherName) {
                            BaseballEngine.getWeatherOption(state)
                        }
                        HeroRoomCanvas(
                            isPro = p.leagueIdx >= 3,
                            isDay = state.date.timeSlot == "주간",
                            role = p.role,
                            pos = p.pos,
                            condition = state.resources.condition,
                            teamColor = Color(brand.accentHex),
                            jerseyNumber = p.jerseyNumber,
                            teamCode = brand.code,
                            ovr = ovr,
                            powerStat = powerStatVal,
                            weatherTopColor = Color(weatherOpt.skyTopHex),
                            weatherBottomColor = Color(weatherOpt.skyBottomHex)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text("${p.jerseyNumber} ${p.name}", fontSize = 17.sp, fontWeight = FontWeight.Black, color = Color.White)
                        val squadSuffix = if (state.isFuturesLeague) " · 2군 퓨처스" else ""
                        Text(
                            text = if (p.role == "batter") "${p.team}$squadSuffix · ${p.pos} · ${state.battingOrder}번타자" else "${p.team}$squadSuffix · ${p.pos} 투수",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MetaCell("키", "${p.height}cm", Modifier.weight(1f))
                            MetaCell("몸무게", "${p.weight}kg", Modifier.weight(1f))
                            MetaCell("OVR", "$ovr", Modifier.weight(1f), valueColor = AccentLime)
                        }
                        Spacer(Modifier.height(8.dp))
                        if (p.role == "batter") {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MetaCell("명성", p.fameRank, Modifier.weight(1f))
                                MetaCell("학업", p.academic, Modifier.weight(1f))
                                MetaCell("부상위험", p.injuryRisk, Modifier.weight(1f), valueColor = GradeB)
                            }
                            Spacer(Modifier.height(8.dp))
                            Text("출전 전망", fontSize = 10.sp, color = TextSecondary)
                            Text(p.outlook, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        } else {
                            val avgVel = 126 + (BaseballEngine.getEffectiveStat(state, "velocity") * 0.35).roundToInt()
                            val maxVel = avgVel + 4
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MetaCell("명성", p.fameRank, Modifier.weight(1f))
                                MetaCell("평균구속", "$avgVel km/h", Modifier.weight(1f))
                                MetaCell("최고구속", "$maxVel km/h", Modifier.weight(1f), valueColor = AccentLime)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MetaCell("팬수", "${GameCatalog.formatNumber(state.fans)}명", Modifier.weight(1f), valueColor = Color(0xFFF472B6))
                            val relLabel = if (!state.spouseName.isNullOrBlank()) {
                                "${state.relationshipStatus} (${state.spouseName.substringBefore(" ")})"
                            } else {
                                state.relationshipStatus
                            }
                            MetaCell(
                                "연애/결혼",
                                relLabel,
                                Modifier.weight(1f),
                                valueColor = if (state.relationshipStatus == "싱글") Color.White else Color(0xFFFB7185)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        val fandomTier = remember(state.fans) { BaseballEngine.getFandomTierInfo(state.fans) }
                        Surface(
                            color = Color(0xFF171020),
                            shape = RoundedCornerShape(7.dp),
                            border = BorderStroke(1.dp, Color(0x55F472B6)),
                            modifier = Modifier.fillMaxWidth().testTag("info_fandom_tier_card")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 5.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "💖 ${fandomTier.tierName} (다음 ${GameCatalog.formatNumber(fandomTier.nextTarget)}명)",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFBCFE8),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "스폰서 +${GameCatalog.formatNumber(fandomTier.sponsorBonus)}원",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AccentLime,
                                    fontFamily = JetBrainsMonoFamily
                                )
                            }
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
            SectionBox(borderColor = Color(0x5510B981)) {
                Row(
                    modifier = Modifier.fillMaxWidth().testTag("info_substats_card"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🔬 세부 능력치 (8항목 정밀 수치)", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text("실시간 반영", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF34D399))
                }
                Spacer(Modifier.height(8.dp))
                subItems.chunked(2).forEachIndexed { idx, pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = if (idx < 3) 6.dp else 0.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { (label, value) ->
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
                                        color = if (value >= 70) AccentLime else Color(0xFF34D399)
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
                                            .fillMaxWidth((value / 99f).coerceIn(0.05f, 1f))
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(Brush.horizontalGradient(listOf(Color(0xFF10B981), AccentLime)))
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // v15 구단 포지션 뎁스 경쟁 & 트레이드 시장
        item {
            val rival1Ovr = maxOf(48, leagueAvgOvr - 2)
            val rival2Ovr = maxOf(45, leagueAvgOvr - 6)
            SectionBox(borderColor = AccentGold.copy(alpha = 0.55f)) {
                Row(
                    modifier = Modifier.fillMaxWidth().testTag("info_roster_depth_card"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("📋 구단 포지션 뎁스 & 트레이드", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Button(
                        onClick = onRequestTrade,
                        colors = ButtonDefaults.buttonColors(containerColor = AccentGold, contentColor = Color.Black),
                        shape = RoundedCornerShape(7.dp),
                        contentPadding = PaddingValues(horizontal = 9.dp, vertical = 4.dp),
                        modifier = Modifier.heightIn(min = 32.dp).testTag("info_request_trade_button")
                    ) {
                        Text("🔄 트레이드", fontSize = 10.sp, fontWeight = FontWeight.Black)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = Color(0xFF0A0F1C),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("소속: ${p.team} (${league.name})", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (!state.isFuturesLeague) "1군 주전 확보" else "2군 콜업 경쟁중",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (!state.isFuturesLeague) AccentLime else AccentGold
                            )
                        }
                        Text("1순위(주전): ${if (ovr >= rival1Ovr) p.name else "팀 베테랑 주전"} (OVR ${maxOf(ovr, rival1Ovr)})", fontSize = 11.sp, color = Color(0xFFE2E8F0))
                        Text("2순위(백업): ${if (ovr >= rival1Ovr) "팀 백업 경쟁자" else p.name} (OVR ${minOf(ovr, rival1Ovr)})", fontSize = 11.sp, color = TextSecondary)
                        Text("3순위(육성): 구단 신인 유망주 (OVR $rival2Ovr)", fontSize = 11.sp, color = TextSecondary)
                    }
                }
            }
        }

        if (p.role == "batter") {
            item { StatGroupBox("타격 능력", "수치 / 다음레벨 EXP%", GameCatalog.BATTER_BATTING_STATS, state) }
            item { StatGroupBox("패시브", "", GameCatalog.BATTER_PASSIVE_STATS, state) }
            item { StatGroupBox("수비 능력", "", GameCatalog.BATTER_FIELDING_STATS, state) }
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
            item { StatGroupBox("투구 능력", "수치 / 다음레벨 EXP%", GameCatalog.PITCHER_PITCHING_STATS, state) }
            item { StatGroupBox("패시브", "", GameCatalog.PITCHER_PASSIVE_STATS, state) }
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
    state: GameState
) {
    SectionBox {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            if (rightNote.isNotEmpty()) Text(rightNote, fontSize = 10.sp, color = TextSecondary)
        }
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            defs.forEach { def ->
                val eff = BaseballEngine.getEffectiveStat(state, def.key)
                val baseVal = state.stats[def.key] ?: 20
                val exp = state.statExp[def.key] ?: 0
                val req = BaseballEngine.getRequiredStatExp(baseVal).coerceAtLeast(1)
                val expPct = ((exp.toDouble() / req) * 100).roundToInt().coerceIn(0, 99)
                val fillColor = when {
                    eff >= 70 -> AccentLime
                    eff >= 35 -> Color(0xFFE5E7EB)
                    else -> GradeC
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(def.name, modifier = Modifier.width(78.dp), fontSize = 12.sp, color = Color(0xFFD1D5DB), fontWeight = FontWeight.SemiBold)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0xFF232733))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth((eff / 100f).coerceIn(0f, 1f))
                                .background(fillColor)
                        )
                    }
                    Text("$eff", modifier = Modifier.width(26.dp), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, fontFamily = JetBrainsMonoFamily)
                    Text("$expPct%", modifier = Modifier.width(34.dp), fontSize = 9.sp, color = TextMuted, fontFamily = JetBrainsMonoFamily)
                }
            }
        }
    }
}
