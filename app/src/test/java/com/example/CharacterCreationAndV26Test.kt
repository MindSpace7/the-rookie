package com.example

import com.example.data.GameCatalog
import com.example.engine.BaseballEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class CharacterCreationAndV26Test {

    @Test
    fun traitPoolsAreStrictlySeparatedByRole() {
        val pitcherTraits = GameCatalog.getTraitPoolForRole("pitcher")
        val batterTraits = GameCatalog.getTraitPoolForRole("batter")
        assertTrue(pitcherTraits.isNotEmpty() && pitcherTraits.all { it.role == "pitcher" })
        assertTrue(batterTraits.isNotEmpty() && batterTraits.all { it.role == "batter" })
        val overlap = pitcherTraits.map { it.id }.intersect(batterTraits.map { it.id }.toSet())
        assertTrue("Trait IDs must not overlap between roles", overlap.isEmpty())
    }

    @Test
    fun schoolBonusesAndTrainingMultiplierApply() {
        val base = BaseballEngine.createDefaultState(
            name = "테스트투수",
            role = "pitcher",
            pos = "우완 오버",
            school = "북일고",
            trait = "p_drk",
            height = 191,
            weight = 92,
            battingThrowing = "우투우타",
            random = Random(42)
        )
        assertEquals("북일고", base.player.school)
        assertEquals(8, base.player.schoolTrainingBonusPct)
        assertEquals("닥터K", base.player.traitName)
        assertEquals("장신·거구형", base.player.bodyType)
        assertEquals("파워 피처", base.player.growthStyle)
        assertEquals("우투우타", base.player.battingThrowing)
        assertTrue(BaseballEngine.getTrainingExpMultiplierPct(base) >= 11) // coach 3 + school 8
    }

    @Test
    fun bodyGrowthStyleScalesByPhysiqueAndRole() {
        val tallBatter = GameCatalog.resolveBodyGrowthProfile(192, 96, "batter")
        assertEquals("장신·거구형", tallBatter.bodyType)
        assertEquals("거포 슬러거", tallBatter.growthStyle)

        val leanBatter = GameCatalog.resolveBodyGrowthProfile(174, 63, "batter")
        assertEquals("호리호리·경량형", leanBatter.bodyType)
        assertEquals("교타·주루형", leanBatter.growthStyle)

        val leanPitcher = GameCatalog.resolveBodyGrowthProfile(175, 64, "pitcher")
        assertEquals("기교파 투수", leanPitcher.growthStyle)

        val balancedBatter = GameCatalog.resolveBodyGrowthProfile(181, 75, "batter")
        assertEquals("균형 체형", balancedBatter.bodyType)
        assertEquals("5툴 밸런스형", balancedBatter.growthStyle)
    }

    @Test
    fun v26SkillCatalogUsesKoreanGradesAndAuthenticNames() {
        val grades = GameCatalog.SKILL_CARDS_DB.map { it.grade }.toSet()
        assertEquals(GameCatalog.V26_SKILL_GRADES.toSet(), grades)
        assertEquals(500, GameCatalog.SKILL_CARDS_DB.size)
        val names = GameCatalog.SKILL_CARDS_DB.map { it.name }.toSet()
        assertTrue(names.any { it.contains("핵심타자") })
        assertTrue(names.any { it.contains("베테랑") })
        assertTrue(names.any { it.contains("팔색조") })
        assertTrue(names.any { it.contains("라이징 패스트볼") })
        assertTrue(names.any { it.contains("수호신") })
        assertEquals("레전드", GameCatalog.normalizeSkillGrade("SS"))
        assertEquals("플래티넘", GameCatalog.normalizeSkillGrade("S"))
        assertEquals("브론즈", GameCatalog.normalizeSkillGrade("C"))
    }

    @Test
    fun nationalRankingIncludesConciseStatSummaries() {
        val batterState = BaseballEngine.createDefaultState(role = "batter", random = Random(11))
            .let { st ->
                st.copy(
                    seasonStats = st.seasonStats.copy(ab = 100, hits = 34, hr = 9, rbi = 24)
                )
            }
        val batRanking = BaseballEngine.computeNationalTeamRanking(batterState, positionFilter = "ALL")
        assertTrue(batRanking.all { it.statSummary.isNotBlank() && it.statCol1.isNotBlank() && it.statCol2.isNotBlank() && it.statCol3.isNotBlank() })
        val meBat = batRanking.first { it.isMe }
        assertTrue(!meBat.isPitcher)
        assertTrue(
            "Expected AVG/HR/OPS in my statSummary, got ${meBat.statSummary}",
            meBat.statSummary.contains(".340") && meBat.statSummary.contains("9HR") && meBat.statSummary.contains("OPS")
        )
        assertEquals(".340", meBat.statCol1)
        assertEquals("9HR", meBat.statCol2)

        val pitcherState = BaseballEngine.createDefaultState(role = "pitcher", pos = "우완 오버", random = Random(12))
            .let { st ->
                st.copy(
                    seasonStats = st.seasonStats.copy(ipOuts = 90, er = 10, wins = 5, soPit = 38)
                )
            }
        val pitRanking = BaseballEngine.computeNationalTeamRanking(pitcherState, positionFilter = "ALL")
        assertTrue(pitRanking.all { it.statSummary.isNotBlank() && it.statCol1.isNotBlank() && it.statCol2.isNotBlank() && it.statCol3.isNotBlank() })
        val mePit = pitRanking.first { it.isMe }
        assertTrue(mePit.isPitcher)
        assertTrue("Expected ERA/W/K in my statSummary, got ${mePit.statSummary}", mePit.statSummary.contains("ERA 3.00") && mePit.statSummary.contains("5승"))
        assertEquals("3.00", mePit.statCol1)
        assertEquals("38K", mePit.statCol3)
    }

    @Test
    fun draftRankingsIncludeKeyStatsAndOvr() {
        val batState = BaseballEngine.createDefaultState(role = "batter", random = Random(31))
            .let { st ->
                st.copy(
                    seasonStats = st.seasonStats.copy(games = 12, ab = 40, hits = 15, hr = 3, rbi = 11, bb = 6)
                )
            }
        val batDraft = BaseballEngine.buildDraftRankings(batState)
        assertTrue(batDraft.isNotEmpty())
        assertTrue(batDraft.all { it.ovr > 0 && it.statSummary.isNotBlank() && it.statCol1.isNotBlank() && it.statCol2.isNotBlank() && it.statCol3.isNotBlank() })
        val meDraftBat = batDraft.first { it.isMe }
        assertTrue(!meDraftBat.isPitcher)
        assertEquals(".375", meDraftBat.statCol1)
        assertEquals("3HR", meDraftBat.statCol2)
        assertTrue(meDraftBat.statSummary.contains("OPS"))

        val pitState = BaseballEngine.createDefaultState(role = "pitcher", pos = "우완 오버", random = Random(32))
            .let { st ->
                st.copy(
                    seasonStats = st.seasonStats.copy(games = 6, ipOuts = 60, er = 5, wins = 3, soPit = 26)
                )
            }
        val pitDraft = BaseballEngine.buildDraftRankings(pitState)
        val meDraftPit = pitDraft.first { it.isMe }
        assertTrue(meDraftPit.isPitcher)
        assertEquals("2.25", meDraftPit.statCol1)
        assertEquals("3승", meDraftPit.statCol2)
        assertEquals("26K", meDraftPit.statCol3)
    }

    @Test
    fun equipmentCatalogUsesV26Grades() {
        val grades = GameCatalog.EQUIPMENT_DB.map { it.grade }.toSet()
        assertEquals(GameCatalog.V26_SKILL_GRADES.toSet(), grades)
        assertEquals(50, GameCatalog.EQUIPMENT_DB.size)
    }

    @Test
    fun coachCareBuffAndDebuffRespondToPerformance() {
        val baseBat = BaseballEngine.createDefaultState(role = "batter", random = Random(20))
        val hotBat = baseBat.copy(seasonStats = baseBat.seasonStats.copy(ab = 30, hits = 11)) // .367
        val coldBat = baseBat.copy(seasonStats = baseBat.seasonStats.copy(ab = 30, hits = 5)) // .167
        val avgBat = baseBat.copy(seasonStats = baseBat.seasonStats.copy(ab = 30, hits = 8)) // .267

        val hotStatus = BaseballEngine.getCoachCareStatus(hotBat)
        assertTrue(hotStatus.isBuff && hotStatus.expBonusPct == 12)
        val coldStatus = BaseballEngine.getCoachCareStatus(coldBat)
        assertTrue(coldStatus.isDebuff && coldStatus.expBonusPct == -6)
        val avgStatus = BaseballEngine.getCoachCareStatus(avgBat)
        assertTrue(!avgStatus.isBuff && !avgStatus.isDebuff && avgStatus.expBonusPct == 3)

        val basePit = BaseballEngine.createDefaultState(role = "pitcher", pos = "우완 오버", random = Random(21))
        val acePit = basePit.copy(seasonStats = basePit.seasonStats.copy(ipOuts = 30, er = 2)) // ERA 1.80
        val strugglePit = basePit.copy(seasonStats = basePit.seasonStats.copy(ipOuts = 30, er = 7)) // ERA 6.30
        assertEquals(12, BaseballEngine.getCoachCareStatus(acePit).expBonusPct)
        assertEquals(-6, BaseballEngine.getCoachCareStatus(strugglePit).expBonusPct)
    }

    @Test
    fun allClubsRenamedWithProCrestMetadataAndAliases() {
        val validStyles = setOf("power", "speed", "defense")
        val targetLeagues = GameCatalog.LEAGUES.filter { it.id in setOf("KBO_2", "KBO_1", "NPB", "MLB_AAA", "MLB", "US_COL") }
        val forbiddenExact = setOf(
            "두산 베어스", "LG 트윈스", "SSG 랜더스", "키움 히어로즈", "KT 위즈",
            "KIA 타이거즈", "삼성 라이온즈", "롯데 자이언츠", "한화 이글스", "NC 다이노스",
            "두산 베어킹스", "LG 트윈스타", "SSG 스카이랜더", "키움 히어로릭", "KT 위자드",
            "KIA 타이건", "삼성 라이오너", "롯데 자이언터", "한화 이글릭", "NC 다이노릭",
            "LA 다저스", "뉴욕 양키스", "보스턴 레드삭스", "요미우리 자이언츠", "한신 타이거스",
            "요미우리 자이언터", "한신 타이건", "LSU 타이거스", "플로리다 게이터스", "오클라호마 도저스"
        )
        targetLeagues.forEach { league ->
            league.teams.forEach { team ->
                assertTrue("Real/corporate club name must be replaced: $team", team !in forbiddenExact)
                val brand = GameCatalog.getTeamBrand(team)
                assertTrue("Invalid crest style for $team: ${brand.style}", brand.style in validStyles)
                assertTrue("Missing motif for $team", brand.motif.isNotBlank())
                assertTrue("Missing bannerText for $team", brand.bannerText.isNotBlank())
                assertTrue("Missing code for $team", brand.code.isNotBlank())
            }
        }
        assertEquals("두온 베어킹스", GameCatalog.normalizeLegacyTeamName("두산 베어스"))
        assertEquals("두온 베어킹스", GameCatalog.normalizeLegacyTeamName("두산 베어킹스"))
        assertEquals("삼원 라이오너", GameCatalog.normalizeLegacyTeamName("삼성 라이온즈"))
        assertEquals("카이온 타이건", GameCatalog.normalizeLegacyTeamName("KIA 타이거즈"))
        assertEquals("LA 다저릭", GameCatalog.normalizeLegacyTeamName("LA 다저스"))
        assertEquals("요미리 자이언터", GameCatalog.normalizeLegacyTeamName("요미우리 자이언츠"))
        assertEquals("루이지애나 타이건", GameCatalog.normalizeLegacyTeamName("LSU 타이거스"))
    }

    @Test
    fun top20AndMyCharacterNationalRankingPoolCoverage() {
        val batterPositions = listOf("C", "1B", "2B", "3B", "SS", "LF", "CF", "RF", "DH")
        batterPositions.forEach { pos ->
            assertEquals("Expected 20 players for $pos", 20, GameCatalog.KOREAN_BATTER_POOL.count { it.pos == pos })
        }
        val pitcherPositions = listOf("SP", "RP", "CP")
        pitcherPositions.forEach { pos ->
            assertEquals("Expected 20 players for $pos", 20, GameCatalog.KOREAN_PITCHER_POOL.count { it.pos == pos })
        }

        // Default rookie batter ranks outside top 20 -> 20 top players + me = 21 entries
        val rookieBatter = BaseballEngine.createDefaultState(role = "batter", pos = "1B", random = Random(99))
        val myPosRanking = BaseballEngine.computeNationalTeamRanking(rookieBatter, positionFilter = "1B")
        assertEquals(21, myPosRanking.size)
        assertTrue(myPosRanking.take(20).none { it.isMe })
        assertTrue(myPosRanking.last().isMe && myPosRanking.last().rank > 20)

        // Elite star batter ranks inside top 20 -> exact 20 entries including me
        val starBatter = rookieBatter.copy(
            stats = rookieBatter.stats + mapOf("contact" to 95, "power" to 95, "eye" to 92, "speed" to 90, "defense" to 90),
            seasonStats = rookieBatter.seasonStats.copy(ab = 300, hits = 115, hr = 32, rbi = 90, bb = 45)
        )
        val starRanking = BaseballEngine.computeNationalTeamRanking(starBatter, positionFilter = "1B")
        assertEquals(20, starRanking.size)
        assertTrue(starRanking.any { it.isMe && it.rank <= 20 })

        // Other position filter returns exact 20 entries
        val otherPosRanking = BaseballEngine.computeNationalTeamRanking(rookieBatter, positionFilter = "SP")
        assertEquals(20, otherPosRanking.size)
        assertTrue(otherPosRanking.none { it.isMe })
    }

    @Test
    fun poorSeasonStatsRankLowInDraftWhileEliteStatsRankTop() {
        val poorBatState = BaseballEngine.createDefaultState(role = "batter", random = Random(41))
            .let { st ->
                st.copy(
                    stats = st.stats.mapValues { 45 },
                    seasonStats = st.seasonStats.copy(games = 12, ab = 48, hits = 7, hr = 0, rbi = 2, bb = 1) // .146 AVG
                )
            }
        val poorBatDraft = BaseballEngine.buildDraftRankings(poorBatState)
        val mePoorBat = poorBatDraft.first { it.isMe }
        assertTrue("Poor batting stats (.146) should not rank top 10, got ${mePoorBat.rank}", mePoorBat.rank > 10)

        val eliteBatState = poorBatState.copy(
            stats = poorBatState.stats.mapValues { 78 },
            seasonStats = poorBatState.seasonStats.copy(games = 14, ab = 48, hits = 22, hr = 6, rbi = 19, bb = 8) // .458 AVG, 6 HR
        )
        val eliteBatDraft = BaseballEngine.buildDraftRankings(eliteBatState)
        val meEliteBat = eliteBatDraft.first { it.isMe }
        assertTrue("Elite batting stats should rank top 3, got ${meEliteBat.rank}", meEliteBat.rank <= 3)

        val poorPitState = BaseballEngine.createDefaultState(role = "pitcher", pos = "우완 오버", random = Random(42))
            .let { st ->
                st.copy(
                    stats = st.stats.mapValues { 45 },
                    seasonStats = st.seasonStats.copy(games = 6, ipOuts = 60, er = 18, ha = 34, bbPit = 16, wins = 0, losses = 4, soPit = 9) // ERA 8.10
                )
            }
        val poorPitDraft = BaseballEngine.buildDraftRankings(poorPitState)
        val mePoorPit = poorPitDraft.first { it.isMe }
        assertTrue("Poor pitching stats (ERA 8.10) should not rank top 10, got ${mePoorPit.rank}", mePoorPit.rank > 10)
    }

    @Test
    fun leagueLeaderboardsDefaultSortAndSupportMultiColumnSorting() {
        val batState = BaseballEngine.createDefaultState(role = "batter", random = Random(51))
            .let { st ->
                st.copy(seasonStats = st.seasonStats.copy(games = 20, ab = 80, hits = 28, hr = 5, rbi = 18, runs = 16, sb = 7, bb = 9))
            }
        val byAvg = BaseballEngine.buildLeagueBattingLeaders(batState) // default AVG desc
        assertEquals((1..byAvg.size).toList(), byAvg.map { it.rank })
        for (i in 0 until byAvg.size - 1) {
            assertTrue(byAvg[i].avg.toDouble() >= byAvg[i + 1].avg.toDouble())
        }

        val byHrDesc = BaseballEngine.buildLeagueBattingLeaders(batState, sortBy = "hr", ascending = false)
        assertEquals((1..byHrDesc.size).toList(), byHrDesc.map { it.rank })
        for (i in 0 until byHrDesc.size - 1) {
            assertTrue(byHrDesc[i].hr >= byHrDesc[i + 1].hr)
        }

        val byRbiAsc = BaseballEngine.buildLeagueBattingLeaders(batState, sortBy = "rbi", ascending = true)
        for (i in 0 until byRbiAsc.size - 1) {
            assertTrue(byRbiAsc[i].rbi <= byRbiAsc[i + 1].rbi)
        }

        val pitState = BaseballEngine.createDefaultState(role = "pitcher", pos = "우완 오버", random = Random(52))
            .let { st ->
                st.copy(seasonStats = st.seasonStats.copy(games = 12, ipOuts = 90, er = 12, wins = 4, losses = 1, saves = 1, holds = 2, soPit = 35, runsAllowed = 13, hbpPit = 2))
            }
        val byEra = BaseballEngine.buildLeaguePitchingLeaders(pitState) // default ERA asc
        assertEquals((1..byEra.size).toList(), byEra.map { it.rank })
        for (i in 0 until byEra.size - 1) {
            assertTrue(byEra[i].era.toDouble() <= byEra[i + 1].era.toDouble())
        }

        val bySoDesc = BaseballEngine.buildLeaguePitchingLeaders(pitState, sortBy = "so", ascending = false)
        for (i in 0 until bySoDesc.size - 1) {
            assertTrue(bySoDesc[i].so >= bySoDesc[i + 1].so)
        }
    }

    @Test
    fun handednessCatalogAndPlatoonLogicSupportSwitchAndLeftBat() {
        assertTrue("우투좌타" in GameCatalog.BATTING_THROWING_PITCHER)
        assertTrue("우투양타" in GameCatalog.BATTING_THROWING_PITCHER)
        assertTrue("우투양타" in GameCatalog.BATTING_THROWING_BATTER)
        assertTrue("우투좌타" in GameCatalog.BATTING_THROWING_BATTER)

        val eff = mapOf("contact" to 60, "vsRHP" to 60, "vsLHP" to 60)
        val switchVsL = com.example.engine.MatchEngine.computePlatoonAdjustedVsScore(eff, "우투양타", oppPitcherIsLefty = true)
        val switchVsR = com.example.engine.MatchEngine.computePlatoonAdjustedVsScore(eff, "우투양타", oppPitcherIsLefty = false)
        val leftBatVsR = com.example.engine.MatchEngine.computePlatoonAdjustedVsScore(eff, "우투좌타", oppPitcherIsLefty = false)
        val leftBatVsL = com.example.engine.MatchEngine.computePlatoonAdjustedVsScore(eff, "우투좌타", oppPitcherIsLefty = true)
        assertTrue("Switch hitter should always keep positive bonus", switchVsL > 60.0 && switchVsR > 60.0)
        assertTrue("우투좌타 should perform better vs RHP than vs LHP", leftBatVsR > leftBatVsL)
    }

    @Test
    fun skillTriggerCategoriesAndLiveMatchEvaluationWork() {
        val alwaysSkill = com.example.data.OwnedSkill(id = "always", name = "타격감각", grade = "골드", type = "action", stat = "contact", value = 5, condition = "타격 시 상시 발동", uid = "s1", icon = "bat_hit", equipped = true)
        val situationSkill = com.example.data.OwnedSkill(id = "sit", name = "클러치 히터", grade = "플래티넘", type = "action", stat = "clutch", value = 7, condition = "득점권 주자 시 발동", uid = "s2", icon = "clutch", equipped = true)
        val courseSkill = com.example.data.OwnedSkill(id = "crs", name = "라이징 패스트볼", grade = "레전드", type = "action", stat = "velocity", value = 9, condition = "하이 패스트볼 코스 구사 시", uid = "s3", icon = "fireball", equipped = true)
        val matchupSkill = com.example.data.OwnedSkill(id = "mch", name = "좌투수 킬러", grade = "실버", type = "action", stat = "vsLHP", value = 4, condition = "좌완 투수 상대 시 발동", uid = "s4", icon = "shield", equipped = true)

        assertEquals(GameCatalog.SkillTriggerCategory.ALWAYS, GameCatalog.resolveSkillTriggerCategory(alwaysSkill))
        assertEquals("diamond", GameCatalog.resolveSkillTriggerCategory(alwaysSkill).motif)
        assertEquals(GameCatalog.SkillTriggerCategory.SITUATION, GameCatalog.resolveSkillTriggerCategory(situationSkill))
        assertEquals("bat", GameCatalog.resolveSkillTriggerCategory(situationSkill).motif)
        assertEquals(GameCatalog.SkillTriggerCategory.COURSE_PITCH, GameCatalog.resolveSkillTriggerCategory(courseSkill))
        assertEquals("seam", GameCatalog.resolveSkillTriggerCategory(courseSkill).motif)
        assertEquals(GameCatalog.SkillTriggerCategory.MATCHUP, GameCatalog.resolveSkillTriggerCategory(matchupSkill))
        assertEquals("shield", GameCatalog.resolveSkillTriggerCategory(matchupSkill).motif)

        val baseState = BaseballEngine.createDefaultState(role = "batter", random = Random(99)).copy(
            skills = listOf(alwaysSkill, situationSkill, courseSkill, matchupSkill)
        )
        val sim = com.example.data.MatchSimState(
            inning = 8,
            isBottom = true,
            bases = listOf(false, true, false),
            oppTeam = "두산",
            myTeam = "LG",
            oppPitcherName = "투수",
            lastPitchType = "슬라이더",
            lastPitchZoneIdx = 2
        )
        val live = com.example.engine.MatchEngine.evaluateLiveTriggeredSkills(
            gameState = baseState,
            sim = sim,
            delivery = null,
            isHeroInvolved = true
        )
        assertEquals(4, live.size)
        assertTrue(live.first { it.uid == "s1" }.isActivatedNow)
        assertTrue(live.first { it.uid == "s2" }.isActivatedNow)
        assertTrue(live.first { it.uid == "s3" }.isActivatedNow)
    }

    @Test
    fun clubHudPaletteDerivesConsistentReadableThemeColors() {
        listOf("KIA", "두산", "LA", "소프트뱅크", "대한민국 대표팀").forEach { team ->
            val palette = com.example.ui.components.buildClubHudPalette(team)
            assertEquals(team, palette.teamName)
            assertTrue("Rim color should have strong visibility", palette.rimBright.alpha == 1f)
            assertTrue("Surface bottom should remain dark for HUD legibility", palette.surfaceBottom.red < 0.25f && palette.surfaceBottom.green < 0.25f)
        }
    }
}
