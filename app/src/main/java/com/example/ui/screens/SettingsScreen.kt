package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameState
import com.example.ui.theme.*

@Composable
fun SettingsScreen(
    state: GameState,
    onOpenCreateModal: () -> Unit,
    onExportSave: () -> Unit,
    onImportSave: () -> Unit,
    onToggleSound: () -> Unit,
    onJumpToMatchDay: () -> Unit,
    onOpenTestCareerModal: () -> Unit,
    onOpenHallOfFame: () -> Unit,
    onOpenRetirementModal: () -> Unit,
    onDeleteCharacterClick: () -> Unit = {}
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMain)
            .testTag("settings_lazy_column"),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        item {
            CompactSettingsCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("커리어 · 선수 관리", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text("백업 · 은퇴 · 캐릭터 관리", fontSize = 9.5.sp, color = TextSecondary)
                }
                Spacer(Modifier.height(5.dp))
                CompactSettingsActionButton(
                    text = "+ 새 유망주 커리어 시작 (투수/타자)",
                    isPrimary = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_player_button"),
                    onClick = onOpenCreateModal
                )
                Spacer(Modifier.height(5.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    CompactSettingsActionButton(
                        text = "💾 백업 저장",
                        modifier = Modifier.weight(1f),
                        onClick = onExportSave
                    )
                    CompactSettingsActionButton(
                        text = "📂 불러오기",
                        modifier = Modifier.weight(1f),
                        onClick = onImportSave
                    )
                    CompactSettingsActionButton(
                        text = "🗑️ 삭제",
                        borderColor = AccentRed.copy(alpha = 0.55f),
                        textColor = Color(0xFFFCA5A5),
                        modifier = Modifier
                            .weight(0.9f)
                            .testTag("settings_delete_character_button"),
                        onClick = onDeleteCharacterClick
                    )
                }
                Spacer(Modifier.height(5.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    CompactSettingsActionButton(
                        text = "🏛️ 명예의 전당",
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_hof_button"),
                        onClick = onOpenHallOfFame
                    )
                    CompactSettingsActionButton(
                        text = "🎖️ 은퇴 · 2회차 감독",
                        modifier = Modifier
                            .weight(1.15f)
                            .testTag("settings_retirement_button"),
                        onClick = onOpenRetirementModal
                    )
                }
            }
        }

        item {
            CompactSettingsCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🔊 사운드 · 시뮬레이션 테스트", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text(
                        text = if (state.soundEnabled) "효과음 ON" else "음소거",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (state.soundEnabled) AccentLime else TextMuted
                    )
                }
                Spacer(Modifier.height(5.dp))
                CompactSettingsActionButton(
                    text = if (state.soundEnabled) "🔊 사운드 효과 켜짐 (타구음·미트·함성)" else "🔇 사운드 효과 음소거 중",
                    active = state.soundEnabled,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sound_toggle_settings_button"),
                    onClick = onToggleSound
                )
                Spacer(Modifier.height(5.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    CompactSettingsActionButton(
                        text = "📅 다음 경기일 이동",
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_next_match_button"),
                        onClick = onJumpToMatchDay
                    )
                    CompactSettingsActionButton(
                        text = "🏆 드래프트/FA 테스트",
                        modifier = Modifier
                            .weight(1f)
                            .testTag("test_career_modal_button"),
                        onClick = onOpenTestCareerModal
                    )
                }
            }
        }

        item {
            CompactSettingsCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("빌드 정보", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text(
                        text = "v28.0 · 자동저장 ON",
                        fontSize = 9.5.sp,
                        fontFamily = NumericFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = AccentCyan
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "• 활성: ${state.player.name} (${state.player.team} · ${state.player.pos}) · ${if (state.mode == "MANAGER") "감독/구단주 2회차" else "현역 커리어"}\n" +
                        "• 엔진: 한·일·미 9개 현실 리그 · 로컬 저장소 실시간 동기화",
                    fontSize = 10.sp,
                    color = TextSecondary,
                    lineHeight = 14.sp
                )
            }
        }
    }
}

@Composable
private fun CompactSettingsCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = BgCard,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            content = content
        )
    }
}

@Composable
private fun CompactSettingsActionButton(
    text: String,
    isPrimary: Boolean = false,
    active: Boolean = false,
    borderColor: Color? = null,
    textColor: Color? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg = when {
        isPrimary -> AccentLime
        active -> Color(0xFF1A2512)
        else -> Color(0xFF222634)
    }
    val stroke = borderColor ?: when {
        isPrimary -> AccentLime
        active -> AccentLime
        else -> Color(0xFF32384B)
    }
    val fg = textColor ?: when {
        isPrimary -> BgMain
        active -> AccentLime
        else -> Color.White
    }
    Surface(
        onClick = onClick,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 42.dp),
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(1.dp, stroke)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = 11.sp,
                fontWeight = if (isPrimary) FontWeight.ExtraBold else FontWeight.Bold,
                color = fg,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

