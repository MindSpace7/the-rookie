package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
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
    onToast: (String) -> Unit,
    onClaimSponsorMission: () -> Unit = {},
    onRunAllStarEvent: () -> Unit = {},
    onConductMediaInterview: (String) -> Unit = {},
    onPlayRivalryDerby: () -> Unit = {},
    onRehabInjury: () -> Unit = {}
) {
    val clipboardManager = LocalClipboardManager.current
    val p = state.player
    val d = state.date
    val r = state.resources
    val s = state.seasonStats
    val dowNames = remember { listOf("일", "월", "화", "수", "목", "금", "토") }
    val league = GameCatalog.LEAGUES.getOrElse(p.leagueIdx) { GameCatalog.LEAGUES[0] }
    val track = remember(p.leagueIdx, p.worldLeagueId, p.gradeYear) {
        GameCatalog.resolveWorldLeagueTrack(state)
    }
    val effStatsMap = remember(state.stats, state.equippedItems, state.skills, state.activeBuffId) {
        BaseballEngine.computeEffectiveStatsMap(state)
    }
    val ovr = remember(effStatsMap, p.role) {
        BaseballEngine.calculateOVR(state, effStatsMap)
    }
    val radarAxes = remember(effStatsMap, p.role) {
        BaseballEngine.getRadarAxes(state, effStatsMap)
    }
    val isMatchToday = d.daysToNextMatch <= 0
    val isTransferOpen = remember(p.leagueIdx, p.gradeYear, s.games, d.daysToNextMatch) {
        BaseballEngine.getTransferWindowStatus(state).isOpen
    }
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
        // 1. 상단 3D 룸 & 캐릭터 + 레이더 차트 + 사운드 토글 + 미니 성적 (v16 비겹침 클린 뷰포트)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(256.dp)
            ) {
                val powerStatVal = effStatsMap["power"] ?: 20
                val weatherOpt = remember(state.weatherName) {
                    BaseballEngine.getWeatherOption(state)
                }
                HeroRoomCanvas(
                    isPro = p.leagueIdx >= 3,
                    isDay = d.timeSlot == "주간",
                    role = p.role,
                    pos = p.pos,
                    condition = r.condition,
                    teamColor = Color(brand.accentHex),
                    jerseyNumber = p.jerseyNumber,
                    teamCode = brand.code,
                    ovr = ovr,
                    powerStat = powerStatVal,
                    weatherTopColor = Color(weatherOpt.skyTopHex),
                    weatherBottomColor = Color(weatherOpt.skyBottomHex)
                )

                // Top Overlay: Date + Sound Toggle + Currencies
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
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
                            Surface(
                                color = Color(0xCC1E2633),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier
                                    .testTag("home_league_pill")
                                    .clip(RoundedCornerShape(4.dp))
                                    .clickable(onClick = onOpenLeague)
                            ) {
                                Text(
                                    text = "${track.countryFlag} ${track.shortName} (${track.gamesPerSeason}G)",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF93C5FD),
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                            Text(
                                text = if (p.leagueIdx <= 2 && track.id == "kr_hs") "드래프트 D-${d.draftDday}" else "${d.year}시즌",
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
                            } else if (state.isFuturesLeague) {
                                Surface(
                                    color = Color(0xFF7C3AED),
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier.testTag("home_futures_badge")
                                ) {
                                    Text(
                                        text = "2군 퓨처스",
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

                // Compact Top-Left Status Badges (kept clear of center 3D player & right radar)
                val natStatusLabel = remember(ovr, state.seasonStats, state.player.leagueIdx, state.player.worldLeagueId, state.player.role) {
                    BaseballEngine.getNationalTeamSelectionStatus(state, ovr)
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 12.dp, top = 48.dp)
                        .widthIn(max = 172.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onToast("감독/코치 집중 케어: 훈련 경험치 +10% 적용 중") },
                        color = Color(0xCC14161C),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, Color(0x59FFC107))
                    ) {
                        Text(
                            text = "✦ 코치 1:1 ⓘ",
                            color = Color(0xFFFDE68A),
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .testTag("home_nat_badge")
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onOpenLeague),
                        color = Color(0xCC0D1B2A),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, Color(0x6638BDF8))
                    ) {
                        Text(
                            text = natStatusLabel,
                            color = Color(0xFFBAE6FD),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .testTag("home_rival_badge")
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                onToast("라이벌 ${state.rivalName} (OVR ${state.rivalOvr}) · 매년 시즌 종료 시 함께 성장합니다!")
                            },
                        color = Color(0xCC221014),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, Color(0x66EF4444))
                    ) {
                        Text(
                            text = "⚔️ ${state.rivalName} (OVR ${state.rivalOvr})",
                            color = Color(0xFFFECACA),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    val activeBuff = remember(state.activeBuffId) { BaseballEngine.getActiveBuff(state) }
                    if (activeBuff != null) {
                        Surface(
                            modifier = Modifier
                                .testTag("home_buff_badge")
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    onToast("일일 컨디션 버프 적용 중: ${activeBuff.label} (매 타임슬롯 변경)")
                                },
                            color = Color(0xCC122618),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, AccentLime.copy(alpha = 0.65f))
                        ) {
                            Text(
                                text = "⚡ ${activeBuff.label}",
                                color = AccentLime,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                // 5-axis Radar Widget
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 10.dp, top = 44.dp)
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
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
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
                                text = "${p.jerseyNumber} ${p.name}",
                                fontSize = 18.sp,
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

        // 2. v15 선수 컨디션 리포트 (스카우팅 바 디자인 체력 / 동기 / 컨디션 & 회복)
        item {
            val formLabel = when {
                r.condition >= 80 && r.hp >= 60 -> "최상의 리듬"
                r.hp < 35 -> "피로 누적 주의"
                else -> "안정적 컨디션"
            }
            val formColor = when {
                r.condition >= 80 && r.hp >= 60 -> Color(0xFF34D399)
                r.hp < 35 -> Color(0xFFF87171)
                else -> AccentCyan
            }
            Surface(
                color = BgCard,
                shape = RoundedCornerShape(11.dp),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 7.dp)
                    .testTag("home_status_strip")
            ) {
                Column(modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "🔋 선수 컨디션 리포트 (OVR $ovr)",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Surface(
                                color = formColor.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(5.dp),
                                border = BorderStroke(1.dp, formColor.copy(alpha = 0.55f))
                            ) {
                                Text(
                                    text = formLabel,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = formColor,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .testTag("recover_button")
                                .clip(RoundedCornerShape(7.dp))
                                .clickable(onClick = onRecoverClick),
                            color = if (isMatchToday) Color(0xFF151821) else Color(0xFF1A2412),
                            shape = RoundedCornerShape(7.dp),
                            border = BorderStroke(1.dp, if (isMatchToday) BorderColor else AccentLime)
                        ) {
                            Text(
                                text = if (isMatchToday) "잠금" else "회복",
                                color = if (isMatchToday) TextSecondary else AccentLime,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                    Spacer(Modifier.height(7.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MiniStatusGauge("체력", r.hp, r.maxHp, if (r.hp < 35) Color(0xFFEF4444) else Color(0xFF10B981), Modifier.weight(1f))
                        MiniStatusGauge("동기", r.motivation, 100, AccentGold, Modifier.weight(1f))
                        MiniStatusGauge("컨디션", r.condition, 100, AccentCyan, Modifier.weight(1f))
                    }
                }
            }
        }

        // 2.2. 경기일정 잠금 / 훈련 가능 상태 배너
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, bottom = 7.dp)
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
                        text = when {
                            isMatchToday -> "🏟️ 공식 경기일: 경기를 완료해야 훈련·휴식·교류가 개방됩니다"
                            isTransferOpen -> "🟢 이적/드래프트 협상 개방 · 다음 경기 D-${d.daysToNextMatch}"
                            else -> "✅ 훈련·휴식 가능일 · 다음 경기 D-${d.daysToNextMatch}"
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

        // 2.3. v13 로스터 지위 / 부상 / 에이징 커브 상태 배지
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, bottom = 7.dp)
                    .testTag("home_v13_status_badges"),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val rosterLabel = when {
                    state.mode == "MANAGER" -> "👔 감독/구단주 (${state.managerProspectName} OVR ${state.managerProspectOvr})"
                    state.isFuturesLeague -> "2군(퓨처스) 조정중"
                    else -> "1군 주전 로스터"
                }
                val rosterColor = when {
                    state.mode == "MANAGER" -> AccentGold
                    state.isFuturesLeague -> AccentGold
                    else -> AccentLime
                }
                Surface(
                    color = Color(0xFF101826),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, rosterColor.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = rosterLabel,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = rosterColor,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
                Surface(
                    color = if (state.injuryWeeks > 0) Color(0x28EF4444) else Color(0x2238BDF8),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, if (state.injuryWeeks > 0) Color(0xFFEF4444) else Color(0x6638BDF8))
                ) {
                    Text(
                        text = if (state.injuryWeeks > 0) "🚑 부상 재활 (${state.injuryWeeks}주)" else "건강 양호",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (state.injuryWeeks > 0) Color(0xFFFCA5A5) else AccentCyan,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
                if (state.mode == "PLAYER" && p.age >= 38) {
                    Surface(
                        color = Color(0x288B5CF6),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, Color(0x888B5CF6))
                    ) {
                        Text(
                            text = "⏳ 에이징 (${p.age}세)",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFC4B5FD),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }



        // 3. 다음 경기 일정 / NEWS / 훈련 리롤
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, bottom = 7.dp),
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
                    .padding(horizontal = 12.dp, vertical = 3.5.dp)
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
                                    val bonusPct = BaseballEngine.getTrainingLevelBonusPct(tr.lv)
                                    Surface(
                                        color = if (tr.lv >= 5) Color(0x28FACC15) else if (tr.lv >= 2) Color(0x22B4F51E) else Color(0x16FFFFFF),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = if (tr.lv >= 5) "Lv.5 MAX" else "Lv.${tr.lv}",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = NumericFontFamily,
                                            color = if (tr.lv >= 5) AccentGold else if (tr.lv >= 2) AccentLime else AccentCyan,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    }
                                    if (bonusPct > 0) {
                                        Text(
                                            text = "+$bonusPct% EXP",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = NumericFontFamily,
                                            color = AccentGold
                                        )
                                    }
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
                            if (tr.lv > 0) {
                                Spacer(Modifier.height(4.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val filledSteps = if (tr.lv >= 5) 3 else tr.prog.coerceIn(0, 3)
                                    for (step in 1..3) {
                                        Box(
                                            modifier = Modifier
                                                .width(18.dp)
                                                .height(4.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(
                                                    when {
                                                        tr.lv >= 5 -> AccentGold
                                                        step <= filledSteps -> AccentLime
                                                        else -> Color(0xFF1F2937)
                                                    }
                                                )
                                        )
                                    }
                                }
                            }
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

        // 5. v25~v27 스폰서십 미션 & 올스타 · 하이라이트 카드
        item {
            val sponsorCleared = remember(state.seasonStats, state.player.role) {
                BaseballEngine.isSponsorMissionCleared(state)
            }
            val missionCondition = if (p.role == "batter") {
                "목표: 시즌 타율 .300+ & 홈런 2개+"
            } else {
                "목표: 시즌 2승+ & 15K+ & ERA 3.50↓"
            }
            Surface(
                color = BgCard,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("home_v27_action_card")
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "💼 ${state.sponsorMissionName}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AccentGold
                            )
                            Text(
                                text = if (state.sponsorMissionClaimed) "시즌 스폰서 보상 수령 완료 (+1,200팬 · +50만원)" else missionCondition,
                                fontSize = 10.sp,
                                color = if (sponsorCleared && !state.sponsorMissionClaimed) AccentLime else TextSecondary
                            )
                        }
                        Surface(
                            onClick = onClaimSponsorMission,
                            color = if (sponsorCleared && !state.sponsorMissionClaimed) AccentLime else Color(0xFF1F2430),
                            shape = RoundedCornerShape(7.dp),
                            border = BorderStroke(1.dp, if (sponsorCleared && !state.sponsorMissionClaimed) AccentLime else BorderColor),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_sponsor_claim_button")
                        ) {
                            Text(
                                text = if (state.sponsorMissionClaimed) "수령완료" else "미션수령",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (sponsorCleared && !state.sponsorMissionClaimed) BgMain else Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = BorderColor.copy(alpha = 0.6f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = onRunAllStarEvent,
                            color = Color(0xFF1B1630),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color(0xFF6D28D9)),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("home_allstar_event_button")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("⭐ 올스타 팬투표/더비", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFE9D5FF))
                                Text(
                                    text = if (state.allStarSelected) "${state.allStarVoteRank}위 · ${GameCatalog.formatNumber(state.allStarFanVotes.toLong())}표" else "팬투표 캠페인 진행",
                                    fontSize = 9.sp,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(BaseballEngine.buildSeasonHighlightText(state)))
                                onToast("커리어 하이라이트 요약이 클립보드에 복사되었습니다!")
                            },
                            color = Color(0xFF10202C),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("home_copy_highlight_button")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("📋 하이라이트 복사", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = AccentCyan)
                                Text("SNS 공유용 성적 요약", fontSize = 9.sp, color = TextSecondary, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // 6. v28 커리어 레벨 · 미디어 인터뷰 · 라이벌 더비 · 부상 재활
        item {
            val expRatio = (state.careerExp.toFloat() / state.careerNextExp.coerceAtLeast(1)).coerceIn(0f, 1f)
            Surface(
                color = BgCard,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .testTag("home_v28_career_media_card")
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🎖️ 커리어 Lv.${state.careerLevel}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = NumericFontFamily,
                            color = AccentLime
                        )
                        Text(
                            text = "${GameCatalog.formatNumber(state.careerExp.toLong())} / ${GameCatalog.formatNumber(state.careerNextExp.toLong())} EXP",
                            fontSize = 10.sp,
                            fontFamily = NumericFontFamily,
                            color = TextSecondary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0xFF0A0F1C))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(expRatio.coerceAtLeast(0.02f))
                                .background(Brush.horizontalGradient(listOf(AccentCyan, AccentLime)))
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🎙️ 미디어 & 여론 ${state.publicOpinion} · 구단신뢰 ${state.clubTrust}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = NumericFontFamily,
                            color = AccentCyan
                        )
                        Text(
                            text = "${state.mediaInterviewCount}회 인터뷰",
                            fontSize = 9.5.sp,
                            color = TextMuted
                        )
                    }
                    Text(
                        text = "“${state.lastMediaHeadline}”",
                        fontSize = 10.sp,
                        color = Color(0xFFD1D5DB),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            onClick = { onConductMediaInterview("HUMBLE") },
                            color = Color(0xFF10202C),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("home_media_humble_button")
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp), contentAlignment = Alignment.Center) {
                                Text("🤝 겸손 인터뷰 (신뢰+)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AccentCyan, maxLines = 1)
                            }
                        }
                        Surface(
                            onClick = { onConductMediaInterview("BOLD") },
                            color = Color(0xFF231618),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, AccentGold.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("home_media_bold_button")
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp), contentAlignment = Alignment.Center) {
                                Text("🔥 당찬 포부 (팬+)", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AccentGold, maxLines = 1)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            onClick = onPlayRivalryDerby,
                            color = Color(0xFF1E1428),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color(0xFF9333EA)),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("home_rivalry_derby_button")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("⚔️ 라이벌전 (${state.rivalTeam})", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFE9D5FF), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = "${state.derbyWins}승 · ${state.derbyStreak}연승",
                                    fontSize = 9.sp,
                                    fontFamily = NumericFontFamily,
                                    color = TextSecondary
                                )
                            }
                        }
                        if (state.injuryWeeks > 0) {
                            Surface(
                                onClick = onRehabInjury,
                                color = Color(0xFF281214),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, AccentRed),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_rehab_button")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("🏥 부상 집중 재활", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFFCA5A5))
                                    Text("잔여 ${state.injuryWeeks}주 단축", fontSize = 9.sp, fontFamily = NumericFontFamily, color = AccentGold)
                                }
                            }
                        }
                    }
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
private fun MiniStatusGauge(
    label: String,
    value: Int,
    maxVal: Int,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val pct = (value.toFloat() / maxVal.coerceAtLeast(1)).coerceIn(0f, 1f)
    val animRatio by animateFloatAsState(targetValue = pct.coerceIn(0.03f, 1f), label = "miniGauge_$label")
    val tierGradient = when {
        pct >= 0.75f -> listOf(Color(0xFF10B981), Color(0xFF38BDF8))
        pct >= 0.45f -> listOf(Color(0xFFF59E0B), Color(0xFFFBBF24))
        else -> listOf(Color(0xFFE11D48), Color(0xFFF43F5E))
    }
    val valueColor = when {
        pct >= 0.75f -> Color(0xFF34D399)
        pct >= 0.45f -> Color(0xFFFBBF24)
        else -> Color(0xFFF43F5E)
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                maxLines = 1
            )
            Text(
                text = "$value",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = valueColor,
                fontFamily = JetBrainsMonoFamily
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF0A0F1C))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animRatio)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Brush.horizontalGradient(tierGradient))
            )
        }
    }
}

