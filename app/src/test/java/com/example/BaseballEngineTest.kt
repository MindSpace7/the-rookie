package com.example

import com.example.data.GameCatalog
import com.example.data.GameState
import com.example.data.HeroMatchState
import com.example.data.MatchSimState
import com.example.data.QuestDefinition
import com.example.data.SaveRepository
import com.example.engine.BaseballEngine
import com.example.engine.MatchEngine
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class BaseballEngineTest {

    @Test
    fun catalogsHaveExpectedCountsAndV2IconsAndPositions() {
        assertEquals(500, GameCatalog.SKILL_CARDS_DB.size)
        assertEquals(20, GameCatalog.FACILITIES_DB.size)
        assertEquals(1000, GameCatalog.QUESTS_DB.size)
        assertEquals(8, GameCatalog.INITIAL_BONDS.size)

        val validIcons = setOf(
            "fireball", "target", "bat_hit", "eye", "clutch", "shield",
            "bolt", "glove", "curve", "heart", "coin", "crown",
            "contract", "up", "flame"
        )
        assertTrue(GameCatalog.SKILL_CARDS_DB.all { it.icon in validIcons })
        assertTrue(GameCatalog.BATTER_POSITIONS.any { it.first == "DH" })
        assertEquals(
            listOf("우완 오버", "좌완 오버", "우완 쓰리쿼터", "사이드암", "언더핸드"),
            GameCatalog.PITCHER_POSITIONS.map { it.first }
        )
    }

    @Test
    fun trainingAppliesFacilityAndSkillExpMultipliersAndAdvancesTime() {
        val rng = Random(42)
        val initial = BaseballEngine.createDefaultState(random = rng)
        val expCard = com.example.data.OwnedSkill(
            uid = "test_exp",
            id = "test_exp",
            name = "훈련 집중 마스터",
            grade = "골드",
            type = "passive",
            stat = "expPct",
            value = 12,
            condition = "훈련 EXP +12%",
            equipped = true
        )
        val stateWithBonuses = initial.copy(
            ownedFacilities = listOf("fac_01"),
            skills = initial.skills + expCard
        )
        assertTrue(BaseballEngine.getTrainingExpMultiplierPct(stateWithBonuses) >= 8 + expCard.value)

        val outcome = BaseballEngine.executeTraining(stateWithBonuses, 0, rng)
        assertEquals(1, outcome.newState.seasonStats.trains)
        assertEquals("주간", outcome.newState.date.timeSlot)
    }

    @Test
    fun skillGachaAndThreeCardCombineRespectGradeRules() {
        val rng = Random(7)
        val initial = BaseballEngine.createDefaultState(random = rng).let {
            it.copy(resources = it.resources.copy(money = 500_000L))
        }
        val (afterDraw, _) = BaseballEngine.drawSkillCards(initial, 10, rng)
        assertEquals(initial.skills.size + 10, afterDraw.skills.size)
        assertEquals(500_000L - 95_000L, afterDraw.resources.money)

        val cTemplate = GameCatalog.SKILL_CARDS_DB.first { it.grade == "브론즈" }
        val threeC = (1..3).map { BaseballEngine.toOwnedSkill(cTemplate, "c_$it", equipped = false) }
        val preCombine = afterDraw.copy(skills = threeC)
        val (afterCombine, _) = BaseballEngine.executeSkillCombine(
            preCombine,
            threeC.map { it.uid },
            Random(1)
        )
        assertEquals(1, afterCombine.skills.size)
        val resultGrade = afterCombine.skills.first().grade
        assertTrue(resultGrade == "브론즈" || resultGrade == "실버")
    }

    @Test
    fun advanceBasesWalkRulesDistinguishForcedAdvanceFromHits() {
        // Walk with runner on 2nd only -> runners on 1st & 2nd, 0 runs
        val (walkOn2nd, walkOn2ndRuns) = BaseballEngine.advanceBases(listOf(false, true, false), 1, isWalk = true)
        assertEquals(listOf(true, true, false), walkOn2nd)
        assertEquals(0, walkOn2ndRuns)

        // Walk with runner on 3rd only -> runners on 1st & 3rd, 0 runs
        val (walkOn3rd, walkOn3rdRuns) = BaseballEngine.advanceBases(listOf(false, false, true), 1, isWalk = true)
        assertEquals(listOf(true, false, true), walkOn3rd)
        assertEquals(0, walkOn3rdRuns)

        // Bases-loaded walk -> bases stay loaded, 1 run forced in
        val (walkLoaded, walkLoadedRuns) = BaseballEngine.advanceBases(listOf(true, true, true), 1, isWalk = true)
        assertEquals(listOf(true, true, true), walkLoaded)
        assertEquals(1, walkLoadedRuns)

        // Single with runner on 2nd -> runners on 1st & 3rd
        val (hitOn2nd, hitRuns) = BaseballEngine.advanceBases(listOf(false, true, false), 1, isWalk = false)
        assertEquals(listOf(true, false, true), hitOn2nd)
        assertEquals(0, hitRuns)

        // Home run with 1st & 3rd occupied -> bases empty, 3 runs
        val (hrBases, hrRuns) = BaseballEngine.advanceBases(listOf(true, false, true), 4, isWalk = false)
        assertEquals(listOf(false, false, false), hrBases)
        assertEquals(3, hrRuns)
    }

    @Test
    fun fullMatchSimulationTerminatesAndUpdatesStandingsAndStats() {
        val rng = Random(123)
        val initial = BaseballEngine.createDefaultState(role = "batter", random = rng)
        var sim = BaseballEngine.createInitialMatchSim(initial)
        var steps = 0
        while (!sim.finished && steps < 600) {
            sim = BaseballEngine.stepMatchSimulation(initial, sim, rng)
            steps++
        }
        assertTrue("Match must terminate within 600 steps", sim.finished)

        val (updated, finalized) = BaseballEngine.finalizeMatch(initial, sim, rng)
        assertTrue(finalized.finished)
        assertEquals(1, updated.seasonStats.games)
        assertEquals(1, updated.gameLogs.size)
        val myStanding = updated.teamStandings.first { it.teamName == updated.player.team }
        assertTrue(myStanding.wins + myStanding.losses <= 1)
    }

    @Test
    fun balancedSabermetricDistributionRespectsPitchAndPlateAppearanceCaps() {
        val rng = Random(2026)
        val batter = BaseballEngine.createDefaultState(role = "batter", random = rng)
        repeat(25) {
            var sim = BaseballEngine.createInitialMatchSim(batter)
            var guard = 0
            while (!sim.finished && guard < 600) {
                sim = BaseballEngine.stepMatchSimulation(batter, sim, rng)
                guard++
            }
            assertTrue(sim.finished)
            assertTrue("Batter PA should cap <= 5, was ${sim.hero.pa}", sim.hero.pa <= 5)
            assertTrue("Batter score realistic <= 25", sim.myScore <= 25 && sim.oppScore <= 25)
        }

        val pitcher = BaseballEngine.createDefaultState(role = "pitcher", random = rng)
        repeat(25) {
            var sim = BaseballEngine.createInitialMatchSim(pitcher)
            var guard = 0
            while (!sim.finished && guard < 600) {
                sim = BaseballEngine.stepMatchSimulation(pitcher, sim, rng)
                guard++
            }
            assertTrue(sim.finished)
            assertTrue("Pitcher pitch count realistic <= 115, was ${sim.hero.pitches}", sim.hero.pitches <= 115)
            assertTrue(sim.hero.ipOuts > 0)
        }
    }

    @Test
    fun twelveInningTieRecordsDrawWithoutStandingsWinOrLoss() {
        val initial = BaseballEngine.createDefaultState(role = "batter", random = Random(11))
        val oppTeam = initial.date.nextOpponent
        val tiedAt12thEnd = MatchSimState(
            inning = 12,
            isBottom = true,
            outs = 2,
            myTeam = initial.player.team,
            oppTeam = oppTeam,
            myTeamOvr = 60,
            oppTeamOvr = 60,
            myScore = 3,
            oppScore = 3,
            finished = false
        )
        // Simulate forced out at 12th bottom 2 outs by using a high teamDiff seed or inspecting finalizeMatch directly
        val finalTiedSim = tiedAt12thEnd.copy(inning = 13, isBottom = false, outs = 0, finished = true)
        val (afterDraw, finalized) = BaseballEngine.finalizeMatch(initial, finalTiedSim, Random(11))
        assertTrue(finalized.finished)
        assertTrue(afterDraw.gameLogs.first().result.startsWith("무"))
        val myRow = afterDraw.teamStandings.first { it.teamName == initial.player.team }
        val oppRow = afterDraw.teamStandings.first { it.teamName == oppTeam }
        assertEquals(0, myRow.wins + myRow.losses)
        assertEquals(0, oppRow.wins + oppRow.losses)
    }

    @Test
    fun pitcherMatchSimulationTracksPitchCountAndWinQualification() {
        val rng = Random(99)
        val pitcherState = BaseballEngine.createDefaultState(role = "pitcher", random = rng)
        var sim = BaseballEngine.createInitialMatchSim(pitcherState)
        var steps = 0
        while (!sim.finished && steps < 600) {
            sim = BaseballEngine.stepMatchSimulation(pitcherState, sim, rng)
            steps++
        }
        assertTrue(sim.finished)
        assertTrue(sim.hero.pitches > 0)
        assertTrue(sim.hero.ipOuts > 0)

        // Win with only 4 innings (12 outs) must NOT award pitcher win
        val shortStartWin = sim.copy(myScore = 5, oppScore = 1, hero = sim.hero.copy(ipOuts = 12, er = 1), finished = true)
        val (afterShortWin, _) = BaseballEngine.finalizeMatch(pitcherState, shortStartWin, rng)
        assertEquals(0, afterShortWin.seasonStats.wins)

        // Win with 5+ innings (15 outs) and <= 3 ER awards pitcher win
        val qualWin = sim.copy(myScore = 5, oppScore = 1, hero = sim.hero.copy(ipOuts = 15, er = 2), finished = true)
        val (afterQualWin, _) = BaseballEngine.finalizeMatch(pitcherState, qualWin, rng)
        assertEquals(1, afterQualWin.seasonStats.wins)
    }

    @Test
    fun draftTriggersInHighSchoolYear3SeptemberAndSkipsImmediateNovemberFA() {
        val initial = BaseballEngine.createDefaultState()
        val hs3AugEnd = initial.copy(
            player = initial.player.copy(leagueIdx = 2, gradeYear = 3),
            seasonStats = initial.seasonStats.copy(games = 10),
            date = initial.date.copy(year = 2028, month = 8, day = 30, timeSlot = "야간")
        )
        var preDraftRoll = BaseballEngine.advanceTimeSlot(hs3AugEnd)
        // If September U-18 National Team call-up triggers first, complete that U-18 tournament match then open Draft!
        val stateAfterIntl = if (preDraftRoll.state.activeIntlEvent != null) {
            val intlSim = MatchEngine.createInitialMatchSim(preDraftRoll.state).copy(myScore = 5, oppScore = 1, finished = true)
            val (afterU18, _) = MatchEngine.finalizeMatch(preDraftRoll.state, intlSim)
            afterU18.copy(date = afterU18.date.copy(month = 9, day = 10, timeSlot = "야간"))
        } else {
            hs3AugEnd
        }
        val advDraft = if (preDraftRoll.triggerDraft) preDraftRoll else BaseballEngine.advanceTimeSlot(stateAfterIntl)
        assertTrue(advDraft.triggerDraft)
        assertEquals(9, advDraft.state.date.month)

        val offers = BaseballEngine.buildDraftOffers(advDraft.state, Random(5))
        assertEquals(3, offers.size)
        val (draftedPendingState, _) = BaseballEngine.acceptContractOffer(advDraft.state, offers.first(), agentExtraOption = true)
        assertNotNull(draftedPendingState.pendingContract)
        assertEquals(2029, draftedPendingState.pendingContract!!.effectiveYear)
        assertEquals(2028, draftedPendingState.draftedYear)
        assertEquals(2, draftedPendingState.player.leagueIdx)

        val octEnd = draftedPendingState.copy(
            date = draftedPendingState.date.copy(year = 2028, month = 10, day = 30, timeSlot = "야간")
        )
        val advNovSameYear = BaseballEngine.advanceTimeSlot(octEnd)
        assertFalse(advNovSameYear.triggerFA)

        val decEnd = draftedPendingState.copy(
            date = draftedPendingState.date.copy(year = 2028, month = 12, day = 30, timeSlot = "야간")
        )
        val onBoarded = BaseballEngine.advanceTimeSlot(decEnd).state
        assertNull(onBoarded.pendingContract)
        assertEquals(3, onBoarded.player.leagueIdx)
        assertEquals(0, onBoarded.seasonStats.games)

        val nextYearOctEnd = onBoarded.copy(
            seasonStats = onBoarded.seasonStats.copy(games = 12),
            date = onBoarded.date.copy(year = 2029, month = 10, day = 30, timeSlot = "야간")
        )
        val advNovNextYear = BaseballEngine.advanceTimeSlot(nextYearOctEnd)
        assertTrue(advNovNextYear.triggerFA)
    }

    @Test
    fun moshiGameStateJsonRoundTripAndV1ToV2MigrationPreserveData() {
        val state = BaseballEngine.createDefaultState(name = "김야구", role = "pitcher", pos = "좌완 오버")
        val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        val adapter = moshi.adapter(GameState::class.java)
        val json = adapter.toJson(state)
        val restored = adapter.fromJson(json)
        assertNotNull(restored)
        assertEquals("2.0", restored!!.version)
        assertEquals("김야구", restored.player.name)
        assertEquals("pitcher", restored.player.role)
        assertEquals(state.skills.size, restored.skills.size)
        assertEquals(state.teamStandings.size, restored.teamStandings.size)

        val legacyV1 = state.copy(
            version = "1.0",
            skills = state.skills.map { it.copy(icon = "") },
            teamStandings = emptyList(),
            currentTrainings = emptyList()
        )
        val migrated = SaveRepository.migrateToV2(legacyV1)
        assertEquals("2.0", migrated.version)
        assertTrue(migrated.skills.all { it.icon.isNotBlank() })
        assertTrue(migrated.teamStandings.isNotEmpty())
        assertEquals(4, migrated.currentTrainings.size)
    }

    @Test
    fun questClaimingAndTrophyUnlockGrantExpAndRewards() {
        val initial = BaseballEngine.createDefaultState()
        val stateWithHits = initial.copy(
            careerStats = initial.careerStats.copy(hits = 10),
            seasonStats = initial.seasonStats.copy(wins = 4)
        )
        val q5Hits: QuestDefinition = GameCatalog.QUESTS_DB.first { it.statKey == "hits" && it.target == 5 }
        val (afterQuest, _) = BaseballEngine.claimQuest(stateWithHits, q5Hits, Random(2))
        assertTrue(q5Hits.id in afterQuest.claimedQuestIds)

        val (afterTrophy, _) = BaseballEngine.checkAndUnlockTrophy(afterQuest, "tr_hs_win")
        assertTrue(afterTrophy.trophies.first { it.id == "tr_hs_win" }.unlocked)
    }

    @Test
    fun pitchByPitchSimulationUpdatesBSOAndCompletesAtBatsAndWalks() {
        val rng = Random(314)
        val initial = BaseballEngine.createDefaultState(role = "batter", random = rng)
        var sim = BaseballEngine.createInitialMatchSim(initial, rng)

        assertTrue(sim.oppPitcherName.isNotBlank())
        assertTrue(sim.oppPitcherVel > 0)
        assertTrue(sim.batterLog.isNotBlank())
        assertTrue(sim.pitcherLog.isNotBlank())

        var sawCountChange = false
        var steps = 0
        while (!sim.finished && steps < 2000) {
            sim = BaseballEngine.stepPitchSimulation(initial, sim, rng)
            assertTrue("balls must stay in 0..3, got ${sim.balls}", sim.balls in 0..3)
            assertTrue("strikes must stay in 0..2, got ${sim.strikes}", sim.strikes in 0..2)
            assertTrue("outs must stay in 0..2, got ${sim.outs}", sim.outs in 0..2)
            if (sim.balls > 0 || sim.strikes > 0) {
                sawCountChange = true
            }
            steps++
        }
        assertTrue("Pitch-by-pitch must advance B/S counts", sawCountChange)
        assertTrue("Pitch-by-pitch match must terminate cleanly", sim.finished)
        assertTrue(sim.hero.pitches > 0 || sim.hero.pa > 0)
    }

    @Test
    fun negotiateContractOfferRejectsExcessiveSalaryAndAcceptsFairOfferWithNews() {
        val rng = Random(88)
        val initial = BaseballEngine.createDefaultState(random = rng)
        val hs3 = initial.copy(player = initial.player.copy(leagueIdx = 2, gradeYear = 3))
        val offers = BaseballEngine.buildDraftOffers(hs3, rng)
        val targetOffer = offers.first()
        assertTrue(targetOffer.emblem.isNotBlank())

        val rejected = BaseballEngine.negotiateContractOffer(
            state = hs3,
            offer = targetOffer,
            contractYears = 4,
            requestedSalary = targetOffer.salary * 10L,
            selectedClauses = listOf("전 구단 트레이드 거부권"),
            agentExtraOption = false,
            isDraft = true,
            random = rng
        )
        assertFalse(rejected.accepted)
        assertEquals(hs3, rejected.state)

        val customClauses = listOf("전 구단 트레이드 거부권", "MLB 포스팅 보장 조항")
        val accepted = BaseballEngine.negotiateContractOffer(
            state = hs3,
            offer = targetOffer,
            contractYears = 6,
            requestedSalary = targetOffer.salary,
            selectedClauses = customClauses,
            agentExtraOption = true,
            isDraft = true,
            random = rng
        )
        assertTrue(accepted.accepted)
        val pending = accepted.state.pendingContract
        assertNotNull("Draft offer should be queued for next-year onboarding", pending)
        assertEquals(6, pending!!.contractYears)
        assertEquals(targetOffer.salary, pending.salary)
        assertEquals(customClauses, pending.contractOptions)
        assertEquals(targetOffer.team, pending.team)
        assertEquals(hs3.stats, accepted.state.stats)
        assertEquals(hs3.statExp, accepted.state.statExp)
        assertTrue(accepted.state.resources.money > hs3.resources.money)
        assertEquals("대형 계약", accepted.state.newsArchive.first().category)

        val yearEnd = accepted.state.copy(
            date = accepted.state.date.copy(year = 2028, month = 12, day = 30, timeSlot = "야간")
        )
        val nextYearState = BaseballEngine.advanceTimeSlot(yearEnd, rng).state
        assertNull(nextYearState.pendingContract)
        assertEquals(6, nextYearState.player.contractYears)
        assertEquals(targetOffer.salary, nextYearState.player.salary)
        assertEquals(customClauses, nextYearState.player.contractOptions)
        assertEquals(targetOffer.team, nextYearState.player.team)
    }

    @Test
    fun teamBrandMappingAndNewsArchiveMigration() {
        GameCatalog.LEAGUES.forEach { league ->
            league.teams.forEach { team ->
                val brand = GameCatalog.getTeamBrand(team)
                assertTrue("Missing brand icon for $team", brand.icon.isNotBlank())
                assertTrue("Invalid brand color for $team", brand.accentHex != 0L)
            }
        }

        val rng = Random(55)
        val initial = BaseballEngine.createDefaultState(role = "batter", random = rng)
        var sim = BaseballEngine.createInitialMatchSim(initial, rng)
        while (!sim.finished) {
            sim = BaseballEngine.stepMatchSimulation(initial, sim, rng)
        }
        val (afterMatch, _) = BaseballEngine.finalizeMatch(initial, sim, rng)
        assertEquals("경기 결과", afterMatch.newsArchive.first().category)

        val legacyWithoutNews = initial.copy(version = "1.0", newsArchive = emptyList())
        val migrated = SaveRepository.migrateToV2(legacyWithoutNews)
        assertEquals(GameCatalog.DEFAULT_NEWS_ARCHIVE.size, migrated.newsArchive.size)
    }

    @Test
    fun trainingVarianceCoversRandomStaminaAndNoFailureMultipliers() {
        val base = BaseballEngine.createDefaultState(role = "batter", random = Random(10))
        val statOption = com.example.data.TrainingOption(
            title = "집중 타격 훈련",
            desc = "컨택 강화",
            stats = listOf("contact"),
            hpDelta = -15
        )
        val prepared = base.copy(
            resources = base.resources.copy(hp = 100, motivation = 50, condition = 50),
            skills = base.skills.map { it.copy(equipped = false) },
            currentTrainings = listOf(statOption) + base.currentTrainings.drop(1)
        )

        val seenMultipliers = mutableSetOf<Int>()
        val seenCosts = mutableSetOf<Int>()
        var sawGreatMotBoost = false

        for (seed in 0..1200) {
            val outcome = BaseballEngine.executeTraining(prepared, 0, Random(seed))
            seenMultipliers += outcome.multiplier
            val hpSpent = 100 - outcome.newState.resources.hp
            assertTrue("Stamina cost must be in 10..16, was $hpSpent", hpSpent in 10..16)
            seenCosts += hpSpent
            assertTrue("Multiplier must be strictly in 1..5 (no failure), was ${outcome.multiplier}", outcome.multiplier in 1..5)
            val key = BaseballEngine.getTrainingKey(statOption)
            val prevProg = prepared.trainingProgress[key] ?: 0
            val newProg = outcome.newState.trainingProgress[key] ?: 0
            assertTrue(
                "No-failure training must apply stat EXP",
                (outcome.newState.statExp["contact"] ?: 0) > (prepared.statExp["contact"] ?: 0) ||
                    (outcome.newState.stats["contact"] ?: 0) > (prepared.stats["contact"] ?: 0)
            )
            assertTrue(
                "No-failure training must grant card level XP",
                newProg > prevProg || (outcome.newState.trainingLevels[key] ?: 1) > 1
            )
            if (outcome.multiplier >= 3) {
                assertEquals(60, outcome.newState.resources.motivation)
                assertEquals(54, outcome.newState.resources.condition)
                sawGreatMotBoost = true
            }
        }

        assertTrue("Expected random stamina variance across seeds", seenCosts.size > 3)
        assertTrue("Expected >=3x great success to occur", sawGreatMotBoost)
        assertEquals("Expected all 1..5 multipliers without failure, got $seenMultipliers", setOf(1, 2, 3, 4, 5), seenMultipliers)
    }

    @Test
    fun statExpUses112CurveItemBonusesExceed100AndTrainingLv20ScalesWithOvr() {
        // 1.12x per stat level-up & 1..100 base stat cap
        assertEquals(1, BaseballEngine.getRequiredStatExp(1))
        val req30 = BaseballEngine.getRequiredStatExp(30)
        val req31 = BaseballEngine.getRequiredStatExp(31)
        val ratio = req31.toDouble() / req30.toDouble()
        assertTrue("Expected ~1.12x per level, got $ratio", ratio in 1.10..1.14)

        val stats = mutableMapOf("contact" to 99)
        val exp = mutableMapOf("contact" to 0)
        val req99 = BaseballEngine.getRequiredStatExp(99)
        assertTrue(BaseballEngine.applyStatExp(stats, exp, "contact", req99 + 500))
        assertEquals(100, stats["contact"])
        assertEquals(0, exp["contact"])
        assertFalse(BaseballEngine.applyStatExp(stats, exp, "contact", 999_999))
        assertEquals(100, stats["contact"])

        // Equipped item bonuses allow effective stats > 100
        val eqItem = GameCatalog.EQUIPMENT_DB.first { (it.bonus["contact"] ?: 0) > 0 }
        val itemBonus = eqItem.bonus["contact"] ?: 0
        val base = BaseballEngine.createDefaultState(role = "batter", random = Random(123))
        val maxedWithItem = base.copy(
            stats = base.stats + ("contact" to 100),
            equippedItems = base.equippedItems + (eqItem.slot to eqItem.id),
            skills = emptyList(),
            activeBuffId = null
        )
        val effContact = BaseballEngine.getEffectiveStat(maxedWithItem, "contact")
        val effMap = BaseballEngine.computeEffectiveStatsMap(maxedWithItem)
        assertEquals(100 + itemBonus, effContact)
        assertEquals(100 + itemBonus, effMap["contact"])
        assertTrue("Item bonus should lift effective stat above 100", effContact > 100)

        // Lv.1..Lv.20 training bonus EXP: Lv.1 = 0 (total base 1), Lv.20 = 30 at low OVR, scaled down at high OVR
        assertEquals(0, BaseballEngine.getTrainingLevelBonusExp(1, 35))
        assertEquals(0, BaseballEngine.getTrainingLevelBonusExp(1, 95))
        val lv20LowOvr = BaseballEngine.getTrainingLevelBonusExp(20, 40)
        val lv20MidOvr = BaseballEngine.getTrainingLevelBonusExp(20, 70)
        val lv20HighOvr = BaseballEngine.getTrainingLevelBonusExp(20, 95)
        assertEquals(30, lv20LowOvr)
        assertTrue("Lv.20 bonus should decrease at higher OVR ($lv20LowOvr > $lv20MidOvr > $lv20HighOvr)", lv20LowOvr > lv20MidOvr && lv20MidOvr > lv20HighOvr)
        assertTrue(lv20HighOvr >= 10)

        // Multiplier probabilities approximate 80 / 10 / 6 / 3 / 1%
        val statOption = com.example.data.TrainingOption(
            title = "티배팅",
            desc = "컨택",
            stats = listOf("contact"),
            hpDelta = -10
        )
        val probState = base.copy(
            resources = base.resources.copy(hp = 100),
            skills = emptyList(),
            currentTrainings = listOf(statOption)
        )
        val counts = IntArray(6)
        val n = 4000
        for (seed in 1..n) {
            val m = BaseballEngine.executeTraining(probState, 0, Random(seed)).multiplier
            counts[m]++
        }
        val p1 = counts[1].toDouble() / n
        val p2 = counts[2].toDouble() / n
        val p3 = counts[3].toDouble() / n
        val p4 = counts[4].toDouble() / n
        val p5 = counts[5].toDouble() / n
        assertTrue("Expected ~80% for 1x, got $p1", p1 in 0.76..0.84)
        assertTrue("Expected ~10% for 2x, got $p2", p2 in 0.07..0.13)
        assertTrue("Expected ~6% for 3x, got $p3", p3 in 0.04..0.085)
        assertTrue("Expected ~3% for 4x, got $p4", p4 in 0.015..0.05)
        assertTrue("Expected ~1% for 5x, got $p5", p5 in 0.003..0.025)
    }

    @Test
    fun matchBroadcastLinescoreLineupsAndBadgesTrackPlays() {
        val rng = Random(777)
        val initial = BaseballEngine.createDefaultState(role = "batter", random = rng)
        var sim = BaseballEngine.createInitialMatchSim(initial, rng)

        assertEquals(9, sim.awayLineup.size)
        assertEquals(9, sim.homeLineup.size)
        assertEquals(1, sim.homeLineup.count { it.isHero })
        assertEquals(9, sim.awayInnings.size)
        assertEquals(9, sim.homeInnings.size)

        var steps = 0
        while (!sim.finished && steps < 1500) {
            sim = if (steps % 2 == 0) {
                BaseballEngine.stepPitchSimulation(initial, sim, rng)
            } else {
                BaseballEngine.stepMatchSimulation(initial, sim, rng)
            }
            steps++
        }
        assertTrue("Broadcast match should finish cleanly", sim.finished)
        assertEquals(sim.oppScore, sim.awayInnings.sum())
        assertEquals(sim.myScore, sim.homeInnings.sum())
        assertTrue("Recent play pills should record events", sim.recentPills.isNotEmpty())
        assertTrue("Staff pitches should be tracked", sim.myStaffPitches > 0)
        assertTrue("Opponent pitcher pitches should be tracked", sim.oppPitcherPitches > 0)
        assertTrue("Opponent pitcher outs should be tracked", sim.oppPitcherOuts > 0)
        assertTrue("My pitcher name should be populated", sim.myPitcherName.isNotBlank())
        assertTrue(sim.awayLineup.any { it.lastTag != "0-0" } || sim.homeLineup.any { it.lastTag != "0-0" })
        assertTrue(sim.awayLineup.sumOf { it.todayAb } > 0 && sim.homeLineup.sumOf { it.todayAb } > 0)
        assertTrue(sim.awayLineup.all { it.todayHits <= it.todayAb } && sim.homeLineup.all { it.todayHits <= it.todayAb })
    }

    @Test
    fun rejectAllOffersAndBondInteractionUpdateStateAndNews() {
        val rng = Random(33)
        val hs3 = BaseballEngine.createDefaultState(random = rng).let {
            it.copy(
                player = it.player.copy(leagueIdx = 2, gradeYear = 3),
                date = it.date.copy(year = 2029, month = 9, day = 1)
            )
        }
        val (afterRejectDraft, draftMsg) = BaseballEngine.rejectAllOffers(
            state = hs3,
            rejectedTeams = listOf("LG 트윈스", "SSG 랜더스"),
            isDraft = true
        )
        assertEquals(2029, afterRejectDraft.draftedYear)
        assertNotNull(afterRejectDraft.pendingContract)
        assertEquals(3, afterRejectDraft.pendingContract!!.leagueIdx)
        assertEquals("스토브리그", afterRejectDraft.newsArchive.first().category)
        assertTrue(draftMsg.contains("거절"))

        val rolledReject = BaseballEngine.advanceTimeSlot(
            afterRejectDraft.copy(date = afterRejectDraft.date.copy(year = 2029, month = 12, day = 30, timeSlot = "야간"))
        ).state
        assertEquals(3, rolledReject.player.leagueIdx)
        val proState = rolledReject.copy(
            date = rolledReject.date.copy(year = 2031, month = 11, day = 1),
            resources = rolledReject.resources.copy(motivation = 70)
        )
        val (afterRejectFa, faMsg) = BaseballEngine.rejectAllOffers(
            state = proState,
            rejectedTeams = listOf("두산 베어스"),
            isDraft = false
        )
        assertEquals(2031, afterRejectFa.lastFaProcessedYear)
        assertEquals(proState.player.team, afterRejectFa.player.team)
        assertEquals(proState.stats, afterRejectFa.stats)
        assertEquals(proState.statExp, afterRejectFa.statExp)
        assertEquals("스토브리그", afterRejectFa.newsArchive.first().category)
        assertTrue(faMsg.contains("잔류"))

        val firstBond = afterRejectFa.bonds.first()
        val (afterBond, bondMsg) = BaseballEngine.interactWithBond(afterRejectFa, firstBond.id)
        val updatedBond = afterBond.bonds.first { it.id == firstBond.id }
        assertEquals((firstBond.aff + 5).coerceAtMost(firstBond.maxAff), updatedBond.aff)
        assertEquals(74, afterBond.resources.motivation)
        assertTrue(bondMsg.contains(firstBond.name))
    }

    @Test
    fun goalAlertStatusDetectsMissionTrophyAndFullQuestCatalog() {
        val base = BaseballEngine.createDefaultState()
        val noAlert = BaseballEngine.getGoalAlertStatus(base)
        assertFalse(noAlert.mission)
        assertFalse(noAlert.trophy)

        val withTrophyReady = base.copy(
            seasonStats = base.seasonStats.copy(wins = 3, games = 6, hits = 6)
        )
        val trophyStatus = BaseballEngine.getGoalAlertStatus(withTrophyReady)
        assertTrue("Expected trophy alert when tr_hs_win is unlockable", trophyStatus.trophy)
        assertTrue(trophyStatus.any)

        val bonusQuest = QuestDefinition(
            id = 9999,
            title = "즉시 완료 돌발 퀘스트",
            statKey = "hits",
            target = 1,
            exp = 200,
            cardReward = false
        )
        val withBonusReady = base.copy(
            careerStats = base.careerStats.copy(hits = 2),
            bonusQuests = listOf(bonusQuest)
        )
        val questStatus = BaseballEngine.getGoalAlertStatus(withBonusReady)
        assertTrue("Expected quest alert for ready bonus quest", questStatus.quest)
        assertTrue(questStatus.any)
    }

    @Test
    fun pitchByPitchHeroBatterStatsSyncWithHeroLineupSlot() {
        val rng = Random(404)
        val batter = BaseballEngine.createDefaultState(role = "batter", random = rng)
        var sim = BaseballEngine.createInitialMatchSim(batter, rng)
        var steps = 0
        while (!sim.finished && steps < 2500) {
            sim = BaseballEngine.stepPitchSimulation(batter, sim, rng)
            steps++
        }
        assertTrue("Match should complete within pitch limit", sim.finished)
        assertTrue("Hero PA in pitch-by-pitch must match hero slot badges", sim.hero.pa == sim.myTodayBadges.size)
        assertTrue("Hero PA must stay capped <= 5, got ${sim.hero.pa}", sim.hero.pa <= 5)
    }

    @Test
    fun matchDayLockBlocksTrainingRestAndBondUntilMatchCompletes() {
        val rng = Random(515)
        val initial = BaseballEngine.createDefaultState(role = "batter", random = rng)
        val matchDayState = initial.copy(date = initial.date.copy(daysToNextMatch = 0))

        val trainOut = BaseballEngine.executeTraining(matchDayState, 0, rng)
        assertEquals(matchDayState, trainOut.newState)
        assertTrue(trainOut.toast.contains("경기"))

        val restOut = BaseballEngine.restAndRecover(matchDayState, rng)
        assertEquals(matchDayState, restOut.newState)
        assertTrue(restOut.toast.contains("경기"))

        val (bondAfter, bondMsg) = BaseballEngine.interactWithBond(matchDayState, initial.bonds.first().id)
        assertEquals(matchDayState, bondAfter)
        assertTrue(bondMsg.contains("경기"))

        var sim = BaseballEngine.createInitialMatchSim(matchDayState, rng)
        while (!sim.finished) {
            sim = BaseballEngine.stepMatchSimulation(matchDayState, sim, rng)
        }
        val (unlockedState, _) = BaseballEngine.finalizeMatch(matchDayState, sim, rng)
        assertTrue(unlockedState.date.daysToNextMatch > 0)

        val readyState = if (unlockedState.injuryWeeks > 0) {
            val blocked = BaseballEngine.executeTraining(unlockedState, 0, rng)
            assertEquals(unlockedState.seasonStats.trains, blocked.newState.seasonStats.trains)
            BaseballEngine.skipInjuryRehabPeriod(unlockedState, rng).newState
        } else {
            unlockedState
        }

        val unlockedTrain = BaseballEngine.executeTraining(readyState, 0, rng)
        assertTrue(unlockedTrain.newState.seasonStats.trains > readyState.seasonStats.trains)
    }

    @Test
    fun claimAllGoalsCollectsReadyMissionsTrophiesAndQuestsTogether() {
        val rng = Random(616)
        val base = BaseballEngine.createDefaultState(role = "batter", random = rng)
        val readyState = base.copy(
            missions = base.missions.mapIndexed { i, m ->
                if (i < 2) m.copy(current = m.target) else m
            },
            seasonStats = base.seasonStats.copy(wins = 4, games = 6, hits = 6),
            careerStats = base.careerStats.copy(hits = 6, games = 6),
            resources = base.resources.copy(motivation = 80)
        )

        val (claimed, msg) = BaseballEngine.claimAllGoals(readyState, rng)
        assertTrue(msg.contains("일괄 수령"))
        assertTrue(claimed.missions.take(2).all { it.claimed })
        assertTrue(claimed.trophies.first { it.id == "tr_hs_win" }.unlocked)
        assertTrue(claimed.claimedQuestIds.isNotEmpty())
        assertEquals(85, claimed.resources.motivation)
        assertFalse(BaseballEngine.getGoalAlertStatus(claimed).any)
    }

    @Test
    fun realClubBrandsHaveCodesAndInternationalCallupPlaysNationalMatch() {
        assertTrue(GameCatalog.KOREAN_TOURNAMENTS.size >= 6)
        val kor = GameCatalog.getTeamBrand("대한민국 대표팀")
        assertEquals("KOR", kor.code)
        val kia = GameCatalog.getTeamBrand("KIA 타이거즈")
        assertEquals("KAI", kia.code)
        assertTrue(kia.secondaryHex != 0L)

        val rng = Random(707)
        val hsPreCallup = BaseballEngine.createDefaultState(role = "batter", random = rng).let {
            it.copy(
                seasonStats = it.seasonStats.copy(games = 5, hits = 6),
                stats = it.stats.mapValues { 45 }
            )
        }
        var clubSim = BaseballEngine.createInitialMatchSim(hsPreCallup, rng)
        while (!clubSim.finished) {
            clubSim = BaseballEngine.stepMatchSimulation(hsPreCallup, clubSim, rng)
        }
        val (calledUpState, _) = BaseballEngine.finalizeMatch(hsPreCallup, clubSim, rng)
        assertEquals("WBSC U-18 야구월드컵", calledUpState.activeIntlEvent)
        assertEquals("국가대표", calledUpState.newsArchive.first().category)

        val intlSim = BaseballEngine.createInitialMatchSim(calledUpState, rng)
        assertEquals("대한민국 대표팀", intlSim.myTeam)
        assertTrue(intlSim.oppTeam in listOf("일본 대표팀", "미국 대표팀", "대만 대표팀"))
        assertEquals("WBSC U-18 야구월드컵", intlSim.leagueName)

        var completedIntl = intlSim
        while (!completedIntl.finished) {
            completedIntl = BaseballEngine.stepMatchSimulation(calledUpState, completedIntl, rng)
        }
        val (afterIntl, _) = BaseballEngine.finalizeMatch(calledUpState, completedIntl, rng)
        assertNull(afterIntl.activeIntlEvent)
        assertTrue(afterIntl.resources.money > calledUpState.resources.money)
    }

    @Test
    fun unlimitedBatchSkillSynthesisProcessesMultiplesAndPreservesEquippedAndLeftover() {
        val rng = Random(909)
        val base = BaseballEngine.createDefaultState(random = rng)
        val cTemplate = GameCatalog.SKILL_CARDS_DB.first { it.grade == "브론즈" }
        val bTemplate = GameCatalog.SKILL_CARDS_DB.first { it.grade == "실버" }
        val ssTemplate = GameCatalog.SKILL_CARDS_DB.first { it.grade == "레전드" }

        val equippedCard = BaseballEngine.toOwnedSkill(cTemplate, "eq_1", equipped = true)
        val ssCard = BaseballEngine.toOwnedSkill(ssTemplate, "ss_1", equipped = false)
        val fourC = (1..4).map { BaseballEngine.toOwnedSkill(cTemplate, "c_$it", equipped = false) }
        val threeB = (1..3).map { BaseballEngine.toOwnedSkill(bTemplate, "b_$it", equipped = false) }

        val state = base.copy(skills = listOf(equippedCard, ssCard) + fourC + threeB)
        val selectAllCandidates = (fourC + threeB).map { it.uid }

        val (afterBatch, msg) = BaseballEngine.executeSkillCombine(state, selectAllCandidates, rng)
        assertTrue(msg.contains("일괄 조합"))
        assertEquals(5, afterBatch.skills.size)
        assertTrue(afterBatch.skills.any { it.uid == "eq_1" && it.equipped })
        assertTrue(afterBatch.skills.any { it.uid == "ss_1" })
        assertTrue(afterBatch.skills.any { it.uid == "c_4" })
        assertEquals("스킬 합성", afterBatch.newsArchive.first().category)

        // Strictly same-grade only: 2 브론즈 + 2 실버 + 2 골드 should NOT combine cross-grade
        val aTemplate = GameCatalog.SKILL_CARDS_DB.first { it.grade == "골드" }
        val mixedTwoEach = listOf(
            BaseballEngine.toOwnedSkill(cTemplate, "mc1"),
            BaseballEngine.toOwnedSkill(cTemplate, "mc2"),
            BaseballEngine.toOwnedSkill(bTemplate, "mb1"),
            BaseballEngine.toOwnedSkill(bTemplate, "mb2"),
            BaseballEngine.toOwnedSkill(aTemplate, "ma1"),
            BaseballEngine.toOwnedSkill(aTemplate, "ma2")
        )
        val mixedState = base.copy(skills = mixedTwoEach)
        val (afterMixed, mixedMsg) = BaseballEngine.executeSkillCombine(mixedState, mixedTwoEach.map { it.uid }, rng)
        assertEquals(6, afterMixed.skills.size)
        assertTrue(mixedMsg.contains("같은 등급"))
    }

    @Test
    fun postseasonChampionshipAndHallOfFameScoringUnlockTitlesMedalsAndTrophy() {
        assertTrue(GameCatalog.KOREAN_TOURNAMENTS.any { it.name.contains("한국시리즈") })
        assertEquals("SF", GameCatalog.getTeamBrand("샌프란시스코").code)

        val rng = Random(808)
        val kbo11Games = BaseballEngine.createDefaultState(role = "batter", random = rng).let {
            val standings = BaseballEngine.buildInitialStandings(4, "KIA 타이거즈").map { row ->
                if (row.teamName == "KIA 타이거즈") row.copy(wins = 11, losses = 0) else row.copy(wins = 5, losses = 6)
            }
            it.copy(
                player = it.player.copy(leagueIdx = 4, worldLeagueId = "kr_pro", team = "KIA 타이거즈"),
                seasonStats = it.seasonStats.copy(games = 11, hits = 14),
                teamStandings = standings,
                stats = it.stats.mapValues { 55 }
            )
        }
        val regular12Sim = MatchSimState(
            myTeam = "KIA 타이거즈",
            oppTeam = "LG 트윈스",
            myScore = 5,
            oppScore = 2,
            hero = com.example.data.HeroMatchState(pa = 4, ab = 4, hits = 2, hr = 1, rbi = 2),
            finished = true
        )
        val (postseasonTriggered, _) = BaseballEngine.finalizeMatch(kbo11Games, regular12Sim, rng)
        assertEquals("한국시리즈", postseasonTriggered.activePostseasonStage)
        assertTrue(postseasonTriggered.hofScore > 0)

        val ksSim = MatchSimState(
            myTeam = "KIA 타이거즈",
            oppTeam = "삼성 라이온즈",
            leagueName = "🏆 한국시리즈",
            myScore = 6,
            oppScore = 1,
            hero = com.example.data.HeroMatchState(pa = 4, ab = 4, hits = 2, hr = 1, rbi = 3),
            finished = true
        )
        val (championState, ksFinalSim) = BaseballEngine.finalizeMatch(postseasonTriggered, ksSim, rng)
        assertNull(championState.activePostseasonStage)
        assertTrue(championState.titles.any { it.contains("한국시리즈 우승") })
        assertEquals(postseasonTriggered.hofScore + 1, championState.hofScore)
        assertTrue(ksFinalSim.matchPay >= 1_000_000L)

        val hofReady = championState.copy(hofScore = 650)
        assertTrue(BaseballEngine.isTrophyUnlockable(hofReady, "tr_hof"))

        val intlState = championState.copy(activeIntlEvent = "WBC")
        val (afterIntlWin, _) = BaseballEngine.finalizeMatch(intlState, ksSim.copy(myTeam = "대한민국 대표팀", oppTeam = "일본 대표팀"), rng)
        assertEquals(1, afterIntlWin.goldMedals)
    }

    @Test
    fun coreFacilityUpgradeAndTrainingRespectLevelsAndCost() {
        val rng = Random(1234)
        val base = BaseballEngine.createDefaultState(random = rng).let {
            it.copy(resources = it.resources.copy(money = 200_000L, hp = 100))
        }
        assertEquals(12, BaseballEngine.getCoreFacilityBaseExp(1))
        assertEquals(85, BaseballEngine.getCoreFacilityBaseExp(5))
        assertEquals(50_000L, BaseballEngine.getCoreFacilityUpgradeCost(1))

        val (upgraded, upMsg) = BaseballEngine.upgradeCoreFacility(base, "batting")
        assertEquals(2, upgraded.facilityLevels["batting"])
        assertEquals(150_000L, upgraded.resources.money)
        assertTrue(upMsg.contains("Lv.2"))

        val outcome = BaseballEngine.runCoreFacilityTraining(upgraded, "batting", rng)
        assertTrue(outcome.newState.resources.hp in 84..92)
        assertTrue(outcome.multiplier in 1..5)
        assertEquals(upgraded.seasonStats.trains + 1, outcome.newState.seasonStats.trains)
    }

    @Test
    fun fanEventsAndRomanceMarriageTrackFansAndRelationshipStatus() {
        val rng = Random(2026)
        val base = BaseballEngine.createDefaultState(random = rng)

        // Fan signing locked below 2,000 fans
        val (lockedState, lockedMsg) = BaseballEngine.runFanEvent(base, "signing")
        assertEquals(base.fans, lockedState.fans)
        assertTrue(lockedMsg.contains("2,000"))

        val popular = base.copy(fans = 6_000, resources = base.resources.copy(hp = 100))
        val (afterSign, signMsg) = BaseballEngine.runFanEvent(popular, "signing")
        assertTrue(afterSign.fans > popular.fans)
        assertEquals(popular.resources.money + 150_000L, afterSign.resources.money)
        assertTrue(signMsg.contains("팬사인회"))

        val (afterMeet, meetMsg) = BaseballEngine.runFanEvent(afterSign, "meeting")
        assertTrue(afterMeet.fans > afterSign.fans)
        assertEquals(afterSign.resources.money + 500_000L, afterMeet.resources.money)
        assertTrue(meetMsg.contains("팬미팅"))

        // Romance -> Marriage via bond interaction
        val targetBond = afterMeet.bonds.first { it.romanceable }
        val nearDating = afterMeet.copy(
            bonds = afterMeet.bonds.map { if (it.id == targetBond.id) it.copy(aff = 76) else it }
        )
        val (datingState, _) = BaseballEngine.interactWithBond(nearDating, targetBond.id)
        assertEquals("연애중", datingState.relationshipStatus)
        assertEquals(nearDating.fans + 1000, datingState.fans)
        assertEquals("연애중", datingState.bonds.first { it.id == targetBond.id }.status)

        val (coupleTrained, coupleMsg) = BaseballEngine.runRomanceTrainingEvent(datingState)
        assertTrue(coupleMsg.contains("동반 훈련"))
        assertTrue(coupleTrained.resources.hp == datingState.resources.hp - 10)

        val nearMarriage = datingState.copy(
            bonds = datingState.bonds.map { if (it.id == targetBond.id) it.copy(aff = 96) else it }
        )
        val (marriedState, _) = BaseballEngine.interactWithBond(nearMarriage, targetBond.id)
        assertEquals("결혼", marriedState.relationshipStatus)
        assertEquals(nearMarriage.fans + 3000, marriedState.fans)
        assertEquals(targetBond.name.substringBefore(" "), marriedState.spouseName)
    }

    @Test
    fun matchRewardsFansAndSkillDrawTracksCodexDiscoveredIds() {
        val rng = Random(3030)
        val base = BaseballEngine.createDefaultState(random = rng).let {
            it.copy(resources = it.resources.copy(money = 200_000L))
        }
        assertTrue(base.discoveredSkillIds.isNotEmpty())
        val (drawnState, _) = BaseballEngine.drawSkillCards(base, 10)
        assertTrue(drawnState.discoveredSkillIds.size >= base.discoveredSkillIds.size)
        assertTrue(drawnState.skills.all { it.id in drawnState.discoveredSkillIds })

        val winSim = MatchSimState(
            myTeam = base.player.team,
            oppTeam = "상대고",
            myScore = 7,
            oppScore = 2,
            hero = com.example.data.HeroMatchState(pa = 4, ab = 4, hits = 3, hr = 1, rbi = 3),
            finished = true
        )
        val (afterMatch, _) = BaseballEngine.finalizeMatch(base, winSim, rng)
        assertTrue(
            "Expected HS match win & HR to yield realistic fan gain in 1..18, got ${afterMatch.fans - base.fans}",
            afterMatch.fans in (base.fans + 1)..(base.fans + 18)
        )
    }

    @Test
    fun recoveryFacilityHealsAndCannotBeUpgraded() {
        val rng = Random(4040)
        val base = BaseballEngine.createDefaultState(random = rng).let {
            it.copy(
                resources = it.resources.copy(hp = 50, motivation = 40, condition = 40, money = 200_000L),
                date = it.date.copy(daysToNextMatch = 3)
            )
        }
        val (upAttempt, upMsg) = BaseballEngine.upgradeCoreFacility(base, "recovery")
        assertEquals(base.resources.money, upAttempt.resources.money)
        assertTrue(upMsg.contains("고정"))

        val outcome = BaseballEngine.runCoreFacilityTraining(base, "recovery", rng)
        assertEquals(68, outcome.newState.resources.hp)
        assertTrue(outcome.newState.resources.motivation >= 40)
        assertTrue(outcome.newState.resources.condition >= 40)
    }

    @Test
    fun partTimeJobsEnforceMatchdayLockScalePayAndLevelUp() {
        val rng = Random(5050)
        val base = BaseballEngine.createDefaultState(random = rng).let {
            it.copy(
                resources = it.resources.copy(hp = 100, money = 10_000L),
                date = it.date.copy(daysToNextMatch = 0)
            )
        }
        assertEquals(5, base.partTimeJobs.size)

        // Matchday lock
        val (locked, lockedMsg) = BaseballEngine.runPartTimeJob(base, "pt1")
        assertEquals(base.resources.money, locked.resources.money)
        assertTrue(lockedMsg.contains("경기"))

        // Open day + pay scales with stat
        val openLow = base.copy(date = base.date.copy(daysToNextMatch = 4))
        val openHigh = openLow.copy(stats = openLow.stats.toMutableMap().apply { this["speed"] = 80 })
        val lowPay = BaseballEngine.getPartTimePay(openLow, openLow.partTimeJobs.first())
        val highPay = BaseballEngine.getPartTimePay(openHigh, openHigh.partTimeJobs.first())
        assertTrue("Higher stat must increase part-time pay ($highPay vs $lowPay)", highPay > lowPay)

        // Run 3 shifts (+8 XP each = 24 XP, still Lv.1 under hellish 300 XP threshold)
        var s = openLow
        repeat(3) {
            val (next, _) = BaseballEngine.runPartTimeJob(s, "pt1")
            s = next
        }
        val pt1 = s.partTimeJobs.first { it.id == "pt1" }
        assertEquals(1, pt1.level)
        assertEquals(24, pt1.exp)
        assertTrue(s.resources.money > openLow.resources.money)

        // Reaching 300 XP levels up to Lv.2
        val nearLv2 = s.copy(partTimeJobs = s.partTimeJobs.map { if (it.id == "pt1") it.copy(exp = 295) else it })
        val (leveled, _) = BaseballEngine.runPartTimeJob(nearLv2, "pt1")
        assertEquals(2, leveled.partTimeJobs.first { it.id == "pt1" }.level)
    }

    @Test
    fun transferWindowLocksMidSeasonAndOpensAtEndOfSeason() {
        val base = BaseballEngine.createDefaultState()
        val hs1 = base.copy(
            player = base.player.copy(leagueIdx = 0, gradeYear = 1),
            seasonStats = base.seasonStats.copy(games = 12),
            date = base.date.copy(daysToNextMatch = 3)
        )
        assertFalse(BaseballEngine.getTransferWindowStatus(hs1).isOpen)

        val hs3Mid = base.copy(
            player = base.player.copy(leagueIdx = 2, gradeYear = 3),
            seasonStats = base.seasonStats.copy(games = 5),
            date = base.date.copy(daysToNextMatch = 3)
        )
        assertFalse(BaseballEngine.getTransferWindowStatus(hs3Mid).isOpen)

        val hs3End = hs3Mid.copy(seasonStats = hs3Mid.seasonStats.copy(games = 11))
        assertTrue(BaseballEngine.getTransferWindowStatus(hs3End).isOpen)

        val hs3Matchday = hs3End.copy(date = hs3End.date.copy(daysToNextMatch = 0))
        assertFalse(BaseballEngine.getTransferWindowStatus(hs3Matchday).isOpen)

        val proMid = base.copy(
            player = base.player.copy(leagueIdx = 3),
            seasonStats = base.seasonStats.copy(games = 8),
            date = base.date.copy(daysToNextMatch = 2)
        )
        assertFalse(BaseballEngine.getTransferWindowStatus(proMid).isOpen)

        val proEnd = proMid.copy(seasonStats = proMid.seasonStats.copy(games = 12))
        assertTrue(BaseballEngine.getTransferWindowStatus(proEnd).isOpen)
    }

    @Test
    fun matchManualBoostIsConsumedAndLogged() {
        val rng = Random(6060)
        val base = BaseballEngine.createDefaultState(role = "batter", random = rng)
        val sim = BaseballEngine.createInitialMatchSim(base, rng).copy(isBottom = true, manualBoost = "power")
        val next = BaseballEngine.stepPitchSimulation(base, sim, rng)
        assertNull(next.manualBoost)
        assertTrue(next.logs.any { it.text.contains("강공") })
    }

    @Test
    fun fandomTierInfoScalesInfinitelyByHundredK() {
        val rookie = BaseballEngine.getFandomTierInfo(5_000)
        assertEquals("루키 팬덤", rookie.tierName)
        assertEquals(0L, rookie.sponsorBonus)
        assertEquals(10_000, rookie.nextTarget)

        val silver = BaseballEngine.getFandomTierInfo(15_000)
        assertTrue(silver.tierName.contains("실버"))
        assertEquals(30_000L, silver.sponsorBonus)
        assertEquals(50_000, silver.nextTarget)

        val gold = BaseballEngine.getFandomTierInfo(75_000)
        assertTrue(gold.tierName.contains("골드"))
        assertEquals(80_000L, gold.sponsorBonus)
        assertEquals(100_000, gold.nextTarget)

        val tier1 = BaseballEngine.getFandomTierInfo(120_000)
        assertTrue(tier1.tierName.contains("Tier.1"))
        assertEquals(150_000L, tier1.sponsorBonus)
        assertEquals(200_000, tier1.nextTarget)

        val tier2 = BaseballEngine.getFandomTierInfo(250_000)
        assertTrue(tier2.tierName.contains("Tier.2"))
        assertEquals(250_000L, tier2.sponsorBonus)
        assertEquals(300_000, tier2.nextTarget)

        val tier5 = BaseballEngine.getFandomTierInfo(540_000)
        assertTrue(tier5.tierName.contains("Tier.5"))
        assertEquals(550_000L, tier5.sponsorBonus)
        assertEquals(600_000, tier5.nextTarget)
    }

    @Test
    fun jerseyNumberAndFuturesLeagueDraftPromotionFlow() {
        val rng = Random(7070)
        val created = BaseballEngine.createDefaultState(role = "batter", jerseyNumber = 5, random = rng)
        assertEquals(5, created.player.jerseyNumber)

        val legacyBrokenJersey = created.copy(
            version = "1.0",
            player = created.player.copy(jerseyNumber = 0),
            battingOrder = 15
        )
        val migrated = SaveRepository.migrateToV2(legacyBrokenJersey)
        assertEquals(7, migrated.player.jerseyNumber)
        assertEquals(9, migrated.battingOrder)

        val hs3LowCon = created.copy(
            player = created.player.copy(leagueIdx = 2, gradeYear = 3),
            stats = created.stats.toMutableMap().apply { this["contact"] = 45 },
            skills = emptyList(),
            equippedItems = emptyMap()
        )
        val draftOffer = BaseballEngine.buildDraftOffers(hs3LowCon, rng).first { it.leagueIdx == 3 }
        val negotiated = BaseballEngine.negotiateContractOffer(
            state = hs3LowCon,
            offer = draftOffer,
            contractYears = 3,
            requestedSalary = draftOffer.salary,
            selectedClauses = emptyList(),
            agentExtraOption = false,
            isDraft = true,
            random = rng
        )
        assertTrue(negotiated.accepted)
        assertNotNull(negotiated.state.pendingContract)
        val onBoardedFutures = BaseballEngine.advanceTimeSlot(
            negotiated.state.copy(date = negotiated.state.date.copy(month = 12, day = 30, timeSlot = "야간")),
            rng
        ).state
        assertTrue(onBoardedFutures.isFuturesLeague)
        assertEquals(8, onBoardedFutures.battingOrder)

        val sim = BaseballEngine.createInitialMatchSim(onBoardedFutures, rng)
        assertTrue(sim.homeLineup[7].isHero)

        val strongGame = sim.copy(
            myScore = 5,
            oppScore = 2,
            hero = sim.hero.copy(pa = 4, ab = 4, hits = 2, hr = 0, rbi = 1),
            finished = true
        )
        val (promoted, _) = BaseballEngine.finalizeMatch(onBoardedFutures, strongGame, rng)
        assertFalse(promoted.isFuturesLeague)
        assertEquals(6, promoted.battingOrder)
    }

    @Test
    fun matchPitchMixAndFatiguePenaltyWorkCorrectly() {
        assertEquals(0.0, MatchEngine.getPitcherFatiguePenalty(75), 0.0001)
        assertTrue(MatchEngine.getPitcherFatiguePenalty(100) > 0.0)
        assertEquals(0.22, MatchEngine.getPitcherFatiguePenalty(160), 0.0001)

        val rng = Random(8080)
        val pitcher = BaseballEngine.createDefaultState(role = "pitcher", random = rng)
        val fbSim = BaseballEngine.createInitialMatchSim(pitcher, rng).copy(isBottom = false, manualBoost = "fastball")
        val afterFb = BaseballEngine.stepPitchSimulation(pitcher, fbSim, rng)
        assertNull(afterFb.manualBoost)

        val slSim = BaseballEngine.createInitialMatchSim(pitcher, rng).copy(isBottom = false, manualBoost = "slider")
        val afterSl = BaseballEngine.stepPitchSimulation(pitcher, slSim, rng)
        assertNull(afterSl.manualBoost)
    }

    @Test
    fun fiveLeagueRealisticClubsAndBrandsExist() {
        assertEquals(12, GameCatalog.HIGH_SCHOOL_ALL_TEAMS.size)
        assertEquals(10, GameCatalog.UNIV_LEAGUE_INFO.teams.size)
        assertEquals(10, GameCatalog.LEAGUES[4].teams.size)
        assertEquals(12, GameCatalog.LEAGUES[5].teams.size)
        assertEquals(30, GameCatalog.LEAGUES[7].teams.size)
        assertEquals(5, GameCatalog.DETAILED_CONTRACT_CLAUSES.size)

        val allTeams = GameCatalog.HIGH_SCHOOL_ALL_TEAMS +
            GameCatalog.UNIV_LEAGUE_INFO.teams +
            GameCatalog.LEAGUES[4].teams +
            GameCatalog.LEAGUES[5].teams +
            GameCatalog.LEAGUES[7].teams
        allTeams.forEach { team ->
            val brand = GameCatalog.getTeamBrand(team)
            assertTrue("Missing brand code for $team", brand.code.isNotBlank())
            assertTrue("Invalid brand color for $team", brand.accentHex != 0L)
        }
    }

    @Test
    fun clauseProposalAcceptsAndAutoCounterOffers() {
        val base = BaseballEngine.createDefaultState(random = Random(99))
        val offer = BaseballEngine.buildFreeAgentOffers(base.copy(player = base.player.copy(leagueIdx = 4)), Random(1)).first()

        // Empty clauses -> always fully accepted, salary unchanged
        val emptyRes = BaseballEngine.evaluateClauseProposal(base, offer, emptyList(), false, Random(1))
        assertTrue(emptyRes.fullyAccepted)
        assertEquals(offer.salary, emptyRes.counterSalary)

        // All 5 tough clauses -> find a seed that triggers partial rejection & +5% auto counter-offer
        val allLabels = GameCatalog.DETAILED_CONTRACT_CLAUSES.map { it.label }
        var sawCounter = false
        var sawFull = false
        for (seed in 0..80) {
            val res = BaseballEngine.evaluateClauseProposal(base, offer, allLabels, agentExtraOption = false, random = Random(seed))
            if (res.fullyAccepted) {
                sawFull = true
            } else {
                sawCounter = true
                assertTrue(res.acceptedClauses.isNotEmpty())
                assertTrue(res.rejectedClauses.isNotEmpty())
                assertEquals(allLabels.size, res.acceptedClauses.size + res.rejectedClauses.size)
                assertEquals((offer.salary * 1.05).toLong(), res.counterSalary)
            }
            if (sawCounter && sawFull) break
        }
        assertTrue("Expected probabilistic partial rejection with +5% counter-offer", sawCounter)
    }

    @Test
    fun internationalTournamentCyclesMatchRealSchedule() {
        val y2026 = BaseballEngine.getActiveIntlTournamentsForYear(2026).map { it.id }.toSet()
        assertEquals(setOf("WBC", "U18", "ASIANGAMES"), y2026)

        val y2027 = BaseballEngine.getActiveIntlTournamentsForYear(2027).map { it.id }.toSet()
        assertEquals(setOf("U18", "PREMIER12"), y2027)

        val y2028 = BaseballEngine.getActiveIntlTournamentsForYear(2028).map { it.id }.toSet()
        assertEquals(setOf("OLYMPICS", "U18"), y2028)

        val y2029 = BaseballEngine.getActiveIntlTournamentsForYear(2029).map { it.id }.toSet()
        assertEquals(setOf("WBC", "U18"), y2029)
    }

    @Test
    fun investmentsAutoUpgradeByFansAndOvrAndScalePermanentBuffs() {
        val raw = BaseballEngine.createDefaultState(random = Random(42))
        val lowState = raw.copy(
            fans = 0,
            stats = raw.stats.mapValues { 35 },
            equippedItems = emptyMap(),
            skills = emptyList(),
            investmentLevels = emptyMap(),
            investments = emptyMap(),
            resources = raw.resources.copy(hp = 40, maxHp = 100)
        )
        val (syncedLow, _) = BaseballEngine.syncAutoInvestments(lowState)
        assertEquals(0, BaseballEngine.getInvestmentLevel(syncedLow, "center"))
        assertEquals(0, BaseballEngine.getInvestmentLevel(syncedLow, "gear"))

        // Raise OVR & Fans to unlock Lv.1 center (reqOvr=48, reqFans=300) and Lv.1 physio (reqOvr=45, reqFans=200)
        val midStats = lowState.stats.mapValues { 55 }
        val (midState, _) = BaseballEngine.syncAutoInvestments(lowState.copy(stats = midStats, fans = 500))
        val expMid = BaseballEngine.getTrainingExpMultiplierPct(midState)
        val expLow = BaseballEngine.getTrainingExpMultiplierPct(syncedLow)
        assertEquals(1, BaseballEngine.getInvestmentLevel(midState, "center"))
        assertEquals(1, BaseballEngine.getInvestmentLevel(midState, "physio"))
        assertTrue(expMid > expLow)

        // Physio Lv.1+ increases rest recovery HP compared to Lv.0
        val restNoPhysio = BaseballEngine.restAndRecover(syncedLow, Random(7)).newState.resources.hp
        val restWithPhysio = BaseballEngine.restAndRecover(midState, Random(7)).newState.resources.hp
        assertTrue(restWithPhysio > restNoPhysio)

        // High OVR + Fans unlocks gear & higher levels automatically at zero money cost
        val highStats = lowState.stats.mapValues { 82 }
        val (highState, _) = BaseballEngine.syncAutoInvestments(midState.copy(stats = highStats, fans = 60_000))
        assertTrue(BaseballEngine.getInvestmentLevel(highState, "gear") >= 1)
        assertTrue(BaseballEngine.getInvestmentLevel(highState, "center") >= 2)
        assertEquals(midState.resources.money, highState.resources.money)
    }

    @Test
    fun rivalGrowsOnNewYearAndLegacyMigrationDefaultsWork() {
        val base = BaseballEngine.createDefaultState(random = Random(123))
        assertTrue(base.rivalName in GameCatalog.RIVAL_NAMES)
        assertEquals(63, base.rivalOvr)

        // Roll over Dec 30 night -> Jan 1 next year
        val yearEnd = base.copy(
            date = base.date.copy(year = 2026, month = 12, day = 30, timeSlot = "야간"),
            player = base.player.copy(leagueIdx = 4)
        )
        val adv = BaseballEngine.advanceTimeSlot(yearEnd, Random(55))
        assertEquals(2027, adv.state.date.year)
        assertEquals(1, adv.state.date.month)
        assertTrue(adv.state.rivalOvr in 65..66)

        // Legacy migration fills missing rival defaults
        val legacy = base.copy(rivalName = "", rivalOvr = 0)
        val migrated = SaveRepository.migrateToV2(legacy)
        assertEquals("김도윤", migrated.rivalName)
        assertEquals(63, migrated.rivalOvr)

        // National team status reflects medals
        assertTrue(BaseballEngine.getNationalTeamStatusLabel(base).contains("후보군"))
        assertTrue(BaseballEngine.getNationalTeamStatusLabel(base.copy(goldMedals = 1)).contains("상비군"))
        assertTrue(BaseballEngine.getNationalTeamStatusLabel(base.copy(goldMedals = 2)).contains("에이스"))
    }

    @Test
    fun newPlayerStartsWithZeroFansAndRandomHighSchool() {
        val schoolsSeen = mutableSetOf<String>()
        for (seed in 0..25) {
            val s = BaseballEngine.createDefaultState(random = Random(seed))
            assertEquals(0, s.fans)
            assertEquals("PLAYER", s.mode)
            assertTrue(s.almaMater in GameCatalog.HIGH_SCHOOL_ALL_TEAMS || GameCatalog.SCHOOLS.any { it.first == s.almaMater })
            assertEquals(s.almaMater, s.player.school)
            schoolsSeen.add(s.almaMater)
        }
        assertTrue("Expected random high school variety across seeds", schoolsSeen.size >= 4)

        // Migration must preserve 0 fans instead of forcing 1250
        val zeroFans = BaseballEngine.createDefaultState(random = Random(1)).copy(fans = 0)
        assertEquals(0, SaveRepository.migrateToV2(zeroFans).fans)
    }

    @Test
    fun agingCurveAndExtensionNegotiationWorkCorrectly() {
        val baseStats = mapOf(
            "speed" to 80,
            "power" to 80,
            "velocity" to 80,
            "stamina" to 80,
            "pitchStamina" to 80,
            "range" to 80,
            "contact" to 80,
            "control" to 80,
            "mental" to 70
        )
        val (aged40, drop40) = BaseballEngine.applyAgingCurve(baseStats, age = 40, hasPhysio = false)
        assertEquals(2, drop40)
        assertEquals(78, aged40["power"])
        assertEquals(77, aged40["speed"])
        assertEquals(71, aged40["mental"])

        val (aged51Physio, drop51) = BaseballEngine.applyAgingCurve(baseStats, age = 51, hasPhysio = true)
        assertEquals(3, drop51) // base 4 - physio 1
        assertEquals(77, aged51Physio["power"])

        // 52yo player maintaining KBO average OVR (70+) qualifies for extension
        val rawVeteran = BaseballEngine.createDefaultState(random = Random(10))
        val veteran = rawVeteran.copy(
            player = rawVeteran.player.copy(
                leagueIdx = 4, age = 52, salary = 200_000_000L
            ),
            stats = rawVeteran.stats.mapValues { 75 },
            equippedItems = emptyMap(),
            fans = 10_000
        )
        assertTrue(BaseballEngine.canNegotiateExtension(veteran))
        val (extended, ok) = BaseballEngine.negotiateContractExtension(veteran, "cut30", Random(1))
        assertTrue(ok)
        assertEquals(25_000, extended.fans)
        assertEquals(140_000_000L, extended.player.salary)
    }

    @Test
    fun hofInductionAndManagerModeProgressionWork() {
        val legend = BaseballEngine.createDefaultState(random = Random(5)).copy(
            careerStats = BaseballEngine.createDefaultState(random = Random(5)).careerStats.copy(
                hits = 1000, hr = 100, rbi = 400
            ),
            titles = listOf("2030 한국시리즈 우승"),
            goldMedals = 1,
            stats = BaseballEngine.createDefaultState(random = Random(5)).stats.mapValues { 80 },
            equippedItems = emptyMap()
        )
        assertTrue(BaseballEngine.calcHofInductionScore(legend) >= 300)

        val mgr = BaseballEngine.startManagerMode(legend)
        assertEquals("MANAGER", mgr.mode)
        assertTrue(mgr.hofInducted)
        assertEquals(64, mgr.managerProspectOvr)

        // Advance manager mode time slot -> revenue grows
        val night = mgr.copy(date = mgr.date.copy(timeSlot = "야간"))
        val adv = BaseballEngine.advanceTimeSlot(night, Random(2))
        assertTrue(adv.state.resources.money > night.resources.money)
    }

    @Test
    fun randomEnvironmentAndBuffApplyToEffectiveStats() {
        val raw = BaseballEngine.createDefaultState(random = Random(17))
        val rolled = BaseballEngine.rollRandomEnvironmentAndBuff(raw, Random(77))
        assertTrue(GameCatalog.WEATHERS_DB.any { it.name == rolled.weatherName && it.icon == rolled.weatherIcon })
        assertTrue(rolled.venue in GameCatalog.VENUES_DB)
        assertNotNull(rolled.activeBuffId)

        val buff = GameCatalog.RANDOM_BUFFS_DB.first()
        val unbuffed = raw.copy(
            equippedItems = emptyMap(),
            skills = emptyList(),
            stats = raw.stats.toMutableMap().apply { this[buff.statKey] = 50 },
            activeBuffId = null
        )
        val buffed = unbuffed.copy(activeBuffId = buff.id)
        assertEquals(50, BaseballEngine.getEffectiveStat(unbuffed, buff.statKey))
        assertEquals(50 + buff.delta, BaseballEngine.getEffectiveStat(buffed, buff.statKey))
    }

    @Test
    fun subStatsScoutingReportComputesEightBoundedValues() {
        val raw = BaseballEngine.createDefaultState(random = Random(31))
        val base = raw.copy(
            equippedItems = emptyMap(),
            skills = emptyList(),
            activeBuffId = null,
            stats = raw.stats.mapValues { 40 }
        )
        val low = BaseballEngine.computeSubStats(base)
        val high = BaseballEngine.computeSubStats(base.copy(stats = base.stats.mapValues { 85 }))

        val lowList = listOf(
            low.exitVelo, low.eyeDiscipline, low.fastballVelo, low.breakingBall,
            low.rangeFactor, low.armStrength, low.stealSense, low.clutchFocus
        )
        val highList = listOf(
            high.exitVelo, high.eyeDiscipline, high.fastballVelo, high.breakingBall,
            high.rangeFactor, high.armStrength, high.stealSense, high.clutchFocus
        )
        lowList.forEach { assertTrue("Expected bounded sub-stat 1..99, got $it", it in 1..99) }
        highList.forEach { assertTrue("Expected bounded sub-stat 1..99, got $it", it in 1..99) }
        lowList.zip(highList).forEach { (l, h) ->
            assertTrue("Expected higher base stats to raise sub-stat ($h vs $l)", h > l)
        }
    }

    @Test
    fun highSchoolAndCollegeNeverDemoteToFuturesWhileProStillToggles() {
        val rng = Random(91)
        val hs = BaseballEngine.createDefaultState(role = "batter", random = rng).let {
            it.copy(
                player = it.player.copy(leagueIdx = 0, worldLeagueId = "kr_hs"),
                isFuturesLeague = false,
                slumpScore = 3,
                battingOrder = 4
            )
        }
        val hsWeakBase = BaseballEngine.createInitialMatchSim(hs, rng)
        val hsWeakSim = hsWeakBase.copy(
            myScore = 1,
            oppScore = 6,
            hero = hsWeakBase.hero.copy(pa = 4, ab = 4, hits = 0, hr = 0, rbi = 0),
            finished = true
        )
        val (afterHsWeak, _) = BaseballEngine.finalizeMatch(hs, hsWeakSim, rng)
        assertFalse("High school player must NEVER demote to 2군/Futures", afterHsWeak.isFuturesLeague)

        val college = hs.copy(
            player = hs.player.copy(leagueIdx = 3, worldLeagueId = "kr_col", team = "연세대"),
            slumpScore = 3
        )
        val (afterColWeak, _) = BaseballEngine.finalizeMatch(college, hsWeakSim, rng)
        assertFalse("College player must NEVER demote to 2군/Futures", afterColWeak.isFuturesLeague)

        val pro = hs.copy(
            player = hs.player.copy(leagueIdx = 4, worldLeagueId = "kr_pro", team = "KIA 타이거즈"),
            slumpScore = 3
        )
        val proWeakBase = BaseballEngine.createInitialMatchSim(pro, rng)
        val proWeakSim = proWeakBase.copy(
            myScore = 1,
            oppScore = 6,
            hero = proWeakBase.hero.copy(pa = 4, ab = 4, hits = 0, hr = 0, rbi = 0),
            finished = true
        )
        val (demoted, _) = BaseballEngine.finalizeMatch(pro, proWeakSim, rng)
        assertTrue("Pro player should demote after 4th consecutive slump game", demoted.isFuturesLeague)

        val strongBase = BaseballEngine.createInitialMatchSim(demoted, rng)
        val strongSim = strongBase.copy(
            myScore = 7,
            oppScore = 2,
            hero = strongBase.hero.copy(pa = 4, ab = 4, hits = 3, hr = 1, rbi = 2),
            finished = true
        )
        val (calledUp, _) = BaseballEngine.finalizeMatch(demoted, strongSim, rng)
        assertFalse("Pro player should be called back up after strong game", calledUp.isFuturesLeague)
    }

    @Test
    fun migrateToV2NormalizesV14EnvironmentFields() {
        val raw = BaseballEngine.createDefaultState(random = Random(44)).copy(
            weatherName = "",
            weatherIcon = "",
            venue = "",
            activeBuffId = "non_existent_buff"
        )
        val migrated = SaveRepository.migrateToV2(raw)
        assertTrue(migrated.weatherName.isNotBlank())
        assertTrue(migrated.weatherIcon.isNotBlank())
        assertTrue(migrated.venue.isNotBlank())
        assertTrue(migrated.activeBuffId == null || GameCatalog.RANDOM_BUFFS_BY_ID.containsKey(migrated.activeBuffId))
    }

    @Test
    fun dynamicFanMilestoneLevelsUpAndAwardsBonus() {
        assertEquals(1_000, BaseballEngine.getFanGoalTarget(1))
        assertEquals(3_000, BaseballEngine.getFanGoalTarget(2))
        assertEquals(5_000, BaseballEngine.getFanGoalTarget(3))
        assertEquals(10_000, BaseballEngine.getFanGoalTarget(4))
        assertEquals(1_000_000, BaseballEngine.getFanGoalTarget(12))
        assertEquals(1_500_000, BaseballEngine.getFanGoalTarget(13))

        val base = BaseballEngine.createDefaultState(random = Random(51)).let {
            it.copy(
                fanGoalLevel = 1,
                fans = 3_200,
                resources = it.resources.copy(money = 10_000L, motivation = 50)
            )
        }
        val (updated, notice) = BaseballEngine.checkDynamicFanMilestone(base)
        assertEquals(3, updated.fanGoalLevel)
        assertNotNull(notice)
        val expectedBonus = (1_000L * 150L) + (3_000L * 150L)
        assertEquals(base.resources.money + expectedBonus, updated.resources.money)
        assertEquals(70, updated.resources.motivation)
    }

    @Test
    fun realisticFanGainScalesByLeagueAndRosterTier() {
        val hs = BaseballEngine.calcRealisticFanGain(leagueIdx = 0, isFutures = false, hits = 5, hr = 3, rbi = 8, so = 10)
        val univ = BaseballEngine.calcRealisticFanGain(leagueIdx = 3, isFutures = false, hits = 5, hr = 3, rbi = 8, so = 10)
        val kbo = BaseballEngine.calcRealisticFanGain(leagueIdx = 4, isFutures = false, hits = 3, hr = 1, rbi = 3)
        val npb = BaseballEngine.calcRealisticFanGain(leagueIdx = 5, isFutures = false, hits = 3, hr = 1, rbi = 3)
        val mlb = BaseballEngine.calcRealisticFanGain(leagueIdx = 7, isFutures = false, hits = 3, hr = 1, rbi = 3)
        val kboFutures = BaseballEngine.calcRealisticFanGain(leagueIdx = 4, isFutures = true, hits = 3, hr = 1, rbi = 3)

        assertTrue("HS gain must be capped at 18, got $hs", hs in 1..18)
        assertTrue("UNIV gain must be capped at 45, got $univ", univ in 1..45)
        assertTrue("Expected KBO < NPB < MLB ($kbo, $npb, $mlb)", kbo < npb && npb < mlb)
        assertTrue("Expected KBO futures < 1군 ($kboFutures vs $kbo)", kboFutures < kbo)
    }

    @Test
    fun seasonArchiveEntryBuildsAndPersistsOnYearRollover() {
        val empty = BaseballEngine.createDefaultState(random = Random(61))
        assertNull(BaseballEngine.buildSeasonArchiveEntry(empty))

        val played = empty.copy(
            seasonStats = empty.seasonStats.copy(
                games = 10, ab = 40, hits = 14, hr = 3, rbi = 9, ipOuts = 9, er = 2
            ),
            date = empty.date.copy(year = 2026, month = 12, day = 30, timeSlot = "야간")
        )
        val entry = BaseballEngine.buildSeasonArchiveEntry(played)
        assertNotNull(entry)
        assertEquals(2026, entry!!.year)
        assertEquals(".350", entry.avg)
        assertEquals("6.00", entry.era)

        val adv = BaseballEngine.advanceTimeSlot(played, Random(62))
        assertEquals(2027, adv.state.date.year)
        assertEquals(1, adv.state.careerArchive.size)
        assertEquals(2026, adv.state.careerArchive.first().year)
        assertEquals(14, adv.state.careerArchive.first().hits)
    }

    @Test
    fun migrateToV2NormalizesV15FanGoalLevel() {
        val archived = listOf(
            com.example.data.SeasonArchiveEntry(
                year = 2026,
                age = 17,
                leagueName = "고교야구",
                teamName = "서울고",
                games = 8,
                avg = ".320",
                hits = 8,
                hr = 2,
                rbi = 6,
                era = "0.00"
            )
        )
        val raw = BaseballEngine.createDefaultState(random = Random(71)).copy(
            fanGoalLevel = 0,
            careerArchive = archived
        )
        val migrated = SaveRepository.migrateToV2(raw)
        assertEquals(1, migrated.fanGoalLevel)
        assertEquals(archived, migrated.careerArchive)
    }

    @Test
    fun createDefaultStateAppliesRolledDraftStatsOneToOne() {
        val rolled = BaseballEngine.rollRealisticDraftStats(role = "batter", trait = "power", random = Random(99))
        val created = BaseballEngine.createDefaultState(
            name = "김드래프트",
            role = "batter",
            pos = "3B",
            school = "서울고",
            trait = "power",
            random = Random(100),
            initialStats = rolled
        )
        assertEquals(rolled["contact"], created.stats["contact"])
        assertEquals(rolled["power"], created.stats["power"])
        assertEquals(rolled["eye"], created.stats["eye"])
        assertEquals(rolled["speed"], created.stats["speed"])
        val avgStat = created.stats.values.average()
        assertTrue("Expected initial stat average in 30s, was $avgStat", avgStat in 28.0..41.0)
    }

    @Test
    fun calcNegotiationAcceptanceReflectsTermsAndCap() {
        val base = BaseballEngine.createDefaultState(random = Random(101)).copy(
            player = BaseballEngine.createDefaultState(random = Random(101)).player.copy(leagueIdx = 4, team = "KIA 타이거즈")
        )
        val offer = BaseballEngine.buildFreeAgentOffers(base, Random(102)).first()

        val lowIncentive = BaseballEngine.calcNegotiationAcceptance(
            state = base,
            offer = offer,
            contractYears = 2,
            requestedSalary = offer.salary,
            selectedClauses = emptyList(),
            agentExtraOption = false,
            incentiveTier = "low"
        )
        val highIncentive = BaseballEngine.calcNegotiationAcceptance(
            state = base,
            offer = offer,
            contractYears = 6,
            requestedSalary = (offer.salary * 1.25).toLong(),
            selectedClauses = listOf(GameCatalog.DETAILED_CONTRACT_CLAUSES.first().label),
            agentExtraOption = false,
            incentiveTier = "high"
        )
        val overCap = BaseballEngine.calcNegotiationAcceptance(
            state = base,
            offer = offer,
            contractYears = 4,
            requestedSalary = offer.salary * 10L,
            selectedClauses = emptyList(),
            agentExtraOption = false,
            incentiveTier = "std"
        )

        assertTrue(
            "Expected friendly terms (${lowIncentive.acceptProbPct}%) > demanding terms (${highIncentive.acceptProbPct}%)",
            lowIncentive.acceptProbPct > highIncentive.acceptProbPct
        )
        assertTrue("Expected over-cap prob <= 18%, got ${overCap.acceptProbPct}%", overCap.acceptProbPct <= 18)
    }

    @Test
    fun computeEffectiveStatsMapMatchesGetEffectiveStatAcrossAllKeys() {
        val base = BaseballEngine.createDefaultState(random = Random(103))
        val eqItem = GameCatalog.EQUIPMENT_DB.first()
        val buffed = base.copy(
            equippedItems = base.equippedItems + (eqItem.slot to eqItem.id),
            activeBuffId = GameCatalog.RANDOM_BUFFS_DB.first().id
        )
        val effMap = BaseballEngine.computeEffectiveStatsMap(buffed)
        GameCatalog.ALL_STAT_DEFINITIONS.forEach { def ->
            assertEquals(
                "Mismatch for stat key ${def.key}",
                BaseballEngine.getEffectiveStat(buffed, def.key),
                effMap[def.key]
            )
        }
    }

    @Test
    fun v18NationalTeamRankingAndOpsWarComputeCorrectly() {
        val rookie = BaseballEngine.createDefaultState(role = "batter", random = Random(201))
        val rookieRanking = BaseballEngine.computeNationalTeamRanking(rookie)
        assertEquals(180, GameCatalog.KOREAN_BATTER_POOL.size)
        val posPoolCount = GameCatalog.KOREAN_BATTER_POOL.count { it.pos == rookie.player.pos }
        assertEquals(posPoolCount + 1, rookieRanking.size)
        val rookieEntry = rookieRanking.first { it.isMe }
        assertTrue(rookieEntry.rank > 3)
        assertTrue(BaseballEngine.getNationalTeamSelectionStatus(rookie).contains("국대"))

        val superstar = rookie.copy(
            player = rookie.player.copy(leagueIdx = 7, team = "LA 다저스", worldLeagueId = "us_pro"),
            stats = rookie.stats.mapValues { 95 },
            seasonStats = rookie.seasonStats.copy(games = 30, pa = 120, ab = 100, hits = 38, doubles = 10, hr = 12, bb = 18)
        )
        val ops = BaseballEngine.calculatePlayerOPS(superstar)
        val war = BaseballEngine.calculatePlayerWAR(superstar)
        assertTrue("Expected superstar OPS > 1.100, got $ops", ops > 1.100)
        assertTrue("Expected superstar WAR > 4.0, got $war", war > 4.0)

        val starRanking = BaseballEngine.computeNationalTeamRanking(superstar)
        val starEntry = starRanking.first { it.isMe }
        assertTrue("Expected superstar rank <= 3, got ${starEntry.rank}", starEntry.rank <= 3)
        assertEquals("🇰🇷 국가대표(1B) 발탁!", BaseballEngine.getNationalTeamSelectionStatus(superstar))
    }

    @Test
    fun v18RealisticKoreaJapanUsaLeaguesNoCpblAndMigrationWork() {
        assertEquals(8, GameCatalog.LEAGUES.size)
        assertTrue("CPBL must be removed in v18", GameCatalog.LEAGUES.none { it.id == "CPBL" })

        val tracks = GameCatalog.WORLD_LEAGUE_ROADMAP
        assertEquals(9, tracks.size)
        assertEquals(3, tracks.count { it.country == "KR" })
        assertEquals(3, tracks.count { it.country == "JP" })
        assertEquals(3, tracks.count { it.country == "US" })

        val gamesById = tracks.associate { it.id to it.gamesPerSeason }
        assertEquals(30, gamesById["kr_hs"])
        assertEquals(28, gamesById["kr_col"])
        assertEquals(144, gamesById["kr_pro"])
        assertEquals(25, gamesById["jp_hs"])
        assertEquals(26, gamesById["jp_col"])
        assertEquals(143, gamesById["jp_pro"])
        assertEquals(30, gamesById["us_hs"])
        assertEquals(56, gamesById["us_col"])
        assertEquals(162, gamesById["us_pro"])

        val rookie = BaseballEngine.createDefaultState(role = "batter", random = Random(202))
        val (blockedState, blockedMsg) = BaseballEngine.moveToWorldLeague(rookie, "kr_pro", Random(203))
        assertEquals(rookie.player.leagueIdx, blockedState.player.leagueIdx)
        assertTrue(blockedMsg.contains("진출 조건 미달"))

        val star = rookie.copy(stats = rookie.stats.mapValues { 88 })
        val (jpHsState, jpHsMsg) = BaseballEngine.moveToWorldLeague(star, "jp_hs", Random(204))
        assertEquals("jp_hs", jpHsState.player.worldLeagueId)
        assertEquals(25, GameCatalog.resolveWorldLeagueTrack(jpHsState).gamesPerSeason)
        assertTrue(jpHsState.player.team in tracks.first { it.id == "jp_hs" }.teams)
        assertTrue(jpHsMsg.contains("25경기"))

        val (usColState, _) = BaseballEngine.moveToWorldLeague(star, "us_col", Random(205))
        assertEquals("us_col", usColState.player.worldLeagueId)
        assertEquals(56, GameCatalog.resolveWorldLeagueTrack(usColState).gamesPerSeason)
        assertTrue(usColState.teamStandings.all { it.teamName in tracks.first { t -> t.id == "us_col" }.teams })

        val (mlbState, mlbMsg) = BaseballEngine.moveToWorldLeague(star, "us_pro", Random(206))
        assertEquals(7, mlbState.player.leagueIdx)
        assertEquals("us_pro", mlbState.player.worldLeagueId)
        assertEquals(162, GameCatalog.resolveWorldLeagueTrack(mlbState).gamesPerSeason)
        assertTrue(mlbMsg.contains("162경기"))

        // Legacy v17 CPBL save (leagueIdx = 8) migrates cleanly to KBO 1군 (kr_pro)
        val legacyCpbl = rookie.copy(
            player = rookie.player.copy(leagueIdx = 8, team = "중신 브라더스", worldLeagueId = "")
        )
        val migrated = com.example.data.SaveRepository.migrateToV2(legacyCpbl)
        assertEquals(4, migrated.player.leagueIdx)
        assertEquals("kr_pro", migrated.player.worldLeagueId)
        assertTrue(migrated.player.team in GameCatalog.LEAGUES[4].teams)
    }

    @Test
    fun perTrainingLevelUsesExtremeRandomXpUpToLv20() {
        val rng = Random(301)
        val base = BaseballEngine.createDefaultState(role = "batter", random = rng)
        val statTr = com.example.data.TrainingOption(
            title = "티배팅 & 스윙 궤적 교정",
            desc = "컨택, 파워, 타구각도가 증가",
            stats = listOf("contact", "power", "launchAngle"),
            hpDelta = -10,
            lv = 1,
            prog = 0,
            reqXp = BaseballEngine.getRequiredTrainingXp(1)
        )
        val key = BaseballEngine.getTrainingKey(statTr)
        assertEquals(0, BaseballEngine.getTrainingLevelBonusPct(1))
        assertEquals(50, BaseballEngine.getTrainingLevelBonusPct(6))
        assertEquals(90, BaseballEngine.getTrainingLevelBonusPct(10))
        assertEquals(190, BaseballEngine.getTrainingLevelBonusPct(20))
        assertEquals(100, BaseballEngine.getRequiredTrainingXp(1))
        assertTrue(BaseballEngine.getRequiredTrainingXp(20) > BaseballEngine.getRequiredTrainingXp(10))

        var s = base.copy(
            date = base.date.copy(daysToNextMatch = 6),
            resources = base.resources.copy(hp = 100),
            currentTrainings = listOf(statTr, statTr, statTr, statTr)
        )
        // Training XP accumulates on non-fail runs
        val nonFailRng = Random(2)
        val out1 = BaseballEngine.executeTraining(s, 0, nonFailRng)
        s = out1.newState
        val xpAfter1 = s.trainingProgress[key] ?: 0
        assertEquals(1, s.trainingLevels[key])
        assertTrue("Expected non-negative XP $xpAfter1", xpAfter1 >= 0)

        // Verify level-up when reaching reqXp and cap at Lv.20
        val nearLv20 = s.copy(
            trainingLevels = s.trainingLevels + (key to 19),
            trainingProgress = s.trainingProgress + (key to (BaseballEngine.getRequiredTrainingXp(19) - 1)),
            date = s.date.copy(daysToNextMatch = 6),
            resources = s.resources.copy(hp = 100),
            currentTrainings = listOf(statTr.copy(lv = 19, prog = BaseballEngine.getRequiredTrainingXp(19) - 1, reqXp = BaseballEngine.getRequiredTrainingXp(19)))
        )
        val outLv20 = BaseballEngine.executeTraining(nearLv20, 0, Random(11))
        assertTrue(outLv20.multiplier in 1..5)
        assertEquals(20, outLv20.newState.trainingLevels[key])
        assertEquals(0, outLv20.newState.trainingProgress[key])
        assertTrue(outLv20.toast.contains("Lv.20"))

        // Repeating at Lv.20 stays capped at 20
        val atMax = outLv20.newState.copy(
            date = outLv20.newState.date.copy(daysToNextMatch = 6),
            resources = outLv20.newState.resources.copy(hp = 100),
            currentTrainings = listOf(statTr.copy(lv = 20, prog = 0, reqXp = BaseballEngine.getRequiredTrainingXp(20)))
        )
        val afterMax = BaseballEngine.executeTraining(atMax, 0, rng).newState
        assertEquals(20, afterMax.trainingLevels[key])
        assertEquals(0, afterMax.trainingProgress[key])
    }

    @Test
    fun v25ToV27RankingsSponsorAndAutoAwardsWorkCorrectly() {
        val base = BaseballEngine.createDefaultState(role = "batter", random = Random(401)).copy(
            stats = BaseballEngine.createDefaultState(role = "batter", random = Random(401)).stats.mapValues { 34 },
            seasonStats = com.example.data.PlayerSeasonStats(
                games = 12,
                pa = 48,
                ab = 40,
                hits = 16,
                doubles = 3,
                hr = 4,
                runs = 10,
                rbi = 12,
                bb = 6,
                sb = 4,
                wins = 4,
                saves = 1,
                holds = 2,
                ipOuts = 66,
                er = 5,
                runsAllowed = 6,
                hbpPit = 2,
                soPit = 26
            )
        )

        val batLeaders = BaseballEngine.buildLeagueBattingLeaders(base)
        assertTrue(batLeaders.any { it.isMe })
        assertEquals(1, batLeaders.first().rank)

        val pitLeaders = BaseballEngine.buildLeaguePitchingLeaders(base.copy(player = base.player.copy(role = "pitcher")))
        assertTrue(pitLeaders.any { it.isMe })
        assertEquals(1, pitLeaders.first().rank)

        // Draft rankings are determined strictly by current season stats (even with OVR in 30s)
        val draftBoard = BaseballEngine.buildDraftRankings(base)
        assertTrue(draftBoard.any { it.isMe })
        assertEquals(1, draftBoard.first { it.isMe }.rank)
        assertTrue(draftBoard.first().projectedGrade.isNotBlank())

        val highOvrNoStats = base.copy(
            stats = base.stats.mapValues { 95 },
            seasonStats = com.example.data.PlayerSeasonStats()
        )
        val noStatsRank = BaseballEngine.buildDraftRankings(highOvrNoStats).first { it.isMe }.rank
        assertTrue("Zero-stats player should drop behind active stat leaders, got rank $noStatsRank", noStatsRank > 1)

        val (sponsored, sponsorMsg) = BaseballEngine.claimSponsorMission(base)
        assertTrue(sponsored.sponsorMissionClaimed)
        assertTrue(sponsored.fans >= base.fans + 1200)
        assertTrue(sponsorMsg.isNotBlank())
        assertTrue(sponsored.newsArchive.any { it.category == "스폰서십" })

        val (allStarState, _) = BaseballEngine.runAllStarFanEvent(sponsored.copy(allStarFanVotes = 45_000))
        assertTrue(allStarState.allStarSelected)
        assertTrue(allStarState.allStarFanVotes >= 45_000)

        val (mentored, _) = BaseballEngine.runMentoringSession(allStarState.copy(resources = allStarState.resources.copy(hp = 50, condition = 40, motivation = 40), slumpScore = 3))
        assertEquals(0, mentored.slumpScore)
        assertEquals(100, mentored.resources.condition)
        assertEquals(100, mentored.resources.motivation)
        assertEquals(1, mentored.mentoringSessions)

        val (hsFuturesDenied, _) = BaseballEngine.toggleFuturesCallup(mentored)
        assertFalse(hsFuturesDenied.isFuturesLeague)

        val proMentored = mentored.copy(player = mentored.player.copy(leagueIdx = 4, worldLeagueId = "kr_pro"))
        val (futuresState, _) = BaseballEngine.toggleFuturesCallup(proMentored)
        assertTrue(futuresState.isFuturesLeague)

        val (reinforced, _) = BaseballEngine.reinforceRosterAndChemistry(futuresState)
        assertEquals(88, reinforced.teamChemistry)
        assertEquals(4, reinforced.rosterReinforcements.size)

        val (incState, _) = BaseballEngine.negotiateAgentClause(reinforced, "INCENTIVE")
        assertTrue(incState.incentiveActive)
        assertEquals(reinforced.player.salary + 30_000_000L, incState.player.salary)

        val (optState, _) = BaseballEngine.negotiateAgentClause(incState, "OPTOUT")
        assertTrue(optState.optOutUnlocked)

        val (rested, _) = BaseballEngine.restPitchingRotation(optState.copy(pitcherFatigue = 50, pitcherRestDays = 0))
        assertEquals(25, rested.pitcherFatigue)
        assertEquals(2, rested.pitcherRestDays)

        val (cycled, _) = BaseballEngine.cyclePitchingRole(rested)
        assertEquals("RP", cycled.pitchingRole)

        val (twoWay, _) = BaseballEngine.toggleTwoWayMode(cycled)
        assertTrue(twoWay.twoWayEnabled)

        // Auto awards & retired number from stats + fan votes with extreme +1 HOF score
        val eligibleRetired = twoWay.copy(
            player = twoWay.player.copy(role = "pitcher", leagueIdx = 4),
            allStarFanVotes = 45_000,
            careerStats = twoWay.careerStats.copy(wins = 105),
            seasonStats = twoWay.seasonStats.copy(wins = 12, ipOuts = 180, er = 30, soPit = 90)
        )
        val (synced, _) = BaseballEngine.syncAutoAwardsAndLegendStatus(eligibleRetired)
        assertTrue(synced.pitchingAwards.isNotEmpty())
        assertNotNull(synced.retiredNumberLabel)
        assertEquals(eligibleRetired.hofScore + 2, synced.hofScore)

        val highlight = BaseballEngine.buildSeasonHighlightText(synced)
        assertTrue(highlight.contains("THE ROOKIE"))

        val world = BaseballEngine.getSortedWorldRankings(synced)
        assertEquals(4, world.size)
    }

    @Test
    fun v28ToV30CareerExpMediaLeadersAndFranchiseSystemsWorkCorrectly() {
        val rng = Random(2828)
        val base = BaseballEngine.createDefaultState(role = "batter", random = rng).copy(
            stats = BaseballEngine.createDefaultState(role = "batter", random = rng).stats.mapValues { 72 },
            resources = BaseballEngine.createDefaultState(role = "batter", random = rng).resources.copy(hp = 90, money = 500_000_000L),
            seasonStats = com.example.data.PlayerSeasonStats(
                games = 12,
                pa = 48,
                ab = 40,
                hits = 15,
                doubles = 3,
                hr = 4,
                runs = 11,
                sb = 5,
                rbi = 12,
                bb = 6,
                wins = 4,
                saves = 2,
                holds = 3,
                ipOuts = 66,
                er = 6,
                runsAllowed = 7,
                hbpPit = 2,
                ha = 14,
                bbPit = 5,
                soPit = 26
            ),
            careerStats = com.example.data.PlayerSeasonStats(hits = 5, hr = 1, wins = 0, soPit = 0)
        )

        // Hardcore EXP scaling (0.15x) & level progression
        val (expGained, _) = BaseballEngine.gainHardcoreExp(base, 2000)
        assertTrue(expGained.careerLevel >= 2 || expGained.careerExp > base.careerExp)

        // Media interview updates publicOpinion, clubTrust, fans & news
        val (afterHumble, humbleMsg) = BaseballEngine.conductMediaInterview(expGained, "HUMBLE")
        assertEquals(expGained.mediaInterviewCount + 1, afterHumble.mediaInterviewCount)
        assertTrue(afterHumble.clubTrust > expGained.clubTrust)
        assertTrue(humbleMsg.contains("인터뷰"))

        val (afterBold, _) = BaseballEngine.conductMediaInterview(afterHumble, "BOLD")
        assertTrue(afterBold.fans > afterHumble.fans)

        // Rivalry derby & rehab
        val (afterDerby, derbyMsg) = BaseballEngine.playRivalryDerby(afterBold, rng)
        assertTrue(derbyMsg.contains("라이벌"))
        assertTrue(afterDerby.newsArchive.any { it.category == "라이벌전" })

        val injured = afterDerby.copy(injuryWeeks = 3, resources = afterDerby.resources.copy(hp = 40))
        val (rehabbed, rehabMsg) = BaseballEngine.rehabInjurySession(injured)
        assertEquals(2, rehabbed.injuryWeeks)
        assertTrue(rehabbed.resources.hp >= 48)
        assertTrue(rehabMsg.contains("재활"))

        // Exact batter & pitcher leaderboard fields
        val batLeaders = BaseballEngine.buildLeagueBattingLeaders(base)
        val meBat = batLeaders.first { it.isMe }
        assertEquals(15, meBat.hits)
        assertEquals(11, meBat.runs)
        assertEquals(12, meBat.rbi)
        assertEquals(5, meBat.sb)
        assertTrue(meBat.avg.isNotBlank())
        assertTrue(meBat.ops.isNotBlank())

        val pitLeaders = BaseballEngine.buildLeaguePitchingLeaders(base.copy(player = base.player.copy(role = "pitcher")))
        val mePit = pitLeaders.first { it.isMe }
        assertEquals(2, mePit.saves)
        assertEquals(3, mePit.holds)
        assertEquals(7, mePit.runsAllowed)
        assertEquals(2, mePit.saGu)
        assertTrue(mePit.ip.isNotBlank())

        // v28 one-time mission & hardcore achievement (+1 HOF extreme)
        val (mClaimed, _) = BaseballEngine.claimOneTimeMission(base, "M1")
        assertTrue("M1" in mClaimed.oneTimeMissionsClaimed)
        val (mAgain, _) = BaseballEngine.claimOneTimeMission(mClaimed, "M1")
        assertEquals(mClaimed.hofScore, mAgain.hofScore)

        val (achUnlocked, _) = BaseballEngine.unlockHardcoreAchievement(mClaimed, "A_CYCLE")
        assertTrue("A_CYCLE" in achUnlocked.unlockedAchievementIds)
        assertEquals(mClaimed.hofScore + 1, achUnlocked.hofScore)

        // v29 postseason, stadium, farm, HOF speech
        val (afterPs, psMsg) = BaseballEngine.playPostseasonSeriesGame(achUnlocked, rng)
        assertTrue(psMsg.isNotBlank())
        assertTrue(afterPs.postseasonWins + afterPs.postseasonLosses >= 1)

        val (afterStad, _) = BaseballEngine.runStadiumBusinessAction(afterPs, "STADIUM")
        assertEquals(2, afterStad.stadiumLevel)

        val (afterPick, _) = BaseballEngine.runFarmAndPickAction(afterStad, "TRADE_PICK")
        assertTrue(afterPick.draftPickTokens > afterStad.draftPickTokens)

        val (withSpeech, _) = BaseballEngine.generateHofInductionSpeech(afterPick)
        assertTrue(withSpeech.hofSpeechText.isNotBlank())
        assertTrue(withSpeech.careerMoments.isNotEmpty())

        // v30 front office, salary cap, youth academy, legends 20, multi-universe
        val (foActive, _) = BaseballEngine.activateFrontOfficeCareer(withSpeech, "GM")
        assertTrue(foActive.frontOfficeActive)
        val (foDrafted, _) = BaseballEngine.runFrontOfficeAction(foActive, "DRAFT")
        assertEquals(1, foDrafted.foRookiePicks.size)

        val (capped, _) = BaseballEngine.executeFaCompAndSalaryCap(foDrafted, "SIGN_BIG_FA")
        assertTrue(capped.currentPayrollMan > foDrafted.currentPayrollMan)

        val (foundedAcad, _) = BaseballEngine.runYouthAcademyAction(capped, "FOUND")
        assertTrue(foundedAcad.academyFounded)
        assertTrue(foundedAcad.academyDisciples.isNotEmpty())

        val cycledLeg = BaseballEngine.cycleLegend20Compare(foundedAcad, 1)
        assertEquals(1, cycledLeg.legends20Index)

        val (uniSwitched, _) = BaseballEngine.startMultiUniverseCareer(cycledLeg, "us_pro", rng)
        assertEquals("us_pro", uniSwitched.player.worldLeagueId)
    }

    @Test
    fun spontaneousPostMatchInterviewTriggersOnStrongPerformance() {
        val base = BaseballEngine.createDefaultState(
            name = "강민호",
            role = "batter",
            pos = "C",
            school = "부산고",
            trait = "CLUTCH",
            random = Random(123)
        )
        val greatSim = MatchSimState(
            myTeam = base.player.team,
            oppTeam = base.date.nextOpponent,
            myScore = 6,
            oppScore = 2,
            hero = com.example.data.HeroMatchState(
                pa = 4,
                ab = 4,
                hits = 3,
                hr = 1,
                rbi = 3,
                lastResult = "홈런"
            ),
            finished = true
        )
        val (afterGreat, settledSim) = MatchEngine.finalizeMatch(base, greatSim, Random(123))
        assertEquals(base.mediaInterviewCount + 1, afterGreat.mediaInterviewCount)
        assertTrue(afterGreat.publicOpinion > base.publicOpinion)
        assertTrue(afterGreat.newsArchive.any { it.category == "미디어" && it.title.contains("돌발 인터뷰") })
        assertTrue(!settledSim.postMatchInterviewMsg.isNullOrBlank())

        val quietSim = MatchSimState(
            myTeam = base.player.team,
            oppTeam = base.date.nextOpponent,
            myScore = 1,
            oppScore = 4,
            hero = com.example.data.HeroMatchState(pa = 4, ab = 4, hits = 0, hr = 0, rbi = 0),
            finished = true
        )
        val (afterQuiet, quietSettled) = MatchEngine.finalizeMatch(base, quietSim, Random(456))
        assertEquals(base.mediaInterviewCount, afterQuiet.mediaInterviewCount)
        assertEquals(null, quietSettled.postMatchInterviewMsg)
    }

    @Test
    fun goalsGrantExpOnlyWithoutDirectStatsOrCardsAndHellExpIsHard() {
        val rng = Random(999)
        val base = BaseballEngine.createDefaultState(role = "batter", random = rng).let {
            it.copy(
                missions = it.missions.map { m -> m.copy(current = m.target) },
                seasonStats = it.seasonStats.copy(wins = 4, games = 8, hits = 10, hr = 2, doubles = 2),
                careerStats = it.careerStats.copy(hits = 10, hr = 2, doubles = 2, games = 8, trains = 10)
            )
        }

        // 1.12x EXP curve checks
        assertEquals(1, BaseballEngine.getRequiredStatExp(1))
        assertTrue(BaseballEngine.getRequiredStatExp(30) > BaseballEngine.getRequiredStatExp(20))
        assertTrue(BaseballEngine.getRequiredTrainingXp(2) >= 300)
        val (afterHardExp, gainedHard) = BaseballEngine.gainHardcoreExp(base, 1000)
        assertEquals(80, gainedHard)
        assertEquals(3600, afterHardExp.careerNextExp)

        // Single mission claim grants EXP only (no direct stat increase, no skill card reward)
        val (afterMission, missionMsg) = BaseballEngine.claimMission(base, base.missions.first().id, rng)
        assertEquals(base.stats, afterMission.stats)
        assertEquals(base.skills, afterMission.skills)
        assertTrue(afterMission.careerExp > base.careerExp)
        assertTrue((afterMission.statExp["contact"] ?: 0) > (base.statExp["contact"] ?: 0))
        assertFalse(missionMsg.contains("스킬카드"))

        // Quest claim grants EXP only
        val quest = GameCatalog.QUESTS_DB.first { it.statKey == "hits" && it.target == 5 }
        assertFalse(quest.cardReward)
        val (afterQuest, _) = BaseballEngine.claimQuest(afterMission, quest, rng)
        assertEquals(afterMission.stats, afterQuest.stats)
        assertEquals(afterMission.skills, afterQuest.skills)
        assertTrue(afterQuest.careerExp > afterMission.careerExp)

        // Trophy unlock grants EXP only
        val (afterTrophy, _) = BaseballEngine.checkAndUnlockTrophy(afterQuest, "tr_hs_win")
        assertEquals(afterQuest.stats, afterTrophy.stats)
        assertEquals(afterQuest.skills, afterTrophy.skills)
        assertTrue(afterTrophy.careerExp > afterQuest.careerExp)

        // One-time mission & hardcore achievement grant EXP without direct stat mutation or fan boost
        val (afterOneTime, _) = BaseballEngine.claimOneTimeMission(afterTrophy, "M1")
        assertEquals(afterTrophy.stats, afterOneTime.stats)
        assertEquals(afterTrophy.fans, afterOneTime.fans)
        assertTrue(afterOneTime.careerExp > afterTrophy.careerExp)

        val (afterAch, _) = BaseballEngine.unlockHardcoreAchievement(afterOneTime, "A_CYCLE")
        assertEquals(afterOneTime.stats, afterAch.stats)
        assertEquals(afterOneTime.fans, afterAch.fans)

        // Claim-all grants EXP only (no direct stat increases, no skill cards)
        val freshReady = BaseballEngine.createDefaultState(role = "batter", random = rng).let {
            it.copy(
                missions = it.missions.map { m -> m.copy(current = m.target) },
                seasonStats = it.seasonStats.copy(wins = 4, games = 8, hits = 10),
                careerStats = it.careerStats.copy(hits = 10, games = 8)
            )
        }
        val (afterAll, _) = BaseballEngine.claimAllGoals(freshReady, rng)
        assertEquals(freshReady.stats, afterAll.stats)
        assertEquals(freshReady.skills, afterAll.skills)
        assertTrue(afterAll.careerExp > freshReady.careerExp)
    }

    @Test
    fun yearlyStatGrowthTracksRolloverAndRoundTripsMoshi() {
        val rng = Random(202607)
        val initial = BaseballEngine.createDefaultState(role = "batter", random = rng)
        assertEquals(initial.stats, initial.yearStartStats)
        assertTrue(initial.yearlyStatHistory.isEmpty())

        val startContact = initial.stats["contact"] ?: 30
        val startPower = initial.stats["power"] ?: 30
        val trainedIn2026 = initial.copy(
            date = initial.date.copy(year = 2026, month = 12, day = 30, timeSlot = "야간"),
            stats = initial.stats.toMutableMap().apply {
                put("contact", startContact + 4)
                put("power", startPower + 2)
            }
        )

        val outcome = BaseballEngine.advanceTimeSlot(trainedIn2026, rng)
        val rolled = outcome.state
        assertEquals(2027, rolled.date.year)
        assertEquals(1, rolled.date.month)
        assertEquals(1, rolled.date.day)
        assertEquals(1, rolled.yearlyStatHistory.size)

        val snapshot2026 = rolled.yearlyStatHistory.first()
        assertEquals(2026, snapshot2026.year)
        assertEquals(4, snapshot2026.gains["contact"])
        assertEquals(2, snapshot2026.gains["power"])
        assertEquals(rolled.stats, rolled.yearStartStats)

        val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        val adapter = moshi.adapter(GameState::class.java)
        val json = adapter.toJson(rolled)
        val decoded = adapter.fromJson(json)
        assertNotNull(decoded)
        assertEquals(rolled.yearStartStats, decoded!!.yearStartStats)
        assertEquals(rolled.yearlyStatHistory, decoded.yearlyStatHistory)
    }

    @Test
    fun matchEngineAnchorsOpponentOvrAndReflectsPlayerVsOpponentAbilityGap() {
        val rng = Random(202612)
        val baseHsBatter = BaseballEngine.createDefaultState(role = "batter", random = rng).let {
            it.copy(
                player = it.player.copy(leagueIdx = 0),
                stats = it.stats.mapValues { 32 }
            )
        }
        val eliteHsBatter = baseHsBatter.copy(
            stats = baseHsBatter.stats.mapValues { 85 }
        )

        val simWeak = MatchEngine.createInitialMatchSim(baseHsBatter, Random(10))
        val simStrong = MatchEngine.createInitialMatchSim(eliteHsBatter, Random(10))
        assertTrue(
            "HS opponent OVR must stay anchored near league baseline (34..43), got ${simWeak.oppTeamOvr}",
            simWeak.oppTeamOvr in 34..43
        )
        assertTrue(
            "Elite HS batter must still face HS-level opponent OVR (34..43), got ${simStrong.oppTeamOvr}",
            simStrong.oppTeamOvr in 34..43
        )

        val lowEff = mapOf("contact" to 32, "power" to 30, "eye" to 32, "clutch" to 30)
        val highEff = mapOf("contact" to 82, "power" to 80, "eye" to 78, "clutch" to 76)
        val batVsAce = MatchEngine.computeBatterMatchupProbs(lowEff, oppPitcherVel = 74, oppPitcherCtrl = 72)
        val batDominant = MatchEngine.computeBatterMatchupProbs(highEff, oppPitcherVel = 42, oppPitcherCtrl = 40)
        assertTrue(batDominant.delta > 0.0 && batVsAce.delta < 0.0)
        assertTrue(batDominant.hitProb > batVsAce.hitProb)
        assertTrue(batDominant.hrProb > batVsAce.hrProb)
        assertTrue(batDominant.bbProb > batVsAce.bbProb)
        assertTrue(batDominant.kProb < batVsAce.kProb)

        val weakPit = mapOf("velocity" to 34, "control" to 32, "kRate" to 32, "movement" to 32, "hrSuppress" to 32)
        val acePit = mapOf("velocity" to 84, "control" to 82, "kRate" to 80, "movement" to 78, "hrSuppress" to 78)
        val pitTrailing = MatchEngine.computePitcherMatchupProbs(weakPit, oppTeamOvr = 75)
        val pitDominant = MatchEngine.computePitcherMatchupProbs(acePit, oppTeamOvr = 45)
        assertTrue(pitDominant.delta > 0.0 && pitTrailing.delta < 0.0)
        assertTrue(pitDominant.kProb > pitTrailing.kProb)
        assertTrue(pitDominant.hitProb < pitTrailing.hitProb)
        assertTrue(pitDominant.bbProb < pitTrailing.bbProb)
        assertTrue(pitDominant.hrProb < pitTrailing.hrProb)
    }

    @Test
    fun injuryBlocksTrainingAndAutoSkipsRehabToNextSchedule() {
        val rng = Random(202616)
        val injured = BaseballEngine.createDefaultState(role = "batter", random = rng).let {
            it.copy(
                injuryWeeks = 3,
                resources = it.resources.copy(hp = 45, condition = 40),
                date = it.date.copy(month = 4, day = 5, timeSlot = "주간", daysToNextMatch = 4)
            )
        }

        val trainAttempt = BaseballEngine.executeTraining(injured, 0, rng)
        assertEquals(injured, trainAttempt.newState)
        assertTrue(trainAttempt.toast.contains("재활"))

        val facilityAttempt = BaseballEngine.runCoreFacilityTraining(injured, "batting", rng)
        assertEquals(injured, facilityAttempt.newState)

        val (jobAttempt, _) = BaseballEngine.runPartTimeJob(injured, "pt1")
        assertEquals(injured, jobAttempt)

        val skipped = BaseballEngine.skipInjuryRehabPeriod(injured, rng)
        assertEquals(0, skipped.newState.injuryWeeks)
        assertTrue("Post-rehab must resume on upcoming schedule (>0 days), got ${skipped.newState.date.daysToNextMatch}", skipped.newState.date.daysToNextMatch > 0)
        assertEquals(skipped.newState.resources.maxHp, skipped.newState.resources.hp)
        assertTrue(skipped.toast.contains("건너뛰"))

        val postRehabTrain = BaseballEngine.executeTraining(skipped.newState, 0, rng)
        assertEquals(skipped.newState.seasonStats.trains + 1, postRehabTrain.newState.seasonStats.trains)

        val upcoming = BaseballEngine.getUpcomingLeagueSchedule(skipped.newState, count = 5)
        assertEquals(5, upcoming.size)
        assertTrue(upcoming.first().isNextMatch)
    }

    @Test
    fun claimAllGoalsIncludesOneTimeMissionsAndHardcoreAchievements() {
        val rng = Random(202620)
        val base = BaseballEngine.createDefaultState(role = "batter", random = rng)
        val ready = base.copy(
            missions = base.missions.map { it.copy(claimed = true) },
            trophies = base.trophies.map { it.copy(unlocked = true) },
            claimedQuestIds = (GameCatalog.QUESTS_DB + base.bonusQuests).map { it.id }.toList(),
            seasonStats = base.seasonStats.copy(hits = 4, hr = 1, doubles = 1),
            careerStats = base.careerStats.copy(hits = 4, hr = 1, doubles = 1)
        )

        val alert = BaseballEngine.getGoalAlertStatus(ready)
        assertTrue("Expected oneTimeOrHardcore alert to be true", alert.oneTimeOrHardcore)
        assertTrue("Expected overall goal alert to be true", alert.any)

        val (claimed, msg) = BaseballEngine.claimAllGoals(ready, rng)
        assertTrue(claimed.oneTimeMissionsClaimed.contains("M1"))
        assertTrue(claimed.oneTimeMissionsClaimed.contains("M2"))
        assertTrue(claimed.unlockedAchievementIds.contains("A_CYCLE"))
        assertTrue(claimed.careerExp > ready.careerExp)
        assertTrue(claimed.hofScore >= ready.hofScore + 1)
        assertEquals("Claiming all goals must NOT directly mutate player stats", ready.stats, claimed.stats)
        assertTrue(msg.contains("일괄 수령 완료"))

        val alertAfter = BaseballEngine.getGoalAlertStatus(claimed)
        assertFalse(alertAfter.oneTimeOrHardcore)
    }

    @Test
    fun motivationAndConditionFluctuateBidirectionallyAndAffectMatchProbs() {
        val effBat = mapOf("contact" to 65, "power" to 60, "eye" to 58, "clutch" to 55)
        val lowForm = MatchEngine.computeFormBonus(condition = 18, motivation = 18)
        val highForm = MatchEngine.computeFormBonus(condition = 96, motivation = 96)
        assertTrue(lowForm < 0.0 && highForm > 0.0)

        val batLow = MatchEngine.computeBatterMatchupProbs(effBat, oppPitcherVel = 60, oppPitcherCtrl = 60, formBonus = lowForm)
        val batHigh = MatchEngine.computeBatterMatchupProbs(effBat, oppPitcherVel = 60, oppPitcherCtrl = 60, formBonus = highForm)
        assertTrue(batHigh.hitProb > batLow.hitProb)
        assertTrue(batHigh.hrProb > batLow.hrProb)
        assertTrue(batHigh.bbProb > batLow.bbProb)
        assertTrue(batHigh.kProb < batLow.kProb)

        val effPit = mapOf("velocity" to 68, "control" to 64, "kRate" to 65, "movement" to 62, "hrSuppress" to 60)
        val pitLow = MatchEngine.computePitcherMatchupProbs(effPit, oppTeamOvr = 60, formBonus = lowForm)
        val pitHigh = MatchEngine.computePitcherMatchupProbs(effPit, oppTeamOvr = 60, formBonus = highForm)
        assertTrue(pitHigh.kProb > pitLow.kProb)
        assertTrue(pitHigh.hitProb < pitLow.hitProb)
        assertTrue(pitHigh.bbProb < pitLow.bbProb)

        // Post-match strong performance vs weak performance
        val base = BaseballEngine.createDefaultState(role = "batter", random = Random(77)).let {
            it.copy(
                resources = it.resources.copy(condition = 60, motivation = 60),
                date = it.date.copy(daysToNextMatch = 0)
            )
        }
        val winSim = MatchEngine.createInitialMatchSim(base, Random(1)).copy(
            myScore = 6,
            oppScore = 2,
            hero = HeroMatchState(ab = 4, hits = 3, hr = 1, rbi = 3),
            finished = true
        )
        val afterWin = MatchEngine.finalizeMatch(base, winSim, Random(1)).first
        assertTrue(afterWin.resources.motivation > base.resources.motivation)
        assertTrue(afterWin.resources.condition >= base.resources.condition)

        val lossSim = MatchEngine.createInitialMatchSim(base, Random(2)).copy(
            myScore = 1,
            oppScore = 7,
            hero = HeroMatchState(ab = 4, hits = 0, walks = 0, soBat = 3),
            finished = true
        )
        val afterLoss = MatchEngine.finalizeMatch(base, lossSim, Random(2)).first
        assertTrue(afterLoss.resources.motivation < base.resources.motivation)
        assertTrue(afterLoss.resources.condition < base.resources.condition)

        // Daily advanceTimeSlot fluctuates condition & motivation over several days
        var rolling = base.copy(date = base.date.copy(month = 5, day = 1, timeSlot = "야간"))
        val observedConds = mutableSetOf(rolling.resources.condition)
        val observedMots = mutableSetOf(rolling.resources.motivation)
        val rollRng = Random(999)
        repeat(12) {
            rolling = BaseballEngine.advanceTimeSlot(rolling, rollRng).state
            observedConds.add(rolling.resources.condition)
            observedMots.add(rolling.resources.motivation)
        }
        assertTrue("Condition should fluctuate across days", observedConds.size >= 3)
        assertTrue("Motivation should fluctuate across days", observedMots.size >= 2)
    }

    @Test
    fun autoTrainRecoverRuleTriggersBeforeMatchDay() {
        val base = BaseballEngine.createDefaultState(role = "batter", random = Random(123))
        val dayBeforeMatch = base.copy(
            date = base.date.copy(daysToNextMatch = 1),
            resources = base.resources.copy(hp = base.resources.maxHp)
        )
        assertTrue(BaseballEngine.shouldAutoTrainRecover(dayBeforeMatch))

        val lowHp = base.copy(
            date = base.date.copy(daysToNextMatch = 3),
            resources = base.resources.copy(hp = 18)
        )
        assertTrue(BaseballEngine.shouldAutoTrainRecover(lowHp))

        val normalDay = base.copy(
            date = base.date.copy(daysToNextMatch = 2),
            resources = base.resources.copy(hp = base.resources.maxHp)
        )
        assertFalse(BaseballEngine.shouldAutoTrainRecover(normalDay))
    }

    @Test
    fun pitchDeliveryAndCourseMatchCountControlAndSpeedForTriples() {
        val rng30 = Random(101)
        var strikesOrZoneOn30 = 0
        var fastballsOn30 = 0
        repeat(200) {
            val d = MatchEngine.selectPitchDelivery(
                pitcherVel = 70,
                pitcherCtrl = 80,
                pitcherBreak = 70,
                pitchesKnown = listOf("포심", "슬라이더", "커브", "체인지업"),
                balls = 3,
                strikes = 0,
                random = rng30
            )
            if (d.inZone) strikesOrZoneOn30++
            if (d.pitchType == "포심") fastballsOn30++
        }
        assertTrue("3-0 count should heavily favor strikes ($strikesOrZoneOn30/200)", strikesOrZoneOn30 > 130)
        assertTrue("3-0 count should throw fastballs ($fastballsOn30/200)", fastballsOn30 > 150)

        val rng02 = Random(202)
        var breakingOrChaseOn02 = 0
        repeat(200) {
            val d = MatchEngine.selectPitchDelivery(
                pitcherVel = 70,
                pitcherCtrl = 75,
                pitcherBreak = 80,
                pitchesKnown = listOf("포심", "슬라이더", "커브", "스플리터"),
                balls = 0,
                strikes = 2,
                random = rng02
            )
            if (d.pitchType != "포심" || !d.inZone) breakingOrChaseOn02++
        }
        assertTrue("0-2 count should favor breaking/chase pitches ($breakingOrChaseOn02/200)", breakingOrChaseOn02 > 130)

        // Low control pitcher throws significantly more center mistakes (zoneIdx == 4) than high control pitcher
        val rngMistake = Random(303)
        var wildMistakes = 0
        var aceMistakes = 0
        repeat(400) {
            val wild = MatchEngine.selectPitchDelivery(60, 32, 50, listOf("포심", "슬라이더"), balls = 1, strikes = 1, random = rngMistake)
            val ace = MatchEngine.selectPitchDelivery(60, 92, 50, listOf("포심", "슬라이더"), balls = 1, strikes = 1, random = rngMistake)
            if (wild.isMistake) wildMistakes++
            if (ace.isMistake) aceMistakes++
        }
        assertTrue("Wild pitcher ($wildMistakes) must throw more mistakes than ace ($aceMistakes)", wildMistakes > aceMistakes)

        // Triples finalize into seasonStats.triples and achieved-only gameLog summary ("3루타 1", never "13루타")
        val base = BaseballEngine.createDefaultState(role = "batter", random = Random(404))
        val tripleSim = MatchEngine.createInitialMatchSim(base, Random(404)).copy(
            myScore = 4,
            oppScore = 2,
            hero = HeroMatchState(pa = 4, ab = 4, hits = 2, triples = 1, rbi = 2, sb = 1),
            finished = true
        )
        val (afterTriple, finalizedSim) = MatchEngine.finalizeMatch(base, tripleSim, Random(404))
        assertEquals(base.seasonStats.triples + 1, afterTriple.seasonStats.triples)
        assertEquals(base.careerStats.triples + 1, afterTriple.careerStats.triples)
        assertEquals(base.seasonStats.sb + 1, afterTriple.seasonStats.sb)
        assertEquals(base.careerStats.sb + 1, afterTriple.careerStats.sb)
        val summary = afterTriple.gameLogs.first().summary
        assertTrue("Expected '3루타 1' in '$summary'", summary.contains("3루타 1"))
        assertTrue("Expected '1도루' in '$summary'", summary.contains("1도루"))
        assertFalse("Must not contain '13루타' bug in '$summary'", summary.contains("13루타"))
        assertFalse("Must omit unachieved 0HR in '$summary'", summary.contains("0홈런"))
        assertEquals(summary, finalizedSim.summaryStr)
    }

    @Test
    fun matchSimulationProducesRealisticBaseballDistributionAndTriples() {
        val rng = Random(20261216)
        val template = BaseballEngine.createDefaultState(role = "batter", random = rng).let { st ->
            st.copy(
                player = st.player.copy(leagueIdx = 4, team = "KIA 타이거즈"),
                stats = st.stats.mapValues { 64 },
                resources = st.resources.copy(condition = 70, motivation = 70),
                skills = emptyList(),
                equippedItems = emptyMap()
            )
        }

        var totalPa = 0
        var totalAb = 0
        var totalHits = 0
        var totalDoubles = 0
        var totalTriples = 0
        var totalHr = 0
        var totalBb = 0
        var totalSo = 0

        // Simulate 700 matches (~3000+ hero PAs) with balanced ~64 OVR vs ~65 opp pitching
        repeat(700) {
            var sim = MatchEngine.createInitialMatchSim(template, rng).copy(
                oppTeamOvr = 65,
                oppPitcherVel = 65,
                oppPitcherCtrl = 65
            )
            var guard = 0
            while (!sim.finished && guard < 600) {
                sim = MatchEngine.stepMatchSimulation(template, sim, rng)
                guard++
            }
            totalPa += sim.hero.pa
            totalAb += sim.hero.ab
            totalHits += sim.hero.hits
            totalDoubles += sim.hero.doubles
            totalTriples += sim.hero.triples
            totalHr += sim.hero.hr
            totalBb += sim.hero.walks
            totalSo += sim.hero.soBat
        }

        assertTrue("Expected > 2000 PAs, got $totalPa", totalPa > 2000)
        val bbRate = totalBb.toDouble() / totalPa
        val kRate = totalSo.toDouble() / totalPa
        val avg = totalHits.toDouble() / totalAb
        val singles = totalHits - totalDoubles - totalTriples - totalHr

        assertTrue("Realistic BB% expected in 0.05..0.14, got $bbRate", bbRate in 0.05..0.14)
        assertTrue("Realistic K% expected in 0.13..0.28, got $kRate", kRate in 0.13..0.28)
        assertTrue("Realistic BA expected in 0.21..0.34, got $avg", avg in 0.21..0.34)
        assertTrue("Expected doubles > 0, got $totalDoubles", totalDoubles > 0)
        assertTrue("Expected triples > 0, got $totalTriples", totalTriples > 0)
        assertTrue("Expected HRs > 0, got $totalHr", totalHr > 0)
        assertTrue(
            "Hit hierarchy singles($singles) > doubles($totalDoubles) > hr($totalHr) >= triples($totalTriples) or realistic extra-base order",
            singles > totalDoubles && totalDoubles > totalTriples && totalHr > totalTriples
        )
    }

    @Test
    fun pitchByPitchSimulationProducesRealisticRatesAndUpdatesTelemetry() {
        val rng = Random(98765)
        val template = BaseballEngine.createDefaultState(role = "batter", random = rng).let { st ->
            st.copy(
                player = st.player.copy(leagueIdx = 4, team = "KIA 타이거즈"),
                stats = st.stats.mapValues { 65 },
                resources = st.resources.copy(condition = 70, motivation = 70),
                skills = emptyList(),
                equippedItems = emptyMap()
            )
        }

        var totalPa = 0
        var totalAb = 0
        var totalHits = 0
        var totalBb = 0
        var totalSo = 0
        val observedZones = mutableSetOf<Int>()
        val observedPitches = mutableSetOf<String>()

        repeat(180) {
            var sim = MatchEngine.createInitialMatchSim(template, rng).copy(
                oppTeamOvr = 65,
                oppPitcherVel = 65,
                oppPitcherCtrl = 65
            )
            var guard = 0
            while (!sim.finished && guard < 2500) {
                sim = MatchEngine.stepPitchSimulation(template, sim, rng)
                observedZones.add(sim.lastPitchZoneIdx)
                observedPitches.add(sim.lastPitchType)
                guard++
            }
            assertTrue(sim.finished)
            totalPa += sim.hero.pa
            totalAb += sim.hero.ab
            totalHits += sim.hero.hits
            totalBb += sim.hero.walks
            totalSo += sim.hero.soBat
        }

        val bbRate = totalBb.toDouble() / totalPa
        val kRate = totalSo.toDouble() / totalPa
        val avg = totalHits.toDouble() / totalAb
        assertTrue("Pitch-by-pitch BB% expected in 0.04..0.16, got $bbRate", bbRate in 0.04..0.16)
        assertTrue("Pitch-by-pitch K% expected in 0.12..0.32, got $kRate", kRate in 0.12..0.32)
        assertTrue("Pitch-by-pitch BA expected in 0.19..0.36, got $avg", avg in 0.19..0.36)
        assertTrue("Multiple zones should be sampled: $observedZones", observedZones.size >= 6)
        assertTrue("Multiple pitch types should be thrown: $observedPitches", observedPitches.size >= 3)
    }

    @Test
    fun monthlyBuffPersistsAcrossDaysAndStolenBasesSimulateForBatters() {
        val rng = Random(202604)
        var s = BaseballEngine.createDefaultState(role = "batter", random = rng).let { st ->
            st.copy(
                date = st.date.copy(month = 4, day = 1, timeSlot = "주간", daysToNextMatch = 40),
                activeBuffId = GameCatalog.RANDOM_BUFFS_DB.first().id,
                activeBuffMonthsLeft = 1,
                stats = st.stats + ("speed" to 85),
                resources = st.resources.copy(hp = 100)
            )
        }
        val initialBuffId = s.activeBuffId
        // Advance 20 slots (10 days) within April — buff must persist unchanged
        repeat(20) {
            s = BaseballEngine.advanceTimeSlot(s, rng).state
            assertEquals(4, s.date.month)
            assertEquals("Buff must persist during the same month", initialBuffId, s.activeBuffId)
        }

        // Fast-forward to month change (April -> May): decrements monthsLeft and re-rolls when 0
        s = s.copy(date = s.date.copy(month = 4, day = 30, timeSlot = "야간", daysToNextMatch = 20), activeBuffMonthsLeft = 1)
        s = BaseballEngine.advanceTimeSlot(s, rng).state
        assertEquals(5, s.date.month)
        assertTrue("Months left after reroll must be >= 1", s.activeBuffMonthsLeft >= 1)
        assertTrue("Active buff id must remain valid", !s.activeBuffId.isNullOrBlank())
    }

    @Test
    fun statExpCurveStartsAtOneAndMultipliesBy112WithOver100EffectiveStats() {
        assertEquals(1, BaseballEngine.getRequiredStatExp(1))
        assertEquals(kotlin.math.round(Math.pow(1.12, 1.0)).toInt(), BaseballEngine.getRequiredStatExp(2))
        assertEquals(kotlin.math.round(Math.pow(1.12, 19.0)).toInt(), BaseballEngine.getRequiredStatExp(20))
        assertEquals(kotlin.math.round(Math.pow(1.12, 49.0)).toInt(), BaseballEngine.getRequiredStatExp(50))
        assertEquals(kotlin.math.round(Math.pow(1.12, 99.0)).toInt(), BaseballEngine.getRequiredStatExp(100))

        // Base stat caps at 100 even with huge EXP gain
        val baseMap = mutableMapOf("contact" to 99)
        val expMap = mutableMapOf("contact" to 0)
        BaseballEngine.applyStatExp(baseMap, expMap, "contact", 500_000)
        assertEquals(100, baseMap["contact"])

        // Equipped items + skill card push effective stat above 100 without clamping
        val batItem = GameCatalog.EQUIPMENT_DB.first { it.slot == "배트" && (it.bonus["contact"] ?: 0) > 0 }
        val baseState = BaseballEngine.createDefaultState(role = "batter", random = Random(99))
        val boosted = baseState.copy(
            stats = baseState.stats.mapValues { 100 },
            equippedItems = mapOf("배트" to batItem.id),
            skills = listOf(
                com.example.data.OwnedSkill(
                    uid = "sk_test_1",
                    id = "sk_test_1",
                    name = "초집중 타격",
                    grade = "SS",
                    stat = "contact",
                    value = 20,
                    type = "action",
                    condition = "상시",
                    equipped = true
                )
            )
        )
        val effContact = BaseballEngine.getEffectiveStat(boosted, "contact")
        val effMapContact = BaseballEngine.computeEffectiveStatsMap(boosted)["contact"] ?: 0
        assertEquals(effContact, effMapContact)
        assertTrue("Expected effective contact > 100 with equipment & skill, got $effContact", effContact > 100)
        assertTrue("Expected OVR >= 100 with maxed base + bonus, got ${BaseballEngine.calculateOVR(boosted)}", BaseballEngine.calculateOVR(boosted) >= 100)
    }

    @Test
    fun allStarFanVoteRankingsSupportEveryPosition() {
        val state = BaseballEngine.createDefaultState(role = "batter", random = Random(77)).copy(
            player = BaseballEngine.createDefaultState(role = "batter", random = Random(77)).player.copy(
                leagueIdx = 4,
                pos = "SS"
            ),
            allStarFanVotes = 120_000
        )
        val allPositions = listOf("SP", "RP", "CP", "C", "1B", "2B", "3B", "SS", "LF", "CF", "RF", "DH")
        allPositions.forEach { pos ->
            val list = BaseballEngine.buildAllStarFanVoteRankings(state, positionFilter = pos)
            assertTrue("Expected non-empty fan vote ranking for $pos", list.isNotEmpty())
            assertTrue("All entries should match $pos", list.all { it.pos == pos })
            assertEquals((1..list.size).toList(), list.map { it.rank })
        }
        val ssList = BaseballEngine.buildAllStarFanVoteRankings(state, positionFilter = "SS")
        assertTrue("Hero should appear in SS fan vote list", ssList.any { it.isMe })
    }

    @Test
    fun matchupMultiplierNormalizationAnd120GameBalance() {
        // Multiplier bounds: 0.65 .. 1.45, equal stats -> 1.0
        assertEquals(1.0, MatchEngine.computeMatchupMultiplier(70.0, 70.0), 1e-9)
        assertEquals(0.65, MatchEngine.computeMatchupMultiplier(10.0, 120.0), 1e-9)
        assertEquals(1.45, MatchEngine.computeMatchupMultiplier(150.0, 20.0), 1e-9)

        // Normalization guarantees sum == 1.0
        val np = MatchEngine.normalizeOutcomeProbs(0.2, 0.3, 0.1, 0.5, 0.6)
        assertEquals(1.0, np.sum, 1e-9)
        val pp = MatchEngine.normalizePitchOutcomeProbs(0.4, 0.8, 0.3)
        assertEquals(1.0, pp.sum, 1e-9)
        val ss = MatchEngine.normalizeStrikeSplit(0.5, 0.4, 0.2)
        assertEquals(1.0, ss.sum, 1e-9)

        val batChecks = listOf(30, 60, 85, 115)
        batChecks.forEach { statVal ->
            val eff = GameCatalog.ALL_STAT_DEFINITIONS.associate { it.key to statVal }
            val bp = MatchEngine.computeBatterMatchupProbs(eff, oppPitcherVel = 65, oppPitcherCtrl = 65)
            assertEquals(1.0, bp.bbProb + bp.kProb + bp.hrProb + bp.hitProb + bp.outProb, 1e-9)
            assertTrue(bp.matchupMultiplier in 0.65..1.45)
            val pr = MatchEngine.computePitcherMatchupProbs(eff, oppTeamOvr = 65)
            assertEquals(1.0, pr.bbProb + pr.kProb + pr.hrProb + pr.hitProb + pr.outProb, 1e-9)
            assertTrue(pr.matchupMultiplier in 0.65..1.45)
        }

        // Run 120-game simulations for average, elite (100+), and pitcher profiles
        fun runBatterSeason(statVal: Int, leagueIdx: Int, seed: Int): Triple<Double, Int, Int> {
            val rng = Random(seed)
            var state = BaseballEngine.createDefaultState(role = "batter", random = rng)
            state = state.copy(
                player = state.player.copy(leagueIdx = leagueIdx),
                stats = state.stats.mapValues { statVal },
                resources = state.resources.copy(hp = 100, condition = 65, motivation = 65)
            )
            var ab = 0
            var hits = 0
            var hr = 0
            repeat(120) {
                var sim = MatchEngine.createInitialMatchSim(state, rng)
                var guard = 0
                while (!sim.finished && guard++ < 400) {
                    sim = MatchEngine.stepMatchSimulation(state, sim, rng)
                }
                ab += sim.hero.ab
                hits += sim.hero.hits
                hr += sim.hero.hr
            }
            val avg = if (ab > 0) hits.toDouble() / ab else 0.0
            return Triple(avg, hr, ab)
        }

        val (avgAvg, avgHr, avgAb) = runBatterSeason(statVal = 68, leagueIdx = 4, seed = 1001)
        val (eliteAvg, eliteHr, _) = runBatterSeason(statVal = 100, leagueIdx = 4, seed = 2002)
        val (weakAvg, weakHr, _) = runBatterSeason(statVal = 45, leagueIdx = 4, seed = 3003)

        assertTrue("Expected avg batter AB > 300, got $avgAb", avgAb > 300)
        assertTrue("Average batter AVG out of realistic range: $avgAvg", avgAvg in 0.14..0.48)
        assertTrue("Average batter HR should be > 0, got $avgHr", avgHr > 0)
        assertTrue("Elite batter AVG must be < 0.600, got $eliteAvg", eliteAvg in 0.22..0.59)
        assertTrue("Elite batter HR should be > 0, got $eliteHr", eliteHr > 0)
        assertTrue("Weak batter AVG out of realistic range: $weakAvg", weakAvg in 0.08..0.42)
        assertTrue("Weak batter HR should still be > 0 over 120 games, got $weakHr", weakHr > 0)
        assertTrue("Elite batter AVG ($eliteAvg) should exceed weak batter AVG ($weakAvg)", eliteAvg > weakAvg)
    }

    @Test
    fun pitcherAndPitchByPitch120GameBalanceAndDefenseSteals() {
        val norm = MatchEngine.normalizeInPlayOutcomeProbs(0.18, 0.42, 0.90)
        assertEquals(1.0, norm.hr + norm.hit + norm.out, 1e-9)

        // 120-game pitcher simulation (average vs ace)
        fun runPitcherSeason(statVal: Int, seed: Int): Triple<Double, Double, Int> {
            val rng = Random(seed)
            val state = BaseballEngine.createDefaultState(role = "pitcher", random = rng).let { st ->
                st.copy(
                    player = st.player.copy(leagueIdx = 4, worldLeagueId = "kr_pro", team = "KIA 타이거즈"),
                    stats = st.stats.mapValues { statVal },
                    resources = st.resources.copy(hp = 100, condition = 68, motivation = 68)
                )
            }
            var ipOuts = 0
            var er = 0
            var hitsAllowed = 0
            var bbAllowed = 0
            var so = 0
            var hrAllowed = 0
            repeat(120) {
                var sim = MatchEngine.createInitialMatchSim(state, rng).copy(oppTeamOvr = 65)
                var guard = 0
                while (!sim.finished && guard++ < 400) {
                    sim = MatchEngine.stepMatchSimulation(state, sim, rng)
                }
                ipOuts += sim.hero.ipOuts
                er += sim.hero.er
                hitsAllowed += sim.hero.ha
                bbAllowed += sim.hero.bb
                so += sim.hero.so
                hrAllowed += sim.hero.hra
            }
            val ip = ipOuts / 3.0
            val era = if (ip > 0.0) (er * 9.0) / ip else 99.0
            val whip = if (ip > 0.0) (hitsAllowed + bbAllowed) / ip else 99.0
            return Triple(era, whip, so + bbAllowed + hrAllowed)
        }

        val (avgEra, avgWhip, avgEvents) = runPitcherSeason(statVal = 66, seed = 4101)
        val (aceEra, aceWhip, aceEvents) = runPitcherSeason(statVal = 96, seed = 4102)
        assertTrue("Average pitcher ERA must be realistic (1.20..7.20), got $avgEra", avgEra in 1.20..7.20)
        assertTrue("Average pitcher WHIP must be realistic (0.75..1.90), got $avgWhip", avgWhip in 0.75..1.90)
        assertTrue("Ace pitcher ERA ($aceEra) must outperform average ($avgEra)", aceEra < avgEra)
        assertTrue(avgEvents > 150 && aceEvents > 150)

        // 110-game pitch-by-pitch batter simulation check (no >0.600 AVG or 0 HR)
        val pitchRng = Random(5151)
        val batState = BaseballEngine.createDefaultState(role = "batter", random = pitchRng).let {
            it.copy(
                player = it.player.copy(leagueIdx = 4, worldLeagueId = "kr_pro", team = "KIA 타이거즈"),
                stats = it.stats.mapValues { 74 },
                resources = it.resources.copy(hp = 100, condition = 70, motivation = 70)
            )
        }
        var pAb = 0
        var pHits = 0
        var pHr = 0
        var pBb = 0
        var pK = 0
        repeat(110) {
            var sim = MatchEngine.createInitialMatchSim(batState, pitchRng).copy(oppTeamOvr = 65, oppPitcherVel = 65, oppPitcherCtrl = 65)
            var guard = 0
            while (!sim.finished && guard++ < 2500) {
                sim = MatchEngine.stepPitchSimulation(batState, sim, pitchRng)
                guard++
            }
            pAb += sim.hero.ab
            pHits += sim.hero.hits
            pHr += sim.hero.hr
            pBb += sim.hero.walks
            pK += sim.hero.soBat
        }
        val pAvg = pHits.toDouble() / pAb.coerceAtLeast(1)
        assertTrue("110G pitch-by-pitch batter AVG must stay realistic (< 0.600), got $pAvg", pAvg in 0.16..0.46)
        assertTrue("110G pitch-by-pitch batter must hit > 0 HRs, got $pHr", pHr > 0)
        assertTrue("110G pitch-by-pitch must include strikeouts ($pK) and walks ($pBb)", pK > 10 && pBb > 5)

        // Fielding resolution: web gem, error, double play, extra base advance
        val defRng = Random(7272)
        val lineDrive = MatchEngine.BattedBallProfile("좌측(당겨치기)", "라인드라이브", 152, 92)
        val flyGap = MatchEngine.BattedBallProfile("우중간", "뜬공", 145, 102)
        val grounder = MatchEngine.BattedBallProfile("중견수 방면", "땅볼", 148, 24)
        var sawWebGem = false
        var sawExtraBase = false
        var sawDoublePlay = false
        var sawError = false
        repeat(400) {
            val wg = MatchEngine.resolveDefenseOnBattedBall(lineDrive, isHitCandidate = true, isHr = false, defHandling = 92, defRange = 94, defThrow = 85, runnerSpeed = 60, bases = listOf(false, false, false), outs = 1, random = defRng)
            if (wg.kind == MatchEngine.DefenseEventKind.WEB_GEM) sawWebGem = true
            val eb = MatchEngine.resolveDefenseOnBattedBall(flyGap, isHitCandidate = true, isHr = false, defHandling = 65, defRange = 65, defThrow = 45, runnerSpeed = 92, bases = listOf(true, false, false), outs = 1, random = defRng)
            if (eb.kind == MatchEngine.DefenseEventKind.EXTRA_BASE) sawExtraBase = true
            val dp = MatchEngine.resolveDefenseOnBattedBall(grounder, isHitCandidate = false, isHr = false, defHandling = 88, defRange = 85, defThrow = 90, runnerSpeed = 40, bases = listOf(true, false, false), outs = 0, random = defRng)
            if (dp.kind == MatchEngine.DefenseEventKind.DOUBLE_PLAY) sawDoublePlay = true
            val erRes = MatchEngine.resolveDefenseOnBattedBall(lineDrive, isHitCandidate = false, isHr = false, defHandling = 32, defRange = 35, defThrow = 40, runnerSpeed = 65, bases = listOf(false, false, false), outs = 1, random = defRng)
            if (erRes.kind == MatchEngine.DefenseEventKind.ERROR) sawError = true
        }
        assertTrue("Expected defense to trigger WEB_GEM, EXTRA_BASE, DOUBLE_PLAY, ERROR", sawWebGem && sawExtraBase && sawDoublePlay && sawError)
    }

    @Test
    fun worldSeriesOnlyInTopTierMlbAndCountryLocalizedNamesAndAnnualRankings() {
        val rng = Random(8484)
        // 1. World Series strictly exclusive to top-tier US MLB (us_pro)
        val mlbState = BaseballEngine.createDefaultState(role = "batter", random = rng).let { st ->
            val teams = GameCatalog.LEAGUES[7].teams
            val myTeam = teams.first()
            st.copy(
                player = st.player.copy(leagueIdx = 7, worldLeagueId = "us_pro", team = myTeam),
                seasonStats = st.seasonStats.copy(games = 11),
                teamStandings = BaseballEngine.buildInitialStandingsForTeams(teams, myTeam).map { row ->
                    if (row.teamName == myTeam) row.copy(wins = 11, losses = 0) else row.copy(wins = 5, losses = 6)
                }
            )
        }
        assertTrue(GameCatalog.isWorldSeriesEligible(mlbState))
        val ws1 = MatchEngine.createInitialMatchSim(mlbState, rng).copy(myScore = 6, oppScore = 2, finished = true)
        var (mlbPost, _) = MatchEngine.finalizeMatch(mlbState, ws1, rng)
        while (mlbPost.activePostseasonStage != null && mlbPost.activePostseasonStage != "월드시리즈") {
            val s = MatchEngine.createInitialMatchSim(mlbPost, rng).copy(myScore = 6, oppScore = 1, finished = true)
            mlbPost = MatchEngine.finalizeMatch(mlbPost, s, rng).first
        }
        assertEquals("월드시리즈", mlbPost.activePostseasonStage)
        val wsFinal = MatchEngine.createInitialMatchSim(mlbPost, rng).copy(
            leagueName = "🏆 월드시리즈",
            myScore = 7,
            oppScore = 2,
            finished = true
        )
        val (mlbChamp, _) = MatchEngine.finalizeMatch(mlbPost, wsFinal, rng)
        assertTrue(mlbChamp.titles.any { it.contains("월드시리즈") })
        assertTrue(BaseballEngine.isTrophyUnlockable(mlbChamp, "tr_ws_ring"))

        // Lower US leagues (us_col, us_aaa) and KR minors NEVER reach World Series
        listOf("us_col" to 6, "us_aaa" to 6, "kr_2" to 3).forEach { (trackId, lIdx) ->
            val lowState = mlbState.copy(
                player = mlbState.player.copy(leagueIdx = lIdx, worldLeagueId = trackId),
                titles = emptyList()
            )
            assertFalse("World Series must NOT be eligible for $trackId", GameCatalog.isWorldSeriesEligible(lowState))
            assertFalse(BaseballEngine.isTrophyUnlockable(lowState.copy(seasonStats = lowState.seasonStats.copy(games = 15)), "tr_ws_ring"))
        }

        // 2. Country-localized player names (US/JP clubs use "Surname Given" foreign naming, never Korean KR templates)
        val krTemplateNames = setOf("정우진", "정현민", "김태훈", "배찬우", "김영훈", "박준수", "심재현", "염승우", "양현준", "이율민")
        val usClubState = BaseballEngine.createDefaultState(role = "batter", random = rng).copy(
            player = BaseballEngine.createDefaultState(random = rng).player.copy(
                leagueIdx = 7, worldLeagueId = "us_pro", team = "LA 다저스"
            ),
            clubBudgetMan = 100_000L
        )
        val usDraftBoard = BaseballEngine.buildDraftRankings(usClubState)
        assertTrue(usDraftBoard.filter { !it.isMe }.all { it.name !in krTemplateNames && it.name.contains(" ") })
        val (usFoDraft, _) = BaseballEngine.runFrontOfficeAction(usClubState, "DRAFT")
        val foPickName = usFoDraft.foRookiePicks.first().substringBefore(" (")
        assertTrue("US club rookie pick '$foPickName' must use localized foreign name format", foPickName.contains(" "))
        val (usFarm, _) = BaseballEngine.runFarmAndPickAction(usClubState, "CALLUP")
        val farmName = usFarm.farmProspects.first().substringBefore(" (")
        assertTrue("US club farm prospect '$farmName' must use localized foreign name format", farmName.contains(" "))

        val (jpMulti, _) = BaseballEngine.startMultiUniverseCareer(usClubState, "jp_pro", rng)
        assertTrue("JP rival '${jpMulti.rivalName}' must use localized foreign name format", jpMulti.rivalName.contains(" "))
        assertEquals(3, jpMulti.date.month)

        // 3. Annual national team ranking point update from season performance
        val goodYear = mlbState.copy(
            date = mlbState.date.copy(year = 2028, month = 12, day = 30, timeSlot = "야간"),
            seasonStats = mlbState.seasonStats.copy(games = 20, pa = 80, ab = 70, hits = 28, doubles = 6, hr = 8, rbi = 22, bb = 10, sb = 5),
            titles = listOf("2028 월드시리즈 우승")
        )
        val poorYear = mlbState.copy(
            date = mlbState.date.copy(year = 2028, month = 12, day = 30, timeSlot = "야간"),
            seasonStats = mlbState.seasonStats.copy(games = 20, pa = 70, ab = 68, hits = 8, hr = 0, rbi = 1, bb = 2)
        )
        val rolledGood = BaseballEngine.advanceTimeSlot(goodYear, rng).state
        val rolledPoor = BaseballEngine.advanceTimeSlot(poorYear, rng).state
        val goodKorea = rolledGood.worldRankings["한국"] ?: 0
        val poorKorea = rolledPoor.worldRankings["한국"] ?: 0
        assertTrue("Strong year ($goodKorea) must raise national ranking points more than poor year ($poorKorea)", goodKorea > poorKorea)
        assertTrue(rolledGood.newsArchive.any { it.category == "세계랭킹" })
    }
}

