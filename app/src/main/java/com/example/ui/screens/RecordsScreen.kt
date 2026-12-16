package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SecondaryDarkButton
import com.example.data.GameCatalog
import com.example.data.GameState
import com.example.engine.BaseballEngine
import com.example.ui.components.ClubLogoBadge
import com.example.ui.components.CrestVariant
import com.example.ui.components.FilterChipPill
import com.example.ui.components.SectionBox
import com.example.ui.components.SubTabsBar
import com.example.ui.components.Surface3D
import com.example.ui.theme.*
import com.example.viewmodel.RecordSubTab
import java.util.Locale
import kotlin.math.max

@Composable
fun RecordsScreen(
    state: GameState,
    subTab: RecordSubTab,
    recordScope: String,
    onSelectSubTab: (RecordSubTab) -> Unit,
    onSelectScope: (String) -> Unit,
    onOpenLeagueModal: () -> Unit,
    onOpenHallOfFame: () -> Unit,
    standingsSubTab: String = "team",
    onSelectStandingsSubTab: (String) -> Unit = {},
    onCycleLegend20: (Int) -> Unit = {},
    onGenerateHofSpeech: () -> Unit = {},
    onOpenFanVotePopup: () -> Unit = {},
    onToast: (String) -> Unit = {}
) {
    val clipboardManager = LocalClipboardManager.current
    val listState = rememberLazyListState()
    val myNatPos = remember(state.player.role, state.player.pos, state.pitchingRole) {
        BaseballEngine.resolvePlayerNationalPosition(state)
    }
    var natPosFilter by remember(myNatPos) { mutableStateOf(myNatPos) }
    var batterSortKey by remember { mutableStateOf("avg") }
    var batterSortAsc by remember { mutableStateOf(false) }
    var pitcherSortKey by remember { mutableStateOf("era") }
    var pitcherSortAsc by remember { mutableStateOf(true) }
    LaunchedEffect(subTab) {
        listState.scrollToItem(0)
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMain)
    ) {
        SubTabsBar(
            tabs = listOf(
                RecordSubTab.PERSONAL to "개인",
                RecordSubTab.GAMES to "경기",
                RecordSubTab.STANDINGS to "순위",
                RecordSubTab.AWARDS to "수상"
            ),
            selected = subTab,
            onSelect = onSelectSubTab
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .testTag("records_lazy_column"),
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            when (subTab) {
                RecordSubTab.PERSONAL -> {
                    val st = if (recordScope == "season") state.seasonStats else state.careerStats
                    val isBat = state.player.role == "batter"

                    if (isBat) {
                        val avg = if (st.ab > 0) st.hits.toDouble() / st.ab else 0.0
                        val obpDenom = st.ab + st.bb + st.sf
                        val obp = if (obpDenom > 0) (st.hits + st.bb).toDouble() / obpDenom else 0.0
                        val singles = max(0, st.hits - st.doubles - st.triples - st.hr)
                        val tb = singles + st.doubles * 2 + st.triples * 3 + st.hr * 4
                        val slg = if (st.ab > 0) tb.toDouble() / st.ab else 0.0
                        val ops = obp + slg
                        val iso = slg - avg
                        val babipDenom = st.ab - st.soBat - st.hr + st.sf
                        val babip = if (babipDenom > 0) (st.hits - st.hr).toDouble() / babipDenom else 0.0
                        val wobaDenom = st.ab + st.bb
                        val woba = if (wobaDenom > 0) (0.69 * st.bb + 0.89 * singles + 1.27 * st.doubles + 1.62 * st.triples + 2.10 * st.hr) / wobaDenom else 0.0
                        val war = (ops - 0.650) * st.pa * 0.012 + st.sb * 0.08
                        val bbPct = if (st.pa > 0) (st.bb.toDouble() / st.pa) * 100.0 else 0.0

                        item {
                            SectionBox {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "타자 핵심 성적 (${if (recordScope == "season") "올해 시즌" else "통산 누적"})",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        FilterChipPill("올해", recordScope == "season") { onSelectScope("season") }
                                        FilterChipPill("통산", recordScope == "career") { onSelectScope("career") }
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                SaberGrid3(
                                    listOf(
                                        Triple("타율 (AVG)", fmt(avg, 3), true),
                                        Triple("출장 / 타수", "${st.games}G / ${st.ab}", false),
                                        Triple("안타 / 홈런", "${st.hits}H / ${st.hr}HR", false),
                                        Triple("타점 (RBI)", "${st.rbi}", false),
                                        Triple("볼넷 (BB)", "${st.bb}", false),
                                        Triple("도루 (SB)", "${st.sb}", false)
                                    )
                                )
                            }
                        }

                        item {
                            SectionBox {
                                Text("세이버메트릭스 (Sabermetrics)", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                Spacer(Modifier.height(4.dp))
                                SaberGrid3(
                                    listOf(
                                        Triple("OPS", fmt(ops, 3), true),
                                        Triple("출루율 (OBP)", fmt(obp, 3), false),
                                        Triple("장타율 (SLG)", fmt(slg, 3), false),
                                        Triple("wOBA", fmt(woba, 3), true),
                                        Triple("순장타율 (ISO)", fmt(iso, 3), false),
                                        Triple("BABIP", fmt(babip, 3), false),
                                        Triple("추정 WAR", fmt(war, 2), true),
                                        Triple("BB%", "${fmt(bbPct, 1)}%", false),
                                        Triple("총루타 (TB)", "$tb", false)
                                    )
                                )
                            }
                        }
                    } else {
                        val ip = st.ipOuts / 3.0
                        val era = if (st.ipOuts > 0) (st.er * 27.0) / st.ipOuts else 0.0
                        val whip = if (ip > 0) (st.ha + st.bbPit) / ip else 0.0
                        val k9 = if (ip > 0) (st.soPit * 9.0) / ip else 0.0
                        val bb9 = if (ip > 0) (st.bbPit * 9.0) / ip else 0.0
                        val fip = if (ip > 0) max(0.0, ((13 * st.hra + 3 * st.bbPit - 2 * st.soPit) / ip) + 3.20) else 0.0
                        val kbb = if (st.bbPit > 0) st.soPit.toDouble() / st.bbPit else st.soPit.toDouble()
                        val war = ip * 0.035 + (4.20 - era) * 0.25

                        item {
                            SectionBox {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "투수 핵심 성적 (${if (recordScope == "season") "올해 시즌" else "통산 누적"})",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        FilterChipPill("올해", recordScope == "season") { onSelectScope("season") }
                                        FilterChipPill("통산", recordScope == "career") { onSelectScope("career") }
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                SaberGrid3(
                                    listOf(
                                        Triple("평균자책 (ERA)", fmt(era, 2), true),
                                        Triple("승 / 패", "${st.wins}승 ${st.losses}패", false),
                                        Triple("이닝 (IP)", "${st.ipOuts / 3}.${st.ipOuts % 3}", false),
                                        Triple("탈삼진 (SO)", "${st.soPit}", false),
                                        Triple("볼넷 (BB)", "${st.bbPit}", false),
                                        Triple("피안타 / 피홈런", "${st.ha} / ${st.hra}", false)
                                    )
                                )
                            }
                        }

                        item {
                            SectionBox {
                                Text("투수 세이버메트릭스 (Sabermetrics)", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                Spacer(Modifier.height(4.dp))
                                SaberGrid3(
                                    listOf(
                                        Triple("FIP", fmt(fip, 2), true),
                                        Triple("WHIP", fmt(whip, 2), false),
                                        Triple("K/9 (9이닝 삼진)", fmt(k9, 2), false),
                                        Triple("BB/9 (9이닝 볼넷)", fmt(bb9, 2), false),
                                        Triple("K/BB 비율", fmt(kbb, 2), true),
                                        Triple("추정 WAR", fmt(war, 2), true)
                                    )
                                )
                            }
                        }
                    }

                    // 시즌 및 통산 누적 성적 (정보 탭에서 세이버메트릭스 영역으로 이동)
                    item {
                        val s = state.seasonStats
                        val c = state.careerStats
                        val currentOvr = remember(state.stats, state.equippedItems, state.skills, state.player.role) {
                            BaseballEngine.calculateOVR(state)
                        }
                        val opsValue = remember(s) { BaseballEngine.calculatePlayerOPS(state) }
                        val warValue = remember(s, currentOvr, state.player.role) {
                            BaseballEngine.calculatePlayerWAR(state, currentOvr)
                        }
                        val cells = if (isBat) {
                            val avgStr = if (s.ab > 0) String.format(Locale.US, "%.3f", s.hits.toDouble() / s.ab) else "0.000"
                            listOf(
                                "시즌 타율" to avgStr,
                                "시즌 홈런" to "${s.hr}개",
                                "시즌 타점" to "${s.rbi}점",
                                "시즌 OPS" to String.format(Locale.US, "%.3f", opsValue),
                                "통산 경기" to "${c.games}G",
                                "통산 안타" to "${c.hits}안타",
                                "통산 홈런" to "${c.hr}홈런",
                                "통산 타점" to "${c.rbi}타점"
                            )
                        } else {
                            val eraStr = if (s.ipOuts > 0) String.format(Locale.US, "%.2f", (s.er * 27.0) / s.ipOuts) else "0.00"
                            val sInnings = "${s.ipOuts / 3}.${s.ipOuts % 3}"
                            val cInnings = "${c.ipOuts / 3}.${c.ipOuts % 3}"
                            listOf(
                                "시즌 ERA" to eraStr,
                                "시즌 승리" to "${s.wins}승",
                                "시즌 삼진" to "${s.soPit}K",
                                "시즌 이닝" to "${sInnings}이닝",
                                "통산 경기" to "${c.games}G",
                                "통산 승리" to "${c.wins}승",
                                "통산 이닝" to "${cInnings}이닝",
                                "통산 삼진" to "${c.soPit}K"
                            )
                        }
                        SectionBox(borderColor = AccentCyan.copy(alpha = 0.45f)) {
                            Column(modifier = Modifier.fillMaxWidth().testTag("records_season_career_grid")) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("시즌 및 통산 누적 성적", fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                    Surface3D(
                                        cornerRadius = 7.dp,
                                        topColor = Color(0xFF143547),
                                        bottomColor = Color(0xFF091B26),
                                        borderColor = AccentCyan.copy(alpha = 0.8f),
                                        lipColor = Color(0xFF040D14),
                                        lipDepth = 2.dp,
                                        elevation = 3.dp,
                                        glowColor = AccentCyan
                                    ) {
                                        Text(
                                            text = "WAR ${fmt(warValue, 1)}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = JetBrainsMonoFamily,
                                            color = AccentCyan,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                cells.chunked(4).forEachIndexed { rowIdx, chunk ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(bottom = if (rowIdx == 0) 3.dp else 0.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        chunk.forEachIndexed { colIdx, (label, value) ->
                                            val tileAccent = when {
                                                rowIdx == 0 && colIdx == 0 -> AccentLime
                                                rowIdx == 0 && colIdx == 1 -> AccentGold
                                                rowIdx == 0 && colIdx == 2 -> AccentSky
                                                rowIdx == 0 -> AccentEmerald
                                                else -> AccentIndigo
                                            }
                                            Surface3D(
                                                cornerRadius = 9.dp,
                                                topColor = Color(0xFF1D2333),
                                                bottomColor = Color(0xFF0E121A),
                                                borderColor = tileAccent.copy(alpha = if (rowIdx == 0) 0.55f else 0.35f),
                                                lipColor = Color(0xFF05070B),
                                                lipDepth = 2.dp,
                                                elevation = 4.dp,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Column(
                                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 3.dp, vertical = 5.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Text(
                                                        text = label,
                                                        fontSize = 9.5.sp,
                                                        color = TextSecondary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Spacer(Modifier.height(1.dp))
                                                    Text(
                                                        text = value,
                                                        fontSize = 11.5.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontFamily = JetBrainsMonoFamily,
                                                        color = if (rowIdx == 0) tileAccent else Color.White,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // v15 연도별 커리어 기록실 (Career Archive)
                    item {
                        SectionBox {
                            Row(
                                modifier = Modifier.fillMaxWidth().testTag("records_career_archive_card"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("📚 연도별 커리어 기록실", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                Text("시즌별 누적", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = AccentCyan)
                            }
                            Spacer(Modifier.height(4.dp))
                            if (state.careerArchive.isEmpty()) {
                                Text(
                                    text = "아직 마감된 시즌 기록이 없습니다. 시즌을 완주하면 연도별 성적이 영구 보관됩니다.",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    state.careerArchive.reversed().forEach { rec ->
                                        Surface3D(
                                            cornerRadius = 9.dp,
                                            topColor = Color(0xFF161E2E),
                                            bottomColor = Color(0xFF0A0E17),
                                            borderColor = Color(0xFF28354D),
                                            lipColor = Color(0xFF04060A),
                                            lipDepth = 2.dp,
                                            elevation = 3.dp,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                                            ) {
                                                Text(
                                                    text = "${rec.year}년 (${rec.age}세) · ${rec.teamName} [${rec.leagueName}]",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = AccentGold
                                                )
                                                Spacer(Modifier.height(2.dp))
                                                Text(
                                                    text = "${rec.games}G · 타율 ${rec.avg} · ${rec.hits}안타 · ${rec.hr}홈런 · ${rec.rbi}타점 · ERA ${rec.era}",
                                                    fontSize = 11.sp,
                                                    color = Color(0xFFE2E8F0),
                                                    fontFamily = JetBrainsMonoFamily
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                }

                RecordSubTab.GAMES -> {
                    item {
                        SectionBox {
                            Text("경기별 간단 성적 로그", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Spacer(Modifier.height(10.dp))
                            if (state.gameLogs.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("아직 출전한 경기 기록이 없습니다.", fontSize = 12.sp, color = TextSecondary)
                                }
                            } else {
                                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                                    Text("날짜", Modifier.weight(0.7f), fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                    Text("상대", Modifier.weight(1.1f), fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                    Text("결과", Modifier.weight(1f), fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                    Text("개인 성적", Modifier.weight(1.8f), fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                }
                                HorizontalDivider(color = BorderColor)
                                state.gameLogs.forEach { g ->
                                    val resColor = when {
                                        g.result.startsWith("승") -> AccentLime
                                        g.result.startsWith("무") -> AccentCyan
                                        else -> AccentRed
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(g.date, Modifier.weight(0.7f), fontSize = 11.sp, color = TextSecondary)
                                        Text(g.opponent, Modifier.weight(1.1f), fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                        Text(g.result, Modifier.weight(1f), fontSize = 11.sp, color = resColor, fontWeight = FontWeight.Bold)
                                        Text(g.summary, Modifier.weight(1.8f), fontSize = 11.sp, color = Color(0xFFE5E7EB))
                                    }
                                    HorizontalDivider(color = BorderColor.copy(alpha = 0.45f))
                                }
                            }
                        }
                    }
                }

                RecordSubTab.STANDINGS -> {
                    val track = GameCatalog.resolveWorldLeagueTrack(state)
                    val rows = state.teamStandings.ifEmpty {
                        BaseballEngine.buildInitialStandingsForTeams(track.teams, state.player.team)
                    }
                    val ovr = BaseballEngine.calculateOVR(state)
                    val isAmateur = BaseballEngine.isAmateurLeague(state)
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("standings_subtab_row"),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val chips = listOf(
                                "team" to "팀 순위",
                                "batter" to "타자 순위",
                                "pitcher" to "투수 순위",
                                "draft" to if (isAmateur) "드래프트/국대" else "국대랭킹"
                            )
                            chips.forEach { (key, label) ->
                                val active = standingsSubTab == key
                                Surface3D(
                                    onClick = { onSelectStandingsSubTab(key) },
                                    cornerRadius = 16.dp,
                                    topColor = if (active) Color(0xFF2B3B12) else Color(0xFF202534),
                                    bottomColor = if (active) Color(0xFF18220A) else Color(0xFF11141D),
                                    borderColor = if (active) AccentLime else BorderColor,
                                    lipColor = if (active) Color(0xFF476407) else Color(0xFF06070B),
                                    lipDepth = 2.dp,
                                    elevation = if (active) 4.dp else 2.dp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("standings_chip_$key")
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 7.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 10.5.sp,
                                            fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            color = if (active) AccentLime else TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    when (standingsSubTab) {
                        "batter" -> {
                            item {
                                val leaders = remember(state.seasonStats, state.player.team, state.player.name, state.player.role, batterSortKey, batterSortAsc) {
                                    BaseballEngine.buildLeagueBattingLeaders(state, batterSortKey, batterSortAsc)
                                }
                                SectionBox(borderColor = AccentGold.copy(alpha = 0.45f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("⚾ ${track.shortName} 타자 순위", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = AccentGold)
                                        Text("총 ${leaders.size}명 · 항목 클릭 정렬", fontSize = 9.sp, color = TextSecondary)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("#", Modifier.weight(0.36f), fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                        Text("선수", Modifier.weight(1.30f), fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                        val toggleBat = { key: String, defaultAsc: Boolean ->
                                            if (batterSortKey == key) {
                                                batterSortAsc = !batterSortAsc
                                            } else {
                                                batterSortKey = key
                                                batterSortAsc = defaultAsc
                                            }
                                        }
                                        SortableHeaderCell("타율", "avg", batterSortKey, batterSortAsc, 0.68f, "sort_bat_avg") { toggleBat("avg", false) }
                                        SortableHeaderCell("타점", "rbi", batterSortKey, batterSortAsc, 0.46f, "sort_bat_rbi") { toggleBat("rbi", false) }
                                        SortableHeaderCell("득점", "runs", batterSortKey, batterSortAsc, 0.46f, "sort_bat_runs") { toggleBat("runs", false) }
                                        SortableHeaderCell("홈런", "hr", batterSortKey, batterSortAsc, 0.46f, "sort_bat_hr") { toggleBat("hr", false) }
                                        SortableHeaderCell("안타", "hits", batterSortKey, batterSortAsc, 0.48f, "sort_bat_hits") { toggleBat("hits", false) }
                                        SortableHeaderCell("도루", "sb", batterSortKey, batterSortAsc, 0.44f, "sort_bat_sb") { toggleBat("sb", false) }
                                        SortableHeaderCell("OPS", "ops", batterSortKey, batterSortAsc, 0.66f, "sort_bat_ops") { toggleBat("ops", false) }
                                    }
                                    HorizontalDivider(color = BorderColor)
                                    leaders.forEach { b ->
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(if (b.isMe) Color(0x1FB4F51E) else Color.Transparent)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp, horizontal = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("${b.rank}", Modifier.weight(0.36f), fontSize = 10.5.sp, fontWeight = FontWeight.Black, fontFamily = NumericFontFamily, color = if (b.rank <= 3) AccentGold else Color.White, textAlign = TextAlign.Center)
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1.30f)
                                                        .padding(end = 3.dp),
                                                    contentAlignment = Alignment.CenterStart
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.Center)
                                                            .alpha(0.46f)
                                                    ) {
                                                        ClubLogoBadge(teamName = b.team, size = 26.dp, variant = CrestVariant.CARD_MARK)
                                                    }
                                                    Column {
                                                        Text(b.name, fontSize = 10.5.sp, lineHeight = 12.sp, fontWeight = if (b.isMe) FontWeight.ExtraBold else FontWeight.Bold, color = if (b.isMe) AccentLime else Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                        Text("${b.team.split(" ").first()} · ${b.pos}", fontSize = 8.2.sp, lineHeight = 9.5.sp, color = Color(0xFFB4BCD0), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    }
                                                }
                                                Text(b.avg, Modifier.weight(0.68f), fontSize = 9.8.sp, fontFamily = NumericFontFamily, fontWeight = if (batterSortKey == "avg") FontWeight.Black else FontWeight.Bold, color = AccentCyan, textAlign = TextAlign.End)
                                                Text("${b.rbi}", Modifier.weight(0.46f), fontSize = 9.8.sp, fontFamily = NumericFontFamily, fontWeight = if (batterSortKey == "rbi") FontWeight.Black else FontWeight.Normal, color = if (batterSortKey == "rbi") AccentLime else Color(0xFFE5EAF5), textAlign = TextAlign.End)
                                                Text("${b.runs}", Modifier.weight(0.46f), fontSize = 9.8.sp, fontFamily = NumericFontFamily, fontWeight = if (batterSortKey == "runs") FontWeight.Black else FontWeight.Normal, color = if (batterSortKey == "runs") AccentLime else Color(0xFFE5EAF5), textAlign = TextAlign.End)
                                                Text("${b.hr}", Modifier.weight(0.46f), fontSize = 9.8.sp, fontFamily = NumericFontFamily, fontWeight = if (batterSortKey == "hr") FontWeight.Black else FontWeight.Normal, color = if (batterSortKey == "hr") AccentLime else Color(0xFFE5EAF5), textAlign = TextAlign.End)
                                                Text("${b.hits}", Modifier.weight(0.48f), fontSize = 9.8.sp, fontFamily = NumericFontFamily, fontWeight = if (batterSortKey == "hits") FontWeight.Black else FontWeight.Normal, color = if (batterSortKey == "hits") AccentLime else Color(0xFFE5EAF5), textAlign = TextAlign.End)
                                                Text("${b.sb}", Modifier.weight(0.44f), fontSize = 9.8.sp, fontFamily = NumericFontFamily, fontWeight = if (batterSortKey == "sb") FontWeight.Black else FontWeight.Normal, color = if (batterSortKey == "sb") AccentLime else Color(0xFFE5EAF5), textAlign = TextAlign.End)
                                                Text(b.ops, Modifier.weight(0.66f), fontSize = 9.8.sp, fontFamily = NumericFontFamily, color = AccentGold, fontWeight = if (batterSortKey == "ops") FontWeight.Black else FontWeight.Bold, textAlign = TextAlign.End)
                                            }
                                        }
                                        HorizontalDivider(color = BorderColor.copy(alpha = 0.4f))
                                    }
                                }
                            }
                        }
                        "pitcher" -> {
                            item {
                                val leaders = remember(state.seasonStats, state.player.team, state.player.name, state.player.role, pitcherSortKey, pitcherSortAsc) {
                                    BaseballEngine.buildLeaguePitchingLeaders(state, pitcherSortKey, pitcherSortAsc)
                                }
                                SectionBox(borderColor = AccentCyan.copy(alpha = 0.45f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("🔥 ${track.shortName} 투수 순위", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = AccentCyan)
                                        Text("총 ${leaders.size}명 · 항목 클릭 정렬", fontSize = 9.sp, color = TextSecondary)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("#", Modifier.weight(0.30f), fontSize = 8.5.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                        Text("선수", Modifier.weight(1.10f), fontSize = 8.5.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                        val togglePit = { key: String, defaultAsc: Boolean ->
                                            if (pitcherSortKey == key) {
                                                pitcherSortAsc = !pitcherSortAsc
                                            } else {
                                                pitcherSortKey = key
                                                pitcherSortAsc = defaultAsc
                                            }
                                        }
                                        SortableHeaderCell("승패", "wl", pitcherSortKey, pitcherSortAsc, 0.54f, "sort_pit_wl") { togglePit("wl", false) }
                                        SortableHeaderCell("ERA", "era", pitcherSortKey, pitcherSortAsc, 0.60f, "sort_pit_era") { togglePit("era", true) }
                                        SortableHeaderCell("세", "saves", pitcherSortKey, pitcherSortAsc, 0.36f, "sort_pit_saves") { togglePit("saves", false) }
                                        SortableHeaderCell("홀", "holds", pitcherSortKey, pitcherSortAsc, 0.36f, "sort_pit_holds") { togglePit("holds", false) }
                                        SortableHeaderCell("이닝", "ip", pitcherSortKey, pitcherSortAsc, 0.56f, "sort_pit_ip") { togglePit("ip", false) }
                                        SortableHeaderCell("삼진", "so", pitcherSortKey, pitcherSortAsc, 0.46f, "sort_pit_so") { togglePit("so", false) }
                                        SortableHeaderCell("실점", "runs", pitcherSortKey, pitcherSortAsc, 0.42f, "sort_pit_runs") { togglePit("runs", true) }
                                        SortableHeaderCell("사구", "sagu", pitcherSortKey, pitcherSortAsc, 0.42f, "sort_pit_sagu") { togglePit("sagu", true) }
                                    }
                                    HorizontalDivider(color = BorderColor)
                                    leaders.forEach { pt ->
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(if (pt.isMe) Color(0x1FB4F51E) else Color.Transparent)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp, horizontal = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("${pt.rank}", Modifier.weight(0.30f), fontSize = 10.2.sp, fontWeight = FontWeight.Black, fontFamily = NumericFontFamily, color = if (pt.rank <= 3) AccentGold else Color.White, textAlign = TextAlign.Center)
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1.10f)
                                                        .padding(end = 2.dp),
                                                    contentAlignment = Alignment.CenterStart
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.Center)
                                                            .alpha(0.46f)
                                                    ) {
                                                        ClubLogoBadge(teamName = pt.team, size = 24.dp, variant = CrestVariant.CARD_MARK)
                                                    }
                                                    Column {
                                                        Text(pt.name, fontSize = 10.2.sp, lineHeight = 12.sp, fontWeight = if (pt.isMe) FontWeight.ExtraBold else FontWeight.Bold, color = if (pt.isMe) AccentLime else Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                        Text("${pt.team.split(" ").first()} · ${pt.role}", fontSize = 8.sp, lineHeight = 9.5.sp, color = Color(0xFFB4BCD0), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    }
                                                }
                                                Text("${pt.wins}-${pt.losses}", Modifier.weight(0.54f), fontSize = 9.4.sp, fontFamily = NumericFontFamily, fontWeight = if (pitcherSortKey == "wl") FontWeight.Black else FontWeight.Normal, color = if (pitcherSortKey == "wl") AccentLime else Color(0xFFE5EAF5), textAlign = TextAlign.End)
                                                Text(pt.era, Modifier.weight(0.60f), fontSize = 9.4.sp, fontFamily = NumericFontFamily, fontWeight = if (pitcherSortKey == "era") FontWeight.Black else FontWeight.Bold, color = AccentLime, textAlign = TextAlign.End)
                                                Text("${pt.saves}", Modifier.weight(0.36f), fontSize = 9.4.sp, fontFamily = NumericFontFamily, fontWeight = if (pitcherSortKey == "saves") FontWeight.Black else FontWeight.Normal, color = if (pitcherSortKey == "saves") AccentLime else Color(0xFFE5EAF5), textAlign = TextAlign.End)
                                                Text("${pt.holds}", Modifier.weight(0.36f), fontSize = 9.4.sp, fontFamily = NumericFontFamily, fontWeight = if (pitcherSortKey == "holds") FontWeight.Black else FontWeight.Normal, color = if (pitcherSortKey == "holds") AccentLime else Color(0xFFE5EAF5), textAlign = TextAlign.End)
                                                Text(pt.ip, Modifier.weight(0.56f), fontSize = 9.4.sp, fontFamily = NumericFontFamily, fontWeight = if (pitcherSortKey == "ip") FontWeight.Black else FontWeight.Normal, color = if (pitcherSortKey == "ip") AccentLime else Color(0xFFE5EAF5), textAlign = TextAlign.End)
                                                Text("${pt.so}", Modifier.weight(0.46f), fontSize = 9.4.sp, fontFamily = NumericFontFamily, fontWeight = if (pitcherSortKey == "so") FontWeight.Black else FontWeight.Normal, color = AccentCyan, textAlign = TextAlign.End)
                                                Text("${pt.runsAllowed}", Modifier.weight(0.42f), fontSize = 9.4.sp, fontFamily = NumericFontFamily, fontWeight = if (pitcherSortKey == "runs") FontWeight.Black else FontWeight.Normal, color = if (pitcherSortKey == "runs") AccentLime else Color(0xFFE5EAF5), textAlign = TextAlign.End)
                                                Text("${pt.saGu}", Modifier.weight(0.42f), fontSize = 9.4.sp, fontFamily = NumericFontFamily, fontWeight = if (pitcherSortKey == "sagu") FontWeight.Black else FontWeight.Normal, color = if (pitcherSortKey == "sagu") AccentLime else Color(0xFFB4BCD0), textAlign = TextAlign.End)
                                            }
                                        }
                                        HorizontalDivider(color = BorderColor.copy(alpha = 0.4f))
                                    }
                                }
                            }
                        }
                        "draft" -> {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    if (isAmateur) {
                                        val prospects = remember(state.stats, state.seasonStats, state.player.name, state.player.team) {
                                            BaseballEngine.buildDraftRankings(state)
                                        }
                                        SectionBox(borderColor = AccentLime.copy(alpha = 0.55f)) {
                                            Column(modifier = Modifier.fillMaxWidth().testTag("draft_rankings_card")) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text("🎓 KBO 신인 드래프트 순위", fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = AccentLime)
                                                    Text("TOP ${prospects.size}", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, fontFamily = NumericFontFamily, color = AccentCyan)
                                                }
                                                Spacer(Modifier.height(4.dp))
                                                Text(
                                                    text = "현재 시즌 성적만으로 실시간 지명 순위와 예상 드래프트 등급이 산정됩니다.",
                                                    fontSize = 10.sp,
                                                    color = TextSecondary
                                                )
                                                Spacer(Modifier.height(8.dp))
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .background(BgSub, RoundedCornerShape(6.dp))
                                                        .padding(horizontal = 4.dp, vertical = 5.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "순위",
                                                        modifier = Modifier.weight(0.32f),
                                                        fontSize = 8.5.sp,
                                                        color = TextSecondary,
                                                        fontWeight = FontWeight.Bold,
                                                        textAlign = TextAlign.Center,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                    Text(
                                                        text = "유망주",
                                                        modifier = Modifier.weight(1.22f).padding(start = 2.dp),
                                                        fontSize = 8.5.sp,
                                                        color = TextSecondary,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                    Text(
                                                        text = "핵심성적",
                                                        modifier = Modifier.weight(1.12f),
                                                        fontSize = 8.5.sp,
                                                        color = TextSecondary,
                                                        fontWeight = FontWeight.Bold,
                                                        textAlign = TextAlign.Center,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                    Text(
                                                        text = "OVR",
                                                        modifier = Modifier.weight(0.46f),
                                                        fontSize = 9.sp,
                                                        color = Color(0xFFE5EAF5),
                                                        fontWeight = FontWeight.Black,
                                                        textAlign = TextAlign.Center,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                    Text(
                                                        text = "예상",
                                                        modifier = Modifier.weight(0.76f),
                                                        fontSize = 8.5.sp,
                                                        color = TextSecondary,
                                                        fontWeight = FontWeight.Bold,
                                                        textAlign = TextAlign.Center,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                }
                                                Spacer(Modifier.height(3.dp))
                                                prospects.forEach { pr ->
                                                    val isTop = pr.rank <= 3
                                                    val draftBadge = when (pr.projectedGrade) {
                                                        "SS", "S+" -> Color(0xFFFFD54F)
                                                        "S", "A+" -> AccentLime
                                                        "A", "B+" -> AccentCyan
                                                        else -> TextPrimary
                                                    }
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .background(
                                                                when {
                                                                    pr.isMe -> Color(0x1FB4F51E)
                                                                    isTop -> Color(0x0DEAB308)
                                                                    else -> Color.Transparent
                                                                }
                                                            )
                                                    ) {
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(vertical = 5.5.dp, horizontal = 4.dp),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(
                                                                text = "${pr.rank}",
                                                                modifier = Modifier.weight(0.32f),
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.Black,
                                                                fontFamily = NumericFontFamily,
                                                                color = if (isTop) AccentGold else Color.White,
                                                                textAlign = TextAlign.Center
                                                            )
                                                            Box(
                                                                modifier = Modifier
                                                                    .weight(1.22f)
                                                                    .padding(end = 3.dp),
                                                                contentAlignment = Alignment.CenterStart
                                                            ) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .align(Alignment.Center)
                                                                        .alpha(0.46f)
                                                                ) {
                                                                    ClubLogoBadge(teamName = pr.team, size = 28.dp)
                                                                }
                                                                Column {
                                                                    Text(
                                                                        text = pr.name,
                                                                        fontSize = 10.sp,
                                                                        lineHeight = 11.5.sp,
                                                                        fontWeight = if (pr.isMe) FontWeight.ExtraBold else FontWeight.Bold,
                                                                        color = if (pr.isMe) AccentLime else Color.White,
                                                                        maxLines = 1,
                                                                        overflow = TextOverflow.Ellipsis
                                                                    )
                                                                    Text(
                                                                        text = "${pr.team} · ${pr.pos}",
                                                                        fontSize = 7.8.sp,
                                                                        lineHeight = 9.2.sp,
                                                                        color = Color(0xFFB4BCD0),
                                                                        maxLines = 1,
                                                                        overflow = TextOverflow.Ellipsis
                                                                    )
                                                                }
                                                            }
                                                            Row(
                                                                modifier = Modifier
                                                                    .weight(1.12f)
                                                                    .padding(horizontal = 2.dp),
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                                                            ) {
                                                                if (pr.statCol1.isNotBlank()) {
                                                                    Text(
                                                                        text = pr.statCol1,
                                                                        modifier = Modifier.weight(1f),
                                                                        fontSize = 8.sp,
                                                                        fontFamily = JetBrainsMonoFamily,
                                                                        fontWeight = FontWeight.Bold,
                                                                        color = if (pr.isPitcher) AccentLime else AccentCyan,
                                                                        textAlign = TextAlign.Center,
                                                                        maxLines = 1,
                                                                        softWrap = false
                                                                    )
                                                                    Text(
                                                                        text = pr.statCol2,
                                                                        modifier = Modifier.weight(0.9f),
                                                                        fontSize = 8.sp,
                                                                        fontFamily = JetBrainsMonoFamily,
                                                                        fontWeight = FontWeight.Bold,
                                                                        color = if (pr.isPitcher) Color.White else AccentGold,
                                                                        textAlign = TextAlign.Center,
                                                                        maxLines = 1,
                                                                        softWrap = false
                                                                    )
                                                                    Text(
                                                                        text = pr.statCol3,
                                                                        modifier = Modifier.weight(1.05f),
                                                                        fontSize = 8.sp,
                                                                        fontFamily = JetBrainsMonoFamily,
                                                                        fontWeight = FontWeight.Bold,
                                                                        color = if (pr.isPitcher) AccentCyan else AccentLime,
                                                                        textAlign = TextAlign.Center,
                                                                        maxLines = 1,
                                                                        softWrap = false
                                                                    )
                                                                } else {
                                                                    Text(
                                                                        text = pr.statSummary.ifBlank { "-" },
                                                                        modifier = Modifier.fillMaxWidth(),
                                                                        fontSize = 8.sp,
                                                                        fontFamily = JetBrainsMonoFamily,
                                                                        fontWeight = FontWeight.Bold,
                                                                        color = AccentGold,
                                                                        textAlign = TextAlign.Center,
                                                                        maxLines = 1,
                                                                        overflow = TextOverflow.Ellipsis
                                                                    )
                                                                }
                                                            }
                                                            Box(
                                                                modifier = Modifier.weight(0.46f),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Surface3D(
                                                                    cornerRadius = 6.dp,
                                                                    topColor = Color(0xFF1D314F),
                                                                    bottomColor = Color(0xFF0A111F),
                                                                    borderColor = if (pr.isMe) AccentLime.copy(alpha = 0.85f) else AccentCyan.copy(alpha = 0.78f),
                                                                    lipColor = Color(0xFF03070F),
                                                                    lipDepth = 2.dp,
                                                                    elevation = 3.dp,
                                                                    modifier = Modifier.size(width = 30.dp, height = 21.dp)
                                                                ) {
                                                                    Box(
                                                                        modifier = Modifier.fillMaxSize(),
                                                                        contentAlignment = Alignment.Center
                                                                    ) {
                                                                        Text(
                                                                            text = "${pr.ovr}",
                                                                            style = TextStyle(
                                                                                fontSize = 9.8.sp,
                                                                                lineHeight = 9.8.sp,
                                                                                fontWeight = FontWeight.Black,
                                                                                fontFamily = JetBrainsMonoFamily,
                                                                                color = if (pr.isMe) AccentLime else AccentCyan,
                                                                                textAlign = TextAlign.Center,
                                                                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                                                                            ),
                                                                            maxLines = 1,
                                                                            softWrap = false
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                            Box(
                                                                modifier = Modifier
                                                                    .weight(0.76f)
                                                                    .padding(start = 2.dp),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Surface3D(
                                                                    cornerRadius = 5.dp,
                                                                    topColor = if (isTop) Color(0xFF33260F) else Color(0xFF182234),
                                                                    bottomColor = if (isTop) Color(0xFF1A1306) else Color(0xFF0C121D),
                                                                    borderColor = draftBadge.copy(alpha = 0.7f),
                                                                    lipColor = Color(0xFF05070B),
                                                                    lipDepth = 1.dp,
                                                                    elevation = 1.dp,
                                                                    modifier = Modifier.fillMaxWidth().height(25.dp)
                                                                ) {
                                                                    Column(
                                                                        modifier = Modifier.fillMaxSize().padding(horizontal = 2.dp),
                                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                                        verticalArrangement = Arrangement.Center
                                                                    ) {
                                                                        Text(
                                                                            text = "${pr.projectedGrade}급",
                                                                            style = TextStyle(
                                                                                fontSize = 7.6.sp,
                                                                                lineHeight = 8.2.sp,
                                                                                fontFamily = NumericFontFamily,
                                                                                fontWeight = FontWeight.Black,
                                                                                color = draftBadge,
                                                                                textAlign = TextAlign.Center,
                                                                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                                                                            ),
                                                                            maxLines = 1,
                                                                            softWrap = false
                                                                        )
                                                                        Text(
                                                                            text = pr.roundLabel,
                                                                            style = TextStyle(
                                                                                fontSize = 7.sp,
                                                                                lineHeight = 7.8.sp,
                                                                                fontWeight = FontWeight.Bold,
                                                                                color = if (isTop) AccentGold else TextPrimary,
                                                                                textAlign = TextAlign.Center,
                                                                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                                                                            ),
                                                                            maxLines = 1,
                                                                            softWrap = false
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                    HorizontalDivider(color = BorderColor.copy(alpha = 0.38f))
                                                }
                                            }
                                        }
                                    }

                                    // 아마추어 시기에는 드래프트 순위와 국대 랭킹 둘 다 표시, 프로 진입 이후에는 국대 랭킹만 표시
                                    val natPositions = remember {
                                        listOf("ALL" to "전체") + listOf(
                                            "SP", "RP", "CP", "C", "1B", "2B", "3B", "SS", "LF", "CF", "RF", "DH"
                                        ).map { it to it }
                                    }
                                    val natRanking = remember(state.stats, state.seasonStats, state.player.name, state.player.team, ovr, natPosFilter) {
                                        BaseballEngine.computeNationalTeamRanking(state, ovr, positionFilter = natPosFilter)
                                    }
                                    val myEntry = natRanking.firstOrNull { it.isMe }
                                    val myPosRanking = remember(state.stats, state.seasonStats, state.player.name, state.player.team, ovr, myNatPos) {
                                        BaseballEngine.computeNationalTeamRanking(state, ovr, positionFilter = myNatPos)
                                    }
                                    val pinnedMyEntry = if (myEntry == null) myPosRanking.firstOrNull { it.isMe } else null
                                    val showPitcherStatsHeader = natPosFilter in setOf("SP", "RP", "CP") ||
                                        (natPosFilter == "ALL" && state.player.role == "pitcher")

                                    SectionBox(borderColor = AccentCyan.copy(alpha = 0.55f)) {
                                        Column(modifier = Modifier.fillMaxWidth().testTag("records_nat_rank_card")) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "🇰🇷 대한민국 국대 랭킹",
                                                    fontSize = 13.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = AccentCyan
                                                )
                                                Text(
                                                    text = "상위 20 + 나",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = NumericFontFamily,
                                                    color = TextSecondary
                                                )
                                            }
                                            Spacer(Modifier.height(6.dp))
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                natPositions.forEach { (posKey, posLabel) ->
                                                    val selected = natPosFilter == posKey
                                                    val isMyPos = posKey == myNatPos
                                                    val chipLabel = if (isMyPos) "$posLabel★" else posLabel
                                                    Surface3D(
                                                        onClick = { natPosFilter = posKey },
                                                        cornerRadius = 10.dp,
                                                        topColor = when {
                                                            selected -> Color(0xFF12364A)
                                                            isMyPos -> Color(0xFF283314)
                                                            else -> Color(0xFF1C212E)
                                                        },
                                                        bottomColor = when {
                                                            selected -> Color(0xFF091B26)
                                                            isMyPos -> Color(0xFF141B0A)
                                                            else -> Color(0xFF10131C)
                                                        },
                                                        borderColor = when {
                                                            selected -> AccentCyan
                                                            isMyPos -> AccentLime.copy(alpha = 0.7f)
                                                            else -> BorderColor
                                                        },
                                                        lipDepth = 1.dp,
                                                        elevation = if (selected) 3.dp else 1.dp,
                                                        modifier = Modifier.testTag("nat_pos_chip_$posKey")
                                                    ) {
                                                        Text(
                                                            text = chipLabel,
                                                            fontSize = 9.5.sp,
                                                            fontWeight = if (selected || isMyPos) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                            color = when {
                                                                selected -> AccentCyan
                                                                isMyPos -> AccentLime
                                                                else -> TextSecondary
                                                            },
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.5.dp),
                                                            maxLines = 1,
                                                            softWrap = false
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(Modifier.height(6.dp))
                                            val scopeLabel = if (natPosFilter == "ALL") "전체" else natPosFilter
                                            val summaryText = when {
                                                myEntry != null -> "상위 20명 + 나 · 내 순위($scopeLabel): ${myEntry.rank}위"
                                                pinnedMyEntry != null -> "상위 20명 + 나 · 내 포지션($myNatPos): ${pinnedMyEntry.rank}위 (조회: $scopeLabel)"
                                                else -> "내 포지션: $myNatPos · 현재 조회: $scopeLabel"
                                            }
                                            Text(
                                                text = summaryText,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (myEntry != null) AccentLime else if (pinnedMyEntry != null) AccentGold else TextSecondary
                                            )
                                            Spacer(Modifier.height(7.dp))
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(BgSub, RoundedCornerShape(6.dp))
                                                    .padding(horizontal = 4.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "순위",
                                                    modifier = Modifier.weight(0.32f),
                                                    fontSize = 8.5.sp,
                                                    color = TextSecondary,
                                                    fontWeight = FontWeight.Bold,
                                                    textAlign = TextAlign.Center
                                                )
                                                Text(
                                                    text = "선수 (리그·팀)",
                                                    modifier = Modifier.weight(1.24f),
                                                    fontSize = 8.5.sp,
                                                    color = TextSecondary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = if (showPitcherStatsHeader) "ERA · 승/세 · K" else "타율 · HR · OPS",
                                                    modifier = Modifier.weight(1.18f),
                                                    fontSize = 8.5.sp,
                                                    color = TextSecondary,
                                                    fontWeight = FontWeight.Bold,
                                                    textAlign = TextAlign.Center
                                                )
                                                Text(
                                                    text = "OVR",
                                                    modifier = Modifier.weight(0.48f),
                                                    fontSize = 9.sp,
                                                    color = Color(0xFFE5EAF5),
                                                    fontWeight = FontWeight.Black,
                                                    textAlign = TextAlign.Center
                                                )
                                                Text(
                                                    text = "WAR",
                                                    modifier = Modifier.weight(0.40f),
                                                    fontSize = 8.5.sp,
                                                    color = TextSecondary,
                                                    fontWeight = FontWeight.Bold,
                                                    textAlign = TextAlign.End
                                                )
                                            }
                                            Spacer(Modifier.height(2.dp))
                                            natRanking.forEachIndexed { idx, entry ->
                                                if (idx == 20 && entry.isMe && entry.rank > 20) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .background(Color(0x1AB4F51E))
                                                            .padding(horizontal = 6.dp, vertical = 3.dp),
                                                        horizontalArrangement = Arrangement.Center,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = "··· 상위 20명 외 내 캐릭터 (${entry.rank}위) ···",
                                                            fontSize = 8.5.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = AccentLime
                                                        )
                                                    }
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .background(if (entry.isMe) Color(0x1FB4F51E) else Color.Transparent)
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(vertical = 5.5.dp, horizontal = 4.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = "${entry.rank}",
                                                            modifier = Modifier.weight(0.32f),
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Black,
                                                            fontFamily = NumericFontFamily,
                                                            color = if (entry.rank <= 3) AccentGold else Color.White,
                                                            textAlign = TextAlign.Center
                                                        )
                                                        Box(
                                                            modifier = Modifier
                                                                .weight(1.24f)
                                                                .padding(end = 3.dp),
                                                            contentAlignment = Alignment.CenterStart
                                                        ) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .align(Alignment.Center)
                                                                    .alpha(0.46f)
                                                            ) {
                                                                ClubLogoBadge(teamName = entry.team, size = 28.dp)
                                                            }
                                                            Column {
                                                                Text(
                                                                    text = if (entry.isMe) "${entry.name} (나)" else entry.name,
                                                                    fontSize = 10.sp,
                                                                    lineHeight = 11.5.sp,
                                                                    fontWeight = if (entry.isMe) FontWeight.ExtraBold else FontWeight.Bold,
                                                                    color = if (entry.isMe) AccentLime else Color.White,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                                Text(
                                                                    text = "${entry.league} · ${entry.team} · ${entry.pos}",
                                                                    fontSize = 7.8.sp,
                                                                    lineHeight = 9.2.sp,
                                                                    color = Color(0xFFB4BCD0),
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                            }
                                                        }
                                                        Row(
                                                            modifier = Modifier
                                                                .weight(1.18f)
                                                                .padding(horizontal = 2.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                                        ) {
                                                            if (entry.statCol1.isNotBlank()) {
                                                                Text(
                                                                    text = entry.statCol1,
                                                                    modifier = Modifier.weight(1f),
                                                                    fontSize = 8.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    fontFamily = JetBrainsMonoFamily,
                                                                    color = if (entry.isPitcher) AccentLime else AccentCyan,
                                                                    textAlign = TextAlign.Center,
                                                                    maxLines = 1,
                                                                    softWrap = false
                                                                )
                                                                Text(
                                                                    text = entry.statCol2,
                                                                    modifier = Modifier.weight(0.9f),
                                                                    fontSize = 8.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    fontFamily = JetBrainsMonoFamily,
                                                                    color = if (entry.isPitcher) Color.White else AccentGold,
                                                                    textAlign = TextAlign.Center,
                                                                    maxLines = 1,
                                                                    softWrap = false
                                                                )
                                                                Text(
                                                                    text = entry.statCol3,
                                                                    modifier = Modifier.weight(1.05f),
                                                                    fontSize = 8.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    fontFamily = JetBrainsMonoFamily,
                                                                    color = if (entry.isPitcher) AccentCyan else AccentLime,
                                                                    textAlign = TextAlign.Center,
                                                                    maxLines = 1,
                                                                    softWrap = false
                                                                )
                                                            } else {
                                                                Text(
                                                                    text = entry.statSummary.ifBlank { "-" },
                                                                    modifier = Modifier.fillMaxWidth(),
                                                                    fontSize = 8.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    fontFamily = JetBrainsMonoFamily,
                                                                    color = AccentGold,
                                                                    textAlign = TextAlign.Center,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                            }
                                                        }
                                                        Box(
                                                            modifier = Modifier.weight(0.48f),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Surface3D(
                                                                cornerRadius = 6.dp,
                                                                topColor = Color(0xFF1D314F),
                                                                bottomColor = Color(0xFF0A111F),
                                                                borderColor = if (entry.isMe) AccentLime.copy(alpha = 0.85f) else AccentCyan.copy(alpha = 0.78f),
                                                                lipColor = Color(0xFF03070F),
                                                                lipDepth = 2.dp,
                                                                elevation = 3.dp,
                                                                modifier = Modifier.size(width = 30.dp, height = 21.dp)
                                                            ) {
                                                                Box(
                                                                    modifier = Modifier.fillMaxSize(),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    Text(
                                                                        text = "${entry.ovr}",
                                                                        style = TextStyle(
                                                                            fontSize = 9.8.sp,
                                                                            lineHeight = 9.8.sp,
                                                                            fontWeight = FontWeight.Black,
                                                                            fontFamily = JetBrainsMonoFamily,
                                                                            color = if (entry.isMe) AccentLime else AccentCyan,
                                                                            textAlign = TextAlign.Center,
                                                                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                                                                        ),
                                                                        maxLines = 1,
                                                                        softWrap = false
                                                                    )
                                                                }
                                                            }
                                                        }
                                                        Text(
                                                            text = String.format(java.util.Locale.US, "%.1f", entry.war),
                                                            modifier = Modifier.weight(0.40f),
                                                            fontSize = 9.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            fontFamily = JetBrainsMonoFamily,
                                                            color = if (entry.isMe) AccentLime else Color(0xFFE5EAF5),
                                                            textAlign = TextAlign.End
                                                        )
                                                    }
                                                }
                                                HorizontalDivider(color = BorderColor.copy(alpha = 0.4f))
                                            }
                                            if (pinnedMyEntry != null) {
                                                Spacer(Modifier.height(5.dp))
                                                Surface3D(
                                                    cornerRadius = 8.dp,
                                                    topColor = Color(0xFF1A2A12),
                                                    bottomColor = Color(0xFF0D1508),
                                                    borderColor = AccentLime.copy(alpha = 0.78f),
                                                    lipColor = Color(0xFF060B04),
                                                    lipDepth = 2.dp,
                                                    elevation = 4.dp,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("records_nat_pinned_my_row")
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(vertical = 6.dp, horizontal = 6.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = "${pinnedMyEntry.rank}위",
                                                            modifier = Modifier.weight(0.36f),
                                                            fontSize = 9.5.sp,
                                                            fontWeight = FontWeight.Black,
                                                            fontFamily = NumericFontFamily,
                                                            color = AccentLime,
                                                            textAlign = TextAlign.Center
                                                        )
                                                        Column(modifier = Modifier.weight(1.24f).padding(end = 3.dp)) {
                                                            Text(
                                                                text = "${pinnedMyEntry.name} (나 · ${pinnedMyEntry.pos})",
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.ExtraBold,
                                                                color = AccentLime,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            Text(
                                                                text = "${pinnedMyEntry.league} · ${pinnedMyEntry.team}",
                                                                fontSize = 7.8.sp,
                                                                color = Color(0xFFD9F99D),
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                        Text(
                                                            text = pinnedMyEntry.statSummary,
                                                            modifier = Modifier.weight(1.14f),
                                                            fontSize = 8.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            fontFamily = JetBrainsMonoFamily,
                                                            color = AccentCyan,
                                                            textAlign = TextAlign.Center,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Box(
                                                            modifier = Modifier.weight(0.48f),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = "${pinnedMyEntry.ovr}",
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.Black,
                                                                fontFamily = JetBrainsMonoFamily,
                                                                color = AccentLime
                                                            )
                                                        }
                                                        Text(
                                                            text = String.format(java.util.Locale.US, "%.1f", pinnedMyEntry.war),
                                                            modifier = Modifier.weight(0.40f),
                                                            fontSize = 9.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            fontFamily = JetBrainsMonoFamily,
                                                            color = AccentLime,
                                                            textAlign = TextAlign.End
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        else -> {
                            item {
                                val topTeam = rows.firstOrNull()
                                SectionBox {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${track.fullName} (${track.gamesPerSeason}G)",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                                        Text("순위", Modifier.weight(0.55f), fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                        Text("구단", Modifier.weight(1.85f), fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                        Text("전적", Modifier.weight(0.95f), fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                        Text("승률", Modifier.weight(0.75f), fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                        Text("게임차", Modifier.weight(0.65f), fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                    }
                                    HorizontalDivider(color = BorderColor)
                                    rows.forEachIndexed { idx, ts ->
                                        val isMe = ts.teamName == state.player.team
                                        val pct = ts.wins.toDouble() / max(1, ts.wins + ts.losses)
                                        val gb = if (topTeam == null || idx == 0) 0.0 else ((topTeam.wins - ts.wins) + (ts.losses - topTeam.losses)) / 2.0
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(if (isMe) Color(0x1FB4F51E) else Color.Transparent)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.CenterEnd)
                                                    .padding(end = 10.dp)
                                                    .alpha(0.42f)
                                            ) {
                                                ClubLogoBadge(teamName = ts.teamName, size = 30.dp, variant = CrestVariant.CARD_MARK)
                                            }
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 6.dp, horizontal = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("${idx + 1}", Modifier.weight(0.55f), fontSize = 11.sp, fontWeight = FontWeight.Black, fontFamily = SportsSerifFontFamily, color = if (idx < 3) AccentGold else Color.White, textAlign = TextAlign.Center)
                                                Row(
                                                    modifier = Modifier.weight(1.85f).padding(end = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    ClubLogoBadge(teamName = ts.teamName, size = 18.dp, variant = CrestVariant.CARD_MARK)
                                                    Text(
                                                        text = if (isMe) "${ts.teamName} (내 팀)" else ts.teamName,
                                                        fontSize = 10.5.sp,
                                                        fontWeight = if (isMe) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                        color = if (isMe) AccentLime else Color.White,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Text("${ts.wins}승 ${ts.losses}패", Modifier.weight(0.95f), fontSize = 10.sp, color = Color(0xFFE5EAF5))
                                                Text(fmt(pct, 3), Modifier.weight(0.75f), fontSize = 10.sp, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, color = AccentCyan)
                                                Text(if (idx == 0) "-" else fmt(gb, 1), Modifier.weight(0.65f), fontSize = 10.sp, fontFamily = JetBrainsMonoFamily, color = Color(0xFFB4BCD0))
                                            }
                                        }
                                        HorizontalDivider(color = BorderColor.copy(alpha = 0.4f))
                                    }
                                }
                            }
                        }
                    }
                }

                RecordSubTab.AWARDS -> {
                    val unlocked = state.trophies.filter { it.unlocked }
                    val legend = GameCatalog.LEGENDS_20_DB[state.legends20Index.coerceIn(0, GameCatalog.LEGENDS_20_DB.lastIndex)]
                    item {
                        SectionBox(borderColor = AccentGold) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("🏛️ 명예의 전당 · 극악 +1pt 누적", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = AccentGold)
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = "HOF 포인트: ${state.hofScore}점 (업적/우승/경기당 +1 극악 누적) · 금메달 🥇 ${state.goldMedals}개 · 우승 ${state.titles.size}회",
                                        fontSize = 10.5.sp,
                                        color = TextSecondary
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                SecondaryDarkButton(
                                    text = "기록실 열기",
                                    modifier = Modifier.testTag("records_open_hof_button"),
                                    onClick = onOpenHallOfFame
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Surface3D(
                                cornerRadius = 10.dp,
                                topColor = Color(0xFF281A45),
                                bottomColor = Color(0xFF130B24),
                                borderColor = AccentPurple.copy(alpha = 0.72f),
                                lipColor = Color(0xFF070410),
                                lipDepth = 2.dp,
                                elevation = 4.dp,
                                glowColor = AccentPurple,
                                metallicStitch = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .testTag("awards_auto_fanvote_card"),
                                onClick = onOpenFanVotePopup
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "⭐ 올스타 팬투표",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFFE9D5FF)
                                        )
                                        Text(
                                            text = "득표 ${GameCatalog.formatNumber(state.allStarFanVotes.toLong())}표 · 순위 ${state.allStarVoteRank}위 · ${if (state.allStarSelected) "올스타 선발권!" else "터치하여 팬투표 순위 확인"}",
                                            fontSize = 10.sp,
                                            fontFamily = NumericFontFamily,
                                            color = if (state.allStarSelected) AccentLime else TextSecondary
                                        )
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "순위 ›",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFFE9D5FF)
                                    )
                                }
                            }
                            if (state.titles.isNotEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                HorizontalDivider(color = BorderColor)
                                Spacer(Modifier.height(6.dp))
                                state.titles.forEach { title ->
                                    Text("🎖️ $title", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(vertical = 2.dp))
                                }
                            }
                        }
                    }
                    item {
                        SectionBox {
                            Text("개인 수상 및 트로피 내역 (${unlocked.size}개)", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Spacer(Modifier.height(10.dp))
                            if (unlocked.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "아직 리그 수상 정보가 없습니다.",
                                        fontSize = 12.sp,
                                        color = TextSecondary
                                    )
                                }
                            } else {
                                unlocked.forEach { t ->
                                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                        Text("🏆 ${t.name}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AccentGold)
                                        Text(t.desc, fontSize = 11.sp, color = TextSecondary)
                                    }
                                    HorizontalDivider(color = BorderColor)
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
private fun RowScope.SortableHeaderCell(
    label: String,
    key: String,
    activeKey: String,
    ascending: Boolean,
    weight: Float,
    testTag: String,
    onClick: () -> Unit
) {
    val active = activeKey == key
    val arrow = if (active) (if (ascending) "▲" else "▼") else ""
    Box(
        modifier = Modifier
            .weight(weight)
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.CenterEnd
    ) {
        Text(
            text = "$label$arrow",
            fontSize = 8.5.sp,
            color = if (active) AccentLime else TextSecondary,
            fontWeight = if (active) FontWeight.Black else FontWeight.Bold,
            textAlign = TextAlign.End,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun SaberGrid3(cells: List<Triple<String, String, Boolean>>) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        cells.chunked(3).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                row.forEach { (lbl, value, accent) ->
                    Surface3D(
                        modifier = Modifier.weight(1f),
                        cornerRadius = 10.dp,
                        topColor = Color(0xFF1A202D),
                        bottomColor = Color(0xFF0E1118),
                        borderColor = if (accent) AccentLime.copy(alpha = 0.35f) else BorderColor,
                        lipColor = Color(0xFF05070B),
                        lipDepth = 2.dp,
                        elevation = 3.dp
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(lbl, fontSize = 10.sp, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(1.dp))
                            Text(
                                text = value,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (accent) AccentLime else Color.White,
                                fontFamily = JetBrainsMonoFamily
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun fmt(v: Double, decimals: Int): String =
    String.format(Locale.US, "%.${decimals}f", v)
