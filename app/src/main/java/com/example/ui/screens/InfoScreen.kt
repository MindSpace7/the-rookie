package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
    onToggleCombine: (String) -> Unit,
    onSelectAllCombine: () -> Unit,
    onClearCombine: () -> Unit,
    onExecuteCombine: () -> Unit,
    onSelectItemMode: (ItemSubMode) -> Unit,
    onBuyEquipment: (String) -> Unit,
    onToggleEquipItem: (String) -> Unit,
    onBuyFacility: (String) -> Unit,
    onInteractBond: (String) -> Unit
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
            InfoSubTab.STATS -> StatsSubContent(state)
            InfoSubTab.SKILLS -> SkillsSubContent(
                state = state,
                mode = skillSubMode,
                filterGrade = skillFilterGrade,
                selectedCombineUids = selectedCombineUids,
                onSelectMode = onSelectSkillMode,
                onSelectGrade = onSelectSkillGrade,
                onToggleEquip = onToggleEquipSkill,
                onDraw = onDrawSkillCards,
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
                onBuyFacility = onBuyFacility
            )
            InfoSubTab.BONDS -> BondsSubContent(state, onInteractBond = onInteractBond)
        }
    }
}

@Composable
private fun StatsSubContent(state: GameState) {
    val p = state.player
    val ovr = remember(state.stats, state.equippedItems, state.skills, p.role) {
        BaseballEngine.calculateOVR(state)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
                        HeroRoomCanvas(
                            isPro = p.leagueIdx >= 3,
                            isDay = state.date.timeSlot == "주간",
                            role = p.role,
                            pos = p.pos,
                            condition = state.resources.condition,
                            teamColor = Color(GameCatalog.getTeamBrand(if (state.activeIntlEvent != null) "대한민국 대표팀" else p.team).accentHex)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(p.name, fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.White)
                        Text(
                            text = if (p.role == "batter") "${p.team} · ${p.pos} 타자" else "${p.pos} · 투수",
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
