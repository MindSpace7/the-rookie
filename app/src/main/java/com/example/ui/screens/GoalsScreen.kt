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
        val hCnt = GameCatalog.HARDCORE_ACHIEVEMENTS_DB.count { ach ->
            (ach.role == "all" || ach.role == role) &&
                ach.id !in state.unlockedAchievementIds &&
                BaseballEngine.isHardcoreAchievementReady(state, ach)
        }
        mCnt + tCnt + qCnt + hCnt
    }
    val goalBadges = remember(goalStatus) {
        buildSet {
            if (goalStatus.mission) add(GoalSubTab.MISSION)
            if (goalStatus.trophy) add(GoalSubTab.TROPHY)
            if (goalStatus.quest) add(GoalSubTab.QUEST)
            if (goalStatus.oneTimeOrHardcore) add(GoalSubTab.MILESTONE)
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
                GoalSubTab.QUEST to "퀘스트 ($remainingAllQuestsCount)",
                GoalSubTab.MILESTONE to "마일스톤"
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
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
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
                    Text(
                        text = "달성한 미션·업적 보상을 한 번에 수령하세요",
                        fontSize = 9.5.sp,
                        color = TextSecondary,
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
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // 이달의 미션 & 시즌 목표 (및 현재 서브탭 메인 목록) 최상단 배치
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

                GoalSubTab.MILESTONE -> {
                    // 커리어 마일스톤 & 특전 (투수/타자 캐릭터 맞춤 필터)
            item {
                val c = state.careerStats
                val milestones = remember(
                    role,
                    c.hits,
                    c.hr,
                    c.wins,
                    c.soPit,
                    c.saves,
                    state.goldMedals,
                    state.titles,
                    playerOvr
                ) {
                    val roleItems = if (role == "batter") {
                        listOf(
                            Triple("통산 100안타 돌파", c.hits >= 100, "${c.hits} / 100안타"),
                            Triple("통산 30홈런 돌파", c.hr >= 30, "${c.hr} / 30홈런")
                        )
                    } else {
                        listOf(
                            Triple("통산 30승 돌파", c.wins >= 30, "${c.wins} / 30승"),
                            Triple("통산 300탈삼진 돌파", c.soPit >= 300, "${c.soPit} / 300K")
                        )
                    }
                    roleItems + listOf(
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
                        .padding(vertical = 1.dp)
                        .testTag("goals_milestones_card")
                ) {
                    Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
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
                        Spacer(Modifier.height(3.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            milestones.forEach { (label, done, progress) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${if (done) "✅" else "⬜"} $label",
                                        fontSize = 10.sp,
                                        fontWeight = if (label.contains("OVR")) FontWeight.Black else if (done) FontWeight.Bold else FontWeight.Medium,
                                        color = if (done) AccentLime else Color(0xFFE5E7EB),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (done) "달성!" else progress,
                                        fontSize = 9.5.sp,
                                        fontWeight = if (progress.contains("OVR")) FontWeight.Black else FontWeight.Bold,
                                        color = if (done) AccentLime else TextSecondary,
                                        fontFamily = JetBrainsMonoFamily
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 통산 대기록 마일스톤 (투수/타자 캐릭터 맞춤 항목만 표시, '카운트다운' 문구 삭제)
            item {
                val c = state.careerStats
                val ipWhole = c.ipOuts / 3
                val milestoneItems = remember(
                    role,
                    c.hits,
                    c.hr,
                    c.rbi,
                    c.sb,
                    c.games,
                    c.wins,
                    c.soPit,
                    ipWhole,
                    c.saves,
                    c.holds
                ) {
                    if (role == "batter") {
                        listOf(
                            Triple("통산 3,000안타", c.hits to 3000, "안타"),
                            Triple("통산 500홈런", c.hr to 500, "홈런"),
                            Triple("통산 1,500타점", c.rbi to 1500, "타점"),
                            Triple("통산 500도루", c.sb to 500, "도루"),
                            Triple("통산 2,000경기", c.games to 2000, "경기")
                        )
                    } else {
                        listOf(
                            Triple("통산 300승", c.wins to 300, "승"),
                            Triple("통산 3,000탈삼진", c.soPit to 3000, "K"),
                            Triple("통산 2,500이닝", ipWhole to 2500, "이닝"),
                            Triple("통산 400세이브", c.saves to 400, "세이브"),
                            Triple("통산 300홀드", c.holds to 300, "홀드")
                        )
                    }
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
                        .padding(bottom = 1.dp)
                        .testTag("goals_career_countdown_card")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🎯 통산 대기록 마일스톤",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AccentGold
                            )
                            Text(
                                text = if (role == "batter") "타자 대기록" else "투수 대기록",
                                fontSize = 9.5.sp,
                                color = AccentCyan,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        milestoneItems.forEach { (label, pair, unit) ->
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

            // 하드코어 배지 업적 (캐릭터 투수/타자 관련 항목만 표시, 1회 한정 미션 및 '(6종)' 삭제)
            item {
                val roleAchievements = remember(role) {
                    GameCatalog.HARDCORE_ACHIEVEMENTS_DB.filter { it.role == "all" || it.role == role }
                }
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
                        .padding(bottom = 1.dp)
                        .testTag("goals_one_time_missions_achievements_card")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🏅 하드코어 배지 업적", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = AccentCyan)
                            Text(
                                text = if (role == "batter") "타자 전용" else "투수 전용",
                                fontSize = 9.5.sp,
                                color = AccentGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        roleAchievements.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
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
                                        Column(modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)) {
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
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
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
        Column(modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.5.dp)) {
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
            Spacer(Modifier.height(2.dp))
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
