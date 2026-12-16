package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.testTag
import com.example.ui.components.SecondaryDarkButton
import com.example.data.GameCatalog
import com.example.data.GameState
import com.example.engine.BaseballEngine
import com.example.ui.components.FilterChipPill
import com.example.ui.components.SectionBox
import com.example.ui.components.SubTabsBar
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
    onOpenHallOfFame: () -> Unit
) {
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
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color(0xFF0A0F1C))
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
                                Text("순위", Modifier.weight(0.6f), fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                Text("구단", Modifier.weight(2f), fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                Text("전적", Modifier.weight(1f), fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                                Text("승률", Modifier.weight(0.8f), fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                            }
                            HorizontalDivider(color = BorderColor)
                            rows.forEachIndexed { idx, ts ->
                                val isMe = ts.teamName == state.player.team
                                val pct = ts.wins.toDouble() / max(1, ts.wins + ts.losses)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(if (isMe) Color(0x1AB4F51E) else Color.Transparent)
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${idx + 1}", Modifier.weight(0.6f), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                    Text(
                                        text = if (isMe) "${ts.teamName} (내 팀)" else ts.teamName,
                                        modifier = Modifier.weight(2f),
                                        fontSize = 12.sp,
                                        fontWeight = if (isMe) FontWeight.ExtraBold else FontWeight.Medium,
                                        color = if (isMe) AccentLime else Color.White
                                    )
                                    Text("${ts.wins}승 ${ts.losses}패", Modifier.weight(1f), fontSize = 11.sp, color = TextPrimary)
                                    Text(fmt(pct, 3), Modifier.weight(0.8f), fontSize = 11.sp, fontFamily = JetBrainsMonoFamily, color = TextPrimary)
                                }
                                HorizontalDivider(color = BorderColor.copy(alpha = 0.45f))
                            }
                        }
                    }
                }

                RecordSubTab.AWARDS -> {
                    val unlocked = state.trophies.filter { it.unlocked }
                    item {
                        SectionBox(borderColor = AccentGold) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("🏛️ 명예의 전당 & 레전드 누적", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = AccentGold)
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = "HOF 포인트: ${state.hofScore}점 · 국제 금메달: 🥇 ${state.goldMedals}개 · 우승 타이틀: ${state.titles.size}회",
                                        fontSize = 11.sp,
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
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(BgSub, shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                            .padding(10.dp),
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

private fun fmt(v: Double, decimals: Int): String =
    String.format(Locale.US, "%.${decimals}f", v)
