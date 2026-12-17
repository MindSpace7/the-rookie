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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCatalog
import com.example.data.GameState
import com.example.engine.BaseballEngine
import com.example.ui.components.ClubLogoBadge
import com.example.ui.components.CrestVariant
import com.example.ui.components.HeroRoomCanvas
import com.example.ui.components.HudActionIcon3D
import com.example.ui.components.MatchBadgeIcon3DCanvas
import com.example.ui.components.ProgressBar3D
import com.example.ui.components.RadarChart
import com.example.ui.components.SportsEmblemCrestCanvas
import com.example.ui.components.Surface3D
import com.example.ui.components.TrainingIcon3DCanvas
import com.example.ui.components.rememberClubHudPalette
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
    onOpenSchedule: () -> Unit = onOpenLeague,
    onOpenNatRank: () -> Unit = onOpenLeague,
    onOpenFanVote: () -> Unit = {},
    onToast: (String) -> Unit,
    onRehabInjury: () -> Unit = {},
    autoTrainingEnabled: Boolean = false,
    onToggleAutoTraining: () -> Unit = {}
) {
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
    val isTransferOpen = remember(
        p.leagueIdx,
        p.gradeYear,
        p.worldLeagueId,
        s.games,
        d.daysToNextMatch,
        d.month,
        d.year,
        state.activePostseasonStage,
        state.activeIntlEvent,
        state.pendingContract,
        state.seasonCompletedYear
    ) {
        BaseballEngine.getTransferWindowStatus(state).isOpen
    }
    val activeClubTeam = if (state.activeIntlEvent != null) "대한민국 대표팀" else p.team
    val brand = remember(activeClubTeam) { GameCatalog.getTeamBrand(activeClubTeam) }
    val clubPalette = rememberClubHudPalette(activeClubTeam)
    val isAmateur = BaseballEngine.isAmateurLeague(state)
    val isInjured = state.injuryWeeks > 0
    val scheduleTrackPrefix = when {
        track.id.endsWith("_hs") -> "고교"
        track.id.endsWith("_col") -> "대학"
        else -> track.shortName.split(" ").first()
    }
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
            else -> "${scheduleTrackPrefix}까지 D-${d.daysToNextMatch}"
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMain)
            .testTag("home_lazy_column"),
        contentPadding = PaddingValues(bottom = 8.dp)
    ) {
        // 1. 상단 3D 룸 & 캐릭터 + 좌측 비겹침 스택 + 레이더 차트 + 미니 성적
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 224.dp)
                    .shadow(8.dp, spotColor = Color.Black)
                    .testTag("home_hero_viewport")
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
                    teamSecondaryColor = Color(brand.secondaryHex),
                    jerseyNumber = p.jerseyNumber,
                    teamCode = brand.code,
                    ovr = ovr,
                    powerStat = powerStatVal,
                    weatherTopColor = Color(weatherOpt.skyTopHex),
                    weatherBottomColor = Color(weatherOpt.skyBottomHex),
                    teamStyle = brand.style,
                    teamMotif = brand.motif,
                    teamName = activeClubTeam,
                    modifier = Modifier.matchParentSize()
                )

                val natStatusLabel = remember(ovr, state.seasonStats, state.player.leagueIdx, state.player.worldLeagueId, state.player.role, state.player.pos, state.pitchingRole, state.player.name, state.player.team) {
                    BaseballEngine.getNationalTeamSelectionStatus(state, ovr)
                }
                val activeBuff = remember(state.activeBuffId) { BaseballEngine.getActiveBuff(state) }
                val coachCare = remember(state.player.role, state.seasonStats) {
                    BaseballEngine.getCoachCareStatus(state)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 224.dp)
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Row 1: Top Header (Date + Season/Draft D-day on left, Money Pill on right)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${d.month}/${d.day} (${dowNames.getOrElse(d.dow) { "일" }}) ${d.timeSlot}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                style = TextStyle(
                                    shadow = Shadow(color = Color(0xEE000000), offset = Offset(1f, 1.5f), blurRadius = 4f)
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (p.leagueIdx <= 2 && track.id == "kr_hs") "드래프트 D-${d.draftDday}" else "${d.year}시즌",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFE5EAF5),
                                style = TextStyle(
                                    shadow = Shadow(color = Color(0xEE000000), offset = Offset(1f, 1.5f), blurRadius = 4f)
                                ),
                                maxLines = 1,
                                softWrap = false
                            )
                            if (state.activeIntlEvent != null) {
                                Surface3D(
                                    cornerRadius = 5.dp,
                                    topColor = Color(0xFFEF4444),
                                    bottomColor = Color(0xFF991B1B),
                                    borderColor = Color(0xFFFCA5A5),
                                    lipColor = Color(0xFF450A0A),
                                    lipDepth = 2.dp,
                                    elevation = 3.dp
                                ) {
                                    Text(
                                        text = "🇰🇷 국가대표",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                                    )
                                }
                            } else if (state.isFuturesLeague && !isAmateur) {
                                Surface3D(
                                    cornerRadius = 5.dp,
                                    topColor = Color(0xFF8B5CF6),
                                    bottomColor = Color(0xFF5B21B6),
                                    borderColor = Color(0xFFC4B5FD),
                                    lipColor = Color(0xFF2E1065),
                                    lipDepth = 2.dp,
                                    elevation = 3.dp,
                                    modifier = Modifier.testTag("home_futures_badge")
                                ) {
                                    Text(
                                        text = "2군 퓨처스",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                                    )
                                }
                            } else if (state.activePostseasonStage != null) {
                                Surface3D(
                                    cornerRadius = 5.dp,
                                    topColor = Color(0xFFD97706),
                                    bottomColor = Color(0xFF92400E),
                                    borderColor = AccentGold,
                                    lipColor = Color(0xFF451A03),
                                    lipDepth = 2.dp,
                                    elevation = 3.dp
                                ) {
                                    Text(
                                        text = "🏆 ${state.activePostseasonStage}",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Surface3D(
                                onClick = onToggleSound,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_sound_toggle"),
                                cornerRadius = 16.dp,
                                topColor = clubPalette.panelTop,
                                bottomColor = clubPalette.panelBottom,
                                borderColor = if (state.soundEnabled) AccentLime.copy(alpha = 0.65f) else BorderColor,
                                lipColor = clubPalette.lipShadow,
                                lipDepth = 2.dp,
                                elevation = 4.dp
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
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
                                modifier = Modifier.testTag("home_money_pill"),
                                cornerRadius = 18.dp,
                                topColor = clubPalette.panelTop,
                                bottomColor = clubPalette.panelBottom,
                                borderColor = clubPalette.borderAccent.copy(alpha = 0.45f),
                                lipColor = clubPalette.lipShadow,
                                lipDepth = 2.dp,
                                elevation = 5.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    HudActionIcon3D(kind = "coin", tint = AccentGold, size = 12.dp)
                                    Text(
                                        text = GameCatalog.formatNumber(r.money),
                                        color = AccentGold,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = JetBrainsMonoFamily,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }

                    // Row 2: Middle Area — Non-overlapping Left Stack | Open Center Player | Right Radar Pod
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 1.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .widthIn(max = 196.dp),
                            verticalArrangement = Arrangement.spacedBy(2.5.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            // 1. 소속 리그
                            Surface3D(
                                cornerRadius = 7.dp,
                                topColor = Color(0xFF253247),
                                bottomColor = Color(0xFF121926),
                                borderColor = Color(0xFF3B82F6),
                                lipColor = Color(0xFF06090F),
                                lipDepth = 1.5.dp,
                                elevation = 3.dp,
                                modifier = Modifier.testTag("home_league_pill"),
                                onClick = onOpenSchedule
                            ) {
                                Text(
                                    text = "${track.countryFlag} ${track.shortName} (${track.gamesPerSeason}G)",
                                    fontSize = 9.8.sp,
                                    lineHeight = 11.4.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF93C5FD),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                                )
                            }
                            // 2. 코치 1:1 집중 케어 (성적 연동 버프/디버프)
                            Surface3D(
                                modifier = Modifier.testTag("home_coach_care_badge"),
                                cornerRadius = 7.dp,
                                topColor = when {
                                    coachCare.isBuff -> Color(0xE01A3614)
                                    coachCare.isDebuff -> Color(0xE03A1418)
                                    else -> Color(0xD82F2510)
                                },
                                bottomColor = when {
                                    coachCare.isBuff -> Color(0xE00C1C08)
                                    coachCare.isDebuff -> Color(0xE01C080A)
                                    else -> Color(0xD8171106)
                                },
                                borderColor = when {
                                    coachCare.isBuff -> AccentLime.copy(alpha = 0.85f)
                                    coachCare.isDebuff -> AccentRed.copy(alpha = 0.85f)
                                    else -> AccentGold.copy(alpha = 0.72f)
                                },
                                lipColor = Color(0xFF0A0703),
                                lipDepth = 1.5.dp,
                                elevation = 3.dp,
                                glowColor = when {
                                    coachCare.isBuff -> AccentLime
                                    coachCare.isDebuff -> AccentRed
                                    else -> AccentGold
                                },
                                onClick = { onToast(coachCare.detail) }
                            ) {
                                Text(
                                    text = coachCare.badgeLabel,
                                    color = when {
                                        coachCare.isBuff -> AccentLime
                                        coachCare.isDebuff -> Color(0xFFFCA5A5)
                                        else -> Color(0xFFFDE68A)
                                    },
                                    fontSize = 9.8.sp,
                                    lineHeight = 11.4.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                                )
                            }
                            // 3. 국대 랭킹 순위 (클릭 시 국대 랭킹 순위 팝업 연동)
                            Surface3D(
                                modifier = Modifier
                                    .heightIn(min = 28.dp)
                                    .testTag("home_nat_badge"),
                                cornerRadius = 8.dp,
                                topColor = Color(0xE6102A42),
                                bottomColor = Color(0xE6081624),
                                borderColor = AccentSky.copy(alpha = 0.85f),
                                lipColor = Color(0xFF040A12),
                                lipDepth = 2.dp,
                                elevation = 4.dp,
                                glowColor = AccentSky,
                                onClick = onOpenNatRank
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$natStatusLabel ▸",
                                        color = Color(0xFFBAE6FD),
                                        fontSize = 10.2.sp,
                                        lineHeight = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            // 4. 활성 버프 (예: 집중 수비, 타격감 상승)
                            if (activeBuff != null) {
                                Surface3D(
                                    modifier = Modifier.testTag("home_buff_badge"),
                                    cornerRadius = 7.dp,
                                    topColor = Color(0xD8153320),
                                    bottomColor = Color(0xD80A1A10),
                                    borderColor = AccentLime.copy(alpha = 0.78f),
                                    lipColor = Color(0xFF050E08),
                                    lipDepth = 1.5.dp,
                                    elevation = 3.dp,
                                    glowColor = AccentLime,
                                    onClick = {
                                        onToast("월간 버프 적용 중: ${activeBuff.label} (최소 1개월 유지 · 잔여 ${state.activeBuffMonthsLeft}개월)")
                                    }
                                ) {
                                    Text(
                                        text = if (activeBuff.label.startsWith("⚡")) activeBuff.label else "⚡ ${activeBuff.label}",
                                        color = AccentLime,
                                        fontSize = 9.4.sp,
                                        lineHeight = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 6.5.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            // 5. 소속팀 / 학년 / 대회표
                            Surface3D(
                                modifier = Modifier.testTag("team_emblem_badge"),
                                cornerRadius = 7.dp,
                                topColor = Color(0xCC1E2638),
                                bottomColor = Color(0xCC0D111A),
                                borderColor = Color(0x66FFFFFF),
                                lipColor = Color(0xFF04060A),
                                lipDepth = 1.5.dp,
                                elevation = 3.dp,
                                onClick = onOpenSchedule
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.5.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    ClubLogoBadge(teamName = activeClubTeam, size = 16.dp, variant = CrestVariant.CARD_MARK, role = p.role)
                                    Text(
                                        text = "${p.team} ${if (p.leagueIdx <= 2) "${p.gradeYear}학년" else p.fameRank} · 대회표 ▾",
                                        fontSize = 9.4.sp,
                                        lineHeight = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFE5E7EB),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            // 6. 프로 진입 이후 올스타 팬투표 순위 (발생 시 표시, 클릭 시 포지션별 팝업)
                            if (!isAmateur && state.allStarFanVotes > 0) {
                                val myVotePos = remember(p.role, p.pos, state.pitchingRole) {
                                    BaseballEngine.resolvePlayerNationalPosition(state)
                                }
                                val myPosVoteRank = remember(state.allStarFanVotes, p.team, p.name, p.role, p.pos, state.pitchingRole, ovr) {
                                    BaseballEngine.buildAllStarFanVoteRankings(state, positionFilter = myVotePos)
                                        .firstOrNull { it.isMe }?.rank ?: state.allStarVoteRank
                                }
                                Surface3D(
                                    modifier = Modifier.testTag("home_allstar_vote_badge"),
                                    cornerRadius = 7.dp,
                                    topColor = Color(0xD8311A4D),
                                    bottomColor = Color(0xD8170C26),
                                    borderColor = AccentPurple.copy(alpha = 0.85f),
                                    lipColor = Color(0xFF0A0512),
                                    lipDepth = 1.5.dp,
                                    elevation = 3.dp,
                                    glowColor = AccentPurple,
                                    onClick = onOpenFanVote
                                ) {
                                    Text(
                                        text = "⭐ 올스타 $myVotePos ${myPosVoteRank}위 ▾",
                                        color = Color(0xFFE9D5FF),
                                        fontSize = 9.4.sp,
                                        lineHeight = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 6.5.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.width(4.dp))

                        Surface3D(
                            modifier = Modifier.width(144.dp).testTag("home_radar_pod"),
                            cornerRadius = 10.dp,
                            topColor = Color(0xE0181E2B),
                            bottomColor = Color(0xE00B0E15),
                            borderColor = Color(0x33FFFFFF),
                            lipColor = Color(0xFF04060A),
                            lipDepth = 2.dp,
                            elevation = 6.dp,
                            onClick = onOpenInfo
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                RadarChart(
                                    axes = radarAxes,
                                    ovr = ovr,
                                    showOvrCenter = false,
                                    canvasWidth = 132.dp,
                                    canvasHeight = 64.dp
                                )
                            }
                        }
                    }

                    // Row 3: Bottom Bar — Crest + Player Identity (left) & Mini Stats Card (right)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Row(
                            modifier = Modifier.weight(1f).padding(end = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            SportsEmblemCrestCanvas(
                                teamName = activeClubTeam,
                                role = p.role,
                                pos = p.pos,
                                gradeOrOvrLabel = "OVR $ovr",
                                size = 36.dp
                            )
                            Text(
                                text = "${p.jerseyNumber}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = SportsSerifFontFamily,
                                color = AccentGold,
                                style = TextStyle(
                                    shadow = Shadow(color = Color(0xEE000000), offset = Offset(1f, 1.5f), blurRadius = 4f)
                                )
                            )
                            Text(
                                text = p.name,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                style = TextStyle(
                                    shadow = Shadow(color = Color(0xEE000000), offset = Offset(1f, 1.5f), blurRadius = 4f)
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Surface3D(
                                cornerRadius = 5.dp,
                                topColor = Color(0xFFD6FF47),
                                bottomColor = Color(0xFF8CC910),
                                borderColor = Color(0xFFEFFF9E),
                                lipColor = Color(0xFF4F7007),
                                lipDepth = 2.dp,
                                elevation = 3.dp,
                                glowColor = AccentLime
                            ) {
                                Text(
                                    text = p.pos,
                                    color = BgMain,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = SportsSerifFontFamily,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                                )
                            }
                        }

                    Surface3D(
                        modifier = Modifier.width(144.dp).testTag("home_mini_stats_card"),
                        cornerRadius = 9.dp,
                        topColor = Color(0xE0181D2A),
                        bottomColor = Color(0xE00A0C12),
                        borderColor = Color(0x2EFFFFFF),
                        lipColor = Color(0xFF040508),
                        lipDepth = 2.dp,
                        elevation = 5.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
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
            }
            HorizontalDivider(color = BorderColor)
        }

        // 2. v15 선수 컨디션 리포트 (체력 / 동기부여 / 컨디션 & 경기력 보정 & 회복)
        item {
            val formImpactPct = (((r.condition - 50) * 0.20 + (r.motivation - 50) * 0.18)).toInt()
            val formSign = if (formImpactPct >= 0) "+$formImpactPct%" else "$formImpactPct%"
            val formLabel = when {
                r.condition >= 80 && r.motivation >= 75 && r.hp >= 55 -> "절정의 폼 ($formSign)"
                r.hp < 35 || r.condition < 40 || r.motivation < 35 -> "컨디션 난조 ($formSign)"
                else -> "경기력 $formSign"
            }
            val formColor = when {
                r.condition >= 80 && r.motivation >= 75 && r.hp >= 55 -> Color(0xFF34D399)
                r.hp < 35 || r.condition < 40 || r.motivation < 35 -> Color(0xFFF87171)
                else -> AccentCyan
            }
            Surface3D(
                cornerRadius = 11.dp,
                topColor = clubPalette.surfaceTop,
                bottomColor = clubPalette.surfaceBottom,
                borderColor = clubPalette.borderAccent.copy(alpha = 0.6f),
                lipColor = clubPalette.lipShadow,
                lipDepth = 3.dp,
                elevation = 5.dp,
                metallicStitch = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 1.5.dp)
                    .testTag("home_status_strip")
            ) {
                Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            HudActionIcon3D(kind = "recover", tint = AccentEmerald, size = 14.dp)
                            Text(
                                text = "선수 컨디션 리포트 (OVR $ovr)",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Surface3D(
                                cornerRadius = 5.dp,
                                topColor = formColor.copy(alpha = 0.25f),
                                bottomColor = Color(0xFF0C1018),
                                borderColor = formColor.copy(alpha = 0.7f),
                                lipColor = Color(0xFF05070B),
                                lipDepth = 1.dp,
                                elevation = 2.dp
                            ) {
                                Text(
                                    text = formLabel,
                                    fontSize = 7.8.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = formColor,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Surface3D(
                            modifier = Modifier.testTag("recover_button"),
                            cornerRadius = 7.dp,
                            topColor = if (isMatchToday) Color(0xFF1B1F2B) else Color(0xFF283A14),
                            bottomColor = if (isMatchToday) Color(0xFF10131B) else Color(0xFF162109),
                            borderColor = if (isMatchToday) BorderColor else AccentLime,
                            lipColor = if (isMatchToday) Color(0xFF07090E) else Color(0xFF476407),
                            lipDepth = 2.dp,
                            elevation = 3.dp,
                            onClick = onRecoverClick
                        ) {
                            Text(
                                text = if (isMatchToday) "잠금" else "회복",
                                color = if (isMatchToday) TextSecondary else AccentLime,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MiniStatusGauge("체력", r.hp, r.maxHp, if (r.hp < 35) Color(0xFFEF4444) else Color(0xFF10B981), Modifier.weight(1f))
                        MiniStatusGauge("동기부여", r.motivation, 100, AccentGold, Modifier.weight(1f))
                        MiniStatusGauge("컨디션", r.condition, 100, AccentCyan, Modifier.weight(1f))
                    }
                }
            }
        }

        // 2.2. 경기일정 잠금 / 훈련 가능 상태 배너 + 자동훈련 모드 버튼
        item {
            Surface3D(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 6.dp, end = 6.dp, bottom = 2.dp)
                    .testTag("matchday_status_banner"),
                cornerRadius = 10.dp,
                topColor = if (isMatchToday) Color(0xFF2C240E) else Color(0xFF11261A),
                bottomColor = if (isMatchToday) Color(0xFF181408) else Color(0xFF0A160F),
                borderColor = if (isMatchToday) AccentGold else Color(0x6622C55E),
                lipColor = Color(0xFF05070B),
                lipDepth = 2.5.dp,
                elevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 3.5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            isInjured -> "🚑 부상 재활 중 (${state.injuryWeeks}주) · 훈련 제한"
                            isMatchToday -> "🏟️ 공식 경기일 (D-0)"
                            isTransferOpen -> "🟢 협상 개방 · D-${d.daysToNextMatch}"
                            else -> "✅ 훈련 가능 · D-${d.daysToNextMatch}"
                        },
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            isInjured -> Color(0xFFFCA5A5)
                            isMatchToday -> Color(0xFFFDE047)
                            else -> Color(0xFF86EFAC)
                        },
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(6.dp))
                    Surface3D(
                        cornerRadius = 7.dp,
                        topColor = if (autoTrainingEnabled) Color(0xFFD6FF47) else Color(0xFF222D3F),
                        bottomColor = if (autoTrainingEnabled) Color(0xFF8EC910) else Color(0xFF121824),
                        borderColor = if (autoTrainingEnabled) AccentLime else AccentCyan.copy(alpha = 0.65f),
                        lipColor = if (autoTrainingEnabled) Color(0xFF4C6E07) else Color(0xFF070A10),
                        lipDepth = 2.dp,
                        elevation = 3.dp,
                        modifier = Modifier.testTag("auto_training_toggle_button"),
                        onClick = onToggleAutoTraining
                    ) {
                        Text(
                            text = if (autoTrainingEnabled) "🤖 자동훈련 ON" else "▶ 자동훈련",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Black,
                            color = if (autoTrainingEnabled) BgMain else AccentCyan,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    if (isMatchToday) {
                        Spacer(Modifier.width(6.dp))
                        Surface3D(
                            cornerRadius = 6.dp,
                            topColor = Color(0xFFFFD54F),
                            bottomColor = Color(0xFFD97706),
                            borderColor = Color(0xFFFFF59D),
                            lipColor = Color(0xFF78350F),
                            lipDepth = 2.dp,
                            elevation = 3.dp,
                            onClick = onMatchClick
                        ) {
                            Text(
                                text = "출전 ▶",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.Black,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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
                    .padding(start = 6.dp, end = 6.dp, bottom = 2.dp)
                    .testTag("home_v13_status_badges"),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val rosterLabel = when {
                    state.mode == "MANAGER" -> "👔 감독/구단주 (${state.managerProspectName} OVR ${state.managerProspectOvr})"
                    isAmateur -> if (track.id.endsWith("_col")) "🎓 대학 주전 로스터" else "🏫 고교 주전 로스터"
                    state.isFuturesLeague -> "2군(퓨처스) 조정중"
                    else -> "1군 주전 로스터"
                }
                val rosterColor = when {
                    state.mode == "MANAGER" -> AccentGold
                    isAmateur -> AccentEmerald
                    state.isFuturesLeague -> AccentOrange
                    else -> AccentEmerald
                }
                Surface3D(
                    cornerRadius = 7.dp,
                    topColor = Color(0xFF142434),
                    bottomColor = Color(0xFF0A131C),
                    borderColor = rosterColor.copy(alpha = 0.72f),
                    lipColor = Color(0xFF04080D),
                    lipDepth = 2.dp,
                    elevation = 3.dp
                ) {
                    Text(
                        text = rosterLabel,
                        fontSize = 9.5.sp,
                        fontWeight = if (state.mode == "MANAGER") FontWeight.Black else FontWeight.ExtraBold,
                        color = rosterColor,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Surface3D(
                    cornerRadius = 7.dp,
                    topColor = if (state.injuryWeeks > 0) Color(0xFF3A161A) else Color(0xFF11263B),
                    bottomColor = if (state.injuryWeeks > 0) Color(0xFF1E0A0C) else Color(0xFF081420),
                    borderColor = if (state.injuryWeeks > 0) AccentRed else AccentSky.copy(alpha = 0.7f),
                    lipColor = Color(0xFF04070C),
                    lipDepth = 2.dp,
                    elevation = 3.dp
                ) {
                    Text(
                        text = if (state.injuryWeeks > 0) "🚑 부상 재활 (${state.injuryWeeks}주)" else "건강 양호",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (state.injuryWeeks > 0) Color(0xFFFCA5A5) else AccentSky,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                state.pendingContract?.let { pc ->
                    Surface3D(
                        cornerRadius = 7.dp,
                        topColor = Color(0xFF1F2D14),
                        bottomColor = Color(0xFF101909),
                        borderColor = AccentLime.copy(alpha = 0.78f),
                        lipColor = Color(0xFF060B04),
                        lipDepth = 2.dp,
                        elevation = 3.dp
                    ) {
                        Text(
                            text = "✍️ ${pc.effectiveYear}년 ${pc.team} 합류 대기",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Black,
                            color = AccentLime,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                if (state.mode == "PLAYER" && p.age >= 38) {
                    Surface3D(
                        cornerRadius = 7.dp,
                        topColor = Color(0xFF281942),
                        bottomColor = Color(0xFF140B24),
                        borderColor = AccentPurple,
                        lipColor = Color(0xFF090412),
                        lipDepth = 2.dp,
                        elevation = 3.dp
                    ) {
                        Text(
                            text = "⏳ 에이징 (${p.age}세)",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFD8B4FE),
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
                    .padding(start = 6.dp, end = 6.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface3D(
                    modifier = Modifier
                        .weight(1.7f)
                        .minimumInteractiveComponentSize()
                        .testTag("next_match_card"),
                    cornerRadius = 11.dp,
                    topColor = if (isMatchToday) Color(0xFF2B3814) else Color(0xFF1E2332),
                    bottomColor = if (isMatchToday) Color(0xFF151C09) else Color(0xFF10131C),
                    borderColor = if (isMatchToday) AccentLime else BorderColor,
                    lipColor = if (isMatchToday) Color(0xFF476407) else Color(0xFF05070B),
                    lipDepth = 2.5.dp,
                    elevation = 5.dp,
                    onClick = onMatchClick
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .shadow(4.dp, RoundedCornerShape(8.dp))
                                .clip(RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            MatchBadgeIcon3DCanvas(isMatchToday = isMatchToday)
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

                Surface3D(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("news_ticker_card"),
                    cornerRadius = 11.dp,
                    topColor = Color(0xFF1E2332),
                    bottomColor = Color(0xFF10131C),
                    borderColor = BorderColor,
                    lipColor = Color(0xFF05070B),
                    lipDepth = 3.dp,
                    elevation = 4.dp,
                    onClick = onOpenNews
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            HudActionIcon3D(kind = "news", tint = AccentCyan, size = 11.dp)
                            Text("NEWS", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = TextSecondary)
                        }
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

                Surface3D(
                    modifier = Modifier
                        .width(44.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("reroll_button"),
                    cornerRadius = 11.dp,
                    topColor = Color(0xFF2A2040),
                    bottomColor = Color(0xFF151022),
                    borderColor = Color(0xFF4C3380),
                    lipColor = Color(0xFF090612),
                    lipDepth = 2.5.dp,
                    elevation = 4.dp,
                    onClick = onRerollClick
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        HudActionIcon3D(kind = "reroll", tint = Color(0xFFC084FC), size = 14.dp)
                        Text("${r.rerollLeft}", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFC084FC))
                    }
                }
            }
        }

        // 4. 훈련 4종 카드 리스트 (세로 높이 +15% 확대 + Lv.1~20 랜덤 경험치 바 + 3D 벡터 아이콘)
        itemsIndexed(state.currentTrainings) { index, tr ->
            val isHeal = tr.hpDelta > 0
            val iconKind = when {
                tr.isEvent -> "event"
                tr.money > 0L -> "money"
                isHeal -> "heal"
                else -> "train"
            }
            val iconAccent = when {
                tr.isEvent -> AccentGold
                tr.money > 0L -> AccentEmerald
                isHeal -> AccentSky
                index % 2 == 0 -> AccentIndigo
                else -> AccentPurple
            }
            val cardTopCol = when {
                tr.isEvent -> Color(0xFF332612)
                tr.money > 0L -> Color(0xFF1A2A24)
                isHeal -> Color(0xFF162738)
                index % 2 == 0 -> Color(0xFF1D2335)
                else -> Color(0xFF231E36)
            }
            val cardBotCol = when {
                tr.isEvent -> Color(0xFF1A1207)
                tr.money > 0L -> Color(0xFF0B1612)
                isHeal -> Color(0xFF0A141F)
                index % 2 == 0 -> Color(0xFF0F131E)
                else -> Color(0xFF120F1F)
            }
            val cardBorderCol = when {
                tr.isEvent -> AccentGold.copy(alpha = 0.75f)
                tr.money > 0L -> AccentEmerald.copy(alpha = 0.62f)
                isHeal -> AccentSky.copy(alpha = 0.62f)
                index % 2 == 0 -> AccentIndigo.copy(alpha = 0.55f)
                else -> AccentPurple.copy(alpha = 0.55f)
            }
            val isMaxLv = tr.lv >= 20
            val reqXp = tr.reqXp.coerceAtLeast(1)
            val xpRatio = if (isMaxLv) 1f else (tr.prog.toFloat() / reqXp).coerceIn(0.02f, 1f)
            Surface3D(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .heightIn(min = 63.7.dp)
                    .testTag("train_card_$index"),
                cornerRadius = 10.dp,
                topColor = cardTopCol,
                bottomColor = cardBotCol,
                borderColor = cardBorderCol,
                lipColor = Color(0xFF05070B),
                lipDepth = 2.5.dp,
                elevation = 4.dp,
                metallicStitch = tr.isEvent,
                perspectiveTiltX = -0.8f,
                onClick = { onTrainClick(index) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .shadow(3.dp, RoundedCornerShape(7.dp), spotColor = iconAccent)
                                .clip(RoundedCornerShape(7.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            TrainingIcon3DCanvas(kind = iconKind, accentColor = iconAccent)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (tr.isEvent) {
                                    Text("★", color = AccentGold, fontSize = 10.5.sp, fontWeight = FontWeight.Black)
                                }
                                Text(
                                    text = tr.title,
                                    fontSize = 10.5.sp,
                                    lineHeight = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (tr.lv > 0) {
                                    val bonusExp = BaseballEngine.getTrainingLevelBonusExp(tr.lv, ovr)
                                    Surface3D(
                                        cornerRadius = 5.dp,
                                        topColor = if (isMaxLv) Color(0xFF3E3112) else if (tr.lv >= 10) Color(0xFF283A14) else Color(0xFF202A3D),
                                        bottomColor = Color(0xFF0D1119),
                                        borderColor = if (isMaxLv) AccentGold else if (tr.lv >= 10) AccentLime else AccentCyan.copy(alpha = 0.5f),
                                        lipDepth = 1.5.dp,
                                        elevation = 2.dp
                                    ) {
                                        Text(
                                            text = if (isMaxLv) "Lv.20 MAX" else "Lv.${tr.lv}",
                                            fontSize = 8.sp,
                                            lineHeight = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = NumericFontFamily,
                                            color = if (isMaxLv) AccentGold else if (tr.lv >= 10) AccentLime else AccentCyan,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                    if (bonusExp > 0) {
                                        Text(
                                            text = "+$bonusExp EXP",
                                            fontSize = 8.sp,
                                            lineHeight = 10.sp,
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
                                fontSize = 9.sp,
                                lineHeight = 11.5.sp,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (tr.lv > 0) {
                                Spacer(Modifier.height(3.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ProgressBar3D(
                                        progress = xpRatio,
                                        fillColors = if (isMaxLv) listOf(Color(0xFFFDE68A), AccentGold) else listOf(AccentLime, Color(0xFF65A30D)),
                                        height = 4.dp,
                                        cornerRadius = 2.dp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = if (isMaxLv) "MAX" else "${tr.prog}/${reqXp} XP",
                                        fontSize = 8.sp,
                                        lineHeight = 10.sp,
                                        fontFamily = NumericFontFamily,
                                        color = if (isMaxLv) AccentGold else TextMuted
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = when {
                            isInjured -> "재활잠금"
                            isMatchToday -> "경기우선"
                            isHeal -> "HP ▲"
                            else -> "HP ▼"
                        },
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = when {
                            isInjured -> AccentRed
                            isMatchToday -> TextSecondary
                            isHeal -> AccentLime
                            else -> AccentRed
                        }
                    )
                }
            }
        }

        if (state.injuryWeeks > 0) {
            item {
                Surface3D(
                    cornerRadius = 11.dp,
                    topColor = Color(0xFF3E181B),
                    bottomColor = Color(0xFF210B0D),
                    borderColor = AccentRed,
                    lipColor = Color(0xFF0E0405),
                    lipDepth = 3.dp,
                    elevation = 5.dp,
                    glowColor = AccentRed,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("home_rehab_button"),
                    onClick = onRehabInjury
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🏥 부상 재활 자동 건너뛰기 · 다음 일정 이동", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFFCA5A5))
                        Text("잔여 ${state.injuryWeeks}주 스킵", fontSize = 10.sp, fontFamily = NumericFontFamily, color = AccentGold)
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatCell(label: String, value: String, highlight: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFD8E0EE),
            style = TextStyle(
                shadow = Shadow(color = Color(0xDD000000), offset = Offset(0.5f, 1f), blurRadius = 3f)
            )
        )
        Text(
            text = value,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Black,
            color = if (highlight) AccentLime else Color.White,
            fontFamily = JetBrainsMonoFamily,
            style = TextStyle(
                shadow = Shadow(color = Color(0xEE000000), offset = Offset(1f, 1.5f), blurRadius = 4f)
            )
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
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                maxLines = 1
            )
            Text(
                text = "$value",
                fontSize = 9.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = valueColor,
                fontFamily = JetBrainsMonoFamily
            )
        }
        ProgressBar3D(
            progress = animRatio,
            fillColors = tierGradient,
            height = 6.dp,
            cornerRadius = 3.dp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

