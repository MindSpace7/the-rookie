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
    val isTransferOpen = remember(p.leagueIdx, p.gradeYear, s.games, d.daysToNextMatch) {
        BaseballEngine.getTransferWindowStatus(state).isOpen
    }
    val fandomTier = remember(state.fans) { BaseballEngine.getFandomTierInfo(state.fans) }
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
        // 1. 상단 3D 룸 & 캐릭터 + 레이더 차트 + 사운드 토글 + 미니 성적 (v14 날씨/장소 배경)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(256.dp)
            ) {
                val powerStatVal = remember(state.stats, state.equippedItems, state.skills, state.activeBuffId) {
                    BaseballEngine.getEffectiveStat(state, "power")
                }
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

                // v8 Fan Count & Relationship Status Pills
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 14.dp, top = 76.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .testTag("home_fan_badge")
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                onToast("${fandomTier.tierName} · 다음 목표 ${GameCatalog.formatNumber(fandomTier.nextTarget)}명 · 경기 스폰서 +${GameCatalog.formatNumber(fandomTier.sponsorBonus)}원")
                            },
                        color = Color(0xCC1A1020),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, Color(0x66F472B6))
                    ) {
                        Text(
                            text = "💖 ${GameCatalog.formatNumber(state.fans)}명 (${fandomTier.tierName.substringBefore(" ")})",
                            color = Color(0xFFFBCFE8),
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                        )
                    }
                    val relIcon = when (state.relationshipStatus) {
                        "결혼" -> "💍"
                        "연애중" -> "❤️"
                        else -> "💍"
                    }
                    val relBorder = when (state.relationshipStatus) {
                        "결혼" -> Color(0x88F59E0B)
                        "연애중" -> Color(0x88FB7185)
                        else -> Color(0x5594A3B8)
                    }
                    val relText = if (!state.spouseName.isNullOrBlank()) {
                        "$relIcon ${state.relationshipStatus} · ${state.spouseName.substringBefore(" ")}"
                    } else {
                        "$relIcon ${state.relationshipStatus}"
                    }
                    Surface(
                        modifier = Modifier
                            .testTag("home_rel_badge")
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onToast("연애 상태: ${state.relationshipStatus} (교우 호감도 80% 연애 / 100% 결혼)") },
                        color = Color(0xCC12141E),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, relBorder)
                    ) {
                        Text(
                            text = relText,
                            color = if (state.relationshipStatus == "싱글") Color(0xFFE2E8F0) else Color(0xFFFECDD3),
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                        )
                    }
                }

                // v12 National Team Status & Dynamic Rival Badges
                val natStatusLabel = remember(state.goldMedals, ovr) {
                    BaseballEngine.getNationalTeamStatusLabel(state)
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 14.dp, top = 102.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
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
                            text = "⚔️ 라이벌: ${state.rivalName} (OVR ${state.rivalOvr})",
                            color = Color(0xFFFECACA),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    // v14 Random Weather/Venue & Active Buff Badges
                    val activeBuff = remember(state.activeBuffId) { BaseballEngine.getActiveBuff(state) }
                    Surface(
                        modifier = Modifier
                            .widthIn(max = 212.dp)
                            .testTag("home_env_badge")
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                onToast("${state.weatherIcon} ${state.weatherName} · ${dowNames.getOrElse(d.dow) { "일" }}요일 · ${state.venue}")
                            },
                        color = Color(0xCC0D1824),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, Color(0x5594A3B8))
                    ) {
                        Text(
                            text = "${state.weatherIcon} ${state.weatherName} · ${dowNames.getOrElse(d.dow) { "일" }}요일 · ${state.venue}",
                            color = Color(0xFFE2E8F0),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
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
                                text = "✨ ${activeBuff.label}",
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

        // 2. v9 초슬림 3열 상태 스트립 (HP / 동기 / 컨디) & 회복 버튼
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgMain)
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = BgCard,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_status_strip")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MiniStatusGauge("❤️HP", r.hp, r.maxHp, AccentLime, Modifier.weight(1f))
                        MiniStatusGauge("🔥동기", r.motivation, 100, Color(0xFFF59E0B), Modifier.weight(1f))
                        MiniStatusGauge("💚컨디", r.condition, 100, AccentCyan, Modifier.weight(1f))
                    }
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
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isMatchToday) "잠금" else "회복",
                            color = if (isMatchToday) TextSecondary else AccentLime,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            softWrap = false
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
                    .padding(start = 14.dp, end = 14.dp, bottom = 8.dp)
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

        // 2.4. v14 세부 능력치 (스카우팅 리포트 · 8항목)
        item {
            val subStats = remember(state.stats, state.equippedItems, state.skills, state.activeBuffId) {
                BaseballEngine.computeSubStats(state)
            }
            val subItems = remember(subStats) {
                listOf(
                    "타구속도" to subStats.exitVelo,
                    "선구/인내" to subStats.eyeDiscipline,
                    "패스트볼" to subStats.fastballVelo,
                    "변화구/제구" to subStats.breakingBall,
                    "수비범위" to subStats.rangeFactor,
                    "송구강도" to subStats.armStrength,
                    "도루센스" to subStats.stealSense,
                    "클러치집중" to subStats.clutchFocus
                )
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, bottom = 8.dp)
                    .testTag("home_substats_card"),
                color = BgCard,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🔬 세부 능력치 (스카우팅 리포트)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "8항목 실시간 반영",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentCyan
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    subItems.chunked(2).forEachIndexed { rowIdx, pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = if (rowIdx < 3) 4.dp else 0.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { (label, value) ->
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 9.5.sp,
                                            color = TextSecondary,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "$value",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = JetBrainsMonoFamily,
                                            color = if (value >= 70) AccentLime else if (value >= 50) AccentCyan else Color.White
                                        )
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(Color(0xFF1A2230))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth((value / 99f).coerceIn(0.05f, 1f))
                                                .fillMaxHeight()
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(Color(0xFF10B981), AccentLime)
                                                    )
                                                )
                                        )
                                    }
                                }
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
private fun MiniStatusGauge(
    label: String,
    value: Int,
    maxVal: Int,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val ratio = (value.toFloat() / maxVal.coerceAtLeast(1)).coerceIn(0f, 1f)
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
                color = TextPrimary,
                fontFamily = JetBrainsMonoFamily
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(BgTrack)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(ratio)
                    .background(barColor, RoundedCornerShape(3.dp))
            )
        }
    }
}

