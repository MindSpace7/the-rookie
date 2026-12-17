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
import androidx.compose.runtime.remember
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
import com.example.audio.MatchSoundCue
import com.example.data.GameCatalog
import com.example.data.GameState
import com.example.engine.BaseballEngine
import com.example.ui.components.ClubHudPalette
import com.example.ui.components.HudActionIcon3D
import com.example.ui.components.SportsEmblemCrestCanvas
import com.example.ui.components.Surface3D
import com.example.ui.components.rememberClubHudPalette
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
    onStartMultiUniverse: (String) -> Unit = {},
    onPreviewSound: (MatchSoundCue) -> Unit = {},
    onOpenLeagueModal: () -> Unit = {}
) {
    val clubPalette = rememberClubHudPalette(state)
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMain)
            .testTag("settings_lazy_column"),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        item {
            CompactSettingsCard(clubPalette = clubPalette) {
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
                        text = "백업 저장",
                        iconKind = "save",
                        modifier = Modifier.weight(1f),
                        onClick = onExportSave
                    )
                    CompactSettingsActionButton(
                        text = "불러오기",
                        iconKind = "load",
                        modifier = Modifier.weight(1f),
                        onClick = onImportSave
                    )
                    CompactSettingsActionButton(
                        text = "삭제",
                        iconKind = "delete",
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
                        text = "명예의 전당",
                        iconKind = "trophy",
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_hof_button"),
                        onClick = onOpenHallOfFame
                    )
                    CompactSettingsActionButton(
                        text = "은퇴 · 2회차 감독",
                        iconKind = "profile",
                        modifier = Modifier
                            .weight(1.15f)
                            .testTag("settings_retirement_button"),
                        onClick = onOpenRetirementModal
                    )
                }
            }
        }

        item {
            val track = GameCatalog.resolveWorldLeagueTrack(state)
            val curOvr = BaseballEngine.calculateOVR(state)
            val clubBrand = GameCatalog.getTeamBrand(state.player.team)
            val clubStyleLabel = when (clubBrand.style) {
                "power" -> "파워·거포형"
                "speed" -> "스피드·기동형"
                else -> "투수·수비형"
            }
            val roadmap = remember { GameCatalog.WORLD_LEAGUE_ROADMAP }
            val nextTrack = roadmap
                .filter { it.reqOvr > track.reqOvr }
                .minByOrNull { it.reqOvr }
            CompactSettingsCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🌐 리그 정보", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text(
                        text = "${track.countryFlag} ${track.shortName}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = AccentCyan
                    )
                }
                Spacer(Modifier.height(5.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF121723), RoundedCornerShape(8.dp))
                        .padding(horizontal = 9.dp, vertical = 7.dp)
                        .testTag("settings_league_info_summary"),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "${track.fullName} · 정규 ${track.gamesPerSeason}경기제",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "소속 구단: ${state.player.team} ($clubStyleLabel) · ${track.scaleLabel}",
                        fontSize = 9.5.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = if (nextTrack != null) {
                            val ovrGap = (nextTrack.reqOvr - curOvr).coerceAtLeast(0)
                            val readyText = if (ovrGap == 0) "진출 가능 ✅" else "OVR +${ovrGap} 필요"
                            "현재 OVR $curOvr · 다음 목표 ${nextTrack.countryFlag} ${nextTrack.shortName} (OVR ${nextTrack.reqOvr} · $readyText)"
                        } else {
                            "현재 OVR $curOvr · 세계 최상위 리그 소속"
                        },
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Black,
                        color = if (nextTrack != null && curOvr >= nextTrack.reqOvr) AccentLime else AccentGold
                    )
                }
                Spacer(Modifier.height(6.dp))
                CompactSettingsActionButton(
                    text = "🌏 세계 리그 정보",
                    active = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_league_info_button"),
                    onClick = onOpenLeagueModal
                )
            }
        }

        item {
            CompactSettingsCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        HudActionIcon3D(
                            kind = if (state.soundEnabled) "sound_on" else "sound_off",
                            tint = if (state.soundEnabled) AccentLime else TextMuted,
                            size = 14.dp,
                            active = state.soundEnabled
                        )
                        Text("사운드", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                    Text(
                        text = if (state.soundEnabled) "효과음 ON" else "음소거",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (state.soundEnabled) AccentLime else TextMuted
                    )
                }
                Spacer(Modifier.height(5.dp))
                CompactSettingsActionButton(
                    text = if (state.soundEnabled) "사운드 효과 켜짐 (타구·투구·판정·함성)" else "사운드 효과 음소거 중",
                    iconKind = if (state.soundEnabled) "sound_on" else "sound_off",
                    active = state.soundEnabled,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sound_toggle_settings_button"),
                    onClick = onToggleSound
                )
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
    clubPalette: ClubHudPalette? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface3D(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 12.dp,
        topColor = clubPalette?.panelTop ?: Color(0xFF1D2230),
        bottomColor = clubPalette?.panelBottom ?: Color(0xFF10131B),
        borderColor = clubPalette?.borderAccent?.copy(alpha = 0.65f) ?: BorderColor,
        lipColor = clubPalette?.lipShadow ?: Color(0xFF05070B),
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
    iconKind: String? = null,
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (iconKind != null) {
                HudActionIcon3D(kind = iconKind, tint = fg, size = 13.dp)
                Spacer(Modifier.width(4.dp))
            }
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

