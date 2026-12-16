package com.example.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.data.GameCatalog
import com.example.data.GameState
import com.example.data.NewsArticle
import com.example.engine.BaseballEngine
import com.example.ui.components.ClubLogoBadge
import com.example.ui.components.FullScreenModalOverlay
import com.example.ui.components.SecondaryDarkButton
import com.example.ui.components.SectionBox
import com.example.ui.components.Surface3D
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun NewsArchiveModal(
    newsArchive: List<NewsArticle>,
    initialIndex: Int = 0,
    onDismiss: () -> Unit
) {
    val articles = newsArchive.ifEmpty { GameCatalog.DEFAULT_NEWS_ARCHIVE }
    var selectedCategory by remember { mutableStateOf("전체") }
    var searchQuery by remember { mutableStateOf("") }
    val categories = remember(articles) {
        listOf("전체") + articles.map { it.category }.filter { it.isNotBlank() }.distinct()
    }
    val filteredArticles = remember(articles, selectedCategory, searchQuery) {
        val q = searchQuery.trim()
        articles.filter { a ->
            val catOk = selectedCategory == "전체" || a.category == selectedCategory
            val qOk = q.isEmpty() || a.title.contains(q, ignoreCase = true) || a.body.contains(q, ignoreCase = true) || a.category.contains(q, ignoreCase = true)
            catOk && qOk
        }
    }
    var selectedIdx by remember(filteredArticles) {
        mutableIntStateOf(initialIndex.coerceIn(0, (filteredArticles.size - 1).coerceAtLeast(0)))
    }
    val selected = filteredArticles.getOrNull(selectedIdx)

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
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("기사 제목·내용 검색...", fontSize = 12.sp, color = TextMuted) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentLime,
                    unfocusedBorderColor = BorderColor,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = BgCard,
                    unfocusedContainerColor = BgCard
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("news_search_input")
            )
            Spacer(Modifier.height(7.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEach { cat ->
                    val active = selectedCategory == cat
                    Surface3D(
                        cornerRadius = 14.dp,
                        topColor = if (active) Color(0xFF283814) else Color(0xFF1D2230),
                        bottomColor = if (active) Color(0xFF141D0A) else Color(0xFF0E121A),
                        borderColor = if (active) AccentLime else BorderColor,
                        lipColor = if (active) Color(0xFF476407) else Color(0xFF05070B),
                        lipDepth = 2.dp,
                        elevation = if (active) 4.dp else 2.dp,
                        modifier = Modifier.minimumInteractiveComponentSize(),
                        onClick = { selectedCategory = cat }
                    ) {
                        Text(
                            text = cat,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (active) AccentLime else TextSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = BorderColor)
            Spacer(Modifier.height(8.dp))

            // Featured / Selected Article Detail
            if (selected != null) {
                SectionBox(borderColor = AccentLime) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface3D(
                            cornerRadius = 6.dp,
                            topColor = Color(0xFF263514),
                            bottomColor = Color(0xFF121A09),
                            borderColor = AccentLime.copy(alpha = 0.6f),
                            lipDepth = 1.5.dp,
                            elevation = 2.dp
                        ) {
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
                    Text(selected.title, fontSize = 15.sp, fontWeight = FontWeight.Black, color = Color.White, lineHeight = 21.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(selected.body, fontSize = 12.5.sp, color = Color(0xFFE5E7EB), lineHeight = 18.sp)
                }
                Spacer(Modifier.height(10.dp))
            }

            Text("기사 아카이브 (${filteredArticles.size} / ${articles.size}건)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
            Spacer(Modifier.height(6.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(filteredArticles) { idx, article ->
                    val isCurrent = idx == selectedIdx
                    Surface3D(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 11.dp,
                        topColor = if (isCurrent) Color(0xFF243115) else Color(0xFF1C2130),
                        bottomColor = if (isCurrent) Color(0xFF131A0A) else Color(0xFF0E121B),
                        borderColor = if (isCurrent) AccentLime else BorderColor,
                        lipColor = if (isCurrent) Color(0xFF476407) else Color(0xFF05070B),
                        lipDepth = 2.5.dp,
                        elevation = if (isCurrent) 5.dp else 3.dp,
                        onClick = { selectedIdx = idx }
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LeagueSystemModal(
    state: GameState,
    onMoveWorldLeague: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val currentLeagueIdx = state.player.leagueIdx
    val currentTeam = state.player.team
    val currentYear = state.date.year
    val activeTrack = remember(state.player.leagueIdx, state.player.worldLeagueId, state.player.gradeYear) {
        GameCatalog.resolveWorldLeagueTrack(state)
    }
    var selectedFilter by remember { mutableStateOf("ALL") }
    var selectedCountry by remember(activeTrack.country) { mutableStateOf(activeTrack.country) }
    val effStatsMap = remember(state.stats, state.equippedItems, state.skills, state.activeBuffId) {
        BaseballEngine.computeEffectiveStatsMap(state)
    }
    val ovr = remember(effStatsMap, state.player.role) {
        BaseballEngine.calculateOVR(state, effStatsMap)
    }
    val natRanking = remember(ovr, state.seasonStats, state.player.leagueIdx, state.player.worldLeagueId, state.player.role, state.player.name, state.player.team) {
        BaseballEngine.computeNationalTeamRanking(state, ovr)
    }
    val myRankEntry = natRanking.firstOrNull { it.isMe }
    val myRank = myRankEntry?.rank ?: natRanking.size
    val isNatSelected = myRank <= 3

    val allEntries = remember(currentLeagueIdx, activeTrack.id) {
        buildList {
            add(
                Triple(
                    "HS",
                    GameCatalog.LEAGUES[0].copy(name = "고교야구 리그 (12팀)", teams = GameCatalog.HIGH_SCHOOL_ALL_TEAMS),
                    activeTrack.id == "kr_hs" || activeTrack.id == "jp_hs" || activeTrack.id == "us_hs"
                )
            )
            add(
                Triple(
                    "UNIV",
                    GameCatalog.UNIV_LEAGUE_INFO.copy(name = "대학야구 U-리그 (10팀)"),
                    activeTrack.id == "kr_col" || activeTrack.id == "jp_col" || activeTrack.id == "us_col"
                )
            )
            add(Triple("KBO", GameCatalog.LEAGUES[4].copy(name = "KBO 리그 (10팀)"), activeTrack.id == "kr_pro" || activeTrack.id == "kr_2"))
            add(Triple("NPB", GameCatalog.LEAGUES[5].copy(name = "일본 NPB (12팀)"), activeTrack.id == "jp_pro"))
            add(Triple("MLB", GameCatalog.LEAGUES[7].copy(name = "메이저리그 MLB (30팀)"), activeTrack.id == "us_pro" || activeTrack.id == "us_aaa"))
        }
    }
    val visibleEntries = if (selectedFilter == "ALL") allEntries else allEntries.filter { it.first == selectedFilter }

    FullScreenModalOverlay(backgroundColor = Color(0xF5070A10)) {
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
                    Column {
                        Text("KR · JP · US BASEBALL & NATIONAL TEAM", fontSize = 11.sp, color = AccentCyan, fontWeight = FontWeight.ExtraBold)
                        Text("한·일·미 리그 전체 구단 (74팀) & 국대 선발", fontSize = 17.sp, fontWeight = FontWeight.Black, color = Color.White)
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
                        Surface3D(
                            cornerRadius = 16.dp,
                            topColor = if (active) Color(0xFF283814) else Color(0xFF1D2230),
                            bottomColor = if (active) Color(0xFF141D0A) else Color(0xFF0E121A),
                            borderColor = if (active) AccentLime else BorderColor,
                            lipColor = if (active) Color(0xFF476407) else Color(0xFF05070B),
                            lipDepth = 2.dp,
                            elevation = if (active) 4.dp else 2.dp,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("league_filter_$key"),
                            onClick = { selectedFilter = key }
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
                    modifier = Modifier
                        .weight(1f)
                        .testTag("league_modal_lazy_column"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (selectedFilter == "ALL") {
                        // 1. v17 대한민국 야구 국가대표팀 선발 통합 랭킹
                        item {
                            SectionBox(borderColor = AccentCyan.copy(alpha = 0.6f)) {
                                Column(modifier = Modifier.fillMaxWidth().testTag("nat_ranking_card")) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "🇰🇷 대한민국 야구 국가대표팀 선발",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Black,
                                            color = AccentCyan,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Surface3D(
                                            cornerRadius = 5.dp,
                                            topColor = Color(0xFF263514),
                                            bottomColor = Color(0xFF121A09),
                                            borderColor = AccentLime.copy(alpha = 0.55f),
                                            lipDepth = 1.dp,
                                            elevation = 2.dp
                                        ) {
                                            Text(
                                                text = "KBO·MLB·NPB·고교·대학",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = AccentLime,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "한국·일본·미국 리그에 속한 전체 한국 국적 선수의 능력치(OVR)와 시즌 기록(WAR·OPS)을 반영하여 상위 3명을 국가대표에 자동 발탁합니다.",
                                        fontSize = 10.5.sp,
                                        color = Color(0xFFCBD5E1),
                                        lineHeight = 15.sp
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Surface3D(
                                        cornerRadius = 9.dp,
                                        topColor = if (isNatSelected) Color(0xFF1A311A) else Color(0xFF161D2D),
                                        bottomColor = if (isNatSelected) Color(0xFF0C180C) else Color(0xFF0B0F18),
                                        borderColor = if (isNatSelected) AccentLime else BorderColor,
                                        lipDepth = 2.dp,
                                        elevation = 3.dp,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (isNatSelected) {
                                                "전체 ${myRank}위 · 🇰🇷 국가대표 최종 엔트리 발탁! (커트라인 3위)"
                                            } else {
                                                "전체 ${myRank}위 / ${natRanking.size}명 (발탁 커트라인 3위 이내)"
                                            },
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isNatSelected) AccentLime else Color(0xFFE2E8F0),
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    natRanking.forEach { entry ->
                                        val isTop3 = entry.rank <= 3
                                        Surface3D(
                                            cornerRadius = 8.dp,
                                            topColor = if (entry.isMe) Color(0xFF233015) else Color(0xFF141926),
                                            bottomColor = if (entry.isMe) Color(0xFF121A09) else Color(0xFF0A0D14),
                                            borderColor = if (entry.isMe) AccentLime else Color(0xFF242D42),
                                            lipDepth = 2.dp,
                                            elevation = if (entry.isMe) 4.dp else 2.dp,
                                            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    modifier = Modifier.weight(1f),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    Text(
                                                        text = "${entry.rank}",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Black,
                                                        fontFamily = JetBrainsMonoFamily,
                                                        color = if (isTop3) AccentLime else TextMuted,
                                                        modifier = Modifier.width(16.dp)
                                                    )
                                                    Surface3D(
                                                        cornerRadius = 4.dp,
                                                        topColor = Color(0xFF263047),
                                                        bottomColor = Color(0xFF121826),
                                                        borderColor = AccentCyan.copy(alpha = 0.4f),
                                                        lipDepth = 1.dp,
                                                        elevation = 1.dp
                                                    ) {
                                                        Text(
                                                            text = entry.league,
                                                            fontSize = 8.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = AccentCyan,
                                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = if (entry.isMe) "${entry.name} (나)" else entry.name,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = if (entry.isMe) AccentLime else Color.White,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = entry.team,
                                                        fontSize = 9.5.sp,
                                                        color = TextSecondary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    text = "OVR ${entry.ovr} · WAR ${String.format(Locale.US, "%.1f", entry.war)}",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = JetBrainsMonoFamily,
                                                    color = if (isTop3) AccentCyan else TextSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            val worldRows = remember(state.worldRankings) {
                                BaseballEngine.getSortedWorldRankings(state)
                            }
                            SectionBox(borderColor = Color(0x5538BDF8)) {
                                Column(modifier = Modifier.fillMaxWidth().testTag("world_rankings_card")) {
                                    Text(
                                        text = "🌍 WBSC 국가별 야구 랭킹 포인트",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        color = AccentCyan
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "국제대회(U-18, APBC, 아시안게임, WBC) 승패에 따라 국가별 세계 랭킹 포인트가 실시간 변동됩니다.",
                                        fontSize = 10.sp,
                                        color = TextSecondary
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        worldRows.forEachIndexed { idx, (country, pts) ->
                                            val isKr = country == "한국"
                                            val flag = when (country) {
                                                "일본" -> "🇯🇵"
                                                "미국" -> "🇺🇸"
                                                "한국" -> "🇰🇷"
                                                else -> "🇹🇼"
                                            }
                                            Surface3D(
                                                cornerRadius = 9.dp,
                                                topColor = if (isKr) Color(0xFF233015) else Color(0xFF141926),
                                                bottomColor = if (isKr) Color(0xFF121A09) else Color(0xFF090C14),
                                                borderColor = if (isKr) AccentLime else Color(0xFF242D42),
                                                lipDepth = 2.dp,
                                                elevation = 3.dp,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 7.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Text("${idx + 1}위", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                                                    Text("$flag $country", fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold, color = if (isKr) AccentLime else Color.White)
                                                    Text(
                                                        text = GameCatalog.formatNumber(pts.toLong()),
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.Black,
                                                        fontFamily = NumericFontFamily,
                                                        color = AccentCyan
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 2. v18 한·일·미 3개국 현실 리그 규모 & 경기수 (고교 · 대학 · 프로)
                        item {
                            SectionBox(borderColor = AccentLime.copy(alpha = 0.55f)) {
                                Column(modifier = Modifier.fillMaxWidth().testTag("world_league_roadmap_card")) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "🌏 현실 리그 규모 & 경기수 (한·일·미)",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Black,
                                            color = AccentLime
                                        )
                                        Text(
                                            text = "고교 · 대학 · 프로",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AccentCyan
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    val countryTabs = listOf(
                                        "KR" to "🇰🇷 한국 (KBO)",
                                        "JP" to "🇯🇵 일본 (NPB)",
                                        "US" to "🇺🇸 미국 (MLB)"
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        countryTabs.forEach { (code, label) ->
                                            val active = selectedCountry == code
                                            Surface3D(
                                                cornerRadius = 8.dp,
                                                topColor = if (active) Color(0xFF153647) else Color(0xFF1A202D),
                                                bottomColor = if (active) Color(0xFF0A1B26) else Color(0xFF0E121B),
                                                borderColor = if (active) AccentCyan else BorderColor,
                                                lipColor = Color(0xFF05070B),
                                                lipDepth = 2.dp,
                                                elevation = if (active) 4.dp else 2.dp,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("ctab_$code"),
                                                onClick = { selectedCountry = code }
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp)
                                                ) {
                                                    Text(
                                                        text = label,
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = if (active) AccentCyan else TextSecondary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    val countryTracks = GameCatalog.WORLD_LEAGUE_ROADMAP.filter { it.country == selectedCountry }
                                    countryTracks.forEachIndexed { idx, track ->
                                        val isCurrent = activeTrack.id == track.id
                                        val unlocked = ovr >= track.reqOvr
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 7.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(
                                                        text = track.fullName,
                                                        fontSize = 11.5.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = if (isCurrent) AccentLime else Color.White,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f, fill = false)
                                                    )
                                                    Text(
                                                        text = "(${track.gamesPerSeason}경기)",
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.Black,
                                                        fontFamily = JetBrainsMonoFamily,
                                                        color = AccentGold
                                                    )
                                                }
                                                Spacer(Modifier.height(2.dp))
                                                Text(
                                                    text = track.scaleLabel,
                                                    fontSize = 10.sp,
                                                    color = TextSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "구단: ${track.teams.take(4).joinToString(", ")} 외",
                                                    fontSize = 9.5.sp,
                                                    color = TextMuted,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            when {
                                                isCurrent -> {
                                                    Text(
                                                        text = "소속중",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = AccentLime
                                                    )
                                                }
                                                unlocked -> {
                                                    Surface3D(
                                                        cornerRadius = 7.dp,
                                                        topColor = Color(0xFFD6FF47),
                                                        bottomColor = Color(0xFF8CC910),
                                                        borderColor = Color(0xFFEFFF9E),
                                                        lipColor = Color(0xFF4F7007),
                                                        lipDepth = 2.dp,
                                                        elevation = 3.dp,
                                                        modifier = Modifier
                                                            .minimumInteractiveComponentSize()
                                                            .testTag("move_league_${track.id}"),
                                                        onClick = { onMoveWorldLeague(track.id) }
                                                    ) {
                                                        Text(
                                                            text = "이동",
                                                            fontSize = 10.5.sp,
                                                            fontWeight = FontWeight.Black,
                                                            color = BgMain,
                                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                                        )
                                                    }
                                                }
                                                else -> {
                                                    Text(
                                                        text = "OVR ${track.reqOvr}",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        fontFamily = JetBrainsMonoFamily,
                                                        color = TextMuted
                                                    )
                                                }
                                            }
                                        }
                                        if (idx < countryTracks.lastIndex) {
                                            HorizontalDivider(color = BorderColor.copy(alpha = 0.5f))
                                        }
                                    }
                                }
                            }
                        }

                        // 3. 한국 기준 청소년 · 국제대회 일정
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
                                            Surface3D(
                                                cornerRadius = 5.dp,
                                                topColor = if (isHeld) Color(0xFF1D6B3C) else Color(0xFF232C3C),
                                                bottomColor = if (isHeld) Color(0xFF0E381F) else Color(0xFF111620),
                                                borderColor = if (isHeld) AccentLime else BorderColor,
                                                lipDepth = 1.5.dp,
                                                elevation = 2.dp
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
                                            Surface3D(
                                                cornerRadius = 5.dp,
                                                topColor = if (tr.stage == "HIGH") Color(0xFF2563EB) else Color(0xFFB45309),
                                                bottomColor = if (tr.stage == "HIGH") Color(0xFF1E3A8A) else Color(0xFF7C2D12),
                                                borderColor = Color.White.copy(alpha = 0.25f),
                                                lipDepth = 1.5.dp,
                                                elevation = 2.dp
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
                                    Surface3D(
                                        cornerRadius = 6.dp,
                                        topColor = if (isMyLeague) Color(0xFFD6FF47) else Color(0xFF2A3142),
                                        bottomColor = if (isMyLeague) Color(0xFF8CC910) else Color(0xFF151923),
                                        borderColor = if (isMyLeague) Color(0xFFEFFF9E) else BorderColor,
                                        lipDepth = 1.5.dp,
                                        elevation = 2.dp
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
                                    Surface3D(
                                        cornerRadius = 9.dp,
                                        topColor = if (isMe) Color(0xFF263517) else Color(0xFF181E2B),
                                        bottomColor = if (isMe) Color(0xFF141D0B) else Color(0xFF0B0E15),
                                        borderColor = if (isMe) AccentLime else BorderColor,
                                        lipColor = if (isMe) Color(0xFF476407) else Color(0xFF04060A),
                                        lipDepth = 2.dp,
                                        elevation = if (isMe) 4.dp else 2.dp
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
