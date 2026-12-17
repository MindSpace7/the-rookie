package com.example.engine

import com.example.data.*
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.random.Random

object BaseballEngine {

    private val AMATEUR_WORLD_TRACK_IDS = setOf("kr_hs", "kr_col", "jp_hs", "jp_col", "us_hs", "us_col")

    fun isAmateurLeague(state: GameState): Boolean =
        state.player.leagueIdx <= 2 || state.player.worldLeagueId in AMATEUR_WORLD_TRACK_IDS

    data class LeagueScheduleEntry(
        val round: Int,
        val dateStr: String,
        val opponent: String,
        val venue: String,
        val isNextMatch: Boolean,
        val stageTag: String
    )

    fun toOwnedSkill(template: SkillCardTemplate, uid: String, equipped: Boolean = false): OwnedSkill =
        OwnedSkill(
            id = template.id,
            name = template.name,
            grade = template.grade,
            type = template.type,
            stat = template.stat,
            value = template.value,
            condition = template.condition,
            uid = uid,
            icon = template.icon,
            equipped = equipped
        )

    fun rollRealisticDraftStats(
        role: String,
        trait: String,
        random: Random = Random.Default,
        school: String = "",
        height: Int = if (role == "pitcher") 184 else 179,
        weight: Int = if (role == "pitcher") 82 else 77,
        battingThrowing: String = "우투우타"
    ): Map<String, Int> {
        val isPitcher = role == "pitcher"
        val battingKeys = setOf("contact", "power", "patience", "eye", "launchAngle", "speed")
        val pitchingKeys = setOf(
            "velocity", "control", "movement", "breaking", "pitchMix",
            "pitchCtrl", "kRate", "gbRate", "hrSuppress", "hitSuppress", "pitchStamina"
        )
        val roleTrait = GameCatalog.findTraitById(trait)
        val schoolBonus = if (school.isNotBlank() && school != "RANDOM") GameCatalog.getSchoolBonus(school) else null
        val bodyProfile = GameCatalog.resolveBodyGrowthProfile(height, weight, role)
        val out = mutableMapOf<String, Int>()
        GameCatalog.ALL_STAT_DEFINITIONS.forEach { def ->
            val key = def.key
            val base = when {
                !isPitcher && key in battingKeys -> 31 + random.nextInt(0, 8) // 31..38
                isPitcher && key in pitchingKeys -> 31 + random.nextInt(0, 8) // 31..38
                !isPitcher && key in pitchingKeys -> 26 + random.nextInt(0, 7) // 26..32
                isPitcher && key in battingKeys -> 26 + random.nextInt(0, 7) // 26..32
                else -> 29 + random.nextInt(0, 8) // passive & defense 29..36
            }
            val traitBonus = if (roleTrait != null) {
                roleTrait.statBonuses[key] ?: 0
            } else {
                when (trait) {
                    "power" -> when (key) {
                        "power", "velocity" -> 3
                        "launchAngle", "kRate" -> 2
                        else -> 0
                    }
                    "tech" -> when (key) {
                        "contact", "control" -> 3
                        "eye", "pitchCtrl", "handling" -> 2
                        else -> 0
                    }
                    "workhorse" -> when (key) {
                        "stamina", "pitchStamina", "mental" -> 3
                        "clutch", "teamwork" -> 2
                        else -> 0
                    }
                    else -> 1
                }
            }
            val btBonus = when (battingThrowing) {
                "우투 좌타", "우투좌타" -> when (key) {
                    "vsRHP" -> 2
                    "contact", "speed" -> 1
                    else -> 0
                }
                "좌투좌타" -> when (key) {
                    "vsRHP", "kRate" -> 2
                    "movement" -> 1
                    else -> 0
                }
                "좌투우타" -> when (key) {
                    "vsLHP", "kRate" -> 2
                    "power", "movement" -> 1
                    else -> 0
                }
                "우투양타" -> when (key) {
                    "vsLHP", "vsRHP" -> 2
                    "eye", "reaction" -> 1
                    else -> 0
                }
                else -> when (key) {
                    "vsLHP" -> 2
                    "power", "velocity" -> 1
                    else -> 0
                }
            }
            val schAdd = schoolBonus?.statBonuses?.get(key) ?: 0
            val bodyAdd = bodyProfile.statBonuses[key] ?: 0
            out[key] = (base + traitBonus + btBonus + schAdd + bodyAdd).coerceIn(22, 52)
        }
        return out
    }

    fun createDefaultState(
        name: String = "이제한",
        role: String = "batter",
        pos: String = if (role == "batter") "1B" else "우완 오버",
        school: String = "RANDOM",
        trait: String = "balanced",
        slotId: String = "slot_default",
        jerseyNumber: Int = 7,
        random: Random = Random.Default,
        initialStats: Map<String, Int>? = null,
        height: Int = 0,
        weight: Int = 0,
        battingThrowing: String = ""
    ): GameState {
        val pickedSchool = if (school.isBlank() || school == "RANDOM") {
            GameCatalog.SCHOOLS[random.nextInt(GameCatalog.SCHOOLS.size)].first
        } else {
            school
        }
        val finalHeight = if (height > 0) height.coerceIn(168, 202) else if (role == "pitcher") 184 else 179
        val finalWeight = if (weight > 0) weight.coerceIn(60, 112) else if (role == "pitcher") 82 else 77
        val finalBT = when (battingThrowing.ifBlank {
            if (role == "pitcher" && pos.startsWith("좌완")) "좌투좌타" else "우투우타"
        }) {
            "우투양타", "우투좌타", "우투 좌타" -> "우투 좌타"
            else -> battingThrowing.ifBlank {
                if (role == "pitcher" && pos.startsWith("좌완")) "좌투좌타" else "우투우타"
            }
        }
        val initialPitchingRole = if (role == "pitcher") {
            when {
                pos.contains("마무리") || pos == "CP" -> "CP"
                pos.contains("사이드") || pos.contains("언더") -> "RP"
                else -> "SP"
            }
        } else {
            "SP"
        }
        val roleTrait = GameCatalog.findTraitById(trait)
        val traitName = roleTrait?.name ?: when (trait) {
            "power" -> "거포 기대주"
            "tech" -> "천재 테크니션"
            "workhorse" -> "강철 체력"
            else -> "밸런스 루키"
        }
        val traitGrade = roleTrait?.grade ?: "A"
        val traitEffect = roleTrait?.effect ?: when (trait) {
            "power" -> "파워/구속 +3 · 발사각 +2"
            "tech" -> "컨택/제구 +3 · 선구안 +2"
            "workhorse" -> "기초/투구체력 +3 · 멘탈 +2"
            else -> "전 능력치 균형 +1"
        }
        val schoolBonus = GameCatalog.getSchoolBonus(pickedSchool)
        val bodyProfile = GameCatalog.resolveBodyGrowthProfile(finalHeight, finalWeight, role)

        val stats = mutableMapOf<String, Int>()
        val statExp = mutableMapOf<String, Int>()
        if (initialStats != null) {
            GameCatalog.ALL_STAT_DEFINITIONS.forEach { def ->
                val exact = initialStats[def.key] ?: (31 + random.nextInt(0, 8))
                stats[def.key] = exact.coerceIn(1, 100)
                statExp[def.key] = 0
            }
        } else {
            GameCatalog.ALL_STAT_DEFINITIONS.forEach { def ->
                stats[def.key] = 30 + random.nextInt(0, 9)
                statExp[def.key] = 0
            }
            if (roleTrait != null) {
                roleTrait.statBonuses.forEach { (k, v) ->
                    stats[k] = ((stats[k] ?: 32) + v).coerceIn(1, 100)
                }
            } else {
                when (trait) {
                    "power" -> {
                        stats["power"] = (stats["power"] ?: 33) + 3
                        stats["velocity"] = (stats["velocity"] ?: 33) + 3
                        stats["launchAngle"] = (stats["launchAngle"] ?: 33) + 2
                    }
                    "tech" -> {
                        stats["contact"] = (stats["contact"] ?: 33) + 3
                        stats["control"] = (stats["control"] ?: 33) + 3
                        stats["eye"] = (stats["eye"] ?: 33) + 2
                    }
                    "workhorse" -> {
                        stats["stamina"] = (stats["stamina"] ?: 33) + 3
                        stats["pitchStamina"] = (stats["pitchStamina"] ?: 33) + 3
                        stats["mental"] = (stats["mental"] ?: 33) + 2
                    }
                }
            }
            schoolBonus.statBonuses.forEach { (k, v) ->
                stats[k] = ((stats[k] ?: 32) + v).coerceIn(1, 100)
            }
            bodyProfile.statBonuses.forEach { (k, v) ->
                stats[k] = ((stats[k] ?: 32) + v).coerceIn(1, 100)
            }
            when (finalBT) {
                "우투 좌타", "우투좌타" -> {
                    stats["vsRHP"] = ((stats["vsRHP"] ?: 32) + 2).coerceIn(1, 100)
                    stats["contact"] = ((stats["contact"] ?: 32) + 1).coerceIn(1, 100)
                    stats["speed"] = ((stats["speed"] ?: 32) + 1).coerceIn(1, 100)
                }
                "좌투좌타" -> {
                    stats["vsRHP"] = ((stats["vsRHP"] ?: 32) + 2).coerceIn(1, 100)
                    stats["kRate"] = ((stats["kRate"] ?: 32) + 2).coerceIn(1, 100)
                }
                "좌투우타" -> {
                    stats["vsLHP"] = ((stats["vsLHP"] ?: 32) + 2).coerceIn(1, 100)
                    stats["power"] = ((stats["power"] ?: 32) + 1).coerceIn(1, 100)
                    stats["kRate"] = ((stats["kRate"] ?: 32) + 1).coerceIn(1, 100)
                }
                else -> {
                    stats["vsLHP"] = ((stats["vsLHP"] ?: 32) + 2).coerceIn(1, 100)
                    stats["power"] = ((stats["power"] ?: 32) + 1).coerceIn(1, 100)
                }
            }
        }

        val starterSkills = listOf(
            toOwnedSkill(GameCatalog.SKILL_CARDS_DB[0], "u_1", equipped = true),
            toOwnedSkill(GameCatalog.SKILL_CARDS_DB[10], "u_2", equipped = true),
            toOwnedSkill(GameCatalog.SKILL_CARDS_DB[25], "u_3", equipped = false)
        )

        val equippedSlots = GameCatalog.EQUIPMENT_SLOTS.associateWith { null }
        val initStandings = buildInitialStandings(0, pickedSchool)
        val opponents = initStandings.map { it.teamName }.filter { it != pickedSchool }
        val nextOpp = opponents.firstOrNull() ?: "휘문고"

        val wPicked = GameCatalog.WEATHERS_DB[random.nextInt(GameCatalog.WEATHERS_DB.size)]
        val baseState = GameState(
            version = "2.0",
            soundEnabled = true,
            player = PlayerProfile(
                name = name.trim().ifEmpty { "이제한" },
                role = role,
                pos = pos,
                school = pickedSchool,
                team = pickedSchool,
                gradeYear = 1,
                age = 17,
                height = finalHeight,
                weight = finalWeight,
                fameRank = "야구부 막내",
                famePoints = 10,
                academic = "F",
                injuryRisk = "정상",
                outlook = "기회가 오는 날에 나간다",
                leagueIdx = 0,
                contractYears = 3,
                salary = 0L,
                jerseyNumber = jerseyNumber.coerceIn(1, 99),
                traitId = trait,
                traitName = traitName,
                traitGrade = traitGrade,
                traitEffect = traitEffect,
                schoolBonusLabel = "${schoolBonus.archetype} · ${schoolBonus.effectLabel}",
                schoolTrainingBonusPct = schoolBonus.trainingBonusPct,
                bodyType = bodyProfile.bodyType,
                growthStyle = bodyProfile.growthStyle,
                growthStyleBonus = bodyProfile.bonusLabel,
                battingThrowing = finalBT
            ),
            date = GameDate(
                year = 2026,
                month = 3,
                day = 8,
                dow = 0,
                timeSlot = "야간",
                draftDday = 926,
                daysToNextMatch = 7,
                nextMatchDateStr = "3/15 · 2경기",
                nextOpponent = nextOpp
            ),
            resources = Resources(
                money = 35_000L,
                dia = 10,
                hp = 75,
                maxHp = 100,
                motivation = 100,
                condition = 99,
                rerollLeft = 2
            ),
            stats = stats,
            statExp = statExp,
            yearStartStats = stats.toMap(),
            yearlyStatHistory = emptyList(),
            pitches = listOf(
                PitchType("포심", "주무기", "D", 70),
                PitchType("체인지업", "결정구", "D", 60)
            ),
            skills = starterSkills,
            equippedItems = equippedSlots,
            ownedItems = emptyList(),
            ownedFacilities = emptyList(),
            bonds = GameCatalog.INITIAL_BONDS,
            trophies = GameCatalog.TROPHIES_DB,
            claimedQuestIds = emptyList(),
            missions = generateMonthlyAndSeasonMissions(),
            seasonStats = PlayerSeasonStats(),
            careerStats = PlayerSeasonStats(),
            gameLogs = emptyList(),
            newsHeadline = "전국 고교야구 주말리그 개막 임박!",
            newsArchive = GameCatalog.DEFAULT_NEWS_ARCHIVE,
            teamStandings = initStandings,
            activeSlotId = slotId,
            fans = 0,
            relationshipStatus = "싱글",
            spouseName = null,
            facilityLevels = mapOf("batting" to 1, "pitching" to 1, "defense" to 1),
            discoveredSkillIds = starterSkills.map { it.id }.distinct(),
            partTimeJobs = GameCatalog.INITIAL_PART_TIME_JOBS,
            isFuturesLeague = false,
            battingOrder = 4,
            rivalName = GameCatalog.RIVAL_NAMES[random.nextInt(GameCatalog.RIVAL_NAMES.size)],
            rivalOvr = 63,
            investments = emptyMap(),
            mode = "PLAYER",
            almaMater = pickedSchool,
            injuryWeeks = 0,
            slumpScore = 0,
            hofInducted = false,
            managerProspectName = "차세대 에이스",
            managerProspectOvr = 64,
            weatherName = wPicked.name,
            weatherIcon = wPicked.icon,
            venue = GameCatalog.VENUES_DB[random.nextInt(GameCatalog.VENUES_DB.size)],
            activeBuffId = GameCatalog.RANDOM_BUFFS_DB[random.nextInt(GameCatalog.RANDOM_BUFFS_DB.size)].id,
            activeBuffMonthsLeft = 1,
            allStarFanVotes = 0,
            allStarVoteRank = 99,
            allStarSelected = false,
            ownedClubName = pickedSchool,
            pitchingRole = initialPitchingRole,
            careerMoments = listOf("${pickedSchool} 1학년 야구부 입단 · 신인 커리어 개시"),
            academyName = "${name.trim().ifEmpty { "이제한" }} 베이스볼 아카데미",
            academyDisciples = listOf(AcademyDisciple("서준호 (18세 · 유격수)", "S급 제자", "드래프트 대기")),
            selectedUniverseOrigin = "kr_hs"
        )
        return baseState.copy(currentTrainings = generate4Trainings(baseState, random))
    }

    fun buildInitialStandings(leagueIdx: Int, myTeam: String): List<TeamStanding> {
        val teams = GameCatalog.LEAGUES.getOrElse(leagueIdx) { GameCatalog.LEAGUES[0] }.teams
        return buildInitialStandingsForTeams(teams, myTeam)
    }

    fun buildInitialStandingsForTeams(teams: List<String>, myTeam: String): List<TeamStanding> {
        val safeTeams = teams.ifEmpty { GameCatalog.LEAGUES[0].teams }
        val list = if (myTeam in safeTeams) safeTeams else listOf(myTeam) + safeTeams.dropLast(1)
        return list.map { TeamStanding(it, 0, 0) }
    }

    fun getEffectiveLeagueTeams(state: GameState): List<String> =
        GameCatalog.resolveWorldLeagueTrack(state).teams

    fun generateMonthlyAndSeasonMissions(): List<MissionItem> = listOf(
        MissionItem("m_1", "이달의 미션", "이번 달 안타 5개 이상 기록", "hits", 5, 0, 25, card = false, claimed = false),
        MissionItem("m_2", "이달의 미션", "훈련 6회 성실히 수행하기", "trains", 6, 0, 20, card = false, claimed = false),
        MissionItem("m_3", "시즌 미션", "시즌 15경기 이상 출장", "games", 15, 0, 45, card = false, claimed = false),
        MissionItem("m_4", "시즌 미션", "시즌 홈런 3개 또는 탈삼진 20개 달성", "power_or_k", 3, 0, 60, card = false, claimed = false)
    )

    fun computeEffectiveStatsMap(state: GameState): Map<String, Int> {
        val bonuses = HashMap<String, Int>(16)
        state.equippedItems.values.forEach { eqId ->
            if (eqId != null) {
                GameCatalog.EQUIPMENT_BY_ID[eqId]?.bonus?.forEach { (k, v) ->
                    bonuses[k] = (bonuses[k] ?: 0) + v
                }
            }
        }
        state.skills.forEach { sk ->
            if (sk.equipped) {
                val add = (sk.value * 0.5).roundToInt()
                bonuses[sk.stat] = (bonuses[sk.stat] ?: 0) + add
            }
        }
        state.activeBuffId?.let { buffId ->
            GameCatalog.RANDOM_BUFFS_BY_ID[buffId]?.let { buff ->
                bonuses[buff.statKey] = (bonuses[buff.statKey] ?: 0) + buff.delta
            }
        }
        val result = HashMap<String, Int>(GameCatalog.ALL_STAT_DEFINITIONS.size + 4)
        GameCatalog.ALL_STAT_DEFINITIONS.forEach { def ->
            val base = (state.stats[def.key] ?: 20).coerceIn(1, 100)
            result[def.key] = (base + (bonuses[def.key] ?: 0)).coerceAtLeast(1)
        }
        state.stats.forEach { (k, rawBase) ->
            if (!result.containsKey(k)) {
                val base = rawBase.coerceIn(1, 100)
                result[k] = (base + (bonuses[k] ?: 0)).coerceAtLeast(1)
            }
        }
        return result
    }

    fun getEffectiveStat(state: GameState, key: String): Int {
        var value = (state.stats[key] ?: 20).coerceIn(1, 100)
        state.equippedItems.values.forEach { eqId ->
            if (eqId != null) {
                value += GameCatalog.EQUIPMENT_BY_ID[eqId]?.bonus?.get(key) ?: 0
            }
        }
        state.skills.forEach { sk ->
            if (sk.equipped && sk.stat == key) {
                value += (sk.value * 0.5).roundToInt()
            }
        }
        val activeBuff = state.activeBuffId?.let { GameCatalog.RANDOM_BUFFS_BY_ID[it] }
        if (activeBuff != null && activeBuff.statKey == key) {
            value += activeBuff.delta
        }
        return value.coerceAtLeast(1)
    }

    fun getActiveBuff(state: GameState): RandomBuffDefinition? =
        state.activeBuffId?.let { GameCatalog.RANDOM_BUFFS_BY_ID[it] }

    fun getWeatherOption(state: GameState): WeatherOption =
        GameCatalog.WEATHERS_DB.find { it.name == state.weatherName } ?: GameCatalog.WEATHERS_DB.first()

    fun rollRandomEnvironmentAndBuff(state: GameState, random: Random = Random.Default): GameState {
        val weather = GameCatalog.WEATHERS_DB[random.nextInt(GameCatalog.WEATHERS_DB.size)]
        val venue = GameCatalog.VENUES_DB[random.nextInt(GameCatalog.VENUES_DB.size)]
        val buff = GameCatalog.RANDOM_BUFFS_DB[random.nextInt(GameCatalog.RANDOM_BUFFS_DB.size)]
        return state.copy(
            weatherName = weather.name,
            weatherIcon = weather.icon,
            venue = venue,
            activeBuffId = buff.id,
            activeBuffMonthsLeft = 1
        )
    }

    private fun rollDailyWeatherAndVenue(state: GameState, random: Random = Random.Default): GameState {
        val weather = GameCatalog.WEATHERS_DB[random.nextInt(GameCatalog.WEATHERS_DB.size)]
        val venue = GameCatalog.VENUES_DB[random.nextInt(GameCatalog.VENUES_DB.size)]
        return state.copy(
            weatherName = weather.name,
            weatherIcon = weather.icon,
            venue = venue
        )
    }

    fun computeSubStats(state: GameState, precomputed: Map<String, Int>? = null): SubStats {
        val eff = precomputed ?: computeEffectiveStatsMap(state)
        val contact = eff["contact"] ?: 20
        val power = eff["power"] ?: 20
        val velocity = eff["velocity"] ?: 20
        val control = eff["control"] ?: 20
        val range = eff["range"] ?: 20
        val arm = eff["arm"] ?: 20
        val speed = eff["speed"] ?: 20
        val mental = eff["mental"] ?: 20
        return SubStats(
            exitVelo = (power * 0.85 + contact * 0.15).roundToInt().coerceAtLeast(1),
            eyeDiscipline = (contact * 0.6 + mental * 0.4).roundToInt().coerceAtLeast(1),
            fastballVelo = (velocity * 0.8 + power * 0.2).roundToInt().coerceAtLeast(1),
            breakingBall = (control * 0.7 + mental * 0.3).roundToInt().coerceAtLeast(1),
            rangeFactor = (range * 0.65 + speed * 0.35).roundToInt().coerceAtLeast(1),
            armStrength = (arm * 0.5 + power * 0.5).roundToInt().coerceAtLeast(1),
            stealSense = (speed * 0.7 + mental * 0.3).roundToInt().coerceAtLeast(1),
            clutchFocus = (mental * 0.75 + contact * 0.25).roundToInt().coerceAtLeast(1)
        )
    }

    fun getFanGoalTarget(level: Int): Int {
        val presets = listOf(
            1_000, 3_000, 5_000, 10_000, 20_000, 30_000, 50_000,
            100_000, 200_000, 300_000, 500_000, 1_000_000
        )
        val lv = max(1, level)
        return if (lv <= presets.size) presets[lv - 1] else 1_000_000 + (lv - presets.size) * 500_000
    }

    fun checkDynamicFanMilestone(state: GameState): Pair<GameState, String?> {
        var curLevel = state.fanGoalLevel.coerceAtLeast(1)
        var curMoney = state.resources.money
        var curMot = state.resources.motivation
        var curCond = state.resources.condition
        var curNews = state.newsArchive
        var headline = state.newsHeadline
        var notice: String? = null
        var clearedCount = 0

        while (state.fans >= getFanGoalTarget(curLevel) && clearedCount < 10) {
            val clearedTarget = getFanGoalTarget(curLevel)
            val bonusMoney = max(100_000L, clearedTarget * 150L)
            curMoney += bonusMoney
            curMot = (curMot + 10).coerceAtMost(100)
            curCond = (curCond + 4).coerceAtMost(100)
            curLevel++
            clearedCount++
            val nextTarget = getFanGoalTarget(curLevel)
            val msg = "🎉 [팬 목표 달성!] 팬 ${GameCatalog.formatNumber(clearedTarget)}명 돌파! (+${GameCatalog.formatNumber(bonusMoney)}원 · 다음 목표 ${GameCatalog.formatNumber(nextTarget)}명)"
            headline = msg
            curNews = (listOf(NewsArticle("팬 마일스톤", msg, "팬덤 성장 보상으로 보너스 및 동기부여(+10%)가 지급되었습니다.", "${state.date.month}/${state.date.day}")) + curNews).take(25)
            notice = msg
        }

        return if (clearedCount > 0) {
            state.copy(
                fanGoalLevel = curLevel,
                resources = state.resources.copy(money = curMoney, motivation = curMot, condition = curCond),
                newsHeadline = headline,
                newsArchive = curNews
            ) to notice
        } else {
            state to null
        }
    }

    fun calcRealisticFanGain(
        leagueIdx: Int,
        isFutures: Boolean,
        hits: Int = 0,
        hr: Int = 0,
        rbi: Int = 0,
        so: Int = 0,
        isChamp: Boolean = false,
        isIntl: Boolean = false
    ): Int {
        val baseMult = when {
            leagueIdx <= 2 -> 0.03
            leagueIdx == 3 -> 0.08
            leagueIdx == 4 -> 0.45
            leagueIdx in 5..6 -> 0.75
            else -> 1.4
        }
        val tierMult = if (isFutures) 0.25 else 1.0
        var rawPoints = (hits * 14) + (hr * 65) + (rbi * 12) + (so * 10)
        if (isChamp) rawPoints += 400
        if (isIntl) rawPoints += 250
        val gained = (rawPoints * baseMult * tierMult).toInt()
        val capped = when {
            leagueIdx <= 2 -> gained.coerceAtMost(if (isIntl || isChamp) 120 else 18)
            leagueIdx == 3 -> gained.coerceAtMost(if (isIntl || isChamp) 250 else 45)
            else -> gained
        }
        return max(0, capped)
    }

    fun buildSeasonArchiveEntry(state: GameState): SeasonArchiveEntry? {
        val s = state.seasonStats
        if (s.games <= 0) return null
        val leagueName = GameCatalog.LEAGUES.getOrElse(state.player.leagueIdx) { GameCatalog.LEAGUES[0] }.name
        val avg = if (s.ab > 0) String.format(java.util.Locale.US, "%.3f", s.hits.toDouble() / s.ab).removePrefix("0") else ".000"
        val era = if (s.ipOuts > 0) String.format(java.util.Locale.US, "%.2f", (s.er * 27.0) / s.ipOuts) else "0.00"
        return SeasonArchiveEntry(
            year = state.date.year,
            age = state.player.age,
            leagueName = leagueName,
            teamName = state.player.team,
            games = s.games,
            avg = avg,
            hits = s.hits,
            hr = s.hr,
            rbi = s.rbi,
            era = era
        )
    }

    fun calculateOVR(state: GameState, precomputed: Map<String, Int>? = null): Int {
        val eff = precomputed ?: computeEffectiveStatsMap(state)
        val keys = if (state.player.role == "batter") BATTER_OVR_KEYS else PITCHER_OVR_KEYS
        var sum = 0
        for (i in keys.indices) {
            sum += (eff[keys[i]] ?: 20)
        }
        return (sum.toDouble() / keys.size).roundToInt().coerceAtLeast(1)
    }

    fun getRadarAxes(state: GameState, precomputed: Map<String, Int>? = null): List<RadarAxis> {
        val eff = precomputed ?: computeEffectiveStatsMap(state)
        return if (state.player.role == "batter") {
            listOf(
                RadarAxis("타격", (((eff["contact"] ?: 20) + (eff["eye"] ?: 20)) / 2.0).roundToInt()),
                RadarAxis("파워", eff["power"] ?: 20),
                RadarAxis("스피드", eff["speed"] ?: 20),
                RadarAxis("수비", (((eff["range"] ?: 20) + (eff["handling"] ?: 20)) / 2.0).roundToInt()),
                RadarAxis("송구", (((eff["throwAcc"] ?: 20) + (eff["arm"] ?: 20)) / 2.0).roundToInt())
            )
        } else {
            listOf(
                RadarAxis("구속", eff["velocity"] ?: 20),
                RadarAxis("제구", eff["control"] ?: 20),
                RadarAxis("구위", (((eff["movement"] ?: 20) + (eff["breaking"] ?: 20)) / 2.0).roundToInt()),
                RadarAxis("체력", eff["pitchStamina"] ?: 20),
                RadarAxis("멘탈", (((eff["mental"] ?: 20) + (eff["clutch"] ?: 20)) / 2.0).roundToInt())
            )
        }
    }

    private val BATTER_OVR_KEYS = listOf("contact", "power", "eye", "speed", "handling", "throwAcc", "clutch")
    private val PITCHER_OVR_KEYS = listOf("velocity", "control", "movement", "breaking", "kRate", "pitchStamina", "mental")

    fun getIncomeMultiplierPct(state: GameState): Int {
        val fameBonus = (state.player.famePoints / 10) * 5
        var cardBonus = 0
        state.skills.filter { it.equipped && it.type == "income" }.forEach { s ->
            cardBonus += s.value
            if (s.stat == "fameIncomePct") cardBonus += fameBonus
        }
        return cardBonus
    }

    fun getActiveFacility(state: GameState): FacilityDefinition? =
        state.ownedFacilities
            .mapNotNull { GameCatalog.FACILITIES_BY_ID[it] }
            .maxByOrNull { it.bonusExp }

    data class CoachCareStatus(
        val badgeLabel: String,
        val expBonusPct: Int,
        val isBuff: Boolean,
        val isDebuff: Boolean,
        val detail: String
    )

    fun getCoachCareStatus(state: GameState): CoachCareStatus {
        val s = state.seasonStats
        val isPitcher = state.player.role == "pitcher"
        return if (isPitcher) {
            val ip = s.ipOuts / 3.0
            if (ip < 3.0) {
                CoachCareStatus(
                    badgeLabel = "✦ 코치 케어 +3%",
                    expBonusPct = 3,
                    isBuff = false,
                    isDebuff = false,
                    detail = "기본 케어 적용 중 (3이닝 이상 투구 시 성적 연동 버프/디버프)"
                )
            } else {
                val era = (s.er * 9.0) / ip.coerceAtLeast(0.33)
                val eraStr = String.format(java.util.Locale.US, "%.2f", era)
                when {
                    era <= 2.80 -> CoachCareStatus(
                        badgeLabel = "✦ 집중케어 +12%",
                        expBonusPct = 12,
                        isBuff = true,
                        isDebuff = false,
                        detail = "ERA $eraStr 호투! 코치 집중 케어 버프 (훈련 EXP +12%)"
                    )
                    era >= 5.00 -> CoachCareStatus(
                        badgeLabel = "⚠ 슬럼프 -6%",
                        expBonusPct = -6,
                        isBuff = false,
                        isDebuff = true,
                        detail = "ERA $eraStr 부진으로 집중 교정 디버프 (훈련 EXP -6%)"
                    )
                    else -> CoachCareStatus(
                        badgeLabel = "✦ 코치 케어 +3%",
                        expBonusPct = 3,
                        isBuff = false,
                        isDebuff = false,
                        detail = "ERA $eraStr 평이함 — 기본 케어 유지 (훈련 EXP +3%)"
                    )
                }
            }
        } else {
            if (s.ab < 10) {
                CoachCareStatus(
                    badgeLabel = "✦ 코치 케어 +3%",
                    expBonusPct = 3,
                    isBuff = false,
                    isDebuff = false,
                    detail = "기본 케어 적용 중 (10타수 이상 시 성적 연동 버프/디버프)"
                )
            } else {
                val avg = s.hits.toDouble() / s.ab
                val avgStr = String.format(java.util.Locale.US, "%.3f", avg).removePrefix("0")
                when {
                    avg >= 0.300 -> CoachCareStatus(
                        badgeLabel = "✦ 집중케어 +12%",
                        expBonusPct = 12,
                        isBuff = true,
                        isDebuff = false,
                        detail = "타율 $avgStr 맹타! 코치 집중 케어 버프 (훈련 EXP +12%)"
                    )
                    avg < 0.220 -> CoachCareStatus(
                        badgeLabel = "⚠ 슬럼프 -6%",
                        expBonusPct = -6,
                        isBuff = false,
                        isDebuff = true,
                        detail = "타율 $avgStr 부진으로 집중 교정 디버프 (훈련 EXP -6%)"
                    )
                    else -> CoachCareStatus(
                        badgeLabel = "✦ 코치 케어 +3%",
                        expBonusPct = 3,
                        isBuff = false,
                        isDebuff = false,
                        detail = "타율 $avgStr 평이함 — 기본 케어 유지 (훈련 EXP +3%)"
                    )
                }
            }
        }
    }

    fun getTrainingExpMultiplierPct(state: GameState): Int {
        // 훈련 시설은 중복 적용되지 않으며, 보유 시설 중 최고 등급 1개만 적용
        val facBonus = getActiveFacility(state)?.bonusExp ?: 0
        val skillExpBonus = state.skills.filter { it.equipped && it.stat == "expPct" }.sumOf { it.value }
        val coachBonus = getCoachCareStatus(state).expBonusPct
        val schoolExpBonus = state.player.schoolTrainingBonusPct.coerceAtLeast(0)
        val centerLv = getInvestmentLevel(state, "center")
        val investBonus = centerLv * 3
        return facBonus + skillExpBonus + coachBonus + schoolExpBonus + investBonus
    }

    fun getTrainingKey(tr: TrainingOption): String =
        if (tr.isEvent && tr.bondId != null) "bond_${tr.bondId}" else tr.title

    fun getTrainingLevelBonusPct(lv: Int): Int = ((lv.coerceIn(1, 20) - 1) * 10)

    fun getTrainingLevelBonusExp(lv: Int, ovr: Int = 40): Int {
        val clampedLv = lv.coerceIn(1, 20)
        if (clampedLv <= 1) return 0
        val rawBonus = (clampedLv - 1) * 30.0 / 19.0
        val ovrPenalty = ((ovr - 45).coerceAtLeast(0) * 0.011).coerceAtMost(0.55)
        return (rawBonus * (1.0 - ovrPenalty)).roundToInt().coerceIn(0, 30)
    }

    fun getRequiredTrainingXp(lv: Int): Int = when (lv.coerceIn(1, 20)) {
        1 -> 100
        2 -> 350
        3 -> 750
        4 -> 1300
        5 -> 2000
        6 -> 3000
        7 -> 4200
        8 -> 5800
        9 -> 8000
        10 -> 10500
        11 -> 13500
        12 -> 17000
        13 -> 21000
        14 -> 25500
        15 -> 30500
        16 -> 36000
        17 -> 42000
        18 -> 48500
        19 -> 56000
        else -> 56000
    }

    fun generate4Trainings(state: GameState, random: Random = Random.Default): List<TrainingOption> {
        val isBat = state.player.role == "batter"
        val rawPool = if (isBat) {
            listOf(
                TrainingOption("야구 웹툰 정주행", "동기부여, 컨디션이 증가", emptyList(), hpDelta = -6, mot = 12, cond = 8),
                TrainingOption("타격 영상 분석", "우투대응, 좌투대응, 선구안이 증가", listOf("vsRHP", "vsLHP", "eye"), hpDelta = -10),
                TrainingOption("타격 이론 공부", "참을성, 타구각도, 선구안이 증가", listOf("patience", "launchAngle", "eye"), hpDelta = -10),
                TrainingOption("티배팅 & 스윙 궤적 교정", "컨택, 파워, 타구각도가 증가", listOf("contact", "power", "launchAngle"), hpDelta = -13),
                TrainingOption("실전 라이브 배팅 훈련", "클러치, 기세, 파워가 대폭 증가", listOf("clutch", "momentum", "power"), hpDelta = -15),
                TrainingOption("수비 펑고 & 풋워크 훈련", "반응속도, 수비범위, 볼핸들링 증가", listOf("reaction", "range", "handling"), hpDelta = -12),
                TrainingOption("주루 스타트 & 도루 슬라이딩", "주력, 기초체력, 반응속도 증가", listOf("speed", "stamina", "reaction"), hpDelta = -11),
                TrainingOption("야간 편의점·배팅장 아르바이트", "소지금 +12,000원 획득 & 멘탈 증가", listOf("mental"), hpDelta = -11, money = 12_000L),
                TrainingOption("음악 감상", "컨디션, 동기부여, HP 회복", emptyList(), hpDelta = 15, mot = 10, cond = 15)
            )
        } else {
            listOf(
                TrainingOption("메이저리그 투구 영상 분석", "구종제구, 좌타대응, 우타대응 증가", listOf("pitchCtrl", "vsLHB", "vsRHB"), hpDelta = -10),
                TrainingOption("불펜 피칭 60구 투구", "구속, 제구력, 투구체력이 증가", listOf("velocity", "control", "pitchStamina"), hpDelta = -15),
                TrainingOption("변화구 그립 & 회전수 연구", "무브먼트, 브레이킹, 삼진유도 증가", listOf("movement", "breaking", "kRate"), hpDelta = -12),
                TrainingOption("하체 밸런스 & 러닝 트레이닝", "구속, 기초체력, 땅볼유도 증가", listOf("velocity", "stamina", "gbRate"), hpDelta = -12),
                TrainingOption("위기 상황 시뮬레이션 피칭", "클러치, 멘탈, 피홈런억제 증가", listOf("clutch", "mental", "hrSuppress"), hpDelta = -12),
                TrainingOption("야간 스포츠센터 아르바이트", "소지금 +12,000원 획득 & 기초체력 증가", listOf("stamina"), hpDelta = -11, money = 12_000L),
                TrainingOption("음악 감상 & 스트레칭", "컨디션, 동기부여, HP 회복", emptyList(), hpDelta = 16, mot = 10, cond = 15)
            )
        }

        val pool = rawPool.map { tr ->
            if (tr.stats.isEmpty()) {
                tr.copy(lv = 0, prog = 0, reqXp = 0)
            } else {
                val key = getTrainingKey(tr)
                val lv = (state.trainingLevels[key] ?: 1).coerceIn(1, 20)
                val reqXp = getRequiredTrainingXp(lv)
                val prog = if (lv >= 20) reqXp else (state.trainingProgress[key] ?: 0).coerceAtLeast(0)
                tr.copy(lv = lv, prog = prog, reqXp = reqXp)
            }
        }

        return pool.shuffled(random).take(4)
    }

    data class TimeAdvanceOutcome(
        val state: GameState,
        val triggerDraft: Boolean = false,
        val triggerFA: Boolean = false,
        val notice: String? = null,
        val triggerRetirementReview: Boolean = false
    )

    enum class TrainingSoundHint { CLICK, BAT_CRACK, MITT_POP, LEVEL_UP }

    data class TrainingOutcome(
        val newState: GameState,
        val toast: String,
        val triggerDraft: Boolean = false,
        val triggerFA: Boolean = false,
        val soundHint: TrainingSoundHint = TrainingSoundHint.CLICK,
        val multiplier: Int = 1
    )

    fun executeTraining(
        state: GameState,
        idx: Int,
        random: Random = Random.Default
    ): TrainingOutcome {
        if (state.injuryWeeks > 0) {
            return TrainingOutcome(state, "🚑 부상 재활 기간(${state.injuryWeeks}주 남음) 동안은 훈련할 수 없습니다! 재활 기간이 지난 뒤 다음 일정부터 훈련할 수 있습니다.")
        }
        if (state.date.daysToNextMatch <= 0) {
            return TrainingOutcome(state, "오늘은 공식 경기일입니다! 경기를 먼저 완료해야 훈련·휴식·교류가 가능합니다.")
        }
        val tr = state.currentTrainings.getOrNull(idx) ?: return TrainingOutcome(state, "유효하지 않은 훈련입니다.")
        val r = state.resources

        var hpCost = tr.hpDelta
        if (hpCost < 0) {
            val baseRandomCost = if (tr.stats.isNotEmpty()) -(10 + random.nextInt(7)) else tr.hpDelta
            val saveSkill = state.skills.filter { it.equipped && it.stat == "hpSave" }.sumOf { it.value }.coerceAtMost(60)
            hpCost = min(-3, (baseRandomCost * (1.0 - saveSkill * 0.01)).roundToInt())
            if (r.hp < -hpCost) {
                return TrainingOutcome(state, "HP가 부족합니다! (필요 ${-hpCost} / 보유 ${r.hp}) [회복]을 누르세요.")
            }
        }

        val roll = random.nextDouble()
        // 훈련 실패 없음 · 1~5배수 확률: 80% / 10% / 6% / 3% / 1%
        val mult = if (tr.stats.isEmpty()) {
            1
        } else {
            when {
                roll < 0.80 -> 1
                roll < 0.90 -> 2
                roll < 0.96 -> 3
                roll < 0.99 -> 4
                else -> 5
            }
        }
        val multLabel = when (mult) {
            1 -> "💦 착실한 훈련 (1배)"
            2 -> "⚡ 집중 돌파 (2배)"
            3 -> "🔥 한계 돌파! (3배)"
            4 -> "💎 초월 각성! (4배)"
            else -> "👑 전설의 5배 각성!!"
        }

        val motDeltaFromPerf = when {
            tr.stats.isEmpty() -> 0
            mult >= 3 -> 10
            mult == 2 -> 2
            r.condition < 40 -> -2
            else -> 1
        }
        val condDeltaFromPerf = when {
            tr.stats.isEmpty() -> 0
            mult >= 3 -> 4
            mult == 2 -> 1
            else -> -2
        }

        val workingStats = state.stats.toMutableMap()
        val workingExp = state.statExp.toMutableMap()
        val workingTrainLevels = state.trainingLevels.toMutableMap()
        val workingTrainProg = state.trainingProgress.toMutableMap()
        val leveledUp = mutableListOf<String>()
        var trainLevelUpMsg: String? = null
        var gainedTrainXp = 0

        if (tr.stats.isNotEmpty()) {
            val trainKey = getTrainingKey(tr)
            var curTrainLv = (workingTrainLevels[trainKey] ?: 1).coerceIn(1, 20)
            var curTrainXp = if (curTrainLv >= 20) 0 else (workingTrainProg[trainKey] ?: 0).coerceAtLeast(0)
            val curOvr = calculateOVR(state)
            val trainLevelBonusExp = getTrainingLevelBonusExp(curTrainLv, curOvr)

            val baseExp = 1 + trainLevelBonusExp
            val multPct = getTrainingExpMultiplierPct(state)
            val gainedExp = max(1, (baseExp * mult.toDouble() * (1.0 + multPct / 100.0)).roundToInt())
            tr.stats.forEach { key ->
                if (applyStatExp(workingStats, workingExp, key, gainedExp)) {
                    leveledUp.add(GameCatalog.getStatKoreanName(key))
                }
            }

            if (curTrainLv < 20) {
                val xpRoll = random.nextInt(1, 101)
                val baseTrainXp = when {
                    xpRoll <= 82 -> 1                      // 1 XP (82%)
                    xpRoll <= 95 -> random.nextInt(2, 4)   // 2~3 XP (13%)
                    xpRoll <= 99 -> random.nextInt(4, 7)   // 4~6 XP (4%)
                    else -> random.nextInt(7, 12)          // 7~11 XP (1% 극악 대박)
                } + if (mult in 4..5) 1 else 0
                gainedTrainXp = baseTrainXp
                curTrainXp += gainedTrainXp
                var reqXp = getRequiredTrainingXp(curTrainLv)
                while (curTrainLv < 20 && curTrainXp >= reqXp) {
                    curTrainXp -= reqXp
                    curTrainLv += 1
                    trainLevelUpMsg = "🎉 [${tr.title}] Lv.$curTrainLv 달성! (추가EXP +${getTrainingLevelBonusExp(curTrainLv, curOvr)})"
                    reqXp = getRequiredTrainingXp(curTrainLv)
                }
                workingTrainLevels[trainKey] = curTrainLv
                workingTrainProg[trainKey] = if (curTrainLv >= 20) 0 else curTrainXp
            } else {
                workingTrainLevels[trainKey] = 20
                workingTrainProg[trainKey] = 0
            }
        }

        val statLevelUpMotBonus = if (mult in 1..2) leveledUp.size * 3 + (if (trainLevelUpMsg != null) 4 else 0) else 0
        val statLevelUpCondBonus = if (mult in 1..2 && (leveledUp.isNotEmpty() || trainLevelUpMsg != null)) 2 else 0
        val nextHp = (r.hp + hpCost).coerceIn(0, r.maxHp)
        val nextMot = (r.motivation + tr.mot + motDeltaFromPerf + statLevelUpMotBonus).coerceIn(10, 100)
        val nextCond = (r.condition + tr.cond + condDeltaFromPerf + statLevelUpCondBonus).coerceIn(10, 100)

        var nextMoney = r.money
        var seasonEarned = state.seasonStats.moneyEarned
        var careerEarned = state.careerStats.moneyEarned
        val trainXpSuffix = if (gainedTrainXp > 0) " · 훈련XP +$gainedTrainXp" else ""
        var toastMsg = when {
            tr.stats.isEmpty() -> "${tr.title} 완료! (HP ${if (hpCost >= 0) "+$hpCost" else "$hpCost"})"
            leveledUp.isNotEmpty() -> "$multLabel · [${leveledUp.joinToString(", ")}] 상승!$trainXpSuffix (HP $hpCost)"
            else -> "$multLabel · ${tr.title} 완료$trainXpSuffix (HP $hpCost)"
        }
        if (trainLevelUpMsg != null) {
            toastMsg = "$trainLevelUpMsg | $toastMsg"
        }

        if (tr.money > 0L) {
            val incomePct = getIncomeMultiplierPct(state)
            val earned = (tr.money * (1.0 + incomePct / 100.0)).roundToInt().toLong()
            nextMoney += earned
            seasonEarned += earned
            careerEarned += earned
            toastMsg = "아르바이트 완료! +${GameCatalog.formatNumber(earned)}원 획득 (수익보너스 +$incomePct%)$trainXpSuffix"
            if (trainLevelUpMsg != null) toastMsg = "$trainLevelUpMsg | $toastMsg"
        }

        var nextBonds = state.bonds
        if (tr.isEvent && tr.bondId != null) {
            nextBonds = state.bonds.map { b ->
                if (b.id == tr.bondId) {
                    val newAff = min(b.maxAff, b.aff + 12)
                    toastMsg = "${b.name} 교우도 상승! ($newAff/${b.maxAff}) $multLabel"
                    if (trainLevelUpMsg != null) toastMsg = "$trainLevelUpMsg | $toastMsg"
                    b.copy(aff = newAff)
                } else b
            }
        }

        val soundHint = when {
            trainLevelUpMsg != null || (tr.isEvent && tr.bondId != null) || leveledUp.isNotEmpty() || mult >= 3 -> TrainingSoundHint.LEVEL_UP
            "power" in tr.stats || "contact" in tr.stats -> TrainingSoundHint.BAT_CRACK
            "velocity" in tr.stats || "control" in tr.stats -> TrainingSoundHint.MITT_POP
            else -> TrainingSoundHint.CLICK
        }

        var nextState = state.copy(
            resources = r.copy(hp = nextHp, motivation = nextMot, condition = nextCond, money = nextMoney),
            stats = workingStats,
            statExp = workingExp,
            trainingLevels = workingTrainLevels,
            trainingProgress = workingTrainProg,
            bonds = nextBonds,
            seasonStats = state.seasonStats.copy(trains = state.seasonStats.trains + 1, moneyEarned = seasonEarned),
            careerStats = state.careerStats.copy(trains = state.careerStats.trains + 1, moneyEarned = careerEarned)
        )
        nextState = updateMissionProgress(nextState, "trains", 1)

        val adv = advanceTimeSlot(nextState, random, applyDailyFormSwing = mult < 3)
        val (autoSynced, investNotice) = syncAutoInvestments(adv.state)

        // Ultra-rare surprise fan event triggered organically (~0.5% chance per training when fans >= 500)
        var finalState = autoSynced
        var surpriseFanNotice: String? = null
        if (finalState.fans >= 500 && random.nextDouble() < 0.005) {
            val bonusFans = (max(200, (finalState.fans * 0.06).toInt())).coerceAtMost(25_000)
            val bonusMoney = (max(300_000L, bonusFans * 1_200L)).coerceAtMost(50_000_000L)
            val eventTitles = listOf(
                "야구장 깜짝 팬미팅 대성공",
                "SNS 직캠 바이럴 폭발",
                "지역 방송 특집 인터뷰 화제",
                "팬클럽 서프라이즈 커피차 응원"
            )
            val eventTitle = eventTitles[random.nextInt(eventTitles.size)]
            val eventHeadline = "🎉 [돌발 팬이벤트] $eventTitle! (팬 +${GameCatalog.formatNumber(bonusFans)} · +${GameCatalog.formatNumber(bonusMoney)}원)"
            val article = NewsArticle(
                category = "돌발 팬이벤트",
                title = eventHeadline,
                body = "${finalState.player.name} 선수의 $eventTitle 소식이 화제를 모으며 팬 +${GameCatalog.formatNumber(bonusFans)}명, 스폰서 보너스 +${GameCatalog.formatNumber(bonusMoney)}원, 동기부여가 크게 상승했습니다.",
                dateStr = "${finalState.date.month}/${finalState.date.day}"
            )
            finalState = finalState.copy(
                fans = finalState.fans + bonusFans,
                resources = finalState.resources.copy(
                    money = finalState.resources.money + bonusMoney,
                    motivation = min(100, finalState.resources.motivation + 15)
                ),
                newsHeadline = eventHeadline,
                newsArchive = (listOf(article) + finalState.newsArchive).take(25)
            )
            surpriseFanNotice = eventHeadline
        }

        val refreshed = finalState.copy(currentTrainings = generate4Trainings(finalState, random))
        val finalToast = surpriseFanNotice ?: adv.notice ?: investNotice ?: toastMsg
        return TrainingOutcome(refreshed, finalToast, adv.triggerDraft, adv.triggerFA, soundHint, mult)
    }

    fun restAndRecover(state: GameState, random: Random = Random.Default): TrainingOutcome {
        if (state.date.daysToNextMatch <= 0) {
            return TrainingOutcome(state, "오늘은 공식 경기일입니다! 경기를 먼저 완료해야 훈련·휴식이 가능합니다.")
        }
        val physioLv = getInvestmentLevel(state, "physio")
        val extraHeal = physioLv * 4
        val r = state.resources
        val nextRes = r.copy(
            hp = min(r.maxHp, r.hp + 38 + extraHeal),
            condition = min(100, r.condition + 12),
            motivation = min(100, r.motivation + 5)
        )
        val healedInjury = if (state.injuryWeeks > 0) max(0, state.injuryWeeks - 1) else 0
        val injuryNote = when {
            state.injuryWeeks > 0 && healedInjury == 0 -> " 부상에서 완쾌해 복귀했습니다!"
            state.injuryWeeks > 0 -> " (부상 재활 잔여 ${healedInjury}주)"
            else -> ""
        }
        val adv = advanceTimeSlot(state.copy(resources = nextRes, injuryWeeks = healedInjury), random, applyDailyFormSwing = false)
        val (autoSynced, _) = syncAutoInvestments(adv.state)
        val refreshed = autoSynced.copy(currentTrainings = generate4Trainings(autoSynced, random))
        val msg = adv.notice ?: "충분한 휴식으로 HP +${38 + extraHeal}, 컨디션이 회복되었습니다.$injuryNote"
        return TrainingOutcome(refreshed, msg, adv.triggerDraft, adv.triggerFA)
    }

    fun shouldAutoTrainRecover(state: GameState): Boolean =
        state.date.daysToNextMatch == 1 || state.resources.hp < 22

    fun rerollTrainings(state: GameState, random: Random = Random.Default): Pair<GameState, String> {
        if (state.resources.rerollLeft <= 0) {
            return state to "남은 훈련 변경 횟수가 없습니다. 일요일에 충전됩니다."
        }
        val next = state.copy(
            resources = state.resources.copy(rerollLeft = state.resources.rerollLeft - 1),
            currentTrainings = generate4Trainings(state, random)
        )
        return next to "훈련 목록을 새로고침했습니다."
    }

    fun advanceTimeSlot(
        state: GameState,
        random: Random = Random.Default,
        applyDailyFormSwing: Boolean = true
    ): TimeAdvanceOutcome {
        val d = state.date
        val p = state.player

        if (d.timeSlot == "주간") {
            return TimeAdvanceOutcome(state.copy(date = d.copy(timeSlot = "야간")))
        }

        var nextDay = d.day + 1
        var nextMonth = d.month
        var nextYear = d.year
        val nextDow = (d.dow + 1) % 7
        val nextDraftDday = if (p.leagueIdx <= 2 && d.draftDday > 0) d.draftDday - 1 else d.draftDday
        val nextReroll = if (nextDow == 0) 2 else state.resources.rerollLeft
        val nextMatchDays = max(0, d.daysToNextMatch - 1)

        var nextMissions = state.missions
        var nextPlayer = p
        var nextSeasonStats = state.seasonStats
        var nextStandings = state.teamStandings
        var nextRivalOvr = state.rivalOvr
        var nextStats = state.stats
        var nextFans = state.fans
        var nextMoney = state.resources.money
        var nextProspectOvr = state.managerProspectOvr
        var nextCareerArchive = state.careerArchive
        var nextInjuryWeeks = state.injuryWeeks
        var nextIntlEvent = state.activeIntlEvent
        var nextPostseasonStage = state.activePostseasonStage
        var nextPendingContract = state.pendingContract
        var nextSeasonCompletedYear = state.seasonCompletedYear
        var nextWorldRankings = state.worldRankings
        var nextIsFutures = state.isFuturesLeague
        var nextBattingOrder = state.battingOrder
        var nextOpp = d.nextOpponent
        var nextDaysToMatch = nextMatchDays
        var nextMatchDateStr = d.nextMatchDateStr
        var nextNewsArchive = state.newsArchive
        var nextNewsHeadline = state.newsHeadline
        var nextYearStartStats = state.yearStartStats.ifEmpty { state.stats.toMap() }
        var nextYearlyStatHistory = state.yearlyStatHistory
        var nextBuffId = state.activeBuffId
        var nextBuffMonthsLeft = state.activeBuffMonthsLeft.coerceAtLeast(1)
        var triggerDraft = false
        var triggerFA = false
        var triggerRetirement = false
        var notice: String? = null

        // v13 2회차 감독/구단주 모드 진행
        if (state.mode == "MANAGER") {
            if (random.nextDouble() < 0.45) {
                nextProspectOvr = (state.managerProspectOvr + 1).coerceAtMost(99)
                nextMoney += 150_000L
                nextFans += 2000
                val hl = "👔 [구단 운영] 육성 유망주 '${state.managerProspectName}' OVR $nextProspectOvr 성장! 수익 +150,000원"
                nextNewsHeadline = hl
                nextNewsArchive = (listOf(NewsArticle("구단 운영", hl, "유망주 잠재력이 폭발하며 팬덤과 구단 수익이 크게 늘었습니다.", "$nextMonth/$nextDay")) + nextNewsArchive).take(25)
                notice = hl
            } else {
                nextMoney += 80_000L
                val hl = "👔 [구단 운영] 티켓·중계권 수익 +80,000원 정산 완료"
                nextNewsHeadline = hl
                notice = hl
            }
        } else if (nextInjuryWeeks > 0 && nextDay % 3 == 0) {
            nextInjuryWeeks = (nextInjuryWeeks - 1).coerceAtLeast(0)
            if (nextInjuryWeeks == 0) {
                val hl = "💪 [재활 완쾌] ${nextPlayer.name}, 부상에서 회복해 그라운드 복귀!"
                nextNewsHeadline = hl
                nextNewsArchive = (listOf(NewsArticle("부상 복귀", hl, "집중 재활 훈련을 마치고 정상 컨디션을 되찾았습니다.", "$nextMonth/$nextDay")) + nextNewsArchive).take(25)
                notice = hl
            }
        }

        if (nextDay > 30) {
            nextDay = 1
            nextMonth++
            nextMissions = generateMonthlyAndSeasonMissions()
            nextBuffMonthsLeft -= 1
            if (nextBuffMonthsLeft <= 0 || nextBuffId == null || nextBuffId !in GameCatalog.RANDOM_BUFFS_BY_ID) {
                nextBuffId = GameCatalog.RANDOM_BUFFS_DB[random.nextInt(GameCatalog.RANDOM_BUFFS_DB.size)].id
                nextBuffMonthsLeft = 1
            }

            if (nextMonth > 12) {
                buildSeasonArchiveEntry(
                    state.copy(
                        player = nextPlayer,
                        date = d.copy(year = nextYear, month = 12, day = 30),
                        seasonStats = nextSeasonStats
                    )
                )?.let { archived ->
                    nextCareerArchive = (nextCareerArchive + archived).takeLast(30)
                }
                val completedYearGains = GameCatalog.ALL_STAT_DEFINITIONS.mapNotNull { def ->
                    val endVal = nextStats[def.key] ?: 30
                    val startVal = nextYearStartStats[def.key] ?: endVal
                    val diff = endVal - startVal
                    if (diff != 0) def.key to diff else null
                }.toMap()
                nextYearlyStatHistory = (nextYearlyStatHistory + YearlyStatSnapshot(
                    year = d.year,
                    gains = completedYearGains
                )).takeLast(25)

                val (updatedRanks, rankArticle) = updateAnnualWorldRankings(
                    state = state.copy(
                        player = nextPlayer,
                        stats = nextStats,
                        seasonStats = nextSeasonStats,
                        worldRankings = nextWorldRankings
                    ),
                    completedYear = d.year,
                    random = random
                )
                nextWorldRankings = updatedRanks
                if (rankArticle != null) {
                    nextNewsHeadline = rankArticle.title
                    nextNewsArchive = (listOf(rankArticle) + nextNewsArchive).take(25)
                }

                nextMonth = 1
                nextYear++
                nextRivalOvr = (state.rivalOvr + random.nextInt(2, 4)).coerceAtMost(96)
                nextPostseasonStage = null
                nextSeasonCompletedYear = null

                val pending = nextPendingContract
                if (pending != null && pending.effectiveYear <= nextYear) {
                    val pendingProbe = state.copy(
                        player = nextPlayer.copy(
                            leagueIdx = pending.leagueIdx,
                            worldLeagueId = pending.worldLeagueId,
                            team = pending.team
                        )
                    )
                    val newTrack = GameCatalog.resolveWorldLeagueTrack(pendingProbe)
                    val newConfig = GameCatalog.getLeagueTournamentConfig(newTrack.id)
                    val oppPool = newTrack.teams.filter { it != pending.team }
                    nextOpp = if (oppPool.isNotEmpty()) oppPool[random.nextInt(oppPool.size)] else pending.team
                    nextPlayer = nextPlayer.copy(
                        leagueIdx = pending.leagueIdx,
                        worldLeagueId = pending.worldLeagueId,
                        team = pending.team,
                        contractYears = pending.contractYears,
                        salary = pending.salary,
                        contractOptions = pending.contractOptions,
                        gradeYear = if (pending.worldLeagueId == "kr_hs") max(1, nextPlayer.gradeYear) else 0,
                        age = nextPlayer.age + 1
                    )
                    nextIsFutures = pending.isFuturesLeague
                    nextBattingOrder = pending.battingOrder
                    nextSeasonStats = PlayerSeasonStats()
                    nextStandings = buildInitialStandingsForTeams(newTrack.teams, pending.team)
                    nextDaysToMatch = 6
                    nextMatchDateStr = "${newConfig.seasonStartMonth}월 개막 · 1/7 ${newTrack.shortName} 개막전"
                    nextPendingContract = null

                    val joinHeadline = "🆕 [${nextYear}시즌 개막 입단] ${nextPlayer.name}, ${pending.team}(${newTrack.shortName}) 공식 합류!"
                    val joinArticle = NewsArticle(
                        category = "개막 입단",
                        title = joinHeadline,
                        body = "${nextYear}년 새 시즌(${newConfig.scheduleSummary})을 맞아 ${pending.team} 소속으로 정식 등록되었습니다. 새 일정과 새 시즌 성적 기록이 시작됩니다.",
                        dateStr = "$nextMonth/$nextDay"
                    )
                    nextNewsHeadline = joinHeadline
                    nextNewsArchive = (listOf(joinArticle) + nextNewsArchive).take(25)
                    notice = joinHeadline
                } else if (nextPlayer.leagueIdx >= 3 || nextPlayer.worldLeagueId != "kr_hs") {
                    val curTrack = GameCatalog.resolveWorldLeagueTrack(state.copy(player = nextPlayer))
                    val curConfig = GameCatalog.getLeagueTournamentConfig(curTrack.id)
                    val oppPool = curTrack.teams.filter { it != nextPlayer.team }
                    nextOpp = if (oppPool.isNotEmpty()) oppPool[random.nextInt(oppPool.size)] else nextPlayer.team
                    nextPlayer = nextPlayer.copy(
                        age = nextPlayer.age + 1,
                        contractYears = max(1, nextPlayer.contractYears - 1)
                    )
                    nextSeasonStats = PlayerSeasonStats()
                    nextStandings = buildInitialStandingsForTeams(curTrack.teams, nextPlayer.team)
                    nextDaysToMatch = 6
                    nextMatchDateStr = "${curConfig.seasonStartMonth}월 개막 · 1/7 ${curTrack.shortName} 개막전"
                }

                // v13 38세 이후 에이징 커브 자동 적용
                if (state.mode == "PLAYER" && nextPlayer.age >= 38) {
                    val (agedStats, drop) = applyAgingCurve(nextStats, nextPlayer.age, state.investments["physio"] == true)
                    nextStats = agedStats
                    val hl = "⏳ [에이징 커브] 만 ${nextPlayer.age}세 신체 능력 자연 하락 (-$drop · 멘탈 +1)"
                    nextNewsHeadline = hl
                    nextNewsArchive = (listOf(NewsArticle("에이징 커브", hl, "전성기를 지나 신체 능력치가 자연 하향되었지만 베테랑 노련미(멘탈)가 상승했습니다.", "$nextMonth/$nextDay")) + nextNewsArchive).take(25)
                    if (notice == null) notice = hl
                }
                nextYearStartStats = nextStats.toMap()
            }

            if (nextPlayer.worldLeagueId == "kr_hs" && nextPlayer.leagueIdx < 2 && nextMonth == 3) {
                val newGrade = nextPlayer.gradeYear + 1
                val newLeagueIdx = nextPlayer.leagueIdx + 1
                nextPlayer = nextPlayer.copy(gradeYear = newGrade, age = nextPlayer.age + 1, leagueIdx = newLeagueIdx)
                nextSeasonStats = PlayerSeasonStats()
                nextStandings = buildInitialStandings(newLeagueIdx, nextPlayer.team)
                nextSeasonCompletedYear = null
                nextPostseasonStage = null
                nextDaysToMatch = 6
                nextMatchDateStr = "3/7 · 정규전"
                notice = "축하합니다! 고교 ${newGrade}학년으로 진급했습니다."
            }

            // v12 실제 주기 국제대회 자동 소집 체크
            if (state.mode == "PLAYER" && nextIntlEvent == null) {
                val probeState = state.copy(player = nextPlayer, stats = nextStats)
                val ovrNow = calculateOVR(probeState)
                val matched = getActiveIntlTournamentsForYear(nextYear).firstOrNull { tr ->
                    tr.month == nextMonth &&
                        isEligibleForTournament(probeState, tr.id) &&
                        ovrNow >= tr.minOvr
                }
                if (matched != null) {
                    nextIntlEvent = matched.name
                    val headline = "🇰🇷 [국제대회 소집] ${nextPlayer.name}, ${matched.name} 대표팀 합류!"
                    val article = NewsArticle(
                        category = "국가대표",
                        title = headline,
                        body = "${nextYear}년 ${matched.month}월 열리는 ${matched.name} 대회 대한민국 대표팀 명단에 선발되었습니다! 다음 경기는 국제대회로 진행됩니다.",
                        dateStr = "$nextMonth/$nextDay"
                    )
                    nextNewsHeadline = headline
                    nextNewsArchive = (listOf(article) + nextNewsArchive).take(25)
                    if (notice == null) {
                        notice = "🇰🇷 ${matched.name} 국가대표팀에 소집되었습니다!"
                    }
                }
            }
        }

        // 리그/포스트시즌 일정 종료 후에만 드래프트 및 FA 시장 개방 (다음 연도 입단 예약)
        val probeForWindow = state.copy(
            player = nextPlayer,
            seasonStats = nextSeasonStats,
            activePostseasonStage = nextPostseasonStage,
            activeIntlEvent = nextIntlEvent,
            pendingContract = nextPendingContract,
            seasonCompletedYear = nextSeasonCompletedYear
        )
        val activeTrack = GameCatalog.resolveWorldLeagueTrack(probeForWindow)
        val activeConfig = GameCatalog.getLeagueTournamentConfig(activeTrack.id)
        val isDraftTrack = (nextPlayer.worldLeagueId == "kr_hs" && nextPlayer.gradeYear >= 3 && nextPlayer.leagueIdx <= 2) ||
            (nextPlayer.worldLeagueId in listOf("kr_col", "jp_hs", "jp_col", "us_hs", "us_col"))
        val isProTrack = !isDraftTrack && nextPlayer.leagueIdx >= 3
        val scheduleCompletedForYear = (nextSeasonCompletedYear == nextYear || nextSeasonStats.games >= activeConfig.regularGames) &&
            nextPostseasonStage == null &&
            nextIntlEvent == null &&
            nextPendingContract == null

        if (isDraftTrack && nextMonth >= activeConfig.offseasonStartMonth && scheduleCompletedForYear && state.draftedYear != nextYear) {
            triggerDraft = true
        } else if (state.mode == "PLAYER" && isProTrack && nextMonth >= activeConfig.offseasonStartMonth && nextPlayer.age >= 38 && nextPendingContract == null) {
            triggerRetirement = true
        } else if (isProTrack && nextMonth >= activeConfig.offseasonStartMonth && scheduleCompletedForYear && state.draftedYear != nextYear && state.lastFaProcessedYear != nextYear) {
            triggerFA = true
        }

        val (nextCond, nextMot) = if (applyDailyFormSwing) {
            val ovrBeforeDay = calculateOVR(state)
            val ovrAfterDay = calculateOVR(state.copy(player = nextPlayer, stats = nextStats))
            val leagueAvgDay = getLeagueAverageOvr(state.copy(player = nextPlayer))
            val weatherCondMod = when {
                state.weatherName.contains("폭염") || state.weatherName.contains("폭우") || state.weatherName.contains("강풍") -> -3
                state.weatherName.contains("비") || state.weatherName.contains("흐림") || state.weatherName.contains("황사") -> -1
                state.weatherName.contains("맑음") || state.weatherName.contains("쾌청") -> 1
                else -> 0
            }
            val condSwing = random.nextInt(-4, 4) + weatherCondMod + when {
                state.resources.condition >= 88 -> -2
                state.resources.condition <= 32 -> 2
                else -> 0
            }
            var motSwing = random.nextInt(-4, 4) + when {
                state.resources.motivation >= 88 -> -2
                state.resources.motivation <= 30 -> 2
                else -> 0
            }
            if (ovrAfterDay > ovrBeforeDay) motSwing += 4
            if (ovrAfterDay >= leagueAvgDay + 5) motSwing += 1
            else if (nextPlayer.leagueIdx >= 3 && ovrAfterDay < leagueAvgDay - 5) motSwing -= 2
            if (nextPlayer.role == "batter" && nextSeasonStats.ab >= 10) {
                val avg = nextSeasonStats.hits.toDouble() / nextSeasonStats.ab
                if (avg >= 0.320) motSwing += 2 else if (avg < 0.210) motSwing -= 3
            } else if (nextPlayer.role == "pitcher" && nextSeasonStats.ipOuts >= 12) {
                val era = (nextSeasonStats.er * 27.0) / nextSeasonStats.ipOuts
                if (era <= 2.60) motSwing += 2 else if (era >= 5.20) motSwing -= 3
            }
            if (nextFans > state.fans) motSwing += 2
            if (nextInjuryWeeks > 0) motSwing -= 2
            val computedCond = (state.resources.condition + condSwing - if (nextInjuryWeeks > 0) 2 else 0).coerceIn(15, 100)
            val computedMot = (state.resources.motivation + motSwing).coerceIn(15, 100)
            computedCond to computedMot
        } else {
            state.resources.condition to state.resources.motivation
        }

        val updated = state.copy(
            player = nextPlayer,
            date = d.copy(
                year = nextYear,
                month = nextMonth,
                day = nextDay,
                dow = nextDow,
                timeSlot = "주간",
                draftDday = nextDraftDday,
                daysToNextMatch = nextDaysToMatch,
                nextOpponent = nextOpp,
                nextMatchDateStr = nextMatchDateStr
            ),
            resources = state.resources.copy(
                rerollLeft = nextReroll,
                money = nextMoney,
                condition = nextCond,
                motivation = nextMot
            ),
            stats = nextStats,
            missions = nextMissions,
            seasonStats = nextSeasonStats,
            teamStandings = nextStandings,
            worldRankings = nextWorldRankings,
            rivalOvr = nextRivalOvr,
            fans = nextFans,
            injuryWeeks = nextInjuryWeeks,
            managerProspectOvr = nextProspectOvr,
            activeIntlEvent = nextIntlEvent,
            activePostseasonStage = nextPostseasonStage,
            pendingContract = nextPendingContract,
            seasonCompletedYear = nextSeasonCompletedYear,
            isFuturesLeague = nextIsFutures,
            battingOrder = nextBattingOrder,
            newsHeadline = nextNewsHeadline,
            newsArchive = nextNewsArchive,
            careerArchive = nextCareerArchive,
            yearStartStats = nextYearStartStats,
            yearlyStatHistory = nextYearlyStatHistory,
            activeBuffId = nextBuffId,
            activeBuffMonthsLeft = nextBuffMonthsLeft
        )
        val rolled = rollDailyWeatherAndVenue(updated, random)
        val (milestoneChecked, milestoneNotice) = checkDynamicFanMilestone(rolled)
        val (rareFanChecked, rareFanNotice) = rollRareHomeFanEvent(milestoneChecked, random)
        return TimeAdvanceOutcome(rareFanChecked, triggerDraft, triggerFA, notice ?: rareFanNotice ?: milestoneNotice, triggerRetirement)
    }

    fun updateAnnualWorldRankings(
        state: GameState,
        completedYear: Int,
        random: Random = Random.Default
    ): Pair<Map<String, Int>, NewsArticle?> {
        val baseMap = if (state.worldRankings.isEmpty()) {
            mutableMapOf("일본" to 5420, "미국" to 5180, "한국" to 4890, "대만" to 4610)
        } else {
            state.worldRankings.toMutableMap()
        }
        val track = GameCatalog.resolveWorldLeagueTrack(state)
        val config = GameCatalog.getLeagueTournamentConfig(track.id)
        val s = state.seasonStats
        val ovr = calculateOVR(state)
        val playedSeason = s.games > 0 || s.ab > 0 || s.ipOuts > 0
        val tierWeight = when {
            config.isTopTierChampionship -> 1.35
            state.player.leagueIdx >= 3 -> 1.0
            else -> 0.75
        }

        // 선수 해당 연도 실제 성적(타격 OPS/홈런/타점/도루 · 투구 ERA/승리/세이브/삼진) 기반 국대 랭킹 포인트 기여도 산출
        val playerYearImpact = if (!playedSeason) {
            0
        } else if (state.player.role == "batter") {
            val avg = if (s.ab > 0) s.hits.toDouble() / s.ab else 0.240
            val ops = if (s.ab > 0) calculatePlayerOPS(state) else 0.680
            val avgBonus = ((avg - 0.265) * 280.0).roundToInt()
            val opsBonus = ((ops - 0.730) * 180.0).roundToInt()
            val raw = s.hr * 3 + s.hits / 3 + s.rbi / 3 + s.sb / 2 + avgBonus + opsBonus + (ovr - 65).coerceAtLeast(0) * 2
            (raw * tierWeight).roundToInt().coerceIn(-75, 240)
        } else {
            val era = if (s.ipOuts > 0) (s.er * 27.0) / s.ipOuts else 4.20
            val eraBonus = ((3.90 - era) * 38.0).roundToInt()
            val raw = s.wins * 11 + (s.saves + s.holds) * 4 + s.soPit / 4 + eraBonus + (ovr - 65).coerceAtLeast(0) * 2
            (raw * tierWeight).roundToInt().coerceIn(-75, 240)
        }
        val yearTitleBonus = state.titles.count { it.contains("$completedYear") } * 65
        val koreaActivityBase = if (playedSeason) 15 else 0
        val koreaPerfDelta = koreaActivityBase + (playerYearImpact * 0.75).roundToInt() + yearTitleBonus + random.nextInt(-25, 35)

        val krTrackBoost = if (playedSeason && track.country == "KR") 20 else 0
        val jpDelta = (if (playedSeason && track.country == "JP") 25 + (playerYearImpact * 0.45).roundToInt() else 10) + random.nextInt(-35, 55)
        val usDelta = (if (playedSeason && track.country == "US") 25 + (playerYearImpact * 0.45).roundToInt() else 10) + random.nextInt(-35, 55)
        val twDelta = random.nextInt(-30, 60) + (if (completedYear % 2 == 0) 15 else 5)

        val nextKr = ((baseMap["한국"] ?: 4890) + koreaPerfDelta + krTrackBoost).coerceIn(3500, 7800)
        val nextJp = ((baseMap["일본"] ?: 5420) + jpDelta).coerceIn(3500, 7800)
        val nextUs = ((baseMap["미국"] ?: 5180) + usDelta).coerceIn(3500, 7800)
        val nextTw = ((baseMap["대만"] ?: 4610) + twDelta).coerceIn(3500, 7800)

        baseMap["한국"] = nextKr
        baseMap["일본"] = nextJp
        baseMap["미국"] = nextUs
        baseMap["대만"] = nextTw

        val sorted = baseMap.entries.sortedByDescending { it.value }
        val topSummary = sorted.joinToString(" · ") { "${it.key} ${GameCatalog.formatNumber(it.value)}pt" }
        val perfSign = if (playerYearImpact >= 0) "+$playerYearImpact" else "$playerYearImpact"
        val headline = "🌐 [${completedYear}년 WBSC 세계랭킹 결산] 1위 ${sorted.first().key} (${GameCatalog.formatNumber(sorted.first().value)}pt)"
        val article = NewsArticle(
            category = "세계랭킹",
            title = headline,
            body = "${completedYear}시즌 성적(기여도 ${perfSign}pt · 타이틀 ${yearTitleBonus}pt) 및 국내외 리그 결과를 반영해 매년 국대 랭킹 포인트가 갱신되었습니다. ($topSummary)",
            dateStr = "12/30"
        )
        return baseMap to article
    }

    private fun rollRareHomeFanEvent(state: GameState, random: Random): Pair<GameState, String?> {
        if (state.mode != "PLAYER" || state.date.daysToNextMatch <= 0 || state.injuryWeeks > 0) {
            return state to null
        }
        val milestoneHit = state.fans in listOf(2_000, 5_000, 15_000, 50_000)
        val triggered = milestoneHit || random.nextDouble() < 0.008
        if (!triggered) return state to null

        val fanGain = when {
            state.fans >= 50_000 -> 1_200
            state.fans >= 10_000 -> 450
            state.fans >= 2_000 -> 180
            else -> 65
        }
        val cashGain = when {
            state.player.leagueIdx >= 4 -> 350_000L
            state.player.leagueIdx == 3 -> 120_000L
            else -> 30_000L
        }
        val headline = "🎁 [돌발 팬 이벤트] 게릴라 사인회·미니 팬미팅 대성황! (팬 +$fanGain · +${GameCatalog.formatNumber(cashGain)}원)"
        val article = NewsArticle(
            category = "팬 이벤트",
            title = headline,
            body = "극히 희귀한 확률로 찾아온 돌발 팬 이벤트가 성황리에 열려 팬 +${fanGain}명과 후원금 ${GameCatalog.formatNumber(cashGain)}원, 동기부여 +6%를 얻었습니다.",
            dateStr = "${state.date.month}/${state.date.day}"
        )
        return state.copy(
            fans = state.fans + fanGain,
            resources = state.resources.copy(
                money = state.resources.money + cashGain,
                motivation = min(100, state.resources.motivation + 6)
            ),
            newsHeadline = headline,
            newsArchive = (listOf(article) + state.newsArchive).take(25)
        ) to headline
    }

    fun getRequiredStatExp(level: Int): Int {
        val lv = level.coerceIn(1, 100)
        return Math.pow(1.12, (lv - 1).toDouble()).roundToInt().coerceAtLeast(1)
    }

    fun getCoreFacilityBaseExp(level: Int): Int = when (level.coerceIn(1, 5)) {
        1 -> 12
        2 -> 22
        3 -> 36
        4 -> 55
        else -> 85
    }

    fun getCoreFacilityUpgradeCost(currentLevel: Int): Long = currentLevel.coerceAtLeast(1) * 50_000L

    fun upgradeCoreFacility(state: GameState, key: String): Pair<GameState, String> {
        if (key == "recovery") return state to "스포츠과학 리커버리 센터는 기본 고정 시설입니다."
        val fac = GameCatalog.CORE_FACILITIES.find { it.key == key } ?: return state to "훈련시설을 찾을 수 없습니다."
        val curLv = (state.facilityLevels[key] ?: 1).coerceIn(1, 5)
        if (curLv >= 5) return state to "이미 최대 5레벨 훈련시설입니다!"
        val cost = getCoreFacilityUpgradeCost(curLv)
        if (state.resources.money < cost) {
            return state to "시설 증축 자금이 부족합니다! (필요: ${GameCatalog.formatNumber(cost)}원)"
        }
        val nextLv = curLv + 1
        val nextLevels = state.facilityLevels.toMutableMap().apply { this[key] = nextLv }
        val headline = "🏗️ [${fac.name}] Lv.$nextLv 증축 완료! (기본 EXP +${getCoreFacilityBaseExp(nextLv)})"
        val article = NewsArticle(
            category = "시설 증축",
            title = headline,
            body = "${state.player.name} 선수가 ${fac.name}을(를) Lv.$nextLv(으)로 업그레이드했습니다.",
            dateStr = "${state.date.month}/${state.date.day}"
        )
        return state.copy(
            resources = state.resources.copy(money = state.resources.money - cost),
            facilityLevels = nextLevels,
            newsHeadline = headline,
            newsArchive = (listOf(article) + state.newsArchive).take(25)
        ) to headline
    }

    fun runCoreFacilityTraining(
        state: GameState,
        key: String,
        random: Random = Random.Default
    ): TrainingOutcome {
        if (state.injuryWeeks > 0) {
            return TrainingOutcome(state, "🚑 부상 재활 기간(${state.injuryWeeks}주 남음) 동안은 시설 훈련을 진행할 수 없습니다.")
        }
        if (state.date.daysToNextMatch <= 0) {
            return TrainingOutcome(state, "오늘은 공식 경기일입니다! 경기를 먼저 완료해야 훈련할 수 있습니다.")
        }
        val fac = GameCatalog.CORE_FACILITIES.find { it.key == key }
            ?: return TrainingOutcome(state, "유효하지 않은 훈련시설입니다.")
        val isRecovery = fac.key == "recovery"
        val lv = if (isRecovery) 1 else (state.facilityLevels[key] ?: 1).coerceIn(1, 5)
        val hpNeeded = if (fac.hpDelta < 0) -fac.hpDelta else 0
        if (hpNeeded > 0 && state.resources.hp < hpNeeded) {
            return TrainingOutcome(state, "HP가 부족합니다! (필요 $hpNeeded / 보유 ${state.resources.hp})")
        }

        val nextHp = (state.resources.hp + fac.hpDelta).coerceIn(0, state.resources.maxHp)
        val nextCond = (state.resources.condition + fac.condDelta).coerceIn(0, 100)
        val nextMotBase = (state.resources.motivation + fac.motiDelta).coerceIn(0, 100)
        val hpSign = if (fac.hpDelta > 0) "+" else ""

        // 훈련 실패 없음 · 1~5배수 확률: 80% / 10% / 6% / 3% / 1%
        val multRoll = random.nextDouble()
        val mult = when {
            multRoll < 0.80 -> 1
            multRoll < 0.90 -> 2
            multRoll < 0.96 -> 3
            multRoll < 0.99 -> 4
            else -> 5
        }
        val baseExp = if (isRecovery) 2 else max(2, (getCoreFacilityBaseExp(lv) * 0.2).roundToInt())
        val gainedExp = max(1, baseExp * mult)
        val workingStats = state.stats.toMutableMap()
        val workingExp = state.statExp.toMutableMap()
        val leveled = mutableListOf<String>()
        fac.stats.forEach { statKey ->
            if (applyStatExp(workingStats, workingExp, statKey, gainedExp)) {
                leveled.add(GameCatalog.getStatKoreanName(statKey))
            }
        }
        val nextState = state.copy(
            resources = state.resources.copy(
                hp = nextHp,
                motivation = min(100, nextMotBase + if (mult >= 3) 6 else 0),
                condition = nextCond
            ),
            stats = workingStats,
            statExp = workingExp,
            seasonStats = state.seasonStats.copy(trains = state.seasonStats.trains + 1),
            careerStats = state.careerStats.copy(trains = state.careerStats.trains + 1)
        )
        val lvTag = if (isRecovery) "" else " Lv.$lv"
        val lvMsg = if (leveled.isNotEmpty()) " · 🎉 ${leveled.joinToString(", ")} 상승!" else ""
        return TrainingOutcome(
            newState = updateMissionProgress(nextState, "trains", 1),
            toast = "[${fac.name}$lvTag] 성공! ${mult}배 배수 · EXP +$gainedExp (HP $hpSign${fac.hpDelta})$lvMsg",
            soundHint = if (mult >= 4 || leveled.isNotEmpty()) TrainingSoundHint.LEVEL_UP else TrainingSoundHint.BAT_CRACK,
            multiplier = mult
        )
    }

    fun getPartTimePay(state: GameState, job: PartTimeJob): Long {
        val statVal = getEffectiveStat(state, job.reqStat)
        val raw = job.basePay + ((job.level - 1) * 10_000L) + (statVal * 1_500L)
        val mult = 1.0 + (getIncomeMultiplierPct(state) / 100.0)
        return (raw * mult).roundToLong()
    }

    fun runPartTimeJob(state: GameState, jobId: String): Pair<GameState, String> {
        if (state.injuryWeeks > 0) {
            return state to "🚑 부상 재활 기간(${state.injuryWeeks}주 남음) 동안은 아르바이트를 진행할 수 없습니다."
        }
        if (state.date.daysToNextMatch <= 0) {
            return state to "오늘은 공식 경기일입니다! 경기를 먼저 완료해야 아르바이트를 할 수 있습니다."
        }
        val jobs = state.partTimeJobs.ifEmpty { GameCatalog.INITIAL_PART_TIME_JOBS }
        val idx = jobs.indexOfFirst { it.id == jobId }
        if (idx < 0) return state to "해당 아르바이트 정보를 찾을 수 없습니다."
        val job = jobs[idx]
        val hpNeed = if (job.hpDelta < 0) -job.hpDelta else 0
        if (hpNeed > 0 && state.resources.hp < hpNeed) {
            return state to "HP가 부족합니다! (필요 $hpNeed / 보유 ${state.resources.hp})"
        }
        val earned = getPartTimePay(state, job)
        var nextExp = job.exp + 8
        var nextLv = job.level
        val reqExp = nextLv * 300
        var lvUpMsg = ""
        if (nextExp >= reqExp) {
            nextExp -= reqExp
            nextLv++
            lvUpMsg = " 🎉 [${job.name} Lv.$nextLv 승급!]"
        }
        val updatedJob = job.copy(level = nextLv, exp = nextExp)
        val nextJobs = jobs.toMutableList().apply { this[idx] = updatedJob }
        val nextHeadline = "💼 [${job.name} Lv.$nextLv] +${GameCatalog.formatNumber(earned)}원 획득!$lvUpMsg"
        val newsList = if (lvUpMsg.isNotEmpty()) {
            (listOf(
                NewsArticle(
                    category = "아르바이트",
                    title = nextHeadline,
                    body = "${state.player.name} 선수가 ${job.name} 숙련도 Lv.${nextLv}에 도달해 보수가 상승했습니다.",
                    dateStr = "${state.date.month}/${state.date.day}"
                )
            ) + state.newsArchive).take(25)
        } else {
            state.newsArchive
        }
        return state.copy(
            partTimeJobs = nextJobs,
            resources = state.resources.copy(
                hp = (state.resources.hp + job.hpDelta).coerceIn(0, state.resources.maxHp),
                motivation = (state.resources.motivation + job.motiDelta).coerceIn(0, 100),
                condition = (state.resources.condition + job.condDelta).coerceIn(0, 100),
                money = state.resources.money + earned
            ),
            seasonStats = state.seasonStats.copy(moneyEarned = state.seasonStats.moneyEarned + earned),
            careerStats = state.careerStats.copy(moneyEarned = state.careerStats.moneyEarned + earned),
            newsHeadline = if (lvUpMsg.isNotEmpty()) nextHeadline else state.newsHeadline,
            newsArchive = newsList
        ) to nextHeadline
    }

    fun getTransferWindowStatus(state: GameState): TransferWindowStatus {
        val p = state.player
        val track = GameCatalog.resolveWorldLeagueTrack(state)
        val config = GameCatalog.getLeagueTournamentConfig(track.id)
        if (state.pendingContract != null) {
            return TransferWindowStatus(
                isOpen = false,
                reason = "✍️ 이미 ${state.pendingContract.effectiveYear}년 [${state.pendingContract.team}] 입단 계약이 확정되어 다음 연도 합류를 기다리고 있습니다."
            )
        }
        if (state.activePostseasonStage != null) {
            return TransferWindowStatus(
                isOpen = false,
                reason = "⛔ 현재 [${state.activePostseasonStage}] 포스트시즌 일정이 진행 중입니다. 토너먼트 종료 후에만 드래프트·FA 시장이 열립니다."
            )
        }
        if (state.activeIntlEvent != null) {
            return TransferWindowStatus(
                isOpen = false,
                reason = "⛔ 현재 [${state.activeIntlEvent}] 국제대회 일정 진행 중입니다. 대회 종료 후 다시 시도하세요."
            )
        }
        if (state.date.daysToNextMatch <= 0) {
            return TransferWindowStatus(
                isOpen = false,
                reason = "⛔ 오늘은 공식 경기일입니다! 경기를 먼저 완료해야 이적 협상을 진행할 수 있습니다."
            )
        }

        val scheduleCompleted = state.seasonCompletedYear == state.date.year || state.seasonStats.games >= config.regularGames
        return when {
            track.id == "kr_hs" || (p.leagueIdx <= 2 && p.worldLeagueId == "kr_hs") -> {
                if (p.gradeYear >= 3 && scheduleCompleted) {
                    TransferWindowStatus(
                        isOpen = true,
                        reason = "📢 [공식 일정] 고3 정규·전국대회 종료! 신인 드래프트 및 해외 직행 협상 기간입니다. (계약 시 다음 연도 입단)"
                    )
                } else {
                    TransferWindowStatus(
                        isOpen = false,
                        reason = "⛔ 현재 [고${p.gradeYear} · ${state.seasonStats.games}/${config.regularGames}경기] 진행 중이므로 이적 협상이 불가합니다. (고3 시즌 및 포스트시즌 종료 후 드래프트 개방)"
                    )
                }
            }
            p.worldLeagueId in AMATEUR_WORLD_TRACK_IDS -> {
                if (scheduleCompleted) {
                    TransferWindowStatus(
                        isOpen = true,
                        reason = "📢 [공식 드래프트 오픈] ${track.fullName} 일정 종료! 프로 드래프트 협상 기간입니다. (계약 시 다음 연도 입단)"
                    )
                } else {
                    TransferWindowStatus(
                        isOpen = false,
                        reason = "⛔ 현재 [${track.fullName} ${state.seasonStats.games}/${config.regularGames}경기] 진행 중입니다. 시즌·토너먼트 종료 후 드래프트가 개방됩니다."
                    )
                }
            }
            else -> {
                if (scheduleCompleted) {
                    TransferWindowStatus(
                        isOpen = true,
                        reason = "📢 [공식 이적시장 오픈] ${track.fullName} 시즌·포스트시즌 종료! FA · 포스팅 협상 기간입니다. (계약 시 다음 연도 합류)"
                    )
                } else {
                    TransferWindowStatus(
                        isOpen = false,
                        reason = "⛔ 현재 [${track.fullName} 정규시즌 ${state.seasonStats.games}/${config.regularGames}경기] 진행 중입니다. 리그·포스트시즌 종료 후 공식 이적시장에만 협상할 수 있습니다."
                    )
                }
            }
        }
    }

    fun runFanEvent(state: GameState, type: String): Pair<GameState, String> {
        if (state.date.daysToNextMatch <= 0) {
            return state to "경기일정 날에는 경기를 먼저 완료해야 팬 이벤트를 진행할 수 있습니다!"
        }
        if (type == "signing" && state.fans < 2000) {
            return state to "팬사인회는 팬수 2,000명 이상부터 개최할 수 있습니다!"
        }
        if (type == "meeting" && state.fans < 5000) {
            return state to "단독 팬미팅은 팬수 5,000명 이상부터 개최할 수 있습니다!"
        }
        val hpCost = 12
        if (state.resources.hp < hpCost) {
            return state to "HP가 부족합니다! (필요 $hpCost / 보유 ${state.resources.hp})"
        }
        val addFans: Int
        val earnMoney: Long
        val addMot: Int
        val headline: String
        if (type == "signing") {
            addFans = 450 + (state.fans * 0.08).toInt()
            earnMoney = 150_000L
            addMot = 8
            headline = "✍️ [팬사인회 성황] 팬 +${GameCatalog.formatNumber(addFans)}명 · 후원금 +${GameCatalog.formatNumber(earnMoney)}원!"
        } else {
            addFans = 1200 + (state.fans * 0.12).toInt()
            earnMoney = 500_000L
            addMot = 15
            headline = "🎤 [단독 팬미팅 매진] 팬 +${GameCatalog.formatNumber(addFans)}명 · 수익 +${GameCatalog.formatNumber(earnMoney)}원!"
        }
        val article = NewsArticle(
            category = "팬 이벤트",
            title = headline,
            body = "${state.player.name} 선수가 구장 팬 이벤트를 성공적으로 마치며 팬덤과 수익이 크게 상승했습니다.",
            dateStr = "${state.date.month}/${state.date.day}"
        )
        val updated = state.copy(
            fans = state.fans + addFans,
            resources = state.resources.copy(
                hp = (state.resources.hp - hpCost).coerceAtLeast(0),
                money = state.resources.money + earnMoney,
                motivation = min(100, state.resources.motivation + addMot)
            ),
            seasonStats = state.seasonStats.copy(moneyEarned = state.seasonStats.moneyEarned + earnMoney),
            careerStats = state.careerStats.copy(moneyEarned = state.careerStats.moneyEarned + earnMoney),
            newsHeadline = headline,
            newsArchive = (listOf(article) + state.newsArchive).take(25)
        )
        val (synced, investNotice) = syncAutoInvestments(updated)
        return synced to if (investNotice != null) "$headline\n$investNotice" else headline
    }

    fun runRomanceTrainingEvent(state: GameState): Pair<GameState, String> {
        if (state.date.daysToNextMatch <= 0) {
            return state to "경기를 먼저 완료해야 커플 동반 훈련을 진행할 수 있습니다!"
        }
        val partner = state.bonds.find { it.status == "연애중" || it.status == "결혼" }
            ?: return state to "연애중/결혼한 상대가 있어야 합니다! (호감도 80% 이상 달성)"
        val hpCost = 10
        if (state.resources.hp < hpCost) {
            return state to "HP가 부족합니다! (필요 $hpCost / 보유 ${state.resources.hp})"
        }
        val keys = if (state.player.role == "batter") {
            listOf("contact", "power", "range")
        } else {
            listOf("velocity", "control", "mental")
        }
        val workingStats = state.stats.toMutableMap()
        val workingExp = state.statExp.toMutableMap()
        val raised = mutableListOf<String>()
        keys.forEach { k ->
            if (applyStatExp(workingStats, workingExp, k, 4)) {
                raised.add(GameCatalog.getStatKoreanName(k))
            }
        }
        val shortName = partner.name.substringBefore(" ")
        val headline = "💑 [${partner.status} 동반 훈련] ${shortName}의 내조로 컨디션·동기 +20% · 전분야 +4XP!"
        val article = NewsArticle(
            category = "연애·결혼",
            title = headline,
            body = "${state.player.name} ♥ $shortName 커플 동반 특별 훈련으로 경기력과 컨디션이 급상승했습니다.",
            dateStr = "${state.date.month}/${state.date.day}"
        )
        val extra = if (raised.isNotEmpty()) " (상승: ${raised.joinToString(", ")})" else ""
        return state.copy(
            resources = state.resources.copy(
                hp = (state.resources.hp - hpCost).coerceAtLeast(0),
                condition = min(100, state.resources.condition + 20),
                motivation = min(100, state.resources.motivation + 20)
            ),
            stats = workingStats,
            statExp = workingExp,
            newsHeadline = headline,
            newsArchive = (listOf(article) + state.newsArchive).take(25)
        ) to "$headline$extra"
    }

    internal fun applyStatExp(
        stats: MutableMap<String, Int>,
        statExp: MutableMap<String, Int>,
        key: String,
        amount: Int
    ): Boolean {
        val currentVal = stats[key] ?: return false
        if (currentVal >= 100) return false
        var exp = (statExp[key] ?: 0) + amount
        var req = getRequiredStatExp(currentVal)
        var leveled = false
        var level = currentVal
        while (exp >= req && level < 100) {
            exp -= req
            level++
            req = getRequiredStatExp(level)
            leveled = true
        }
        stats[key] = min(100, level)
        statExp[key] = if (level >= 100) 0 else exp
        return leveled
    }

    fun updateMissionProgress(state: GameState, key: String, delta: Int): GameState {
        if (delta <= 0) return state
        val nextMissions = state.missions.map { m ->
            if (m.key == key && !m.claimed) m.copy(current = m.current + delta) else m
        }
        return state.copy(missions = nextMissions)
    }

    // ============================================================================
    // 실시간 3D 경기 시뮬레이션 위임 (MatchEngine)
    // ============================================================================

    fun createInitialMatchSim(state: GameState, random: Random = Random.Default): MatchSimState =
        MatchEngine.createInitialMatchSim(state, random)

    fun stepPitchSimulation(
        gameState: GameState,
        sim: MatchSimState,
        random: Random = Random.Default
    ): MatchSimState = MatchEngine.stepPitchSimulation(gameState, sim, random)

    fun stepMatchSimulation(
        gameState: GameState,
        sim: MatchSimState,
        random: Random = Random.Default
    ): MatchSimState = MatchEngine.stepMatchSimulation(gameState, sim, random)

    internal fun advanceBases(bases: List<Boolean>, steps: Int, isWalk: Boolean = false): Pair<List<Boolean>, Int> =
        MatchEngine.advanceBases(bases, steps, isWalk)

    fun finalizeMatch(
        state: GameState,
        sim: MatchSimState,
        random: Random = Random.Default
    ): Pair<GameState, MatchSimState> = MatchEngine.finalizeMatch(state, sim, random)

    // ============================================================================
    // 드래프트 / FA 협상
    // ============================================================================

    data class NegotiationResult(
        val accepted: Boolean,
        val state: GameState,
        val message: String
    )

    private fun enrichOffer(offer: ContractOffer): ContractOffer {
        val brand = GameCatalog.getTeamBrand(offer.team)
        return offer.copy(
            emblem = brand.icon,
            accentHex = brand.accentHex,
            secondaryHex = brand.secondaryHex,
            clubCode = brand.code
        )
    }

    fun buildDraftOffers(state: GameState, random: Random = Random.Default): List<ContractOffer> {
        val ovr = calculateOVR(state)
        val avg = if (state.careerStats.ab > 0) state.careerStats.hits.toDouble() / state.careerStats.ab else 0.0
        val track = GameCatalog.resolveWorldLeagueTrack(state)
        val kboLeague = GameCatalog.LEAGUES[3]
        val npbLeague = GameCatalog.LEAGUES[5]
        val aaaLeague = GameCatalog.LEAGUES[6]
        val mlbLeague = GameCatalog.LEAGUES[7]
        val scoutBond = state.bonds.find { it.id == "b_scout" }?.aff ?: 0
        val bonusBoost = if (scoutBond >= 30) 1.15 else 1.0

        val isTopProspect = ovr >= 52 || avg >= 0.350
        val isMidProspect = ovr >= 42 || avg >= 0.270

        val mlbFirstIdx = random.nextInt(mlbLeague.teams.size)
        val mlbAltTeam = mlbLeague.teams.filterIndexed { i, _ -> i != mlbFirstIdx }.randomOrNull(random)
            ?: mlbLeague.teams.last()

        return when (track.country) {
            "JP" -> listOf(
                enrichOffer(
                    ContractOffer(
                        id = "off_npb_1",
                        leagueIdx = 5,
                        team = npbLeague.teams[random.nextInt(npbLeague.teams.size)],
                        round = if (isTopProspect) "NPB 드래프트 1순위 단독 지명" else "NPB 드래프트 상위 지명",
                        bonus = ((if (isTopProspect) 12_000_000L else 5_000_000L) * bonusBoost).roundToInt().toLong(),
                        salary = npbLeague.salary,
                        options = listOf("NPB 1군 스프링캠프 합류", "신인왕 보너스 조항")
                    )
                ),
                enrichOffer(
                    ContractOffer(
                        id = "off_npb_2",
                        leagueIdx = 5,
                        team = npbLeague.teams[random.nextInt(npbLeague.teams.size)],
                        round = if (isMidProspect) "NPB 2~3순위 육성·실전 지명" else "NPB 육성 선수 계약",
                        bonus = ((if (ovr >= 45) 7_000_000L else 3_000_000L) * bonusBoost).roundToInt().toLong(),
                        salary = (npbLeague.salary * 0.8).roundToLong(),
                        options = listOf("전담 코치 육성 지원", "1군 승격 보너스")
                    )
                ),
                enrichOffer(
                    ContractOffer(
                        id = "off_us_1",
                        leagueIdx = 7,
                        team = mlbLeague.teams[mlbFirstIdx],
                        round = if (isTopProspect) "MLB 구단 해외 포스팅 직행 입찰" else "MLB 구단 국제 스카우트 입찰 (마이너 배정)",
                        bonus = ((if (ovr >= 55) 12_000_000L else 4_500_000L) * bonusBoost).roundToInt().toLong(),
                        salary = if (ovr >= 74) mlbLeague.salary else aaaLeague.salary,
                        options = listOf("MLB 산하 마이너(AA/AAA) 승격 연동", "성적 달성 시 빅리그 즉시 콜업")
                    )
                )
            )
            "US" -> listOf(
                enrichOffer(
                    ContractOffer(
                        id = "off_us_1",
                        leagueIdx = 7,
                        team = mlbLeague.teams[mlbFirstIdx],
                        round = if (isTopProspect) "MLB 드래프트 1라운드 지명" else "MLB 드래프트 상위 라운드 지명",
                        bonus = ((if (isTopProspect) 18_000_000L else 5_500_000L) * bonusBoost).roundToInt().toLong(),
                        salary = if (ovr >= 74) mlbLeague.salary else aaaLeague.salary,
                        options = listOf("MLB 콜업 우선권 (AA/AAA 육성)", "성적 인센티브 옵션")
                    )
                ),
                enrichOffer(
                    ContractOffer(
                        id = "off_us_mlb",
                        leagueIdx = 7,
                        team = mlbAltTeam,
                        round = if (ovr >= 68) "MLB 1라운드 전체 1순위 빅리그 입찰" else "MLB 구단 스프링캠프 초청 지명",
                        bonus = ((if (ovr >= 68) 25_000_000L else 8_000_000L) * bonusBoost).roundToInt().toLong(),
                        salary = if (ovr >= 74) mlbLeague.salary else aaaLeague.salary,
                        options = listOf("26인 로스터 경쟁 보장", "월드시리즈 우승 보너스")
                    )
                ),
                enrichOffer(
                    ContractOffer(
                        id = "off_us_3",
                        leagueIdx = 7,
                        team = mlbLeague.teams[(mlbFirstIdx + 3) % mlbLeague.teams.size],
                        round = "MLB 내셔널·아메리칸 유망주 스카우트 지명",
                        bonus = (6_000_000L * bonusBoost).roundToInt().toLong(),
                        salary = aaaLeague.salary,
                        options = listOf("마이너리그 AA→AAA→MLB 콜업 트랙", "전담 육성 코치 지원")
                    )
                )
            )
            else -> listOf(
                enrichOffer(
                    ContractOffer(
                        id = "off_kbo_1",
                        leagueIdx = 3,
                        team = kboLeague.teams[random.nextInt(kboLeague.teams.size)],
                        round = when {
                            isTopProspect -> "KBO 1라운드 전체 1순위"
                            isMidProspect -> "KBO 2~3라운드 지명"
                            else -> "KBO 육성선수 · 퓨처스 계약"
                        },
                        bonus = ((if (isTopProspect) 3_000_000L else 1_200_000L) * bonusBoost).roundToInt().toLong(),
                        salary = 30_000_000L,
                        options = listOf("1군 콜업 보장 조항", "신인왕 달성 시 +200만원")
                    )
                ),
                enrichOffer(
                    ContractOffer(
                        id = "off_kbo_2",
                        leagueIdx = 3,
                        team = kboLeague.teams[random.nextInt(kboLeague.teams.size)],
                        round = if (isMidProspect) "구단 적극 러브콜 지명" else "대학야구 U-리그 / KBO 육성 병행",
                        bonus = ((if (ovr >= 45) 2_200_000L else 900_000L) * bonusBoost).roundToInt().toLong(),
                        salary = 28_000_000L,
                        options = listOf("전담 트레이닝 지원", "시즌 50경기 출장 보너스")
                    )
                ),
                enrichOffer(
                    ContractOffer(
                        id = "off_us_1",
                        leagueIdx = 7,
                        team = mlbLeague.teams[mlbFirstIdx],
                        round = if (isTopProspect) "MLB 구단 해외 포스팅 직행 입찰" else "MLB 구단 국제 스카우트 입찰 (마이너 배정)",
                        bonus = ((if (ovr >= 55) 10_000_000L else 3_500_000L) * bonusBoost).roundToInt().toLong(),
                        salary = if (ovr >= 74) mlbLeague.salary else aaaLeague.salary,
                        options = listOf("MLB 산하 AA/AAA 거쳐 빅리그 콜업", "통역 및 전용 숙소 제공")
                    )
                )
            )
        }
    }

    fun buildFreeAgentOffers(state: GameState, random: Random = Random.Default): List<ContractOffer> {
        val ovr = calculateOVR(state)
        val avg = if (state.careerStats.ab > 0) state.careerStats.hits.toDouble() / state.careerStats.ab else 0.0
        val curIdx = state.player.leagueIdx
        val curLeague = GameCatalog.LEAGUES[curIdx]
        val track = GameCatalog.resolveWorldLeagueTrack(state)
        val offers = mutableListOf<ContractOffer>()
        val mlb = GameCatalog.LEAGUES[7]
        val stayLeague = if (track.id in setOf("us_aa", "us_aaa")) mlb else curLeague

        offers.add(
            enrichOffer(
                ContractOffer(
                    id = "fa_stay",
                    leagueIdx = if (track.id in setOf("us_aa", "us_aaa")) 7 else curIdx,
                    team = state.player.team,
                    round = "원소속팀 비FA 다년 · 잔류 최고 대우",
                    bonus = ovr * 50_000L,
                    salary = stayLeague.salary + ovr * 30_000L,
                    options = listOf("주전 포지션 보장", "성적 인센티브 +20%")
                )
            )
        )

        val domesticPool = if (track.id in setOf("us_aa", "us_aaa")) mlb.teams else curLeague.teams
        val rivalTeam = domesticPool.firstOrNull { it != state.player.team } ?: domesticPool.first()
        val rivalRoundLabel = when (track.id) {
            "kr_2" -> "KBO 퓨처스 이적 영입 오퍼"
            "kr_pro" -> "KBO A등급 외부 FA 영입 오퍼"
            "jp_pro" -> "NPB A등급 외부 FA 영입 오퍼"
            "us_aa", "us_aaa" -> "MLB 타 구단 FA 이적 오퍼"
            "us_pro" -> "MLB FA 빅마켓 외부 영입 오퍼"
            else -> "${track.shortName} 외부 FA 영입 오퍼"
        }
        offers.add(
            enrichOffer(
                ContractOffer(
                    id = "fa_rival",
                    leagueIdx = if (track.id in setOf("us_aa", "us_aaa")) 7 else curIdx,
                    team = rivalTeam,
                    round = rivalRoundLabel,
                    bonus = ovr * 85_000L,
                    salary = (stayLeague.salary * 1.25).roundToInt().toLong() + ovr * 40_000L,
                    options = listOf("옵트아웃(해외포스팅 허용) 조항", "MVP/타이틀 보너스")
                )
            )
        )

        // KBO 2군 -> KBO 1군 승격 FA 오퍼
        if (curIdx == 3) {
            val kbo1 = GameCatalog.LEAGUES[4]
            val kboTeam = if (state.player.team in kbo1.teams) state.player.team else kbo1.teams[random.nextInt(kbo1.teams.size)]
            offers.add(
                enrichOffer(
                    ContractOffer(
                        id = "fa_advance",
                        leagueIdx = 4,
                        team = kboTeam,
                        round = "${kbo1.name} 1군 정식 등록 스카우트",
                        bonus = (kbo1.salary * 0.2).roundToInt().toLong(),
                        salary = kbo1.salary,
                        options = listOf("1군 콜업·주전 경쟁 보장", "성적 인센티브 옵션")
                    )
                )
            )
        }

        // 해외 포스팅(FA) 시 해외 리그는 MLB 팀만 포스팅 입찰 (AA/AAA/NPB 제외)
        val postingQualified = ovr >= 60 || avg >= 0.300 || state.seasonStats.hr >= 12 || state.seasonStats.wins >= 6
        if (curIdx in 3..5 && postingQualified) {
            val postingTitle = when (track.country) {
                "JP" -> "미·일 포스팅 시스템 MLB 구단 단독 입찰"
                else -> "한·미 포스팅 시스템 MLB 구단 단독 입찰"
            }
            val mlbTeam = mlb.teams[random.nextInt(mlb.teams.size)]
            offers.add(
                enrichOffer(
                    ContractOffer(
                        id = "fa_mlb",
                        leagueIdx = 7,
                        team = mlbTeam,
                        round = postingTitle,
                        bonus = 15_000_000L,
                        salary = mlb.salary,
                        options = listOf("성적 기반 AAA/AA ↔ MLB 콜업·로스터 연동", "월드시리즈 우승 보너스")
                    )
                )
            )
        } else if (curIdx == 6) {
            val mlbTeam = if (state.player.team in mlb.teams) state.player.team else mlb.teams[random.nextInt(mlb.teams.size)]
            offers.add(
                enrichOffer(
                    ContractOffer(
                        id = "fa_mlb",
                        leagueIdx = 7,
                        team = mlbTeam,
                        round = "MLB 빅리그 콜업 · 40인 로스터 계약",
                        bonus = 12_000_000L,
                        salary = mlb.salary,
                        options = listOf("메이저리그 콜업 보장 옵션", "월드시리즈 우승 보너스")
                    )
                )
            )
        } else if (curIdx == 7) {
            val altMlbTeam = mlb.teams.filter { it != state.player.team && it != rivalTeam }.randomOrNull(random)
                ?: mlb.teams.last()
            offers.add(
                enrichOffer(
                    ContractOffer(
                        id = "fa_mlb_mega",
                        leagueIdx = 7,
                        team = altMlbTeam,
                        round = "MLB 슈퍼스타 초대형 장기 FA 오퍼",
                        bonus = 25_000_000L,
                        salary = (mlb.salary * 1.45).roundToLong(),
                        options = listOf("전 구단 트레이드 거부권", "월드시리즈 우승 보너스")
                    )
                )
            )
        }
        return offers
    }

    data class NegotiationPreview(
        val acceptProbPct: Int,
        val gmQuote: String,
        val maxAcceptableSalary: Long
    )

    fun calcNegotiationAcceptance(
        state: GameState,
        offer: ContractOffer,
        contractYears: Int,
        requestedSalary: Long,
        selectedClauses: List<String>,
        agentExtraOption: Boolean = false,
        incentiveTier: String = "std"
    ): NegotiationPreview {
        val ovr = calculateOVR(state)
        val agentLv = getInvestmentLevel(state, "agent")
        val superAgentBonus = agentLv * 0.08
        val agentMult = 1.0 + (if (agentExtraOption) 0.15 else 0.0) + superAgentBonus
        val ovrHeadroom = max(0.15, (ovr - 35) * 0.02)
        val maxAcceptable = (offer.salary * (1.0 + ovrHeadroom) * agentMult).roundToLong()

        val salAdjPct = if (offer.salary > 0L) {
            ((requestedSalary.toDouble() - offer.salary) / offer.salary) * 100.0
        } else 0.0

        var prob = 84.0 - max(0, contractYears - 1) * 5.0
        prob += if (salAdjPct >= 0.0) -(salAdjPct * 0.85) else min(12.0, -salAdjPct * 0.45)
        prob += when (incentiveTier) {
            "low" -> 6.0
            "high" -> -8.0
            else -> 0.0
        }
        val clauseLookup = GameCatalog.DETAILED_CONTRACT_CLAUSES.associateBy { it.label }
        val clausePenalty = selectedClauses.sumOf { (clauseLookup[it]?.difficultyPct ?: 12) / 3 }
        prob -= clausePenalty
        if (agentExtraOption) prob += 10.0
        if (agentLv > 0) prob += agentLv * 4.0
        prob += (ovr - 50) * 0.35
        if (requestedSalary > maxAcceptable && maxAcceptable > 0L) {
            prob = min(prob, 18.0)
        }
        val pct = prob.roundToInt().coerceIn(10, 98)
        val quote = when {
            requestedSalary > maxAcceptable && maxAcceptable > 0L ->
                "\"요구 연봉이 구단 샐러리캡 상한(${GameCatalog.formatNumber(maxAcceptable)}원)을 초과합니다.\""
            pct >= 70 -> "\"합리적인 조건입니다. 우리 팀의 핵심 전력으로 환영합니다!\""
            pct >= 45 -> "\"옵션과 연봉 조건이 다소 높지만 협상 여지는 있습니다.\""
            else -> "\"구단 예산과 로스터 원칙상 수용하기 매우 까다로운 요구입니다.\""
        }
        return NegotiationPreview(acceptProbPct = pct, gmQuote = quote, maxAcceptableSalary = maxAcceptable)
    }

    fun negotiateContractOffer(
        state: GameState,
        offer: ContractOffer,
        contractYears: Int,
        requestedSalary: Long,
        selectedClauses: List<String>,
        agentExtraOption: Boolean = false,
        isDraft: Boolean = isAmateurLeague(state),
        random: Random = Random.Default,
        incentiveTier: String = "std"
    ): NegotiationResult {
        val ovr = calculateOVR(state)
        val agentLv = getInvestmentLevel(state, "agent")
        val superAgentBonus = agentLv * 0.08
        val agentMult = 1.0 + (if (agentExtraOption) 0.15 else 0.0) + superAgentBonus
        val ovrHeadroom = max(0.15, (ovr - 35) * 0.02)
        val maxAcceptable = (offer.salary * (1.0 + ovrHeadroom) * agentMult).roundToLong()

        if (requestedSalary > maxAcceptable) {
            return NegotiationResult(
                accepted = false,
                state = state,
                message = "구단 단장: 요구 연봉(${GameCatalog.formatNumber(requestedSalary)}원)이 샐러리캡 한도(${GameCatalog.formatNumber(maxAcceptable)}원)를 초과합니다!"
            )
        }

        val bonusRatio = if (offer.salary > 0L) (requestedSalary.toDouble() / offer.salary).coerceIn(0.85, 1.65) else 1.0
        val incentiveBoost = when (incentiveTier) {
            "high" -> 1.15
            "low" -> 0.92
            else -> 1.0
        }
        val finalBonus = (offer.bonus * bonusRatio * incentiveBoost * (if (agentExtraOption) 1.15 else 1.0)).roundToLong()

        val newLeague = GameCatalog.LEAGUES[offer.leagueIdx]
        val clauseSummary = selectedClauses.joinToString(", ").ifBlank { "기본 조항" }
        val effCon = getEffectiveStat(state, "contact")
        val enterKboFutures = offer.leagueIdx in 3..4 && effCon < 60 && state.player.role == "batter"
        val isMlbSigning = offer.leagueIdx == 7
        val (effectiveLeagueIdx, updatedWorldId, enterMinor, nextOrder) = when {
            isMlbSigning && (isDraft || ovr < 60) -> listOf(6, "us_aa", true, 8)
            isMlbSigning && ovr < 74 -> listOf(6, "us_aaa", true, 7)
            isMlbSigning -> listOf(7, "us_pro", false, 5)
            else -> {
                val wId = when (offer.leagueIdx) {
                    in 0..2 -> "kr_hs"
                    3 -> "kr_2"
                    4 -> "kr_pro"
                    5 -> "jp_pro"
                    6 -> "us_aaa"
                    else -> "kr_hs"
                }
                val order = when {
                    offer.leagueIdx <= 2 -> state.battingOrder.coerceIn(1, 9)
                    enterKboFutures -> 8
                    else -> 4
                }
                listOf(offer.leagueIdx, wId, enterKboFutures, order)
            }
        }
        val safeLeagueIdx = effectiveLeagueIdx as Int
        val safeWorldId = updatedWorldId as String
        val safeMinor = enterMinor as Boolean
        val safeOrder = nextOrder as Int
        val squadTag = when {
            safeLeagueIdx <= 2 -> ""
            safeWorldId == "us_aa" -> " (익년 MLB 산하 더블A 배정 · 성적에 따라 AAA/MLB 콜업)"
            safeWorldId == "us_aaa" -> " (익년 MLB 산하 트리플A 배정 · 성적에 따라 MLB 콜업)"
            safeWorldId == "us_pro" -> " (익년 MLB 메이저리그 로스터 합류 예정)"
            safeMinor -> " (익년 2군 퓨처스리그에서 1군 콜업 도전)"
            else -> " (익년 1군 주전 합류 예정)"
        }
        val effectiveYear = state.date.year + 1
        val brand = GameCatalog.getTeamBrand(offer.team)
        val headline = "[오피셜] ${brand.icon} #${state.player.jerseyNumber} ${state.player.name}, ${offer.team} 입단 합의! (${effectiveYear}시즌 합류 · ${contractYears}년)"
        val article = NewsArticle(
            category = "대형 계약",
            title = headline,
            body = "${state.player.name} 선수가 ${offer.team}(${newLeague.name})과 계약기간 ${contractYears}년, 연봉 ${GameCatalog.formatNumber(requestedSalary)}원(계약금 ${GameCatalog.formatNumber(finalBonus)}원)에 공식 합의했습니다.$squadTag ${effectiveYear}년 새 시즌부터 새 구단 일정 및 성적이 시작됩니다. 세부 조항: [$clauseSummary]",
            dateStr = "${state.date.month}/${state.date.day}"
        )

        val pending = PendingContractOffer(
            effectiveYear = effectiveYear,
            leagueIdx = safeLeagueIdx,
            worldLeagueId = safeWorldId,
            team = offer.team,
            contractYears = contractYears.coerceIn(1, 10),
            salary = requestedSalary.coerceAtLeast(0L),
            contractOptions = selectedClauses,
            isFuturesLeague = if (safeLeagueIdx <= 2 || safeWorldId in AMATEUR_WORLD_TRACK_IDS) false else safeMinor,
            battingOrder = safeOrder,
            isDraft = isDraft,
            bonus = finalBonus
        )
        val updated = state.copy(
            resources = state.resources.copy(money = state.resources.money + finalBonus),
            seasonStats = state.seasonStats.copy(moneyEarned = state.seasonStats.moneyEarned + finalBonus),
            careerStats = state.careerStats.copy(moneyEarned = state.careerStats.moneyEarned + finalBonus),
            date = state.date.copy(
                nextMatchDateStr = "${state.date.month}/${state.date.day} · ✍️ ${effectiveYear}년 ${offer.team} 합류 대기"
            ),
            newsHeadline = headline,
            newsArchive = (listOf(article) + state.newsArchive).take(25),
            draftedYear = if (isDraft) state.date.year else state.draftedYear,
            lastFaProcessedYear = if (!isDraft) state.date.year else state.lastFaProcessedYear,
            seasonCompletedYear = state.date.year,
            pendingContract = pending
        )
        return NegotiationResult(
            accepted = true,
            state = updated,
            message = "${offer.team} ${contractYears}년 입단 합의! (${effectiveYear}시즌 합류·성적 반영 시작)$squadTag 계약금 +${GameCatalog.formatNumber(finalBonus)}원 지급!"
        )
    }

    /**
     * v11 세부 옵션 조항 제안 평가:
     * 난이도 합산에 따른 확률적 수용/일부 거부 및 구단 자동 조율(+5% 연봉 역제안)
     */
    fun evaluateClauseProposal(
        state: GameState,
        offer: ContractOffer,
        selectedClauses: List<String>,
        agentExtraOption: Boolean = false,
        random: Random = Random.Default
    ): ClauseProposalResult {
        if (selectedClauses.isEmpty()) {
            return ClauseProposalResult(
                fullyAccepted = true,
                acceptedClauses = emptyList(),
                rejectedClauses = emptyList(),
                counterSalary = offer.salary,
                acceptProbPct = 100,
                message = "추가 옵션 없이 구단의 기본 제시안 그대로 계약을 진행할 수 있습니다."
            )
        }

        val ovr = calculateOVR(state)
        val agentLv = getInvestmentLevel(state, "agent")
        val superAgentBoost = agentLv * 4.0
        val baseAcceptProb = (55.0 + (ovr - 52) * 1.2 + (if (agentExtraOption) 10.0 else 0.0) + superAgentBoost)
            .roundToInt()
            .coerceIn(55, 95)

        val clauseLookup = GameCatalog.DETAILED_CONTRACT_CLAUSES.associateBy { it.label }
        val resolved = selectedClauses.map { label ->
            clauseLookup[label] ?: ContractClauseOption(label, label, 15)
        }
        val totalDiff = resolved.sumOf { it.difficultyPct }
        val successProb = max(15, baseAcceptProb - totalDiff)
        val roll = random.nextDouble() * 100.0

        return if (roll <= successProb) {
            ClauseProposalResult(
                fullyAccepted = true,
                acceptedClauses = selectedClauses,
                rejectedClauses = emptyList(),
                counterSalary = offer.salary,
                acceptProbPct = successProb,
                message = "${offer.team} 프런트가 선수 가치를 인정하여 요구한 옵션(${selectedClauses.joinToString(", ")})을 모두 승인했습니다!"
            )
        } else {
            val sortedByEasiest = resolved.sortedBy { it.difficultyPct }
            val maxAllowCount = max(1, sortedByEasiest.size / 2)
            val acceptedItems = sortedByEasiest.take(maxAllowCount).map { it.label }
            val rejectedItems = sortedByEasiest.drop(maxAllowCount).map { it.label }
            val counterSalary = (offer.salary * 1.05).roundToLong()

            ClauseProposalResult(
                fullyAccepted = false,
                acceptedClauses = acceptedItems,
                rejectedClauses = rejectedItems,
                counterSalary = counterSalary,
                acceptProbPct = successProb,
                message = "${offer.team} 구단이 [${rejectedItems.joinToString(", ")}] 조항은 원칙상 수용 불가하다고 통보했습니다. 대신 [${acceptedItems.joinToString(", ")}]만 반영하고 연봉을 ${GameCatalog.formatNumber(counterSalary)}원(+5%)으로 자동 조율한 수정안을 제시했습니다."
            )
        }
    }

    // --- v12 실제 주기 국제대회 & 개인 자산 투자 & 국가대표 상태 ---

    fun isTournamentHeldInYear(id: String, year: Int): Boolean = when (id) {
        "WBC" -> year == 2026 || (year >= 2029 && (year - 2029) % 4 == 0)
        "OLYMPICS" -> year >= 2028 && (year - 2028) % 4 == 0
        "U18" -> true
        "ASIANGAMES" -> year >= 2026 && (year - 2026) % 4 == 0
        "PREMIER12" -> year >= 2027 && (year - 2027) % 4 == 0
        else -> false
    }

    fun getActiveIntlTournamentsForYear(year: Int): List<IntlTournamentSchedule> =
        GameCatalog.INTL_TOURNAMENT_SCHEDULES.filter { isTournamentHeldInYear(it.id, year) }

    fun isEligibleForTournament(state: GameState, id: String): Boolean {
        val idx = state.player.leagueIdx
        return when (id) {
            "U18" -> idx in 0..2
            "ASIANGAMES" -> idx in 3..5
            "WBC", "PREMIER12" -> idx in 3..7
            "OLYMPICS" -> idx in 3..7
            else -> false
        }
    }

    fun getNationalTeamStatusLabel(state: GameState): String {
        val ovr = calculateOVR(state)
        val rank = when {
            state.goldMedals >= 2 || ovr >= 82 -> "국가대표 에이스"
            state.goldMedals >= 1 || ovr >= 68 -> "국가대표 상비군"
            else -> "국가대표 후보군"
        }
        return "🇰🇷 $rank (메달 ${state.goldMedals}개)"
    }

    fun getInvestmentLevel(state: GameState, key: String): Int {
        val explicit = state.investmentLevels[key] ?: 0
        val legacyActive = if (state.investments[key] == true) 1 else 0
        return max(explicit, legacyActive).coerceIn(0, 20)
    }

    fun computeEarnedInvestmentLevel(state: GameState, def: InvestmentDefinition, ovr: Int): Int {
        if (ovr < def.reqOvr || state.fans < def.reqFans) return 0
        val ovrSteps = (ovr - def.reqOvr) / max(1, def.stepOvr)
        val fanSteps = (state.fans - def.reqFans) / max(1, def.stepFans)
        return (1 + min(ovrSteps, fanSteps)).coerceIn(1, def.maxLevel)
    }

    fun syncAutoInvestments(state: GameState): Pair<GameState, String?> {
        val ovr = calculateOVR(state)
        val nextInv = state.investments.toMutableMap()
        val nextLevels = state.investmentLevels.toMutableMap()
        val upgradedLabels = mutableListOf<String>()
        val newsItems = mutableListOf<NewsArticle>()

        GameCatalog.INVESTMENTS_DB.forEach { def ->
            val currentLv = getInvestmentLevel(state, def.key)
            val earnedLv = computeEarnedInvestmentLevel(state, def, ovr)
            val targetLv = max(currentLv, earnedLv).coerceIn(0, def.maxLevel)
            if (targetLv > 0) {
                nextInv[def.key] = true
                nextLevels[def.key] = targetLv
            } else {
                nextLevels[def.key] = 0
            }
            if (targetLv > currentLv) {
                upgradedLabels.add("${def.name} Lv.$targetLv")
                newsItems.add(
                    NewsArticle(
                        category = "스폰서 승급",
                        title = "📈 [자동 업그레이드] ${def.name} Lv.$targetLv 달성!",
                        body = "팬 인기도(${GameCatalog.formatNumber(state.fans)}명)와 OVR($ovr) 상승에 따라 [${def.name}] 등급이 Lv.${targetLv}(으)로 자동 업그레이드되었습니다.",
                        dateStr = "${state.date.month}/${state.date.day}"
                    )
                )
            }
        }

        if (upgradedLabels.isEmpty() && nextInv == state.investments && nextLevels == state.investmentLevels) {
            return state to null
        }

        val notice = if (upgradedLabels.isNotEmpty()) {
            "📈 팬/OVR 자동 업그레이드! ${upgradedLabels.joinToString(", ")}"
        } else null

        val updated = state.copy(
            investments = nextInv,
            investmentLevels = nextLevels,
            newsHeadline = newsItems.firstOrNull()?.title ?: state.newsHeadline,
            newsArchive = (newsItems + state.newsArchive).take(25)
        )
        return updated to notice
    }

    fun buyInvestment(state: GameState, key: String): Pair<GameState, String> {
        val def = GameCatalog.INVESTMENTS_DB.find { it.key == key }
            ?: return state to "스폰서/자산 항목을 찾을 수 없습니다."
        val (synced, notice) = syncAutoInvestments(state)
        if (notice != null) return synced to notice
        val lv = getInvestmentLevel(synced, key)
        val ovr = calculateOVR(synced)
        return if (lv >= def.maxLevel) {
            synced to "${def.name}은(는) 이미 최고 등급(Lv.${def.maxLevel})입니다."
        } else {
            val nextLv = lv + 1
            val needOvr = def.reqOvr + (nextLv - 1) * def.stepOvr
            val needFans = def.reqFans + (nextLv - 1) * def.stepFans
            synced to "${def.name}은(는) 팬 인기도와 OVR 성장 시 자동 업그레이드됩니다! (Lv.$nextLv 조건: OVR $needOvr · 팬 ${GameCatalog.formatNumber(needFans)}명)"
        }
    }

    // --- v13 리그 평균 OVR · 에이징 커브 · 현역 연장 협상 · HOF 300pt 헌액 · 감독/구단주 모드 ---

    fun getLeagueAverageOvr(leagueIdx: Int): Int = when (leagueIdx) {
        in 0..2 -> 56 // 고교리그
        3 -> 64       // KBO 2군
        4 -> 70       // KBO 1군
        5 -> 74       // NPB
        6 -> 70       // MLB AAA / NCAA
        else -> 78    // MLB
    }

    fun getLeagueAverageOvr(state: GameState): Int {
        val track = GameCatalog.resolveWorldLeagueTrack(state)
        return when {
            track.id.endsWith("_hs") -> 54
            track.id.endsWith("_col") -> 58
            track.id == "us_aa" -> 64
            track.id == "us_aaa" -> 70
            track.id == "us_pro" -> 78
            else -> getLeagueAverageOvr(state.player.leagueIdx)
        }
    }

    fun calcHofInductionScore(state: GameState): Int {
        val c = state.careerStats
        val ovr = calculateOVR(state)
        return ((c.hits * 0.15) + (c.hr * 1.5) + (c.rbi * 0.3) + (state.titles.size * 35) + (state.goldMedals * 40) + max(0, ovr - 70) * 5).roundToInt()
    }

    fun applyAgingCurve(
        stats: Map<String, Int>,
        age: Int,
        hasPhysio: Boolean
    ): Pair<Map<String, Int>, Int> {
        val baseDrop = when {
            age < 43 -> 2
            age < 50 -> 3
            else -> 4
        }
        val physDrop = if (hasPhysio) max(1, baseDrop - 1) else baseDrop
        val next = stats.toMutableMap()
        fun dropKey(key: String, amount: Int, floor: Int = 30) {
            if (next.containsKey(key)) next[key] = max(floor, (next[key] ?: floor) - amount)
        }
        dropKey("speed", physDrop + 1, 30)
        dropKey("power", physDrop, 35)
        dropKey("velocity", physDrop, 35)
        dropKey("stamina", physDrop, 35)
        dropKey("pitchStamina", physDrop, 35)
        dropKey("range", physDrop, 35)
        dropKey("contact", max(1, physDrop - 1), 40)
        dropKey("control", max(1, physDrop - 1), 40)
        next["mental"] = min(100, (next["mental"] ?: 50) + 1)
        return next to physDrop
    }

    fun canNegotiateExtension(state: GameState): Boolean {
        val ovr = calculateOVR(state)
        val reqAvg = getLeagueAverageOvr(state.player.leagueIdx)
        val s = state.seasonStats
        val avg = if (s.ab > 0) s.hits.toDouble() / s.ab else 0.0
        return ovr >= reqAvg || avg >= 0.285 || s.hr >= 20
    }

    fun negotiateContractExtension(
        state: GameState,
        option: String, // "cut30" | "cut10" | "keep"
        random: Random = Random.Default
    ): Pair<GameState, Boolean> {
        val prob = when (option) {
            "cut30" -> 95
            "cut10" -> 75
            else -> 45
        }
        val roll = random.nextDouble() * 100.0
        return if (roll <= prob) {
            val mult = when (option) {
                "cut30" -> 0.7
                "cut10" -> 0.9
                else -> 1.0
            }
            val nextSalary = max(30_000_000L, ((state.player.salary.coerceAtLeast(100_000_000L)) * mult).roundToLong())
            val hl = "🔥 [현역 연장 성공] 만 ${state.player.age}세 노장의 투혼! 연봉 ${GameCatalog.formatNumber(nextSalary)}원 1년 연장!"
            val updated = state.copy(
                player = state.player.copy(contractYears = 1, salary = nextSalary),
                fans = state.fans + 15_000,
                newsHeadline = hl,
                newsArchive = (listOf(NewsArticle("현역 연장", hl, "에이징 커브에도 경쟁력을 증명하며 현역 계약을 1년 연장했습니다.", "${state.date.month}/${state.date.day}")) + state.newsArchive).take(25)
            )
            updated to true
        } else {
            val inducted = calcHofInductionScore(state) >= 300
            val hl = "💔 [협상 결렬] 현역 은퇴를 선언했습니다."
            val updated = state.copy(
                hofInducted = inducted,
                newsHeadline = hl
            )
            updated to false
        }
    }

    fun startManagerMode(state: GameState): GameState {
        val inducted = calcHofInductionScore(state) >= 300
        val hl = "👔 [2회차 시작] ${state.player.team} 구단주 겸 감독 부임!"
        return state.copy(
            mode = "MANAGER",
            hofInducted = inducted,
            managerProspectName = "차세대 에이스",
            managerProspectOvr = 64,
            injuryWeeks = 0,
            newsHeadline = hl,
            newsArchive = (listOf(NewsArticle("감독 부임", hl, "현역 시절 쌓은 자산과 명성으로 구단을 인수해 차세대 유망주를 육성합니다.", "${state.date.month}/${state.date.day}")) + state.newsArchive).take(25)
        )
    }

    /**
     * 팬덤 등급 산출 (10만 이후 10만 단위 무한 확장: Tier 1, Tier 2...)
     */
    fun getFandomTierInfo(fans: Int): FandomTierInfo {
        if (fans < 10_000) return FandomTierInfo("루키 팬덤", 0L, 10_000)
        if (fans < 50_000) return FandomTierInfo("실버 팬덤 (1만+)", 30_000L, 50_000)
        if (fans < 100_000) return FandomTierInfo("골드 팬덤 (5만+)", 80_000L, 100_000)
        val hundredKStep = fans / 100_000
        val nextTarget = (hundredKStep + 1) * 100_000
        val sponsorBonus = 150_000L + (hundredKStep - 1).toLong() * 100_000L
        return FandomTierInfo(
            tierName = "슈퍼스타 Tier.$hundredKStep (${hundredKStep * 10}만+)",
            sponsorBonus = sponsorBonus,
            nextTarget = nextTarget
        )
    }

    fun acceptContractOffer(
        state: GameState,
        offer: ContractOffer,
        agentExtraOption: Boolean,
        isDraft: Boolean = isAmateurLeague(state),
        random: Random = Random.Default
    ): Pair<GameState, String> {
        val res = negotiateContractOffer(
            state = state,
            offer = offer,
            contractYears = if (isDraft) 3 else 4,
            requestedSalary = offer.salary,
            selectedClauses = offer.options,
            agentExtraOption = agentExtraOption,
            isDraft = isDraft,
            random = random
        )
        return res.state to res.message
    }

    fun rejectAllOffers(
        state: GameState,
        rejectedTeams: List<String>,
        isDraft: Boolean
    ): Pair<GameState, String> {
        val teamListStr = rejectedTeams.distinct().joinToString(", ").ifBlank { "제안 구단" }
        val effectiveYear = state.date.year + 1
        val headline = "[스토브리그] ${state.player.name}, ${teamListStr} 오퍼 거절 후 차기 시즌 준비"
        val article = NewsArticle(
            category = "스토브리그",
            title = headline,
            body = "${state.player.name} 선수가 도착한 구단 제안을 모두 거절하고 ${effectiveYear}시즌 새로운 출발을 선택했습니다.",
            dateStr = "${state.date.month}/${state.date.day}"
        )
        val fallbackLeagueIdx = if (isDraft && state.player.leagueIdx <= 2) 3 else state.player.leagueIdx
        val fallbackLeague = GameCatalog.LEAGUES[fallbackLeagueIdx]
        val fallbackTeam = if (state.player.leagueIdx != fallbackLeagueIdx) fallbackLeague.teams.first() else state.player.team
        val fallbackWorldId = when (fallbackLeagueIdx) {
            in 0..2 -> "kr_hs"
            3 -> "kr_2"
            4 -> "kr_pro"
            5 -> "jp_pro"
            6 -> "us_aaa"
            7 -> "us_pro"
            else -> state.player.worldLeagueId
        }
        val pending = PendingContractOffer(
            effectiveYear = effectiveYear,
            leagueIdx = fallbackLeagueIdx,
            worldLeagueId = fallbackWorldId,
            team = fallbackTeam,
            contractYears = 1,
            salary = max(state.player.salary, fallbackLeague.salary),
            contractOptions = emptyList(),
            isFuturesLeague = fallbackLeagueIdx == 3,
            battingOrder = state.battingOrder.coerceIn(1, 9),
            isDraft = isDraft,
            bonus = 0L
        )
        val updated = state.copy(
            date = state.date.copy(
                nextMatchDateStr = "${state.date.month}/${state.date.day} · ✍️ ${effectiveYear}년 ${fallbackTeam} 합류 대기"
            ),
            newsHeadline = headline,
            newsArchive = (listOf(article) + state.newsArchive).take(25),
            draftedYear = if (isDraft) state.date.year else state.draftedYear,
            lastFaProcessedYear = if (!isDraft) state.date.year else state.lastFaProcessedYear,
            seasonCompletedYear = state.date.year,
            pendingContract = pending
        )
        val msg = if (isDraft) {
            "모든 지명 오퍼를 거절했습니다. ${effectiveYear}시즌부터 ${fallbackTeam}(육성) 소속으로 새 시즌이 시작됩니다."
        } else {
            "모든 FA 오퍼를 거절하고 ${effectiveYear}시즌 원소속팀(${fallbackTeam}) 1년 단년 잔류를 예약했습니다."
        }
        return updated to msg
    }

    fun interactWithBond(state: GameState, bondId: String): Pair<GameState, String> {
        if (state.date.daysToNextMatch <= 0) {
            return state to "오늘은 공식 경기일입니다! 경기를 먼저 진행하세요."
        }
        val target = state.bonds.find { it.id == bondId } ?: return state to "인물 정보를 찾을 수 없습니다."
        val nextAff = min(target.maxAff, target.aff + 5)
        val nextMot = min(100, state.resources.motivation + 4)
        var nextStatus = target.status
        var nextRel = state.relationshipStatus
        var nextSpouse = state.spouseName
        var fanBonus = 0
        val shortName = target.name.substringBefore(" ")
        var headline: String? = null
        val newsList = state.newsArchive.toMutableList()

        if (target.romanceable) {
            if (nextAff >= 100 && target.status != "결혼") {
                nextStatus = "결혼"
                nextRel = "결혼"
                nextSpouse = shortName
                fanBonus = 3000
                headline = "💒 [세기의 결혼] ${state.player.name} ♥ $shortName 백년가약! 팬 +3,000명!"
                newsList.add(
                    0,
                    NewsArticle(
                        category = "연애·결혼",
                        title = headline,
                        body = "${state.player.name} 선수가 ${target.name}와(과) 결혼에 골인했습니다! 축하 팬 +3,000명이 유입되었습니다.",
                        dateStr = "${state.date.month}/${state.date.day}"
                    )
                )
            } else if (nextAff >= 80 && target.status != "연애중" && target.status != "결혼") {
                nextStatus = "연애중"
                if (nextSpouse == null) {
                    nextRel = "연애중"
                    nextSpouse = shortName
                }
                fanBonus = 1000
                headline = "💕 [공식 열애] ${state.player.name} ♥ $shortName 열애 인정! 팬 +1,000명!"
                newsList.add(
                    0,
                    NewsArticle(
                        category = "연애·결혼",
                        title = headline,
                        body = "${state.player.name} 선수가 ${target.name}와(과) 공식 연애를 시작했습니다.",
                        dateStr = "${state.date.month}/${state.date.day}"
                    )
                )
            }
        }

        val updated = state.copy(
            bonds = state.bonds.map {
                if (it.id == bondId) it.copy(aff = nextAff, status = nextStatus) else it
            },
            resources = state.resources.copy(motivation = nextMot),
            fans = state.fans + fanBonus,
            relationshipStatus = nextRel,
            spouseName = nextSpouse,
            newsHeadline = headline ?: state.newsHeadline,
            newsArchive = newsList.take(25)
        )
        val msg = headline ?: "${target.name} 교우도 +5% ($nextAff/${target.maxAff}) · 동기부여 +4%!"
        return updated to msg
    }

    // ============================================================================
    // 미션, 트로피, 퀘스트, 스킬, 장비, 시설
    // ============================================================================

    fun getQuestCurrentVal(state: GameState, key: String): Long {
        val c = state.careerStats
        return when (key) {
            "hits" -> c.hits.toLong()
            "hr" -> c.hr.toLong()
            "sb" -> c.sb.toLong()
            "rbi" -> c.rbi.toLong()
            "so" -> (c.soPit + c.soBat).toLong()
            "wins" -> c.wins.toLong()
            "games" -> c.games.toLong()
            "trains" -> c.trains.toLong()
            "moneyEarned" -> c.moneyEarned
            "fans" -> state.fans.toLong()
            else -> 0L
        }
    }

    fun distributeGlobalExp(state: GameState, totalExp: Int): GameState {
        val keys = if (state.player.role == "batter") {
            listOf("contact", "power", "eye", "speed", "clutch", "handling")
        } else {
            listOf("velocity", "control", "movement", "breaking", "kRate", "pitchStamina")
        }
        // 극악 경험치 배분: 목표 보상으로는 직접 스탯 상승 없이 오직 경험치(statExp)만 누적
        val perKey = max(1, (totalExp.toDouble() * 0.25 / keys.size).roundToInt())
        val workingExp = state.statExp.toMutableMap()
        keys.forEach { key ->
            val curStat = state.stats[key] ?: 20
            if (curStat < 100) {
                workingExp[key] = (workingExp[key] ?: 0) + perKey
            }
        }
        return state.copy(statExp = workingExp)
    }

    fun gainHardcoreExp(state: GameState, rawExp: Int): Pair<GameState, Int> {
        val actualExp = max(1, (rawExp * 0.08).toInt())
        var lv = state.careerLevel.coerceAtLeast(1)
        var exp = state.careerExp.coerceAtLeast(0) + actualExp
        var nextReq = state.careerNextExp.coerceAtLeast(3600)
        while (exp >= nextReq) {
            exp -= nextReq
            lv += 1
            nextReq = (nextReq * 1.65).roundToInt().coerceAtLeast(nextReq + 300)
        }
        return state.copy(
            careerLevel = lv,
            careerExp = exp,
            careerNextExp = nextReq
        ) to actualExp
    }

    fun claimMission(state: GameState, missionId: String, random: Random = Random.Default): Pair<GameState, String> {
        val m = state.missions.find { it.id == missionId } ?: return state to "미션을 찾을 수 없습니다."
        if (m.claimed || m.current < m.target) return state to "달성 조건이 부족합니다."

        val (withHardExp, hardGain) = gainHardcoreExp(distributeGlobalExp(state, m.exp), m.exp)
        val next = withHardExp.copy(
            missions = state.missions.map { if (it.id == missionId) it.copy(claimed = true) else it }
        )
        return next to "미션 달성! +${m.exp} EXP (커리어 +${hardGain}) 획득!"
    }

    fun claimQuest(state: GameState, quest: QuestDefinition, random: Random = Random.Default): Pair<GameState, String> {
        if (quest.id in state.claimedQuestIds) return state to "이미 수령한 퀘스트입니다."
        if (getQuestCurrentVal(state, quest.statKey) < quest.target) return state to "퀘스트 조건을 달성하지 못했습니다."

        val (withHardExp, hardGain) = gainHardcoreExp(distributeGlobalExp(state, quest.exp), quest.exp)
        val next = withHardExp.copy(
            claimedQuestIds = state.claimedQuestIds + quest.id
        )
        return next to "퀘스트 #${quest.id} 완료! +${quest.exp} EXP (커리어 +${hardGain}) 획득!"
    }

    fun generateRandomBonusQuest(state: GameState, random: Random = Random.Default): Pair<GameState, String> {
        val extraId = 1001 + GameCatalog.QUESTS_DB.size + state.bonusQuests.size
        val candidates = listOf(
            Triple("hits", "돌발 미션: 안타 추가 기록", getQuestCurrentVal(state, "hits").toInt() + 3),
            Triple("trains", "돌발 미션: 집중 훈련 수행", getQuestCurrentVal(state, "trains").toInt() + 2),
            Triple("so", "돌발 미션: 삼진 추가 기록", getQuestCurrentVal(state, "so").toInt() + 3)
        )
        val pick = candidates[random.nextInt(candidates.size)]
        val q = QuestDefinition(
            id = extraId,
            title = "${pick.second} (${pick.third} 달성)",
            statKey = pick.first,
            target = pick.third,
            exp = 35,
            cardReward = false
        )
        return state.copy(bonusQuests = listOf(q) + state.bonusQuests) to "새로운 돌발 퀘스트가 최상단에 추가되었습니다!"
    }

    data class GoalAlertStatus(
        val mission: Boolean,
        val trophy: Boolean,
        val quest: Boolean,
        val oneTimeOrHardcore: Boolean = false
    ) {
        val any: Boolean get() = mission || trophy || quest || oneTimeOrHardcore
    }

    fun computeQuestValMap(state: GameState): Map<String, Long> {
        val c = state.careerStats
        return mapOf(
            "hits" to c.hits.toLong(),
            "hr" to c.hr.toLong(),
            "sb" to c.sb.toLong(),
            "rbi" to c.rbi.toLong(),
            "so" to (c.soPit + c.soBat).toLong(),
            "wins" to c.wins.toLong(),
            "games" to c.games.toLong(),
            "trains" to c.trains.toLong(),
            "moneyEarned" to c.moneyEarned,
            "fans" to state.fans.toLong()
        )
    }

    fun getGoalAlertStatus(state: GameState): GoalAlertStatus {
        val claimedSet = state.claimedQuestIds.toHashSet()
        val hasMission = state.missions.any { !it.claimed && it.current >= it.target }
        val effMap = computeEffectiveStatsMap(state)
        val ovr = calculateOVR(state, effMap)
        val handling = effMap["handling"] ?: 20
        val hasTrophy = state.trophies.any { !it.unlocked && isTrophyUnlockable(state, it.id, ovr, handling) }
        val valMap = computeQuestValMap(state)
        val allQuests = if (state.bonusQuests.isEmpty()) GameCatalog.QUESTS_DB else state.bonusQuests + GameCatalog.QUESTS_DB
        val hasQuest = allQuests.any { q -> q.id !in claimedSet && (valMap[q.statKey] ?: 0L) >= q.target }
        val hasHardcore = GameCatalog.HARDCORE_ACHIEVEMENTS_DB.any { ach ->
            (ach.role == "all" || ach.role == state.player.role) &&
                ach.id !in state.unlockedAchievementIds &&
                isHardcoreAchievementReady(state, ach)
        }
        return GoalAlertStatus(
            mission = hasMission,
            trophy = hasTrophy,
            quest = hasQuest,
            oneTimeOrHardcore = hasHardcore
        )
    }

    fun isTrophyUnlockable(
        state: GameState,
        trophyId: String,
        precomputedOvr: Int? = null,
        precomputedHandling: Int? = null
    ): Boolean {
        val p = state.player
        val ovr = precomputedOvr ?: calculateOVR(state)
        val track = GameCatalog.resolveWorldLeagueTrack(state)
        return when (trophyId) {
            "tr_hs_win" -> state.seasonStats.wins >= 3 ||
                (p.role == "batter" && state.seasonStats.games >= 6 && state.seasonStats.hits >= 6) ||
                state.titles.any { it.contains("전국고교야구") }
            "tr_draft_1" -> p.leagueIdx >= 3 && !isAmateurLeague(state)
            "tr_kbo_rookie" -> p.leagueIdx >= 4 && track.country == "KR" && state.seasonStats.games >= 10
            "tr_kbo_mvp" -> (track.id == "kr_pro" || p.leagueIdx >= 4) && (ovr >= 60 || state.titles.any { it.contains("한국시리즈") })
            "tr_gold_glove" -> p.leagueIdx >= 4 && ((precomputedHandling ?: getEffectiveStat(state, "handling")) >= 65 || state.careerStats.games >= 30)
            "tr_npb_champ" -> track.id == "jp_pro" && (state.titles.any { it.contains("일본시리즈") } || state.postseasonChampionships > 0 || state.seasonStats.games >= 8)
            "tr_mlb_allstar" -> (track.id == "us_pro" || p.leagueIdx == 7) && ovr >= 72
            "tr_mlb_mvp" -> (track.id == "us_pro" || p.leagueIdx == 7) && ovr >= 82
            "tr_ws_ring" -> track.id == "us_pro" && (state.titles.any { it.contains("월드시리즈") } || state.postseasonChampionships > 0)
            "tr_hof" -> ovr >= 90 || state.hofScore >= 600
            else -> false
        }
    }

    fun checkAndUnlockTrophy(state: GameState, trophyId: String): Pair<GameState, String> {
        val t = state.trophies.find { it.id == trophyId } ?: return state to "트로피 정보 없음"
        if (t.unlocked) return state to "이미 달성한 트로피입니다."

        if (!isTrophyUnlockable(state, trophyId)) return state to "아직 트로피 달성 조건을 충족하지 못했습니다."
        val (withHardExp, hardGain) = gainHardcoreExp(distributeGlobalExp(state, t.exp), t.exp)
        val next = withHardExp.copy(
            trophies = state.trophies.map { if (it.id == trophyId) it.copy(unlocked = true) else it }
        )
        return next to "🏆 트로피 [${t.name}] 달성! +${t.exp} EXP (커리어 +${hardGain}) 획득!"
    }

    fun claimAllGoals(state: GameState, random: Random = Random.Default): Pair<GameState, String> {
        var totalExp = 0
        var claimedCount = 0

        val nextMissions = state.missions.map { m ->
            if (!m.claimed && m.current >= m.target) {
                totalExp += m.exp
                claimedCount++
                m.copy(claimed = true)
            } else m
        }

        val effMap = computeEffectiveStatsMap(state)
        val preOvr = calculateOVR(state, effMap)
        val preHandling = effMap["handling"] ?: 20
        val nextTrophies = state.trophies.map { t ->
            if (!t.unlocked && isTrophyUnlockable(state, t.id, preOvr, preHandling)) {
                totalExp += t.exp
                claimedCount++
                t.copy(unlocked = true)
            } else t
        }

        val valMap = computeQuestValMap(state)
        val claimedSet = state.claimedQuestIds.toHashSet()
        val addedQuestIds = mutableListOf<Int>()
        val allQuests = if (state.bonusQuests.isEmpty()) GameCatalog.QUESTS_DB else state.bonusQuests + GameCatalog.QUESTS_DB
        allQuests.forEach { q ->
            if (q.id !in claimedSet && (valMap[q.statKey] ?: 0L) >= q.target) {
                claimedSet.add(q.id)
                addedQuestIds.add(q.id)
                totalExp += q.exp
                claimedCount++
            }
        }

        val claimedOneTimeSet = state.oneTimeMissionsClaimed.toHashSet()
        val addedOneTimeIds = mutableListOf<String>()
        GameCatalog.ONE_TIME_MISSIONS_DB.forEach { def ->
            if (def.id !in claimedOneTimeSet && getOneTimeMissionProgress(state, def) >= def.reqVal) {
                claimedOneTimeSet.add(def.id)
                addedOneTimeIds.add(def.id)
                totalExp += def.rewardExp
                claimedCount++
            }
        }

        val addedAchIds = mutableListOf<String>()
        val unlockedAchSet = state.unlockedAchievementIds.toHashSet()
        val addedMoments = mutableListOf<String>()
        GameCatalog.HARDCORE_ACHIEVEMENTS_DB.forEach { ach ->
            if ((ach.role == "all" || ach.role == state.player.role) &&
                ach.id !in unlockedAchSet &&
                isHardcoreAchievementReady(state, ach)
            ) {
                unlockedAchSet.add(ach.id)
                addedAchIds.add(ach.id)
                addedMoments.add("하드코어 업적 [${ach.titleBadge}] 달성")
                totalExp += ach.rewardExp
                claimedCount++
            }
        }

        if (claimedCount == 0) {
            return state to "수령 가능한 목표 보상이 없습니다."
        }

        val (withHardExp, hardGain) = gainHardcoreExp(distributeGlobalExp(state, totalExp), totalExp)
        val nextState = withHardExp.copy(
            missions = nextMissions,
            trophies = nextTrophies,
            claimedQuestIds = state.claimedQuestIds + addedQuestIds,
            oneTimeMissionsClaimed = (withHardExp.oneTimeMissionsClaimed + addedOneTimeIds).distinct(),
            unlockedAchievementIds = (withHardExp.unlockedAchievementIds + addedAchIds).distinct(),
            hofScore = withHardExp.hofScore + addedAchIds.size,
            careerMoments = (addedMoments + withHardExp.careerMoments).take(20),
            resources = withHardExp.resources.copy(motivation = min(100, withHardExp.resources.motivation + 5))
        )
        return nextState to "🎉 달성 목표 ${claimedCount}건 일괄 수령 완료! (오로지 +${GameCatalog.formatNumber(totalExp)} EXP · 커리어 +$hardGain)"
    }

    fun rollRandomSkillCard(forcedGrade: String? = null, random: Random = Random.Default): SkillCardTemplate {
        val grade = forcedGrade?.let { GameCatalog.normalizeSkillGrade(it) } ?: run {
            val r = random.nextDouble() * 100.0
            when {
                r < 55.0 -> "브론즈"
                r < 81.0 -> "실버"
                r < 93.5 -> "골드"
                r < 98.5 -> "플래티넘"
                else -> "레전드"
            }
        }
        val pool = GameCatalog.SKILL_CARDS_DB.filter { it.grade == grade }
        return if (pool.isNotEmpty()) pool[random.nextInt(pool.size)] else GameCatalog.SKILL_CARDS_DB[random.nextInt(GameCatalog.SKILL_CARDS_DB.size)]
    }

    fun toggleEquipSkill(state: GameState, uid: String): Pair<GameState, String?> {
        val sk = state.skills.find { it.uid == uid } ?: return state to null
        if (!sk.equipped && state.skills.count { it.equipped } >= 4) {
            return state to "스킬카드는 최대 4장까지 장착 가능합니다."
        }
        val next = state.skills.map { if (it.uid == uid) it.copy(equipped = !it.equipped) else it }
        return state.copy(skills = next) to null
    }

    fun drawSkillCards(state: GameState, count: Int, random: Random = Random.Default): Pair<GameState, String> {
        val cost = if (count == 1) 10_000L else 95_000L
        if (state.resources.money < cost) return state to "보유 자금이 부족합니다!"

        val drawn = (0 until count).map { idx ->
            val card = rollRandomSkillCard(random = random)
            toOwnedSkill(card, "u_${System.nanoTime()}_$idx", equipped = false)
        }
        val rankOrder = GameCatalog.V26_SKILL_GRADES
        val best = drawn.maxByOrNull { rankOrder.indexOf(GameCatalog.normalizeSkillGrade(it.grade)) }!!
        val next = state.copy(
            resources = state.resources.copy(money = state.resources.money - cost),
            skills = state.skills + drawn,
            discoveredSkillIds = (state.discoveredSkillIds + drawn.map { it.id }).distinct()
        )
        return next to "${count}회 뽑기 완료! 최고 획득: [${GameCatalog.normalizeSkillGrade(best.grade)}] ${best.name}"
    }

    fun executeSkillCombine(
        state: GameState,
        selectedUids: List<String>,
        random: Random = Random.Default
    ): Pair<GameState, String> {
        val uniqueUids = selectedUids.distinct()
        val eligibleMap = state.skills.filter { !it.equipped && GameCatalog.normalizeSkillGrade(it.grade) != "레전드" }.associateBy { it.uid }
        val mats = uniqueUids.mapNotNull { eligibleMap[it] }

        val order = GameCatalog.V26_SKILL_GRADES
        val rates = mapOf("브론즈" to 0.35, "실버" to 0.25, "골드" to 0.14, "플래티넘" to 0.06)

        // Form triplets strictly within the same V26 grade only
        val triplets = mutableListOf<List<OwnedSkill>>()
        mats.groupBy { GameCatalog.normalizeSkillGrade(it.grade) }.forEach { (_, list) ->
            val fullCount = (list.size / 3) * 3
            for (i in 0 until fullCount step 3) {
                triplets.add(list.subList(i, i + 3))
            }
        }
        if (triplets.isEmpty()) {
            return state to "같은 등급의 미장착 비-레전드 스킬카드를 최소 3장 이상 선택하세요."
        }

        val consumedUids = triplets.flatten().map { it.uid }.toHashSet()
        val useCount = consumedUids.size
        val baseTime = System.nanoTime()
        val generatedCards = mutableListOf<OwnedSkill>()
        var successCount = 0

        triplets.forEachIndexed { idx, group ->
            val grade = GameCatalog.normalizeSkillGrade(group[0].grade)
            val nextGrade = order[min(order.lastIndex, order.indexOf(grade) + 1)]
            val rate = rates[grade] ?: 0.15
            val isSuccess = random.nextDouble() < rate
            if (isSuccess) successCount++
            val resultGrade = if (isSuccess) nextGrade else grade
            val card = rollRandomSkillCard(resultGrade, random)
            generatedCards.add(toOwnedSkill(card, "u_${baseTime}_$idx", equipped = false))
        }

        val remaining = state.skills.filter { it.uid !in consumedUids } + generatedCards
        val bestCard = generatedCards.maxByOrNull { order.indexOf(it.grade) } ?: generatedCards.first()

        val discovered = (state.discoveredSkillIds + generatedCards.map { it.id }).distinct()
        val msg = if (triplets.size == 1) {
            val firstResult = generatedCards.first()
            if (successCount > 0) {
                "✨ 대성공! [${firstResult.grade}급] ${firstResult.name} 획득!"
            } else {
                "합성 실패... [${firstResult.grade}급] ${firstResult.name} 반환."
            }
        } else {
            val headline = "[일괄 조합] 스킬카드 ${useCount}장 → ${triplets.size}회 합성 완료 (대성공 ${successCount}회)"
            val article = NewsArticle(
                category = "스킬 합성",
                title = headline,
                body = "${state.player.name} 선수가 미장착 스킬카드 ${useCount}장을 일괄 합성하여 ${generatedCards.joinToString(", ") { "[${it.grade}] ${it.name}" }}을(를) 획득했습니다.",
                dateStr = "${state.date.month}/${state.date.day}"
            )
            return state.copy(
                skills = remaining,
                discoveredSkillIds = discovered,
                newsHeadline = headline,
                newsArchive = (listOf(article) + state.newsArchive).take(25)
            ) to "🃏 ${useCount}장 일괄 조합 완료 (${triplets.size}회 · 성공 ${successCount}회)! 최고: [${bestCard.grade}급] ${bestCard.name}"
        }
        return state.copy(skills = remaining, discoveredSkillIds = discovered) to msg
    }

    fun buyEquipment(state: GameState, eqId: String): Pair<GameState, String> {
        val eq = GameCatalog.EQUIPMENT_DB.find { it.id == eqId } ?: return state to "장비 없음"
        if (eqId in state.ownedItems) return state to "이미 보유 중인 장비입니다."
        if (state.resources.money < eq.price) return state to "보유 자금이 부족합니다."
        val nextEquipped = state.equippedItems.toMutableMap().apply { this[eq.slot] = eq.id }
        val next = state.copy(
            resources = state.resources.copy(money = state.resources.money - eq.price),
            ownedItems = state.ownedItems + eq.id,
            equippedItems = nextEquipped
        )
        return next to "[${eq.name}] 구매 및 즉시 장착 완료!"
    }

    fun toggleEquipItem(state: GameState, eqId: String): GameState {
        val eq = GameCatalog.EQUIPMENT_DB.find { it.id == eqId } ?: return state
        val nextEquipped = state.equippedItems.toMutableMap()
        nextEquipped[eq.slot] = if (nextEquipped[eq.slot] == eqId) null else eqId
        return state.copy(equippedItems = nextEquipped)
    }

    fun buyFacility(state: GameState, facId: String): Pair<GameState, String> {
        val fac = GameCatalog.FACILITIES_DB.find { it.id == facId } ?: return state to "시설 없음"
        if (facId in state.ownedFacilities) return state to "이미 보유한 시설입니다."
        if (state.resources.money < fac.price) return state to "시설 구축 자금이 부족합니다."
        val next = state.copy(
            resources = state.resources.copy(money = state.resources.money - fac.price),
            ownedFacilities = state.ownedFacilities + fac.id
        )
        val active = getActiveFacility(next)
        val note = if (active?.id == fac.id) {
            "최고 등급 시설로 자동 적용 (+${fac.bonusExp}%)"
        } else {
            "보유 완료 (현재 최고 등급 [${active?.name ?: ""}] +${active?.bonusExp ?: 0}% 적용 중)"
        }
        return next to "🏟️ [${fac.name}] 구축 완료! $note"
    }

    // --- v18 한·일·미 9개 현실 리그 · 한국 국적 통합 국대 랭킹 · OPS/WAR ---

    fun getShortLeagueName(leagueIdx: Int): String = when (leagueIdx) {
        in 0..2 -> "한국 고교리그"
        3 -> "KBO 2군"
        4 -> "KBO 1군"
        5 -> "NPB 1군"
        6 -> "NCAA/AAA"
        7 -> "MLB"
        else -> "프로리그"
    }

    fun getShortLeagueName(state: GameState): String =
        GameCatalog.resolveWorldLeagueTrack(state).shortName

    fun getGradeOrCareerLabel(state: GameState): String {
        val track = GameCatalog.resolveWorldLeagueTrack(state)
        val p = state.player
        return when (track.id) {
            "kr_hs" -> "고교 ${p.gradeYear.coerceIn(1, 3)}학년"
            "kr_col", "jp_hs", "jp_col", "us_hs", "us_col" -> track.gradeLabel
            "kr_2" -> "KBO 2군"
            "kr_pro" -> "KBO 프로"
            "jp_pro" -> "NPB 1군"
            "us_aa" -> "마이너리그 AA"
            "us_aaa" -> "마이너리그 AAA"
            "us_pro" -> "MLB 메이저리거"
            else -> track.gradeLabel
        }
    }

    fun calculatePlayerOPS(state: GameState): Double {
        val s = state.seasonStats
        if (state.player.role == "pitcher") {
            if (s.ipOuts <= 0) {
                val ovr = calculateOVR(state)
                return ((0.76 - (ovr - 50) * 0.004).coerceIn(0.550, 0.850) * 1000.0).roundToInt() / 1000.0
            }
            val innings = s.ipOuts / 3.0
            val era = (s.er * 9.0) / max(0.33, innings)
            val whip = (s.ha + s.bbPit) / max(0.33, innings)
            val value = (0.580 + (era * 0.032) + (whip * 0.06)).coerceIn(0.450, 1.050)
            return (value * 1000.0).roundToInt() / 1000.0
        }
        if (s.ab <= 0) {
            val ovr = calculateOVR(state)
            return ((0.700 + (ovr - 50) * 0.008).coerceIn(0.620, 0.980) * 1000.0).roundToInt() / 1000.0
        }
        val pa = max(1, s.ab + s.bb + s.sf)
        val obp = (s.hits + s.bb).toDouble() / pa
        val singles = max(0, s.hits - s.doubles - s.triples - s.hr)
        val totalBases = singles + (s.doubles * 2) + (s.triples * 3) + (s.hr * 4)
        val slg = totalBases.toDouble() / s.ab
        return ((obp + slg).coerceIn(0.300, 1.600) * 1000.0).roundToInt() / 1000.0
    }

    fun calculatePlayerWAR(state: GameState, precomputedOvr: Int? = null): Double {
        val ovr = precomputedOvr ?: calculateOVR(state)
        val s = state.seasonStats
        val rawWar = if (state.player.role == "pitcher") {
            val innings = s.ipOuts / 3.0
            val era = if (s.ipOuts > 0) (s.er * 9.0) / max(0.33, innings) else 3.60
            val kBonus = s.soPit * 0.025
            val ipBonus = innings * 0.035
            val ovrBase = (ovr - 55) * 0.10
            val eraAdjust = (4.20 - era) * 0.45
            ovrBase + ipBonus + kBonus + eraAdjust
        } else {
            val ops = calculatePlayerOPS(state)
            ((ovr - 55) * 0.12) + (ops * 1.45) + (s.games * 0.035)
        }
        return (max(-1.0, rawWar) * 10.0).roundToInt() / 10.0
    }

    fun resolvePlayerNationalPosition(state: GameState): String {
        if (state.player.role == "pitcher") {
            return when {
                state.pitchingRole.contains("마무리") || state.pitchingRole == "CP" -> "CP"
                state.pitchingRole.contains("중계") || state.pitchingRole.contains("불펜") || state.pitchingRole == "RP" -> "RP"
                else -> "SP"
            }
        }
        val raw = state.player.pos.uppercase()
        return if (raw in setOf("C", "1B", "2B", "3B", "SS", "LF", "CF", "RF", "DH")) raw else "1B"
    }

    /** 현행 대한민국 야구 국가대표 28인 엔트리 기준 포지션별 선발 인원 */
    fun getNationalSelectionCut(positionFilter: String): Int = when (positionFilter) {
        "SP" -> 5
        "RP" -> 5
        "CP" -> 3
        "C" -> 2
        "1B" -> 1
        "2B" -> 2
        "3B" -> 1
        "SS" -> 2
        "LF" -> 2
        "CF" -> 2
        "RF" -> 2
        "DH" -> 1
        "ALL" -> 15
        else -> 2
    }

    fun computeNationalTeamRanking(
        state: GameState,
        precomputedOvr: Int? = null,
        positionFilter: String = "ALL"
    ): List<NationalRankingEntry> {
        val ovr = precomputedOvr ?: calculateOVR(state)
        val ops = calculatePlayerOPS(state)
        val war = calculatePlayerWAR(state, ovr)
        val myPos = resolvePlayerNationalPosition(state)
        val ss = state.seasonStats
        val myIsPitcher = state.player.role == "pitcher"
        val (myCol1, myCol2, myCol3, myStatSummary) = if (myIsPitcher) {
            if (ss.ipOuts > 0) {
                val era = (ss.er * 27.0) / ss.ipOuts
                val c1 = String.format(java.util.Locale.US, "%.2f", era)
                val c2 = when (myPos) {
                    "CP" -> if (ss.saves > 0) "${ss.saves}세" else "${ss.wins}승"
                    "RP" -> if (ss.holds > 0) "${ss.holds}홀" else "${ss.wins}승"
                    else -> "${ss.wins}승"
                }
                val c3 = "${ss.soPit}K"
                listOf(c1, c2, c3, "ERA $c1 · ${ss.wins}승 · ${ss.soPit}K")
            } else {
                listOf("-", "0승", "0K", "ERA - · 0승 · 0K")
            }
        } else {
            val avgStr = if (ss.ab > 0) {
                String.format(java.util.Locale.US, "%.3f", ss.hits.toDouble() / ss.ab).removePrefix("0")
            } else ".000"
            val opsStr = if (ss.ab > 0) {
                String.format(java.util.Locale.US, "%.3f", ops).removePrefix("0")
            } else ".000"
            val hrStr = "${ss.hr}HR"
            listOf(avgStr, hrStr, opsStr, "$avgStr · $hrStr · OPS $opsStr")
        }
        val myEntry = NationalRankingEntry(
            rank = 0,
            name = state.player.name,
            league = getShortLeagueName(state),
            team = state.player.team,
            ovr = ovr,
            ops = ops,
            war = war,
            score = ovr * 0.55 + war * 6.5 + ops * 22.0,
            isMe = true,
            pos = myPos,
            statSummary = myStatSummary,
            isPitcher = myIsPitcher,
            statCol1 = myCol1,
            statCol2 = myCol2,
            statCol3 = myCol3
        )
        val pitcherPositions = setOf("SP", "RP", "CP")
        val batterPositions = setOf("C", "1B", "2B", "3B", "SS", "LF", "CF", "RF", "DH")
        val (pool, includeMe) = when {
            positionFilter == "ALL" -> {
                val rolePool = if (state.player.role == "pitcher") GameCatalog.KOREAN_PITCHER_POOL else GameCatalog.KOREAN_BATTER_POOL
                rolePool to true
            }
            positionFilter in pitcherPositions -> {
                GameCatalog.KOREAN_PITCHER_POOL.filter { it.pos == positionFilter } to (state.player.role == "pitcher" && myPos == positionFilter)
            }
            positionFilter in batterPositions -> {
                GameCatalog.KOREAN_BATTER_POOL.filter { it.pos == positionFilter } to (state.player.role == "batter" && myPos == positionFilter)
            }
            else -> {
                val rolePool = if (state.player.role == "pitcher") GameCatalog.KOREAN_PITCHER_POOL else GameCatalog.KOREAN_BATTER_POOL
                rolePool to true
            }
        }
        val others = pool.map { p ->
            val npcIsPitcher = p.pos in pitcherPositions
            val (c1, c2, c3, npcSummary) = if (npcIsPitcher) {
                val era = ((p.ops - 0.50) * 14.0 + 1.45).coerceIn(1.75, 4.35)
                val eraStr = String.format(java.util.Locale.US, "%.2f", era)
                val wins = (p.war * 2.5 + 1.0).roundToInt().coerceIn(3, 16)
                val so = (p.war * 24.0 + p.ovr * 0.65).roundToInt().coerceIn(55, 210)
                if (p.pos == "CP" || p.pos == "RP") {
                    val svOrHld = (p.war * 10.0).roundToInt().coerceIn(10, 38)
                    val label = if (p.pos == "CP") "세" else "홀"
                    val kVal = (so * 0.55).roundToInt()
                    listOf(eraStr, "$svOrHld$label", "${kVal}K", "ERA $eraStr · $svOrHld$label · ${kVal}K")
                } else {
                    listOf(eraStr, "${wins}승", "${so}K", "ERA $eraStr · ${wins}승 · ${so}K")
                }
            } else {
                val avg = (0.242 + (p.ops - 0.720) * 0.34).coerceIn(0.245, 0.352)
                val hr = ((p.ops - 0.690) * 105.0).roundToInt().coerceIn(6, 38)
                val opsStr = String.format(java.util.Locale.US, "%.3f", p.ops).removePrefix("0")
                val avgStr = String.format(java.util.Locale.US, "%.3f", avg).removePrefix("0")
                val hrStr = "${hr}HR"
                listOf(avgStr, hrStr, opsStr, "$avgStr · $hrStr · OPS $opsStr")
            }
            NationalRankingEntry(
                rank = 0,
                name = p.name,
                league = p.league,
                team = p.team,
                ovr = p.ovr,
                ops = p.ops,
                war = p.war,
                score = p.ovr * 0.55 + p.war * 6.5 + p.ops * 22.0,
                isMe = false,
                pos = p.pos,
                statSummary = npcSummary,
                isPitcher = npcIsPitcher,
                statCol1 = c1,
                statCol2 = c2,
                statCol3 = c3
            )
        }
        val combined = if (includeMe) others + myEntry else others
        val ranked = combined
            .sortedByDescending { it.score }
            .mapIndexed { index, entry -> entry.copy(rank = index + 1) }
        val top20 = ranked.take(20)
        if (!includeMe) return top20
        val rankedMe = ranked.firstOrNull { it.isMe } ?: return top20
        return if (rankedMe.rank <= 20) top20 else top20 + rankedMe
    }

    fun getNationalTeamSelectionStatus(
        state: GameState,
        precomputedOvr: Int? = null
    ): String {
        val myPos = resolvePlayerNationalPosition(state)
        val ranking = computeNationalTeamRanking(state, precomputedOvr, positionFilter = myPos)
        val myRank = ranking.firstOrNull { it.isMe }?.rank ?: ranking.size
        val cut = getNationalSelectionCut(myPos)
        return if (myRank <= cut) "🇰🇷 국가대표($myPos) 발탁!" else "$myPos 국대 ${myRank}위"
    }

    fun moveToWorldLeague(
        state: GameState,
        trackId: String,
        random: Random = Random.Default
    ): Pair<GameState, String> {
        val track = (GameCatalog.WORLD_LEAGUE_ROADMAP + listOf(
            GameCatalog.KBO_FUTURES_TRACK,
            GameCatalog.MILB_AA_TRACK,
            GameCatalog.MILB_AAA_TRACK
        )).find { it.id == trackId }
            ?: return state to "리그 정보를 찾을 수 없습니다."
        val ovr = calculateOVR(state)
        if (ovr < track.reqOvr) {
            return state to "진출 조건 미달! (${track.fullName} 요구 OVR ${track.reqOvr}, 현재 $ovr)"
        }
        val targetIdx = track.targetLeagueIdx
        val league = GameCatalog.LEAGUES.getOrNull(targetIdx) ?: return state to "리그 정보 없음"
        val chosenTeam = if (state.player.team in track.teams) {
            state.player.team
        } else {
            track.teams.firstOrNull() ?: league.teams.firstOrNull() ?: state.player.team
        }
        val oppList = track.teams.filter { it != chosenTeam }
        val opp = if (oppList.isNotEmpty()) oppList[random.nextInt(oppList.size)] else chosenTeam
        val baseSalary = when (track.id) {
            "kr_hs", "kr_col", "jp_hs", "jp_col", "us_hs", "us_col" -> 0L
            else -> league.salary
        }
        val bonus = if (baseSalary > 0L) (baseSalary * 0.15).roundToLong() else 0L
        val nextSalary = if (baseSalary > 0L) max(state.player.salary, baseSalary) else state.player.salary
        val brand = GameCatalog.getTeamBrand(chosenTeam)
        val headline = "🌏 [리그 이동] ${brand.icon} #${state.player.jerseyNumber} ${state.player.name}, ${track.fullName} ($chosenTeam) 합류!"
        val article = NewsArticle(
            category = "리그 진출",
            title = headline,
            body = "${state.player.name} 선수가 종합 OVR ${ovr}의 기량을 인정받아 ${track.fullName}(${track.gamesPerSeason}경기제) 소속 ${chosenTeam}에 공식 합류했습니다.",
            dateStr = "${state.date.month}/${state.date.day}"
        )
        val config = GameCatalog.getLeagueTournamentConfig(track.id)
        val localizedRival = if (track.country == "KR") {
            state.rivalName
        } else {
            GameCatalog.generateLocalizedPlayerName(track.country, track.id.hashCode() + state.date.year)
        }
        val updated = state.copy(
            player = state.player.copy(
                leagueIdx = targetIdx,
                team = chosenTeam,
                salary = nextSalary,
                gradeYear = if (track.id == "kr_hs") state.player.gradeYear.coerceIn(1, 3) else 0,
                worldLeagueId = track.id
            ),
            resources = state.resources.copy(money = state.resources.money + bonus),
            date = state.date.copy(
                nextOpponent = opp,
                nextMatchDateStr = "${config.seasonStartMonth}월 개막 · ${track.shortName}"
            ),
            teamStandings = buildInitialStandingsForTeams(track.teams, chosenTeam),
            rivalName = localizedRival,
            activePostseasonStage = null,
            seasonCompletedYear = null,
            isFuturesLeague = false,
            newsHeadline = headline,
            newsArchive = (listOf(article) + state.newsArchive).take(25)
        )
        return updated to "${track.countryFlag} ${track.fullName}(${track.gamesPerSeason}경기) · ${chosenTeam} 합류 완료!"
    }

    // --- v25 ~ v27 신규 시스템: 개인/드래프트 순위 · 스폰서 · 투수로테이션 · 케미 · 올스타 · 멘토링 · 에이전트 · 영구결번 ---

    fun buildLeagueBattingLeaders(
        state: GameState,
        sortBy: String = "avg",
        ascending: Boolean = false
    ): List<LeagueBatterLeader> {
        val track = GameCatalog.resolveWorldLeagueTrack(state)
        val teams = track.teams.ifEmpty { GameCatalog.LEAGUES[0].teams }
        val poss = listOf("C", "1B", "2B", "3B", "SS", "LF", "CF", "RF", "DH")
        val gamesScale = max(12, state.seasonStats.games).coerceAtMost(144)
        val tierBias = when (state.player.leagueIdx) {
            in 0..2 -> -0.020
            3 -> -0.008
            4 -> 0.0
            5 -> 0.006
            else -> 0.015
        }

        val rawList = mutableListOf<LeagueBatterLeader>()
        // 내 리그의 모든 구단 타자들을 국적에 맞는 선수명으로 생성하여 구분 표시
        teams.forEachIndexed { tIdx, team ->
            val battersPerTeam = if (team == state.player.team && (state.player.role == "batter" || state.twoWayEnabled)) 2 else 3
            val teamCountry = GameCatalog.resolveTeamCountry(team, track.country)
            for (slot in 0 until battersPerTeam) {
                val seed = (team.hashCode() * 31 + tIdx * 17 + slot * 53 + track.id.hashCode()).let { if (it < 0) -it else it }
                val nm = GameCatalog.generateLocalizedPlayerName(teamCountry, seed)
                val pos = poss[(tIdx * 3 + slot) % poss.size]
                val avgNum = (0.345 - ((seed % 11) * 0.011) + tierBias).coerceIn(0.215, 0.398)
                val ab = max(24, (gamesScale * (3.9 - slot * 0.22)).roundToInt())
                val hits = max(5, (ab * avgNum).roundToInt())
                val hr = max(0, ((28 - (seed % 21)) * (gamesScale / 120.0)).roundToInt())
                val rbi = max(3, ((92 - (seed % 52)) * (gamesScale / 120.0)).roundToInt())
                val runs = max(3, ((80 - (seed % 46)) * (gamesScale / 120.0)).roundToInt())
                val sb = max(0, ((24 - (seed % 20)) * (gamesScale / 120.0)).roundToInt())
                val opsNum = (avgNum * 2.42 + hr * 0.011).coerceIn(0.580, 1.150)
                val wrcPlus = ((opsNum / 0.740) * 100.0).roundToInt().coerceIn(65, 215)
                val war = ((wrcPlus - 90) * 0.045 + hr * 0.14 + sb * 0.04).coerceAtLeast(0.1)
                rawList.add(
                    LeagueBatterLeader(
                        rank = 0,
                        name = nm,
                        team = team,
                        pos = pos,
                        avg = String.format(java.util.Locale.US, "%.3f", avgNum).removePrefix("0"),
                        hr = hr,
                        rbi = rbi,
                        ops = String.format(java.util.Locale.US, "%.3f", opsNum).removePrefix("0"),
                        isMe = false,
                        ab = ab,
                        hits = hits,
                        runs = runs,
                        sb = sb,
                        wrcPlus = wrcPlus,
                        war = ((war * 10.0).roundToInt() / 10.0)
                    )
                )
            }
        }

        if (state.player.role == "batter" || state.twoWayEnabled) {
            val s = state.seasonStats
            val myAvgNum = if (s.ab > 0) s.hits.toDouble() / s.ab else 0.0
            val myOpsNum = if (s.ab > 0) calculatePlayerOPS(state) else 0.0
            val myWrcPlus = if (s.ab > 0) ((myOpsNum / 0.740) * 100.0).roundToInt().coerceIn(50, 240) else 80
            val myWar = ((myWrcPlus - 90) * 0.042 + s.hr * 0.18 + s.sb * 0.05 + s.games * 0.02).coerceAtLeast(0.1)
            rawList.add(
                LeagueBatterLeader(
                    rank = 0,
                    name = "${state.player.name} (나)",
                    team = state.player.team,
                    pos = if (state.player.role == "batter") state.player.pos else "DH",
                    avg = if (s.ab > 0) String.format(java.util.Locale.US, "%.3f", myAvgNum).removePrefix("0") else ".000",
                    hr = s.hr,
                    rbi = s.rbi,
                    ops = if (s.ab > 0) String.format(java.util.Locale.US, "%.3f", myOpsNum).removePrefix("0") else ".000",
                    isMe = true,
                    ab = s.ab,
                    hits = s.hits,
                    runs = s.runs,
                    sb = s.sb,
                    wrcPlus = myWrcPlus,
                    war = ((myWar * 10.0).roundToInt() / 10.0)
                )
            )
        }

        fun batterMetric(entry: LeagueBatterLeader): Double = when (sortBy) {
            "rbi" -> entry.rbi.toDouble()
            "runs" -> entry.runs.toDouble()
            "hr" -> entry.hr.toDouble()
            "hits" -> entry.hits.toDouble()
            "sb" -> entry.sb.toDouble()
            "ops" -> entry.ops.toDoubleOrNull() ?: 0.0
            else -> entry.avg.toDoubleOrNull() ?: 0.0
        }

        val sorted = if (ascending) {
            rawList.sortedWith(
                compareBy<LeagueBatterLeader> { batterMetric(it) }
                    .thenBy { it.ops.toDoubleOrNull() ?: 0.0 }
            )
        } else {
            rawList.sortedWith(
                compareByDescending<LeagueBatterLeader> { batterMetric(it) }
                    .thenByDescending { it.ops.toDoubleOrNull() ?: 0.0 }
            )
        }
        return sorted.mapIndexed { idx, item -> item.copy(rank = idx + 1) }
    }

    private fun parseIpStringToOuts(ip: String): Int {
        val parts = ip.split(".")
        val innings = parts.getOrNull(0)?.toIntOrNull() ?: 0
        val outs = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 2) ?: 0
        return innings * 3 + outs
    }

    fun buildLeaguePitchingLeaders(
        state: GameState,
        sortBy: String = "era",
        ascending: Boolean = true
    ): List<LeaguePitcherLeader> {
        val track = GameCatalog.resolveWorldLeagueTrack(state)
        val teams = track.teams.ifEmpty { GameCatalog.LEAGUES[0].teams }
        val roles = listOf("SP", "RP", "CL")
        val gamesScale = max(12, state.seasonStats.games).coerceAtMost(144)

        val rawList = mutableListOf<LeaguePitcherLeader>()
        // 내 리그의 모든 구단 투수들을 구단 국적에 맞는 선수명으로 생성
        teams.forEachIndexed { tIdx, team ->
            val pitchersPerTeam = if (team == state.player.team && (state.player.role == "pitcher" || state.twoWayEnabled)) 2 else 3
            val teamCountry = GameCatalog.resolveTeamCountry(team, track.country)
            for (slot in 0 until pitchersPerTeam) {
                val seed = (team.hashCode() * 37 + tIdx * 23 + slot * 61 + track.id.hashCode() + 991).let { if (it < 0) -it else it }
                val nm = GameCatalog.generateLocalizedPlayerName(teamCountry, seed)
                val role = roles[slot % roles.size]
                val eraVal = (2.15 + (seed % 15) * 0.22 + if (role == "SP") 0.15 else 0.0).coerceIn(1.40, 5.80)
                val wins = max(1, ((if (role == "SP") 15 - (seed % 10) else 6 - (seed % 4)) * (gamesScale / 120.0)).roundToInt())
                val losses = max(1, ((2 + (seed % 8)) * (gamesScale / 120.0)).roundToInt())
                val saves = if (role == "CL") max(2, ((32 - (seed % 16)) * (gamesScale / 120.0)).roundToInt()) else 0
                val holds = if (role == "RP") max(2, ((28 - (seed % 14)) * (gamesScale / 120.0)).roundToInt()) else 0
                val ipDouble = max(8.0, ((if (role == "SP") 158.0 else 58.0) - (seed % 7) * 5.5) * (gamesScale / 120.0))
                val ipOuts = (ipDouble * 3.0).roundToInt()
                val ipStr = "${ipOuts / 3}.${ipOuts % 3}"
                val so = max(10, (((if (role == "SP") 170 else 72) - (seed % 32)) * (gamesScale / 120.0)).roundToInt())
                val runsAllowed = max(2, ((eraVal * (ipOuts / 27.0)) * 1.12).roundToInt())
                val saGu = max(1, ((3 + (seed % 7)) * (gamesScale / 120.0)).roundToInt())
                val whipVal = (0.90 + (seed % 10) * 0.06).coerceIn(0.80, 1.65)
                val k9Val = if (ipOuts > 0) (so * 27.0) / ipOuts else 7.5
                val war = ((4.50 - eraVal) * 1.4 + wins * 0.16 + saves * 0.08 + holds * 0.04).coerceAtLeast(0.1)
                rawList.add(
                    LeaguePitcherLeader(
                        rank = 0,
                        name = nm,
                        team = team,
                        role = role,
                        wins = wins,
                        losses = losses,
                        era = String.format(java.util.Locale.US, "%.2f", eraVal),
                        so = so,
                        isMe = false,
                        ip = ipStr,
                        whip = String.format(java.util.Locale.US, "%.2f", whipVal),
                        saves = saves,
                        holds = holds,
                        runsAllowed = runsAllowed,
                        saGu = saGu,
                        k9 = String.format(java.util.Locale.US, "%.1f", k9Val),
                        war = ((war * 10.0).roundToInt() / 10.0)
                    )
                )
            }
        }

        if (state.player.role == "pitcher" || state.twoWayEnabled) {
            val s = state.seasonStats
            val myEraVal = if (s.ipOuts > 0) (s.er * 27.0) / s.ipOuts else 9.99
            val myIpStr = "${s.ipOuts / 3}.${s.ipOuts % 3}"
            val myWhipVal = if (s.ipOuts > 0) ((s.ha + s.bbPit) * 3.0) / s.ipOuts else 1.25
            val myK9Val = if (s.ipOuts > 0) (s.soPit * 27.0) / s.ipOuts else 0.0
            val myWar = if (s.ipOuts > 0) ((4.50 - myEraVal) * 1.3 + s.wins * 0.2 + s.saves * 0.1 + s.soPit * 0.02).coerceAtLeast(0.1) else 0.1
            val myRunsAllowed = if (s.runsAllowed > 0) s.runsAllowed else s.er
            val mySaGu = s.hbpPit
            rawList.add(
                LeaguePitcherLeader(
                    rank = 0,
                    name = "${state.player.name} (나)",
                    team = state.player.team,
                    role = state.pitchingRole,
                    wins = s.wins,
                    losses = s.losses,
                    era = if (s.ipOuts > 0) String.format(java.util.Locale.US, "%.2f", myEraVal) else "0.00",
                    so = s.soPit,
                    isMe = true,
                    ip = myIpStr,
                    whip = String.format(java.util.Locale.US, "%.2f", myWhipVal),
                    saves = s.saves,
                    holds = s.holds,
                    runsAllowed = myRunsAllowed,
                    saGu = mySaGu,
                    k9 = String.format(java.util.Locale.US, "%.1f", myK9Val),
                    war = ((myWar * 10.0).roundToInt() / 10.0)
                )
            )
        }

        fun pitcherMetric(entry: LeaguePitcherLeader): Double = when (sortBy) {
            "wl" -> entry.wins * 100.0 - entry.losses
            "saves" -> entry.saves.toDouble()
            "holds" -> entry.holds.toDouble()
            "ip" -> parseIpStringToOuts(entry.ip).toDouble()
            "so" -> entry.so.toDouble()
            "runs" -> entry.runsAllowed.toDouble()
            "sagu" -> entry.saGu.toDouble()
            else -> {
                val outs = parseIpStringToOuts(entry.ip)
                if (outs == 0) {
                    if (ascending) 999.0 else -1.0
                } else {
                    entry.era.toDoubleOrNull() ?: 99.0
                }
            }
        }

        val sorted = if (ascending) {
            rawList.sortedWith(
                compareBy<LeaguePitcherLeader> { pitcherMetric(it) }
                    .thenBy { parseIpStringToOuts(it.ip).let { outs -> if (outs == 0) 999.0 else it.era.toDoubleOrNull() ?: 99.0 } }
            )
        } else {
            rawList.sortedWith(
                compareByDescending<LeaguePitcherLeader> { pitcherMetric(it) }
                    .thenBy { parseIpStringToOuts(it.ip).let { outs -> if (outs == 0) 999.0 else it.era.toDoubleOrNull() ?: 99.0 } }
            )
        }
        return sorted.mapIndexed { idx, item -> item.copy(rank = idx + 1) }
    }

    fun buildDraftRankings(state: GameState): List<DraftProspectEntry> {
        val ovr = calculateOVR(state)
        val s = state.seasonStats
        // 드래프트 순위는 오직 현재 시즌 성적(current season stats)만으로 산출 (OVR 미포함)
        // 표본 보정 + 효율(AVG/OPS, ERA/WHIP) 게이트를 적용해 저조한 성적(저타율/고방어율)이 단순 누적치로 상위권에 오르는 현상 방지
        val myStatScore = if (s.games <= 0 && (state.player.role == "batter" && s.ab <= 0 || state.player.role == "pitcher" && s.ipOuts <= 0)) {
            0.0
        } else if (state.player.role == "batter") {
            if (s.ab <= 0) {
                0.0
            } else {
                val avg = s.hits.toDouble() / s.ab
                val ops = calculatePlayerOPS(state)
                val sampleFactor = min(1.0, max(s.ab / 45.0, s.games / 12.0))
                val avgComp = ((avg - 0.230) * 145.0).coerceIn(-18.0, 42.0)
                val opsComp = ((ops - 0.650) * 62.0).coerceIn(-18.0, 44.0)
                val effGate = ((ops - 0.550) / 0.250).coerceIn(0.05, 1.0)
                val prodBonus = min(14.0, s.hr * 1.35 + (s.hr.toDouble() / max(1, s.games)) * 12.0) +
                    min(8.0, (s.rbi + s.runs) * 0.14) +
                    min(4.0, s.sb * 0.25)
                ((avgComp + opsComp + prodBonus * effGate) * sampleFactor).coerceIn(0.0, 82.0)
            }
        } else {
            if (s.ipOuts <= 0) {
                0.0
            } else {
                val era = (s.er * 27.0) / s.ipOuts
                val ip = s.ipOuts / 3.0
                val sampleFactor = min(1.0, max(ip / 24.0, s.games / 5.0))
                val eraScore = ((3.80 - era) * 14.5).coerceIn(-25.0, 42.0)
                val whip = (s.ha + s.bbPit).toDouble() / max(0.33, ip)
                val whipScore = ((1.35 - whip) * 18.0).coerceIn(-12.0, 14.0)
                val k9 = (s.soPit * 9.0) / max(0.33, ip)
                val kScore = min(14.0, max(0.0, k9 - 5.0) * 1.45 + s.soPit * 0.06)
                val winCredit = min(16.0, max(0.0, s.wins * 1.7 + s.saves * 1.0 + s.holds * 0.7 - s.losses * 1.2))
                val eraGate = if (era <= 3.50) 1.0 else ((5.50 - era) / 2.00).coerceIn(0.0, 1.0)
                ((eraScore + whipScore + (kScore + winCredit) * eraGate) * sampleFactor).coerceIn(0.0, 82.0)
            }
        }

        val myIsPitcher = state.player.role == "pitcher"
        val (myC1, myC2, myC3, mySum) = if (myIsPitcher) {
            if (s.ipOuts > 0) {
                val era = (s.er * 27.0) / s.ipOuts
                val c1 = String.format(java.util.Locale.US, "%.2f", era)
                val c2 = "${s.wins}승"
                val c3 = "${s.soPit}K"
                listOf(c1, c2, c3, "ERA $c1 · $c2 · $c3")
            } else {
                listOf("-", "0승", "0K", "ERA - · 0승 · 0K")
            }
        } else {
            val avgStr = if (s.ab > 0) String.format(java.util.Locale.US, "%.3f", s.hits.toDouble() / s.ab).removePrefix("0") else ".000"
            val opsVal = if (s.ab > 0) calculatePlayerOPS(state) else 0.0
            val opsStr = if (s.ab > 0) String.format(java.util.Locale.US, "%.3f", opsVal).removePrefix("0") else ".000"
            val hrStr = "${s.hr}HR"
            listOf(avgStr, hrStr, opsStr, "$avgStr · $hrStr · OPS $opsStr")
        }

        data class RawProspect(
            val name: String,
            val team: String,
            val pos: String,
            val ovr: Int,
            val statScore: Double,
            val isMe: Boolean,
            val isPitcher: Boolean,
            val c1: String,
            val c2: String,
            val c3: String,
            val statSummary: String
        )
        val track = GameCatalog.resolveWorldLeagueTrack(state)
        val draftTeams = track.teams.ifEmpty { listOf("전주고", "덕수고", "대구상원고", "서울고", "유신고", "휘문고", "경남고", "강릉고") }
        val prospectTemplates = listOf(
            Triple("정우진", "SP", 72 to 74.0),
            Triple("정현민", "SP", 70 to 68.5),
            Triple("김태훈", "SP", 68 to 62.0),
            Triple("배찬우", "SP", 66 to 56.5),
            Triple("김영훈", "RP", 64 to 51.0),
            Triple("박준수", "2B", 63 to 46.5),
            Triple("심재현", "2B", 61 to 41.0),
            Triple("염승우", "SS", 58 to 34.5),
            Triple("양현준", "OF", 54 to 27.0),
            Triple("이율민", "C", 50 to 19.5)
        )
        val defaultKrTeams = listOf("전주고", "덕수고", "덕수고", "대구상원고", "서울고", "덕수고", "유신고", "휘문고", "경남고", "강릉고")
        val rawStats = listOf(
            listOf("1.32", "9승", "112K", "ERA 1.32 · 9승 · 112K"),
            listOf("1.68", "8승", "98K", "ERA 1.68 · 8승 · 98K"),
            listOf("1.95", "7승", "84K", "ERA 1.95 · 7승 · 84K"),
            listOf("2.24", "6승", "79K", "ERA 2.24 · 6승 · 79K"),
            listOf("2.40", "5승", "64K", "ERA 2.40 · 5승 · 64K"),
            listOf(".386", "6HR", "1.084", ".386 · 6HR · OPS 1.084"),
            listOf(".362", "5HR", "1.012", ".362 · 5HR · OPS 1.012"),
            listOf(".341", "4HR", ".948", ".341 · 4HR · OPS .948"),
            listOf(".318", "3HR", ".882", ".318 · 3HR · OPS .882"),
            listOf(".294", "2HR", ".815", ".294 · 2HR · OPS .815")
        )
        val aiProspects = prospectTemplates.mapIndexed { idx, (krName, pos, ovrAndScore) ->
            val teamLabel = if (track.id == "kr_hs") defaultKrTeams[idx] else draftTeams[idx % draftTeams.size]
            val country = GameCatalog.resolveTeamCountry(teamLabel, track.country)
            val displayName = if (country == "KR") {
                krName
            } else {
                GameCatalog.generateLocalizedPlayerName(country, idx * 43 + track.id.hashCode() + 701)
            }
            val st = rawStats[idx]
            RawProspect(
                name = displayName,
                team = teamLabel,
                pos = pos,
                ovr = ovrAndScore.first,
                statScore = ovrAndScore.second,
                isMe = false,
                isPitcher = idx < 5,
                c1 = st[0],
                c2 = st[1],
                c3 = st[2],
                statSummary = st[3]
            )
        }
        val prospects = (aiProspects + RawProspect(
            "${state.player.name} (나)",
            state.player.team,
            state.player.pos,
            ovr,
            (myStatScore * 10.0).roundToInt() / 10.0,
            true,
            myIsPitcher,
            myC1,
            myC2,
            myC3,
            mySum
        )).sortedByDescending { it.statScore }

        return prospects.mapIndexed { idx, item ->
            val rank = idx + 1
            val roundLabel = when {
                rank <= 3 -> "1R ${rank}순위"
                rank <= 6 -> "1R 중하위"
                rank <= 9 -> "2R 지명"
                else -> "3~5R 육성"
            }
            val projectedGrade = when {
                rank == 1 -> "SS"
                rank == 2 -> "S+"
                rank <= 4 -> "A+"
                rank <= 6 -> "A"
                rank <= 8 -> "B+"
                rank <= 10 -> "B"
                else -> "C"
            }
            DraftProspectEntry(
                rank = rank,
                name = item.name,
                team = item.team,
                pos = item.pos,
                ovr = item.ovr,
                roundLabel = roundLabel,
                score = item.statScore,
                isMe = item.isMe,
                projectedGrade = projectedGrade,
                statSummary = item.statSummary,
                isPitcher = item.isPitcher,
                statCol1 = item.c1,
                statCol2 = item.c2,
                statCol3 = item.c3
            )
        }
    }

    fun isSponsorMissionCleared(state: GameState): Boolean {
        val s = state.seasonStats
        return if (state.player.role == "batter") {
            val avg = if (s.ab > 0) s.hits.toDouble() / s.ab else 0.0
            avg >= 0.300 && s.hr >= 2
        } else {
            val era = if (s.ipOuts > 0) (s.er * 27.0) / s.ipOuts else 9.99
            s.wins >= 2 && s.soPit >= 15 && era <= 3.50
        }
    }

    fun claimSponsorMission(state: GameState): Pair<GameState, String> {
        if (state.sponsorMissionClaimed) {
            return state to "이미 이번 시즌 스폰서 미션 보상을 수령했습니다."
        }
        if (!isSponsorMissionCleared(state)) {
            val cond = if (state.player.role == "batter") "타율 .300+ & 홈런 2개 이상" else "2승+ & 15탈삼진+ & ERA 3.50 이하"
            return state to "스폰서 미션 조건 미달! ($cond)"
        }
        val rewardFans = 1_200
        val rewardCash = 500_000L
        val salaryAdd = if (state.player.leagueIdx >= 3) 2_500_000L else 0L
        val hl = "💼 [스폰서 미션 달성] ${state.sponsorMissionName} 보상 수령! (팬 +1,200 · +500,000원)"
        val article = NewsArticle(
            category = "스폰서십",
            title = hl,
            body = "${state.player.name} 선수가 ${state.sponsorMissionName} 시즌 스폰서 미션을 완수하여 팬 +1,200명과 후원금 500,000원을 획득했습니다.",
            dateStr = "${state.date.month}/${state.date.day}"
        )
        val next = state.copy(
            sponsorMissionClaimed = true,
            fans = state.fans + rewardFans,
            player = state.player.copy(salary = state.player.salary + salaryAdd),
            resources = state.resources.copy(money = state.resources.money + rewardCash),
            seasonStats = state.seasonStats.copy(moneyEarned = state.seasonStats.moneyEarned + rewardCash),
            careerStats = state.careerStats.copy(moneyEarned = state.careerStats.moneyEarned + rewardCash),
            newsHeadline = hl,
            newsArchive = (listOf(article) + state.newsArchive).take(25)
        )
        val (fanChecked, fanNotice) = checkDynamicFanMilestone(next)
        val (autoSynced, investNotice) = syncAutoInvestments(fanChecked)
        return autoSynced to (investNotice ?: fanNotice ?: hl)
    }

    fun restPitchingRotation(state: GameState): Pair<GameState, String> {
        val nextRest = state.pitcherRestDays + 2
        val nextFatigue = max(0, state.pitcherFatigue - 25)
        val nextHp = min(state.resources.maxHp, state.resources.hp + 15)
        val hl = "🩺 [로테이션 휴식] 휴식일 ${nextRest}일 확보 · 투구 피로도 ${nextFatigue}% · HP +15"
        return state.copy(
            pitcherRestDays = nextRest,
            pitcherFatigue = nextFatigue,
            resources = state.resources.copy(hp = nextHp, condition = min(100, state.resources.condition + 8)),
            newsHeadline = hl
        ) to hl
    }

    fun toggleTwoWayMode(state: GameState): Pair<GameState, String> {
        val nextFlag = !state.twoWayEnabled
        val hl = if (nextFlag) {
            "⚡ [이도류 활성화] 타자+투수 투타 겸업 기록 집계 시작 (${state.pitchingRole})"
        } else {
            "⚾ [본 포지션 전념] 이도류 모드를 해제하고 본업에 집중합니다."
        }
        return state.copy(twoWayEnabled = nextFlag, newsHeadline = hl) to hl
    }

    fun cyclePitchingRole(state: GameState): Pair<GameState, String> {
        val order = listOf("SP", "RP", "CL")
        val nextRole = order[(order.indexOf(state.pitchingRole).coerceAtLeast(0) + 1) % order.size]
        val desc = when (nextRole) {
            "SP" -> "선발 로테이션"
            "RP" -> "셋업/필승조"
            else -> "마무리 세이브"
        }
        return state.copy(pitchingRole = nextRole) to "⚾ 투수 보직 전환: $nextRole ($desc)"
    }

    fun computeFanVoteRank(votes: Int): Int = when {
        votes >= 750_000 -> 1
        votes >= 450_000 -> 2
        votes >= 200_000 -> 3
        votes >= 80_000 -> 5
        votes >= 25_000 -> 10
        votes >= 5_000 -> 20
        votes >= 500 -> 35
        else -> 99
    }

    fun buildAllStarFanVoteRankings(
        state: GameState,
        positionFilter: String = "ALL"
    ): List<AllStarFanVoteEntry> {
        val track = GameCatalog.resolveWorldLeagueTrack(state)
        val teams = track.teams.ifEmpty { GameCatalog.LEAGUES[0].teams }
        val allPool = GameCatalog.KOREAN_BATTER_POOL + GameCatalog.KOREAN_PITCHER_POOL
        val raw = mutableListOf<AllStarFanVoteEntry>()
        val playerOvr = calculateOVR(state)
        val myPos = resolvePlayerNationalPosition(state)
        val normalizedFilter = positionFilter.uppercase(java.util.Locale.US)

        allPool.forEachIndexed { idx, star ->
            if (normalizedFilter == "ALL" || star.pos.equals(normalizedFilter, ignoreCase = true)) {
                val leagueBonus = if (star.league == "MLB") 140_000 else 0
                val starVotes = ((star.ovr - 66).coerceAtLeast(1) * 28_000) +
                    (star.war * 42_000).roundToInt() +
                    leagueBonus -
                    ((idx % 5) * 9_500)
                val teamLabel = if (track.country == "KR") star.team else teams.getOrElse(idx % teams.size) { star.team }
                val displayName = if (track.country == "KR") {
                    star.name
                } else {
                    val country = GameCatalog.resolveTeamCountry(teamLabel, track.country)
                    GameCatalog.generateLocalizedPlayerName(country, idx * 41 + star.name.hashCode() + track.id.hashCode())
                }
                raw.add(
                    AllStarFanVoteEntry(
                        rank = 0,
                        name = displayName,
                        team = teamLabel,
                        pos = star.pos,
                        votes = starVotes.coerceAtLeast(5_000),
                        ovr = star.ovr,
                        isMe = false
                    )
                )
            }
        }
        val includeMe = normalizedFilter == "ALL" || myPos.equals(normalizedFilter, ignoreCase = true)
        if (includeMe) {
            raw.add(
                AllStarFanVoteEntry(
                    rank = 0,
                    name = "${state.player.name} (나)",
                    team = state.player.team,
                    pos = myPos,
                    votes = state.allStarFanVotes,
                    ovr = playerOvr,
                    isMe = true
                )
            )
        }
        return raw.sortedByDescending { it.votes }
            .mapIndexed { idx, entry -> entry.copy(rank = idx + 1) }
    }

    fun calcAutoFanVoteGainFromMatch(
        role: String,
        h: HeroMatchState,
        season: PlayerSeasonStats,
        career: PlayerSeasonStats,
        isWin: Boolean,
        isPostseason: Boolean,
        isIntl: Boolean
    ): Int {
        // 경기 총 성적 기반 팬투표 자동 누적 (극악 배율)
        val perfVote = if (role == "batter") {
            h.hits * 1 + h.hr * 4 + (h.rbi / 2) + (if (h.walks >= 2) 1 else 0)
        } else {
            (h.so / 3) + (if (isWin && h.ipOuts >= 15 && h.er <= 2) 3 else 0) + (if (h.ipOuts >= 21 && h.er == 0) 4 else 0)
        }
        val careerScale = (career.hits / 80) + (career.hr / 12) + (career.rbi / 60) + (career.wins / 6) + (career.soPit / 90)
        val seasonScale = (season.hits / 30) + (season.hr / 8) + (season.wins / 4)
        val stageBonus = (if (isPostseason && isWin) 5 else 0) + (if (isIntl && isWin) 4 else 0)
        return (perfVote + careerScale + seasonScale + stageBonus).coerceAtLeast(if (h.hits > 0 || h.so > 0) 1 else 0)
    }

    fun syncAutoAwardsAndLegendStatus(state: GameState): Pair<GameState, String?> {
        var nextState = state
        val notices = mutableListOf<String>()
        val newsList = nextState.newsArchive.toMutableList()
        val dateStr = "${nextState.date.month}/${nextState.date.day}"
        val s = nextState.seasonStats
        val c = nextState.careerStats
        val votes = nextState.allStarFanVotes

        // 1. 투수 시상 자동 반영 (시즌 성적 + 팬투표)
        if (nextState.player.role == "pitcher" || nextState.twoWayEnabled) {
            val era = if (s.ipOuts > 0) (s.er * 27.0) / s.ipOuts else 9.99
            val earnedTitles = mutableListOf<String>()
            if (s.wins >= 8 && votes >= 500) earnedTitles.add("다승왕")
            if (era <= 2.95 && s.ipOuts >= 45 && votes >= 500) earnedTitles.add("ERA 1위")
            if (s.soPit >= 65 && votes >= 500) earnedTitles.add("탈삼진왕")
            if (s.saves >= 10 && votes >= 400) earnedTitles.add("구원왕")
            if (s.holds >= 10 && votes >= 400) earnedTitles.add("홀드왕")
            if (earnedTitles.isEmpty() && s.wins >= 3 && votes >= 150) earnedTitles.add("우수 투수상")

            val newlyAdded = earnedTitles.filter { it !in nextState.pitchingAwards }
            if (newlyAdded.isNotEmpty()) {
                val updatedAwards = (nextState.pitchingAwards + newlyAdded).distinct()
                val hl = "🏆 [투수 자동 시상] 성적·팬투표 반영 ${newlyAdded.joinToString(" · ")} 수상! (HOF +1)"
                newsList.add(
                    0,
                    NewsArticle(
                        category = "공식 시상",
                        title = hl,
                        body = "${nextState.player.name} 선수의 시즌 투수 성적과 팬투표(${GameCatalog.formatNumber(votes)}표)가 자동 반영되어 [${newlyAdded.joinToString(", ")}]이(가) 수여되었습니다.",
                        dateStr = dateStr
                    )
                )
                notices.add(hl)
                nextState = nextState.copy(
                    pitchingAwards = updatedAwards,
                    hofScore = nextState.hofScore + 1, // 극악 HOF +1 포인트 누적
                    resources = nextState.resources.copy(
                        motivation = min(100, nextState.resources.motivation + 6),
                        condition = min(100, nextState.resources.condition + 4)
                    )
                )
            }
        }

        // 2. 프랜차이즈 영구결번 자동 지정 (통산 성적 + 팬투표)
        if (nextState.retiredNumberLabel.isNullOrBlank()) {
            val proReady = nextState.player.leagueIdx >= 4
            val statsMet = c.hits >= 1200 || c.hr >= 200 || c.wins >= 100 || nextState.hofScore >= 40
            val votesMet = votes >= 40_000
            if (proReady && statsMet && votesMet) {
                val label = "#${nextState.player.jerseyNumber} (${nextState.player.team} 영구결번)"
                val hl = "👑 [영구결번 자동 지정] 성적·팬투표 달성으로 $label 헌액! (HOF +1)"
                newsList.add(
                    0,
                    NewsArticle(
                        category = "명예의 전당",
                        title = hl,
                        body = "${nextState.player.team} 구단이 통산 성적 및 팬투표(${GameCatalog.formatNumber(votes)}표) 기준을 충족한 ${nextState.player.name} 선수의 등번호 #${nextState.player.jerseyNumber}을 영구결번으로 자동 지정했습니다.",
                        dateStr = dateStr
                    )
                )
                notices.add(hl)
                nextState = nextState.copy(
                    retiredNumberLabel = label,
                    hofScore = nextState.hofScore + 1, // 극악 HOF +1 포인트 누적
                    careerMoments = (listOf("$label 자동 영구결번 지정") + nextState.careerMoments).take(20),
                    resources = nextState.resources.copy(
                        motivation = min(100, nextState.resources.motivation + 12),
                        condition = min(100, nextState.resources.condition + 6)
                    )
                )
            }
        }

        return if (notices.isNotEmpty()) {
            nextState.copy(
                newsHeadline = notices.first(),
                newsArchive = newsList.take(25)
            ) to notices.first()
        } else {
            nextState to null
        }
    }

    fun claimPitchingTitles(state: GameState): Pair<GameState, String> {
        val (synced, msg) = syncAutoAwardsAndLegendStatus(state)
        return synced to (msg ?: "투수 시상은 시즌 성적과 팬투표에 따라 자동으로 반영됩니다.")
    }

    fun toggleFuturesCallup(state: GameState): Pair<GameState, String> {
        if (isAmateurLeague(state)) {
            return state.copy(isFuturesLeague = false) to "고교 및 대학 리그에는 2군(퓨처스) 제도가 없습니다."
        }
        val nextFutures = !state.isFuturesLeague
        val msg = if (!nextFutures) {
            "🚀 [1군 콜업 승격] ${state.player.name}, 1군 정규 로스터 복귀! (팬 +200명)"
        } else {
            "📉 [2군 퓨처스 조정] 타격·투구 밸런스 재정비를 위해 2군 조정기에 돌입합니다."
        }
        val article = NewsArticle(
            category = "로스터 이동",
            title = msg,
            body = msg,
            dateStr = "${state.date.month}/${state.date.day}"
        )
        return state.copy(
            isFuturesLeague = nextFutures,
            battingOrder = if (nextFutures) 8 else 5,
            fans = state.fans + if (!nextFutures) 200 else 0,
            newsHeadline = msg,
            newsArchive = (listOf(article) + state.newsArchive).take(25)
        ) to msg
    }

    fun reinforceRosterAndChemistry(state: GameState): Pair<GameState, String> {
        val pool = listOf("외국인 에이스 재계약", "FA 중심타자 영입", "베테랑 포수 영입", "좌완 필승조 보강")
        val picked = pool[state.rosterReinforcements.size % pool.size]
        val nextScore = min(100, state.teamChemistry + 6)
        val boostPct = min(25, ((nextScore - 70).coerceAtLeast(0) * 0.7).roundToInt())
        val msg = "🤝 [구단 전력 보강] $picked! 팀 케미스트리 ${nextScore}점 (단기전 +${boostPct}%)"
        val article = NewsArticle(
            category = "구단 보강",
            title = msg,
            body = "${state.player.team} 프런트가 [$picked]에 성공하며 팀 케미스트리가 ${nextScore}점(포스트시즌 +${boostPct}%)으로 상승했습니다.",
            dateStr = "${state.date.month}/${state.date.day}"
        )
        return state.copy(
            teamChemistry = nextScore,
            rosterReinforcements = (state.rosterReinforcements + picked).distinct(),
            fans = state.fans + 250,
            newsHeadline = msg,
            newsArchive = (listOf(article) + state.newsArchive).take(25)
        ) to msg
    }

    fun runAllStarFanEvent(state: GameState): Pair<GameState, String> {
        val ovr = calculateOVR(state)
        val s = state.seasonStats
        // 팬투표도 극악(성적+팬 기반) 자동/소폭 반영
        val gainVotes = (s.hits * 12 + s.hr * 65 + s.wins * 80 + s.soPit * 10 + (state.fans / 10)).coerceAtLeast(25)
        val nextVotes = state.allStarFanVotes + gainVotes
        val nextRank = computeFanVoteRank(nextVotes)
        val derbyHr = 8 + (ovr % 7)
        val derbyRes = if (derbyHr >= 11) {
            "홈런 더비 우승 (${derbyHr}HR) · 올스타 MVP"
        } else {
            "올스타전 출전 · 홈런 더비 ${derbyHr}HR"
        }
        val addFans = if (nextRank == 1) 450 else 200
        val hl = "⭐ [올스타전 팬투표 ${nextRank}위] ${GameCatalog.formatNumber(nextVotes)}표 (+${gainVotes}) · $derbyRes (HOF +1)"
        val article = NewsArticle(
            category = "올스타전",
            title = hl,
            body = "${state.player.name} 선수가 올스타 팬투표(+${gainVotes}표) 및 홈런 더비 이벤트에서 활약하며 팬 +${addFans}명과 HOF +1포인트를 획득했습니다.",
            dateStr = "${state.date.month}/${state.date.day}"
        )
        val updated = state.copy(
            allStarFanVotes = nextVotes,
            allStarVoteRank = nextRank,
            allStarSelected = nextRank <= 3 || nextVotes >= 500,
            allStarDerbyResult = derbyRes,
            fans = state.fans + addFans,
            hofScore = state.hofScore + 1,
            newsHeadline = hl,
            newsArchive = (listOf(article) + state.newsArchive).take(25)
        )
        val (awardSynced, _) = syncAutoAwardsAndLegendStatus(updated)
        val (synced, investNotice) = syncAutoInvestments(awardSynced)
        return synced to (investNotice ?: hl)
    }

    fun runMentoringSession(state: GameState): Pair<GameState, String> {
        val nextCount = state.mentoringSessions + 1
        val workingStats = state.stats.toMutableMap()
        val statKey = if (state.player.role == "batter") {
            if (nextCount % 2 == 1) "contact" else "eye"
        } else {
            if (nextCount % 2 == 1) "control" else "mental"
        }
        val cur = workingStats[statKey] ?: 20
        if (cur < 100) workingStats[statKey] = cur + 1
        val statName = GameCatalog.getStatKoreanName(statKey)
        val hl = "🎓 [코칭 멘토링 ${nextCount}회] 컨디션 100% 각성 · $statName +1 상승!"
        val article = NewsArticle(
            category = "멘토링",
            title = hl,
            body = "전담 코칭스태프와 베테랑 멘토의 1:1 집중 케어로 슬럼프가 해소되고 [$statName] 능력치가 +1 상승했습니다.",
            dateStr = "${state.date.month}/${state.date.day}"
        )
        return state.copy(
            mentoringSessions = nextCount,
            stats = workingStats,
            slumpScore = 0,
            resources = state.resources.copy(
                hp = min(state.resources.maxHp, state.resources.hp + 15),
                condition = 100,
                motivation = 100
            ),
            newsHeadline = hl,
            newsArchive = (listOf(article) + state.newsArchive).take(25)
        ) to hl
    }

    fun negotiateAgentClause(state: GameState, mode: String): Pair<GameState, String> {
        return if (mode == "INCENTIVE") {
            val nextSalary = state.player.salary + 30_000_000L
            val nextOptions = (state.player.contractOptions + "성적 인센티브 +30%").distinct()
            val hl = "💼 [에이전트 협상] 성적 인센티브 조항 체결! (연봉 +3,000만원)"
            val article = NewsArticle("에이전트", hl, "에이전트 협상으로 성적 인센티브 및 보장 연봉이 상향되었습니다.", "${state.date.month}/${state.date.day}")
            state.copy(
                agentClauseType = "성적 인센티브 + 다년 보장 계약",
                incentiveActive = true,
                player = state.player.copy(salary = nextSalary, contractOptions = nextOptions),
                newsHeadline = hl,
                newsArchive = (listOf(article) + state.newsArchive).take(25)
            ) to hl
        } else {
            val nextOptions = (state.player.contractOptions + "옵트아웃 · 해외 포스팅 권리").distinct()
            val hl = "🌏 [에이전트 협상] 옵트아웃 · 해외 포스팅 조항 확보! (팬 +400명)"
            val article = NewsArticle("에이전트", hl, "해외 리그 이적 및 FA 옵트아웃 권리가 계약서에 공식 삽입되었습니다.", "${state.date.month}/${state.date.day}")
            state.copy(
                agentClauseType = "옵트아웃 · 해외 포스팅 권리 확보",
                optOutUnlocked = true,
                fans = state.fans + 400,
                player = state.player.copy(contractOptions = nextOptions),
                newsHeadline = hl,
                newsArchive = (listOf(article) + state.newsArchive).take(25)
            ) to hl
        }
    }

    fun designateRetiredNumber(state: GameState): Pair<GameState, String> {
        val (synced, msg) = syncAutoAwardsAndLegendStatus(state)
        return synced to (msg ?: "영구결번 지정은 통산 성적과 팬투표 조건 달성 시 자동으로 반영됩니다.")
    }

    fun buildSeasonHighlightText(state: GameState): String {
        val s = state.seasonStats
        val avg = if (s.ab > 0) String.format(java.util.Locale.US, "%.3f", s.hits.toDouble() / s.ab).removePrefix("0") else ".000"
        val era = if (s.ipOuts > 0) String.format(java.util.Locale.US, "%.2f", (s.er * 27.0) / s.ipOuts) else "0.00"
        val ovr = calculateOVR(state)
        return "[THE ROOKIE v30 하이라이트] #${state.player.jerseyNumber} ${state.player.name} (${state.player.team} · OVR $ovr) | " +
            "타격 ${avg} ${s.hr}HR ${s.rbi}RBI | 투구 ${s.wins}승 ${s.losses}패 ERA ${era} ${s.soPit}K | 팬 ${GameCatalog.formatNumber(state.fans)}명"
    }

    fun getSortedWorldRankings(state: GameState): List<Pair<String, Int>> {
        val base = if (state.worldRankings.isEmpty()) {
            mapOf("일본" to 5420, "미국" to 5180, "한국" to 4890, "대만" to 4610)
        } else {
            state.worldRankings
        }
        return base.entries.sortedByDescending { it.value }.map { it.key to it.value }
    }

    // --- v28 시스템: 언론 미디어 인터뷰 · 라이벌 더비 · 부상 재활 프로그램 ---

    fun conductMediaInterview(state: GameState, stance: String): Pair<GameState, String> {
        val nextCount = state.mediaInterviewCount + 1
        val (opinionDelta, trustDelta, fanDelta, headline) = if (stance == "HUMBLE") {
            listOf(4, 3, 180, "겸손한 팀 퍼스트 인터뷰 (여론 +4 · 신뢰 +3)")
        } else {
            listOf(6, -1, 320, "우승 공약 · 라이벌 도발 인터뷰 (여론 +6 · 팬 +320)")
        }
        val nextOpinion = (state.publicOpinion + (opinionDelta as Int)).coerceIn(0, 100)
        val nextTrust = (state.clubTrust + (trustDelta as Int)).coerceIn(20, 100)
        val addedFans = fanDelta as Int
        val summary = headline as String

        val (withHardExp, gained) = gainHardcoreExp(state, 20)
        val newsTitle = "🎙️ [기자단 인터뷰 ${nextCount}회] $summary"
        val article = NewsArticle(
            category = "미디어",
            title = newsTitle,
            body = "${state.player.name} 선수가 공식 기자단 인터뷰에 응해 [$summary] 발언으로 팬 +${addedFans}명 및 커리어 EXP +$gained 를 기록했습니다.",
            dateStr = "${state.date.month}/${state.date.day}"
        )
        val updated = withHardExp.copy(
            publicOpinion = nextOpinion,
            clubTrust = nextTrust,
            lastMediaHeadline = summary,
            mediaInterviewCount = nextCount,
            fans = withHardExp.fans + addedFans,
            newsHeadline = newsTitle,
            newsArchive = (listOf(article) + withHardExp.newsArchive).take(25)
        )
        val (synced, _) = syncAutoInvestments(updated)
        return synced to "$newsTitle (여론 $nextOpinion · 신뢰 $nextTrust)"
    }

    fun playRivalryDerby(state: GameState, random: Random = Random.Default): Pair<GameState, String> {
        val track = GameCatalog.resolveWorldLeagueTrack(state)
        val rival = track.teams.firstOrNull { it != state.player.team } ?: state.rivalTeam
        val ovr = calculateOVR(state)
        val winProb = (0.58 + (ovr - 55) * 0.005).coerceIn(0.45, 0.85)
        val won = random.nextDouble() < winProb
        val bonusFans = if (won) 320 else 110
        val nextWins = state.derbyWins + if (won) 1 else 0
        val nextStreak = if (won) state.derbyStreak + 1 else 0
        val bonusText = if (won) "더비 승리! 팬 +${bonusFans} · 팀 사기 상승" else "더비 접전 패배 · 팬 +${bonusFans}"
        val (withHardExp, gained) = gainHardcoreExp(state, if (won) 45 else 20)
        val title = "⚔️ [라이벌 더비] ${state.player.team} vs $rival ${if (won) "승리!" else "석패"}"
        val article = NewsArticle(
            category = "라이벌전",
            title = title,
            body = "${state.player.name} 선수가 ${rival}과의 라이벌 매치에 출전했습니다. ($bonusText · 커리어 EXP +$gained)",
            dateStr = "${state.date.month}/${state.date.day}"
        )
        val updated = withHardExp.copy(
            rivalTeam = rival,
            derbyWins = nextWins,
            derbyStreak = nextStreak,
            lastDerbyBonus = bonusText,
            fans = withHardExp.fans + bonusFans,
            resources = withHardExp.resources.copy(
                motivation = min(100, withHardExp.resources.motivation + if (won) 6 else 2)
            ),
            newsHeadline = title,
            newsArchive = (listOf(article) + withHardExp.newsArchive).take(25)
        )
        val (synced, _) = syncAutoInvestments(updated)
        return synced to "$title ($bonusText)"
    }

    fun rehabInjurySession(state: GameState): Pair<GameState, String> {
        return if (state.injuryWeeks > 0) {
            val left = max(0, state.injuryWeeks - 1)
            val recovered = left == 0
            val addFans = if (recovered) 150 else 0
            val title = if (recovered) "🩺 [재활 완료] ${state.player.name}, 부상 완쾌 및 1군 복귀!" else "🩺 [재활 진행] 부상 재활 세션 완료 (복귀 D-${left}주)"
            val article = NewsArticle(
                category = "재활 케어",
                title = title,
                body = if (recovered) "성공적인 재활 훈련을 마치고 건강한 몸 상태로 복귀했습니다. (팬 +150)" else "전담 재활 프로그램으로 회복 속도를 앞당겼습니다.",
                dateStr = "${state.date.month}/${state.date.day}"
            )
            val updated = state.copy(
                injuryWeeks = left,
                fans = state.fans + addFans,
                resources = state.resources.copy(
                    hp = min(state.resources.maxHp, state.resources.hp + 15),
                    condition = min(100, state.resources.condition + 10)
                ),
                newsHeadline = title,
                newsArchive = (listOf(article) + state.newsArchive).take(25)
            )
            val (synced, _) = syncAutoInvestments(updated)
            synced to title
        } else {
            val title = "🩺 [예방 리커버리] 부상 없음 · 컨디션 관리 완료 (HP +12 · 컨디션 +8)"
            state.copy(
                resources = state.resources.copy(
                    hp = min(state.resources.maxHp, state.resources.hp + 12),
                    condition = min(100, state.resources.condition + 8)
                ),
                newsHeadline = title
            ) to title
        }
    }

    fun skipInjuryRehabPeriod(state: GameState, random: Random = Random.Default): TrainingOutcome {
        if (state.injuryWeeks <= 0) {
            return TrainingOutcome(state, "현재 부상 재활 중이 아닙니다.")
        }
        val initialWeeks = state.injuryWeeks
        var working = state
        var draftTriggered = false
        var faTriggered = false
        var lastNotice: String? = null
        var skippedDays = 0
        var guard = 0
        while (working.injuryWeeks > 0 && guard < 240) {
            val prevDay = working.date.day
            val healedRes = working.resources.copy(
                hp = min(working.resources.maxHp, working.resources.hp + 7),
                condition = min(100, working.resources.condition + 2)
            )
            val adv = advanceTimeSlot(working.copy(resources = healedRes), random)
            working = adv.state
            if (working.date.day != prevDay) skippedDays++
            if (adv.triggerDraft) draftTriggered = true
            if (adv.triggerFA) faTriggered = true
            if (adv.notice != null) lastNotice = adv.notice
            guard++
        }
        // 재활 종료 후 야간이면 다음날 주간으로 넘겨 깨끗한 다음 일정 시작
        if (working.date.timeSlot == "야간") {
            val adv = advanceTimeSlot(working, random)
            working = adv.state
            if (adv.triggerDraft) draftTriggered = true
            if (adv.triggerFA) faTriggered = true
            if (adv.notice != null) lastNotice = adv.notice
        }
        // 재활 기간 중 지나간 경기일은 건너뛰고 다음 일정(D-5)부터 재개
        val nextDaysToMatch = if (working.date.daysToNextMatch <= 0) 5 else working.date.daysToNextMatch
        val nextDateDay = (working.date.day + nextDaysToMatch).coerceAtMost(30)
        val stageLabel = when {
            working.activeIntlEvent != null -> "🇰🇷 ${working.activeIntlEvent}"
            working.activePostseasonStage != null -> "🏆 ${working.activePostseasonStage}"
            else -> "복귀 정규전"
        }
        val nextMatchStr = "${working.date.month}/$nextDateDay · $stageLabel"
        val recoveryMsg = "🏥 ${initialWeeks}주 부상 재활 기간(${skippedDays}일)을 자동 건너뛰어 완쾌 복귀했습니다! 다음 일정(D-$nextDaysToMatch)부터 재개됩니다."
        val article = NewsArticle(
            category = "부상 복귀",
            title = "💪 [재활 완쾌 복귀] ${working.player.name}, 부상 회복 후 다음 일정 합류!",
            body = recoveryMsg,
            dateStr = "${working.date.month}/${working.date.day}"
        )
        val recoveredState = working.copy(
            injuryWeeks = 0,
            date = working.date.copy(
                daysToNextMatch = nextDaysToMatch,
                nextMatchDateStr = nextMatchStr
            ),
            resources = working.resources.copy(
                hp = working.resources.maxHp,
                condition = max(75, working.resources.condition),
                motivation = max(65, working.resources.motivation)
            ),
            currentTrainings = generate4Trainings(working, random),
            newsHeadline = article.title,
            newsArchive = (listOf(article) + working.newsArchive.filterNot { it.title == article.title }).take(25)
        )
        val (autoSynced, _) = syncAutoInvestments(recoveredState)
        return TrainingOutcome(
            newState = autoSynced,
            toast = lastNotice?.takeIf { draftTriggered || faTriggered } ?: recoveryMsg,
            triggerDraft = draftTriggered,
            triggerFA = faTriggered,
            soundHint = TrainingSoundHint.LEVEL_UP
        )
    }

    fun getUpcomingLeagueSchedule(state: GameState, count: Int = 6): List<LeagueScheduleEntry> {
        val track = GameCatalog.resolveWorldLeagueTrack(state)
        val config = GameCatalog.getLeagueTournamentConfig(track.id)
        val pool = track.teams.filter { it != state.player.team }.ifEmpty {
            GameCatalog.LEAGUES.getOrElse(state.player.leagueIdx) { GameCatalog.LEAGUES[0] }
                .teams.filter { it != state.player.team }
        }.ifEmpty { listOf("상대팀") }
        val firstOpp = state.date.nextOpponent.ifBlank { pool.first() }
        val firstOppIdx = pool.indexOf(firstOpp).let { if (it >= 0) it else 0 }
        val pending = state.pendingContract
        val isOffseasonWait = state.seasonCompletedYear == state.date.year &&
            state.activePostseasonStage == null &&
            state.activeIntlEvent == null

        if (isOffseasonWait) {
            val waitOpp = pending?.team ?: "${track.shortName} 스토브리그"
            val waitTag = if (pending != null) {
                "✍️ ${pending.effectiveYear}년 ${pending.team} 합류 대기 (${config.seasonStartMonth}월 개막)"
            } else {
                "📣 시즌 종료 · ${config.offseasonStartMonth}월 드래프트/FA 협상 가능"
            }
            return listOf(
                LeagueScheduleEntry(
                    round = state.seasonStats.games,
                    dateStr = "${state.date.month}/${state.date.day}",
                    opponent = waitOpp,
                    venue = state.venue.ifBlank { "${state.player.team} 홈구장" },
                    isNextMatch = true,
                    stageTag = waitTag
                )
            )
        }

        var curMonth = state.date.month
        var curDay = state.date.day + max(0, state.date.daysToNextMatch)
        while (curDay > 30) {
            curDay -= 30
            curMonth++
            if (curMonth > 12) curMonth = 1
        }
        val entries = mutableListOf<LeagueScheduleEntry>()
        val activeStage = state.activePostseasonStage
        var projectedStage = activeStage
        for (i in 0 until count) {
            val opp = if (i == 0) firstOpp else pool[(firstOppIdx + i) % pool.size]
            val roundNum = state.seasonStats.games + 1 + i
            val stageTag = when {
                i == 0 && state.activeIntlEvent != null -> "🇰🇷 ${state.activeIntlEvent}"
                activeStage != null -> {
                    val label = projectedStage ?: "${config.championshipStage} 종료 (${config.offseasonStartMonth}월 FA)"
                    projectedStage = projectedStage?.let { config.nextStageAfter(it) }
                    "🏆 $label"
                }
                roundNum <= config.regularGames -> "${track.shortName} ${roundNum}차전 (${config.seasonStartMonth}~${config.postseasonMonth}월)"
                roundNum == config.regularGames + 1 -> "🏆 ${config.championshipStage} 포스트시즌 (${config.postseasonMonth}월)"
                else -> "📣 ${config.offseasonStartMonth}월 드래프트·FA 시장 개방"
            }
            val displayDateStr = if (activeStage != null) {
                "${max(curMonth, config.postseasonMonth)}/$curDay"
            } else {
                "$curMonth/$curDay"
            }
            val venueName = if (i % 2 == 0) state.venue.ifBlank { "${state.player.team} 홈구장" } else "$opp 원정구장"
            entries.add(
                LeagueScheduleEntry(
                    round = roundNum,
                    dateStr = displayDateStr,
                    opponent = opp,
                    venue = venueName,
                    isNextMatch = i == 0,
                    stageTag = stageTag
                )
            )
            curDay += 6
            while (curDay > 30) {
                curDay -= 30
                curMonth++
                if (curMonth > 12) curMonth = 1
            }
        }
        return entries
    }

    // --- v28~v30 통합 기능: 1회성 미션 · 하드코어 업적 · 프런트/구단주 · 단기전 · 아카데미 · 샐러리캡 · 20레전드 · 멀티유니버스 ---

    fun getOneTimeMissionProgress(state: GameState, def: OneTimeMissionDef): Int {
        val c = state.careerStats
        return when (def.reqType) {
            "h" -> c.hits
            "hr" -> c.hr
            "fans" -> state.fans
            "so" -> c.soPit
            else -> 0
        }
    }

    fun claimOneTimeMission(state: GameState, missionId: String): Pair<GameState, String> {
        val def = GameCatalog.ONE_TIME_MISSIONS_DB.find { it.id == missionId }
            ?: return state to "존재하지 않는 1회성 미션입니다."
        if (missionId in state.oneTimeMissionsClaimed) {
            return state to "이미 영구 완료된 미션입니다. (재수령 불가)"
        }
        val curVal = getOneTimeMissionProgress(state, def)
        if (curVal < def.reqVal) {
            return state to "달성 조건 미충족 ($curVal / ${def.reqVal})"
        }
        val (withHardExp, gained) = gainHardcoreExp(distributeGlobalExp(state, def.rewardExp), def.rewardExp)
        val msg = "🏅 [1회 한정 미션 완료] ${def.title} · 극악 EXP +$gained"
        val article = NewsArticle("1회 미션", msg, "${def.title} 달성으로 경험치 보상이 지급되었습니다.", "${state.date.month}/${state.date.day}")
        return withHardExp.copy(
            oneTimeMissionsClaimed = (withHardExp.oneTimeMissionsClaimed + missionId).distinct(),
            newsHeadline = msg,
            newsArchive = (listOf(article) + withHardExp.newsArchive).take(25)
        ) to msg
    }

    fun isHardcoreAchievementReady(state: GameState, def: HardcoreAchievementDef): Boolean {
        val c = state.careerStats
        val s = state.seasonStats
        return when (def.reqType) {
            "hr_sb" -> (c.hr >= def.reqVal && c.sb >= def.reqVal) || (s.hr >= def.reqVal && s.sb >= def.reqVal)
            "cycle" -> (c.hits >= 4 && c.hr >= 1 && c.doubles >= 1) || (s.hits >= 4 && s.hr >= 1 && s.doubles >= 1)
            "season_hits" -> s.hits >= def.reqVal || c.hits >= def.reqVal
            "season_hr" -> s.hr >= def.reqVal || c.hr >= def.reqVal
            "career_hits" -> c.hits >= def.reqVal
            "career_wins" -> c.wins >= def.reqVal
            "nohit" -> c.ipOuts >= 27 && c.er == 0
            "perfect" -> c.ipOuts >= 27 && c.ha == 0 && c.bbPit == 0 && c.er == 0
            "season_k" -> s.soPit >= def.reqVal || c.soPit >= def.reqVal
            "season_wins" -> s.wins >= def.reqVal || c.wins >= def.reqVal
            "season_sv_hld" -> (s.saves + s.holds) >= def.reqVal || (c.saves + c.holds) >= def.reqVal
            "era_sub1" -> (s.ipOuts >= def.reqVal * 3 && ((s.er * 27.0) / s.ipOuts) < 1.0) ||
                (c.ipOuts >= def.reqVal * 3 && ((c.er * 27.0) / c.ipOuts) < 1.0)
            else -> false
        }
    }

    fun unlockHardcoreAchievement(state: GameState, achId: String): Pair<GameState, String> {
        val def = GameCatalog.HARDCORE_ACHIEVEMENTS_DB.find { it.id == achId }
            ?: return state to "존재하지 않는 업적입니다."
        if (achId in state.unlockedAchievementIds) {
            return state to "이미 획득한 칭호 [${def.titleBadge}] 입니다."
        }
        if (!isHardcoreAchievementReady(state, def)) {
            return state to "하드코어 업적 달성 조건을 아직 충족하지 못했습니다."
        }
        val (withHardExp, gained) = gainHardcoreExp(distributeGlobalExp(state, def.rewardExp), def.rewardExp)
        val msg = "👑 [하드코어 업적] ${def.title} · 칭호 [${def.titleBadge}] · 극악 EXP +$gained"
        val article = NewsArticle("하드코어 훈장", msg, "${def.desc} 달성 (극악 EXP +$gained)", "${state.date.month}/${state.date.day}")
        return withHardExp.copy(
            unlockedAchievementIds = (withHardExp.unlockedAchievementIds + achId).distinct(),
            hofScore = withHardExp.hofScore + 1,
            careerMoments = (listOf("하드코어 업적 [${def.titleBadge}] 달성") + withHardExp.careerMoments).take(20),
            newsHeadline = msg,
            newsArchive = (listOf(article) + withHardExp.newsArchive).take(25)
        ) to msg
    }

    fun activateFrontOfficeCareer(state: GameState, roleChoice: String): Pair<GameState, String> {
        val club = if (state.frontOfficeActive && state.ownedClubName.isNotBlank()) {
            state.ownedClubName
        } else {
            state.player.team
        }
        val (title, budgetAdd) = when (roleChoice) {
            "OWNER" -> "구단주 ($club 인수 완료)" to 50_000L
            "GM" -> "단장 (프런트 총괄)" to 20_000L
            else -> "1군 감독 (필드 사령관)" to 0L
        }
        val nextBudget = state.clubBudgetMan + budgetAdd
        val msg = "🏛️ [프런트 전환] $title · 구단 예산 ${GameCatalog.formatNumber(nextBudget)}만 원"
        val article = NewsArticle("프런트 전환", msg, "$club 프런트 운영 모드가 활성화되었습니다.", "${state.date.month}/${state.date.day}")
        return state.copy(
            frontOfficeActive = true,
            frontOfficeRoleTitle = title,
            ownedClubName = club,
            clubBudgetMan = nextBudget,
            newsHeadline = msg,
            newsArchive = (listOf(article) + state.newsArchive).take(25)
        ) to msg
    }

    fun runFrontOfficeAction(state: GameState, actionType: String): Pair<GameState, String> {
        val base = if (!state.frontOfficeActive) activateFrontOfficeCareer(state, "OWNER").first else state
        val club = base.ownedClubName.ifBlank { base.player.team }
        val track = GameCatalog.resolveWorldLeagueTrack(base)
        val clubCountry = GameCatalog.resolveTeamCountry(club, track.country)
        return when (actionType) {
            "DRAFT" -> {
                if (base.clubBudgetMan < 8_000L) return base to "구단 운영 예산이 부족합니다! (필요: 8,000만)"
                val roles = listOf("좌완 파이어볼러", "특급 마무리", "156km 우완", "5툴 유격수")
                val idx = base.foRookiePicks.size
                val playerName = GameCatalog.generateLocalizedPlayerName(clubCountry, club.hashCode() + idx * 37 + 101)
                val pick = "$playerName (${roles[idx % roles.size]})"
                val msg = "🎯 [프런트 신인 지명] $pick (-8,000만 · 팬 +450)"
                base.copy(
                    clubBudgetMan = base.clubBudgetMan - 8_000L,
                    foRookiePicks = base.foRookiePicks + pick,
                    fans = base.fans + 450,
                    newsHeadline = msg
                ) to msg
            }
            "FOREIGN" -> {
                if (base.clubBudgetMan < 15_000L) return base to "구단 운영 예산이 부족합니다! (필요: 15,000만)"
                val foreignCountry = when (clubCountry) {
                    "US" -> if (base.foForeignSignings.size % 2 == 0) "JP" else "KR"
                    "JP" -> if (base.foForeignSignings.size % 2 == 0) "US" else "TW"
                    else -> if (base.foForeignSignings.size % 2 == 0) "US" else "TW"
                }
                val roles = listOf("특급 에이스 (SP)", "거포 외야수 (RF)", "탈삼진 머신 (SP)")
                val idx = base.foForeignSignings.size
                val mercName = GameCatalog.generateLocalizedPlayerName(foreignCountry, club.hashCode() + idx * 53 + 202)
                val signed = "$mercName (${roles[idx % roles.size]})"
                val msg = "✈️ [특급 외국인 영입] $signed (-15,000만 · 팬 +700)"
                base.copy(
                    clubBudgetMan = base.clubBudgetMan - 15_000L,
                    foForeignSignings = base.foForeignSignings + signed,
                    fans = base.fans + 700,
                    newsHeadline = msg
                ) to msg
            }
            else -> {
                val powerScore = 72 + base.foRookiePicks.size * 4 + base.foForeignSignings.size * 6
                val wonTitle = powerScore >= 82
                val budgetGain = if (wonTitle) 25_000L else 6_000L
                val fanGain = if (wonTitle) 1_500 else 300
                val nextChamps = base.championshipsAsOwner + if (wonTitle) 1 else 0
                val msg = if (wonTitle) {
                    "🏆 [프런트 우승] $club 정상 등극! (통산 ${nextChamps}회 · +25,000만)"
                } else {
                    "📊 [프런트 결산] $club 포스트시즌 진출 (+6,000만)"
                }
                base.copy(
                    championshipsAsOwner = nextChamps,
                    clubBudgetMan = base.clubBudgetMan + budgetGain,
                    fans = base.fans + fanGain,
                    hofScore = base.hofScore + if (wonTitle) 1 else 0,
                    newsHeadline = msg
                ) to msg
            }
        }
    }

    fun runStadiumBusinessAction(state: GameState, bizType: String): Pair<GameState, String> {
        val base = if (!state.frontOfficeActive) activateFrontOfficeCareer(state, "OWNER").first else state
        return if (bizType == "STADIUM") {
            if (base.clubBudgetMan < 20_000L) return base to "구장 증축 예산이 부족합니다! (필요: 20,000만)"
            if (base.stadiumLevel >= 5) return base to "이미 최고 Lv.5 돔구장입니다!"
            val nextLv = base.stadiumLevel + 1
            val nextMerch = base.merchRevenueMan + 3_500L
            val msg = "🏟️ [구장 증축 완료] 홈 구장 Lv.$nextLv! (굿즈·티켓 +3,500만/회)"
            base.copy(
                clubBudgetMan = base.clubBudgetMan - 20_000L,
                stadiumLevel = nextLv,
                merchRevenueMan = nextMerch,
                fans = base.fans + 1_200,
                newsHeadline = msg
            ) to msg
        } else {
            val income = base.stadiumLevel * 4_500L + base.merchRevenueMan
            val msg = "🎟️ [티켓·굿즈 정산] +${GameCatalog.formatNumber(income)}만 원 (팬 +400)"
            base.copy(
                clubBudgetMan = base.clubBudgetMan + income,
                fans = base.fans + 400,
                newsHeadline = msg
            ) to msg
        }
    }

    fun runFarmAndPickAction(state: GameState, action: String): Pair<GameState, String> {
        val base = if (!state.frontOfficeActive) activateFrontOfficeCareer(state, "OWNER").first else state
        return if (action == "TRADE_PICK") {
            if (base.clubBudgetMan < 5_000L) return base to "트레이드 예산이 부족합니다! (필요: 5,000만)"
            val nextTokens = base.draftPickTokens + 1
            val msg = "📜 [1R 지명권 확보] 지명권 +1장 (보유 ${nextTokens}장)"
            base.copy(
                draftPickTokens = nextTokens,
                clubBudgetMan = base.clubBudgetMan - 5_000L,
                newsHeadline = msg
            ) to msg
        } else {
            val track = GameCatalog.resolveWorldLeagueTrack(base)
            val clubCountry = GameCatalog.resolveTeamCountry(base.player.team, track.country)
            val roles = listOf("S급 유격수", "S급 우완", "S급 중견수", "S급 에이스")
            val idx = base.farmProspects.size
            val prospectName = GameCatalog.generateLocalizedPlayerName(clubCountry, base.player.team.hashCode() + idx * 41 + 303)
            val nextP = "$prospectName (${roles[idx % roles.size]})"
            val nextChem = min(100, base.teamChemistry + 4)
            val msg = "🌱 [팜 유망주 콜업] $nextP 1군 합류! (케미스트리 ${nextChem}점)"
            base.copy(
                farmProspects = base.farmProspects + nextP,
                teamChemistry = nextChem,
                fans = base.fans + 350,
                newsHeadline = msg
            ) to msg
        }
    }

    fun playPostseasonSeriesGame(state: GameState, random: Random = Random.Default): Pair<GameState, String> {
        val track = GameCatalog.resolveWorldLeagueTrack(state)
        val config = GameCatalog.getLeagueTournamentConfig(track.id)
        val stages = config.stages
        val finalName = config.championshipStage
        var stage = if (state.postseasonStage in stages) state.postseasonStage else stages.first()
        var wins = state.postseasonWins
        var losses = state.postseasonLosses
        var champs = state.postseasonChampionships
        var mvp = state.postseasonMvp
        var hofAdd = 0
        var moments = state.careerMoments

        val ovr = calculateOVR(state)
        val winProb = (0.48 + (ovr - 65) * 0.012).coerceIn(0.35, 0.84)
        val won = random.nextDouble() < winProb
        if (won) wins++ else losses++
        val fanAdd = if (won) 350 else 120

        val msg: String
        if (wins >= 3) {
            val curIdx = stages.indexOf(stage)
            if (curIdx < stages.lastIndex) {
                val prevStage = stage
                stage = stages[curIdx + 1]
                wins = 0
                losses = 0
                msg = "🔥 [$prevStage 돌파!] 3승 달성 → $stage 진출!"
            } else {
                champs += 1
                mvp = "${state.player.name} ($finalName MVP)"
                hofAdd = 1 // 극악 HOF +1
                moments = (listOf("$finalName 제패 및 시리즈 MVP (통산 ${champs}회)") + moments).take(20)
                msg = "🏆 [$finalName 우승!] 시리즈 MVP ($mvp) · HOF +1"
                stage = stages.first()
                wins = 0
                losses = 0
            }
        } else if (losses >= 3) {
            msg = "💔 [$stage 탈락] 시리즈 3패로 아쉽게 마무리했습니다."
            stage = stages.first()
            wins = 0
            losses = 0
        } else {
            msg = "⚾ [$stage 단기전] ${if (won) "승리" else "석패"} (시리즈 ${wins}승 ${losses}패)"
        }

        val (withHardExp, _) = if (hofAdd > 0) gainHardcoreExp(state, 25) else state to 0
        val next = withHardExp.copy(
            postseasonStage = stage,
            postseasonWins = wins,
            postseasonLosses = losses,
            postseasonChampionships = champs,
            postseasonMvp = mvp,
            fans = withHardExp.fans + fanAdd + (if (hofAdd > 0) 2_500 else 0),
            hofScore = withHardExp.hofScore + hofAdd,
            careerMoments = moments,
            newsHeadline = msg
        )
        return syncAutoInvestments(next).first to msg
    }

    fun generateHofInductionSpeech(state: GameState): Pair<GameState, String> {
        val p = state.player
        val c = state.careerStats
        val speech = "\"존경하는 야구 팬 여러분과 ${p.team} 동료들께 이 영광을 바칩니다. 통산 ${c.hits}안타, ${c.hr}홈런, ${c.sb}도루, 투수 ${c.wins}승 ${c.soPit}탈삼진의 여정은 모두 팬 여러분(${GameCatalog.formatNumber(state.fans)}명)의 함성 덕분이었습니다.\""
        val moment = "명예의전당 헌액 공식 연설문 생성 (HOF ${state.hofScore}점)"
        return state.copy(
            hofSpeechText = speech,
            careerMoments = (listOf(moment) + state.careerMoments).take(20),
            newsHeadline = "🎤 명예의전당 헌액 연설문 생성 완료!"
        ) to "🎤 명예의전당 헌액 연설문이 생성되었습니다!"
    }

    fun executeFaCompAndSalaryCap(state: GameState, action: String): Pair<GameState, String> {
        return if (action == "SIGN_BIG_FA") {
            val nextPayroll = state.currentPayrollMan + 22_000L
            val track = GameCatalog.resolveWorldLeagueTrack(state)
            val clubCountry = GameCatalog.resolveTeamCountry(state.player.team, track.country)
            val roles = listOf("주전급 외야 백업", "4선발 투수", "필승 불펜", "코너 내야수")
            val idx = state.compPlayersReleased.size
            val compName = GameCatalog.generateLocalizedPlayerName(clubCountry, state.player.team.hashCode() + idx * 47 + 404)
            val lostPlayer = "$compName (${roles[idx % roles.size]})"
            val overCap = nextPayroll > state.salaryCapLimitMan
            val log = if (overCap) {
                "샐러리캡 초과! 경쟁균형세 부과 · 보상선수 [$lostPlayer] 이적"
            } else {
                "보호선수 ${state.protectedCount}인 외 보상선수 [$lostPlayer] 지명 완료"
            }
            val msg = "💼 [FA 보상 & 샐러리캡] $log"
            state.copy(
                currentPayrollMan = nextPayroll,
                compPlayersReleased = state.compPlayersReleased + lostPlayer,
                lastFaCompLog = log,
                fans = state.fans + 650,
                newsHeadline = msg
            ) to msg
        } else {
            val nextPayroll = max(65_000L, state.currentPayrollMan - 18_000L)
            val log = "연봉 구조조정 완료 · 현재 페이롤 ${GameCatalog.formatNumber(nextPayroll)}만 원"
            val msg = "📉 [샐러리캡 조정] $log"
            state.copy(
                currentPayrollMan = nextPayroll,
                lastFaCompLog = log,
                newsHeadline = msg
            ) to msg
        }
    }

    fun runYouthAcademyAction(state: GameState, action: String): Pair<GameState, String> {
        return if (action == "FOUND") {
            val aName = "${state.player.name} 베이스볼 아카데미"
            val msg = "🏫 [아카데미 설립] $aName 공식 개원! (팬 +800)"
            state.copy(
                academyFounded = true,
                academyName = aName,
                fans = state.fans + 800,
                newsHeadline = msg
            ) to msg
        } else {
            val nextLv = min(5, state.academyLevel + 1)
            val track = GameCatalog.resolveWorldLeagueTrack(state)
            val clubCountry = GameCatalog.resolveTeamCountry(state.player.team, track.country)
            val roles = listOf("18세 · 157km 우완", "18세 · 거포 3루수", "18세 · 5툴 중견수", "18세 · 좌완 에이스")
            val idx = state.academyDisciples.size
            val discipleName = GameCatalog.generateLocalizedPlayerName(clubCountry, state.player.team.hashCode() + idx * 59 + 505)
            val disciple = AcademyDisciple(
                name = "$discipleName (${roles[idx % roles.size]})",
                grade = "S+급 수석 제자",
                status = "1라운드 지명 확정"
            )
            val (withHardExp, _) = gainHardcoreExp(state, 8)
            val msg = "🌟 [제자 육성] ${disciple.name} 1라운드 배출! (아카데미 Lv.$nextLv)"
            withHardExp.copy(
                academyFounded = true,
                academyName = withHardExp.academyName.ifBlank { "${withHardExp.player.name} 베이스볼 아카데미" },
                academyLevel = nextLv,
                academyDisciples = withHardExp.academyDisciples + disciple,
                fans = withHardExp.fans + 500,
                newsHeadline = msg
            ) to msg
        }
    }

    fun cycleLegend20Compare(state: GameState, step: Int): GameState {
        val total = GameCatalog.LEGENDS_20_DB.size.coerceAtLeast(1)
        val nextIdx = ((state.legends20Index + step) % total + total) % total
        return state.copy(legends20Index = nextIdx)
    }

    fun startMultiUniverseCareer(state: GameState, originId: String, random: Random = Random.Default): Pair<GameState, String> {
        val track = GameCatalog.WORLD_LEAGUE_ROADMAP.find { it.id == originId }
            ?: GameCatalog.WORLD_LEAGUE_ROADMAP.first()
        val config = GameCatalog.getLeagueTournamentConfig(track.id)
        val chosenTeam = track.teams.firstOrNull() ?: state.player.team
        val nextOpp = track.teams.firstOrNull { it != chosenTeam } ?: chosenTeam
        val localizedRival = if (track.country == "KR") {
            GameCatalog.RIVAL_NAMES[random.nextInt(GameCatalog.RIVAL_NAMES.size)]
        } else {
            GameCatalog.generateLocalizedPlayerName(track.country, track.id.hashCode() + 909)
        }
        val msg = "🌐 [멀티 유니버스] ${track.countryFlag} ${track.fullName} ($chosenTeam) 출발점 전환!"
        val article = NewsArticle("멀티 유니버스", msg, "${track.gamesPerSeason}경기제 ${track.fullName}(${config.scheduleSummary})에서 새 도전을 시작합니다.", "${config.seasonStartMonth}/1")
        val updated = state.copy(
            selectedUniverseOrigin = track.id,
            player = state.player.copy(
                leagueIdx = track.targetLeagueIdx,
                team = chosenTeam,
                worldLeagueId = track.id,
                gradeYear = if (track.id == "kr_hs") 1 else 0
            ),
            date = state.date.copy(
                month = config.seasonStartMonth,
                nextOpponent = nextOpp,
                nextMatchDateStr = "${config.seasonStartMonth}/7 · 정규 개막"
            ),
            teamStandings = buildInitialStandingsForTeams(track.teams, chosenTeam),
            rivalName = localizedRival,
            activePostseasonStage = null,
            seasonCompletedYear = null,
            pendingContract = null,
            seasonStats = PlayerSeasonStats(),
            newsHeadline = msg,
            newsArchive = (listOf(article) + state.newsArchive).take(25),
            yearStartStats = state.stats.toMap(),
            yearlyStatHistory = emptyList()
        )
        return updated.copy(currentTrainings = generate4Trainings(updated, random)) to msg
    }
}
