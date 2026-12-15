package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCatalog
import com.example.data.GameState
import com.example.engine.BaseballEngine
import com.example.ui.components.ClubLogoBadge
import com.example.ui.components.HeroRoomCanvas
import com.example.ui.components.RadarChart
import com.example.ui.theme.*
import java.util.Locale

import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    state: GameState,
    onTrainClick: (Int) -> Unit,
    onRecoverClick: () -> Unit,
    onMatchClick: () -> Unit,
    onRerollClick: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenInfo: () -> Unit,
    onOpenNews: () -> Unit,
    onOpenLeague: () -> Unit,
    onOpenCareerModal: () -> Unit,
    onOpenHallOfFame: () -> Unit,
    onOpenCreateModal: () -> Unit,
    onOpenGachaModal: () -> Unit,
    onOpenCombineTab: () -> Unit,
    onToast: (String) -> Unit
) {
    val p = state.player
    val d = state.date
    val r = state.resources
    val s = state.seasonStats
    val dowNames = remember { listOf("일", "월", "화", "수", "목", "금", "토") }
    val league = GameCatalog.LEAGUES.getOrElse(p.leagueIdx) { GameCatalog.LEAGUES[0] }
    val ovr = remember(state.stats, state.equippedItems, state.skills, p.role) {
        BaseballEngine.calculateOVR(state)
    }
    val radarAxes = remember(state.stats, state.equippedItems, state.skills, p.role) {
        BaseballEngine.getRadarAxes(state)
    }
    val isMatchToday = d.daysToNextMatch <= 0
    val activeClubTeam = if (state.activeIntlEvent != null) "대한민국 대표팀" else p.team
    val brand = remember(activeClubTeam) { GameCatalog.getTeamBrand(activeClubTeam) }
    val dDayLabel = if (isMatchToday) {
        when {
            state.activeIntlEvent != null -> "🇰🇷 국가대표 출전!"
            state.activePostseasonStage != null -> "🏆 ${state.activePostseasonStage} 출전!"
            else -> "오늘 경기 출전!"
        }
    } else {
        when {
            state.activeIntlEvent != null -> "🇰🇷 국가대표 D-${d.daysToNextMatch}"
            state.activePostseasonStage != null -> "🏆 ${state.activePostseasonStage} D-${d.daysToNextMatch}"
            else -> "${league.name.split(" ").first()}까지 D-${d.daysToNextMatch}"
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMain)
            .testTag("home_lazy_column"),
        contentPadding = PaddingValues(bottom = 20.dp)
    ) {
        // 1. 상단 3D 룸 & 캐릭터 + 레이더 차트 + 사운드 토글 + 미니 성적 (콤팩트 236dp)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(236.dp)
            ) {
                HeroRoomCanvas(
                    isPro = p.leagueIdx >= 3,
                    isDay = d.timeSlot == "주간",
                    role = p.role,
                    pos = p.pos,
                    condition = r.condition,
                    teamColor = Color(brand.accentHex)
                )

                // Top Overlay: Date + Sound Toggle + Currencies
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = "${d.month}/${d.day} (${dowNames.getOrElse(d.dow) { "일" }}) ${d.timeSlot}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = if (p.leagueIdx <= 2) "드래프트 D-${d.draftDday}" else "${league.name} · ${d.year}시즌",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFD1D5DB)
                            )
                            if (state.activeIntlEvent != null) {
                                Surface(
                                    color = Color(0xFFDC2626),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = "🇰🇷 국가대표",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            } else if (state.activePostseasonStage != null) {
                                Surface(
                                    color = Color(0xFFB45309),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = "🏆 ${state.activePostseasonStage}",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier
                                .testTag("sound_toggle_button")
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(onClick = onToggleSound),
                            color = Color(0xB80A0B0E),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                1.dp,
                                if (state.soundEnabled) Color(0x66B4F51E) else BorderColor
                            )
                        ) {
                            Text(
                                text = if (state.soundEnabled) "🔊" else "🔇",
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Surface(
                            color = Color(0xB80A0B0E),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, Color(0x1AFFFFFF))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "🪙 ${GameCatalog.formatNumber(r.money)}",
                                    color = AccentGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = JetBrainsMonoFamily
                                )
                                Text(
                                    text = "💎 ${r.dia}",
                                    color = AccentCyan,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = JetBrainsMonoFamily
                                )
                            }
                        }
                    }
                }

                // Coach Badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 14.dp, top = 50.dp)
                        .clickable { onToast("감독/코치 집중 케어: 훈련 경험치 +10% 적용 중") },
                    color = Color(0xCC14161C),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, Color(0x59FFC107))
                ) {
                    Text(
                        text = "✦ 코치 1:1 ⓘ",
                        color = Color(0xFFFDE68A),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                // 5-axis Radar Widget
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 10.dp, top = 46.dp)
                        .clickable(onClick = onOpenInfo),
                    color = Color(0xBF0C0E12),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0x14FFFFFF))
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(5.dp)
                    ) {
                        RadarChart(axes = radarAxes, ovr = ovr, showOvrCenter = false)
                        Text(
                            text = "상세 >",
                            fontSize = 9.sp,
                            color = TextSecondary
                        )
                    }
                }

                // Bottom Overlay: Player Identity & Mini Stats
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Surface(
                            modifier = Modifier
                                .testTag("team_emblem_badge")
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onOpenLeague),
                            color = Color(0xB80A0B0E),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color(0x44FFFFFF))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ClubLogoBadge(teamName = activeClubTeam, size = 22.dp)
                                Text(
                                    text = "${p.team} ${if (p.leagueIdx <= 2) "${p.gradeYear}학년" else p.fameRank} · 대회표 ▾",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFE5E7EB)
                                )
                            }
                        }
                        Spacer(Modifier.height(3.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = p.name,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Surface(color = AccentLime, shape = RoundedCornerShape(4.dp)) {
                                Text(
                                    text = p.pos,
                                    color = BgMain,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        color = Color(0xC70A0B0E),
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, Color(0x14FFFFFF))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            if (p.role == "batter") {
                                val avg = if (s.ab > 0) String.format(Locale.US, "%.3f", s.hits.toDouble() / s.ab) else "0.000"
                                MiniStatCell("경기", "${s.games}")
                                MiniStatCell("안타", "${s.hits}")
                                MiniStatCell("HR", "${s.hr}")
                                MiniStatCell("타율", avg, highlight = true)
                            } else {
                                val era = if (s.ipOuts > 0) String.format(Locale.US, "%.2f", (s.er * 27.0) / s.ipOuts) else "0.00"
                                MiniStatCell("경기", "${s.games}")
                                MiniStatCell("승리", "${s.wins}")
                                MiniStatCell("삼진", "${s.soPit}")
                                MiniStatCell("ERA", era, highlight = true)
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = BorderColor)
        }

        // 2. HP / 동기부여 / 컨디션 바 & 회복 버튼
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgMain)
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusBarRow("♥ HP", r.hp, r.maxHp, AccentLime)
                    StatusBarRow("⚡ 동기부여", r.motivation, 100, Color(0xFFF59E0B))
                    StatusBarRow("⬡ 컨디션", r.condition, 100, AccentCyan)
                }

                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("recover_button")
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onRecoverClick),
                    color = if (isMatchToday) Color(0xFF151821) else Color(0xFF1A2412),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (isMatchToday) BorderColor else AccentLime)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isMatchToday) "회복\n잠금" else "회복",
                            color = if (isMatchToday) TextSecondary else AccentLime,
                            fontSize = if (isMatchToday) 10.sp else 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 12.sp
                        )
                    }
                }
            }
        }

        // 2.2. 경기일정 잠금 / 훈련 가능 상태 배너
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, bottom = 8.dp)
                    .testTag("matchday_status_banner"),
                color = if (isMatchToday) Color(0x22EAB308) else Color(0x1822C55E),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, if (isMatchToday) AccentGold else Color(0x5522C55E))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isMatchToday) {
                            "🏟️ 공식 경기일: 경기를 완료해야 훈련·휴식·교류가 개방됩니다"
                        } else {
                            "✅ 훈련·휴식 가능일 · 다음 경기 D-${d.daysToNextMatch}"
                        },
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isMatchToday) Color(0xFFFDE047) else Color(0xFF86EFAC),
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isMatchToday) {
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            color = AccentGold,
                            shape = RoundedCornerShape(5.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .clickable(onClick = onMatchClick)
                        ) {
                            Text(
                                text = "출전 ▶",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.Black,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2.5. 컴팩트 핵심 능력치 창 (OVR 제거 · 6대 능력치 + EXP%) + 빠른 스킬 뽑기/조합
        item {
            data class HomeCoreStatUi(val label: String, val value: Int, val expPct: Int, val color: Color)
            val coreStats = remember(state.stats, state.statExp, state.equippedItems, state.skills, p.role) {
                val keys = if (p.role == "batter") {
                    listOf(
                        Triple("contact", "컨택", AccentCyan),
                        Triple("power", "파워", AccentRed),
                        Triple("eye", "선구안", AccentLime),
                        Triple("speed", "주력", Color(0xFF38BDF8)),
                        Triple("handling", "수비", Color(0xFFA855F7)),
                        Triple("clutch", "클러치", AccentGold)
                    )
                } else {
                    listOf(
                        Triple("velocity", "구속", AccentGold),
                        Triple("control", "제구", AccentCyan),
                        Triple("movement", "구위", AccentLime),
                        Triple("breaking", "변화구", Color(0xFFA855F7)),
                        Triple("kRate", "삼진", AccentRed),
                        Triple("pitchStamina", "체력", Color(0xFF38BDF8))
                    )
                }
                keys.map { (k, label, col) ->
                    val baseVal = state.stats[k] ?: 20
                    val exp = state.statExp[k] ?: 0
                    val req = BaseballEngine.getRequiredStatExp(baseVal).coerceAtLeast(1)
                    val expPct = ((exp.toDouble() / req) * 100.0).roundToInt().coerceIn(0, 99)
                    HomeCoreStatUi(label, BaseballEngine.getEffectiveStat(state, k), expPct, col)
                }
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, bottom = 8.dp)
                    .testTag("compact_stats_card"),
                color = BgCard,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "핵심 능력치",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextSecondary,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .clickable(onClick = onOpenInfo)
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier
                                    .testTag("home_hof_button")
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable(onClick = onOpenHallOfFame),
                                color = Color(0x2638BDF8),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, Color(0x6638BDF8))
                            ) {
                                Text(
                                    text = "🏛️ 명예의전당",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AccentCyan,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                            Surface(
                                modifier = Modifier
                                    .testTag("home_character_button")
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable(onClick = onOpenCreateModal),
                                color = Color(0x2622C55E),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, Color(0x6622C55E))
                            ) {
                                Text(
                                    text = "👤 캐릭터",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AccentLime,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                            Surface(
                                modifier = Modifier
                                    .testTag("home_stove_button")
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable(onClick = onOpenCareerModal),
                                color = Color(0x26EAB308),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, Color(0x66EAB308))
                            ) {
                                Text(
                                    text = "🤝 협상",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AccentGold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    coreStats.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { statItem ->
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${statItem.label} (${statItem.expPct}%)",
                                            fontSize = 10.sp,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Text(
                                            text = "${statItem.value}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                            maxLines = 1,
                                            fontFamily = JetBrainsMonoFamily
                                        )
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(BgTrack)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .fillMaxWidth((statItem.value / 100f).coerceIn(0f, 1f))
                                                .background(statItem.color)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(7.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_gacha_button")
                                .clip(RoundedCornerShape(7.dp))
                                .clickable(onClick = onOpenGachaModal),
                            color = Color(0x22EAB308),
                            shape = RoundedCornerShape(7.dp),
                            border = BorderStroke(1.dp, Color(0x66EAB308))
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "🎰 스킬카드 뽑기",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AccentGold
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_combine_button")
                                .clip(RoundedCornerShape(7.dp))
                                .clickable(onClick = onOpenCombineTab),
                            color = Color(0x24A855F7),
                            shape = RoundedCornerShape(7.dp),
                            border = BorderStroke(1.dp, Color(0x66A855F7))
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "🃏 미장착 일괄조합",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFD8B4FE)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. 다음 경기 일정 / NEWS / 훈련 리롤
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1.7f)
                        .minimumInteractiveComponentSize()
                        .testTag("next_match_card")
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onMatchClick),
                    color = Color.Transparent,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (isMatchToday) AccentLime else BorderColor)
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                if (isMatchToday) Brush.linearGradient(listOf(Color(0x29B4F51E), BgCard))
                                else Brush.linearGradient(listOf(BgCard, BgCard))
                            )
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(AccentLime),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isMatchToday) "PLAY" else "📅",
                                color = BgMain,
                                fontSize = if (isMatchToday) 9.sp else 13.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Column {
                            Text(
                                text = dDayLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "vs ${d.nextOpponent} · ${d.nextMatchDateStr}",
                                fontSize = 10.sp,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("news_ticker_card")
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onOpenNews),
                    color = BgCard,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BorderColor)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("NEWS", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = TextSecondary)
                        Spacer(Modifier.height(1.dp))
                        Text(
                            text = state.newsHeadline,
                            fontSize = 10.sp,
                            color = Color(0xFFE5E7EB),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .width(44.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("reroll_button")
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onRerollClick),
                    color = Color(0xFF1B1528),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFF3B2863))
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("↻", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFC084FC))
                        Text("${r.rerollLeft}", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFC084FC))
                    }
                }
            }
        }

        // 4. 훈련 4종 카드 리스트 (이모지 배지 + 콤팩트 패딩)
        itemsIndexed(state.currentTrainings) { index, tr ->
            val isHeal = tr.hpDelta > 0
            val iconEmoji = when {
                tr.isEvent -> "🤝"
                tr.money > 0L -> "💰"
                isHeal -> "🎧"
                else -> "⚾"
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 3.5.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("train_card_$index")
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onTrainClick(index) },
                color = Color.Transparent,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (tr.isEvent) Color(0x80FBBF24) else BorderColor)
            ) {
                Row(
                    modifier = Modifier
                        .background(
                            if (tr.isEvent) Brush.horizontalGradient(listOf(Color(0x14FBBF24), BgCard))
                            else Brush.horizontalGradient(listOf(BgCard, BgCard))
                        )
                        .padding(horizontal = 13.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0x14FFFFFF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = iconEmoji, fontSize = 14.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                if (tr.isEvent) {
                                    Text("★", color = AccentGold, fontSize = 13.sp, fontWeight = FontWeight.Black)
                                }
                                Text(
                                    text = tr.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (tr.lv > 0) {
                                    Text(
                                        text = "Lv.${tr.lv} (${tr.prog}/3)",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextSecondary
                                    )
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = tr.desc,
                                fontSize = 11.sp,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = when {
                            isMatchToday -> "경기우선"
                            isHeal -> "HP ▲"
                            else -> "HP ▼"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = when {
                            isMatchToday -> TextSecondary
                            isHeal -> AccentLime
                            else -> AccentRed
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniStatCell(label: String, value: String, highlight: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 9.sp, color = TextSecondary)
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (highlight) AccentLime else Color.White,
            fontFamily = JetBrainsMonoFamily
        )
    }
}

@Composable
private fun StatusBarRow(label: String, value: Int, maxVal: Int, barColor: Color) {
    val ratio = (value.toFloat() / maxVal.coerceAtLeast(1)).coerceIn(0f, 1f)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextSecondary,
            modifier = Modifier.width(64.dp),
            maxLines = 1
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(BgTrack)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(ratio)
                    .background(barColor, RoundedCornerShape(4.dp))
            )
        }
        Text(
            text = "$value",
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextPrimary,
            fontFamily = JetBrainsMonoFamily,
            modifier = Modifier.width(26.dp)
        )
    }
}
