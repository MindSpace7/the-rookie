package com.example.engine

import com.example.data.*
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.random.Random

object BaseballEngine {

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

    fun createDefaultState(
        name: String = "이제한",
        role: String = "batter",
        pos: String = if (role == "batter") "1B" else "우완 오버",
        school: String = "덕상고",
        trait: String = "balanced",
        slotId: String = "slot_default",
        random: Random = Random.Default
    ): GameState {
        val stats = mutableMapOf<String, Int>()
        val statExp = mutableMapOf<String, Int>()
        GameCatalog.ALL_STAT_DEFINITIONS.forEach { def ->
            stats[def.key] = 20 + random.nextInt(-2, 4)
            statExp[def.key] = 0
        }

        when (trait) {
            "power" -> {
                stats["power"] = (stats["power"] ?: 20) + 6
                stats["velocity"] = (stats["velocity"] ?: 20) + 6
                stats["launchAngle"] = (stats["launchAngle"] ?: 20) + 4
            }
            "tech" -> {
                stats["contact"] = (stats["contact"] ?: 20) + 6
                stats["control"] = (stats["control"] ?: 20) + 6
                stats["eye"] = (stats["eye"] ?: 20) + 5
            }
            "workhorse" -> {
                stats["stamina"] = (stats["stamina"] ?: 20) + 7
                stats["pitchStamina"] = (stats["pitchStamina"] ?: 20) + 7
                stats["mental"] = (stats["mental"] ?: 20) + 6
            }
        }

        val starterSkills = listOf(
            toOwnedSkill(GameCatalog.SKILL_CARDS_DB[0], "u_1", equipped = true),
            toOwnedSkill(GameCatalog.SKILL_CARDS_DB[10], "u_2", equipped = true),
            toOwnedSkill(GameCatalog.SKILL_CARDS_DB[25], "u_3", equipped = false)
        )

        val equippedSlots = GameCatalog.EQUIPMENT_SLOTS.associateWith { null }
        val baseLeague = GameCatalog.LEAGUES[0]
        val opponents = baseLeague.teams.filter { it != school }
        val nextOpp = opponents.firstOrNull() ?: "휘문고"

        val baseState = GameState(
            version = "2.0",
            soundEnabled = true,
            player = PlayerProfile(
                name = name.trim().ifEmpty { "이제한" },
                role = role,
                pos = pos,
                school = school,
                team = school,
                gradeYear = 1,
                age = 17,
                height = if (role == "pitcher") 182 else 178,
                weight = if (role == "pitcher") 78 else 73,
                fameRank = "야구부 막내",
                famePoints = 10,
                academic = "F",
                injuryRisk = "정상",
                outlook = "기회가 오는 날에 나간다",
                leagueIdx = 0,
                contractYears = 3,
                salary = 0L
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
            teamStandings = buildInitialStandings(0, school),
            activeSlotId = slotId
        )
        return baseState.copy(currentTrainings = generate4Trainings(baseState, random))
    }

    fun buildInitialStandings(leagueIdx: Int, myTeam: String): List<TeamStanding> {
        val teams = GameCatalog.LEAGUES.getOrElse(leagueIdx) { GameCatalog.LEAGUES[0] }.teams
        val list = if (myTeam in teams) teams else listOf(myTeam) + teams.drop(1)
        return list.map { TeamStanding(it, 0, 0) }
    }

    fun generateMonthlyAndSeasonMissions(): List<MissionItem> = listOf(
        MissionItem("m_1", "이달의 미션", "이번 달 안타 5개 이상 기록", "hits", 5, 0, 200, card = false, claimed = false),
        MissionItem("m_2", "이달의 미션", "훈련 6회 성실히 수행하기", "trains", 6, 0, 180, card = false, claimed = false),
        MissionItem("m_3", "시즌 미션", "시즌 15경기 이상 출장", "games", 15, 0, 500, card = true, claimed = false),
        MissionItem("m_4", "시즌 미션", "시즌 홈런 3개 또는 탈삼진 20개 달성", "power_or_k", 3, 0, 650, card = true, claimed = false)
    )

    fun getEffectiveStat(state: GameState, key: String): Int {
        var value = state.stats[key] ?: 20
        state.equippedItems.values.filterNotNull().forEach { eqId ->
            val item = GameCatalog.EQUIPMENT_DB.find { it.id == eqId }
            value += item?.bonus?.get(key) ?: 0
        }
        state.skills.filter { it.equipped && it.stat == key }.forEach { sk ->
            value += (sk.value * 0.5).roundToInt()
        }
        return value.coerceIn(1, 99)
    }

    fun calculateOVR(state: GameState): Int {
        val keys = if (state.player.role == "batter") {
            listOf("contact", "power", "eye", "speed", "handling", "throwAcc", "clutch")
        } else {
            listOf("velocity", "control", "movement", "breaking", "kRate", "pitchStamina", "mental")
        }
        val avg = keys.map { getEffectiveStat(state, it) }.average()
        return avg.roundToInt().coerceIn(1, 99)
    }

    fun getRadarAxes(state: GameState): List<RadarAxis> {
        return if (state.player.role == "batter") {
            listOf(
                RadarAxis("타격", ((getEffectiveStat(state, "contact") + getEffectiveStat(state, "eye")) / 2.0).roundToInt()),
                RadarAxis("파워", getEffectiveStat(state, "power")),
                RadarAxis("스피드", getEffectiveStat(state, "speed")),
                RadarAxis("수비", ((getEffectiveStat(state, "range") + getEffectiveStat(state, "handling")) / 2.0).roundToInt()),
                RadarAxis("송구", ((getEffectiveStat(state, "throwAcc") + getEffectiveStat(state, "arm")) / 2.0).roundToInt())
            )
        } else {
            listOf(
                RadarAxis("구속", getEffectiveStat(state, "velocity")),
                RadarAxis("제구", getEffectiveStat(state, "control")),
                RadarAxis("구위", ((getEffectiveStat(state, "movement") + getEffectiveStat(state, "breaking")) / 2.0).roundToInt()),
                RadarAxis("체력", getEffectiveStat(state, "pitchStamina")),
                RadarAxis("멘탈", ((getEffectiveStat(state, "mental") + getEffectiveStat(state, "clutch")) / 2.0).roundToInt())
            )
        }
    }

    fun getIncomeMultiplierPct(state: GameState): Int {
        val fameBonus = (state.player.famePoints / 10) * 5
        var cardBonus = 0
        state.skills.filter { it.equipped && it.type == "income" }.forEach { s ->
            cardBonus += s.value
            if (s.stat == "fameIncomePct") cardBonus += fameBonus
        }
        return cardBonus
    }

    fun getTrainingExpMultiplierPct(state: GameState): Int {
        val facBonus = state.ownedFacilities.sumOf { fid ->
            GameCatalog.FACILITIES_DB.find { it.id == fid }?.bonusExp ?: 0
        }
        val bondBonus = state.bonds.sumOf { (it.aff / 25) * 4 }
        val skillExpBonus = state.skills.filter { it.equipped && it.stat == "expPct" }.sumOf { it.value }
        val coachBonus = 10 // 코치 1:1 집중 케어 +10%
        return facBonus + bondBonus + skillExpBonus + coachBonus
    }

    fun generate4Trainings(state: GameState, random: Random = Random.Default): List<TrainingOption> {
        val isBat = state.player.role == "batter"
        val pool = if (isBat) {
            listOf(
                TrainingOption("야구 웹툰 정주행", "동기부여, 컨디션이 증가", emptyList(), hpDelta = -10, mot = 12, cond = 8),
                TrainingOption("타격 영상 분석", "우투대응, 좌투대응, 선구안이 증가", listOf("vsRHP", "vsLHP", "eye"), hpDelta = -15, lv = 1, prog = random.nextInt(3)),
                TrainingOption("타격 이론 공부", "참을성, 타구각도, 선구안이 증가", listOf("patience", "launchAngle", "eye"), hpDelta = -15, lv = 1, prog = random.nextInt(3)),
                TrainingOption("티배팅 & 스윙 궤적 교정", "컨택, 파워, 타구각도가 증가", listOf("contact", "power", "launchAngle"), hpDelta = -22, lv = 2, prog = 1),
                TrainingOption("실전 라이브 배팅 훈련", "클러치, 기세, 파워가 대폭 증가", listOf("clutch", "momentum", "power"), hpDelta = -25, lv = 2, prog = 0),
                TrainingOption("수비 펑고 & 풋워크 훈련", "반응속도, 수비범위, 볼핸들링 증가", listOf("reaction", "range", "handling"), hpDelta = -20, lv = 1, prog = 2),
                TrainingOption("주루 스타트 & 도루 슬라이딩", "주력, 기초체력, 반응속도 증가", listOf("speed", "stamina", "reaction"), hpDelta = -18, lv = 1, prog = 1),
                TrainingOption("야간 편의점·배팅장 아르바이트", "소지금 +12,000원 획득 & 멘탈 증가", listOf("mental"), hpDelta = -18, money = 12_000L),
                TrainingOption("음악 감상", "컨디션, 동기부여, HP 회복", emptyList(), hpDelta = 15, mot = 10, cond = 15)
            )
        } else {
            listOf(
                TrainingOption("메이저리그 투구 영상 분석", "구종제구, 좌타대응, 우타대응 증가", listOf("pitchCtrl", "vsLHB", "vsRHB"), hpDelta = -15, lv = 1, prog = 1),
                TrainingOption("불펜 피칭 60구 투구", "구속, 제구력, 투구체력이 증가", listOf("velocity", "control", "pitchStamina"), hpDelta = -24, lv = 2, prog = 1),
                TrainingOption("변화구 그립 & 회전수 연구", "무브먼트, 브레이킹, 삼진유도 증가", listOf("movement", "breaking", "kRate"), hpDelta = -18, lv = 1, prog = 2),
                TrainingOption("하체 밸런스 & 러닝 트레이닝", "구속, 기초체력, 땅볼유도 증가", listOf("velocity", "stamina", "gbRate"), hpDelta = -20, lv = 1, prog = 0),
                TrainingOption("위기 상황 시뮬레이션 피칭", "클러치, 멘탈, 피홈런억제 증가", listOf("clutch", "mental", "hrSuppress"), hpDelta = -20, lv = 2, prog = 0),
                TrainingOption("야간 스포츠센터 아르바이트", "소지금 +12,000원 획득 & 기초체력 증가", listOf("stamina"), hpDelta = -18, money = 12_000L),
                TrainingOption("음악 감상 & 스트레칭", "컨디션, 동기부여, HP 회복", emptyList(), hpDelta = 16, mot = 10, cond = 15)
            )
        }

        val picked = pool.shuffled(random).take(4).toMutableList()
        if (state.bonds.isNotEmpty() && random.nextDouble() < 0.45) {
            val bond = state.bonds[random.nextInt(state.bonds.size)]
            picked[0] = TrainingOption(
                title = "[인연] ${bond.name}와(과) 특훈",
                desc = "교우도 상승 & 관련 능력치 추가 경험치 대량 획득",
                stats = if (isBat) listOf("contact", "teamwork", "mental") else listOf("control", "mental", "pitchStamina"),
                hpDelta = -18,
                isEvent = true,
                bondId = bond.id
            )
        }
        return picked
    }

    data class TimeAdvanceOutcome(
        val state: GameState,
        val triggerDraft: Boolean = false,
        val triggerFA: Boolean = false,
        val notice: String? = null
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
        if (state.date.daysToNextMatch <= 0) {
            return TrainingOutcome(state, "오늘은 공식 경기일입니다! 경기를 먼저 완료해야 훈련·휴식·교류가 가능합니다.")
        }
        val tr = state.currentTrainings.getOrNull(idx) ?: return TrainingOutcome(state, "유효하지 않은 훈련입니다.")
        val r = state.resources

        var hpCost = tr.hpDelta
        if (hpCost < 0) {
            val baseRandomCost = if (tr.stats.isNotEmpty()) -(18 + random.nextInt(13)) else tr.hpDelta
            val saveSkill = state.skills.filter { it.equipped && it.stat == "hpSave" }.sumOf { it.value }.coerceAtMost(60)
            hpCost = min(-4, (baseRandomCost * (1.0 - saveSkill * 0.01)).roundToInt())
            if (r.hp < -hpCost) {
                return TrainingOutcome(state, "HP가 부족합니다! (필요 ${-hpCost} / 보유 ${r.hp}) [회복]을 누르세요.")
            }
        }

        val formBonus = (r.motivation - 50) * 0.002 + (r.condition - 50) * 0.0015
        val roll = random.nextDouble() + formBonus
        val mult = if (tr.stats.isEmpty()) {
            1
        } else {
            when {
                roll < 0.42 -> 0
                roll < 0.80 -> 1
                roll < 0.94 -> 2
                roll < 0.975 -> 3
                roll < 0.992 -> 4
                else -> 5
            }
        }
        val multLabel = when (mult) {
            0 -> "💀 훈련 실패 (EXP +0)"
            1 -> "💦 고된 훈련 (1배)"
            2 -> "⚡ 집중 돌파 (2배)"
            3 -> "🔥 한계 돌파! (3배)"
            4 -> "💎 초월 각성! (4배)"
            else -> "👑 전설의 5배 각성!!"
        }

        val motDeltaFromPerf = if (tr.stats.isEmpty()) 0 else when {
            mult == 0 -> -8
            mult >= 3 -> 10
            else -> 2
        }
        val condDeltaFromPerf = if (tr.stats.isEmpty()) 0 else when {
            mult == 0 -> -5
            mult >= 3 -> 4
            else -> 1
        }

        val nextHp = (r.hp + hpCost).coerceIn(0, r.maxHp)
        val nextMot = (r.motivation + tr.mot + motDeltaFromPerf).coerceIn(10, 100)
        val nextCond = (r.condition + tr.cond + condDeltaFromPerf).coerceIn(10, 100)

        val workingStats = state.stats.toMutableMap()
        val workingExp = state.statExp.toMutableMap()
        val leveledUp = mutableListOf<String>()

        if (tr.stats.isNotEmpty() && mult > 0) {
            val baseExp = 10 + (r.motivation * 0.08).toInt()
            val multPct = getTrainingExpMultiplierPct(state)
            val gainedExp = max(1, (baseExp * mult * (1.0 + multPct / 100.0)).roundToInt())
            tr.stats.forEach { key ->
                if (applyStatExp(workingStats, workingExp, key, gainedExp)) {
                    leveledUp.add(GameCatalog.getStatKoreanName(key))
                }
            }
        }

        var nextMoney = r.money
        var seasonEarned = state.seasonStats.moneyEarned
        var careerEarned = state.careerStats.moneyEarned
        var toastMsg = if (tr.stats.isEmpty()) {
            "${tr.title} 완료! (HP ${if (hpCost >= 0) "+$hpCost" else "$hpCost"})"
        } else if (leveledUp.isNotEmpty()) {
            "$multLabel · [${leveledUp.joinToString(", ")}] 상승! (HP $hpCost)"
        } else {
            "$multLabel · ${tr.title} 완료 (HP $hpCost)"
        }

        if (tr.money > 0L) {
            val incomePct = getIncomeMultiplierPct(state)
            val earned = (tr.money * (1.0 + incomePct / 100.0)).roundToInt().toLong()
            nextMoney += earned
            seasonEarned += earned
            careerEarned += earned
            toastMsg = "아르바이트 완료! +${GameCatalog.formatNumber(earned)}원 획득 (수익보너스 +$incomePct%)"
        }

        var nextBonds = state.bonds
        if (tr.isEvent && tr.bondId != null) {
            nextBonds = state.bonds.map { b ->
                if (b.id == tr.bondId) {
                    val newAff = min(b.maxAff, b.aff + 12)
                    toastMsg = "${b.name} 교우도 상승! ($newAff/${b.maxAff}) $multLabel"
                    b.copy(aff = newAff)
                } else b
            }
        }

        val soundHint = when {
            (tr.isEvent && tr.bondId != null) || leveledUp.isNotEmpty() || mult >= 3 -> TrainingSoundHint.LEVEL_UP
            "power" in tr.stats || "contact" in tr.stats -> TrainingSoundHint.BAT_CRACK
            "velocity" in tr.stats || "control" in tr.stats -> TrainingSoundHint.MITT_POP
            else -> TrainingSoundHint.CLICK
        }

        var nextState = state.copy(
            resources = r.copy(hp = nextHp, motivation = nextMot, condition = nextCond, money = nextMoney),
            stats = workingStats,
            statExp = workingExp,
            bonds = nextBonds,
            seasonStats = state.seasonStats.copy(trains = state.seasonStats.trains + 1, moneyEarned = seasonEarned),
            careerStats = state.careerStats.copy(trains = state.careerStats.trains + 1, moneyEarned = careerEarned)
        )
        nextState = updateMissionProgress(nextState, "trains", 1)

        val adv = advanceTimeSlot(nextState)
        val refreshed = adv.state.copy(currentTrainings = generate4Trainings(adv.state, random))
        val finalToast = adv.notice ?: toastMsg
        return TrainingOutcome(refreshed, finalToast, adv.triggerDraft, adv.triggerFA, soundHint, mult)
    }

    fun restAndRecover(state: GameState, random: Random = Random.Default): TrainingOutcome {
        if (state.date.daysToNextMatch <= 0) {
            return TrainingOutcome(state, "오늘은 공식 경기일입니다! 경기를 먼저 완료해야 훈련·휴식·교류가 가능합니다.")
        }
        val manager = state.bonds.find { it.id == "b_manager" }
        val extraHeal = if (manager != null && manager.aff >= 30) 8 else 0
        val r = state.resources
        val nextRes = r.copy(
            hp = min(r.maxHp, r.hp + 38 + extraHeal),
            condition = min(100, r.condition + 12),
            motivation = min(100, r.motivation + 5)
        )
        val adv = advanceTimeSlot(state.copy(resources = nextRes))
        val refreshed = adv.state.copy(currentTrainings = generate4Trainings(adv.state, random))
        val msg = adv.notice ?: "충분한 휴식으로 HP +${38 + extraHeal}, 컨디션이 회복되었습니다."
        return TrainingOutcome(refreshed, msg, adv.triggerDraft, adv.triggerFA)
    }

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

    fun advanceTimeSlot(state: GameState): TimeAdvanceOutcome {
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
        var triggerDraft = false
        var triggerFA = false
        var notice: String? = null

        if (nextDay > 30) {
            nextDay = 1
            nextMonth++
            nextMissions = generateMonthlyAndSeasonMissions()

            if (p.leagueIdx == 2 && nextMonth == 9 && state.draftedYear != nextYear) {
                triggerDraft = true
            } else if (p.leagueIdx >= 3 && nextMonth == 11 && state.draftedYear != nextYear && state.lastFaProcessedYear != nextYear) {
                triggerFA = true
            } else if (p.leagueIdx < 2 && nextMonth == 3) {
                val newGrade = p.gradeYear + 1
                val newLeagueIdx = p.leagueIdx + 1
                nextPlayer = p.copy(gradeYear = newGrade, age = p.age + 1, leagueIdx = newLeagueIdx)
                nextSeasonStats = PlayerSeasonStats()
                nextStandings = buildInitialStandings(newLeagueIdx, nextPlayer.team)
                notice = "축하합니다! 고교 ${newGrade}학년으로 진급했습니다."
            }

            if (nextMonth > 12) {
                nextMonth = 1
                nextYear++
                if (nextPlayer.leagueIdx >= 3) {
                    nextPlayer = nextPlayer.copy(age = nextPlayer.age + 1)
                    nextSeasonStats = PlayerSeasonStats()
                    nextStandings = buildInitialStandings(nextPlayer.leagueIdx, nextPlayer.team)
                }
            }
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
                daysToNextMatch = nextMatchDays
            ),
            resources = state.resources.copy(rerollLeft = nextReroll),
            missions = nextMissions,
            seasonStats = nextSeasonStats,
            teamStandings = nextStandings
        )
        return TimeAdvanceOutcome(updated, triggerDraft, triggerFA, notice)
    }

    fun getRequiredStatExp(level: Int): Int = 60 + level * 3

    internal fun applyStatExp(
        stats: MutableMap<String, Int>,
        statExp: MutableMap<String, Int>,
        key: String,
        amount: Int
    ): Boolean {
        val currentVal = stats[key] ?: return false
        if (currentVal >= 99) return false
        var exp = (statExp[key] ?: 0) + amount
        var req = getRequiredStatExp(currentVal)
        var leveled = false
        var level = currentVal
        while (exp >= req && level < 99) {
            exp -= req
            level++
            req = getRequiredStatExp(level)
            leveled = true
        }
        stats[key] = min(99, level)
        statExp[key] = if (level >= 99) 0 else exp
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
        val kboLeague = GameCatalog.LEAGUES[3]
        val mlbLeague = GameCatalog.LEAGUES[6]
        val scoutBond = state.bonds.find { it.id == "b_scout" }?.aff ?: 0
        val bonusBoost = if (scoutBond >= 30) 1.15 else 1.0

        val isTopProspect = ovr >= 52 || avg >= 0.350
        val isMidProspect = ovr >= 42 || avg >= 0.270

        return listOf(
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
                    leagueIdx = 6,
                    team = mlbLeague.teams[0],
                    round = if (isTopProspect) "MLB 국제 유망주 직행 계약" else "미국 마이너 스카우트 도전",
                    bonus = ((if (ovr >= 55) 8_000_000L else 2_500_000L) * bonusBoost).roundToInt().toLong(),
                    salary = 180_000_000L,
                    options = listOf("미국 직행 메이저 도전", "통역 및 전용 숙소 제공")
                )
            )
        )
    }

    fun buildFreeAgentOffers(state: GameState, random: Random = Random.Default): List<ContractOffer> {
        val ovr = calculateOVR(state)
        val avg = if (state.careerStats.ab > 0) state.careerStats.hits.toDouble() / state.careerStats.ab else 0.0
        val curIdx = state.player.leagueIdx
        val curLeague = GameCatalog.LEAGUES[curIdx]
        val offers = mutableListOf<ContractOffer>()

        offers.add(
            enrichOffer(
                ContractOffer(
                    id = "fa_stay",
                    leagueIdx = curIdx,
                    team = state.player.team,
                    round = "원소속팀 비FA 다년 · 잔류 최고 대우",
                    bonus = ovr * 50_000L,
                    salary = curLeague.salary + ovr * 30_000L,
                    options = listOf("주전 포지션 보장", "성적 인센티브 +20%")
                )
            )
        )

        val rivalTeam = curLeague.teams.firstOrNull { it != state.player.team } ?: curLeague.teams[0]
        offers.add(
            enrichOffer(
                ContractOffer(
                    id = "fa_rival",
                    leagueIdx = curIdx,
                    team = rivalTeam,
                    round = "KBO A등급 외부 FA 영입 오퍼",
                    bonus = ovr * 85_000L,
                    salary = (curLeague.salary * 1.25).roundToInt().toLong() + ovr * 40_000L,
                    options = listOf("옵트아웃(해외진출 허용) 조항", "MVP/타이틀 보너스")
                )
            )
        )

        if (curIdx < GameCatalog.LEAGUES.lastIndex) {
            val nextIdx = if (curIdx == 4) 5 else curIdx + 1
            val nextLeague = GameCatalog.LEAGUES[nextIdx]
            offers.add(
                enrichOffer(
                    ContractOffer(
                        id = "fa_advance",
                        leagueIdx = nextIdx,
                        team = nextLeague.teams[random.nextInt(nextLeague.teams.size)],
                        round = "${nextLeague.name} 진출 스카우트",
                        bonus = (nextLeague.salary * 0.2).roundToInt().toLong(),
                        salary = nextLeague.salary,
                        options = listOf("상위 리그 콜업/로스터 보장", "에이전트 특별 옵션 반영")
                    )
                )
            )
        }

        if (curIdx >= 4 && (ovr >= 62 || avg >= 0.330)) {
            val mlb = GameCatalog.LEAGUES[7]
            offers.add(
                enrichOffer(
                    ContractOffer(
                        id = "fa_mlb",
                        leagueIdx = 7,
                        team = mlb.teams[random.nextInt(mlb.teams.size)],
                        round = "한·미 포스팅 시스템 MLB 보장 계약",
                        bonus = 15_000_000L,
                        salary = mlb.salary,
                        options = listOf("메이저리그 26인 로스터 보장", "월드시리즈 우승 보너스")
                    )
                )
            )
        }
        return offers
    }

    fun negotiateContractOffer(
        state: GameState,
        offer: ContractOffer,
        contractYears: Int,
        requestedSalary: Long,
        selectedClauses: List<String>,
        agentExtraOption: Boolean = false,
        isDraft: Boolean = state.player.leagueIdx <= 2,
        random: Random = Random.Default
    ): NegotiationResult {
        val ovr = calculateOVR(state)
        val agentBond = state.bonds.find { it.id == "b_agent" }?.aff ?: 0
        val agentMult = 1.0 + (if (agentExtraOption) 0.15 else 0.0) + (agentBond / 100.0) * 0.15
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
        val finalBonus = (offer.bonus * bonusRatio * (if (agentExtraOption) 1.15 else 1.0)).roundToLong()

        val newLeague = GameCatalog.LEAGUES[offer.leagueIdx]
        val oppList = newLeague.teams.filter { it != offer.team }
        val opp = if (oppList.isNotEmpty()) oppList[random.nextInt(oppList.size)] else offer.team
        val clauseSummary = selectedClauses.joinToString(", ").ifBlank { "기본 조항" }
        val brand = GameCatalog.getTeamBrand(offer.team)
        val headline = "[오피셜] ${brand.icon} ${state.player.name}, ${offer.team} 입단! (${contractYears}년 계약)"
        val article = NewsArticle(
            category = "대형 계약",
            title = headline,
            body = "${state.player.name} 선수가 ${offer.team}(${newLeague.name})과 계약기간 ${contractYears}년, 연봉 ${GameCatalog.formatNumber(requestedSalary)}원(계약금 ${GameCatalog.formatNumber(finalBonus)}원)에 공식 합의했습니다. 세부 조항: [$clauseSummary]",
            dateStr = "${state.date.month}/${state.date.day}"
        )

        val updated = state.copy(
            player = state.player.copy(
                leagueIdx = offer.leagueIdx,
                team = offer.team,
                contractYears = contractYears.coerceIn(1, 10),
                salary = requestedSalary.coerceAtLeast(0L),
                contractOptions = selectedClauses,
                gradeYear = 0
            ),
            resources = state.resources.copy(money = state.resources.money + finalBonus),
            seasonStats = state.seasonStats.copy(moneyEarned = state.seasonStats.moneyEarned + finalBonus),
            careerStats = state.careerStats.copy(moneyEarned = state.careerStats.moneyEarned + finalBonus),
            date = state.date.copy(nextOpponent = opp),
            newsHeadline = headline,
            newsArchive = (listOf(article) + state.newsArchive).take(25),
            teamStandings = buildInitialStandings(offer.leagueIdx, offer.team),
            draftedYear = if (isDraft) state.date.year else state.draftedYear,
            lastFaProcessedYear = if (!isDraft) state.date.year else state.lastFaProcessedYear
        )
        return NegotiationResult(
            accepted = true,
            state = updated,
            message = "${offer.team} ${contractYears}년 계약 체결! 계약금 +${GameCatalog.formatNumber(finalBonus)}원 지급!"
        )
    }

    fun acceptContractOffer(
        state: GameState,
        offer: ContractOffer,
        agentExtraOption: Boolean,
        isDraft: Boolean = state.player.leagueIdx <= 2,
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
        val headline = "[스토브리그] ${state.player.name}, ${teamListStr} 오퍼 거절 후 시장 재탐색"
        val article = NewsArticle(
            category = "스토브리그",
            title = headline,
            body = "${state.player.name} 선수가 도착한 구단 제안을 모두 거절하고 원소속팀 잔류 및 차기 시즌 재도전을 선택했습니다.",
            dateStr = "${state.date.month}/${state.date.day}"
        )
        val fallbackLeagueIdx = if (isDraft && state.player.leagueIdx <= 2) 3 else state.player.leagueIdx
        val fallbackLeague = GameCatalog.LEAGUES[fallbackLeagueIdx]
        val fallbackTeam = if (state.player.leagueIdx != fallbackLeagueIdx) fallbackLeague.teams.first() else state.player.team
        val updated = state.copy(
            player = state.player.copy(
                leagueIdx = fallbackLeagueIdx,
                team = fallbackTeam,
                contractYears = 1,
                salary = max(state.player.salary, fallbackLeague.salary)
            ),
            newsHeadline = headline,
            newsArchive = (listOf(article) + state.newsArchive).take(25),
            teamStandings = if (state.player.leagueIdx != fallbackLeagueIdx) buildInitialStandings(fallbackLeagueIdx, fallbackTeam) else state.teamStandings,
            draftedYear = if (isDraft) state.date.year else state.draftedYear,
            lastFaProcessedYear = if (!isDraft) state.date.year else state.lastFaProcessedYear
        )
        val msg = if (isDraft) {
            "모든 지명 오퍼를 거절하고 ${fallbackTeam}(육성) 소속으로 새 시즌을 시작합니다."
        } else {
            "모든 FA 오퍼를 거절하고 원소속팀(${fallbackTeam}) 1년 단년 조건으로 잔류합니다."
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
        val updated = state.copy(
            bonds = state.bonds.map { if (it.id == bondId) it.copy(aff = nextAff) else it },
            resources = state.resources.copy(motivation = nextMot)
        )
        return updated to "${target.name} 교우도 +5% ($nextAff/${target.maxAff}) · 동기부여 +4%!"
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
            else -> 0L
        }
    }

    fun distributeGlobalExp(state: GameState, totalExp: Int): GameState {
        val keys = if (state.player.role == "batter") {
            listOf("contact", "power", "eye", "speed", "clutch", "handling")
        } else {
            listOf("velocity", "control", "movement", "breaking", "kRate", "pitchStamina")
        }
        val perKey = ceil(totalExp.toDouble() / keys.size).toInt()
        val workingStats = state.stats.toMutableMap()
        val workingExp = state.statExp.toMutableMap()
        keys.forEach { applyStatExp(workingStats, workingExp, it, perKey) }
        return state.copy(stats = workingStats, statExp = workingExp)
    }

    fun claimMission(state: GameState, missionId: String, random: Random = Random.Default): Pair<GameState, String> {
        val m = state.missions.find { it.id == missionId } ?: return state to "미션을 찾을 수 없습니다."
        if (m.claimed || m.current < m.target) return state to "달성 조건이 부족합니다."

        var next = distributeGlobalExp(state, m.exp).copy(
            missions = state.missions.map { if (it.id == missionId) it.copy(claimed = true) else it }
        )
        return if (m.card) {
            val card = rollRandomSkillCard(random = random)
            val owned = toOwnedSkill(card, "u_${System.nanoTime()}", equipped = false)
            next = next.copy(skills = next.skills + owned)
            next to "미션 달성! +${m.exp} EXP 및 [${card.grade}] ${card.name} 획득!"
        } else {
            next to "미션 달성! 전 능력치 경험치 +${m.exp} 획득!"
        }
    }

    fun claimQuest(state: GameState, quest: QuestDefinition, random: Random = Random.Default): Pair<GameState, String> {
        if (quest.id in state.claimedQuestIds) return state to "이미 수령한 퀘스트입니다."
        if (getQuestCurrentVal(state, quest.statKey) < quest.target) return state to "퀘스트 조건을 달성하지 못했습니다."

        var next = distributeGlobalExp(state, quest.exp).copy(
            claimedQuestIds = state.claimedQuestIds + quest.id
        )
        return if (quest.cardReward) {
            val card = rollRandomSkillCard(random = random)
            val owned = toOwnedSkill(card, "u_${System.nanoTime()}", equipped = false)
            next = next.copy(skills = next.skills + owned)
            next to "퀘스트 #${quest.id} 완료! +${quest.exp} EXP & [${card.grade}] 스킬카드 획득!"
        } else {
            next to "퀘스트 #${quest.id} 완료! +${quest.exp} EXP 획득!"
        }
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
            exp = 350,
            cardReward = true
        )
        return state.copy(bonusQuests = listOf(q) + state.bonusQuests) to "새로운 돌발 퀘스트가 최상단에 추가되었습니다!"
    }

    data class GoalAlertStatus(
        val mission: Boolean,
        val trophy: Boolean,
        val quest: Boolean
    ) {
        val any: Boolean get() = mission || trophy || quest
    }

    fun getGoalAlertStatus(state: GameState): GoalAlertStatus {
        val claimedSet = state.claimedQuestIds.toHashSet()
        val hasMission = state.missions.any { !it.claimed && it.current >= it.target }
        val hasTrophy = state.trophies.any { !it.unlocked && isTrophyUnlockable(state, it.id) }
        val allQuests = if (state.bonusQuests.isEmpty()) GameCatalog.QUESTS_DB else state.bonusQuests + GameCatalog.QUESTS_DB
        val hasQuest = allQuests.any { q -> q.id !in claimedSet && getQuestCurrentVal(state, q.statKey) >= q.target }
        return GoalAlertStatus(mission = hasMission, trophy = hasTrophy, quest = hasQuest)
    }

    fun isTrophyUnlockable(state: GameState, trophyId: String): Boolean {
        val p = state.player
        val ovr = calculateOVR(state)
        return when (trophyId) {
            "tr_hs_win" -> state.seasonStats.wins >= 3 ||
                (p.role == "batter" && state.seasonStats.games >= 6 && state.seasonStats.hits >= 6) ||
                state.titles.any { it.contains("전국고교야구") }
            "tr_draft_1" -> p.leagueIdx >= 3
            "tr_kbo_rookie" -> p.leagueIdx >= 4 && state.seasonStats.games >= 10
            "tr_kbo_mvp" -> p.leagueIdx >= 4 && (ovr >= 60 || state.titles.any { it.contains("한국시리즈") })
            "tr_gold_glove" -> p.leagueIdx >= 4 && (getEffectiveStat(state, "handling") >= 65 || state.careerStats.games >= 30)
            "tr_npb_champ" -> p.leagueIdx >= 5 && (state.seasonStats.games >= 8 || state.titles.any { it.contains("일본시리즈") })
            "tr_mlb_allstar" -> p.leagueIdx == 7 && ovr >= 72
            "tr_mlb_mvp" -> p.leagueIdx == 7 && ovr >= 82
            "tr_ws_ring" -> p.leagueIdx == 7 && (state.seasonStats.games >= 12 || state.titles.any { it.contains("월드시리즈") })
            "tr_hof" -> ovr >= 90 || state.hofScore >= 600
            else -> false
        }
    }

    fun checkAndUnlockTrophy(state: GameState, trophyId: String): Pair<GameState, String> {
        val t = state.trophies.find { it.id == trophyId } ?: return state to "트로피 정보 없음"
        if (t.unlocked) return state to "이미 달성한 트로피입니다."

        if (!isTrophyUnlockable(state, trophyId)) return state to "아직 트로피 달성 조건을 충족하지 못했습니다."
        val next = distributeGlobalExp(state, t.exp).copy(
            trophies = state.trophies.map { if (it.id == trophyId) it.copy(unlocked = true) else it }
        )
        return next to "🏆 트로피 [${t.name}] 달성! +${t.exp} EXP 획득!"
    }

    fun claimAllGoals(state: GameState, random: Random = Random.Default): Pair<GameState, String> {
        var totalExp = 0
        var claimedCount = 0
        val newCards = mutableListOf<OwnedSkill>()
        val baseTime = System.nanoTime()

        val nextMissions = state.missions.map { m ->
            if (!m.claimed && m.current >= m.target) {
                totalExp += m.exp
                claimedCount++
                if (m.card) {
                    val card = rollRandomSkillCard(random = random)
                    newCards.add(toOwnedSkill(card, "u_${baseTime}_m_${newCards.size}", equipped = false))
                }
                m.copy(claimed = true)
            } else m
        }

        val nextTrophies = state.trophies.map { t ->
            if (!t.unlocked && isTrophyUnlockable(state, t.id)) {
                totalExp += t.exp
                claimedCount++
                t.copy(unlocked = true)
            } else t
        }

        val claimedSet = state.claimedQuestIds.toHashSet()
        val addedQuestIds = mutableListOf<Int>()
        val allQuests = if (state.bonusQuests.isEmpty()) GameCatalog.QUESTS_DB else state.bonusQuests + GameCatalog.QUESTS_DB
        allQuests.forEach { q ->
            if (q.id !in claimedSet && getQuestCurrentVal(state, q.statKey) >= q.target) {
                claimedSet.add(q.id)
                addedQuestIds.add(q.id)
                totalExp += q.exp
                claimedCount++
                if (q.cardReward) {
                    val card = rollRandomSkillCard(random = random)
                    newCards.add(toOwnedSkill(card, "u_${baseTime}_q_${newCards.size}", equipped = false))
                }
            }
        }

        if (claimedCount == 0) {
            return state to "수령 가능한 목표 보상이 없습니다."
        }

        val withExp = distributeGlobalExp(state, totalExp)
        val nextState = withExp.copy(
            missions = nextMissions,
            trophies = nextTrophies,
            claimedQuestIds = state.claimedQuestIds + addedQuestIds,
            skills = state.skills + newCards,
            resources = withExp.resources.copy(motivation = min(100, withExp.resources.motivation + 5))
        )
        val cardInfo = if (newCards.isNotEmpty()) ", 스킬카드 ${newCards.size}장" else ""
        return nextState to "🎉 달성 목표 ${claimedCount}건 일괄 수령 완료! (+${GameCatalog.formatNumber(totalExp)} EXP$cardInfo)"
    }

    fun rollRandomSkillCard(forcedGrade: String? = null, random: Random = Random.Default): SkillCardTemplate {
        val grade = forcedGrade ?: run {
            val r = random.nextDouble() * 99.0
            when {
                r < 80.0 -> "C"
                r < 90.0 -> "B"
                r < 97.9 -> "A"
                r < 98.9 -> "S"
                else -> "SS"
            }
        }
        val pool = GameCatalog.SKILL_CARDS_DB.filter { it.grade == grade }
        return pool[random.nextInt(pool.size)]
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
        val rankOrder = listOf("C", "B", "A", "S", "SS")
        val best = drawn.maxByOrNull { rankOrder.indexOf(it.grade) }!!
        val next = state.copy(
            resources = state.resources.copy(money = state.resources.money - cost),
            skills = state.skills + drawn
        )
        return next to "${count}회 뽑기 완료! 최고 획득: [${best.grade}급] ${best.name}"
    }

    fun executeSkillCombine(
        state: GameState,
        selectedUids: List<String>,
        random: Random = Random.Default
    ): Pair<GameState, String> {
        val uniqueUids = selectedUids.distinct()
        val eligibleMap = state.skills.filter { !it.equipped && it.grade != "SS" }.associateBy { it.uid }
        val mats = uniqueUids.mapNotNull { eligibleMap[it] }
        val batches = mats.size / 3
        if (batches < 1) {
            return state to "장착하지 않은 비-SS 스킬카드를 최소 3장 이상 선택하세요."
        }

        val order = listOf("C", "B", "A", "S", "SS")
        val rates = mapOf("C" to 0.25, "B" to 0.15, "A" to 0.07, "S" to 0.02)

        // Form same-grade triplets first, then group any remaining leftovers in 3s
        val triplets = mutableListOf<List<OwnedSkill>>()
        val leftovers = mutableListOf<OwnedSkill>()
        mats.groupBy { it.grade }.forEach { (_, list) ->
            val fullCount = (list.size / 3) * 3
            for (i in 0 until fullCount step 3) {
                triplets.add(list.subList(i, i + 3))
            }
            if (list.size > fullCount) {
                leftovers.addAll(list.subList(fullCount, list.size))
            }
        }
        val leftoverFullCount = (leftovers.size / 3) * 3
        for (i in 0 until leftoverFullCount step 3) {
            triplets.add(leftovers.subList(i, i + 3))
        }

        val consumedUids = triplets.flatten().map { it.uid }.toHashSet()
        val useCount = consumedUids.size
        val baseTime = System.nanoTime()
        val generatedCards = mutableListOf<OwnedSkill>()
        var successCount = 0

        triplets.forEachIndexed { idx, group ->
            val dominantGrade = group
                .groupingBy { it.grade }
                .eachCount()
                .maxByOrNull { (g, cnt) -> cnt * 10 + order.indexOf(g) }
                ?.key ?: group[0].grade
            val nextGrade = order[min(order.lastIndex, order.indexOf(dominantGrade) + 1)]
            val rate = rates[dominantGrade] ?: 0.10
            val isSuccess = random.nextDouble() < rate
            if (isSuccess) successCount++
            val resultGrade = if (isSuccess) nextGrade else dominantGrade
            val card = rollRandomSkillCard(resultGrade, random)
            generatedCards.add(toOwnedSkill(card, "u_${baseTime}_$idx", equipped = false))
        }

        val remaining = state.skills.filter { it.uid !in consumedUids } + generatedCards
        val bestCard = generatedCards.maxByOrNull { order.indexOf(it.grade) } ?: generatedCards.first()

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
                newsHeadline = headline,
                newsArchive = (listOf(article) + state.newsArchive).take(25)
            ) to "🃏 ${useCount}장 일괄 조합 완료 (${triplets.size}회 · 성공 ${successCount}회)! 최고: [${bestCard.grade}급] ${bestCard.name}"
        }
        return state.copy(skills = remaining) to msg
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
        return next to "🏟️ [${fac.name}] 구축 완료! 모든 훈련 경험치 +${fac.bonusExp}% 영구 적용!"
    }
}
