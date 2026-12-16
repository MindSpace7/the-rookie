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
import androidx.compose.material3.HorizontalDivider
import com.example.data.GameCatalog
import com.example.data.GameState
import com.example.engine.BaseballEngine
import com.example.ui.components.SportsEmblemCrestCanvas
import com.example.ui.components.Surface3D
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
    onDeleteCharacterClick: () -> Unit = {},
    onPlayPostseasonGame: () -> Unit = {},
    onActivateFrontOffice: (String) -> Unit = {},
    onRunFrontOfficeAction: (String) -> Unit = {},
    onRunStadiumAction: (String) -> Unit = {},
    onRunFarmPickAction: (String) -> Unit = {},
    onExecuteFaCapAction: (String) -> Unit = {},
    onRunYouthAcademyAction: (String) -> Unit = {},
    onStartMultiUniverse: (String) -> Unit = {}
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val curOvr = BaseballEngine.calculateOVR(state)
                        SportsEmblemCrestCanvas(
                            teamName = state.player.team,
                            role = state.player.role,
                            pos = state.player.pos,
                            gradeOrOvrLabel = "OVR $curOvr",
                            size = 38.dp
                        )
                        Column {
                            Text("커리어 · 선수 관리", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Text("백업 · 은퇴 · 캐릭터 관리", fontSize = 9.5.sp, color = TextSecondary)
                        }
                    }
                    Text(
                        text = "#${state.player.jerseyNumber} ${state.player.name}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentLime
                    )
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
            Surface3D(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_v30_franchise_hub_card"),
                cornerRadius = 12.dp,
                topColor = Color(0xFF1C2332),
                bottomColor = Color(0xFF10131C),
                borderColor = AccentCyan.copy(alpha = 0.55f),
                lipColor = Color(0xFF05070B),
                lipDepth = 4.dp,
                elevation = 6.dp,
                metallicStitch = true
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("🏆 포스트시즌 단기전 (3선승)", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = AccentGold)
                            Text(
                                text = "${state.postseasonStage} (${state.postseasonWins}승 ${state.postseasonLosses}패) · 우승 ${state.postseasonChampionships}회",
                                fontSize = 9.5.sp,
                                fontFamily = NumericFontFamily,
                                color = TextSecondary
                            )
                        }
                        Surface3D(
                            cornerRadius = 8.dp,
                            topColor = Color(0xFFFFD54F),
                            bottomColor = Color(0xFFD97706),
                            borderColor = Color(0xFFFFF59D),
                            lipColor = Color(0xFF78350F),
                            lipDepth = 2.5.dp,
                            elevation = 4.dp,
                            glowColor = AccentGold,
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("postseason_play_button"),
                            onClick = onPlayPostseasonGame
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = "단기전 1G",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = BgMain
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = BorderColor.copy(alpha = 0.5f))
                    Text(
                        text = "🏟️ 구장 Lv.${state.stadiumLevel}/5 · 지명권 ${state.draftPickTokens}장 · 유망주 ${state.farmProspects}명",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        CompactSettingsHubButton("구장 업글", Modifier.weight(1f).testTag("stadium_upgrade_button")) { onRunStadiumAction("STADIUM") }
                        CompactSettingsHubButton("수익 수금", Modifier.weight(1f).testTag("stadium_collect_button")) { onRunStadiumAction("COLLECT_REVENUE") }
                        CompactSettingsHubButton("지명권 확보", Modifier.weight(1f).testTag("farm_trade_pick_button")) { onRunFarmPickAction("TRADE_PICK") }
                        CompactSettingsHubButton("유망주 승격", Modifier.weight(1f).testTag("farm_promote_button")) { onRunFarmPickAction("PROMOTE_PROSPECT") }
                    }

                    HorizontalDivider(color = BorderColor.copy(alpha = 0.5f))
                    Text(
                        text = "🏛️ 프런트 [${if (state.frontOfficeActive) state.frontOfficeRoleTitle else "미취임"}] · 자금 ${GameCatalog.formatNumber(state.clubBudgetMan)}만",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentCyan
                    )
                    if (!state.frontOfficeActive) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            CompactSettingsHubButton("감독 취임", Modifier.weight(1f).testTag("fo_manager_btn")) { onActivateFrontOffice("MANAGER") }
                            CompactSettingsHubButton("단장(GM) 취임", Modifier.weight(1f).testTag("fo_gm_btn")) { onActivateFrontOffice("GM") }
                            CompactSettingsHubButton("구단주 취임", Modifier.weight(1f).testTag("fo_owner_btn")) { onActivateFrontOffice("OWNER") }
                        }
                    } else {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            CompactSettingsHubButton("신인 지명", Modifier.weight(1f).testTag("fo_draft_btn")) { onRunFrontOfficeAction("DRAFT") }
                            CompactSettingsHubButton("용병 영입", Modifier.weight(1f).testTag("fo_foreign_btn")) { onRunFrontOfficeAction("FOREIGN") }
                            CompactSettingsHubButton("구단 시즌", Modifier.weight(1f).testTag("fo_sim_btn")) { onRunFrontOfficeAction("SEASON_SIM") }
                        }
                    }

                    HorizontalDivider(color = BorderColor.copy(alpha = 0.5f))
                    Text(
                        text = "💼 샐러리캡 ${GameCatalog.formatNumber(state.currentPayrollMan)}/${GameCatalog.formatNumber(state.salaryCapLimitMan)}만 · 🎓 유스 ${if (state.academyFounded) "Lv.${state.academyLevel} (${state.academyDisciples.size}명)" else "미창단"}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentLime
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        CompactSettingsHubButton("FA 대형계약", Modifier.weight(1f).testTag("cap_sign_fa_btn")) { onExecuteFaCapAction("SIGN_BIG_FA") }
                        CompactSettingsHubButton("캡 초기화", Modifier.weight(1f).testTag("cap_reset_btn")) { onExecuteFaCapAction("RESET_CAP") }
                        CompactSettingsHubButton(
                            if (state.academyFounded) "유스 승격" else "유스 창단",
                            Modifier.weight(1f).testTag("youth_found_btn")
                        ) { onRunYouthAcademyAction("FOUND") }
                        CompactSettingsHubButton("1R 제자육성", Modifier.weight(1f).testTag("youth_train_btn")) { onRunYouthAcademyAction("TRAIN_DISCIPLE") }
                    }

                    HorizontalDivider(color = BorderColor.copy(alpha = 0.5f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🌐 멀티 유니버스 스타트", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFD8B4FE))
                        Text("극악 (HELL EXP)", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = AccentGold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        GameCatalog.MULTI_UNIVERSE_PRESETS.forEach { preset ->
                            val isSelected = state.selectedUniverseOrigin == preset.id
                            CompactSettingsHubButton(
                                text = preset.label.take(5),
                                active = isSelected,
                                modifier = Modifier.weight(1f).testTag("universe_${preset.id}")
                            ) { onStartMultiUniverse(preset.id) }
                        }
                    }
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
                        text = "v30.0 · 자동저장 ON",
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
private fun CompactSettingsHubButton(
    text: String,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    onClick: () -> Unit
) {
    Surface3D(
        cornerRadius = 8.dp,
        topColor = if (active) Color(0xFF2C3B14) else Color(0xFF202534),
        bottomColor = if (active) Color(0xFF18220A) else Color(0xFF11141D),
        borderColor = if (active) AccentLime else BorderColor,
        lipColor = if (active) Color(0xFF476407) else Color(0xFF06070B),
        lipDepth = 2.dp,
        elevation = 3.dp,
        modifier = modifier.minimumInteractiveComponentSize(),
        onClick = onClick
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (active) AccentLime else Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CompactSettingsCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Surface3D(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 12.dp,
        topColor = Color(0xFF1D2230),
        bottomColor = Color(0xFF10131B),
        borderColor = BorderColor,
        lipColor = Color(0xFF05070B),
        lipDepth = 4.dp,
        elevation = 6.dp,
        metallicStitch = true
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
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
    val topCol = when {
        isPrimary -> Color(0xFFD6FF47)
        active -> Color(0xFF283615)
        else -> Color(0xFF2B3143)
    }
    val botCol = when {
        isPrimary -> Color(0xFF8CC910)
        active -> Color(0xFF151C0B)
        else -> Color(0xFF181C27)
    }
    val stroke = borderColor ?: when {
        isPrimary -> Color(0xFFEFFF9E)
        active -> AccentLime
        else -> Color(0xFF394159)
    }
    val lip = when {
        isPrimary -> Color(0xFF4F7007)
        active -> Color(0xFF395006)
        else -> Color(0xFF080A0F)
    }
    val fg = textColor ?: when {
        isPrimary -> BgMain
        active -> AccentLime
        else -> Color.White
    }
    Surface3D(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 42.dp),
        cornerRadius = 9.dp,
        topColor = topCol,
        bottomColor = botCol,
        borderColor = stroke,
        lipColor = lip,
        lipDepth = 3.dp,
        elevation = 4.dp,
        onClick = onClick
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
                fontWeight = if (isPrimary) FontWeight.Black else FontWeight.Bold,
                color = fg,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

