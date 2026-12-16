package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameState
import com.example.ui.components.PrimaryLimeButton
import com.example.ui.components.SecondaryDarkButton
import com.example.ui.components.SectionBox
import com.example.ui.theme.BgMain
import com.example.ui.theme.TextSecondary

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
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionBox {
                Text("커리어 및 선수 관리", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "새로운 투수 또는 타자 유망주를 생성하거나, 현재 육성 데이터를 백업해 추후 버전 업데이트 시에도 그대로 이어서 플레이할 수 있습니다.",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    lineHeight = 18.sp
                )
                Spacer(Modifier.height(12.dp))
                PrimaryLimeButton(
                    text = "+ 새 유망주 커리어 시작 (투수/타자 선택)",
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_player_button"),
                    onClick = onOpenCreateModal
                )
                Spacer(Modifier.height(10.dp))
                SecondaryDarkButton(
                    text = "💾 세이브 데이터 파일(.json) 백업 다운로드",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onExportSave
                )
                Spacer(Modifier.height(10.dp))
                SecondaryDarkButton(
                    text = "📂 백업 세이브 데이터 불러오기",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onImportSave
                )
                Spacer(Modifier.height(10.dp))
                SecondaryDarkButton(
                    text = "🏛️ 명예의 전당(HOF) 기록 열람",
                    modifier = Modifier.fillMaxWidth().testTag("settings_hof_button"),
                    onClick = onOpenHallOfFame
                )
                Spacer(Modifier.height(10.dp))
                SecondaryDarkButton(
                    text = "🎖️ 현역 은퇴 심사 & 2회차 감독/구단주",
                    modifier = Modifier.fillMaxWidth().testTag("settings_retirement_button"),
                    onClick = onOpenRetirementModal
                )
                Spacer(Modifier.height(10.dp))
                SecondaryDarkButton(
                    text = "🗑️ 현재 캐릭터 데이터 삭제",
                    modifier = Modifier.fillMaxWidth().testTag("settings_delete_character_button"),
                    onClick = onDeleteCharacterClick
                )
            }
        }

        item {
            SectionBox {
                Text("🔊 오디오 및 환경 설정", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "실전 야구 효과음(알루미늄/우드 배트 타구음, 포수 미트, 헛스윙 바람소리, 구장 함성, UI 클릭음)을 켜거나 끕니다.",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    lineHeight = 17.sp
                )
                Spacer(Modifier.height(10.dp))
                SecondaryDarkButton(
                    text = if (state.soundEnabled) "🔊 사운드 효과 켜짐 (실제 타구음/함성 활성화)" else "🔇 사운드 효과 음소거 중",
                    active = state.soundEnabled,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sound_toggle_settings_button"),
                    onClick = onToggleSound
                )
            }
        }

        item {
            SectionBox {
                Text("개발 & 시뮬레이션 테스트", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Spacer(Modifier.height(8.dp))
                SecondaryDarkButton(
                    text = "📅 다음 경기일 즉시 이동 (경기 테스트)",
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_next_match_button"),
                    onClick = onJumpToMatchDay
                )
                Spacer(Modifier.height(8.dp))
                SecondaryDarkButton(
                    text = "🏆 드래프트 / FA 협상 모달 테스트",
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("test_career_modal_button"),
                    onClick = onOpenTestCareerModal
                )
            }
        }

        item {
            SectionBox {
                Text("빌드 정보", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "• 타이틀: THE ROOKIE 3D 야구 육성 시뮬레이션\n" +
                        "• 엔진 버전: v18.0 (한·일·미 고교·대학·프로 9개 현실 리그 · 실제 경기수(30G/144G/143G/162G) · 한국 국적 통합 국대 랭킹 · 홈/정보/중계 뷰 최적화)\n" +
                        "• 활성 선수: ${state.player.name} (${state.player.team} · ${state.player.pos} · 출신: ${state.almaMater})\n" +
                        "• 현재 모드: ${if (state.mode == "MANAGER") "👔 감독/구단주 2회차" else "⚾ 현역 선수 커리어"}\n" +
                        "• 자동 저장 상태: 기기 내 로컬 저장소 실시간 동기화 중",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    lineHeight = 19.sp
                )
            }
        }
    }
}
