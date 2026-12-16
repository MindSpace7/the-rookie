package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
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
    onToast: (String) -> Unit = {}
) {
    val clipboardManager = LocalClipboardManager.current
    val listState = rememberLazyListState()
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
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                Spacer(Modifier.height(10.dp))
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
                                Spacer(Modifier.height(10.dp))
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
                                Spacer(Modifier.height(10.dp))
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
                                Spacer(Modifier.height(10.dp))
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
                            Spacer(Modifier.height(8.dp))
                            if (state.careerArchive.isEmpty()) {
                                Text(
                                    text = "아직 마감된 시즌 기록이 없습니다. 시즌을 완주하면 연도별 성적이 영구 보관됩니다.",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                                                    .padding(horizontal = 10.dp, vertical = 8.dp)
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

                    // v28 커리어 타임라인 추이 (연도별 WAR & 성장)
                    item {
                        val currentOvr = remember(state.stats, state.equippedItems, state.skills, state.player.role) {
                            BaseballEngine.calculateOVR(state)
                        }
                        val currentWar = remember(state.seasonStats, currentOvr, state.player.role) {
                            BaseballEngine.calculatePlayerWAR(state, currentOvr)
                        }
                        val points = remember(state.careerArchive, state.date.year, currentWar, state.fans) {
                            val past = state.careerArchive.takeLast(5).map { rec ->
                                val eraBonus = rec.era.toDoubleOrNull()?.let { max(0.0, (4.5 - it) * 0.45) } ?: 0.0
                                val estWar = max(0.2, (rec.hits * 0.025) + (rec.hr * 0.14) + (rec.rbi * 0.02) + eraBonus)
                                Triple("${rec.year}", estWar, "${rec.games}G")
                            }
                            past + Triple("${state.date.year}(현)", currentWar.coerceAtLeast(0.1), "WAR ${fmt(currentWar, 1)}")
                        }
                        val maxWar = points.maxOfOrNull { it.second }?.coerceAtLeast(1.0) ?: 1.0
                        SectionBox(borderColor = AccentLime.copy(alpha = 0.4f)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("records_career_timeline_card"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("📈 커리어 타임라인 추이", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = AccentLime)
                                Text("연도별 WAR 추세", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(92.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                points.forEachIndexed { idx, (label, warVal, note) ->
                                    val ratio = (warVal / maxWar).toFloat().coerceIn(0.12f, 1f)
                                    val isLatest = idx == points.lastIndex
                                    Column(
                                        modifier = Modifier.weight(1f).fillMaxHeight(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Bottom
                                    ) {
                                        Text(
                                            text = fmt(warVal, 1),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = NumericFontFamily,
                                            color = if (isLatest) AccentLime else AccentCyan,
                                            maxLines = 1
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(0.58f)
                                                .weight(1f),
                                            contentAlignment = Alignment.BottomCenter
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .fillMaxHeight(ratio)
                                                    .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                                                    .background(
                                                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                                                            if (isLatest) {
                                                                listOf(Color(0xFFE4FF8A), AccentLime, Color(0xFF537808))
                                                            } else {
                                                                listOf(Color(0xFF7DD3FC), AccentCyan, Color(0xFF0369A1))
                                                            }
                                                        )
                                                    )
                                            )
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = label,
                                            fontSize = 9.sp,
                                            fontWeight = if (isLatest) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            fontFamily = NumericFontFamily,
                                            color = if (isLatest) Color.White else TextSecondary,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = note,
                                            fontSize = 8.sp,
                                            color = TextMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // v26 시즌 요약 리포트 & 커리어 하이라이트 복사
                    item {
                        val highlightSummary = remember(state.seasonStats, state.fans, state.stats) {
                            BaseballEngine.buildSeasonHighlightText(state)
                        }
                        SectionBox(borderColor = AccentCyan.copy(alpha = 0.45f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("📋 시즌 요약 & 하이라이트 리포트", fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                SecondaryDarkButton(
                                    text = "요약 복사",
                                    modifier = Modifier.testTag("records_highlight_copy_button"),
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(highlightSummary))
                                        onToast("커리어 하이라이트 요약이 클립보드에 복사되었습니다!")
                                    }
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = highlightSummary,
                                fontSize = 10.5.sp,
                                color = Color(0xFFCBD5E1),
                                lineHeight = 15.sp
                            )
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
                    val natRanking = BaseballEngine.computeNationalTeamRanking(state, ovr)
                    val myNatRank = natRanking.firstOrNull { it.isMe }?.rank ?: natRanking.size
                    val myWar = BaseballEngine.calculatePlayerWAR(state, ovr)
                    val myOps = BaseballEngine.calculatePlayerOPS(state)
                    item {
                        SectionBox(borderColor = AccentCyan.copy(alpha = 0.55f)) {
                            Column(modifier = Modifier.fillMaxWidth().testTag("records_nat_rank_card")) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "🇰🇷 대한민국 국대 선발 랭킹",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = AccentCyan
                                    )
                                    SecondaryDarkButton(
                                        text = "전체 랭킹 & 로드맵",
                                        onClick = onOpenLeagueModal
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = if (myNatRank <= 3) {
                                        "전체 ${myNatRank}위 · 🇰🇷 국가대표 엔트리 발탁! (OVR $ovr · WAR ${fmt(myWar, 1)} · OPS ${fmt(myOps, 3)})"
                                    } else {
                                        "전체 ${myNatRank}위 / ${natRanking.size}명 · 선발 컷 3위 (OVR $ovr · WAR ${fmt(myWar, 1)})"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (myNatRank <= 3) AccentLime else Color(0xFFE2E8F0)
                                )
                                Spacer(Modifier.height(6.dp))
                                natRanking.take(3).forEach { top ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${top.rank}위 [${top.league}] ${top.name} (${top.team})",
                                            fontSize = 10.5.sp,
                                            fontWeight = if (top.isMe) FontWeight.ExtraBold else FontWeight.Medium,
                                            color = if (top.isMe) AccentLime else Color(0xFFCBD5E1)
                                        )
                                        Text(
                                            text = "OVR ${top.ovr} · WAR ${fmt(top.war, 1)}",
                                            fontSize = 10.5.sp,
                                            fontFamily = JetBrainsMonoFamily,
                                            color = AccentCyan
                                        )
                                    }
                                }
                            }
                        }
                    }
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
                                "draft" to "드래프트 순위"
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
                                val leaders = remember(state.seasonStats, state.player.team, state.player.name, state.player.role) {
                                    BaseballEngine.buildLeagueBattingLeaders(state)
                                }
                                SectionBox(borderColor = AccentGold.copy(alpha = 0.45f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("⚾ ${track.shortName} 타자 순위", fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = AccentGold)
                                        Text("타율·타점·득점·홈런·안타·도루·OPS", fontSize = 9.sp, color = TextSecondary)
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("#", Modifier.weight(0.36f), fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                        Text("선수", Modifier.weight(1.35f), fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                        Text("타율", Modifier.weight(0.65f), fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                                        Text("타점", Modifier.weight(0.45f), fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                                        Text("득점", Modifier.weight(0.45f), fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                                        Text("홈런", Modifier.weight(0.45f), fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                                        Text("안타", Modifier.weight(0.48f), fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                                        Text("도루", Modifier.weight(0.42f), fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                                        Text("OPS", Modifier.weight(0.65f), fontSize = 9.sp, color = TextSecondary, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                                    }
                                    HorizontalDivider(color = BorderColor)
                                    leaders.forEach { b ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(if (b.isMe) Color(0x1AB4F51E) else Color.Transparent)
                                                .padding(vertical = 7.dp, horizontal = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("${b.rank}", Modifier.weight(0.36f), fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, fontFamily = NumericFontFamily, color = if (b.rank <= 3) AccentGold else Color.White)
                                            Column(Modifier.weight(1.35f).padding(end = 3.dp)) {
                                                Text(b.name, fontSize = 10.5.sp, fontWeight = if (b.isMe) FontWeight.ExtraBold else FontWeight.Bold, color = if (b.isMe) AccentLime else Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text("${b.team.split(" ").first()} · ${b.pos}", fontSize = 8.sp, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                            Text(b.avg, Modifier.weight(0.65f), fontSize = 10.sp, fontFamily = NumericFontFamily, fontWeight = FontWeight.Bold, color = AccentCyan, textAlign = TextAlign.End)
                                            Text("${b.rbi}", Modifier.weight(0.45f), fontSize = 10.sp, fontFamily = NumericFontFamily, color = TextPrimary, textAlign = TextAlign.End)
                                            Text("${b.runs}", Modifier.weight(0.45f), fontSize = 10.sp, fontFamily = NumericFontFamily, color = TextPrimary, textAlign = TextAlign.End)
                                            Text("${b.hr}", Modifier.weight(0.45f), fontSize = 10.sp, fontFamily = NumericFontFamily, color = TextPrimary, textAlign = TextAlign.End)
                                            Text("${b.hits}", Modifier.weight(0.48f), fontSize = 10.sp, fontFamily = NumericFontFamily, color = TextPrimary, textAlign = TextAlign.End)
                                            Text("${b.sb}", Modifier.weight(0.42f), fontSize = 10.sp, fontFamily = NumericFontFamily, color = TextPrimary, textAlign = TextAlign.End)
                                            Text(b.ops, Modifier.weight(0.65f), fontSize = 10.sp, fontFamily = NumericFontFamily, color = AccentGold, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                                        }
                                        HorizontalDivider(color = BorderColor.copy(alpha = 0.4f))
                                    }
                                }
                            }
                        }
                        "pitcher" -> {
                            item {
                                val leaders = remember(state.seasonStats, state.player.team, state.player.name, state.player.role) {
                                    BaseballEngine.buildLeaguePitchingLeaders(state)
                                }
                                SectionBox(borderColor = AccentCyan.copy(alpha = 0.45f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("🔥 ${track.shortName} 투수 순위", fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = AccentCyan)
                                        Text("승패·ERA·세이브·홀드·이닝·삼진·실점·사구", fontSize = 8.5.sp, color = TextSecondary)
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("#", Modifier.weight(0.32f), fontSize = 8.5.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                        Text("선수", Modifier.weight(1.15f), fontSize = 8.5.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                        Text("승패", Modifier.weight(0.55f), fontSize = 8.5.sp, color = TextSecondary, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                                        Text("ERA", Modifier.weight(0.58f), fontSize = 8.5.sp, color = TextSecondary, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                                        Text("세", Modifier.weight(0.35f), fontSize = 8.5.sp, color = TextSecondary, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                                        Text("홀", Modifier.weight(0.35f), fontSize = 8.5.sp, color = TextSecondary, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                                        Text("이닝", Modifier.weight(0.56f), fontSize = 8.5.sp, color = TextSecondary, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                                        Text("삼진", Modifier.weight(0.45f), fontSize = 8.5.sp, color = TextSecondary, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                                        Text("실점", Modifier.weight(0.40f), fontSize = 8.5.sp, color = TextSecondary, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                                        Text("사구", Modifier.weight(0.40f), fontSize = 8.5.sp, color = TextSecondary, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                                    }
                                    HorizontalDivider(color = BorderColor)
                                    leaders.forEach { pt ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(if (pt.isMe) Color(0x1AB4F51E) else Color.Transparent)
                                                .padding(vertical = 7.dp, horizontal = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("${pt.rank}", Modifier.weight(0.32f), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, fontFamily = NumericFontFamily, color = if (pt.rank <= 3) AccentGold else Color.White)
                                            Column(Modifier.weight(1.15f).padding(end = 2.dp)) {
                                                Text(pt.name, fontSize = 10.sp, fontWeight = if (pt.isMe) FontWeight.ExtraBold else FontWeight.Bold, color = if (pt.isMe) AccentLime else Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text("${pt.team.split(" ").first()} · ${pt.role}", fontSize = 7.8.sp, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                            Text("${pt.wins}-${pt.losses}", Modifier.weight(0.55f), fontSize = 9.5.sp, fontFamily = NumericFontFamily, color = TextPrimary, textAlign = TextAlign.End)
                                            Text(pt.era, Modifier.weight(0.58f), fontSize = 9.5.sp, fontFamily = NumericFontFamily, fontWeight = FontWeight.Bold, color = AccentLime, textAlign = TextAlign.End)
                                            Text("${pt.saves}", Modifier.weight(0.35f), fontSize = 9.5.sp, fontFamily = NumericFontFamily, color = TextPrimary, textAlign = TextAlign.End)
                                            Text("${pt.holds}", Modifier.weight(0.35f), fontSize = 9.5.sp, fontFamily = NumericFontFamily, color = TextPrimary, textAlign = TextAlign.End)
                                            Text(pt.ip, Modifier.weight(0.56f), fontSize = 9.5.sp, fontFamily = NumericFontFamily, color = TextPrimary, textAlign = TextAlign.End)
                                            Text("${pt.so}", Modifier.weight(0.45f), fontSize = 9.5.sp, fontFamily = NumericFontFamily, color = AccentCyan, textAlign = TextAlign.End)
                                            Text("${pt.runsAllowed}", Modifier.weight(0.40f), fontSize = 9.5.sp, fontFamily = NumericFontFamily, color = TextPrimary, textAlign = TextAlign.End)
                                            Text("${pt.saGu}", Modifier.weight(0.40f), fontSize = 9.5.sp, fontFamily = NumericFontFamily, color = TextSecondary, textAlign = TextAlign.End)
                                        }
                                        HorizontalDivider(color = BorderColor.copy(alpha = 0.4f))
                                    }
                                }
                            }
                        }
                        "draft" -> {
                            item {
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
                                                .padding(horizontal = 6.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "순위",
                                                modifier = Modifier.weight(0.36f),
                                                fontSize = 9.5.sp,
                                                color = TextSecondary,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center
                                            )
                                            Text(
                                                text = "유망주 (등급·능력치)",
                                                modifier = Modifier.weight(1.94f),
                                                fontSize = 9.5.sp,
                                                color = TextSecondary,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "예상등급",
                                                modifier = Modifier.weight(0.95f),
                                                fontSize = 9.5.sp,
                                                color = TextSecondary,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = "예상 지명",
                                                modifier = Modifier.weight(0.95f),
                                                fontSize = 9.5.sp,
                                                color = TextSecondary,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1
                                            )
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        prospects.forEach { pr ->
                                            val isTop = pr.rank <= 3
                                            val ovrBadge = getSubdividedStatGrade(pr.ovr)
                                            val draftBadge = when (pr.projectedGrade) {
                                                "SS", "S+" -> Color(0xFFFFD54F)
                                                "S", "A+" -> AccentLime
                                                "A", "B+" -> AccentCyan
                                                else -> TextPrimary
                                            }
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(
                                                        when {
                                                            pr.isMe -> Color(0x1FB4F51E)
                                                            isTop -> Color(0x0DEAB308)
                                                            else -> Color.Transparent
                                                        }
                                                    )
                                                    .padding(vertical = 8.dp, horizontal = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${pr.rank}",
                                                    modifier = Modifier.weight(0.36f),
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Black,
                                                    fontFamily = NumericFontFamily,
                                                    color = if (isTop) AccentGold else Color.White,
                                                    textAlign = TextAlign.Center
                                                )
                                                Column(Modifier.weight(1.94f).padding(end = 4.dp)) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                    ) {
                                                        Text(
                                                            text = pr.name,
                                                            fontSize = 11.sp,
                                                            fontWeight = if (pr.isMe) FontWeight.ExtraBold else FontWeight.Bold,
                                                            color = if (pr.isMe) AccentLime else Color.White,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.weight(1f, fill = false)
                                                        )
                                                        Surface3D(
                                                            cornerRadius = 5.dp,
                                                            topColor = ovrBadge.bgColor,
                                                            bottomColor = Color(0xFF0C1019),
                                                            borderColor = ovrBadge.color.copy(alpha = 0.82f),
                                                            lipDepth = 1.5.dp,
                                                            elevation = 2.dp,
                                                            modifier = Modifier.size(width = 30.dp, height = 20.dp)
                                                        ) {
                                                            Box(
                                                                modifier = Modifier.fillMaxSize(),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Text(
                                                                    text = ovrBadge.grade,
                                                                    fontSize = 10.sp,
                                                                    fontWeight = FontWeight.Black,
                                                                    fontFamily = JetBrainsMonoFamily,
                                                                    color = ovrBadge.color,
                                                                    textAlign = TextAlign.Center,
                                                                    maxLines = 1,
                                                                    softWrap = false
                                                                )
                                                            }
                                                        }
                                                        Text(
                                                            text = "${pr.ovr}",
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            fontFamily = JetBrainsMonoFamily,
                                                            color = ovrBadge.color,
                                                            maxLines = 1,
                                                            softWrap = false
                                                        )
                                                    }
                                                    Text(
                                                        text = "${pr.team} · ${pr.pos}",
                                                        fontSize = 9.5.sp,
                                                        color = TextSecondary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .weight(0.95f)
                                                        .padding(horizontal = 2.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Surface3D(
                                                        cornerRadius = 6.dp,
                                                        topColor = Color(0xFF192B40),
                                                        bottomColor = Color(0xFF0D1826),
                                                        borderColor = draftBadge.copy(alpha = 0.65f),
                                                        lipColor = Color(0xFF050A12),
                                                        lipDepth = 1.5.dp,
                                                        elevation = 2.dp,
                                                        modifier = Modifier.fillMaxWidth().height(24.dp)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = "${pr.projectedGrade}급",
                                                                fontSize = 9.5.sp,
                                                                fontFamily = NumericFontFamily,
                                                                fontWeight = FontWeight.Black,
                                                                color = draftBadge,
                                                                textAlign = TextAlign.Center,
                                                                maxLines = 1,
                                                                softWrap = false
                                                            )
                                                        }
                                                    }
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .weight(0.95f)
                                                        .padding(horizontal = 2.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Surface3D(
                                                        cornerRadius = 6.dp,
                                                        topColor = if (isTop) Color(0xFF33260F) else Color(0xFF1A202E),
                                                        bottomColor = if (isTop) Color(0xFF1A1306) else Color(0xFF0E121B),
                                                        borderColor = if (isTop) AccentGold.copy(alpha = 0.7f) else BorderColor,
                                                        lipColor = if (isTop) Color(0xFF0E0902) else Color(0xFF05070B),
                                                        lipDepth = 1.5.dp,
                                                        elevation = 2.dp,
                                                        modifier = Modifier.fillMaxWidth().height(24.dp)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = pr.roundLabel,
                                                                fontSize = 9.5.sp,
                                                                fontWeight = FontWeight.ExtraBold,
                                                                color = if (isTop) AccentGold else TextPrimary,
                                                                textAlign = TextAlign.Center,
                                                                maxLines = 1,
                                                                softWrap = false,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            HorizontalDivider(color = BorderColor.copy(alpha = 0.4f))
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
                                        Spacer(Modifier.width(8.dp))
                                        SecondaryDarkButton(
                                            text = "🌍 세계 리그 체계",
                                            modifier = Modifier.testTag("open_league_modal_button"),
                                            onClick = onOpenLeagueModal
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
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(if (isMe) Color(0x1AB4F51E) else Color.Transparent)
                                                .padding(vertical = 8.dp, horizontal = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("${idx + 1}", Modifier.weight(0.55f), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, fontFamily = SportsSerifFontFamily, color = if (idx < 3) AccentGold else Color.White)
                                            Row(
                                                modifier = Modifier.weight(1.85f).padding(end = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                ClubLogoBadge(teamName = ts.teamName, size = 18.dp)
                                                Text(
                                                    text = if (isMe) "${ts.teamName} (내 팀)" else ts.teamName,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isMe) FontWeight.ExtraBold else FontWeight.Medium,
                                                    color = if (isMe) AccentLime else Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Text("${ts.wins}승 ${ts.losses}패", Modifier.weight(0.95f), fontSize = 10.5.sp, color = TextPrimary)
                                            Text(fmt(pct, 3), Modifier.weight(0.75f), fontSize = 10.5.sp, fontFamily = JetBrainsMonoFamily, color = TextPrimary)
                                            Text(if (idx == 0) "-" else fmt(gb, 1), Modifier.weight(0.65f), fontSize = 10.5.sp, fontFamily = JetBrainsMonoFamily, color = TextSecondary)
                                        }
                                        HorizontalDivider(color = BorderColor.copy(alpha = 0.45f))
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
                                modifier = Modifier.fillMaxWidth().testTag("awards_auto_fanvote_card")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "⭐ 올스타 팬투표 (경기 성적 자동 집계)",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFFE9D5FF)
                                        )
                                        Text(
                                            text = "득표 ${GameCatalog.formatNumber(state.allStarFanVotes.toLong())}표 · 순위 ${state.allStarVoteRank}위 · ${if (state.allStarSelected) "올스타 선발권!" else "누적 성적으로 자동 상승"}",
                                            fontSize = 10.sp,
                                            fontFamily = NumericFontFamily,
                                            color = if (state.allStarSelected) AccentLime else TextSecondary
                                        )
                                    }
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
                    // 레전드 20인 비교 & 자동 영구결번 · 자동 투수 시상 (수동 정산/지정 버튼 삭제됨)
                    item {
                        SectionBox(borderColor = AccentCyan.copy(alpha = 0.45f)) {
                            Column(modifier = Modifier.fillMaxWidth().testTag("records_legend_auto_awards_card")) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("👑 레전드 20인 비교 & 자동 시상·영구결번", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = AccentCyan, modifier = Modifier.weight(1f))
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        SecondaryDarkButton(
                                            text = "◀",
                                            modifier = Modifier.testTag("legend20_prev_button"),
                                            onClick = { onCycleLegend20(-1) }
                                        )
                                        SecondaryDarkButton(
                                            text = "▶",
                                            modifier = Modifier.testTag("legend20_next_button"),
                                            onClick = { onCycleLegend20(1) }
                                        )
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Surface3D(
                                    cornerRadius = 10.dp,
                                    topColor = Color(0xFF162436),
                                    bottomColor = Color(0xFF0A121D),
                                    borderColor = AccentSky.copy(alpha = 0.55f),
                                    lipColor = Color(0xFF04070E),
                                    lipDepth = 2.dp,
                                    elevation = 4.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(9.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            text = "[${state.legends20Index + 1}/20] ${legend.league} 레전드 · ${legend.name}",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = AccentGold
                                        )
                                        Text(
                                            text = "${legend.stats} · ${legend.note}",
                                            fontSize = 10.sp,
                                            fontFamily = NumericFontFamily,
                                            color = TextSecondary
                                        )
                                        Text(
                                            text = "내 통산 기록: ${state.careerStats.hits}H · ${state.careerStats.hr}HR · ${state.careerStats.wins}W · ${state.careerStats.soPit}K",
                                            fontSize = 10.sp,
                                            fontFamily = NumericFontFamily,
                                            color = AccentLime
                                        )
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = if (!state.retiredNumberLabel.isNullOrBlank()) {
                                        "🏅 자동 영구결번 지정됨: ${state.retiredNumberLabel}"
                                    } else {
                                        "🏅 영구결번 자동 심사: 성적(1,200H 또는 100W) & 팬투표(40,000표) 달성 시 자동 지정"
                                    },
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (!state.retiredNumberLabel.isNullOrBlank()) AccentGold else TextSecondary
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = if (state.pitchingAwards.isNotEmpty()) {
                                        "🔥 투수 시상(성적·팬투표 자동 반영): ${state.pitchingAwards.joinToString(" · ")}"
                                    } else {
                                        "🔥 투수 시상: 시즌 성적(다승·ERA·탈삼진) 및 팬투표 결과에 따라 자동 반영됩니다"
                                    },
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (state.pitchingAwards.isNotEmpty()) AccentLime else TextSecondary
                                )
                                Spacer(Modifier.height(8.dp))
                                SecondaryDarkButton(
                                    text = "🎙️ HOF 헌액 연설 & 명장면 리포트 생성",
                                    modifier = Modifier.fillMaxWidth().testTag("awards_generate_hof_speech_button"),
                                    onClick = onGenerateHofSpeech
                                )
                                if (state.hofSpeechText.isNotBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = state.hofSpeechText,
                                        fontSize = 10.5.sp,
                                        color = Color(0xFFE2E8F0),
                                        lineHeight = 15.sp
                                    )
                                }
                                if (state.careerMoments.isNotEmpty()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "📌 커리어 명장면 (${state.careerMoments.size}건)",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = AccentGold
                                    )
                                    state.careerMoments.take(3).forEach { moment ->
                                        Text(
                                            text = "• $moment",
                                            fontSize = 9.5.sp,
                                            color = TextSecondary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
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
                                        text = "리그 우승, 신인왕, MVP, 골든글러브를 달성하면 이곳에 수상 기록이 새겨집니다.",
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
private fun SaberGrid3(cells: List<Triple<String, String, Boolean>>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        cells.chunked(3).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { (lbl, value, accent) ->
                    Surface3D(
                        modifier = Modifier.weight(1f),
                        cornerRadius = 10.dp,
                        topColor = Color(0xFF1A202D),
                        bottomColor = Color(0xFF0E1118),
                        borderColor = if (accent) AccentLime.copy(alpha = 0.35f) else BorderColor,
                        lipColor = Color(0xFF05070B),
                        lipDepth = 2.5.dp,
                        elevation = 3.dp
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(lbl, fontSize = 10.sp, color = TextSecondary)
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = value,
                                fontSize = 15.sp,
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
