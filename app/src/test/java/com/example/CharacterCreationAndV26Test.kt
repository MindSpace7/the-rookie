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
        val proLeagues = GameCatalog.LEAGUES.filter { it.id in setOf("KBO_1", "NPB", "MLB") }
        val forbiddenExact = setOf(
            "두산 베어스", "LG 트윈스", "SSG 랜더스", "키움 히어로즈", "KT 위즈",
            "KIA 타이거즈", "삼성 라이온즈", "롯데 자이언츠", "한화 이글스", "NC 다이노스",
            "LA 다저스", "뉴욕 양키스", "보스턴 레드삭스", "요미우리 자이언츠", "한신 타이거스"
        )
        proLeagues.forEach { league ->
            league.teams.forEach { team ->
                assertTrue("Real club name must be replaced: $team", team !in forbiddenExact)
                val brand = GameCatalog.getTeamBrand(team)
                assertTrue("Invalid crest style for $team: ${brand.style}", brand.style in validStyles)
                assertTrue("Missing motif for $team", brand.motif.isNotBlank())
                assertTrue("Missing bannerText for $team", brand.bannerText.isNotBlank())
                assertTrue("Missing code for $team", brand.code.isNotBlank())
            }
        }
        assertEquals("두산 베어킹스", GameCatalog.normalizeLegacyTeamName("두산 베어스"))
        assertEquals("두산 베어킹스", GameCatalog.normalizeLegacyTeamName("두산 베어즈"))
        assertEquals("삼성 라이오너", GameCatalog.normalizeLegacyTeamName("삼성 라이온즈"))
        assertEquals("LA 다저릭", GameCatalog.normalizeLegacyTeamName("LA 다저스"))
        assertEquals("요미우리 자이언터", GameCatalog.normalizeLegacyTeamName("요미우리 자이언츠"))
    }
}
