package com.example.ui.modals

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.GameCatalog
import com.example.data.GameState
import com.example.engine.BaseballEngine
import com.example.ui.components.ClubLogoBadge
import com.example.ui.components.CrestVariant
import com.example.ui.components.PrimaryLimeButton
import com.example.ui.components.ProgressBar3D
import com.example.ui.components.SecondaryDarkButton
import com.example.ui.components.Surface3D
import com.example.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun LeagueSchedulePopupDialog(
    state: GameState,
    onOpenFullLeagueSystem: () -> Unit,
    onStartMatchIfReady: () -> Unit,
    onDismiss: () -> Unit
) {
    val p = state.player
    val d = state.date
    val s = state.seasonStats
    val track = remember(p.leagueIdx, p.worldLeagueId, p.gradeYear) {
        GameCatalog.resolveWorldLeagueTrack(state)
    }
    val schedule = remember(state.seasonStats.games, state.date, state.player.team, state.player.leagueIdx, state.player.worldLeagueId, state.activeIntlEvent, state.activePostseasonStage) {
        BaseballEngine.getUpcomingLeagueSchedule(state, count = 5)
    }
    val myTeam = if (state.activeIntlEvent != null) "대한민국 대표팀" else p.team
    val progressRatio = (s.games.toFloat() / track.gamesPerSeason.coerceAtLeast(1)).coerceIn(0.03f, 1f)
    val isMatchToday = d.daysToNextMatch <= 0

    val scaleAnim = remember { Animatable(0.86f) }
    val alphaAnim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        alphaAnim.animateTo(1f, animationSpec = tween(200, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        scaleAnim.animateTo(1f, animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow))
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .widthIn(max = 420.dp)
                .graphicsLayer {
                    scaleX = scaleAnim.value
                    scaleY = scaleAnim.value
                    alpha = alphaAnim.value
                    cameraDistance = 16f * density
                    rotationX = (1f - scaleAnim.value) * 14f
                }
                .testTag("league_schedule_popup_dialog"),
            contentAlignment = Alignment.Center
        ) {
            Surface3D(
                cornerRadius = 18.dp,
                topColor = Color(0xFF1D273B),
                bottomColor = Color(0xFF0C111B),
                borderColor = AccentSky,
                lipColor = Color(0xFF07192B),
                lipDepth = 5.dp,
                elevation = 14.dp,
                glowColor = AccentSky,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(AccentSky.copy(alpha = 0.22f), Color.Transparent),
                                center = Offset(size.width * 0.5f, 36.dp.toPx()),
                                radius = size.width * 0.65f
                            ),
                            center = Offset(size.width * 0.5f, 36.dp.toPx()),
                            radius = size.width * 0.65f
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${track.countryFlag} ${track.shortName} 공식 일정표",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AccentSky
                                )
                                Text(
                                    text = track.fullName,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface3D(
                                cornerRadius = 8.dp,
                                topColor = Color(0xFF1B2B44),
                                bottomColor = Color(0xFF0C1524),
                                borderColor = AccentCyan.copy(alpha = 0.6f),
                                lipDepth = 2.dp,
                                elevation = 3.dp
                            ) {
                                Text(
                                    text = "${d.year}시즌",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = AccentCyan,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Season progress summary card
                        Surface3D(
                            cornerRadius = 11.dp,
                            topColor = Color(0xFF151E2E),
                            bottomColor = Color(0xFF0A0F18),
                            borderColor = Color(0xFF28354C),
                            lipDepth = 2.dp,
                            elevation = 3.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        ClubLogoBadge(teamName = myTeam, size = 20.dp, variant = CrestVariant.CARD_MARK)
                                        Text(
                                            text = myTeam,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                    }
                                    Text(
                                        text = "${s.games} / ${track.gamesPerSeason}G (${s.wins}승 ${s.losses}패)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = JetBrainsMonoFamily,
                                        color = AccentLime
                                    )
                                }
                                ProgressBar3D(
                                    progress = progressRatio,
                                    fillColors = listOf(AccentSky, AccentLime),
                                    height = 7.dp,
                                    cornerRadius = 4.dp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                val leagueCfg = GameCatalog.getLeagueTournamentConfig(track.id)
                                Text(
                                    text = "${track.scaleLabel} · ${leagueCfg.scheduleSummary}" + if (BaseballEngine.isAmateurLeague(state)) " · 단일 로스터(2군 없음)" else "",
                                    fontSize = 10.sp,
                                    color = TextSecondary
                                )
                            }
                        }

                        Text(
                            text = "📅 다가오는 리그 일정",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            schedule.forEach { item ->
                                val isHighlight = item.isNextMatch
                                Surface3D(
                                    cornerRadius = 10.dp,
                                    topColor = if (isHighlight) Color(0xFF233217) else Color(0xFF141B29),
                                    bottomColor = if (isHighlight) Color(0xFF121A0B) else Color(0xFF0A0E16),
                                    borderColor = if (isHighlight) AccentLime else Color(0xFF253045),
                                    lipDepth = if (isHighlight) 2.5.dp else 1.5.dp,
                                    elevation = if (isHighlight) 4.dp else 2.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            ClubLogoBadge(teamName = item.opponent, size = 24.dp, variant = CrestVariant.CARD_MARK)
                                            Column {
                                                Text(
                                                    text = "${item.dateStr} · vs ${item.opponent}",
                                                    fontSize = 11.5.sp,
                                                    fontWeight = if (isHighlight) FontWeight.Black else FontWeight.Bold,
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${item.stageTag} · ${item.venue}",
                                                    fontSize = 9.5.sp,
                                                    color = TextSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        Surface3D(
                                            cornerRadius = 6.dp,
                                            topColor = if (isHighlight) Color(0xFFD6FF47) else Color(0xFF1E2738),
                                            bottomColor = if (isHighlight) Color(0xFF8CC910) else Color(0xFF101520),
                                            borderColor = if (isHighlight) AccentLime else BorderColor,
                                            lipDepth = 1.dp,
                                            elevation = 2.dp
                                        ) {
                                            Text(
                                                text = if (isHighlight) {
                                                    if (isMatchToday) "오늘 D-0" else "다음 D-${d.daysToNextMatch}"
                                                } else {
                                                    "${item.round}G"
                                                },
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = JetBrainsMonoFamily,
                                                color = if (isHighlight) BgMain else TextSecondary,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // League milestone hint (국가·리그 등급별 포스트시즌/월드시리즈 안내)
                        val tournamentConfig = GameCatalog.getLeagueTournamentConfig(track.id)
                        val milestoneHint = buildString {
                            append(tournamentConfig.milestoneHint)
                            state.pendingContract?.let { pc ->
                                append("\n✍️ ${pc.effectiveYear}시즌 ${pc.team} 합류 예약 완료")
                            }
                        }
                        Surface3D(
                            cornerRadius = 9.dp,
                            topColor = Color(0xFF1D1A10),
                            bottomColor = Color(0xFF0E0C07),
                            borderColor = AccentGold.copy(alpha = 0.55f),
                            lipDepth = 1.5.dp,
                            elevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = milestoneHint,
                                fontSize = 10.sp,
                                color = Color(0xFFFDE68A),
                                lineHeight = 14.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SecondaryDarkButton(
                                text = "전체 리그 보기",
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("schedule_open_league_system"),
                                onClick = onOpenFullLeagueSystem
                            )
                            PrimaryLimeButton(
                                text = if (isMatchToday) "경기 시작 준비" else "확인",
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("league_schedule_popup_close"),
                                onClick = if (isMatchToday) onStartMatchIfReady else onDismiss
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MatchStartPopupDialog(
    state: GameState,
    onStartMatch: () -> Unit,
    onDismiss: () -> Unit
) {
    val p = state.player
    val track = remember(p.leagueIdx, p.worldLeagueId, p.gradeYear) {
        GameCatalog.resolveWorldLeagueTrack(state)
    }
    val myTeam = if (state.activeIntlEvent != null) "대한민국 대표팀" else p.team
    val oppTeam = state.date.nextOpponent
    val stageTitle = when {
        state.activeIntlEvent != null -> "🇰🇷 ${state.activeIntlEvent}"
        state.activePostseasonStage != null -> "🏆 ${state.activePostseasonStage}"
        else -> "${track.countryFlag} ${track.shortName}"
    }

    val scaleAnim = remember { Animatable(0.84f) }
    val alphaAnim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        alphaAnim.animateTo(1f, animationSpec = tween(200, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        scaleAnim.animateTo(1f, animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow))
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .widthIn(max = 400.dp)
                .graphicsLayer {
                    scaleX = scaleAnim.value
                    scaleY = scaleAnim.value
                    alpha = alphaAnim.value
                    cameraDistance = 16f * density
                    rotationX = (1f - scaleAnim.value) * 16f
                }
                .testTag("match_start_popup_dialog"),
            contentAlignment = Alignment.Center
        ) {
            Surface3D(
                cornerRadius = 20.dp,
                topColor = Color(0xFF212C1A),
                bottomColor = Color(0xFF0C110A),
                borderColor = AccentLime,
                lipColor = Color(0xFF3E5908),
                lipDepth = 6.dp,
                elevation = 16.dp,
                glowColor = AccentLime,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(AccentLime.copy(alpha = 0.24f), Color.Transparent),
                                center = Offset(size.width * 0.5f, 40.dp.toPx()),
                                radius = size.width * 0.7f
                            ),
                            center = Offset(size.width * 0.5f, 40.dp.toPx()),
                            radius = size.width * 0.7f
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface3D(
                            cornerRadius = 12.dp,
                            topColor = AccentLime.copy(alpha = 0.26f),
                            bottomColor = Color(0xFF0D1408),
                            borderColor = AccentLime.copy(alpha = 0.8f),
                            lipDepth = 1.5.dp,
                            elevation = 3.dp
                        ) {
                            Text(
                                text = "$stageTitle · 공식 경기일 D-0",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = AccentLime,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                            )
                        }

                        Text(
                            text = "플레이볼 준비 완료!",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )

                        // Matchup card
                        Surface3D(
                            cornerRadius = 13.dp,
                            topColor = Color(0xFF171E2E),
                            bottomColor = Color(0xFF0B0F18),
                            borderColor = Color(0xFF2D3952),
                            lipDepth = 3.dp,
                            elevation = 5.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val myBrand = remember(myTeam) { GameCatalog.getTeamBrand(myTeam) }
                                    val myStyleLabel = when (myBrand.style) {
                                        "power" -> "파워·거포형"
                                        "speed" -> "스피드·기동형"
                                        else -> "투수·수비형"
                                    }
                                    ClubLogoBadge(teamName = myTeam, size = 76.dp, showBanner = true, variant = CrestVariant.MAIN_EMBLEM)
                                    Text(
                                        text = myTeam,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = myStyleLabel,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentLime
                                    )
                                }

                                Surface3D(
                                    cornerRadius = 14.dp,
                                    topColor = Color(0xFF2E2212),
                                    bottomColor = Color(0xFF171007),
                                    borderColor = AccentGold,
                                    lipDepth = 2.dp,
                                    elevation = 4.dp
                                ) {
                                    Text(
                                        text = "VS",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = JetBrainsMonoFamily,
                                        color = AccentGold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val oppBrand = remember(oppTeam) { GameCatalog.getTeamBrand(oppTeam) }
                                    val oppStyleLabel = when (oppBrand.style) {
                                        "power" -> "파워·거포형"
                                        "speed" -> "스피드·기동형"
                                        else -> "투수·수비형"
                                    }
                                    ClubLogoBadge(teamName = oppTeam, size = 76.dp, showBanner = true, variant = CrestVariant.MAIN_EMBLEM)
                                    Text(
                                        text = oppTeam,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = oppStyleLabel,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentCyan
                                    )
                                }
                            }
                        }

                        Text(
                            text = "🏟️ ${state.venue} · ${state.weatherIcon} ${state.weatherName}\n체력 ${state.resources.hp} · 컨디션 ${state.resources.condition} · ${if (p.role == "batter") "${state.battingOrder}번 타자" else "${state.pitchingRole} 등판"}",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )

                        PrimaryLimeButton(
                            text = "⚾ 경기 시작",
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("match_start_confirm_button"),
                            onClick = onStartMatch
                        )
                        SecondaryDarkButton(
                            text = "닫기",
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("match_start_cancel_button"),
                            onClick = onDismiss
                        )
                    }
                }
            }
        }
    }
}
