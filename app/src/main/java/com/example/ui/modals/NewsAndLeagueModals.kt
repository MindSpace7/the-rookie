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
    onDismiss: () -> Unit
) {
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
                        Text("GLOBAL BASEBALL & NATIONAL TEAM", fontSize = 11.sp, color = AccentCyan, fontWeight = FontWeight.ExtraBold)
                        Text("현실 구단 엠블럼 & 청소년·국제대회", fontSize = 17.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }
                    SecondaryDarkButton(
                        text = "닫기",
                        modifier = Modifier.testTag("league_modal_close"),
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
                                Text("🇰🇷 한국 기준 청소년 · 국제대회 일정", fontSize = 13.sp, fontWeight = FontWeight.Black, color = AccentGold)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    ClubLogoBadge("대한민국 대표팀", size = 22.dp)
                                    Text("국가대표", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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

                    itemsIndexed(GameCatalog.LEAGUES) { idx, league ->
                        val isMyLeague = idx == currentLeagueIdx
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
                                text = if (league.salary > 0L) "평균 기본 연봉: ${GameCatalog.formatNumber(league.salary)}원" else "아마추어 고교 무대 (무급 · 드래프트 도전)",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                            Spacer(Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                league.teams.forEach { team ->
                                    val brand = GameCatalog.getTeamBrand(team)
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
