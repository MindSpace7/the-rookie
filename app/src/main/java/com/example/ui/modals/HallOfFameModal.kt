package com.example.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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
import kotlin.math.max

@Composable
fun HallOfFameModal(
    state: GameState,
    onSaveNow: () -> Unit,
    onExportSave: () -> Unit,
    onImportSave: () -> Unit,
    onDismiss: () -> Unit
) {
    val p = state.player
    val c = state.careerStats
    val ovr = BaseballEngine.calculateOVR(state)
    val hofRank = when {
        state.hofScore >= 100 -> "👑 영구결번 & 명예의 전당 헌액 확정"
        state.hofScore >= 30 -> "⭐ 리그 대표 프랜차이즈 스타"
        else -> "🌱 유망주 성장 단계 (+1pt 극악 누적 · 목표 30 / 100점)"
    }
    val unlockedTrophies = state.trophies.count { it.unlocked }

    FullScreenModalOverlay(backgroundColor = Color(0xF5050608)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
        ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("HALL OF FAME & POSTSEASON", fontSize = 11.sp, color = AccentGold, fontWeight = FontWeight.ExtraBold)
                        Text("🏛️ 명예의 전당 · 레전드 기록실", fontSize = 17.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }
                    SecondaryDarkButton(
                        text = "닫기",
                        modifier = Modifier.testTag("hof_modal_close"),
                        onClick = onDismiss
                    )
                }
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = BorderColor)
                Spacer(Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        SectionBox(borderColor = AccentGold) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("#${p.jerseyNumber} ${p.name} · ${p.team} (${p.pos})", fontSize = 15.sp, fontWeight = FontWeight.Black, color = Color.White)
                                    Text("현재 OVR $ovr · ${p.fameRank}", fontSize = 11.5.sp, fontWeight = FontWeight.Black, color = AccentLime)
                                }
                                Surface3D(
                                    cornerRadius = 9.dp,
                                    topColor = Color(0xFF3E3112),
                                    bottomColor = Color(0xFF1E1708),
                                    borderColor = AccentGold.copy(alpha = 0.8f),
                                    lipColor = Color(0xFF423007),
                                    lipDepth = 2.5.dp,
                                    elevation = 4.dp,
                                    glowColor = AccentGold
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("HOF 포인트", fontSize = 9.sp, color = AccentGold, fontWeight = FontWeight.Bold)
                                        Text("${state.hofScore}점", fontSize = 15.sp, color = AccentGold, fontWeight = FontWeight.Black, fontFamily = JetBrainsMonoFamily)
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Surface3D(
                                cornerRadius = 9.dp,
                                topColor = Color(0xFF161D2B),
                                bottomColor = Color(0xFF0A0E16),
                                borderColor = BorderColor,
                                lipDepth = 2.dp,
                                elevation = 3.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "헌액 등급: $hofRank",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AccentLime,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }
                            if (state.hofSpeechText.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "🎙️ ${state.hofSpeechText}",
                                    fontSize = 11.sp,
                                    color = Color(0xFFE2E8F0),
                                    lineHeight = 16.sp
                                )
                            }
                            if (state.careerMoments.isNotEmpty()) {
                                Spacer(Modifier.height(6.dp))
                                state.careerMoments.takeLast(3).forEach { m ->
                                    Text("• $m", fontSize = 10.sp, color = AccentCyan)
                                }
                            }
                            if (state.activePostseasonStage != null) {
                                Spacer(Modifier.height(6.dp))
                                Surface3D(
                                    cornerRadius = 9.dp,
                                    topColor = Color(0xFF3E161A),
                                    bottomColor = Color(0xFF1F0A0C),
                                    borderColor = AccentRed,
                                    lipDepth = 2.dp,
                                    elevation = 4.dp,
                                    glowColor = AccentRed,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "🔥 현재 포스트시즌 진행 중: ${state.activePostseasonStage}!",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFFFCA5A5),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    item {
                        SectionBox {
                            Text("통산 커리어 레전드 지표", fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Spacer(Modifier.height(8.dp))
                            val cells = if (p.role == "batter") {
                                val avg = if (c.ab > 0) String.format(Locale.US, "%.3f", c.hits.toDouble() / c.ab) else ".000"
                                listOf(
                                    "통산 타율" to "$avg (${c.hits}H)",
                                    "홈런 / 타점" to "${c.hr}HR / ${c.rbi}타점",
                                    "출장 / 도루" to "${c.games}G / ${c.sb}SB",
                                    "국제대회 금메달" to "🥇 ${state.goldMedals}개"
                                )
                            } else {
                                val era = if (c.ipOuts > 0) String.format(Locale.US, "%.2f", (c.er * 27.0) / max(1, c.ipOuts)) else "0.00"
                                listOf(
                                    "통산 ERA" to "$era (${c.wins}승)",
                                    "이닝 / 탈삼진" to "${c.ipOuts / 3}.${c.ipOuts % 3}IP / ${c.soPit}K",
                                    "통산 출장" to "${c.games}경기",
                                    "국제대회 금메달" to "🥇 ${state.goldMedals}개"
                                )
                            }
                            cells.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    pair.forEach { (label, valText) ->
                                        Surface3D(
                                            cornerRadius = 9.dp,
                                            topColor = Color(0xFF192030),
                                            bottomColor = Color(0xFF0C1018),
                                            borderColor = BorderColor,
                                            lipDepth = 2.5.dp,
                                            elevation = 4.dp,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text(label, fontSize = 10.sp, color = TextSecondary)
                                                Spacer(Modifier.height(2.dp))
                                                Text(valText, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, fontFamily = JetBrainsMonoFamily)
                                            }
                                        }
                                    }
                                }
                            }
                            Text(
                                text = "누적 수익: 🪙 ${GameCatalog.formatNumber(c.moneyEarned)}원 · 획득 트로피: ${unlockedTrophies}개",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                            Spacer(Modifier.height(4.dp))
                            val tierInfo = BaseballEngine.getFandomTierInfo(state.fans)
                            Text(
                                text = "💖 공식 팬덤: ${GameCatalog.formatNumber(state.fans)}명 (${tierInfo.tierName})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF9A8D4)
                            )
                        }
                    }

                    item {
                        SectionBox {
                            Text("포스트시즌 우승 & 시리즈 MVP 이력 (${state.titles.size}회)", fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Spacer(Modifier.height(8.dp))
                            if (state.titles.isEmpty()) {
                                Text(
                                    text = "아직 우승 타이틀이 없습니다. 고교 전국대회 결승 또는 KBO 한국시리즈·NPB·MLB 월드시리즈에서 우승해 영구 기록을 남기세요!",
                                    fontSize = 11.5.sp,
                                    color = TextSecondary,
                                    lineHeight = 17.sp
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    state.titles.forEach { title ->
                                        Surface3D(
                                            cornerRadius = 9.dp,
                                            topColor = Color(0xFF332810),
                                            bottomColor = Color(0xFF171206),
                                            borderColor = AccentGold.copy(alpha = 0.65f),
                                            lipDepth = 2.dp,
                                            elevation = 4.dp,
                                            glowColor = AccentGold,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "🏆 $title",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = AccentGold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        SectionBox {
                            Text("세이브 & 커리어 백업 관리", fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Spacer(Modifier.height(8.dp))
                            PrimaryLimeButton(
                                text = "💾 현재 선수 커리어 즉시 저장",
                                modifier = Modifier.fillMaxWidth().testTag("hof_save_now_button"),
                                onClick = onSaveNow
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SecondaryDarkButton("📤 JSON 백업", modifier = Modifier.weight(1f), onClick = onExportSave)
                                SecondaryDarkButton("📂 불러오기", modifier = Modifier.weight(1f), onClick = onImportSave)
                            }
                        }
                    }
            }
        }
    }
}
