package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameCatalog
import com.example.data.GameState
import com.example.data.QuestDefinition
import com.example.engine.BaseballEngine
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.GoalSubTab
import kotlin.math.min

@Composable
fun GoalsScreen(
    state: GameState,
    subTab: GoalSubTab,
    questFilter: String,
    onSelectSubTab: (GoalSubTab) -> Unit,
    onSelectQuestFilter: (String) -> Unit,
    onRefreshMissions: () -> Unit,
    onClaimMission: (String) -> Unit,
    onCheckTrophy: (String) -> Unit,
    onAddBonusQuest: () -> Unit,
    onClaimQuest: (QuestDefinition) -> Unit,
    onClaimAllGoals: () -> Unit
) {
    val claimedSet = remember(state.claimedQuestIds) { state.claimedQuestIds.toHashSet() }
    val allQuests = remember(state.bonusQuests) { state.bonusQuests + GameCatalog.QUESTS_DB }
    val goalStatus = remember(state.missions, state.trophies, state.careerStats, state.seasonStats, claimedSet, state.bonusQuests, state.stats, state.player.leagueIdx, state.titles, state.hofScore) {
        BaseballEngine.getGoalAlertStatus(state)
    }
    val claimableCount = remember(state.missions, state.trophies, state.careerStats, state.seasonStats, claimedSet, state.bonusQuests, state.stats, state.player.leagueIdx, state.titles, state.hofScore) {
        val mCnt = state.missions.count { !it.claimed && it.current >= it.target }
        val tCnt = state.trophies.count { !it.unlocked && BaseballEngine.isTrophyUnlockable(state, it.id) }
        val qCnt = allQuests.count { q -> q.id !in claimedSet && BaseballEngine.getQuestCurrentVal(state, q.statKey) >= q.target }
        mCnt + tCnt + qCnt
    }
    val goalBadges = remember(goalStatus) {
        buildSet {
            if (goalStatus.mission) add(GoalSubTab.MISSION)
            if (goalStatus.trophy) add(GoalSubTab.TROPHY)
            if (goalStatus.quest) add(GoalSubTab.QUEST)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMain)
    ) {
        SubTabsBar(
            tabs = listOf(
                GoalSubTab.MISSION to "미션",
                GoalSubTab.TROPHY to "트로피",
                GoalSubTab.QUEST to "퀘스트 (1000)"
            ),
            selected = subTab,
            badgeKeys = goalBadges,
            onSelect = onSelectSubTab
        )

        Surface(
            color = Color(0xFF0C1018),
            border = androidx.compose.foundation.BorderStroke(1.dp, if (claimableCount > 0) Color(0x55EAB308) else BorderColor),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            shape = RoundedCornerShape(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (claimableCount > 0) "수령 가능한 달성 목표 ${claimableCount}건!" else "달성 목표 자동 상단 정렬",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (claimableCount > 0) AccentGold else Color.White
                    )
                    Text(
                        text = "미션 · 트로피 · 퀘스트 보상을 한 번에 수령할 수 있습니다",
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                }
                Spacer(Modifier.width(8.dp))
                PrimaryLimeButton(
                    text = "🎁 일괄 수령",
                    enabled = claimableCount > 0,
                    modifier = Modifier.testTag("claim_all_goals_button"),
                    onClick = onClaimAllGoals
                )
            }
        }

        val sortedMissions = remember(state.missions) {
            state.missions.sortedBy { m ->
                when {
                    !m.claimed && m.current >= m.target -> 0
                    !m.claimed -> 1
                    else -> 2
                }
            }
        }

        val sortedTrophies = remember(state.trophies, state.seasonStats, state.careerStats, state.stats, state.player.leagueIdx, state.titles, state.hofScore) {
            state.trophies.sortedBy { t ->
                when {
                    !t.unlocked && BaseballEngine.isTrophyUnlockable(state, t.id) -> 0
                    !t.unlocked -> 1
                    else -> 2
                }
            }
        }

        val filteredQuests = remember(allQuests, claimedSet, questFilter, state.careerStats) {
            val base = allQuests.filter { q ->
                if (questFilter == "active") q.id !in claimedSet else q.id in claimedSet
            }
            val ordered = if (questFilter == "active") {
                base.sortedBy { q ->
                    if (BaseballEngine.getQuestCurrentVal(state, q.statKey) >= q.target) 0 else 1
                }
            } else base
            ordered.take(50)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when (subTab) {
                GoalSubTab.MISSION -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "이달의 미션 & 시즌 목표 (달성 시 상단 고정)",
                                fontSize = 11.sp,
                                color = TextSecondary,
                                modifier = Modifier.weight(1f)
                            )
                            SecondaryDarkButton(text = "미션 갱신", onClick = onRefreshMissions)
                        }
                    }

                    items(sortedMissions, key = { it.id }) { m ->
                        val done = m.current >= m.target
                        val pct = min(100, ((m.current.toDouble() / m.target.coerceAtLeast(1)) * 100).toInt())
                        SectionBox(borderColor = if (!m.claimed && done) AccentGold else BorderColor) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(m.type, fontSize = 11.sp, color = AccentLime, fontWeight = FontWeight.ExtraBold)
                                Text(
                                    text = "보상: +${m.exp} EXP${if (m.card) " + 랜덤 스킬카드" else ""}",
                                    fontSize = 11.sp,
                                    color = AccentGold
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(m.title, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Spacer(Modifier.height(5.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("진행도: ${m.current} / ${m.target}", fontSize = 11.sp, color = TextSecondary)
                                Text("$pct%", fontSize = 11.sp, color = TextSecondary)
                            }
                            Spacer(Modifier.height(5.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(BgTrack)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(pct / 100f)
                                        .background(if (done) AccentGold else AccentLime)
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            if (m.claimed) {
                                SecondaryDarkButton(
                                    text = "보상 수령 완료",
                                    enabled = false,
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = {}
                                )
                            } else {
                                PrimaryLimeButton(
                                    text = if (done) "보상 받기" else "진행 중",
                                    enabled = done,
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = { onClaimMission(m.id) }
                                )
                            }
                        }
                    }
                }

                GoalSubTab.TROPHY -> {
                    item {
                        Text(
                            text = "모든 리그 제패 및 메이저 타이틀 달성 시 영구 트로피와 대량 경험치 획득",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                    items(sortedTrophies, key = { it.id }) { t ->
                        val unlockable = !t.unlocked && BaseballEngine.isTrophyUnlockable(state, t.id)
                        SectionBox(borderColor = if (unlockable) AccentGold else BorderColor) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "🏆 ${t.name}",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (t.unlocked || unlockable) AccentGold else Color.White
                                    )
                                    Spacer(Modifier.height(3.dp))
                                    Text(t.desc, fontSize = 11.sp, color = TextSecondary)
                                    Spacer(Modifier.height(3.dp))
                                    Text("보상: +${t.exp} EXP", fontSize = 11.sp, color = AccentLime)
                                }
                                Spacer(Modifier.width(10.dp))
                                when {
                                    t.unlocked -> {
                                        Text("달성완료", fontSize = 11.sp, color = AccentGold, fontWeight = FontWeight.ExtraBold)
                                    }
                                    unlockable -> {
                                        PrimaryLimeButton(
                                            text = "보상 받기",
                                            onClick = { onCheckTrophy(t.id) }
                                        )
                                    }
                                    else -> {
                                        SecondaryDarkButton(
                                            text = "달성확인",
                                            onClick = { onCheckTrophy(t.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                GoalSubTab.QUEST -> {
                    item {
                        SectionBox {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("통산 커리어 퀘스트 (총 1,000종)", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "달성 완료: ${claimedSet.size} / 1,000",
                                        fontSize = 11.sp,
                                        color = AccentLime,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                PrimaryLimeButton(text = "+ 랜덤 퀘스트", onClick = onAddBonusQuest)
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChipPill("진행/달성 가능", questFilter == "active") { onSelectQuestFilter("active") }
                                FilterChipPill("완료된 퀘스트 (${claimedSet.size})", questFilter == "claimed") { onSelectQuestFilter("claimed") }
                            }
                        }
                    }

                    items(filteredQuests, key = { it.id }) { q ->
                        val cur = BaseballEngine.getQuestCurrentVal(state, q.statKey)
                        val done = cur >= q.target
                        val isClaimable = q.id !in claimedSet && done
                        val pct = min(100, ((cur.toDouble() / q.target.coerceAtLeast(1)) * 100).toInt())
                        SectionBox(borderColor = if (isClaimable) AccentGold else BorderColor) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("QUEST #${q.id}", fontSize = 11.sp, color = if (isClaimable) AccentGold else TextSecondary, fontWeight = FontWeight.Bold)
                                Text("+${q.exp} EXP${if (q.cardReward) " + 스킬카드" else ""}", fontSize = 11.sp, color = AccentGold)
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(q.title, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Spacer(Modifier.height(5.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${GameCatalog.formatNumber(cur)} / ${GameCatalog.formatNumber(q.target)}", fontSize = 11.sp, color = TextSecondary)
                                Text("$pct%", fontSize = 11.sp, color = TextSecondary)
                            }
                            Spacer(Modifier.height(5.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(BgTrack)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(pct / 100f)
                                        .background(if (isClaimable) AccentGold else AccentLime)
                                )
                            }
                            if (isClaimable) {
                                Spacer(Modifier.height(8.dp))
                                PrimaryLimeButton(
                                    text = "퀘스트 보상 수령",
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = { onClaimQuest(q) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
