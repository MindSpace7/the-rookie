package com.example

import com.example.data.GameCatalog
import com.example.data.GameState
import com.example.data.MatchSimState
import com.example.data.QuestDefinition
import com.example.data.SaveRepository
import com.example.engine.BaseballEngine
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
        val expCard = GameCatalog.SKILL_CARDS_DB.first { it.stat == "expPct" }
        val stateWithBonuses = initial.copy(
            ownedFacilities = listOf("fac_01"),
            skills = initial.skills + BaseballEngine.toOwnedSkill(expCard, "test_exp", equipped = true)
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

        val cTemplate = GameCatalog.SKILL_CARDS_DB.first { it.grade == "C" }
        val threeC = (1..3).map { BaseballEngine.toOwnedSkill(cTemplate, "c_$it", equipped = false) }
        val preCombine = afterDraw.copy(skills = threeC)
        val (afterCombine, _) = BaseballEngine.executeSkillCombine(
            preCombine,
            threeC.map { it.uid },
            Random(1)
        )
        assertEquals(1, afterCombine.skills.size)
        val resultGrade = afterCombine.skills.first().grade
        assertTrue(resultGrade == "C" || resultGrade == "B")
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
            date = initial.date.copy(year = 2028, month = 8, day = 30, timeSlot = "야간")
        )
        val advDraft = BaseballEngine.advanceTimeSlot(hs3AugEnd)
        assertTrue(advDraft.triggerDraft)
        assertEquals(9, advDraft.state.date.month)

        val offers = BaseballEngine.buildDraftOffers(advDraft.state, Random(5))
        assertEquals(3, offers.size)
        val (draftedState, _) = BaseballEngine.acceptContractOffer(advDraft.state, offers.first(), agentExtraOption = true)
        assertEquals(3, draftedState.player.leagueIdx)
        assertEquals(2028, draftedState.draftedYear)

        val octEnd = draftedState.copy(
            date = draftedState.date.copy(year = 2028, month = 10, day = 30, timeSlot = "야간")
        )
        val advNovSameYear = BaseballEngine.advanceTimeSlot(octEnd)
        assertFalse(advNovSameYear.triggerFA)

        val nextYearOctEnd = draftedState.copy(
            date = draftedState.date.copy(year = 2029, month = 10, day = 30, timeSlot = "야간")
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
        assertEquals(6, accepted.state.player.contractYears)
        assertEquals(targetOffer.salary, accepted.state.player.salary)
        assertEquals(customClauses, accepted.state.player.contractOptions)
        assertEquals(targetOffer.team, accepted.state.player.team)
        assertEquals(hs3.stats, accepted.state.stats)
        assertEquals(hs3.statExp, accepted.state.statExp)
        assertTrue(accepted.state.resources.money > hs3.resources.money)
        assertEquals("대형 계약", accepted.state.newsArchive.first().category)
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
    fun trainingVarianceCoversRandomStaminaAndZeroToFiveMultipliers() {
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
        var sawFailMotDrop = false
        var sawGreatMotBoost = false

        for (seed in 0..400) {
            val outcome = BaseballEngine.executeTraining(prepared, 0, Random(seed))
            seenMultipliers += outcome.multiplier
            val hpSpent = 100 - outcome.newState.resources.hp
            assertTrue("Stamina cost must be in 18..30, was $hpSpent", hpSpent in 18..30)
            seenCosts += hpSpent
            assertTrue("Multiplier must be in 0..5, was ${outcome.multiplier}", outcome.multiplier in 0..5)
            if (outcome.multiplier == 0) {
                assertEquals(42, outcome.newState.resources.motivation)
                assertEquals(45, outcome.newState.resources.condition)
                assertEquals(prepared.statExp["contact"], outcome.newState.statExp["contact"])
                sawFailMotDrop = true
            }
            if (outcome.multiplier >= 3) {
                assertEquals(60, outcome.newState.resources.motivation)
                assertEquals(54, outcome.newState.resources.condition)
                sawGreatMotBoost = true
            }
        }

        assertTrue("Expected random stamina variance across seeds", seenCosts.size > 3)
        assertTrue("Expected 0x failure to occur", sawFailMotDrop)
        assertTrue("Expected >=3x great success to occur", sawGreatMotBoost)
        assertTrue("Expected multiple outcome multipliers, got $seenMultipliers", seenMultipliers.size >= 4)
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
        assertTrue(sim.awayLineup.any { it.lastTag != "0-0" } || sim.homeLineup.any { it.lastTag != "0-0" })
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
        assertEquals(3, afterRejectDraft.player.leagueIdx)
        assertEquals("스토브리그", afterRejectDraft.newsArchive.first().category)
        assertTrue(draftMsg.contains("거절"))

        val proState = afterRejectDraft.copy(
            date = afterRejectDraft.date.copy(year = 2031, month = 11, day = 1),
            resources = afterRejectDraft.resources.copy(motivation = 70)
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

        val unlockedTrain = BaseballEngine.executeTraining(unlockedState, 0, rng)
        assertTrue(unlockedTrain.newState.seasonStats.trains > unlockedState.seasonStats.trains)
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
        assertEquals("KIA", kia.code)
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
        val cTemplate = GameCatalog.SKILL_CARDS_DB.first { it.grade == "C" }
        val bTemplate = GameCatalog.SKILL_CARDS_DB.first { it.grade == "B" }
        val ssTemplate = GameCatalog.SKILL_CARDS_DB.first { it.grade == "SS" }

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
    }

    @Test
    fun postseasonChampionshipAndHallOfFameScoringUnlockTitlesMedalsAndTrophy() {
        assertTrue(GameCatalog.KOREAN_TOURNAMENTS.any { it.name.contains("한국시리즈") })
        assertEquals("SF", GameCatalog.getTeamBrand("샌프란시스코").code)

        val rng = Random(808)
        val kbo11Games = BaseballEngine.createDefaultState(role = "batter", random = rng).let {
            it.copy(
                player = it.player.copy(leagueIdx = 4, team = "KIA 타이거즈"),
                seasonStats = it.seasonStats.copy(games = 11, hits = 14),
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
        assertTrue(championState.hofScore >= postseasonTriggered.hofScore + 250)
        assertTrue(ksFinalSim.matchPay >= 1_000_000L)

        val hofReady = championState.copy(hofScore = 650)
        assertTrue(BaseballEngine.isTrophyUnlockable(hofReady, "tr_hof"))

        val intlState = championState.copy(activeIntlEvent = "WBC")
        val (afterIntlWin, _) = BaseballEngine.finalizeMatch(intlState, ksSim.copy(myTeam = "대한민국 대표팀", oppTeam = "일본 대표팀"), rng)
        assertEquals(1, afterIntlWin.goldMedals)
    }
}



