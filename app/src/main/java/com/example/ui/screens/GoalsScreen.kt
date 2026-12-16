package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.style.TextOverflow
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
    onClaimAllGoals: () -> Unit,
    onClaimOneTimeMission: (String) -> Unit = {},
    onUnlockHardcoreAchievement: (String) -> Unit = {}
) {
    val claimedSet = remember(state.claimedQuestIds) { state.claimedQuestIds.toHashSet() }
    val role = state.player.role
    val roleFilteredCatalog = remember(role) {
        val allowed = if (role == "batter") {
            setOf("hits", "hr", "sb", "rbi", "games", "trains", "moneyEarned", "fans")
        } else {
            setOf("so", "wins", "games", "trains", "moneyEarned", "fans")
        }
        GameCatalog.QUESTS_DB.filter { it.statKey in allowed }
    }
    val allQuests = remember(state.bonusQuests) { state.bonusQuests + GameCatalog.QUESTS_DB }
    val visibleQuests = remember(state.bonusQuests, roleFilteredCatalog) {
        state.bonusQuests + roleFilteredCatalog
    }
    val effStatsMap = remember(state.stats, state.equippedItems, state.skills, state.activeBuffId) {
        BaseballEngine.computeEffectiveStatsMap(state)
    }
    val playerOvr = remember(effStatsMap, role) {
        BaseballEngine.calculateOVR(state, effStatsMap)
    }
    val handlingStat = effStatsMap["handling"] ?: 20
    val questValMap = remember(state.careerStats, state.fans) {
        BaseballEngine.computeQuestValMap(state)
    }
    val goalStatus = remember(
        state.missions,
        state.trophies,
        state.careerStats,
        state.seasonStats,
        claimedSet,
        state.bonusQuests,
        state.oneTimeMissionsClaimed,
        state.unlockedAchievementIds,
        state.fans,
        playerOvr,
        handlingStat,
        state.player.leagueIdx,
        state.titles,
        state.hofScore,
        questValMap
    ) {
        BaseballEngine.getGoalAlertStatus(state)
    }
    val claimableCount = remember(
        state.missions,
        state.trophies,
        state.seasonStats,
        state.careerStats,
        claimedSet,
        allQuests,
        state.oneTimeMissionsClaimed,
        state.unlockedAchievementIds,
        state.fans,
        playerOvr,
        handlingStat,
        state.player.leagueIdx,
        state.titles,
        state.hofScore,
        questValMap
    ) {
        val mCnt = state.missions.count { !it.claimed && it.current >= it.target }
        val tCnt = state.trophies.count {
            !it.unlocked && BaseballEngine.isTrophyUnlockable(state, it.id, playerOvr, handlingStat)
        }
        val qCnt = allQuests.count { q -> q.id !in claimedSet && (questValMap[q.statKey] ?: 0L) >= q.target }
        val oCnt = GameCatalog.ONE_TIME_MISSIONS_DB.count { def ->
            def.id !in state.oneTimeMissionsClaimed && BaseballEngine.getOneTimeMissionProgress(state, def) >= def.reqVal
        }
        val hCnt = GameCatalog.HARDCORE_ACHIEVEMENTS_DB.count { ach ->
            ach.id !in state.unlockedAchievementIds && BaseballEngine.isHardcoreAchievementReady(state, ach)
        }
        mCnt + tCnt + qCnt + oCnt + hCnt
    }
    val goalBadges = remember(goalStatus) {
        buildSet {
            if (goalStatus.mission) add(GoalSubTab.MISSION)
            if (goalStatus.trophy) add(GoalSubTab.TROPHY)
            if (goalStatus.quest) add(GoalSubTab.QUEST)
        }
    }

    val remainingAllQuestsCount = remember(allQuests, claimedSet) {
        allQuests.count { it.id !in claimedSet }
    }
    val remainingVisibleQuestsCount = remember(visibleQuests, claimedSet) {
        visibleQuests.count { it.id !in claimedSet }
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
                GoalSubTab.QUEST to "퀘스트 ($remainingAllQuestsCount)"
            ),
            selected = subTab,
            badgeKeys = goalBadges,
            onSelect = onSelectSubTab
        )

        // Compact Claim-All & Fan Milestone strip
        Surface3D(
            cornerRadius = 11.dp,
            topColor = if (claimableCount > 0) Color(0xFF282212) else Color(0xFF1A202D),
            bottomColor = if (claimableCount > 0) Color(0xFF151208) else Color(0xFF0E1119),
            borderColor = if (claimableCount > 0) Color(0x88EAB308) else BorderColor,
            lipColor = Color(0xFF05070B),
            lipDepth = 3.dp,
            elevation = 5.dp,
            metallicStitch = claimableCount > 0,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (claimableCount > 0) "수령 가능 목표 ${claimableCount}건" else "달성 목표 자동 정렬 · ${if (role == "batter") "타자" else "투수"} 맞춤",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (claimableCount > 0) AccentGold else Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val fandomTier = remember(state.fans) { BaseballEngine.getFandomTierInfo(state.fans) }
                    Text(
                        text = "💖 ${fandomTier.tierName} · 다음 목표 ${GameCatalog.formatNumber(fandomTier.nextTarget)}명 (스폰서 +${GameCatalog.formatNumber(fandomTier.sponsorBonus)}원)",
                        fontSize = 9.5.sp,
                        color = Color(0xFFF9A8D4),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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

        val sortedTrophies = remember(
            state.trophies,
            state.seasonStats,
            state.careerStats,
            playerOvr,
            handlingStat,
            state.player.leagueIdx,
            state.titles,
            state.hofScore
        ) {
            state.trophies.sortedBy { t ->
                when {
                    !t.unlocked && BaseballEngine.isTrophyUnlockable(state, t.id, playerOvr, handlingStat) -> 0
                    !t.unlocked -> 1
                    else -> 2
                }
            }
        }

        val filteredQuests = remember(visibleQuests, claimedSet, questFilter, questValMap) {
            val base = visibleQuests.filter { q ->
                if (questFilter == "active") q.id !in claimedSet else q.id in claimedSet
            }
            val ordered = if (questFilter == "active") {
                base.sortedBy { q ->
                    if ((questValMap[q.statKey] ?: 0L) >= q.target) 0 else 1
                }
            } else base
            ordered.take(60)
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("goals_lazy_column"),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // v15 동적 무한 성장 팬 확보 마일스톤 (STAGE N)
            item {
                val lv = state.fanGoalLevel.coerceAtLeast(1)
                val target = BaseballEngine.getFanGoalTarget(lv)
                val prevTarget = if (lv <= 1) 0 else BaseballEngine.getFanGoalTarget(lv - 1)
                val pct = if (target > prevTarget) {
                    (((state.fans - prevTarget).toFloat() / (target - prevTarget).toFloat()) * 100f).toInt().coerceIn(0, 100)
                } else 100
                val rewardMoney = kotlin.math.max(100_000L, target * 150L)

                Surface3D(
                    cornerRadius = 11.dp,
                    topColor = Color(0xFF162234),
                    bottomColor = Color(0xFF0B111C),
                    borderColor = AccentCyan.copy(alpha = 0.65f),
                    lipColor = Color(0xFF05080E),
                    lipDepth = 3.dp,
                    elevation = 5.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp)
                        .testTag("goals_fan_milestone_card")
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "📣 팬 확보 마일스톤 (STAGE $lv)",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AccentCyan
                            )
                            Text(
                                text = "${GameCatalog.formatNumber(state.fans)} / ${GameCatalog.formatNumber(target)}명 ($pct%)",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AccentLime,
                                fontFamily = JetBrainsMonoFamily
                            )
                        }
                        Spacer(Modifier.height(5.dp))
                        ProgressBar3D(
                            progress = (pct / 100f).coerceIn(0.03f, 1f),
                            fillColors = listOf(Color(0xFF0284C7), AccentCyan),
                            height = 8.dp,
                            cornerRadius = 4.dp,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "보상: +${GameCatalog.formatNumber(rewardMoney)}원 · 동기부여 +10%",
                                fontSize = 9.5.sp,
                                color = AccentGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "달성 시 다음 단계 자동 갱신",
                                fontSize = 9.5.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // v12 커리어 마일스톤 & 특전 (실시간 달성 현황)
            item {
                val milestones = remember(
                    state.careerStats.hits,
                    state.careerStats.hr,
                    state.goldMedals,
                    state.titles,
                    playerOvr
                ) {
                    listOf(
                        Triple("통산 100안타 돌파", state.careerStats.hits >= 100, "${state.careerStats.hits} / 100안타"),
                        Triple("통산 30홈런 돌파", state.careerStats.hr >= 30, "${state.careerStats.hr} / 30홈런"),
                        Triple("국제대회 국가대표 메달리스트", state.goldMedals >= 1, "메달 ${state.goldMedals}개"),
                        Triple("리그 챔피언십 우승 달성", state.titles.isNotEmpty(), if (state.titles.isNotEmpty()) "${state.titles.size}회 우승" else "도전 중"),
                        Triple("월드클래스 슈퍼스타 (OVR 85+)", playerOvr >= 85, "현재 OVR $playerOvr")
                    )
                }
                val doneCount = milestones.count { it.second }
                Surface3D(
                    cornerRadius = 11.dp,
                    topColor = Color(0xFF132538),
                    bottomColor = Color(0xFF0A141F),
                    borderColor = AccentSky.copy(alpha = 0.65f),
                    lipColor = Color(0xFF04090F),
                    lipDepth = 3.dp,
                    elevation = 5.dp,
                    glowColor = AccentSky,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp)
                        .testTag("goals_milestones_card")
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🏅 커리어 마일스톤 & 특전",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AccentSky
                            )
                            Text(
                                text = "$doneCount / ${milestones.size} 달성",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (doneCount == milestones.size) AccentLime else AccentGold,
                                fontFamily = JetBrainsMonoFamily
                            )
                        }
                        Spacer(Modifier.height(5.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            milestones.forEach { (label, done, progress) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${if (done) "✅" else "⬜"} $label",
                                        fontSize = 10.sp,
                                        fontWeight = if (done) FontWeight.Bold else FontWeight.Medium,
                                        color = if (done) AccentLime else Color(0xFFE5E7EB),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (done) "달성!" else progress,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (done) AccentLime else TextSecondary,
                                        fontFamily = JetBrainsMonoFamily
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 통산 마일스톤 카운트다운 (홈화면에서 목표탭으로 이동)
            item {
                val c = state.careerStats
                val countdownItems = remember(c.hits, c.hr, c.wins) {
                    listOf(
                        Triple("통산 3,000안타 카운트다운", c.hits to 3000, "안타"),
                        Triple("통산 500홈런 카운트다운", c.hr to 500, "홈런"),
                        Triple("통산 300승 카운트다운", c.wins to 300, "승")
                    )
                }
                Surface3D(
                    cornerRadius = 11.dp,
                    topColor = Color(0xFF282012),
                    bottomColor = Color(0xFF151008),
                    borderColor = AccentGold.copy(alpha = 0.65f),
                    lipColor = Color(0xFF0A0703),
                    lipDepth = 3.dp,
                    elevation = 5.dp,
                    glowColor = AccentGold,
                    metallicStitch = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp)
                        .testTag("goals_career_countdown_card")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🎯 통산 마일스톤 카운트다운",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AccentGold
                            )
                            Text(
                                text = "레전드 대기록 도전",
                                fontSize = 9.5.sp,
                                color = AccentCyan,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        countdownItems.forEach { (label, pair, unit) ->
                            val (cur, target) = pair
                            val rem = (target - cur).coerceAtLeast(0)
                            val pct = ((cur.toFloat() / target.coerceAtLeast(1)) * 100f).coerceIn(0f, 100f)
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "$label (${String.format(java.util.Locale.US, "%.1f", pct)}%)",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "${GameCatalog.formatNumber(cur)}/${GameCatalog.formatNumber(target)}$unit · 잔여 ${GameCatalog.formatNumber(rem)}$unit",
                                        fontSize = 9.sp,
                                        fontFamily = JetBrainsMonoFamily,
                                        color = if (rem == 0) AccentLime else TextSecondary
                                    )
                                }
                                ProgressBar3D(
                                    progress = (pct / 100f).coerceIn(0.02f, 1f),
                                    fillColors = if (rem == 0) listOf(Color(0xFFD6FF47), AccentLime) else listOf(Color(0xFFD97706), AccentGold),
                                    height = 5.dp,
                                    cornerRadius = 3.dp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            // 1회 한정 미션 (4종) & 하드코어 배지 업적 (6종) (홈화면에서 목표탭으로 이동)
            item {
                Surface3D(
                    cornerRadius = 11.dp,
                    topColor = Color(0xFF1F1C30),
                    bottomColor = Color(0xFF100E1B),
                    borderColor = AccentIndigo.copy(alpha = 0.6f),
                    lipColor = Color(0xFF06050C),
                    lipDepth = 3.dp,
                    elevation = 5.dp,
                    glowColor = AccentIndigo,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp)
                        .testTag("goals_one_time_missions_achievements_card")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text("📌 1회 한정 미션 (4종)", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = AccentGold)
                        GameCatalog.ONE_TIME_MISSIONS_DB.forEach { def ->
                            val claimed = def.id in state.oneTimeMissionsClaimed
                            val prog = BaseballEngine.getOneTimeMissionProgress(state, def)
                            val ready = !claimed && prog >= def.reqVal
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                                    Text(
                                        text = "${def.title} (${GameCatalog.formatNumber(prog)}/${GameCatalog.formatNumber(def.reqVal)})",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (claimed) TextMuted else if (ready) AccentLime else Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Surface3D(
                                    cornerRadius = 7.dp,
                                    topColor = if (ready) Color(0xFFD6FF47) else Color(0xFF252B3B),
                                    bottomColor = if (ready) Color(0xFF8CC910) else Color(0xFF131722),
                                    borderColor = if (ready) AccentLime else BorderColor,
                                    lipColor = if (ready) Color(0xFF4F7007) else Color(0xFF06080D),
                                    lipDepth = 2.dp,
                                    elevation = if (ready) 4.dp else 2.dp,
                                    modifier = Modifier.testTag("one_time_mission_${def.id}"),
                                    onClick = { onClaimOneTimeMission(def.id) }
                                ) {
                                    Text(
                                        text = if (claimed) "완료" else if (ready) "수령" else "진행",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (ready) BgMain else TextSecondary,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = BorderColor.copy(alpha = 0.5f))
                        Text("🏅 하드코어 배지 업적 (6종)", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = AccentCyan)
                        GameCatalog.HARDCORE_ACHIEVEMENTS_DB.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                pair.forEach { ach ->
                                    val unlocked = ach.id in state.unlockedAchievementIds
                                    val ready = !unlocked && BaseballEngine.isHardcoreAchievementReady(state, ach)
                                    Surface3D(
                                        cornerRadius = 8.dp,
                                        topColor = when {
                                            unlocked -> Color(0xFF173624)
                                            ready -> Color(0xFF382C11)
                                            else -> Color(0xFF1C2232)
                                        },
                                        bottomColor = when {
                                            unlocked -> Color(0xFF0B1C12)
                                            ready -> Color(0xFF1D1708)
                                            else -> Color(0xFF0E111A)
                                        },
                                        borderColor = if (unlocked) AccentEmerald else if (ready) AccentGold else AccentIndigo.copy(alpha = 0.4f),
                                        lipColor = Color(0xFF05070B),
                                        lipDepth = 2.dp,
                                        elevation = 3.dp,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("hardcore_ach_${ach.id}"),
                                        onClick = { onUnlockHardcoreAchievement(ach.id) }
                                    ) {
                                        Column(modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp)) {
                                            Text(
                                                text = "${if (unlocked) "✅" else if (ready) "🎁" else "🔒"} ${ach.title}",
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (unlocked) AccentEmerald else if (ready) AccentGold else Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = ach.desc,
                                                fontSize = 8.sp,
                                                color = TextSecondary,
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

            // Fan Milestones compact card (visible on Mission & Quest tabs)
            if (subTab != GoalSubTab.TROPHY) {
                item {
                    Surface3D(
                        cornerRadius = 10.dp,
                        topColor = Color(0xFF2B142C),
                        bottomColor = Color(0xFF160917),
                        borderColor = AccentPink.copy(alpha = 0.65f),
                        lipColor = Color(0xFF09040A),
                        lipDepth = 2.dp,
                        elevation = 4.dp,
                        glowColor = AccentPink,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(10_000, 50_000, 100_000).forEach { goal ->
                                val reached = state.fans >= goal
                                val pct = min(100, (state.fans * 100) / goal)
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "팬 ${goal / 10000}만",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (reached) AccentLime else Color(0xFFFBCFE8)
                                        )
                                        Text(
                                            text = if (reached) "달성" else "$pct%",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (reached) AccentLime else TextSecondary
                                        )
                                    }
                                    Spacer(Modifier.height(3.dp))
                                    ProgressBar3D(
                                        progress = (pct / 100f).coerceIn(0.02f, 1f),
                                        fillColors = if (reached) listOf(Color(0xFFD6FF47), AccentLime) else listOf(Color(0xFFDB2777), AccentPink),
                                        height = 5.dp,
                                        cornerRadius = 3.dp,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            when (subTab) {
                GoalSubTab.MISSION -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "이달의 미션 & 시즌 목표",
                                fontSize = 11.sp,
                                color = TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                            CompactPillAction(label = "갱신", bgColor = Color(0xFF1F2430), fgColor = Color.White, enabled = true, onClick = onRefreshMissions)
                        }
                    }

                    items(sortedMissions, key = { it.id }) { m ->
                        val done = m.current >= m.target
                        val claimable = !m.claimed && done
                        val pct = min(100, ((m.current.toDouble() / m.target.coerceAtLeast(1)) * 100).toInt())
                        CompactGoalRow(
                            tag = "미션",
                            tagColor = AccentLime,
                            title = m.title,
                            progressText = "${m.current}/${m.target}",
                            rewardText = "+${m.exp}XP",
                            pct = pct,
                            highlight = claimable,
                            actionLabel = when {
                                m.claimed -> "완료"
                                done -> "수령"
                                else -> "$pct%"
                            },
                            actionEnabled = claimable,
                            onAction = { onClaimMission(m.id) }
                        )
                    }
                }

                GoalSubTab.TROPHY -> {
                    item {
                        Text(
                            text = "리그 제패 및 타이틀 영구 트로피",
                            fontSize = 10.5.sp,
                            color = TextSecondary,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                    items(sortedTrophies, key = { it.id }) { t ->
                        val unlockable = !t.unlocked && BaseballEngine.isTrophyUnlockable(state, t.id, playerOvr, handlingStat)
                        CompactGoalRow(
                            tag = "트로피",
                            tagColor = AccentGold,
                            title = "${t.name} · ${t.desc}",
                            progressText = if (t.unlocked) "달성" else if (unlockable) "가능" else "도전",
                            rewardText = "+${t.exp}XP",
                            pct = if (t.unlocked || unlockable) 100 else 0,
                            highlight = unlockable,
                            actionLabel = when {
                                t.unlocked -> "완료"
                                unlockable -> "수령"
                                else -> "확인"
                            },
                            actionEnabled = !t.unlocked,
                            onAction = { onCheckTrophy(t.id) }
                        )
                    }
                }

                GoalSubTab.QUEST -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                FilterChipPill("진행/가능 ($remainingVisibleQuestsCount)", questFilter == "active") { onSelectQuestFilter("active") }
                                FilterChipPill("완료 (${claimedSet.size})", questFilter == "claimed") { onSelectQuestFilter("claimed") }
                            }
                            CompactPillAction(
                                label = "+ 보너스",
                                bgColor = AccentLime,
                                fgColor = BgMain,
                                enabled = true,
                                onClick = onAddBonusQuest
                            )
                        }
                    }

                    items(filteredQuests, key = { it.id }) { q ->
                        val cur = questValMap[q.statKey] ?: 0L
                        val done = cur >= q.target
                        val isClaimed = q.id in claimedSet
                        val isClaimable = !isClaimed && done
                        val pct = min(100, ((cur.toDouble() / q.target.coerceAtLeast(1)) * 100).toInt())
                        val (qTag, qTagColor) = when (q.statKey) {
                            "hits", "hr", "sb", "rbi" -> "타자" to AccentCyan
                            "so", "wins" -> "투수" to Color(0xFFA855F7)
                            "fans" -> "팬덤" to Color(0xFFF472B6)
                            else -> "공통" to AccentLime
                        }
                        CompactGoalRow(
                            tag = qTag,
                            tagColor = qTagColor,
                            title = q.title,
                            progressText = "${GameCatalog.formatNumber(cur)}/${GameCatalog.formatNumber(q.target)}",
                            rewardText = "+${q.exp}XP",
                            pct = pct,
                            highlight = isClaimable,
                            actionLabel = when {
                                isClaimed -> "완료"
                                isClaimable -> "수령"
                                else -> "$pct%"
                            },
                            actionEnabled = isClaimable,
                            onAction = { onClaimQuest(q) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactGoalRow(
    tag: String,
    tagColor: Color,
    title: String,
    progressText: String,
    rewardText: String,
    pct: Int,
    highlight: Boolean,
    actionLabel: String,
    actionEnabled: Boolean,
    onAction: () -> Unit
) {
    Surface3D(
        cornerRadius = 10.dp,
        topColor = if (highlight) Color(0xFF2B2412) else Color(0xFF1D2230),
        bottomColor = if (highlight) Color(0xFF171309) else Color(0xFF0F121A),
        borderColor = if (highlight) AccentGold else BorderColor,
        lipColor = if (highlight) Color(0xFF423007) else Color(0xFF05070B),
        lipDepth = 2.5.dp,
        elevation = if (highlight) 5.dp else 3.dp,
        metallicStitch = highlight,
        perspectiveTiltX = if (highlight) -0.8f else 0f,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface3D(
                    cornerRadius = 5.dp,
                    topColor = tagColor.copy(alpha = 0.25f),
                    bottomColor = Color(0xFF0A0D14),
                    borderColor = tagColor.copy(alpha = 0.65f),
                    lipDepth = 1.dp,
                    elevation = 2.dp
                ) {
                    Text(
                        text = tag,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Black,
                        color = tagColor,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
                Text(
                    text = title,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (highlight) AccentGold else Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "($progressText)",
                    fontSize = 9.5.sp,
                    color = TextSecondary,
                    fontFamily = JetBrainsMonoFamily,
                    maxLines = 1
                )
                Text(
                    text = rewardText,
                    fontSize = 9.sp,
                    color = AccentGold,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                CompactPillAction(
                    label = actionLabel,
                    bgColor = if (actionEnabled) (if (highlight) AccentGold else AccentLime) else Color(0xFF1F2430),
                    fgColor = if (actionEnabled) Color.Black else TextSecondary,
                    enabled = actionEnabled,
                    onClick = onAction
                )
            }
            Spacer(Modifier.height(3.dp))
            ProgressBar3D(
                progress = pct / 100f,
                fillColors = if (highlight) listOf(Color(0xFFFDE68A), AccentGold) else listOf(tagColor.copy(alpha = 0.75f), tagColor),
                height = 4.dp,
                cornerRadius = 2.dp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun CompactPillAction(
    label: String,
    bgColor: Color,
    fgColor: Color,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Surface3D(
        cornerRadius = 6.dp,
        topColor = bgColor,
        bottomColor = Color(bgColor.red * 0.72f, bgColor.green * 0.72f, bgColor.blue * 0.72f, bgColor.alpha),
        borderColor = if (enabled) Color.White.copy(alpha = 0.35f) else BorderColor,
        lipColor = Color(0xFF06070B),
        lipDepth = if (enabled) 2.dp else 1.dp,
        elevation = if (enabled) 3.dp else 1.dp,
        onClick = if (enabled) onClick else null
    ) {
        Text(
            text = label,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = fgColor,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            maxLines = 1
        )
    }
}
