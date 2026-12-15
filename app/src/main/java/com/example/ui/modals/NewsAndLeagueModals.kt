package com.example.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.GameCatalog
import com.example.data.NewsArticle
import com.example.ui.components.ClubLogoBadge
import com.example.ui.components.SecondaryDarkButton
import com.example.ui.components.SectionBox
import com.example.ui.theme.*

@Composable
fun NewsArchiveModal(
    newsArchive: List<NewsArticle>,
    initialIndex: Int = 0,
    onDismiss: () -> Unit
) {
    val articles = newsArchive.ifEmpty { GameCatalog.DEFAULT_NEWS_ARCHIVE }
    var selectedIdx by remember(articles) { mutableIntStateOf(initialIndex.coerceIn(0, articles.lastIndex)) }
    val selected = articles.getOrElse(selectedIdx) { articles.first() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xEB050608)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("SPORTS DISPATCH", fontSize = 11.sp, color = AccentLime, fontWeight = FontWeight.ExtraBold)
                        Text("구단 & 리그 뉴스룸", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }
                    SecondaryDarkButton(
                        text = "닫기",
                        modifier = Modifier.testTag("news_modal_close"),
                        onClick = onDismiss
                    )
                }
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = BorderColor)
                Spacer(Modifier.height(10.dp))

                // Featured / Selected Article Detail
                SectionBox(borderColor = AccentLime) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(color = Color(0x22B4F51E), shape = RoundedCornerShape(6.dp)) {
                            Text(
                                text = selected.category,
                                color = AccentLime,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(selected.dateStr.ifBlank { "최신" }, fontSize = 11.sp, color = TextSecondary)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(selected.title, fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color.White, lineHeight = 22.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(selected.body, fontSize = 13.sp, color = Color(0xFFE5E7EB), lineHeight = 19.sp)
                }

                Spacer(Modifier.height(12.dp))
                Text("기사 아카이브 (${articles.size}건)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                Spacer(Modifier.height(6.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(articles) { idx, article ->
                        val isCurrent = idx == selectedIdx
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedIdx = idx },
                            color = if (isCurrent) Color(0xFF1A2212) else BgCard,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (isCurrent) AccentLime else BorderColor)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(article.category, fontSize = 10.sp, color = AccentGold, fontWeight = FontWeight.ExtraBold)
                                    Text(article.dateStr, fontSize = 10.sp, color = TextSecondary)
                                }
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = article.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LeagueSystemModal(
    currentLeagueIdx: Int,
    currentTeam: String,
    currentYear: Int = 2026,
    onDismiss: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf("ALL") }
    val allEntries = remember(currentLeagueIdx) {
        buildList {
            // High School 12-team consolidated showcase
            add(
                Triple(
                    "HS",
                    GameCatalog.LEAGUES[0].copy(name = "고교야구 리그 (12팀)", teams = GameCatalog.HIGH_SCHOOL_ALL_TEAMS),
                    currentLeagueIdx in 0..2
                )
            )
            // University 10-team showcase
            add(Triple("UNIV", GameCatalog.UNIV_LEAGUE_INFO.copy(name = "대학야구 U-리그 (10팀)"), false))
            // Pro leagues: KBO, NPB, MLB_AAA, MLB
            add(Triple("KBO", GameCatalog.LEAGUES[4].copy(name = "KBO 리그 (10팀)"), currentLeagueIdx in 3..4))
            add(Triple("NPB", GameCatalog.LEAGUES[5].copy(name = "일본 NPB (12팀)"), currentLeagueIdx == 5))
            add(Triple("MLB", GameCatalog.LEAGUES[7].copy(name = "메이저리그 MLB (30팀)"), currentLeagueIdx == 7))
        }
    }
    val visibleEntries = if (selectedFilter == "ALL") allEntries else allEntries.filter { it.first == selectedFilter }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xF5070A10)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("GLOBAL BASEBALL & NATIONAL TEAM", fontSize = 11.sp, color = AccentCyan, fontWeight = FontWeight.ExtraBold)
                        Text("5대 리그 전체 구단 (74팀) & 국제대회", fontSize = 17.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }
                    SecondaryDarkButton(
                        text = "닫기",
                        modifier = Modifier.testTag("league_modal_close"),
                        onClick = onDismiss
                    )
                }
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val filters = listOf(
                        "ALL" to "전체",
                        "HS" to "고교(12)",
                        "UNIV" to "대학(10)",
                        "KBO" to "KBO(10)",
                        "NPB" to "NPB(12)",
                        "MLB" to "MLB(30)"
                    )
                    filters.forEach { (key, label) ->
                        val active = selectedFilter == key
                        Surface(
                            color = if (active) AccentLimeDim else BgCard,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, if (active) AccentLime else BorderColor),
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { selectedFilter = key }
                                .testTag("league_filter_$key")
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) AccentLime else TextSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = BorderColor)
                Spacer(Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (selectedFilter == "ALL") {
                        item {
                            SectionBox(borderColor = AccentGold) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("🇰🇷 한국 기준 청소년 · 국제대회 일정", fontSize = 13.sp, fontWeight = FontWeight.Black, color = AccentGold)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        ClubLogoBadge("대한민국 대표팀", size = 22.dp)
                                        Text("국가대표", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    Text(
                                        text = "${currentYear}년 기준 실제 대회 주기 & 개최 여부",
                                        fontSize = 10.sp,
                                        color = AccentCyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                    GameCatalog.INTL_TOURNAMENT_SCHEDULES.forEach { tr ->
                                        val isHeld = com.example.engine.BaseballEngine.isTournamentHeldInYear(tr.id, currentYear)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("intl_schedule_${tr.id}"),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Surface(
                                                color = if (isHeld) Color(0xFF14532D) else Color(0xFF1F2937),
                                                shape = RoundedCornerShape(4.dp),
                                                border = BorderStroke(1.dp, if (isHeld) AccentLime else BorderColor)
                                            ) {
                                                Text(
                                                    text = if (isHeld) "올해 개최!" else "비개최 연도",
                                                    fontSize = 8.5.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = if (isHeld) AccentLime else TextSecondary,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${tr.name} · ${tr.month}월",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (isHeld) Color.White else Color(0xFF9CA3AF)
                                                )
                                                Text(
                                                    text = "${tr.eligibleLabel} · ${tr.cycleLabel} · ${tr.desc}",
                                                    fontSize = 9.5.sp,
                                                    color = TextSecondary
                                                )
                                            }
                                        }
                                    }
                                    HorizontalDivider(color = BorderColor)
                                    GameCatalog.KOREAN_TOURNAMENTS.forEach { tr ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Surface(
                                                color = if (tr.stage == "HIGH") Color(0xFF1E3A8A) else Color(0xFF7C2D12),
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = if (tr.stage == "HIGH") "고교" else "프로",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("${tr.name} (${tr.period})", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                                Text(tr.desc, fontSize = 10.sp, color = TextSecondary)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    itemsIndexed(visibleEntries) { _, (_, league, isMyLeague) ->
                        SectionBox(borderColor = if (isMyLeague) AccentLime else BorderColor) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        color = if (isMyLeague) AccentLime else Color(0xFF232834),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "Tier ${league.tier} · ${league.country}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (isMyLeague) BgMain else TextSecondary,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                    Text(
                                        text = league.name,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isMyLeague) AccentLime else Color.White
                                    )
                                }
                                if (isMyLeague) {
                                    Text("소속 리그", fontSize = 10.sp, color = AccentLime, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (league.salary > 0L) "평균 기본 연봉: ${GameCatalog.formatNumber(league.salary)}원" else "아마추어 무대 (무급 · 드래프트 도전)",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                            Spacer(Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                league.teams.forEach { team ->
                                    val isMe = isMyLeague && team == currentTeam
                                    Surface(
                                        color = if (isMe) Color(0xFF1F2B13) else Color(0xFF10131A),
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, if (isMe) AccentLime else BorderColor)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            ClubLogoBadge(teamName = team, size = 22.dp)
                                            Text(
                                                text = if (isMe) "$team ★" else team,
                                                fontSize = 11.sp,
                                                fontWeight = if (isMe) FontWeight.Black else FontWeight.Medium,
                                                color = if (isMe) AccentLime else Color(0xFFE5E7EB)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
