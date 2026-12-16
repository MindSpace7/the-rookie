package com.example.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCatalog
import com.example.data.GameState
import com.example.engine.BaseballEngine
import com.example.ui.components.FullScreenModalOverlay
import com.example.ui.components.PrimaryLimeButton
import com.example.ui.components.SecondaryDarkButton
import com.example.ui.components.SectionBox
import com.example.ui.components.Surface3D
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun RetirementModal(
    state: GameState,
    isManualReview: Boolean,
    isFinalized: Boolean,
    onNegotiateExtension: (String) -> Unit,
    onFinalizeRetirement: () -> Unit,
    onStartManagerMode: () -> Unit,
    onOpenNewPlayer: () -> Unit,
    onStartMultiUniverse: (String) -> Unit = {},
    onDismiss: () -> Unit
) {
    var selectedOption by remember { mutableStateOf("cut30") }
    var showUniverseChoices by remember { mutableStateOf(false) }
    val p = state.player
    val league = GameCatalog.LEAGUES.getOrElse(p.leagueIdx) { GameCatalog.LEAGUES[0] }
    val ovr = remember(state.stats, state.equippedItems, state.skills, p.role) {
        BaseballEngine.calculateOVR(state)
    }
    val reqAvgOvr = BaseballEngine.getLeagueAverageOvr(p.leagueIdx)
    val canNegotiate = BaseballEngine.canNegotiateExtension(state)
    val hofScore = remember(state.careerStats, state.titles, state.goldMedals, ovr) {
        BaseballEngine.calcHofInductionScore(state)
    }
    val inducted = hofScore >= 300
    val s = state.seasonStats
    val avgStr = if (s.ab > 0) String.format(Locale.US, "%.3f", s.hits.toDouble() / s.ab) else ".000"

    FullScreenModalOverlay(backgroundColor = Color(0xF5070A10)) {
        Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isFinalized) "HALL OF FAME & SECOND CAREER" else "RETIREMENT & EXTENSION",
                            fontSize = 10.sp,
                            color = AccentGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = when {
                                isFinalized -> "🏛️ 커리어 최종 정산 & HOF"
                                isManualReview -> "🎖️ 은퇴 & 명예의 전당 심사"
                                else -> "⏳ 만 ${p.age}세 거취 & 연장 협상"
                            },
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!isFinalized) {
                            if (canNegotiate && !isManualReview) {
                                androidx.compose.material3.Button(
                                    onClick = { onNegotiateExtension(selectedOption) },
                                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                        containerColor = AccentLime,
                                        contentColor = BgMain
                                    ),
                                    shape = RoundedCornerShape(7.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.heightIn(min = 34.dp).testTag("retirement_top_extend_button")
                                ) {
                                    Text("연장", fontSize = 10.5.sp, fontWeight = FontWeight.Black, maxLines = 1)
                                }
                            }
                            androidx.compose.material3.OutlinedButton(
                                onClick = onFinalizeRetirement,
                                shape = RoundedCornerShape(7.dp),
                                border = BorderStroke(1.dp, AccentGold.copy(alpha = 0.7f)),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.heightIn(min = 34.dp).testTag("retirement_top_retire_button")
                            ) {
                                Text("은퇴", fontSize = 10.5.sp, color = AccentGold, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        } else {
                            androidx.compose.material3.Button(
                                onClick = onStartManagerMode,
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                    containerColor = AccentLime,
                                    contentColor = BgMain
                                ),
                                shape = RoundedCornerShape(7.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.heightIn(min = 34.dp).testTag("retirement_top_manager_button")
                            ) {
                                Text("2회차", fontSize = 10.5.sp, fontWeight = FontWeight.Black, maxLines = 1)
                            }
                        }
                        if (isManualReview || isFinalized) {
                            androidx.compose.material3.OutlinedButton(
                                onClick = onDismiss,
                                shape = RoundedCornerShape(7.dp),
                                border = BorderStroke(1.dp, BorderColor),
                                contentPadding = PaddingValues(horizontal = 7.dp, vertical = 4.dp),
                                modifier = Modifier.heightIn(min = 34.dp)
                            ) {
                                Text("닫기", fontSize = 10.5.sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                }
                HorizontalDivider(color = BorderColor)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!isFinalized) {
                        SectionBox(borderColor = AccentGold) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${p.name} (${p.age}세) 기량 검증",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Surface3D(
                                    cornerRadius = 6.dp,
                                    topColor = if (canNegotiate) Color(0xFF1D3B1A) else Color(0xFF3E161A),
                                    bottomColor = if (canNegotiate) Color(0xFF0E1F0C) else Color(0xFF1E090B),
                                    borderColor = if (canNegotiate) AccentLime else Color(0xFFEF4444),
                                    lipDepth = 1.5.dp,
                                    elevation = 2.dp
                                ) {
                                    Text(
                                        text = if (canNegotiate) "연장 협상 가능" else "은퇴 권고",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (canNegotiate) AccentLime else Color(0xFFF87171),
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "• 현재 소속 리그: ${league.name} (평균 기준 OVR $reqAvgOvr)\n" +
                                    "• 선수 현재 OVR: $ovr (${if (ovr >= reqAvgOvr) "리그 평균 이상" else "리그 평균 미달"})\n" +
                                    "• 직전 시즌 성적: 타율 $avgStr · ${s.hr}홈런 · ${s.rbi}타점\n" +
                                    "• HOF 헌액 점수: ${hofScore}pt / 300pt\n" +
                                    "• 에이징 커브: 38세 이후 매년 신체 능력이 하락하지만, 50세 이상이라도 리그 평균 OVR($reqAvgOvr)+ 유지 시 현역 연장 협상이 가능합니다.",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE2E8F0),
                                lineHeight = 19.sp
                            )
                        }

                        if (canNegotiate) {
                            SectionBox(borderColor = Color(0x6622C55E)) {
                                Text("🤝 프런트 현역 연장 협상 조건", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = AccentLime)
                                Spacer(Modifier.height(8.dp))
                                val options = listOf(
                                    Triple("cut30", "연봉 30% 자진 삭감 & 플레잉코치", "성공률 95%"),
                                    Triple("cut10", "연봉 10% 삭감 & 성적 옵션 계약", "성공률 75%"),
                                    Triple("keep", "기존 연봉 동결 요구", "성공률 45%")
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    options.forEach { (key, title, probLabel) ->
                                        val selected = selectedOption == key
                                        Surface3D(
                                            cornerRadius = 10.dp,
                                            topColor = if (selected) Color(0xFF1D3526) else Color(0xFF191F2E),
                                            bottomColor = if (selected) Color(0xFF0E1B13) else Color(0xFF0C1018),
                                            borderColor = if (selected) AccentLime else BorderColor,
                                            lipColor = if (selected) Color(0xFF3E5906) else Color(0xFF05070B),
                                            lipDepth = 2.5.dp,
                                            elevation = if (selected) 5.dp else 3.dp,
                                            perspectiveTiltX = if (selected) -1.2f else 0f,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("extend_opt_$key"),
                                            onClick = { selectedOption = key }
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = title,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (selected) AccentLime else Color.White,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Text(
                                                    text = probLabel,
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = AccentGold,
                                                    fontFamily = JetBrainsMonoFamily
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            SectionBox(borderColor = Color(0x66EF4444)) {
                                Text("⚠️ 현역 은퇴 권고", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFF87171))
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "에이징 커브로 인해 현재 OVR($ovr)이 ${league.name} 평균($reqAvgOvr)에 미치지 못해 구단이 명예 은퇴식을 제안했습니다.",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextSecondary,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    } else {
                        SectionBox(borderColor = if (inducted) AccentGold else BorderColor) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (inducted) "👑🏛️👑" else "⚾🎖️⚾",
                                    fontSize = 30.sp
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = if (inducted) "명예의 전당(HOF) 영구 헌액 확정!" else "위대한 야구 인생을 마친 레전드 은퇴",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (inducted) AccentGold else Color.White,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "심사 점수 ${hofScore}pt (헌액 기준 300pt)",
                                    fontSize = 12.sp,
                                    color = TextSecondary,
                                    fontFamily = JetBrainsMonoFamily
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "• 은퇴 연령: 만 ${p.age}세 (출신: ${state.almaMater})\n" +
                                    "• 통산 기록: ${state.careerStats.games}경기 · ${state.careerStats.hits}안타 · ${state.careerStats.hr}홈런 · ${state.careerStats.rbi}타점\n" +
                                    "• 우승 및 메달: 리그 우승 ${state.titles.size}회 · 국제대회 메달 ${state.goldMedals}개\n" +
                                    "• 누적 자산 / 팬덤: ${GameCatalog.formatNumber(state.resources.money)}원 · ${GameCatalog.formatNumber(state.fans)}명",
                                fontSize = 12.sp,
                                color = Color(0xFFE2E8F0),
                                lineHeight = 19.sp
                            )
                        }

                        SectionBox(borderColor = Color(0x888B5CF6)) {
                            Text("🎯 은퇴 이후 진로 선택", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFC4B5FD))
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "은퇴 정산을 마치고 새 유망주를 시작하거나, 감독/구단주 2회차 또는 멀티유니버스 세계관으로 이어갈 수 있습니다.",
                                fontSize = 11.5.sp,
                                color = TextSecondary,
                                lineHeight = 16.sp
                            )
                            Spacer(Modifier.height(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                // Choice 1: 은퇴 (새 유망주)
                                Surface3D(
                                    cornerRadius = 10.dp,
                                    topColor = Color(0xFF1F2738),
                                    bottomColor = Color(0xFF111622),
                                    borderColor = AccentGold.copy(alpha = 0.7f),
                                    lipColor = Color(0xFF06080E),
                                    lipDepth = 2.5.dp,
                                    elevation = 4.dp,
                                    modifier = Modifier.fillMaxWidth().testTag("post_retire_choice_retire"),
                                    onClick = onOpenNewPlayer
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("🎖️ 은퇴 (새 유망주 시작)", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = AccentGold)
                                            Text("명예의 전당 기록을 남기고 새로운 커리어를 시작합니다.", fontSize = 10.sp, color = TextSecondary)
                                        }
                                        Text("선택 ›", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentGold)
                                    }
                                }
                                // Choice 2: 감독
                                Surface3D(
                                    cornerRadius = 10.dp,
                                    topColor = Color(0xFF1B3312),
                                    bottomColor = Color(0xFF0E1B09),
                                    borderColor = AccentLime.copy(alpha = 0.8f),
                                    lipColor = Color(0xFF050A03),
                                    lipDepth = 2.5.dp,
                                    elevation = 4.dp,
                                    modifier = Modifier.fillMaxWidth().testTag("post_retire_choice_manager"),
                                    onClick = onStartManagerMode
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("👔 감독 (구단주 겸 2회차)", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = AccentLime)
                                            Text("${p.team}의 구단주 겸 감독으로 부임하여 차세대 유망주를 육성합니다.", fontSize = 10.sp, color = TextSecondary)
                                        }
                                        Text("선택 ›", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentLime)
                                    }
                                }
                                // Choice 3: 멀티유니버스
                                Surface3D(
                                    cornerRadius = 10.dp,
                                    topColor = Color(0xFF281942),
                                    bottomColor = Color(0xFF130B21),
                                    borderColor = Color(0xFFA78BFA).copy(alpha = 0.85f),
                                    lipColor = Color(0xFF07040D),
                                    lipDepth = 2.5.dp,
                                    elevation = 4.dp,
                                    modifier = Modifier.fillMaxWidth().testTag("post_retire_choice_universe"),
                                    onClick = { showUniverseChoices = !showUniverseChoices }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("🌐 멀티유니버스 (평행세계)", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFD8B4FE))
                                            Text("다른 출발점의 평행세계 커리어를 새로 시작합니다.", fontSize = 10.sp, color = TextSecondary)
                                        }
                                        Text(if (showUniverseChoices) "접기 ▲" else "펼치기 ▼", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD8B4FE))
                                    }
                                }
                                if (showUniverseChoices) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(start = 6.dp, end = 6.dp, top = 2.dp),
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        GameCatalog.MULTI_UNIVERSE_PRESETS.forEach { preset ->
                                            Surface3D(
                                                cornerRadius = 8.dp,
                                                topColor = Color(0xFF1E2233),
                                                bottomColor = Color(0xFF10131F),
                                                borderColor = Color(0xFF8B5CF6).copy(alpha = 0.65f),
                                                lipDepth = 2.dp,
                                                elevation = 3.dp,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("retirement_universe_${preset.id}"),
                                                onClick = { onStartMultiUniverse(preset.id) }
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = preset.label,
                                                            fontSize = 11.5.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = Color.White
                                                        )
                                                        Text(
                                                            text = "출발 리그: ${GameCatalog.WORLD_LEAGUE_ROADMAP.find { it.id == preset.leagueTrackId }?.fullName ?: preset.leagueTrackId}",
                                                            fontSize = 9.5.sp,
                                                            color = AccentCyan
                                                        )
                                                    }
                                                    Text("시작", fontSize = 10.sp, fontWeight = FontWeight.Black, color = AccentLime)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Sticky Footer
                HorizontalDivider(color = BorderColor)
                Surface3D(
                    cornerRadius = 0.dp,
                    topColor = Color(0xFF131926),
                    bottomColor = Color(0xFF090C13),
                    borderColor = BorderColor,
                    lipDepth = 0.dp,
                    elevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!isFinalized) {
                            if (isManualReview) {
                                SecondaryDarkButton(
                                    text = "현역 계속 뛰기",
                                    modifier = Modifier.weight(1f),
                                    onClick = onDismiss
                                )
                            } else {
                                SecondaryDarkButton(
                                    text = "명예 은퇴",
                                    modifier = Modifier.weight(1f),
                                    onClick = onFinalizeRetirement
                                )
                            }
                            if (canNegotiate && !isManualReview) {
                                PrimaryLimeButton(
                                    text = "✍️ 연장 협상하기",
                                    modifier = Modifier.weight(1.4f).testTag("negotiate_extension_button"),
                                    onClick = { onNegotiateExtension(selectedOption) }
                                )
                            } else {
                                PrimaryLimeButton(
                                    text = "🏆 은퇴 & HOF 심사",
                                    modifier = Modifier.weight(1.4f).testTag("finalize_retirement_button"),
                                    onClick = onFinalizeRetirement
                                )
                            }
                        } else {
                            SecondaryDarkButton(
                                text = "은퇴 · 새 시작",
                                modifier = Modifier.weight(1f).testTag("retirement_footer_retire_button"),
                                onClick = onOpenNewPlayer
                            )
                            PrimaryLimeButton(
                                text = "👔 감독 시작",
                                modifier = Modifier.weight(1f).testTag("start_manager_mode_button"),
                                onClick = onStartManagerMode
                            )
                            SecondaryDarkButton(
                                text = "🌐 멀티유니버스",
                                active = showUniverseChoices,
                                modifier = Modifier.weight(1.1f).testTag("retirement_footer_universe_button"),
                                onClick = { showUniverseChoices = !showUniverseChoices }
                            )
                        }
                    }
                }
            }
        }
    }
