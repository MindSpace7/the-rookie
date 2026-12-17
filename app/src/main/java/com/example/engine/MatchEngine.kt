package com.example.engine

import com.example.audio.MatchSoundCue
import com.example.data.*
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

object MatchEngine {

    private val LINEUP_POS = listOf("SS", "CF", "LF", "3B", "C", "DH", "2B", "RF", "1B")

    private fun generateLineup(
        state: GameState,
        isHome: Boolean,
        teamName: String,
        trackCountry: String,
        random: Random
    ): List<LineupPlayer> {
        val p = state.player
        val seasonAvg = if (state.seasonStats.ab > 0) {
            state.seasonStats.hits.toDouble() / state.seasonStats.ab
        } else {
            0.312
        }
        val isAmateur = BaseballEngine.isAmateurLeague(state)
        val heroTierLabel = when {
            p.leagueIdx <= 2 -> "${p.gradeYear}학년"
            isAmateur -> "대학"
            state.isFuturesLeague || state.battingOrder >= 9 -> "2군"
            state.battingOrder in 7..8 -> "후보"
            else -> "1군 주전"
        }
        val teamCountry = if (isHome && state.activeIntlEvent != null) {
            "KR"
        } else {
            GameCatalog.resolveTeamCountry(teamName, trackCountry)
        }
        val usedNames = mutableSetOf(p.name)
        val heroSlotIdx = if (isHome) {
            if (p.role == "batter") (state.battingOrder - 1).coerceIn(0, 8) else 8
        } else {
            -1
        }
        val npcNeed = if (heroSlotIdx >= 0) 8 else 9
        data class NpcCandidate(val name: String, val avg: Double, val posHint: String)
        val npcCandidates = (0 until npcNeed).map { i ->
            var genName = GameCatalog.generateLocalizedPlayerName(
                teamCountry,
                random.nextInt(1_000_000) + i * 97
            )
            var guard = 0
            while (genName in usedNames && guard < 8) {
                genName = GameCatalog.generateLocalizedPlayerName(
                    teamCountry,
                    random.nextInt(1_000_000) + guard * 313 + i
                )
                guard++
            }
            usedNames.add(genName)
            val perfAvg = (0.205 + random.nextDouble() * 0.165)
            NpcCandidate(genName, perfAvg, LINEUP_POS[i % LINEUP_POS.size])
        }.sortedByDescending { it.avg }

        var npcCursor = 0
        return LINEUP_POS.mapIndexed { idx, defaultPos ->
            if (idx == heroSlotIdx) {
                LineupPlayer(
                    pos = p.pos,
                    name = p.name,
                    yr = heroTierLabel,
                    avg = seasonAvg,
                    lastTag = "대기",
                    isHero = true
                )
            } else {
                val cand = npcCandidates[npcCursor++]
                val npcTier = when {
                    p.leagueIdx <= 2 -> when {
                        idx <= 5 -> "3학년"
                        idx <= 7 -> "2학년"
                        else -> "1학년"
                    }
                    isAmateur -> when {
                        idx <= 5 -> "주전"
                        idx <= 7 -> "후보"
                        else -> "2군"
                    }
                    idx <= 5 -> "1군 주전"
                    idx <= 7 -> "후보"
                    else -> "2군"
                }
                LineupPlayer(
                    pos = defaultPos,
                    name = cand.name,
                    yr = npcTier,
                    avg = cand.avg,
                    lastTag = "0-0",
                    isHero = false
                )
            }
        }
    }

    fun createInitialMatchSim(state: GameState, random: Random = Random.Default): MatchSimState {
        val p = state.player
        val isIntl = state.activeIntlEvent != null
        val postseasonStage = if (!isIntl) state.activePostseasonStage else null
        val intlOpponents = listOf("일본 대표팀", "미국 대표팀", "대만 대표팀")
        val oppTeam = if (isIntl) {
            if (state.date.nextOpponent in intlOpponents) state.date.nextOpponent else intlOpponents.random(random)
        } else {
            state.date.nextOpponent
        }
        val myTeam = if (isIntl) "대한민국 대표팀" else p.team
        val ovr = BaseballEngine.calculateOVR(state)
        val track = GameCatalog.resolveWorldLeagueTrack(state)
        val myCountry = if (isIntl) "KR" else GameCatalog.resolveTeamCountry(myTeam, track.country)
        val oppCountry = GameCatalog.resolveTeamCountry(oppTeam, track.country)
        val leagueTitle = when {
            isIntl -> state.activeIntlEvent.orEmpty()
            postseasonStage != null -> "🏆 $postseasonStage"
            else -> track.fullName
        }
        val leagueBaseOpp = when {
            p.leagueIdx == 0 -> 37
            p.leagueIdx == 1 -> 42
            p.leagueIdx == 2 -> 48
            track.id.endsWith("_hs") -> 48
            track.id.endsWith("_col") -> 55
            track.id == "us_aa" -> 65
            track.id == "us_aaa" -> 73
            track.id == "us_pro" -> 80
            (state.isFuturesLeague && !BaseballEngine.isAmateurLeague(state)) || p.leagueIdx == 3 -> 60
            p.leagueIdx == 4 -> 69
            p.leagueIdx == 5 -> 74
            p.leagueIdx == 6 -> 73
            else -> 80
        }
        val stageOppMod = when {
            isIntl -> 6
            postseasonStage != null -> 4
            else -> 0
        }
        val myTeamOvr = ((leagueBaseOpp * 0.68) + (ovr * 0.32) + ((state.teamChemistry - 70) * 0.12))
            .roundToInt()
            .coerceIn(32, 94)
        val oppTeamOvr = (leagueBaseOpp + stageOppMod + random.nextInt(-3, 4)).coerceIn(32, 95)
        val oppAceName = GameCatalog.generateLocalizedPlayerName(oppCountry, random.nextInt(1_000_000))
        val oppPitcherName = "$oppTeam 에이스 $oppAceName"
        val oppVel = (oppTeamOvr + random.nextInt(-3, 5)).coerceIn(32, 97)
        val oppCtrl = (oppTeamOvr + random.nextInt(-4, 4)).coerceIn(32, 96)
        val eraNum = (4.95 - (oppTeamOvr - 40) * 0.048).coerceIn(1.75, 5.60)
        val myPitcherName = if (p.role == "pitcher") {
            p.name
        } else {
            GameCatalog.generateLocalizedPlayerName(myCountry, random.nextInt(1_000_000) + 419)
        }
        val myEraNum = if (p.role == "pitcher" && state.seasonStats.ipOuts > 0) {
            ((state.seasonStats.er * 27.0) / state.seasonStats.ipOuts).coerceIn(0.0, 9.99)
        } else {
            (4.80 - (myTeamOvr - 40) * 0.045).coerceIn(1.85, 5.50)
        }

        return MatchSimState(
            inning = 1,
            isBottom = false,
            balls = 0,
            strikes = 0,
            outs = 0,
            bases = listOf(false, false, false),
            myScore = 0,
            oppScore = 0,
            myHits = 0,
            oppHits = 0,
            myErrors = 0,
            oppErrors = 0,
            myWalks = 0,
            oppWalks = 0,
            awayInnings = List(9) { 0 },
            homeInnings = List(9) { 0 },
            awayLineup = generateLineup(state, isHome = false, teamName = oppTeam, trackCountry = track.country, random = random),
            homeLineup = generateLineup(state, isHome = true, teamName = myTeam, trackCountry = track.country, random = random),
            awayBatterIdx = 0,
            homeBatterIdx = 0,
            recentPills = emptyList(),
            myTodayBadges = emptyList(),
            lastPlayBanner = when {
                isIntl -> "🇰🇷 국제대회 경기 시작!"
                postseasonStage != null -> "🔥 $postseasonStage 경기 시작!"
                else -> "경기 준비 완료 · 경기 시작!"
            },
            autoPlay = true,
            finished = false,
            hero = HeroMatchState(
                stamina = (state.resources.hp + 25).coerceIn(45, 100).toFloat(),
                condition = state.resources.condition
            ),
            myTeam = myTeam,
            oppTeam = oppTeam,
            myTeamOvr = myTeamOvr,
            oppTeamOvr = oppTeamOvr,
            leagueName = leagueTitle,
            oppPitcherName = oppPitcherName,
            oppPitcherVel = oppVel,
            oppPitcherCtrl = oppCtrl,
            oppPitcherEra = String.format(Locale.US, "%.2f", eraNum),
            myPitcherName = myPitcherName,
            myPitcherEra = String.format(Locale.US, "%.2f", myEraNum),
            batterLog = "타석 준비 완료: 노림수를 설정하고 투구를 기다립니다.",
            pitcherLog = "투구 분석: 포심 패스트볼과 변화구 위주 배합",
            lastPitchType = "포심",
            lastPitchCourse = "한가운데",
            lastPitchZoneIdx = 4,
            lastPitchSpeedKmh = (132 + (oppVel - 35) * 0.34).roundToInt().coerceIn(124, 158),
            lastSoundCue = MatchSoundCue.CROWD_CHEER,
            logs = listOf(MatchPlayLog("🏟️ $leagueTitle [$myTeam vs $oppTeam] 경기 시작!", "hero-event")),
            activeTriggeredSkills = evaluateLiveTriggeredSkills(
                gameState = state,
                sim = MatchSimState(
                    inning = 1,
                    isBottom = false,
                    oppTeam = oppTeam,
                    myTeam = myTeam,
                    oppPitcherName = oppPitcherName,
                    lastPitchType = "포심",
                    lastPitchCourse = "한가운데",
                    lastPitchZoneIdx = 4
                ),
                delivery = null,
                isHeroInvolved = true
            )
        )
    }

    fun evaluateLiveTriggeredSkills(
        gameState: GameState,
        sim: MatchSimState,
        delivery: PitchDelivery?,
        isHeroInvolved: Boolean
    ): List<TriggeredSkillInfo> {
        val equipped = gameState.skills.filter { it.equipped }.take(4)
        if (equipped.isEmpty()) return emptyList()
        val oppIsLefty = resolveOppPitcherIsLefty(
            oppTeam = sim.oppTeam,
            oppPitchCount = sim.oppPitcherPitches,
            inning = sim.inning,
            batterIdx = sim.homeBatterIdx,
            random = Random(sim.oppTeam.hashCode() * 31 + sim.inning * 17 + sim.oppPitcherPitches)
        )
        val hasRunners = sim.bases.any { it }
        val isClutch = hasRunners || sim.inning >= 7 || kotlin.math.abs(sim.myScore - sim.oppScore) <= 2
        val pitchType = delivery?.pitchType ?: sim.lastPitchType
        val isCornerOrHigh = delivery?.isCornerPaint == true || (delivery?.zoneIdx ?: sim.lastPitchZoneIdx) in listOf(0, 1, 2, 6, 8)
        return equipped.map { sk ->
            val grade = GameCatalog.normalizeSkillGrade(sk.grade)
            val cat = GameCatalog.resolveSkillTriggerCategory(sk)
            val activated = when (cat) {
                GameCatalog.SkillTriggerCategory.ALWAYS -> isHeroInvolved
                GameCatalog.SkillTriggerCategory.SITUATION -> isHeroInvolved && (isClutch || sim.strikes >= 2 || sim.outs == 0)
                GameCatalog.SkillTriggerCategory.COURSE_PITCH -> isHeroInvolved && (
                    pitchType != "포심" || isCornerOrHigh || sk.stat == "movement" || sk.stat == "control"
                    )
                GameCatalog.SkillTriggerCategory.MATCHUP -> isHeroInvolved && (
                    gameState.player.battingThrowing == "우투양타" ||
                        (sk.stat == "vsLHP" && oppIsLefty) ||
                        (sk.stat == "vsRHP" && !oppIsLefty) ||
                        ((gameState.player.battingThrowing == "우투 좌타" || gameState.player.battingThrowing == "우투좌타") && !oppIsLefty) ||
                        (gameState.player.battingThrowing == "좌투우타" && oppIsLefty) ||
                        sk.name.contains("스위치")
                    )
            }
            val effect = when (sk.type) {
                "income" -> "+${sk.value}% 수익"
                "train" -> when (sk.stat) {
                    "expPct" -> "EXP +${sk.value}%"
                    "hpSave" -> "체력 -${sk.value}%"
                    else -> "${GameCatalog.getStatKoreanName(sk.stat)} +${sk.value}"
                }
                else -> "${GameCatalog.getStatKoreanName(sk.stat)} +${sk.value}"
            }
            TriggeredSkillInfo(
                uid = sk.uid,
                id = sk.id,
                name = sk.name,
                grade = grade,
                triggerLabel = cat.label,
                motif = cat.motif,
                icon = sk.icon,
                effectText = effect,
                condition = sk.condition,
                isActivatedNow = activated
            )
        }
    }

    data class PitchDelivery(
        val pitchType: String,
        val speedKmh: Int,
        val zoneIdx: Int,
        val courseLabel: String,
        val inZone: Boolean,
        val isMistake: Boolean,
        val isCornerPaint: Boolean,
        val whiffBonus: Double,
        val hitQualityBonus: Double,
        val hrMult: Double,
        val ballTilt: Double,
        val doubleMult: Double = 1.0,
        val tripleMult: Double = 1.0,
        val gbBonus: Double = 0.0
    )

    private val ZONE_LABELS = listOf(
        "몸쪽 상단", "가운데 상단", "바깥쪽 상단",
        "몸쪽 중간", "한가운데 실투", "바깥쪽 중간",
        "몸쪽 하단", "가운데 하단", "바깥쪽 하단",
        "하이 볼(유인)", "바깥쪽 볼(유인)", "떨어지는 볼", "몸쪽 위협구"
    )

    private fun normalizePitchName(raw: String): String = when {
        raw.contains("포심") || raw.contains("직구") || raw.contains("패스트") -> "포심"
        raw.contains("투심") || raw.contains("싱커") -> "투심"
        raw.contains("슬라이더") || raw.contains("컷") -> "슬라이더"
        raw.contains("커브") -> "커브"
        raw.contains("체인지") -> "체인지업"
        raw.contains("스플리") || raw.contains("포크") -> "스플리터"
        else -> "포심"
    }

    fun selectPitchDelivery(
        pitcherVel: Int,
        pitcherCtrl: Int,
        pitcherBreak: Int,
        pitchesKnown: List<String>,
        balls: Int,
        strikes: Int,
        tiredPenalty: Double = 0.0,
        manualBoost: String? = null,
        isPitchingHalf: Boolean = true,
        random: Random = Random.Default
    ): PitchDelivery {
        val repertoire = pitchesKnown.map(::normalizePitchName).distinct()
            .ifEmpty { listOf("포심", "슬라이더", "커브", "체인지업") }

        val preferredPitch = when {
            isPitchingHalf && manualBoost == "fastball" -> "포심"
            isPitchingHalf && manualBoost == "slider" && "슬라이더" in repertoire -> "슬라이더"
            balls >= 3 -> listOf("포심", "투심").firstOrNull { it in repertoire } ?: repertoire.first()
            balls >= 2 && strikes == 0 -> listOf("포심", "투심", "체인지업").filter { it in repertoire }.randomOrNull(random) ?: repertoire.first()
            strikes >= 2 -> {
                val finisherPool = listOf("슬라이더", "스플리터", "커브", "체인지업", "포심").filter { it in repertoire }
                if (random.nextDouble() < 0.72 && finisherPool.size > 1) {
                    finisherPool.filter { it != "포심" }.random(random)
                } else {
                    repertoire.random(random)
                }
            }
            else -> {
                if (random.nextDouble() < 0.48 && "포심" in repertoire) "포심"
                else repertoire.random(random)
            }
        }

        val ctrlNorm = ((pitcherCtrl - 30) / 65.0).coerceIn(0.0, 1.0)
        val brkNorm = ((pitcherBreak - 30) / 65.0).coerceIn(0.0, 1.0)
        val fatigueShift = (tiredPenalty * 1.4).coerceIn(0.0, 0.25)

        val zoneRoll = random.nextDouble()
        val zoneIdx = when {
            isPitchingHalf && manualBoost == "fastball" -> listOf(0, 1, 2, 9).random(random)
            isPitchingHalf && manualBoost == "slider" -> listOf(5, 8, 10).random(random)
            balls >= 3 -> {
                val strikeRate = (0.74 + ctrlNorm * 0.14 - fatigueShift * 0.45).coerceIn(0.55, 0.90)
                if (zoneRoll < strikeRate) {
                    val mistakeRate = (0.24 - ctrlNorm * 0.13 + fatigueShift * 0.40).coerceIn(0.06, 0.36)
                    if (random.nextDouble() < mistakeRate) 4 else listOf(1, 3, 5, 7, 0, 2, 6, 8).random(random)
                } else {
                    listOf(9, 10, 11, 12).random(random)
                }
            }
            strikes >= 2 -> {
                val chaseRate = (0.36 + brkNorm * 0.10 - ctrlNorm * 0.04 + fatigueShift * 0.25).coerceIn(0.24, 0.50)
                if (zoneRoll < chaseRate) {
                    when (preferredPitch) {
                        "포심" -> listOf(9, 12, 10).random(random)
                        "슬라이더" -> listOf(10, 11).random(random)
                        "커브", "스플리터", "체인지업" -> listOf(11, 10).random(random)
                        else -> listOf(10, 11).random(random)
                    }
                } else {
                    val cornerRate = (0.64 + ctrlNorm * 0.20 - fatigueShift * 0.50).coerceIn(0.42, 0.85)
                    if (random.nextDouble() < cornerRate) {
                        when (preferredPitch) {
                            "포심" -> listOf(0, 2, 1, 3, 5).random(random)
                            "슬라이더" -> listOf(5, 8, 6).random(random)
                            "커브", "스플리터", "체인지업" -> listOf(6, 7, 8).random(random)
                            else -> listOf(0, 2, 6, 8).random(random)
                        }
                    } else {
                        if (random.nextDouble() < 0.45) 4 else listOf(1, 3, 5, 7).random(random)
                    }
                }
            }
            else -> {
                val ballRate = (0.32 - ctrlNorm * 0.10 + fatigueShift * 0.40).coerceIn(0.18, 0.45)
                if (zoneRoll < ballRate) {
                    when (preferredPitch) {
                        "포심" -> listOf(9, 12, 10).random(random)
                        "슬라이더", "커브", "스플리터", "체인지업" -> listOf(10, 11).random(random)
                        else -> listOf(9, 10, 11, 12).random(random)
                    }
                } else {
                    val mistakeRate = (0.19 - ctrlNorm * 0.11 + fatigueShift * 0.42).coerceIn(0.05, 0.34)
                    if (random.nextDouble() < mistakeRate) 4
                    else if (random.nextDouble() < 0.58 + ctrlNorm * 0.20) listOf(0, 2, 6, 8).random(random)
                    else listOf(1, 3, 5, 7).random(random)
                }
            }
        }

        val inZone = zoneIdx in 0..8
        val isMistake = zoneIdx == 4
        val isCornerPaint = zoneIdx in listOf(0, 2, 6, 8)
        val baseFb = 128.0 + (pitcherVel - 30).coerceAtLeast(0) * 0.42
        val pitchOffset = when (preferredPitch) {
            "포심" -> 0.0
            "투심" -> -3.0
            "스플리터" -> -10.5
            "슬라이더" -> -12.0
            "체인지업" -> -15.5
            "커브" -> -22.5
            else -> 0.0
        }
        val speedKmh = (baseFb + pitchOffset + random.nextInt(-2, 3)).roundToInt().coerceIn(104, 163)

        val whiffBonus = when {
            isMistake -> -0.048
            preferredPitch == "포심" && zoneIdx in listOf(0, 1, 2, 9) -> 0.036 + brkNorm * 0.015
            preferredPitch == "슬라이더" && zoneIdx in listOf(5, 8, 10) -> 0.050 + brkNorm * 0.026
            preferredPitch == "스플리터" && zoneIdx in listOf(7, 11) -> 0.054 + brkNorm * 0.025
            preferredPitch == "체인지업" && zoneIdx in listOf(7, 8, 11) -> 0.040 + brkNorm * 0.020
            preferredPitch == "커브" && zoneIdx in listOf(6, 7, 11) -> 0.036 + brkNorm * 0.020
            preferredPitch == "투심" && zoneIdx in listOf(3, 6, 8) -> 0.018 + brkNorm * 0.010
            isCornerPaint -> 0.024
            !inZone -> 0.026
            else -> 0.0
        }
        val hitQualityBonus = when {
            isMistake && preferredPitch in listOf("슬라이더", "커브", "체인지업") -> 0.088
            isMistake -> 0.072
            isCornerPaint -> -0.030
            !inZone -> -0.045
            preferredPitch == "투심" && zoneIdx in listOf(6, 7, 8) -> -0.028
            preferredPitch == "스플리터" && zoneIdx in listOf(7, 11) -> -0.026
            preferredPitch == "포심" && zoneIdx in listOf(3, 5) -> 0.014
            else -> 0.0
        }
        val hrMult = when {
            isMistake && preferredPitch in listOf("슬라이더", "체인지업", "포심") -> 1.54
            isMistake -> 1.44
            !inZone -> 0.52
            isCornerPaint -> 0.75
            preferredPitch == "포심" && zoneIdx in listOf(0, 1, 2) -> 1.18
            preferredPitch in listOf("투심", "스플리터", "체인지업") && zoneIdx in listOf(6, 7, 8, 11) -> 0.68
            preferredPitch == "커브" && zoneIdx in listOf(6, 7, 11) -> 0.74
            else -> 0.94
        }
        val doubleMult = when {
            isMistake -> 1.24
            !inZone -> 0.72
            isCornerPaint -> 0.84
            preferredPitch in listOf("투심", "스플리터") && zoneIdx in listOf(6, 7, 8, 11) -> 0.76
            preferredPitch == "포심" && zoneIdx in listOf(1, 3, 5) -> 1.12
            else -> 1.0
        }
        val tripleMult = when {
            isMistake -> 1.15
            !inZone -> 0.75
            preferredPitch in listOf("투심", "스플리터") -> 0.82
            else -> 1.0
        }
        val gbBonus = when {
            preferredPitch in listOf("투심", "스플리터") && zoneIdx in listOf(6, 7, 8, 11) -> 0.045
            preferredPitch == "포심" && zoneIdx in listOf(0, 1, 2, 9) -> -0.035
            else -> 0.0
        }
        val ballTilt = when {
            !inZone -> 0.24 - ctrlNorm * 0.05 + fatigueShift * 0.14
            isCornerPaint -> -0.04
            isMistake -> -0.14
            else -> -0.09
        }

        return PitchDelivery(
            pitchType = preferredPitch,
            speedKmh = speedKmh,
            zoneIdx = zoneIdx,
            courseLabel = ZONE_LABELS.getOrElse(zoneIdx) { "한가운데" },
            inZone = inZone,
            isMistake = isMistake,
            isCornerPaint = isCornerPaint,
            whiffBonus = whiffBonus,
            hitQualityBonus = hitQualityBonus,
            hrMult = hrMult,
            ballTilt = ballTilt,
            doubleMult = doubleMult,
            tripleMult = tripleMult,
            gbBonus = gbBonus
        )
    }

    private fun rollNonHrHitBases(
        pow: Int,
        spd: Int,
        launchAngle: Int,
        isMistake: Boolean,
        isCornerPaint: Boolean,
        doubleMult: Double = 1.0,
        tripleMult: Double = 1.0,
        random: Random
    ): Int {
        val powRatio = ((pow - 20) / 79.0).coerceIn(0.0, 1.0)
        val spdRatio = ((spd - 20) / 79.0).coerceIn(0.0, 1.0)
        val launchRatio = ((launchAngle - 20) / 79.0).coerceIn(0.0, 1.0)
        val baseTriple = 0.014 + spdRatio * 0.028 + (if (isMistake) 0.004 else 0.0) - (if (isCornerPaint) 0.003 else 0.0)
        val tripleShare = (baseTriple * tripleMult).coerceIn(0.007, 0.060)
        val baseDouble = 0.186 + powRatio * 0.105 + launchRatio * 0.045 + (if (isMistake) 0.036 else 0.0) - (if (isCornerPaint) 0.020 else 0.0)
        val doubleShare = (baseDouble * doubleMult).coerceIn(0.12, 0.36)
        val roll = random.nextDouble()
        return when {
            roll < tripleShare -> 3
            roll < tripleShare + doubleShare -> 2
            else -> 1
        }
    }

    private fun resolveHeroStealAttempt(
        heroName: String,
        spd: Int,
        reaction: Int,
        oppTeamOvr: Int,
        bases: List<Boolean>,
        outs: Int,
        h: HeroMatchState,
        innTag: String,
        myTodayBadges: List<PlateHistoryPill>,
        newLogs: MutableList<MatchPlayLog>,
        random: Random
    ): StealAttemptOutcome {
        if (outs >= 3) {
            return StealAttemptOutcome(bases, outs, h, myTodayBadges, null)
        }
        // 1루->2루 도루 또는 빠른 주자의 2루->3루 도루 시도 (타자 주력·반응속도 vs 상대 수비/송구력 비교)
        val canSteal2B = bases[0] && !bases[1]
        val canSteal3B = !canSteal2B && bases[1] && !bases[2] && spd >= 64
        if (!canSteal2B && !canSteal3B) {
            return StealAttemptOutcome(bases, outs, h, myTodayBadges, null)
        }
        val baseAttempt = if (canSteal2B) 0.12 else 0.06
        val attemptProb = (baseAttempt + ((spd - 25).coerceAtLeast(0) / 74.0) * (if (canSteal2B) 0.34 else 0.18) + ((reaction - 35) * 0.0012))
            .coerceIn(0.06, 0.52)
        if (random.nextDouble() >= attemptProb) {
            return StealAttemptOutcome(bases, outs, h, myTodayBadges, null)
        }
        val stealMult = computeMatchupMultiplier(
            myStat = spd * 0.72 + reaction * 0.28,
            oppStat = oppTeamOvr.toDouble(),
            scale = 55.0
        )
        val baseSuccess = if (canSteal2B) 0.66 else 0.58
        val successProb = (baseSuccess * stealMult).coerceIn(0.40, 0.88)
        val targetBaseLabel = if (canSteal2B) "2루" else "3루"
        return if (random.nextDouble() < successProb) {
            val nextBases = if (canSteal2B) {
                listOf(false, true, bases[2])
            } else {
                listOf(bases[0], false, true)
            }
            val nextHero = h.copy(sb = h.sb + 1)
            val nextBadges = appendHeroBadge(myTodayBadges, "$innTag 도루", "hit")
            newLogs.add(MatchPlayLog("[$innTag] 💨 [도루 성공!] $heroName, 폭발적인 스타트로 ${targetBaseLabel} 도루 성공!", "hero-event"))
            StealAttemptOutcome(nextBases, outs, nextHero, nextBadges, "$heroName: ${targetBaseLabel} 도루 성공!")
        } else {
            val nextBases = if (canSteal2B) {
                listOf(false, bases[1], bases[2])
            } else {
                listOf(bases[0], false, bases[2])
            }
            val nextHero = h.copy(cs = h.cs + 1)
            newLogs.add(MatchPlayLog("[$innTag] ⚡ [도루 실패] $heroName, ${targetBaseLabel} 도루 시도 중 태그 아웃."))
            StealAttemptOutcome(nextBases, outs + 1, nextHero, myTodayBadges, "$heroName: ${targetBaseLabel} 도루 실패 아웃")
        }
    }

    private data class StealAttemptOutcome(
        val bases: List<Boolean>,
        val outs: Int,
        val hero: HeroMatchState,
        val badges: List<PlateHistoryPill>,
        val banner: String?
    )

    // ============================================================================
    // 상대 능력치 vs 내 능력치 비교 기반 보정 배율 & 정규화 안전장치 & 수비/주루 물리
    // ============================================================================

    data class NormalizedOutcomeProbs(
        val bb: Double,
        val k: Double,
        val hr: Double,
        val hit: Double,
        val out: Double
    ) {
        val sum: Double get() = bb + k + hr + hit + out
    }

    data class NormalizedPitchProbs(
        val ball: Double,
        val strike: Double,
        val inPlay: Double
    ) {
        val sum: Double get() = ball + strike + inPlay
    }

    data class NormalizedStrikeSplit(
        val whiff: Double,
        val foul: Double,
        val looking: Double
    ) {
        val sum: Double get() = whiff + foul + looking
    }

    data class NormalizedInPlayProbs(
        val hr: Double,
        val hit: Double,
        val out: Double
    ) {
        val sum: Double get() = hr + hit + out
    }

    /**
     * 내 능력치(myStat)와 상대 능력치(oppStat)의 차이를 1.0 기준 배율로 변환.
     * 급격한 쏠림을 방지하기 위해 [minMult, maxMult] (기본 0.65~1.45배)로 클램핑.
     * 장비·스킬로 100 이상 오른 능력치도 그대로 반영됩니다.
     */
    fun computeMatchupMultiplier(
        myStat: Double,
        oppStat: Double,
        scale: Double = 60.0,
        minMult: Double = 0.65,
        maxMult: Double = 1.45
    ): Double = (1.0 + (myStat - oppStat) / scale).coerceIn(minMult, maxMult)

    fun normalizeOutcomeProbs(
        bbRaw: Double,
        kRaw: Double,
        hrRaw: Double,
        hitRaw: Double,
        outRaw: Double
    ): NormalizedOutcomeProbs {
        val bb = bbRaw.coerceAtLeast(0.015)
        val k = kRaw.coerceAtLeast(0.03)
        val hr = hrRaw.coerceAtLeast(0.004)
        val hit = hitRaw.coerceAtLeast(0.06)
        val out = outRaw.coerceAtLeast(0.15)
        val total = bb + k + hr + hit + out
        return NormalizedOutcomeProbs(
            bb = bb / total,
            k = k / total,
            hr = hr / total,
            hit = hit / total,
            out = out / total
        )
    }

    fun normalizePitchOutcomeProbs(
        ballRaw: Double,
        strikeRaw: Double,
        inPlayRaw: Double
    ): NormalizedPitchProbs {
        val b = ballRaw.coerceAtLeast(0.08)
        val s = strikeRaw.coerceAtLeast(0.15)
        val p = inPlayRaw.coerceAtLeast(0.08)
        val total = b + s + p
        return NormalizedPitchProbs(
            ball = b / total,
            strike = s / total,
            inPlay = p / total
        )
    }

    fun normalizeStrikeSplit(
        whiffRaw: Double,
        foulRaw: Double,
        lookingRaw: Double
    ): NormalizedStrikeSplit {
        val w = whiffRaw.coerceAtLeast(0.05)
        val f = foulRaw.coerceAtLeast(0.05)
        val l = lookingRaw.coerceAtLeast(0.05)
        val total = w + f + l
        return NormalizedStrikeSplit(
            whiff = w / total,
            foul = f / total,
            looking = l / total
        )
    }

    fun normalizeInPlayOutcomeProbs(
        hrRaw: Double,
        hitRaw: Double,
        outRaw: Double
    ): NormalizedInPlayProbs {
        val hr = hrRaw.coerceAtLeast(0.008)
        val hit = hitRaw.coerceAtLeast(0.12)
        val out = outRaw.coerceAtLeast(0.32)
        val total = hr + hit + out
        return NormalizedInPlayProbs(
            hr = hr / total,
            hit = hit / total,
            out = out / total
        )
    }

    data class BattedBallProfile(
        val direction: String,
        val ballType: String,
        val exitVelocityKmh: Int,
        val distanceM: Int
    )

    enum class DefenseEventKind {
        NONE, WEB_GEM, ERROR, DOUBLE_PLAY, EXTRA_BASE
    }

    data class DefenseResolution(
        val kind: DefenseEventKind,
        val label: String
    )

    fun generateBattedBallProfile(
        power: Int,
        launchAngle: Int,
        pitcherVel: Int,
        pitcherMove: Int,
        delivery: PitchDelivery?,
        random: Random = Random.Default,
        contact: Int = power,
        pitcherStuff: Int = pitcherMove,
        tiredPenalty: Double = 0.0
    ): BattedBallProfile {
        val dirPool = listOf("좌측(당겨치기)", "좌중간", "중견수 방면", "우중간", "우측(밀어치기)")
        val conEdge = computeMatchupMultiplier(contact.toDouble(), pitcherStuff.toDouble(), scale = 60.0)
        val dirRoll = random.nextDouble()
        val direction = when {
            conEdge >= 1.12 && dirRoll < 0.44 -> if (random.nextBoolean()) "좌중간" else "우중간"
            powPullBias(power, contact) && dirRoll < 0.34 -> "좌측(당겨치기)"
            else -> dirPool[random.nextInt(dirPool.size)]
        }
        val powMult = computeMatchupMultiplier(
            myStat = power * 0.72 + contact * 0.28,
            oppStat = pitcherVel * 0.54 + pitcherStuff * 0.46 - tiredPenalty * 28.0,
            scale = 60.0
        )
        val gbBias = (delivery?.gbBonus ?: 0.0) + ((pitcherMove - launchAngle) * 0.0022) - (conEdge - 1.0) * 0.06
        val typeRoll = random.nextDouble()
        val gbCutoff = (0.43 + gbBias).coerceIn(0.24, 0.62)
        val ldCutoff = (gbCutoff + 0.24 + (conEdge - 1.0) * 0.05).coerceIn(gbCutoff + 0.15, 0.86)
        val ballType = when {
            typeRoll < gbCutoff -> "땅볼"
            typeRoll < ldCutoff -> "라인드라이브"
            else -> "뜬공"
        }
        val baseEv = when (ballType) {
            "라인드라이브" -> 149.0
            "뜬공" -> 140.0
            else -> 132.0
        }
        val exitVelocity = (baseEv * (0.85 + (powMult - 0.65) * 0.36) + random.nextInt(-8, 10))
            .roundToInt().coerceIn(106, 188)
        val baseDist = when (ballType) {
            "땅볼" -> 22.0 + random.nextInt(0, 26)
            "라인드라이브" -> 67.0 + (launchAngle - 40) * 0.38 + random.nextInt(-8, 18)
            else -> 87.0 + (launchAngle - 40) * 0.56 + random.nextInt(-10, 26)
        }
        val distMult = if (ballType == "땅볼") 1.0 else (0.84 + (powMult - 0.65) * 0.38)
        val distanceM = (baseDist * distMult).roundToInt().coerceIn(10, 148)
        return BattedBallProfile(direction, ballType, exitVelocity, distanceM)
    }

    private fun powPullBias(power: Int, contact: Int): Boolean = power >= contact + 8

    fun resolveDefenseOnBattedBall(
        profile: BattedBallProfile,
        isHitCandidate: Boolean,
        isHr: Boolean,
        defHandling: Int,
        defRange: Int,
        defThrow: Int,
        runnerSpeed: Int,
        bases: List<Boolean>,
        outs: Int,
        random: Random = Random.Default
    ): DefenseResolution {
        if (isHr) return DefenseResolution(DefenseEventKind.NONE, "")
        val defCore = defHandling * 0.50 + defRange * 0.50
        val evLoad = 35.0 + ((profile.exitVelocityKmh - 110).coerceAtLeast(0) * 0.85)
        val defMult = computeMatchupMultiplier(defCore, evLoad, scale = 55.0)
        val rangeMult = computeMatchupMultiplier(defRange.toDouble(), evLoad, scale = 55.0)
        val speedVsThrow = computeMatchupMultiplier(runnerSpeed.toDouble(), defThrow.toDouble(), scale = 55.0)
        val isGap = profile.direction == "좌중간" || profile.direction == "우중간"
        val isLine = profile.direction == "좌측(당겨치기)" || profile.direction == "우측(밀어치기)"
        val isMiddle = profile.direction == "중견수 방면"

        if (isHitCandidate) {
            // 호수비: 타구 방향(센터/라인/갭)·속도 대비 야수 수비력·수비범위 비교
            val dirWebScale = when {
                isGap -> 0.86
                isMiddle -> 1.14
                else -> 1.02
            }
            val baseWeb = when (profile.ballType) {
                "라인드라이브", "뜬공" -> 0.044 * (defMult * 0.55 + rangeMult * 0.45) * dirWebScale
                else -> 0.025 * defMult * (if (isMiddle) 1.15 else 0.95)
            }
            val webGemProb = baseWeb.coerceIn(0.010, 0.12)
            if (random.nextDouble() < webGemProb) {
                return DefenseResolution(DefenseEventKind.WEB_GEM, "🛡️ ${profile.direction} 호수비 캐치!")
            }
            // 추가 진루: 주자가 있고 외야/갭 타구일 때 주자 주력 vs 외야 송구력 비교
            val hasLeadRunner = bases[0] || bases[1]
            if (hasLeadRunner && profile.ballType != "땅볼") {
                val gapExtraBoost = when {
                    isGap -> 1.30
                    isLine -> 1.12
                    else -> 0.85
                }
                val distBonus = if (profile.distanceM >= 95) 1.15 else 1.0
                val extraProb = (0.14 * speedVsThrow * gapExtraBoost * distBonus).coerceIn(0.05, 0.36)
                if (random.nextDouble() < extraProb) {
                    return DefenseResolution(DefenseEventKind.EXTRA_BASE, "🏃 빠른 주루로 추가 진루!")
                }
            }
            return DefenseResolution(DefenseEventKind.NONE, "")
        } else {
            // 병살타: 1루 주자 + 2아웃 미만 + 땅볼일 때 내야 수비력·송구력 vs 타자주자 주력 비교
            if (profile.ballType == "땅볼" && bases[0] && outs < 2) {
                val dpArmVsSpd = computeMatchupMultiplier(defHandling * 0.52 + defThrow * 0.48, runnerSpeed.toDouble(), scale = 55.0)
                val dirDpScale = when {
                    isMiddle -> 1.18
                    isLine -> 1.05
                    else -> 0.82
                }
                val dpProb = (0.28 * dpArmVsSpd * dirDpScale).coerceIn(0.11, 0.54)
                if (random.nextDouble() < dpProb) {
                    return DefenseResolution(DefenseEventKind.DOUBLE_PLAY, "⚡ 병살타(더블플레이)!")
                }
            }
            // 실책: 강한 타구(특히 라인/핫코너) 대비 낮은 수비 핸들링 시 출루 허용
            val errRiskMult = computeMatchupMultiplier(evLoad, defHandling.toDouble(), scale = 55.0)
            val errDirScale = if (isLine && profile.exitVelocityKmh >= 145) 1.24 else if (isGap) 0.90 else 1.0
            val errProb = (0.032 * errRiskMult * errDirScale).coerceIn(0.010, 0.105)
            if (random.nextDouble() < errProb) {
                return DefenseResolution(DefenseEventKind.ERROR, "❗ 수비 실책 출루!")
            }
            return DefenseResolution(DefenseEventKind.NONE, "")
        }
    }

    private fun addInningRuns(innings: List<Int>, inning: Int, runs: Int): List<Int> {
        val idx = (inning - 1).coerceAtLeast(0)
        val padded = if (idx >= innings.size) innings + List(idx - innings.size + 1) { 0 } else innings
        if (runs <= 0) return padded
        return padded.mapIndexed { i, v -> if (i == idx) v + runs else v }
    }

    private fun updateLineupTag(lineup: List<LineupPlayer>, idx: Int, tag: String): List<LineupPlayer> {
        if (lineup.isEmpty()) return lineup
        val safeIdx = idx % lineup.size
        val isWalk = tag == "볼넷"
        val isHit = tag in listOf("안타", "2루타", "3루타", "홈런")
        val abAdd = if (isWalk) 0 else 1
        val hitAdd = if (isHit) 1 else 0
        return lineup.mapIndexed { i, lp ->
            if (i == safeIdx) {
                lp.copy(
                    lastTag = tag,
                    todayAb = lp.todayAb + abAdd,
                    todayHits = lp.todayHits + hitAdd
                )
            } else lp
        }
    }

    private fun prependPill(pills: List<PlateHistoryPill>, label: String, type: String, limit: Int): List<PlateHistoryPill> =
        (listOf(PlateHistoryPill(label, type)) + pills).take(limit)

    private fun appendHeroBadge(badges: List<PlateHistoryPill>, label: String, type: String): List<PlateHistoryPill> =
        (badges + PlateHistoryPill(label, type)).takeLast(6)

    /**
     * 1구 단위 정밀 시뮬레이션 (구종 x 코스 매칭 + BSO 볼카운트 업데이트 + 이닝별 득점표 + 타순 갱신)
     */
    fun stepPitchSimulation(
        gameState: GameState,
        sim: MatchSimState,
        random: Random = Random.Default
    ): MatchSimState {
        if (sim.finished) return sim
        if (isMatchComplete(sim)) {
            return sim.copy(finished = true, ballAnimActive = false, lastSoundCue = null)
        }

        val p = gameState.player
        var m = sim
        var h = sim.hero
        val newLogs = sim.logs.toMutableList()
        var animActive = true
        var animType = "pitch"
        var soundCue: MatchSoundCue? = MatchSoundCue.MITT_POP
        var batterLog = m.batterLog
        var pitcherLog = m.pitcherLog
        var lastBanner = m.lastPlayBanner

        val eff = BaseballEngine.computeEffectiveStatsMap(gameState)
        val eye = eff["eye"] ?: 20
        val patience = eff["patience"] ?: eye
        val con = eff["contact"] ?: 20
        val pow = eff["power"] ?: 20
        val launchAngle = eff["launchAngle"] ?: pow
        val spd = eff["speed"] ?: 20
        val reaction = eff["reaction"] ?: con
        val oppPitcherIsLefty = resolveOppPitcherIsLefty(m.oppTeam, m.oppPitcherPitches, m.inning, m.homeBatterIdx, random)
        val vsMatchup = computePlatoonAdjustedVsScore(eff, p.battingThrowing, oppPitcherIsLefty)
        val rng = eff["range"] ?: 20
        val hnd = eff["handling"] ?: 20
        val vel = eff["velocity"] ?: 20
        val ctrl = eff["control"] ?: 20
        val kStat = eff["kRate"] ?: 20
        val mov = eff["movement"] ?: 20
        val breaking = eff["breaking"] ?: mov
        val pitchCtrl = eff["pitchCtrl"] ?: ctrl
        val hitSup = eff["hitSuppress"] ?: ((mov + ctrl) / 2)
        val hrSup = eff["hrSuppress"] ?: mov
        val pitStam = eff["pitchStamina"] ?: 20
        val manualBoost = sim.manualBoost

        val isPitchingHalf = !m.isBottom
        m = if (isPitchingHalf) {
            m.copy(myStaffPitches = m.myStaffPitches + 1, manualBoost = null)
        } else {
            m.copy(oppPitcherPitches = m.oppPitcherPitches + 1, manualBoost = null)
        }
        val formBonus = computeFormBonus(gameState)
        val stamLossMult = max(0.55f, 1f - (pitStam - 20) * 0.004f)
        val defSuppress = if (isPitchingHalf) {
            (((rng + hnd) * 0.5 - m.oppTeamOvr) * 0.0014).coerceIn(-0.025, 0.038) + ((spd - 40) * 0.0005).coerceAtLeast(0.0)
        } else {
            0.0
        }
        val fatiguePen = if (isPitchingHalf) {
            getPitcherFatiguePenalty(m.myStaffPitches, if (p.role == "pitcher") pitStam else 55)
        } else 0.0
        val oppFatiguePen = if (!isPitchingHalf) getPitcherFatiguePenalty(m.oppPitcherPitches) else 0.0
        val manualBatHitAdd = when {
            !isPitchingHalf && manualBoost == "contact" -> 0.13
            !isPitchingHalf && manualBoost == "power" -> 0.06
            else -> 0.0
        }
        val manualBatHrAdd = if (!isPitchingHalf && manualBoost == "power") 0.11 else 0.0
        val manualPitAdd = when {
            isPitchingHalf && manualBoost == "fastball" -> 0.12
            isPitchingHalf && manualBoost == "slider" -> 0.11
            isPitchingHalf && manualBoost == "pitch" -> 0.11
            else -> 0.0
        }

        if (isPitchingHalf && p.role == "pitcher" && h.stamina > 18f && h.pitches < 98 && m.inning <= 6) {
            h = h.copy(pitches = h.pitches + 1, stamina = max(0f, h.stamina - 0.85f * stamLossMult))
        }

        val pitcherKnown = if (isPitchingHalf && p.role == "pitcher" && gameState.pitches.isNotEmpty()) {
            gameState.pitches.map { it.name }
        } else {
            listOf("포심", "투심", "슬라이더", "커브", "체인지업", "스플리터")
        }
        val delivery = selectPitchDelivery(
            pitcherVel = if (isPitchingHalf && p.role == "pitcher") vel else m.oppPitcherVel,
            pitcherCtrl = if (isPitchingHalf && p.role == "pitcher") ((ctrl + pitchCtrl) / 2) else m.oppPitcherCtrl,
            pitcherBreak = if (isPitchingHalf && p.role == "pitcher") ((mov + breaking + kStat) / 3) else m.oppTeamOvr,
            pitchesKnown = pitcherKnown,
            balls = m.balls,
            strikes = m.strikes,
            tiredPenalty = if (isPitchingHalf) fatiguePen else oppFatiguePen,
            manualBoost = manualBoost,
            isPitchingHalf = isPitchingHalf,
            random = random
        )

        val batCore = con * 0.34 + pow * 0.24 + eye * 0.18 + patience * 0.08 + reaction * 0.08 + vsMatchup * 0.08
        val oppPitCore = m.oppPitcherVel * 0.50 + m.oppPitcherCtrl * 0.50
        val pitcherHandBonus = computePitcherHandednessEdge(p.battingThrowing)
        val myPitCore = vel * 0.30 + ctrl * 0.26 + kStat * 0.18 + mov * 0.14 + breaking * 0.12 + pitcherHandBonus

        val skillBias = if (p.role == "batter" && !isPitchingHalf) {
            ((batCore - oppPitCore) * 0.0036).coerceIn(-0.12, 0.13) + formBonus
        } else if (p.role == "pitcher" && isPitchingHalf) {
            ((myPitCore - m.oppTeamOvr) * 0.0036).coerceIn(-0.12, 0.13) + formBonus + defSuppress + manualPitAdd - fatiguePen
        } else {
            ((m.myTeamOvr - m.oppTeamOvr) * 0.0032).coerceIn(-0.08, 0.08) + defSuppress + manualPitAdd - fatiguePen
        }

        if (manualBoost != null) {
            val tacticLabel = when (manualBoost) {
                "power" -> "💥 강공 풀스윙 작전 지시!"
                "contact" -> "🎯 정교한 컨택 작전 지시!"
                "fastball" -> "🔥 하이패스트볼 승부 지시!"
                "slider" -> "🌀 바깥쪽 슬라이더 유도 지시!"
                "pitch" -> "🔥 전력투구/집중수비 지시!"
                else -> ""
            }
            if (tacticLabel.isNotEmpty()) {
                newLogs.add(MatchPlayLog("[${m.inning}회${if (isPitchingHalf) "초" else "말"}] ⚡ $tacticLabel", "hero-event"))
            }
        }

        val activeBatter = if (isPitchingHalf) {
            m.awayLineup.getOrNull(m.awayBatterIdx % max(1, m.awayLineup.size))
        } else {
            m.homeLineup.getOrNull(m.homeBatterIdx % max(1, m.homeLineup.size))
        }
        val activeName = activeBatter?.name ?: if (isPitchingHalf) "상대 타자" else p.name
        val isHeroAtPlate = !isPitchingHalf && p.role == "batter" && (activeBatter?.isHero == true) && h.pa < 5
        val innTag = "${m.inning}회${if (isPitchingHalf) "초" else "말"}"
        val pitchInfoTag = "${delivery.pitchType} ${delivery.speedKmh}km/h · ${delivery.courseLabel}"

        fun completePlateAppearance(label: String, pillType: String) {
            lastBanner = "$activeName: $label"
            m = m.copy(recentPills = prependPill(m.recentPills, "$innTag $label", pillType, 3))
            if (isPitchingHalf) {
                val updatedLineup = updateLineupTag(m.awayLineup, m.awayBatterIdx, label)
                val nextIdx = (m.awayBatterIdx + 1) % max(1, updatedLineup.size)
                m = m.copy(awayLineup = updatedLineup, awayBatterIdx = nextIdx)
            } else {
                val updatedLineup = updateLineupTag(m.homeLineup, m.homeBatterIdx, label)
                val nextIdx = (m.homeBatterIdx + 1) % max(1, updatedLineup.size)
                val nextBadges = if (isHeroAtPlate) {
                    appendHeroBadge(m.myTodayBadges, "$innTag $label", pillType)
                } else m.myTodayBadges
                m = m.copy(homeLineup = updatedLineup, homeBatterIdx = nextIdx, myTodayBadges = nextBadges)
            }
        }

        // 구종 x 코스 + 내 능력치 vs 상대 능력치 배율 보정 + 합계 1.0 정규화
        val ctrlVsEyeMult = if (!isPitchingHalf && p.role == "batter") {
            computeMatchupMultiplier(m.oppPitcherCtrl.toDouble(), eye * 0.72 + patience * 0.28, scale = 60.0)
        } else if (isPitchingHalf && p.role == "pitcher") {
            computeMatchupMultiplier(ctrl * 0.65 + pitchCtrl * 0.35, m.oppTeamOvr.toDouble(), scale = 60.0)
        } else {
            computeMatchupMultiplier(m.myTeamOvr.toDouble(), m.oppTeamOvr.toDouble(), scale = 65.0)
        }
        val stuffVsConMult = if (!isPitchingHalf && p.role == "batter") {
            computeMatchupMultiplier(m.oppPitcherVel.toDouble(), con * 0.72 + reaction * 0.28, scale = 60.0)
        } else if (isPitchingHalf && p.role == "pitcher") {
            computeMatchupMultiplier(vel * 0.44 + kStat * 0.36 + breaking * 0.20, m.oppTeamOvr.toDouble(), scale = 60.0)
        } else {
            computeMatchupMultiplier(m.myTeamOvr.toDouble(), m.oppTeamOvr.toDouble(), scale = 65.0)
        }
        val pitchProbs = normalizePitchOutcomeProbs(
            ballRaw = (0.345 + delivery.ballTilt * 0.40) / ctrlVsEyeMult + (if (isPitchingHalf) fatiguePen * 0.35 else 0.0),
            strikeRaw = (0.455 + delivery.whiffBonus * 0.75 + (if (delivery.isCornerPaint) 0.02 else 0.0) - (if (delivery.isMistake) 0.05 else 0.0)) * stuffVsConMult,
            inPlayRaw = 0.205 + (if (delivery.isMistake) 0.055 else 0.0) - (if (!delivery.inZone) 0.04 else 0.0) + (if (!isPitchingHalf) skillBias * 0.20 else -skillBias * 0.20)
        )
        val r = random.nextDouble()
        val ballCutoff = pitchProbs.ball
        val strikeCutoff = pitchProbs.ball + pitchProbs.strike

        when {
            r < ballCutoff -> {
                val nextBalls = m.balls + 1
                pitcherLog = "[$pitchInfoTag] 볼! (${nextBalls}B-${m.strikes}S)"
                lastBanner = "볼 · $pitchInfoTag (${nextBalls}-${m.strikes})"
                soundCue = MatchSoundCue.PITCH_WHOOSH
                if (nextBalls >= 4) {
                    val (nextBases, sc) = advanceBases(m.bases, 1, isWalk = true)
                    soundCue = if (sc > 0) MatchSoundCue.RUN_SCORED else MatchSoundCue.MITT_POP
                    if (isPitchingHalf) {
                        if (p.role == "pitcher") h = h.copy(bb = h.bb + 1, er = h.er + sc)
                        m = m.copy(
                            balls = 0, strikes = 0, bases = nextBases,
                            oppWalks = m.oppWalks + 1,
                            oppScore = m.oppScore + sc,
                            awayInnings = addInningRuns(m.awayInnings, m.inning, sc)
                        )
                        newLogs.add(MatchPlayLog("[$innTag] [$pitchInfoTag] 볼넷 출루 허용${if (sc > 0) " (밀어내기 ${sc}실점)" else ""}.", if (sc > 0) "score-event" else ""))
                    } else {
                        if (isHeroAtPlate) h = h.copy(pa = h.pa + 1, walks = h.walks + 1, rbi = h.rbi + sc, lastResult = "볼넷 출루")
                        m = m.copy(
                            balls = 0, strikes = 0, bases = nextBases,
                            myWalks = m.myWalks + 1,
                            myScore = m.myScore + sc,
                            homeInnings = addInningRuns(m.homeInnings, m.inning, sc)
                        )
                        batterLog = "[$pitchInfoTag] $activeName, 침착한 선구안으로 볼넷 출루!"
                        newLogs.add(MatchPlayLog("[$innTag] 👀 [$pitchInfoTag] $activeName, 볼넷 출루!${if (sc > 0) " (밀어내기 ${sc}득점)" else ""}", if (isHeroAtPlate) "hero-event" else ""))
                    }
                    completePlateAppearance("볼넷", "bb")
                    if (!isPitchingHalf && isHeroAtPlate) {
                        val steal = resolveHeroStealAttempt(
                            heroName = p.name, spd = spd, reaction = reaction, oppTeamOvr = m.oppTeamOvr,
                            bases = m.bases, outs = m.outs, h = h, innTag = innTag,
                            myTodayBadges = m.myTodayBadges, newLogs = newLogs, random = random
                        )
                        h = steal.hero
                        m = m.copy(bases = steal.bases, outs = steal.outs, myTodayBadges = steal.badges)
                        steal.banner?.let { lastBanner = it }
                    }
                } else {
                    m = m.copy(balls = nextBalls)
                }
            }
            r < strikeCutoff -> {
                val fatigueWhiffPenalty = if (isPitchingHalf) fatiguePen * 0.45 else oppFatiguePen * 0.35
                val strikeSplit = normalizeStrikeSplit(
                    whiffRaw = (0.35 + delivery.whiffBonus * 1.45 - fatigueWhiffPenalty * 0.25) * stuffVsConMult,
                    foulRaw = ((if (m.strikes >= 2) 0.42 else 0.17) / stuffVsConMult) * (if (!isPitchingHalf && p.role == "batter") (0.9 + (con / 140.0)).coerceIn(0.85, 1.35) else 1.0),
                    lookingRaw = (0.27 + (if (delivery.isCornerPaint) 0.08 else 0.0)) * ctrlVsEyeMult
                )
                val sr = random.nextDouble()
                val isFoulWith2S = m.strikes >= 2 && sr >= strikeSplit.whiff && sr < strikeSplit.whiff + strikeSplit.foul
                if (isFoulWith2S) {
                    animType = "out"
                    soundCue = MatchSoundCue.FOUL_CALL
                    lastBanner = "파울 커트 · $pitchInfoTag (${m.balls}-${m.strikes})"
                    batterLog = "[$pitchInfoTag] 끈질긴 파울 커트! 풀승부를 이어갑니다. (${m.balls}B-2S)"
                    pitcherLog = "[$pitchInfoTag] 파울! 결정구가 커트됩니다."
                } else {
                    val nextStrikes = m.strikes + 1
                    val whiff = sr < strikeSplit.whiff
                    soundCue = when {
                        nextStrikes >= 3 -> MatchSoundCue.OUT_CALL
                        whiff -> MatchSoundCue.SWING_MISS
                        else -> MatchSoundCue.MITT_POP
                    }
                    pitcherLog = "[$pitchInfoTag] ${if (whiff) "헛스윙" else "루킹"} 스트라이크! (${m.balls}B-${nextStrikes}S)"
                    lastBanner = "스트라이크 · $pitchInfoTag (${m.balls}-${nextStrikes})"
                    if (nextStrikes >= 3) {
                        animType = "strike"
                        if (isPitchingHalf) {
                            if (p.role == "pitcher") h = h.copy(so = h.so + 1, ipOuts = h.ipOuts + 1)
                            m = m.copy(
                                balls = 0, strikes = 0, outs = m.outs + 1,
                                myStaffOuts = m.myStaffOuts + 1, myStaffSo = m.myStaffSo + 1
                            )
                            batterLog = "[$pitchInfoTag] 상대 타자 삼진 아웃! 결정구가 꽂혔습니다."
                            newLogs.add(MatchPlayLog("[$innTag] 🌪️ [$pitchInfoTag] 삼진 아웃 처리!", if (p.role == "pitcher") "hero-event" else ""))
                        } else {
                            if (isHeroAtPlate) h = h.copy(pa = h.pa + 1, ab = h.ab + 1, soBat = h.soBat + 1, lastResult = "삼진")
                            m = m.copy(
                                balls = 0, strikes = 0, outs = m.outs + 1,
                                oppPitcherOuts = m.oppPitcherOuts + 1, oppPitcherSo = m.oppPitcherSo + 1
                            )
                            batterLog = "[$pitchInfoTag] $activeName, 아쉬운 삼진 아웃."
                            newLogs.add(MatchPlayLog("[$innTag] [$pitchInfoTag] $activeName, ${if (whiff) "헛스윙" else "루킹"} 삼진 아웃."))
                        }
                        completePlateAppearance("삼진", "out")
                    } else {
                        m = m.copy(strikes = nextStrikes)
                    }
                }
            }
            else -> {
                val inPlayPower = if (!isPitchingHalf && p.role == "batter") pow else m.oppTeamOvr
                val inPlayContact = if (!isPitchingHalf && p.role == "batter") con else m.oppTeamOvr
                val inPlayLaunch = if (!isPitchingHalf && p.role == "batter") launchAngle else inPlayPower
                val inPlayVel = if (isPitchingHalf && p.role == "pitcher") vel else m.oppPitcherVel
                val inPlayMove = if (isPitchingHalf && p.role == "pitcher") mov else m.oppTeamOvr
                val inPlayStuff = if (isPitchingHalf && p.role == "pitcher") ((kStat + breaking) / 2) else m.oppTeamOvr
                val bbProfile = generateBattedBallProfile(
                    power = inPlayPower,
                    launchAngle = inPlayLaunch,
                    pitcherVel = inPlayVel,
                    pitcherMove = inPlayMove,
                    delivery = delivery,
                    random = random,
                    contact = inPlayContact,
                    pitcherStuff = inPlayStuff,
                    tiredPenalty = if (isPitchingHalf) fatiguePen else oppFatiguePen
                )
                val ballSpecTag = "${bbProfile.direction} ${bbProfile.ballType} (${bbProfile.exitVelocityKmh}km/h · ${bbProfile.distanceM}m)"
                val defHand = if (isPitchingHalf) hnd else m.oppTeamOvr
                val defRng = if (isPitchingHalf) rng else m.oppTeamOvr
                val defThr = if (isPitchingHalf) (eff["throwAcc"] ?: hnd) else m.oppTeamOvr
                val runSpd = if (!isPitchingHalf && p.role == "batter") spd else m.oppTeamOvr

                // 내 능력치 vs 상대 능력치 0.65~1.45배 보정 배율 적용 + 합계 1.0 정규화
                val inPlayHitMult: Double
                val inPlayHrMult: Double
                if (!isPitchingHalf && p.role == "batter") {
                    inPlayHitMult = computeMatchupMultiplier(
                        myStat = con * 0.64 + eye * 0.18 + reaction * 0.18,
                        oppStat = m.oppPitcherVel * 0.52 + m.oppTeamOvr * 0.48 - oppFatiguePen * 28.0,
                        scale = 60.0
                    )
                    inPlayHrMult = computeMatchupMultiplier(
                        myStat = pow * 0.72 + launchAngle * 0.28,
                        oppStat = m.oppPitcherVel * 0.50 + m.oppTeamOvr * 0.50 - oppFatiguePen * 24.0,
                        scale = 60.0
                    )
                } else if (isPitchingHalf && p.role == "pitcher") {
                    inPlayHitMult = computeMatchupMultiplier(
                        myStat = m.oppTeamOvr.toDouble(),
                        oppStat = (hitSup * 0.42 + mov * 0.30 + ctrl * 0.28) - fatiguePen * 28.0,
                        scale = 60.0
                    )
                    inPlayHrMult = computeMatchupMultiplier(
                        myStat = m.oppTeamOvr.toDouble(),
                        oppStat = (hrSup * 0.52 + vel * 0.26 + mov * 0.22) - fatiguePen * 24.0,
                        scale = 60.0
                    )
                } else {
                    val offStat = if (isPitchingHalf) m.oppTeamOvr.toDouble() else m.myTeamOvr.toDouble()
                    val defStat = if (isPitchingHalf) m.myTeamOvr.toDouble() else m.oppTeamOvr.toDouble()
                    inPlayHitMult = computeMatchupMultiplier(offStat, defStat, scale = 65.0)
                    inPlayHrMult = computeMatchupMultiplier(offStat, defStat, scale = 65.0)
                }
                val formFactor = (1.0 + (if (!isPitchingHalf) formBonus * 0.45 else -formBonus * 0.45)).coerceIn(0.85, 1.18)
                val inPlayProbs = normalizeInPlayOutcomeProbs(
                    hrRaw = (0.032 * delivery.hrMult * inPlayHrMult * formFactor) + manualBatHrAdd * 0.40,
                    hitRaw = (0.298 + delivery.hitQualityBonus * 0.70 - delivery.gbBonus * 0.14 + manualBatHitAdd * 0.65) * inPlayHitMult * formFactor,
                    outRaw = (1.0 - 0.032 - 0.298) / (0.85 + inPlayHitMult * 0.15)
                )
                val inPlayRoll = random.nextDouble()
                val isHrCandidate = inPlayRoll < inPlayProbs.hr
                val isHitCandidate = inPlayRoll < (inPlayProbs.hr + inPlayProbs.hit)

                val defense = resolveDefenseOnBattedBall(
                    profile = bbProfile,
                    isHitCandidate = isHitCandidate,
                    isHr = isHrCandidate,
                    defHandling = defHand,
                    defRange = defRng,
                    defThrow = defThr,
                    runnerSpeed = runSpd,
                    bases = m.bases,
                    outs = m.outs,
                    random = random
                )

                if (isHitCandidate && defense.kind != DefenseEventKind.WEB_GEM) {
                    val isHr = isHrCandidate
                    val nonHrBases = if (isHr) 4 else {
                        val effectivePow = if (!isPitchingHalf && p.role == "batter") pow else m.oppTeamOvr
                        val effectiveSpd = if (!isPitchingHalf && p.role == "batter") spd else m.myTeamOvr
                        val effectiveLaunch = if (!isPitchingHalf && p.role == "batter") launchAngle else effectivePow
                        val rawBases = rollNonHrHitBases(
                            pow = effectivePow,
                            spd = effectiveSpd,
                            launchAngle = effectiveLaunch,
                            isMistake = delivery.isMistake,
                            isCornerPaint = delivery.isCornerPaint,
                            doubleMult = delivery.doubleMult,
                            tripleMult = delivery.tripleMult,
                            random = random
                        )
                        if (defense.kind == DefenseEventKind.EXTRA_BASE && rawBases < 3) rawBases + 1 else rawBases
                    }
                    val stepCount = if (isHr) 4 else nonHrBases
                    val isDouble = stepCount == 2
                    val isTriple = stepCount == 3
                    val (nextBases, sc) = advanceBases(m.bases, stepCount, isWalk = false)
                    animType = when {
                        isHr -> "hr"
                        isTriple -> "triple"
                        else -> "hit"
                    }
                    soundCue = when {
                        isHr -> MatchSoundCue.HOME_RUN
                        sc > 0 -> MatchSoundCue.RUN_SCORED
                        else -> MatchSoundCue.BAT_CRACK
                    }
                    val tag = when {
                        isHr -> "홈런"
                        isTriple -> "3루타"
                        isDouble -> "2루타"
                        else -> "안타"
                    }
                    val extraNote = if (defense.kind == DefenseEventKind.EXTRA_BASE) " · ${defense.label}" else ""

                    if (isPitchingHalf) {
                        if (p.role == "pitcher") {
                            h = h.copy(ha = h.ha + 1, hra = h.hra + if (isHr) 1 else 0, er = h.er + sc)
                        }
                        m = m.copy(
                            balls = 0, strikes = 0, bases = nextBases,
                            oppHits = m.oppHits + 1, oppScore = m.oppScore + sc,
                            awayInnings = addInningRuns(m.awayInnings, m.inning, sc)
                        )
                        pitcherLog = if (isHr) "[$pitchInfoTag] 피홈런 허용 · $ballSpecTag" else "[$pitchInfoTag] $tag 허용 · $ballSpecTag$extraNote"
                        newLogs.add(MatchPlayLog("[$innTag] [$pitchInfoTag] 상대팀 ${if (isHr) "홈런포" else tag} · $ballSpecTag$extraNote${if (sc > 0) " (${sc}실점)" else ""}.", if (sc > 0) "score-event" else ""))
                    } else {
                        if (isHeroAtPlate) {
                            h = h.copy(
                                pa = h.pa + 1, ab = h.ab + 1, hits = h.hits + 1,
                                doubles = h.doubles + if (isDouble) 1 else 0,
                                triples = h.triples + if (isTriple) 1 else 0,
                                hr = h.hr + if (isHr) 1 else 0,
                                rbi = h.rbi + sc,
                                lastResult = if (isHr) "${sc}점 홈런!" else tag
                            )
                        }
                        m = m.copy(
                            balls = 0, strikes = 0, bases = nextBases,
                            myHits = m.myHits + 1, myScore = m.myScore + sc,
                            homeInnings = addInningRuns(m.homeInnings, m.inning, sc)
                        )
                        batterLog = when {
                            isHr -> "💥 [$pitchInfoTag] $activeName, 초대형 ${sc}점 홈런! $ballSpecTag"
                            isTriple -> "💨 [$pitchInfoTag] $activeName, 3루타! $ballSpecTag$extraNote${if (sc > 0) " (${sc}타점)" else ""}"
                            isDouble -> "⚡ [$pitchInfoTag] $activeName, 2루타! $ballSpecTag$extraNote${if (sc > 0) " (${sc}타점)" else ""}"
                            else -> "🔥 [$pitchInfoTag] $activeName, 안타! $ballSpecTag$extraNote${if (sc > 0) " (${sc}타점)" else ""}"
                        }
                        newLogs.add(MatchPlayLog("[$innTag] $batterLog", if (isHr || isTriple || sc > 0 || isHeroAtPlate) "hero-event" else ""))
                    }
                    completePlateAppearance(tag, if (isHr) "hr" else "hit")
                    if (!isPitchingHalf && isHeroAtPlate && stepCount in 1..2) {
                        val steal = resolveHeroStealAttempt(
                            heroName = p.name, spd = spd, reaction = reaction, oppTeamOvr = m.oppTeamOvr,
                            bases = m.bases, outs = m.outs, h = h, innTag = innTag,
                            myTodayBadges = m.myTodayBadges, newLogs = newLogs, random = random
                        )
                        h = steal.hero
                        m = m.copy(bases = steal.bases, outs = steal.outs, myTodayBadges = steal.badges)
                        steal.banner?.let { lastBanner = it }
                    }
                } else if (!isHitCandidate && defense.kind == DefenseEventKind.ERROR) {
                    val (nextBases, sc) = advanceBases(m.bases, 1, isWalk = true)
                    animType = "hit"
                    soundCue = MatchSoundCue.BAT_MISHIT
                    if (isPitchingHalf) {
                        m = m.copy(
                            balls = 0, strikes = 0, bases = nextBases,
                            myErrors = m.myErrors + 1,
                            oppScore = m.oppScore + sc,
                            awayInnings = addInningRuns(m.awayInnings, m.inning, sc)
                        )
                        pitcherLog = "[$pitchInfoTag] ${defense.label} · $ballSpecTag"
                        newLogs.add(MatchPlayLog("[$innTag] ${defense.label} ($ballSpecTag)"))
                    } else {
                        if (isHeroAtPlate) h = h.copy(pa = h.pa + 1, ab = h.ab + 1, lastResult = "실책 출루")
                        m = m.copy(
                            balls = 0, strikes = 0, bases = nextBases,
                            oppErrors = m.oppErrors + 1,
                            myScore = m.myScore + sc,
                            homeInnings = addInningRuns(m.homeInnings, m.inning, sc)
                        )
                        batterLog = "[$pitchInfoTag] $activeName, ${defense.label} · $ballSpecTag"
                        newLogs.add(MatchPlayLog("[$innTag] $activeName, ${defense.label} ($ballSpecTag)", if (isHeroAtPlate) "hero-event" else ""))
                    }
                    completePlateAppearance("실책", "bb")
                } else if (!isHitCandidate && defense.kind == DefenseEventKind.DOUBLE_PLAY) {
                    val nextBases = listOf(false, m.bases[1], m.bases[2])
                    val outsAdded = min(2, 3 - m.outs)
                    animType = "out"
                    soundCue = MatchSoundCue.OUT_CALL
                    if (isPitchingHalf) {
                        if (p.role == "pitcher") h = h.copy(ipOuts = h.ipOuts + outsAdded)
                        m = m.copy(balls = 0, strikes = 0, outs = m.outs + outsAdded, bases = nextBases, myStaffOuts = m.myStaffOuts + outsAdded)
                        pitcherLog = "[$pitchInfoTag] ${defense.label} · $ballSpecTag"
                        newLogs.add(MatchPlayLog("[$innTag] ${defense.label} ($ballSpecTag)", if (p.role == "pitcher") "hero-event" else ""))
                    } else {
                        if (isHeroAtPlate) h = h.copy(pa = h.pa + 1, ab = h.ab + 1, lastResult = "병살타")
                        m = m.copy(balls = 0, strikes = 0, outs = m.outs + outsAdded, bases = nextBases, oppPitcherOuts = m.oppPitcherOuts + outsAdded)
                        batterLog = "[$pitchInfoTag] $activeName, 아쉬운 ${defense.label} · $ballSpecTag"
                        newLogs.add(MatchPlayLog("[$innTag] $activeName, ${defense.label} ($ballSpecTag)"))
                    }
                    completePlateAppearance("병살", "out")
                } else {
                    val isWebGem = defense.kind == DefenseEventKind.WEB_GEM
                    animType = "out"
                    soundCue = if (isWebGem || random.nextBoolean()) MatchSoundCue.GLOVE_CATCH else MatchSoundCue.BAT_MISHIT
                    if (isPitchingHalf) {
                        if (p.role == "pitcher") h = h.copy(ipOuts = h.ipOuts + 1)
                        m = m.copy(balls = 0, strikes = 0, outs = m.outs + 1, myStaffOuts = m.myStaffOuts + 1)
                        pitcherLog = if (isWebGem) "[$pitchInfoTag] ${defense.label} · $ballSpecTag" else "[$pitchInfoTag] 범타 유도 · $ballSpecTag"
                        newLogs.add(MatchPlayLog("[$innTag] ${if (isWebGem) defense.label else "야수 정면 범타 아웃"} ($ballSpecTag)", if (isWebGem) "hero-event" else ""))
                    } else {
                        if (isHeroAtPlate) h = h.copy(pa = h.pa + 1, ab = h.ab + 1, lastResult = if (isWebGem) "호수비 아웃" else "범타")
                        m = m.copy(balls = 0, strikes = 0, outs = m.outs + 1, oppPitcherOuts = m.oppPitcherOuts + 1)
                        batterLog = if (isWebGem) "[$pitchInfoTag] $activeName, ${defense.label}에 잡힙니다. ($ballSpecTag)" else "[$pitchInfoTag] $activeName, 범타 아웃. ($ballSpecTag)"
                        newLogs.add(MatchPlayLog("[$innTag] $activeName, ${if (isWebGem) defense.label else "범타 아웃"} ($ballSpecTag)"))
                    }
                    completePlateAppearance(if (isWebGem) "호수비" else "아웃", "out")
                }
            }
        }

        if (m.outs >= 3) {
            soundCue = MatchSoundCue.INNING_CHANGE
            m = if (!m.isBottom) {
                m.copy(outs = 0, balls = 0, strikes = 0, bases = listOf(false, false, false), isBottom = true)
            } else {
                m.copy(outs = 0, balls = 0, strikes = 0, bases = listOf(false, false, false), isBottom = false, inning = m.inning + 1)
            }
        }

        val liveSkills = evaluateLiveTriggeredSkills(
            gameState = gameState,
            sim = m,
            delivery = delivery,
            isHeroInvolved = isHeroAtPlate || (isPitchingHalf && p.role == "pitcher")
        )
        return m.copy(
            hero = h,
            batterLog = batterLog,
            pitcherLog = pitcherLog,
            lastPitchType = delivery.pitchType,
            lastPitchCourse = delivery.courseLabel,
            lastPitchZoneIdx = delivery.zoneIdx,
            lastPitchSpeedKmh = delivery.speedKmh,
            lastPlayBanner = lastBanner,
            logs = newLogs.takeLast(80),
            ballAnimActive = animActive,
            ballAnimType = animType,
            lastSoundCue = soundCue,
            finished = isMatchComplete(m),
            activeTriggeredSkills = liveSkills
        )
    }

    /**
     * 타석 단위 정밀 시뮬레이션 (투수 vs 타자 능력치 + 구종·코스 매칭 기반 현실적 야구 분포)
     */
    fun stepMatchSimulation(
        gameState: GameState,
        sim: MatchSimState,
        random: Random = Random.Default
    ): MatchSimState {
        if (sim.finished) return sim
        if (isMatchComplete(sim)) {
            return sim.copy(finished = true, ballAnimActive = false, lastSoundCue = null)
        }

        val p = gameState.player
        var m = sim.copy(balls = 0, strikes = 0, manualBoost = null)
        var h = sim.hero
        val newLogs = sim.logs.toMutableList()
        var animActive = false
        var animType = "hit"
        var soundCue: MatchSoundCue? = null
        var batterLog = m.batterLog
        var pitcherLog = m.pitcherLog
        var lastBanner = m.lastPlayBanner

        val formBonus = computeFormBonus(gameState)
        val chemBonus = if (gameState.activePostseasonStage != null) ((gameState.teamChemistry - 70).coerceAtLeast(0) * 0.0025) else 0.0
        val teamDiff = ((m.myTeamOvr - m.oppTeamOvr) * 0.0025 + formBonus + chemBonus).coerceIn(-0.075, 0.085)
        val isTop = !m.isBottom
        val innTag = "${m.inning}회${if (isTop) "초" else "말"}"

        fun recordBatterResult(label: String, pillType: String, isHeroTurn: Boolean) {
            val activeName = if (isTop) {
                m.awayLineup.getOrNull(m.awayBatterIdx % max(1, m.awayLineup.size))?.name ?: "상대 타자"
            } else {
                if (isHeroTurn) p.name else m.homeLineup.getOrNull(m.homeBatterIdx % max(1, m.homeLineup.size))?.name ?: "팀 타자"
            }
            lastBanner = "$activeName: $label"
            m = m.copy(recentPills = prependPill(m.recentPills, "$innTag $label", pillType, 3))
            if (isTop) {
                val updated = updateLineupTag(m.awayLineup, m.awayBatterIdx, label)
                m = m.copy(awayLineup = updated, awayBatterIdx = (m.awayBatterIdx + 1) % max(1, updated.size))
            } else {
                val updated = updateLineupTag(m.homeLineup, m.homeBatterIdx, label)
                val nextBadges = if (isHeroTurn) appendHeroBadge(m.myTodayBadges, "$innTag $label", pillType) else m.myTodayBadges
                m = m.copy(homeLineup = updated, homeBatterIdx = (m.homeBatterIdx + 1) % max(1, updated.size), myTodayBadges = nextBadges)
            }
        }

        val eff = BaseballEngine.computeEffectiveStatsMap(gameState)
        var lastDelivery: PitchDelivery

        if (isTop) {
            val isHeroPitching = p.role == "pitcher" && h.stamina > 18f && h.pitches < 98 && m.inning <= 6
            if (isHeroPitching) {
                val pitchesThisAB = 3 + random.nextInt(4)
                val nextPitches = h.pitches + pitchesThisAB
                val stamLossMult = max(0.55f, 1f - ((eff["pitchStamina"] ?: 20) - 20) * 0.004f)
                val nextStam = max(0f, h.stamina - pitchesThisAB * 0.85f * stamLossMult)
                h = h.copy(pitches = nextPitches, stamina = nextStam)
                m = m.copy(myStaffPitches = m.myStaffPitches + pitchesThisAB)

                val pitStam = eff["pitchStamina"] ?: 55
                val tiredPenalty = max(
                    if (nextStam < 28f) 0.06 else 0.0,
                    getPitcherFatiguePenalty(nextPitches, pitStam) * 0.65
                )
                val heroPitches = gameState.pitches.map { it.name }
                lastDelivery = selectPitchDelivery(
                    pitcherVel = eff["velocity"] ?: 50,
                    pitcherCtrl = ((eff["control"] ?: 50) + (eff["pitchCtrl"] ?: (eff["control"] ?: 50))) / 2,
                    pitcherBreak = ((eff["movement"] ?: 50) + (eff["breaking"] ?: 50) + (eff["kRate"] ?: 50)) / 3,
                    pitchesKnown = heroPitches,
                    balls = random.nextInt(4),
                    strikes = random.nextInt(3),
                    tiredPenalty = tiredPenalty,
                    random = random
                )
                val probs = computePitcherMatchupProbs(
                    eff = eff,
                    oppTeamOvr = m.oppTeamOvr,
                    formBonus = formBonus,
                    tiredPenalty = tiredPenalty,
                    delivery = lastDelivery,
                    battingThrowing = p.battingThrowing
                )
                val kProb = probs.kProb
                val bbProb = probs.bbProb
                val hrProb = probs.hrProb
                val hitProb = probs.hitProb
                val pitchTag = "${lastDelivery.pitchType} ${lastDelivery.speedKmh}km/h · ${lastDelivery.courseLabel}"

                val r = random.nextDouble()
                when {
                    r < kProb -> {
                        h = h.copy(so = h.so + 1, ipOuts = h.ipOuts + 1)
                        m = m.copy(outs = m.outs + 1, myStaffOuts = m.myStaffOuts + 1, myStaffSo = m.myStaffSo + 1)
                        animActive = true; animType = "strike"; soundCue = MatchSoundCue.OUT_CALL
                        pitcherLog = "[$pitchTag] 결정구 삼진 아웃! (${nextPitches}구)"
                        newLogs.add(MatchPlayLog("[$innTag] ${p.name} [$pitchTag], 결정구로 삼진! (${nextPitches}구)", "hero-event"))
                        recordBatterResult("삼진", "out", false)
                    }
                    r < kProb + bbProb -> {
                        val (nextBases, scored) = advanceBases(m.bases, 1, isWalk = true)
                        h = h.copy(bb = h.bb + 1, er = h.er + scored)
                        m = m.copy(
                            bases = nextBases, oppWalks = m.oppWalks + 1,
                            oppScore = m.oppScore + scored,
                            awayInnings = addInningRuns(m.awayInnings, m.inning, scored)
                        )
                        soundCue = if (scored > 0) MatchSoundCue.RUN_SCORED else MatchSoundCue.MITT_POP
                        pitcherLog = "[$pitchTag] 풀카운트 끝 볼넷 허용${if (scored > 0) " (${scored}실점)" else ""}"
                        newLogs.add(MatchPlayLog("[$innTag] ${p.name} [$pitchTag], 볼넷 허용${if (scored > 0) " (밀어내기 ${scored}실점)" else ""}.", if (scored > 0) "score-event" else ""))
                        recordBatterResult("볼넷", "bb", false)
                    }
                    r < kProb + bbProb + hrProb -> {
                        val (nextBases, scored) = advanceBases(m.bases, 4, isWalk = false)
                        h = h.copy(ha = h.ha + 1, hra = h.hra + 1, er = h.er + scored)
                        m = m.copy(
                            bases = nextBases, oppHits = m.oppHits + 1,
                            oppScore = m.oppScore + scored,
                            awayInnings = addInningRuns(m.awayInnings, m.inning, scored)
                        )
                        animActive = true; animType = "hr"; soundCue = MatchSoundCue.HOME_RUN
                        pitcherLog = "[$pitchTag] 장타 피홈런 허용 (${scored}실점)"
                        newLogs.add(MatchPlayLog("[$innTag] 💥 ${p.name} [$pitchTag], 담장 넘어가는 피홈런 허용 (${scored}실점)", "score-event"))
                        recordBatterResult("홈런", "hr", false)
                    }
                    r < kProb + bbProb + hrProb + hitProb -> {
                        val bbProf = generateBattedBallProfile(
                            power = m.oppTeamOvr,
                            launchAngle = m.oppTeamOvr,
                            pitcherVel = eff["velocity"] ?: 50,
                            pitcherMove = eff["movement"] ?: 50,
                            delivery = lastDelivery,
                            random = random
                        )
                        val ballSpec = "${bbProf.direction} ${bbProf.ballType} (${bbProf.exitVelocityKmh}km/h · ${bbProf.distanceM}m)"
                        val defRes = resolveDefenseOnBattedBall(
                            profile = bbProf,
                            isHitCandidate = true,
                            isHr = false,
                            defHandling = eff["handling"] ?: 50,
                            defRange = eff["range"] ?: 50,
                            defThrow = eff["throwAcc"] ?: 50,
                            runnerSpeed = m.oppTeamOvr,
                            bases = m.bases,
                            outs = m.outs,
                            random = random
                        )
                        if (defRes.kind == DefenseEventKind.WEB_GEM) {
                            h = h.copy(ipOuts = h.ipOuts + 1)
                            m = m.copy(outs = m.outs + 1, myStaffOuts = m.myStaffOuts + 1)
                            animActive = true; animType = "out"; soundCue = MatchSoundCue.GLOVE_CATCH
                            pitcherLog = "[$pitchTag] ${defRes.label} · $ballSpec"
                            newLogs.add(MatchPlayLog("[$innTag] ${defRes.label} ($ballSpec)", "hero-event"))
                            recordBatterResult("호수비", "out", false)
                        } else {
                            val rawBases = rollNonHrHitBases(
                                pow = m.oppTeamOvr,
                                spd = m.oppTeamOvr,
                                launchAngle = m.oppTeamOvr,
                                isMistake = lastDelivery.isMistake,
                                isCornerPaint = lastDelivery.isCornerPaint,
                                doubleMult = lastDelivery.doubleMult,
                                tripleMult = lastDelivery.tripleMult,
                                random = random
                            )
                            val basesHit = if (defRes.kind == DefenseEventKind.EXTRA_BASE && rawBases < 3) rawBases + 1 else rawBases
                            val (nextBases, scored) = advanceBases(m.bases, basesHit, isWalk = false)
                            h = h.copy(ha = h.ha + 1, er = h.er + scored)
                            m = m.copy(
                                bases = nextBases, oppHits = m.oppHits + 1,
                                oppScore = m.oppScore + scored,
                                awayInnings = addInningRuns(m.awayInnings, m.inning, scored)
                            )
                            animActive = true; animType = if (basesHit == 3) "triple" else "hit"
                            soundCue = if (scored > 0) MatchSoundCue.RUN_SCORED else MatchSoundCue.BAT_CRACK
                            val tag = when (basesHit) { 3 -> "3루타"; 2 -> "2루타"; else -> "안타" }
                            val extraNote = if (defRes.kind == DefenseEventKind.EXTRA_BASE) " · ${defRes.label}" else ""
                            pitcherLog = "[$pitchTag] $tag 허용 · $ballSpec$extraNote"
                            newLogs.add(MatchPlayLog("[$innTag] ${p.name} [$pitchTag], $tag 허용 · $ballSpec$extraNote${if (scored > 0) " (${scored}실점)" else ""}.", if (scored > 0) "score-event" else ""))
                            recordBatterResult(tag, "hit", false)
                        }
                    }
                    else -> {
                        val bbProf = generateBattedBallProfile(
                            power = m.oppTeamOvr,
                            launchAngle = m.oppTeamOvr,
                            pitcherVel = eff["velocity"] ?: 50,
                            pitcherMove = eff["movement"] ?: 50,
                            delivery = lastDelivery,
                            random = random,
                            contact = m.oppTeamOvr,
                            pitcherStuff = ((eff["kRate"] ?: 50) + (eff["breaking"] ?: 50)) / 2,
                            tiredPenalty = tiredPenalty
                        )
                        val defRes = resolveDefenseOnBattedBall(
                            profile = bbProf,
                            isHitCandidate = false,
                            isHr = false,
                            defHandling = eff["handling"] ?: 50,
                            defRange = eff["range"] ?: 50,
                            defThrow = eff["throwAcc"] ?: 50,
                            runnerSpeed = m.oppTeamOvr,
                            bases = m.bases,
                            outs = m.outs,
                            random = random
                        )
                        when (defRes.kind) {
                            DefenseEventKind.ERROR -> {
                                val (nextBases, scored) = advanceBases(m.bases, 1, isWalk = true)
                                m = m.copy(
                                    bases = nextBases, myErrors = m.myErrors + 1,
                                    oppScore = m.oppScore + scored,
                                    awayInnings = addInningRuns(m.awayInnings, m.inning, scored)
                                )
                                animActive = true; animType = "hit"; soundCue = MatchSoundCue.BAT_MISHIT
                                pitcherLog = "[$pitchTag] ${defRes.label}"
                                newLogs.add(MatchPlayLog("[$innTag] ${p.name} [$pitchTag], ${defRes.label}"))
                                recordBatterResult("실책", "bb", false)
                            }
                            DefenseEventKind.DOUBLE_PLAY -> {
                                val outsAdded = min(2, 3 - m.outs)
                                h = h.copy(ipOuts = h.ipOuts + outsAdded)
                                m = m.copy(outs = m.outs + outsAdded, bases = listOf(false, m.bases[1], m.bases[2]), myStaffOuts = m.myStaffOuts + outsAdded)
                                animActive = true; animType = "out"; soundCue = MatchSoundCue.OUT_CALL
                                pitcherLog = "[$pitchTag] ${defRes.label}"
                                newLogs.add(MatchPlayLog("[$innTag] ${p.name} [$pitchTag], ${defRes.label}", "hero-event"))
                                recordBatterResult("병살", "out", false)
                            }
                            else -> {
                                h = h.copy(ipOuts = h.ipOuts + 1)
                                m = m.copy(outs = m.outs + 1, myStaffOuts = m.myStaffOuts + 1)
                                animActive = true; animType = "out"
                                soundCue = if (random.nextBoolean()) MatchSoundCue.BAT_MISHIT else MatchSoundCue.GLOVE_CATCH
                                pitcherLog = "[$pitchTag] 범타 유도 아웃 처리"
                                newLogs.add(MatchPlayLog("[$innTag] ${p.name} [$pitchTag], 내야 땅볼/외야 뜬공 범타 유도."))
                                recordBatterResult("아웃", "out", false)
                            }
                        }
                    }
                }
            } else {
                val aiPitches = 3 + random.nextInt(4)
                m = m.copy(myStaffPitches = m.myStaffPitches + aiPitches)
                lastDelivery = selectPitchDelivery(
                    pitcherVel = m.myTeamOvr,
                    pitcherCtrl = m.myTeamOvr,
                    pitcherBreak = m.myTeamOvr,
                    pitchesKnown = listOf("포심", "투심", "슬라이더", "커브", "체인지업"),
                    balls = random.nextInt(4),
                    strikes = random.nextInt(3),
                    tiredPenalty = getPitcherFatiguePenalty(m.myStaffPitches),
                    random = random
                )
                val oppVsMyMult = computeMatchupMultiplier(m.oppTeamOvr.toDouble(), m.myTeamOvr.toDouble(), scale = 60.0)
                val teamMult = (1.0 - teamDiff * 0.85).coerceIn(0.85, 1.15)
                val aiNorm = normalizeOutcomeProbs(
                    bbRaw = (0.084 + lastDelivery.ballTilt * 0.06) * oppVsMyMult * teamMult,
                    kRaw = (0.205 + lastDelivery.whiffBonus * 0.45) / oppVsMyMult / teamMult,
                    hrRaw = (0.023 * lastDelivery.hrMult) * oppVsMyMult * teamMult,
                    hitRaw = (0.218 + lastDelivery.hitQualityBonus * 0.35 - lastDelivery.gbBonus * 0.10) * oppVsMyMult * teamMult,
                    outRaw = (1.0 - 0.084 - 0.205 - 0.023 - 0.218) / (0.85 + oppVsMyMult * 0.15)
                )
                val aiBb = aiNorm.bb
                val aiHr = aiNorm.hr
                val aiHit = aiNorm.hit
                val aiK = aiNorm.k
                val r = random.nextDouble()
                when {
                    r < aiBb -> {
                        val (nextBases, scored) = advanceBases(m.bases, 1, isWalk = true)
                        m = m.copy(
                            bases = nextBases, oppWalks = m.oppWalks + 1,
                            oppScore = m.oppScore + scored,
                            awayInnings = addInningRuns(m.awayInnings, m.inning, scored)
                        )
                        recordBatterResult("볼넷", "bb", false)
                    }
                    r < aiBb + aiHr -> {
                        val (nextBases, scored) = advanceBases(m.bases, 4, isWalk = false)
                        m = m.copy(
                            bases = nextBases, oppHits = m.oppHits + 1,
                            oppScore = m.oppScore + scored,
                            awayInnings = addInningRuns(m.awayInnings, m.inning, scored)
                        )
                        newLogs.add(MatchPlayLog("[$innTag] 상대팀 홈런포 허용 (${scored}실점).", "score-event"))
                        recordBatterResult("홈런", "hr", false)
                    }
                    r < aiBb + aiHr + aiHit -> {
                        val bHit = rollNonHrHitBases(
                            pow = m.oppTeamOvr,
                            spd = m.oppTeamOvr,
                            launchAngle = m.oppTeamOvr,
                            isMistake = lastDelivery.isMistake,
                            isCornerPaint = lastDelivery.isCornerPaint,
                            random = random
                        )
                        val (nextBases, scored) = advanceBases(m.bases, bHit, isWalk = false)
                        m = m.copy(
                            bases = nextBases, oppHits = m.oppHits + 1,
                            oppScore = m.oppScore + scored,
                            awayInnings = addInningRuns(m.awayInnings, m.inning, scored)
                        )
                        val hitTag = when (bHit) { 3 -> "3루타"; 2 -> "2루타"; else -> "안타" }
                        if (scored > 0) newLogs.add(MatchPlayLog("[$innTag] 상대팀 적시 ${hitTag}로 ${scored}실점.", "score-event"))
                        recordBatterResult(hitTag, "hit", false)
                    }
                    else -> {
                        val isAiK = r < aiBb + aiHr + aiHit + aiK
                        m = m.copy(
                            outs = m.outs + 1,
                            myStaffOuts = m.myStaffOuts + 1,
                            myStaffSo = m.myStaffSo + if (isAiK) 1 else 0
                        )
                        pitcherLog = if (isAiK) "상대 타자 삼진 처리" else "상대 공격 범타 처리"
                        recordBatterResult(if (isAiK) "삼진" else "아웃", "out", false)
                    }
                }
            }

            if (m.outs >= 3) {
                soundCue = MatchSoundCue.INNING_CHANGE
                m = m.copy(outs = 0, balls = 0, strikes = 0, bases = listOf(false, false, false), isBottom = true)
            }
        } else {
            val oppAbPitches = 3 + random.nextInt(4)
            m = m.copy(oppPitcherPitches = m.oppPitcherPitches + oppAbPitches)
            val activeHomeBatter = m.homeLineup.getOrNull(m.homeBatterIdx % max(1, m.homeLineup.size))
            val isHeroBatting = p.role == "batter" && (activeHomeBatter?.isHero == true) && h.pa < 5

            lastDelivery = selectPitchDelivery(
                pitcherVel = m.oppPitcherVel,
                pitcherCtrl = m.oppPitcherCtrl,
                pitcherBreak = m.oppTeamOvr,
                pitchesKnown = listOf("포심", "투심", "슬라이더", "커브", "체인지업", "스플리터"),
                balls = random.nextInt(4),
                strikes = random.nextInt(3),
                tiredPenalty = getPitcherFatiguePenalty(m.oppPitcherPitches),
                isPitchingHalf = false,
                random = random
            )
            val pitchTag = "${lastDelivery.pitchType} ${lastDelivery.speedKmh}km/h · ${lastDelivery.courseLabel}"

            if (isHeroBatting) {
                val con = eff["contact"] ?: 20
                val pow = eff["power"] ?: 20
                val eye = eff["eye"] ?: 20
                val spd = eff["speed"] ?: 20
                val launch = eff["launchAngle"] ?: pow
                val hasRisp = m.bases[1] || m.bases[2]

                val reaction = eff["reaction"] ?: con
                val oppIsLefty = resolveOppPitcherIsLefty(m.oppTeam, m.oppPitcherPitches, m.inning, m.homeBatterIdx, random)
                val oppFatiguePen = getPitcherFatiguePenalty(m.oppPitcherPitches)
                val probs = computeBatterMatchupProbs(
                    eff = eff,
                    oppPitcherVel = m.oppPitcherVel,
                    oppPitcherCtrl = m.oppPitcherCtrl,
                    formBonus = formBonus,
                    hasRisp = hasRisp,
                    delivery = lastDelivery,
                    battingThrowing = p.battingThrowing,
                    oppPitcherIsLefty = oppIsLefty,
                    oppTiredPenalty = oppFatiguePen
                )
                val bbProb = probs.bbProb
                val hrProb = probs.hrProb
                val hitProb = probs.hitProb
                val kProb = probs.kProb

                val r = random.nextDouble()
                when {
                    r < bbProb -> {
                        val (nextBases, sc) = advanceBases(m.bases, 1, isWalk = true)
                        h = h.copy(pa = h.pa + 1, walks = h.walks + 1, rbi = h.rbi + sc, lastResult = "볼넷 출루")
                        m = m.copy(
                            bases = nextBases, myWalks = m.myWalks + 1,
                            myScore = m.myScore + sc,
                            homeInnings = addInningRuns(m.homeInnings, m.inning, sc)
                        )
                        soundCue = if (sc > 0) MatchSoundCue.RUN_SCORED else MatchSoundCue.MITT_POP
                        batterLog = "[$pitchTag] 볼넷 출루! 선구안($eye)으로 유인구를 골라냅니다."
                        newLogs.add(MatchPlayLog("[$innTag] 👀 ${p.name} [$pitchTag], 볼넷 출루!", "hero-event"))
                        recordBatterResult("볼넷", "bb", true)
                        val steal = resolveHeroStealAttempt(
                            heroName = p.name, spd = spd, reaction = reaction, oppTeamOvr = m.oppTeamOvr,
                            bases = m.bases, outs = m.outs, h = h, innTag = innTag,
                            myTodayBadges = m.myTodayBadges, newLogs = newLogs, random = random
                        )
                        h = steal.hero
                        m = m.copy(bases = steal.bases, outs = steal.outs, myTodayBadges = steal.badges)
                        steal.banner?.let { lastBanner = it }
                    }
                    r < bbProb + hrProb -> {
                        val (nextBases, sc) = advanceBases(m.bases, 4, isWalk = false)
                        h = h.copy(pa = h.pa + 1, ab = h.ab + 1, hits = h.hits + 1, hr = h.hr + 1, rbi = h.rbi + sc, lastResult = "${sc}점 홈런!")
                        m = m.copy(
                            bases = nextBases, myHits = m.myHits + 1,
                            myScore = m.myScore + sc,
                            homeInnings = addInningRuns(m.homeInnings, m.inning, sc)
                        )
                        animActive = true; animType = "hr"; soundCue = MatchSoundCue.HOME_RUN
                        batterLog = "🔥 [$pitchTag] 완벽한 스윙으로 ${sc}점 홈런!!"
                        newLogs.add(MatchPlayLog("[$innTag] 🔥 ${p.name} [$pitchTag], ${sc}점 홈런!!", "hero-event"))
                        recordBatterResult("홈런", "hr", true)
                    }
                    r < bbProb + hrProb + hitProb -> {
                        val bbProf = generateBattedBallProfile(
                            power = pow,
                            launchAngle = launch,
                            pitcherVel = m.oppPitcherVel,
                            pitcherMove = m.oppTeamOvr,
                            delivery = lastDelivery,
                            random = random,
                            contact = con,
                            pitcherStuff = m.oppPitcherVel,
                            tiredPenalty = oppFatiguePen
                        )
                        val ballSpec = "${bbProf.direction} ${bbProf.ballType} (${bbProf.exitVelocityKmh}km/h · ${bbProf.distanceM}m)"
                        val defRes = resolveDefenseOnBattedBall(
                            profile = bbProf,
                            isHitCandidate = true,
                            isHr = false,
                            defHandling = m.oppTeamOvr,
                            defRange = m.oppTeamOvr,
                            defThrow = m.oppTeamOvr,
                            runnerSpeed = spd,
                            bases = m.bases,
                            outs = m.outs,
                            random = random
                        )
                        if (defRes.kind == DefenseEventKind.WEB_GEM) {
                            h = h.copy(pa = h.pa + 1, ab = h.ab + 1, lastResult = "호수비 아웃")
                            m = m.copy(outs = m.outs + 1, oppPitcherOuts = m.oppPitcherOuts + 1)
                            animActive = true; animType = "out"; soundCue = MatchSoundCue.GLOVE_CATCH
                            batterLog = "[$pitchTag] ${defRes.label} ($ballSpec)"
                            newLogs.add(MatchPlayLog("[$innTag] ${p.name}, ${defRes.label} ($ballSpec)"))
                            recordBatterResult("호수비", "out", true)
                        } else {
                            val rawBases = rollNonHrHitBases(
                                pow = pow,
                                spd = spd,
                                launchAngle = launch,
                                isMistake = lastDelivery.isMistake,
                                isCornerPaint = lastDelivery.isCornerPaint,
                                doubleMult = lastDelivery.doubleMult,
                                tripleMult = lastDelivery.tripleMult,
                                random = random
                            )
                            val basesHit = if (defRes.kind == DefenseEventKind.EXTRA_BASE && rawBases < 3) rawBases + 1 else rawBases
                            val (nextBases, sc) = advanceBases(m.bases, basesHit, isWalk = false)
                            val tag = when (basesHit) { 3 -> "3루타"; 2 -> "2루타"; else -> "안타" }
                            val extraNote = if (defRes.kind == DefenseEventKind.EXTRA_BASE) " · ${defRes.label}" else ""
                            h = h.copy(
                                pa = h.pa + 1, ab = h.ab + 1, hits = h.hits + 1,
                                doubles = h.doubles + if (basesHit == 2) 1 else 0,
                                triples = h.triples + if (basesHit == 3) 1 else 0,
                                rbi = h.rbi + sc,
                                lastResult = tag
                            )
                            m = m.copy(
                                bases = nextBases, myHits = m.myHits + 1,
                                myScore = m.myScore + sc,
                                homeInnings = addInningRuns(m.homeInnings, m.inning, sc)
                            )
                            animActive = true; animType = if (basesHit == 3) "triple" else "hit"
                            soundCue = if (sc > 0) MatchSoundCue.RUN_SCORED else MatchSoundCue.BAT_CRACK
                            batterLog = "⚡ [$pitchTag] $tag! $ballSpec$extraNote${if (sc > 0) " (${sc}타점)" else ""}"
                            newLogs.add(MatchPlayLog("[$innTag] ⚡ ${p.name} [$pitchTag], $tag! $ballSpec$extraNote${if (sc > 0) " (${sc}타점)" else ""}", "hero-event"))
                            recordBatterResult(tag, "hit", true)
                            if (basesHit in 1..2) {
                                val steal = resolveHeroStealAttempt(
                                    heroName = p.name, spd = spd, reaction = reaction, oppTeamOvr = m.oppTeamOvr,
                                    bases = m.bases, outs = m.outs, h = h, innTag = innTag,
                                    myTodayBadges = m.myTodayBadges, newLogs = newLogs, random = random
                                )
                                h = steal.hero
                                m = m.copy(bases = steal.bases, outs = steal.outs, myTodayBadges = steal.badges)
                                steal.banner?.let { lastBanner = it }
                            }
                        }
                    }
                    else -> {
                        val isK = r < bbProb + hrProb + hitProb + kProb
                        if (isK) {
                            h = h.copy(pa = h.pa + 1, ab = h.ab + 1, soBat = h.soBat + 1, lastResult = "삼진")
                            m = m.copy(outs = m.outs + 1, oppPitcherOuts = m.oppPitcherOuts + 1, oppPitcherSo = m.oppPitcherSo + 1)
                            animActive = true; animType = "strike"; soundCue = MatchSoundCue.OUT_CALL
                            batterLog = "[$pitchTag] 아쉽게 삼진으로 물러납니다."
                            newLogs.add(MatchPlayLog("[$innTag] ${p.name} [$pitchTag], 삼진 아웃."))
                            recordBatterResult("삼진", "out", true)
                        } else {
                            val bbProf = generateBattedBallProfile(
                                power = pow,
                                launchAngle = launch,
                                pitcherVel = m.oppPitcherVel,
                                pitcherMove = m.oppTeamOvr,
                                delivery = lastDelivery,
                                random = random,
                                contact = con,
                                pitcherStuff = m.oppPitcherVel,
                                tiredPenalty = oppFatiguePen
                            )
                            val defRes = resolveDefenseOnBattedBall(
                                profile = bbProf,
                                isHitCandidate = false,
                                isHr = false,
                                defHandling = m.oppTeamOvr,
                                defRange = m.oppTeamOvr,
                                defThrow = m.oppTeamOvr,
                                runnerSpeed = spd,
                                bases = m.bases,
                                outs = m.outs,
                                random = random
                            )
                            when (defRes.kind) {
                                DefenseEventKind.ERROR -> {
                                    val (nextBases, sc) = advanceBases(m.bases, 1, isWalk = true)
                                    h = h.copy(pa = h.pa + 1, ab = h.ab + 1, lastResult = "실책 출루")
                                    m = m.copy(
                                        bases = nextBases, oppErrors = m.oppErrors + 1,
                                        myScore = m.myScore + sc,
                                        homeInnings = addInningRuns(m.homeInnings, m.inning, sc)
                                    )
                                    animActive = true; animType = "hit"; soundCue = MatchSoundCue.BAT_MISHIT
                                    batterLog = "[$pitchTag] ${defRes.label}"
                                    newLogs.add(MatchPlayLog("[$innTag] ${p.name} [$pitchTag], ${defRes.label}", "hero-event"))
                                    recordBatterResult("실책", "bb", true)
                                }
                                DefenseEventKind.DOUBLE_PLAY -> {
                                    val outsAdded = min(2, 3 - m.outs)
                                    h = h.copy(pa = h.pa + 1, ab = h.ab + 1, lastResult = "병살타")
                                    m = m.copy(outs = m.outs + outsAdded, bases = listOf(false, m.bases[1], m.bases[2]), oppPitcherOuts = m.oppPitcherOuts + outsAdded)
                                    animActive = true; animType = "out"; soundCue = MatchSoundCue.OUT_CALL
                                    batterLog = "[$pitchTag] 아쉬운 ${defRes.label}"
                                    newLogs.add(MatchPlayLog("[$innTag] ${p.name} [$pitchTag], ${defRes.label}"))
                                    recordBatterResult("병살", "out", true)
                                }
                                else -> {
                                    h = h.copy(pa = h.pa + 1, ab = h.ab + 1, lastResult = "범타")
                                    m = m.copy(outs = m.outs + 1, oppPitcherOuts = m.oppPitcherOuts + 1)
                                    animActive = true; animType = "out"; soundCue = MatchSoundCue.BAT_MISHIT
                                    batterLog = "[$pitchTag] 아쉽게 범타로 물러납니다."
                                    newLogs.add(MatchPlayLog("[$innTag] ${p.name} [$pitchTag], 범타 아웃."))
                                    recordBatterResult("범타", "out", true)
                                }
                            }
                        }
                    }
                }
            } else {
                val myVsOppMult = computeMatchupMultiplier(m.myTeamOvr.toDouble(), m.oppTeamOvr.toDouble(), scale = 60.0)
                val teamMult = (1.0 + teamDiff * 0.85).coerceIn(0.85, 1.15)
                val aiNorm = normalizeOutcomeProbs(
                    bbRaw = (0.084 + lastDelivery.ballTilt * 0.06) * myVsOppMult * teamMult,
                    kRaw = (0.205 + lastDelivery.whiffBonus * 0.45) / myVsOppMult / teamMult,
                    hrRaw = (0.023 * lastDelivery.hrMult) * myVsOppMult * teamMult,
                    hitRaw = (0.218 + lastDelivery.hitQualityBonus * 0.35 - lastDelivery.gbBonus * 0.10) * myVsOppMult * teamMult,
                    outRaw = (1.0 - 0.084 - 0.205 - 0.023 - 0.218) / (0.85 + myVsOppMult * 0.15)
                )
                val aiBb = aiNorm.bb
                val aiHr = aiNorm.hr
                val aiHit = aiNorm.hit
                val aiK = aiNorm.k
                val r = random.nextDouble()
                when {
                    r < aiBb -> {
                        val (nextBases, sc) = advanceBases(m.bases, 1, isWalk = true)
                        m = m.copy(
                            bases = nextBases, myWalks = m.myWalks + 1,
                            myScore = m.myScore + sc,
                            homeInnings = addInningRuns(m.homeInnings, m.inning, sc)
                        )
                        recordBatterResult("볼넷", "bb", false)
                    }
                    r < aiBb + aiHr -> {
                        val (nextBases, sc) = advanceBases(m.bases, 4, isWalk = false)
                        m = m.copy(
                            bases = nextBases, myHits = m.myHits + 1,
                            myScore = m.myScore + sc,
                            homeInnings = addInningRuns(m.homeInnings, m.inning, sc)
                        )
                        soundCue = MatchSoundCue.HOME_RUN
                        newLogs.add(MatchPlayLog("[$innTag] ${m.myTeam} 홈런포 가동! (${sc}득점)", "score-event"))
                        recordBatterResult("홈런", "hr", false)
                    }
                    r < aiBb + aiHr + aiHit -> {
                        val bHit = rollNonHrHitBases(
                            pow = m.myTeamOvr,
                            spd = m.myTeamOvr,
                            launchAngle = m.myTeamOvr,
                            isMistake = lastDelivery.isMistake,
                            isCornerPaint = lastDelivery.isCornerPaint,
                            random = random
                        )
                        val (nextBases, sc) = advanceBases(m.bases, bHit, isWalk = false)
                        m = m.copy(
                            bases = nextBases, myHits = m.myHits + 1,
                            myScore = m.myScore + sc,
                            homeInnings = addInningRuns(m.homeInnings, m.inning, sc)
                        )
                        val hitTag = when (bHit) { 3 -> "3루타"; 2 -> "2루타"; else -> "안타" }
                        if (sc > 0) {
                            soundCue = MatchSoundCue.RUN_SCORED
                            newLogs.add(MatchPlayLog("[$innTag] ${m.myTeam} 적시 ${hitTag}로 ${sc}득점!", "score-event"))
                        }
                        recordBatterResult(hitTag, "hit", false)
                    }
                    else -> {
                        val isOppK = r < aiBb + aiHr + aiHit + aiK
                        m = m.copy(
                            outs = m.outs + 1,
                            oppPitcherOuts = m.oppPitcherOuts + 1,
                            oppPitcherSo = m.oppPitcherSo + if (isOppK) 1 else 0
                        )
                        soundCue = if (isOppK) MatchSoundCue.OUT_CALL else MatchSoundCue.GLOVE_CATCH
                        recordBatterResult(if (isOppK) "삼진" else "아웃", "out", false)
                    }
                }
            }

            if (m.outs >= 3) {
                soundCue = MatchSoundCue.INNING_CHANGE
                m = m.copy(outs = 0, balls = 0, strikes = 0, bases = listOf(false, false, false), isBottom = false, inning = m.inning + 1)
            }
        }

        val liveSkills = evaluateLiveTriggeredSkills(
            gameState = gameState,
            sim = m,
            delivery = lastDelivery,
            isHeroInvolved = (!isTop && p.role == "batter") || (isTop && p.role == "pitcher")
        )
        return m.copy(
            hero = h,
            batterLog = batterLog,
            pitcherLog = pitcherLog,
            lastPitchType = lastDelivery.pitchType,
            lastPitchCourse = lastDelivery.courseLabel,
            lastPitchZoneIdx = lastDelivery.zoneIdx,
            lastPitchSpeedKmh = lastDelivery.speedKmh,
            lastPlayBanner = lastBanner,
            logs = newLogs.takeLast(80),
            ballAnimActive = animActive,
            ballAnimType = animType,
            lastSoundCue = soundCue,
            finished = isMatchComplete(m),
            activeTriggeredSkills = liveSkills
        )
    }

    private fun isMatchComplete(m: MatchSimState): Boolean =
        (m.inning >= 9 && m.isBottom && m.myScore > m.oppScore) ||
            (m.inning > 9 && !m.isBottom && m.myScore != m.oppScore) ||
            m.inning > 12

    fun advanceBases(bases: List<Boolean>, steps: Int, isWalk: Boolean = false): Pair<List<Boolean>, Int> {
        if (steps == 4) {
            val runs = 1 + (if (bases[0]) 1 else 0) + (if (bases[1]) 1 else 0) + (if (bases[2]) 1 else 0)
            return listOf(false, false, false) to runs
        }
        if (isWalk) {
            val b0 = bases[0]
            var b1 = bases[1]
            var b2 = bases[2]
            var runs = 0
            if (b0 && b1 && b2) {
                runs = 1
            } else if (b0 && b1) {
                b2 = true
            } else if (b0) {
                b1 = true
            }
            return listOf(true, b1, b2) to runs
        }
        var b1 = bases[0]
        var b2 = bases[1]
        var b3 = bases[2]
        var runs = 0
        for (step in 0 until steps) {
            if (b3) runs++
            b3 = b2
            b2 = b1
            b1 = (step == 0)
        }
        return listOf(b1, b2, b3) to runs
    }

    fun finalizeMatch(
        state: GameState,
        sim: MatchSimState,
        random: Random = Random.Default
    ): Pair<GameState, MatchSimState> {
        val p = state.player
        val h = sim.hero
        val isWin = sim.myScore > sim.oppScore
        val isDraw = sim.myScore == sim.oppScore
        val stolenBase = if (p.role == "batter") h.sb else 0
        val estimatedRuns = if (p.role == "batter") {
            h.hr + if (sim.myScore > h.hr && (h.hits - h.hr + h.walks) > 0) {
                min(sim.myScore - h.hr, max(0, (h.hits - h.hr + h.walks) / 2))
            } else 0
        } else 0
        val earnedHold = if (p.role == "pitcher" && !isWin && !isDraw && state.pitchingRole == "RP" && h.ipOuts >= 3 && h.er <= 1) 1 else 0
        val runsAllowedToday = if (p.role == "pitcher") h.er + (if (h.er > 0 && random.nextDouble() < 0.25) 1 else 0) else 0
        val hbpToday = if (p.role == "pitcher" && h.ipOuts >= 6 && random.nextDouble() < 0.15) 1 else 0

        fun accumulate(st: PlayerSeasonStats): PlayerSeasonStats {
            return if (p.role == "batter") {
                st.copy(
                    games = st.games + 1, pa = st.pa + h.pa, ab = st.ab + h.ab,
                    hits = st.hits + h.hits, doubles = st.doubles + h.doubles,
                    triples = st.triples + h.triples,
                    hr = st.hr + h.hr, rbi = st.rbi + h.rbi,
                    runs = st.runs + estimatedRuns,
                    bb = st.bb + h.walks, soBat = st.soBat + h.soBat,
                    sb = st.sb + stolenBase
                )
            } else {
                st.copy(
                    games = st.games + 1, ipOuts = st.ipOuts + h.ipOuts,
                    soPit = st.soPit + h.so, bbPit = st.bbPit + h.bb,
                    hbpPit = st.hbpPit + hbpToday,
                    ha = st.ha + h.ha, hra = st.hra + h.hra, er = st.er + h.er,
                    runsAllowed = st.runsAllowed + runsAllowedToday,
                    pitchesThrown = st.pitchesThrown + h.pitches,
                    wins = st.wins + if (isWin && h.ipOuts >= 15 && h.er <= 3) 1 else 0,
                    losses = st.losses + if (!isWin && !isDraw && h.er >= 3) 1 else 0,
                    holds = st.holds + earnedHold
                )
            }
        }

        val summaryStr = if (p.role == "batter") {
            val parts = mutableListOf<String>()
            if (h.ab > 0) parts += "${h.ab}타수"
            if (h.hits > 0) parts += "${h.hits}안타"
            if (h.doubles > 0) parts += "2루타 ${h.doubles}"
            if (h.triples > 0) parts += "3루타 ${h.triples}"
            if (h.hr > 0) parts += "${h.hr}홈런"
            if (h.rbi > 0) parts += "${h.rbi}타점"
            if (h.walks > 0) parts += "${h.walks}볼넷"
            if (h.sb > 0) parts += "${h.sb}도루"
            if (parts.isEmpty()) "출전 대기" else parts.joinToString(" ")
        } else {
            val parts = mutableListOf<String>()
            if (h.ipOuts > 0) parts += "${h.ipOuts / 3}.${h.ipOuts % 3}이닝"
            if (isWin && h.ipOuts >= 15 && h.er <= 3) parts += "승리"
            if (!isWin && !isDraw && h.er >= 3) parts += "패배"
            if (earnedHold > 0) parts += "홀드"
            if (h.so > 0) parts += "${h.so}탈삼진"
            if (h.bb > 0) parts += "${h.bb}볼넷"
            if (h.ha > 0) parts += "${h.ha}피안타"
            if (h.hra > 0) parts += "${h.hra}피홈런"
            if (h.er > 0) parts += "${h.er}자책"
            if (parts.isEmpty()) "등판 대기" else parts.joinToString(" ")
        }

        val resLabel = when {
            isWin -> "승 (${sim.myScore}:${sim.oppScore})"
            isDraw -> "무 (${sim.myScore}:${sim.oppScore})"
            else -> "패 (${sim.myScore}:${sim.oppScore})"
        }

        val dateStr = "${state.date.month}/${state.date.day}"
        val logEntry = GameLogEntry(date = dateStr, opponent = sim.oppTeam, result = resLabel, summary = summaryStr)

        val rawPerf = if (p.role == "batter") {
            3 + h.hits * 3 + h.doubles + h.triples * 3 + h.hr * 6 + h.rbi * 2 + h.walks
        } else {
            3 + h.ipOuts + h.so * 2 - h.er * 2
        }
        val perfExp = max(2, rawPerf)

        val targetKeys = if (p.role == "batter") {
            listOf("contact", "power", "eye", "clutch", "momentum")
        } else {
            listOf("velocity", "control", "kRate", "movement", "pitchStamina")
        }

        val preMatchOvr = BaseballEngine.calculateOVR(state)
        val workingStats = state.stats.toMutableMap()
        val workingExp = state.statExp.toMutableMap()
        val raised = mutableListOf<String>()
        targetKeys.forEach { k ->
            if (BaseballEngine.applyStatExp(workingStats, workingExp, k, perfExp)) {
                raised.add(GameCatalog.getStatKoreanName(k))
            }
        }

        val wasIntl = state.activeIntlEvent != null
        val wasPostseason = if (!wasIntl) state.activePostseasonStage else null
        val fandomTier = BaseballEngine.getFandomTierInfo(state.fans)
        val gearLv = BaseballEngine.getInvestmentLevel(state, "gear")
        var matchPay = fandomTier.sponsorBonus + (gearLv * 20_000L)
        if (p.leagueIdx >= 3) {
            val basePay = if (isWin) 120_000L else 50_000L
            val bonusPct = BaseballEngine.getIncomeMultiplierPct(state)
            matchPay += (basePay * (1.0 + bonusPct / 100.0)).roundToInt().toLong()
        }
        if (wasIntl) {
            matchPay += if (isWin) 300_000L else 100_000L
        }
        if (wasPostseason != null && isWin && p.leagueIdx >= 3) {
            matchPay += 1_000_000L
        }

        // 실시간 경기 성적 + 오버롤 성장 + 대회/팬 반응 -> 동기부여 & 컨디션 양방향 피드백
        val strongPerf = if (p.role == "batter") h.hits >= 2 || h.hr >= 1 else h.so >= 5 || (h.ipOuts >= 15 && h.er <= 2)
        val weakPerf = if (p.role == "batter") (h.ab >= 3 && h.hits == 0 && h.walks == 0) else (h.er >= 4 || (h.ipOuts < 9 && h.er >= 2))
        var motDelta = (if (isWin) 5 else if (isDraw) 1 else -5) + when {
            strongPerf -> 6
            weakPerf -> -7
            else -> 0
        }
        if (wasPostseason != null && isWin) motDelta += 5
        if (wasIntl && isWin) motDelta += 4
        if (raised.isNotEmpty()) motDelta += 2

        var condDelta = (if (isWin) 1 else if (isDraw) 0 else -4) + when {
            strongPerf -> 3
            weakPerf -> -5
            else -> -1
        }
        var nextMot = (state.resources.motivation + motDelta).coerceIn(12, 100)
        var nextCond = (state.resources.condition + condDelta).coerceIn(15, 100)

        val nextFamePoints = p.famePoints + (if (isWin) 4 else 1) + (if (wasIntl) 5 else 0) + (if (wasPostseason != null && isWin) 12 else 0)
        val nextFameRank = computeFameRank(nextFamePoints)

        val nextGoldMedals = state.goldMedals + if (wasIntl && isWin) 1 else 0
        val nextTitles = state.titles.toMutableList()

        val track = GameCatalog.resolveWorldLeagueTrack(state)
        val effectiveTeams = track.teams.ifEmpty { GameCatalog.LEAGUES.getOrElse(p.leagueIdx) { GameCatalog.LEAGUES[0] }.teams }
        val otherTeams = effectiveTeams.filter { it != p.team }
        val nextClubOpp = if (otherTeams.isNotEmpty()) otherTeams[random.nextInt(otherTeams.size)] else p.team

        val currentStandings = if (state.teamStandings.isEmpty()) {
            BaseballEngine.buildInitialStandingsForTeams(effectiveTeams, p.team)
        } else state.teamStandings
        val updatedStandings = if (wasIntl) {
            currentStandings
        } else {
            currentStandings.map { ts ->
                when {
                    isDraw && (ts.teamName == sim.myTeam || ts.teamName == sim.oppTeam) -> ts
                    ts.teamName == sim.myTeam -> ts.copy(wins = ts.wins + if (isWin) 1 else 0, losses = ts.losses + if (!isWin) 1 else 0)
                    ts.teamName == sim.oppTeam -> ts.copy(wins = ts.wins + if (!isWin) 1 else 0, losses = ts.losses + if (isWin) 1 else 0)
                    else -> {
                        val aiWon = random.nextBoolean()
                        ts.copy(wins = ts.wins + if (aiWon) 1 else 0, losses = ts.losses + if (!aiWon) 1 else 0)
                    }
                }
            }.sortedByDescending { it.wins.toDouble() / max(1, it.wins + it.losses) }
        }

        val updatedSeason = accumulate(state.seasonStats).let { it.copy(moneyEarned = it.moneyEarned + matchPay) }
        val updatedCareer = accumulate(state.careerStats).let { it.copy(moneyEarned = it.moneyEarned + matchPay) }

        val updatedOvr = BaseballEngine.calculateOVR(state.copy(stats = workingStats))
        var nextIntlEvent: String? = null
        var nextPostseasonStage: String? = if (wasIntl) state.activePostseasonStage else null
        var nextSeasonCompletedYear: Int? = state.seasonCompletedYear
        val tournamentConfig = GameCatalog.getLeagueTournamentConfig(track.id)
        val newsList = state.newsArchive.toMutableList()
        val resultWord = when {
            isWin -> "짜릿한 승리!"
            isDraw -> "치열한 무승부!"
            else -> "아쉬운 패배"
        }
        val matchTitle = "${sim.myTeam}, ${sim.oppTeam}전 ${sim.myScore}:${sim.oppScore} $resultWord"
        val matchArticle = NewsArticle(
            category = when {
                wasIntl -> "국제대회"
                wasPostseason != null -> "포스트시즌"
                else -> "경기 결과"
            },
            title = matchTitle,
            body = "${sim.leagueName}에서 ${p.name} 선수는 [$summaryStr] 성적으로 활약하며 경기 경험치 +$perfExp EXP${if (matchPay > 0L) " 및 수당 ${GameCatalog.formatNumber(matchPay)}원" else ""}을 기록했습니다.",
            dateStr = dateStr
        )
        newsList.add(0, matchArticle)

        if (wasPostseason != null) {
            val safeStageLabel = if (wasPostseason == "월드시리즈" && !GameCatalog.isWorldSeriesEligible(state)) {
                tournamentConfig.championshipStage
            } else wasPostseason
            if (isWin) {
                val advancedStage = tournamentConfig.nextStageAfter(safeStageLabel)
                    ?.takeUnless { it == "월드시리즈" && !GameCatalog.isWorldSeriesEligible(state) }
                if (advancedStage != null) {
                    nextPostseasonStage = advancedStage
                    newsList.add(
                        0,
                        NewsArticle(
                            category = "포스트시즌",
                            title = "🔥 [$safeStageLabel 돌파!] ${p.team}, 대망의 $advancedStage 진출!",
                            body = "${p.team}이(가) $safeStageLabel 승리를 거두며 다음 라운드($advancedStage)로 진출했습니다!",
                            dateStr = dateStr
                        )
                    )
                } else {
                    nextTitles.add("${state.date.year} $safeStageLabel 우승 · MVP")
                    nextSeasonCompletedYear = state.date.year
                    newsList.add(
                        0,
                        NewsArticle(
                            category = "포스트시즌",
                            title = "🏆 [$safeStageLabel 우승] ${p.team} 정상 등극 · ${p.name} MVP 수상!",
                            body = "${p.team}이(가) 대망의 $safeStageLabel 무대를 제패했습니다! ${p.name} 선수는 시리즈 MVP 영예와 함께 명예의 전당 포인트 +1점을 획득했습니다.",
                            dateStr = dateStr
                        )
                    )
                }
            } else {
                nextSeasonCompletedYear = state.date.year
                newsList.add(
                    0,
                    NewsArticle(
                        category = "포스트시즌",
                        title = "🔥 [$safeStageLabel 종료] ${p.team}, 치열한 승부 끝 시즌 마감",
                        body = "${p.team}의 $safeStageLabel 도전이 막을 내렸습니다. 스토브리그(${tournamentConfig.offseasonStartMonth}월 개방) 및 다음 시즌을 준비합니다.",
                        dateStr = dateStr
                    )
                )
            }
        }

        if (!wasIntl) {
            val gamesDone = updatedSeason.games
            if (p.leagueIdx <= 2 && gamesDone == 6 && (updatedOvr >= 32 || updatedSeason.hits >= 4 || updatedSeason.wins >= 1 || updatedSeason.soPit >= 6)) {
                nextIntlEvent = "WBSC U-18 야구월드컵"
                newsList.add(
                    0,
                    NewsArticle(
                        category = "국가대표",
                        title = "🇰🇷 [청소년 대표 소집] ${p.name}, U-18 야구월드컵 발탁!",
                        body = "고교야구 무대에서의 눈부신 활약에 힘입어 대한민국 U-18 청소년 야구 대표팀에 최종 선발되었습니다. 다음 경기는 태극마크를 달고 국제대회로 치러집니다.",
                        dateStr = dateStr
                    )
                )
            } else if (p.leagueIdx >= 3 && (gamesDone == 8 || gamesDone == 16) && (updatedOvr >= 52 || updatedSeason.hits >= 8 || updatedSeason.wins >= 2)) {
                nextIntlEvent = when {
                    p.age <= 24 -> "아시아 프로야구 챔피언십 (APBC)"
                    gamesDone == 8 -> "아시안게임 야구 대표팀"
                    else -> "WBSC 프리미어12 & WBC"
                }
                newsList.add(
                    0,
                    NewsArticle(
                        category = "국가대표",
                        title = "🇰🇷 [국가대표 소집] ${p.name}, $nextIntlEvent 합류!",
                        body = "리그 최상위권 퍼포먼스를 인정받아 대한민국 성인 야구 국가대표팀 명단에 발탁되었습니다!",
                        dateStr = dateStr
                    )
                )
            } else if (wasPostseason == null && nextPostseasonStage == null && nextSeasonCompletedYear != state.date.year) {
                if (gamesDone >= tournamentConfig.regularGames) {
                    val standingIdx = updatedStandings.indexOfFirst { it.teamName == p.team }
                    val teamRank = if (standingIdx >= 0) standingIdx + 1 else 1
                    if (teamRank <= tournamentConfig.topRankCut) {
                        val candidateStage = tournamentConfig.stageForSeed(teamRank)
                        val triggeredStage = if (candidateStage == "월드시리즈" && !GameCatalog.isWorldSeriesEligible(state)) {
                            tournamentConfig.championshipStage
                        } else candidateStage
                        nextPostseasonStage = triggeredStage
                        newsList.add(
                            0,
                            NewsArticle(
                                category = "포스트시즌",
                                title = "🔥 [포스트시즌 진출] ${p.team} (정규 ${teamRank}위), ${tournamentConfig.postseasonMonth}월 $triggeredStage 돌입!",
                                body = "정규시즌 ${teamRank}위 상위권 자격으로 ${p.team}이(가) ${tournamentConfig.postseasonMonth}월 $triggeredStage 단기전 우승에 도전합니다!",
                                dateStr = dateStr
                            )
                        )
                    } else {
                        nextSeasonCompletedYear = state.date.year
                        newsList.add(
                            0,
                            NewsArticle(
                                category = "정규시즌 종료",
                                title = "📊 [정규시즌 종료] ${p.team}, 리그 ${teamRank}위로 시즌 마감",
                                body = "포스트시즌 진출권(${tournamentConfig.topRankCut}위 이내) 진입에 아쉽게 실패하며 정규 일정을 마감했습니다. (${tournamentConfig.offseasonStartMonth}월 드래프트·FA 개방)",
                                dateStr = dateStr
                            )
                        )
                    }
                }
            }
        }

        val nextOpp = if (nextIntlEvent != null) {
            listOf("일본 대표팀", "미국 대표팀", "대만 대표팀").random(random)
        } else {
            nextClubOpp
        }
        val nextDateNote = when {
            nextIntlEvent != null -> "${state.date.month}/${min(30, state.date.day + 6)} · 🇰🇷 $nextIntlEvent"
            nextPostseasonStage != null -> "${max(state.date.month, tournamentConfig.postseasonMonth)}월 일정 · 🏆 $nextPostseasonStage"
            nextSeasonCompletedYear == state.date.year && state.pendingContract != null ->
                "${state.date.month}/${min(30, state.date.day + 6)} · ✍️ ${state.pendingContract.effectiveYear}년 ${state.pendingContract.team} 합류 대기"
            nextSeasonCompletedYear == state.date.year ->
                "${tournamentConfig.offseasonStartMonth}월 비시즌 · 드래프트·이적 대기"
            else -> "${state.date.month}/${min(30, state.date.day + 6)} · 정규전"
        }
        val latestHeadline = newsList.firstOrNull()?.title ?: matchTitle

        val fanDelta = BaseballEngine.calcRealisticFanGain(
            leagueIdx = p.leagueIdx,
            isFutures = state.isFuturesLeague,
            hits = if (p.role == "batter") h.hits else 0,
            hr = if (p.role == "batter") h.hr else 0,
            rbi = if (p.role == "batter") h.rbi else 0,
            so = if (p.role == "pitcher") h.so else 0,
            isChamp = wasPostseason != null && isWin,
            isIntl = wasIntl
        )

        val isAmateur = BaseballEngine.isAmateurLeague(state)
        var nextPlayerProfile = p
        var nextWorldLeagueId = p.worldLeagueId
        var nextLeagueIdx = p.leagueIdx
        var nextFutures = if (isAmateur) false else state.isFuturesLeague
        var nextSlump = if (isAmateur) 0 else state.slumpScore
        var nextOrder = state.battingOrder.coerceIn(1, 9)
        var nextStandingsAfterMove = updatedStandings
        var nextClubOppAfterMove = nextClubOpp
        val leagueAvg = BaseballEngine.getLeagueAverageOvr(state)
        val leagueLabel = GameCatalog.resolveWorldLeagueTrack(state).fullName

        val isMlbOrgTrack = track.id in setOf("us_pro", "us_aaa", "us_aa")
        var didTierMove = false
        if (isMlbOrgTrack && !wasIntl) {
            val isHotGame = if (p.role == "batter") {
                h.hits >= 2 || h.hr >= 1
            } else {
                (h.ipOuts >= 15 && h.er <= 2) || h.so >= 5 || h.saves >= 1
            }
            val isWeakGame = if (p.role == "batter") {
                h.hits == 0 && h.ab >= 2
            } else {
                h.er >= 4 || (h.ipOuts in 1..6 && h.er >= 2)
            }
            val seasonBatAvg = if (updatedSeason.ab > 0) updatedSeason.hits.toDouble() / updatedSeason.ab else 0.0
            val seasonPitEra = if (updatedSeason.ipOuts > 0) (updatedSeason.er * 27.0) / updatedSeason.ipOuts else 3.50
            val strongSeason = if (p.role == "batter") updatedSeason.ab >= 8 && seasonBatAvg >= 0.300 else updatedSeason.ipOuts >= 9 && seasonPitEra <= 2.80
            val weakSeason = if (p.role == "batter") updatedSeason.ab >= 8 && seasonBatAvg < 0.215 else updatedSeason.ipOuts >= 9 && seasonPitEra >= 5.40

            when (track.id) {
                "us_pro" -> {
                    nextSlump = if (isWeakGame || weakSeason) nextSlump + 1 else max(0, nextSlump - 1)
                    if ((nextSlump >= 3 || (isWeakGame && weakSeason && nextSlump >= 2)) && updatedOvr < 84) {
                        nextWorldLeagueId = "us_aaa"
                        nextLeagueIdx = 6
                        nextFutures = true
                        nextSlump = 0
                        nextOrder = 7
                        didTierMove = true
                        val aaaTeams = GameCatalog.MILB_AAA_TRACK.teams
                        nextStandingsAfterMove = BaseballEngine.buildInitialStandingsForTeams(aaaTeams, p.team)
                        nextClubOppAfterMove = aaaTeams.filter { it != p.team }.randomOrNull(random) ?: aaaTeams.first()
                        newsList.add(
                            0,
                            NewsArticle(
                                category = "마이너 강등",
                                title = "📉 [MLB → AAA 마이너 옵션] ${p.name}, 트리플A 재조정 배정",
                                body = "메이저리그 성적 부진이 이어져 ${p.team} 산하 트리플A(MiLB AAA) 로스터로 내려갔습니다. 트리플A에서 맹활약 시 다시 MLB로 콜업됩니다.",
                                dateStr = dateStr
                            )
                        )
                    }
                }
                "us_aaa" -> {
                    if (isHotGame && (updatedOvr >= 72 || strongSeason || h.hr >= 1 || h.hits >= 3 || h.so >= 5)) {
                        nextWorldLeagueId = "us_pro"
                        nextLeagueIdx = 7
                        nextFutures = false
                        nextSlump = 0
                        nextOrder = 6
                        didTierMove = true
                        val mlbTeams = GameCatalog.LEAGUES[7].teams
                        nextStandingsAfterMove = BaseballEngine.buildInitialStandingsForTeams(mlbTeams, p.team)
                        nextClubOppAfterMove = mlbTeams.filter { it != p.team }.randomOrNull(random) ?: mlbTeams.first()
                        newsList.add(
                            0,
                            NewsArticle(
                                category = "MLB 콜업",
                                title = "🚀 [MLB 전격 콜업!] ${p.name}, ${p.team} 메이저리그 26인 로스터 등록!",
                                body = "트리플A를 폭격하는 눈부신 성적으로 빅리그 콜업을 확정짓고 6번 주전 라인업에 합류했습니다!",
                                dateStr = dateStr
                            )
                        )
                    } else {
                        nextSlump = if (isWeakGame || weakSeason) nextSlump + 1 else max(0, nextSlump - 1)
                        if (nextSlump >= 3 && updatedOvr < 74) {
                            nextWorldLeagueId = "us_aa"
                            nextLeagueIdx = 6
                            nextFutures = true
                            nextSlump = 0
                            nextOrder = 8
                            didTierMove = true
                            val aaTeams = GameCatalog.MILB_AA_TRACK.teams
                            nextStandingsAfterMove = BaseballEngine.buildInitialStandingsForTeams(aaTeams, p.team)
                            nextClubOppAfterMove = aaTeams.filter { it != p.team }.randomOrNull(random) ?: aaTeams.first()
                            newsList.add(
                                0,
                                NewsArticle(
                                    category = "마이너 강등",
                                    title = "📉 [AAA → AA 강등] ${p.name}, 더블A 육성군 조정",
                                    body = "트리플A 적응 부진으로 ${p.team} 산하 더블A(MiLB AA) 로스터로 이동했습니다. 타격감·투구감 회복 시 다시 AAA·MLB로 콜업됩니다.",
                                    dateStr = dateStr
                                )
                            )
                        }
                    }
                }
                "us_aa" -> {
                    nextSlump = if (isWeakGame) nextSlump + 1 else max(0, nextSlump - 1)
                    if (isHotGame || strongSeason || updatedOvr >= 68) {
                        nextWorldLeagueId = "us_aaa"
                        nextLeagueIdx = 6
                        nextFutures = true
                        nextSlump = 0
                        nextOrder = 7
                        didTierMove = true
                        val aaaTeams = GameCatalog.MILB_AAA_TRACK.teams
                        nextStandingsAfterMove = BaseballEngine.buildInitialStandingsForTeams(aaaTeams, p.team)
                        nextClubOppAfterMove = aaaTeams.filter { it != p.team }.randomOrNull(random) ?: aaaTeams.first()
                        newsList.add(
                            0,
                            NewsArticle(
                                category = "AAA 콜업",
                                title = "🚀 [MiLB AAA 콜업!] ${p.name}, 트리플A 승격 확정!",
                                body = "더블A에서 빼어난 성적을 기록하며 ${p.team} 산하 트리플A로 승격했습니다. 빅리그 데뷔가 눈앞입니다!",
                                dateStr = dateStr
                            )
                        )
                    }
                }
            }
            nextPlayerProfile = p.copy(leagueIdx = nextLeagueIdx, worldLeagueId = nextWorldLeagueId)
        } else if (!isAmateur && nextFutures && (h.hits >= 2 || h.hr >= 1 || h.so >= 4 || updatedOvr >= leagueAvg)) {
            nextFutures = false
            nextSlump = 0
            nextOrder = 6
            didTierMove = true
            newsList.add(
                0,
                NewsArticle(
                    category = "1군 콜업",
                    title = "🚀 [$leagueLabel 전격 콜업!] ${p.name}, 주전 엔트리 등록!",
                    body = "눈부신 활약으로 주전/1군 로스터 콜업 및 6번 타자 배치를 확정했습니다.",
                    dateStr = dateStr
                )
            )
        } else if (!isAmateur && !nextFutures) {
            val weakGame = if (p.role == "batter") h.hits <= 1 else (h.er >= 4 || h.ipOuts < 9)
            nextSlump = if (weakGame) nextSlump + 1 else max(0, nextSlump - 1)
            if (nextSlump >= 4 && updatedOvr < leagueAvg + 2) {
                nextFutures = true
                nextSlump = 0
                nextOrder = 8
                didTierMove = true
                newsList.add(
                    0,
                    NewsArticle(
                        category = "2군 강등",
                        title = "📉 [$leagueLabel 2군/후보 조정] ${p.name}, 슬럼프 조정 지시",
                        body = "최근 경기 부진이 이어져 후보/2군 재조정 로스터로 내려갔습니다. 맹활약 시 즉시 콜업됩니다.",
                        dateStr = dateStr
                    )
                )
            } else if (p.role == "batter" && h.hits >= 2 && nextOrder > 3) {
                nextOrder--
                val promoIdx = min(newsList.size, if (newsList.firstOrNull()?.category == "국가대표") 2 else 1)
                newsList.add(
                    promoIdx,
                    NewsArticle(
                        category = "타순 승격",
                        title = "📈 [타순 승격] ${p.name}, ${nextOrder}번 중심타선 전진 배치!",
                        body = "멀티히트 활약이 인정받아 다음 경기부터 ${nextOrder}번 타순으로 출전합니다.",
                        dateStr = dateStr
                    )
                )
            }
        } else if (isAmateur && p.role == "batter" && h.hits >= 2 && nextOrder > 3) {
            nextOrder--
            val promoIdx = min(newsList.size, if (newsList.firstOrNull()?.category == "국가대표") 2 else 1)
            newsList.add(
                promoIdx,
                NewsArticle(
                    category = "타순 승격",
                    title = "📈 [타순 승격] ${p.name}, ${nextOrder}번 중심타선 전진 배치!",
                    body = "멀티히트 활약이 인정받아 다음 경기부터 ${nextOrder}번 타순으로 출전합니다.",
                    dateStr = dateStr
                )
            )
        }
        // 성적 기반 타순 정렬 보정 (1군 주전 1~6번 -> 후보 7~8번 -> 2군 9번)
        if (!didTierMove && p.role == "batter" && updatedSeason.ab >= 4) {
            val seasonAvg = updatedSeason.hits.toDouble() / updatedSeason.ab
            nextOrder = when {
                nextFutures -> if (seasonAvg >= 0.280) 8 else 9
                seasonAvg >= 0.350 || updatedSeason.hr >= 5 -> nextOrder.coerceAtMost(4).coerceAtLeast(1)
                seasonAvg >= 0.275 -> nextOrder.coerceIn(1, 6)
                seasonAvg < 0.215 && updatedSeason.ab >= 12 -> max(nextOrder, 7).coerceAtMost(8)
                else -> nextOrder.coerceIn(1, 8)
            }
        }

        // v13 저체력 강행 출장 시 부상 리스크
        var nextInjuryWeeks = state.injuryWeeks
        val hpAfter = max(10, state.resources.hp - 25)
        if (nextInjuryWeeks == 0) {
            val physioLv = BaseballEngine.getInvestmentLevel(state, "physio")
            val injProb = if (state.resources.hp < 30) {
                if (physioLv > 0) (0.28 - physioLv * 0.04).coerceAtLeast(0.06) else 0.28
            } else 0.02
            if (random.nextDouble() < injProb) {
                nextInjuryWeeks = 2 + random.nextInt(3)
                val injType = listOf("햄스트링 미세 손상", "어깨 염증", "팔꿈치 피로 누적", "손목 염좌")[random.nextInt(4)]
                newsList.add(
                    0,
                    NewsArticle(
                        category = "부상 발생",
                        title = "🚑 [부상 발생] ${p.name}, '$injType' (${nextInjuryWeeks}주 재활)",
                        body = "피로 누적으로 부상이 발생했습니다. 휴식 및 재활을 통해 컨디션을 회복하세요.",
                        dateStr = dateStr
                    )
                )
            }
        }
        val finalHeadline = newsList.firstOrNull()?.title ?: latestHeadline

        val updatedWorldRankings = state.worldRankings.toMutableMap().apply {
            if (isEmpty()) {
                putAll(mapOf("일본" to 5420, "미국" to 5180, "한국" to 4890, "대만" to 4610))
            }
            if (wasIntl) {
                val krDelta = if (isWin) 180 else if (isDraw) 35 else -60
                put("한국", max(3500, (this["한국"] ?: 4890) + krDelta))
                val oppCountry = when {
                    sim.oppTeam.contains("일본") -> "일본"
                    sim.oppTeam.contains("미국") -> "미국"
                    sim.oppTeam.contains("대만") -> "대만"
                    else -> null
                }
                if (oppCountry != null) {
                    val oppDelta = if (isWin) -90 else if (isDraw) 20 else 110
                    put(oppCountry, max(3500, (this[oppCountry] ?: 4800) + oppDelta))
                }
            }
        }
        val didHeroPitch = p.role == "pitcher" || state.twoWayEnabled
        val fatigueAdd = when {
            !didHeroPitch -> -5
            state.pitchingRole == "SP" -> 25
            else -> 12
        }
        val nextPitcherFatigue = (state.pitcherFatigue + fatigueAdd).coerceIn(0, 100)
        val nextPitcherRestDays = if (didHeroPitch) 0 else state.pitcherRestDays + 1

        val autoVoteGain = BaseballEngine.calcAutoFanVoteGainFromMatch(
            role = p.role,
            h = h,
            season = updatedSeason,
            career = updatedCareer,
            isWin = isWin,
            isPostseason = wasPostseason != null,
            isIntl = wasIntl
        )
        val nextAllStarVotes = state.allStarFanVotes + autoVoteGain
        val nextAllStarRank = BaseballEngine.computeFanVoteRank(nextAllStarVotes)
        val nextAllStarSelected = state.allStarSelected || nextAllStarRank <= 3

        // 명예의 전당 포인트 극악 1포인트씩 누적
        val hofMilestoneHit = when {
            wasPostseason != null && isWin -> true
            wasPostseason == null && nextPostseasonStage != null -> true
            wasIntl && isWin -> true
            p.role == "batter" -> (h.hits >= 3 || h.hr >= 2 || h.rbi >= 3)
            else -> ((h.ipOuts >= 18 && h.er <= 1) || h.so >= 8)
        }
        val hofDelta = if (hofMilestoneHit) 1 else 0
        val spontaneousInterviewTriggered = strongPerf || (isWin && (h.rbi >= 2 || h.so >= 4))
        val nextInterviewCount = state.mediaInterviewCount + if (spontaneousInterviewTriggered) 1 else 0
        val isSuperGame = (p.role == "batter" && (h.hr >= 1 || h.hits >= 3)) || (p.role != "batter" && h.so >= 7)
        val interviewOpinionDelta = if (!spontaneousInterviewTriggered) 0 else if (isSuperGame) 5 else 4
        val interviewTrustDelta = if (!spontaneousInterviewTriggered) 0 else if (isSuperGame) 2 else 3
        val interviewFanBonus = when {
            !spontaneousInterviewTriggered -> 0
            p.leagueIdx <= 2 -> if (isSuperGame) 3 else 2
            p.leagueIdx == 3 || p.leagueIdx == 6 -> if (isSuperGame) 25 else 15
            else -> if (isSuperGame) 240 else 160
        }
        val interviewMsg: String? = if (spontaneousInterviewTriggered) {
            if (isSuperGame) {
                "${p.name}, '$summaryStr' 맹활약 후 돌발 수훈선수 인터뷰 (여론 +$interviewOpinionDelta · 팬 +$interviewFanBonus)"
            } else {
                "${p.name}, 경기 직후 기자단 돌발 인터뷰 \"팀과 팬을 위해 뛰었다\" (신뢰 +$interviewTrustDelta · 팬 +$interviewFanBonus)"
            }
        } else {
            null
        }
        if (interviewMsg != null) {
            val topCat = newsList.firstOrNull()?.category
            val insertIdx = if (topCat in listOf("국가대표", "포스트시즌", "1군 콜업", "경기 결과")) 1 else 0
            newsList.add(
                insertIdx.coerceAtMost(newsList.size),
                NewsArticle(
                    category = "미디어",
                    title = "🎙️ [경기 후 돌발 인터뷰] $interviewMsg",
                    body = "경기 직후 취재진의 스포트라이트를 받으며 팬들과 구단의 큰 지지를 이끌어냈습니다.",
                    dateStr = dateStr
                )
            )
        }
        val finalNewsHeadline = newsList.firstOrNull()?.title ?: finalHeadline

        val extraEventMot = (if (updatedOvr > preMatchOvr) 5 else 0) +
            (if ((fanDelta + interviewFanBonus) >= if (p.leagueIdx <= 2) 5 else 60) 3 else 0) +
            (if (!isAmateur && !state.isFuturesLeague && nextFutures) -10 else 0) +
            (if (!isAmateur && state.isFuturesLeague && !nextFutures) 8 else 0)
        val extraEventCond = (if (updatedOvr > preMatchOvr) 2 else 0) +
            (if (!isAmateur && !state.isFuturesLeague && nextFutures) -6 else 0) +
            (if (!isAmateur && state.isFuturesLeague && !nextFutures) 4 else 0)
        nextMot = (nextMot + extraEventMot).coerceIn(12, 100)
        nextCond = (nextCond + extraEventCond).coerceIn(15, 100)

        val resolvedNextOpp = if (nextIntlEvent != null) {
            nextOpp
        } else {
            nextClubOppAfterMove
        }

        var nextState = state.copy(
            player = nextPlayerProfile.copy(famePoints = nextFamePoints, fameRank = nextFameRank),
            date = state.date.copy(
                nextOpponent = resolvedNextOpp,
                daysToNextMatch = 6,
                nextMatchDateStr = nextDateNote
            ),
            resources = state.resources.copy(
                money = state.resources.money + matchPay,
                hp = hpAfter,
                motivation = nextMot,
                condition = nextCond
            ),
            stats = workingStats,
            statExp = workingExp,
            seasonStats = updatedSeason,
            careerStats = updatedCareer,
            gameLogs = (listOf(logEntry) + state.gameLogs).take(60),
            newsHeadline = finalNewsHeadline,
            newsArchive = newsList.take(25),
            teamStandings = nextStandingsAfterMove,
            worldRankings = updatedWorldRankings,
            pitcherFatigue = nextPitcherFatigue,
            pitcherRestDays = nextPitcherRestDays,
            activeIntlEvent = nextIntlEvent,
            activePostseasonStage = nextPostseasonStage,
            seasonCompletedYear = nextSeasonCompletedYear,
            goldMedals = nextGoldMedals,
            hofScore = state.hofScore + hofDelta,
            titles = nextTitles,
            fans = max(0, state.fans + fanDelta + interviewFanBonus),
            allStarFanVotes = nextAllStarVotes,
            allStarVoteRank = nextAllStarRank,
            allStarSelected = nextAllStarSelected,
            isFuturesLeague = nextFutures,
            slumpScore = nextSlump,
            injuryWeeks = nextInjuryWeeks,
            battingOrder = nextOrder,
            mediaInterviewCount = nextInterviewCount,
            publicOpinion = (state.publicOpinion + interviewOpinionDelta).coerceIn(0, 100),
            clubTrust = (state.clubTrust + interviewTrustDelta).coerceIn(0, 100),
            lastMediaHeadline = interviewMsg ?: state.lastMediaHeadline
        )

        nextState = BaseballEngine.updateMissionProgress(nextState, "hits", h.hits)
        val (fanChecked, _) = BaseballEngine.checkDynamicFanMilestone(nextState)
        nextState = fanChecked
        nextState = BaseballEngine.updateMissionProgress(nextState, "games", 1)
        nextState = BaseballEngine.updateMissionProgress(nextState, "power_or_k", if (p.role == "batter") h.hr else h.so / 5)
        nextState = BaseballEngine.syncAutoAwardsAndLegendStatus(nextState).first
        nextState = BaseballEngine.syncAutoInvestments(nextState).first

        val resultShortLog = when {
            isWin -> "승리!"
            isDraw -> "무승부"
            else -> "패배"
        }
        val finalLog = MatchPlayLog("🏁 경기 종료! $resultShortLog | 경기 경험치 +$perfExp 정산 완료!", "hero-event")
        val interviewLogs = if (interviewMsg != null) {
            listOf(MatchPlayLog("🎙️ [경기 후 돌발 인터뷰] $interviewMsg", "score-event"))
        } else {
            emptyList()
        }
        val finalSim = sim.copy(
            finished = true,
            lastSoundCue = if (isWin) MatchSoundCue.CROWD_CHEER else null,
            logs = sim.logs + finalLog + interviewLogs,
            summaryStr = summaryStr,
            expGained = perfExp,
            raisedStats = raised,
            matchPay = matchPay,
            postMatchInterviewMsg = interviewMsg
        )
        return nextState to finalSim
    }

    data class BatterMatchupProbs(
        val bbProb: Double,
        val hrProb: Double,
        val hitProb: Double,
        val kProb: Double,
        val myBatScore: Double,
        val oppPitScore: Double,
        val delta: Double,
        val doubleProb: Double = 0.0,
        val tripleProb: Double = 0.0,
        val outProb: Double = 0.0,
        val matchupMultiplier: Double = 1.0
    )

    data class PitcherMatchupProbs(
        val kProb: Double,
        val bbProb: Double,
        val hrProb: Double,
        val hitProb: Double,
        val myPitScore: Double,
        val oppBatScore: Double,
        val delta: Double,
        val doubleProb: Double = 0.0,
        val tripleProb: Double = 0.0,
        val outProb: Double = 0.0,
        val matchupMultiplier: Double = 1.0
    )

    fun computeFormBonus(state: GameState): Double =
        computeFormBonus(state.resources.condition, state.resources.motivation)

    fun computeFormBonus(condition: Int, motivation: Int): Double =
        ((condition - 50) * 0.0020 + (motivation - 50) * 0.0018).coerceIn(-0.14, 0.19)

    fun resolveOppPitcherIsLefty(
        oppTeam: String,
        oppPitchCount: Int,
        inning: Int,
        batterIdx: Int,
        random: Random = Random.Default
    ): Boolean {
        val hash = (oppTeam.hashCode() * 31 + inning * 17 + (oppPitchCount / 30) * 7 + batterIdx) and 0x7fffffff
        // 약 28% 확률로 좌완 투수 상대 (구원 등판 구간에는 변동)
        return ((hash + random.nextInt(100)) % 100) < 28
    }

    fun computePlatoonAdjustedVsScore(
        eff: Map<String, Int>,
        battingThrowing: String,
        oppPitcherIsLefty: Boolean
    ): Double {
        val con = eff["contact"] ?: 20
        val vsR = (eff["vsRHP"] ?: con).toDouble()
        val vsL = (eff["vsLHP"] ?: con).toDouble()
        return when (battingThrowing) {
            // 스위치히터(우투양타): 상대 투수 손에 맞춰 유리한 타석 선택 -> 좌/우 중 높은 능력치 + 스위치 보정
            "우투양타" -> max(vsR, vsL) + 4.0
            // 좌타(우투 좌타/우투좌타/좌투좌타): 우완 상대 유리(+3), 좌완 상대 불리(-2)
            "우투 좌타", "우투좌타", "좌투좌타" -> if (oppPitcherIsLefty) vsL - 2.0 else vsR + 3.0
            // 우타(우투우타/좌투우타): 좌완 상대 유리(+3), 우완 상대 기본(+0)
            else -> if (oppPitcherIsLefty) vsL + 3.0 else vsR
        }
    }

    fun computePitcherHandednessEdge(battingThrowing: String): Double = when (battingThrowing) {
        "좌투좌타", "좌투우타" -> 2.0 // 좌완 희소성·디셉션 보정
        "우투양타" -> 1.5
        "우투 좌타", "우투좌타" -> 1.0 // 우투·좌타 체형 밸런스
        else -> 0.5
    }

    fun computeBatterMatchupProbs(
        eff: Map<String, Int>,
        oppPitcherVel: Int,
        oppPitcherCtrl: Int,
        formBonus: Double = 0.0,
        hasRisp: Boolean = false,
        delivery: PitchDelivery? = null,
        battingThrowing: String = "우투우타",
        oppPitcherIsLefty: Boolean = false,
        oppTiredPenalty: Double = 0.0
    ): BatterMatchupProbs {
        val con = eff["contact"] ?: 20
        val pow = eff["power"] ?: 20
        val eye = eff["eye"] ?: 20
        val patience = eff["patience"] ?: eye
        val spd = eff["speed"] ?: 20
        val launch = eff["launchAngle"] ?: pow
        val clutch = eff["clutch"] ?: 20
        val reaction = eff["reaction"] ?: con
        val vsPlatoon = computePlatoonAdjustedVsScore(eff, battingThrowing, oppPitcherIsLefty)
        val rispBonus = if (hasRisp) ((clutch - 45.0) * 0.08).coerceIn(-1.5, 4.5) else 0.0
        val myBatScore = con * 0.33 + pow * 0.24 + eye * 0.16 + patience * 0.06 + reaction * 0.06 + vsPlatoon * 0.06 + clutch * 0.09 + rispBonus
        val oppPitScore = (oppPitcherVel * 0.50 + oppPitcherCtrl * 0.50) * (1.0 - oppTiredPenalty * 0.42)
        val delta = myBatScore - oppPitScore

        // 내 능력치(A) vs 상대 능력치(B) 1.0 기준 보정 배율 (0.65 ~ 1.45배 상한선 적용)
        val overallMult = computeMatchupMultiplier(myBatScore, oppPitScore, scale = 60.0)
        val eyeMult = computeMatchupMultiplier(eye * 0.72 + patience * 0.28, oppPitcherCtrl * (1.0 - oppTiredPenalty * 0.45), scale = 60.0)
        val powMult = computeMatchupMultiplier(pow * 0.75 + launch * 0.25, oppPitcherVel * (1.0 - oppTiredPenalty * 0.35), scale = 60.0)
        val conMult = computeMatchupMultiplier(con * 0.72 + reaction * 0.28, oppPitcherVel * (1.0 - oppTiredPenalty * 0.35), scale = 60.0)

        val powRatio = ((pow - 20) / 80.0).coerceIn(0.0, 1.35)
        val spdRatio = ((spd - 20) / 80.0).coerceIn(0.0, 1.35)
        val launchRatio = ((launch - 20) / 80.0).coerceIn(0.0, 1.35)

        val dBallTilt = delivery?.ballTilt ?: 0.0
        val dHrMult = delivery?.hrMult ?: 1.0
        val dHitQual = delivery?.hitQualityBonus ?: 0.0
        val dWhiff = delivery?.whiffBonus ?: 0.0
        val dGb = delivery?.gbBonus ?: 0.0
        val dDoubleMult = delivery?.doubleMult ?: 1.0
        val dTripleMult = delivery?.tripleMult ?: 1.0

        val formMult = (1.0 + formBonus * 0.85 + oppTiredPenalty * 0.35).coerceIn(0.85, 1.22)
        val bbRaw = (0.084 + dBallTilt * 0.06) * eyeMult * formMult
        val hrRaw = 0.025 * powMult * dHrMult * formMult
        val hitRaw = (0.222 + dHitQual * 0.35 - dGb * 0.10) * overallMult * formMult
        val kRaw = (0.204 + dWhiff * 0.45) / (conMult * 0.65 + eyeMult * 0.35) / formMult
        val outRaw = (1.0 - 0.084 - 0.025 - 0.222 - 0.204) / (0.85 + overallMult * 0.15)

        // 안전장치: 전체 확률 합이 정확히 1.0이 되도록 정규화
        val norm = normalizeOutcomeProbs(bbRaw, kRaw, hrRaw, hitRaw, outRaw)

        val tripleShare = ((0.014 + spdRatio * 0.024) * dTripleMult).coerceIn(0.007, 0.060)
        val doubleShare = ((0.188 + powRatio * 0.095 + launchRatio * 0.04) * dDoubleMult).coerceIn(0.12, 0.36)
        return BatterMatchupProbs(
            bbProb = norm.bb,
            hrProb = norm.hr,
            hitProb = norm.hit,
            kProb = norm.k,
            myBatScore = myBatScore,
            oppPitScore = oppPitScore,
            delta = delta,
            doubleProb = norm.hit * doubleShare,
            tripleProb = norm.hit * tripleShare,
            outProb = norm.out,
            matchupMultiplier = overallMult
        )
    }

    fun computePitcherMatchupProbs(
        eff: Map<String, Int>,
        oppTeamOvr: Int,
        formBonus: Double = 0.0,
        tiredPenalty: Double = 0.0,
        delivery: PitchDelivery? = null,
        battingThrowing: String = "우투우타"
    ): PitcherMatchupProbs {
        val vel = eff["velocity"] ?: 20
        val ctrl = eff["control"] ?: 20
        val kStat = eff["kRate"] ?: 20
        val mov = eff["movement"] ?: 20
        val breaking = eff["breaking"] ?: mov
        val pitchCtrl = eff["pitchCtrl"] ?: ctrl
        val gbStat = eff["gbRate"] ?: mov
        val hrSup = eff["hrSuppress"] ?: 20
        val hitSup = eff["hitSuppress"] ?: ((mov + ctrl) / 2)
        val pitStam = eff["pitchStamina"] ?: 55
        val handEdge = computePitcherHandednessEdge(battingThrowing)
        val stamFactor = ((pitStam - 55) * 0.04).coerceIn(-1.5, 2.0)
        val myPitScore = vel * 0.28 + ctrl * 0.24 + kStat * 0.17 + mov * 0.13 + breaking * 0.08 + pitchCtrl * 0.05 + gbStat * 0.05 + handEdge + stamFactor
        val oppBatScore = oppTeamOvr.toDouble()
        val delta = myPitScore - oppBatScore

        // 내 능력치(A) vs 상대 능력치(B) 1.0 기준 보정 배율 (0.65 ~ 1.45배 상한선 적용)
        val overallMult = computeMatchupMultiplier(myPitScore, oppBatScore, scale = 60.0)
        val stuffMult = computeMatchupMultiplier(vel * 0.44 + kStat * 0.36 + breaking * 0.20, oppBatScore, scale = 60.0)
        val ctrlMult = computeMatchupMultiplier(ctrl * 0.65 + pitchCtrl * 0.35, oppBatScore, scale = 60.0)
        val hrSupMult = computeMatchupMultiplier(hrSup * 0.50 + mov * 0.28 + gbStat * 0.12 + hitSup * 0.10, oppBatScore, scale = 60.0)

        val dBallTilt = delivery?.ballTilt ?: 0.0
        val dHrMult = delivery?.hrMult ?: 1.0
        val dHitQual = delivery?.hitQualityBonus ?: 0.0
        val dWhiff = delivery?.whiffBonus ?: 0.0
        val dGb = delivery?.gbBonus ?: 0.0
        val dDoubleMult = delivery?.doubleMult ?: 1.0
        val dTripleMult = delivery?.tripleMult ?: 1.0

        val formMult = (1.0 + formBonus * 0.85 - tiredPenalty * 1.1).coerceIn(0.75, 1.18)
        val kRaw = (0.202 + dWhiff * 0.48) * stuffMult * formMult
        val bbRaw = (0.082 + dBallTilt * 0.06) / ctrlMult / formMult
        val hrRaw = (0.024 * dHrMult) / hrSupMult / formMult
        val hitRaw = (0.220 + dHitQual * 0.36 - dGb * 0.10) / overallMult / formMult
        val outRaw = (1.0 - 0.202 - 0.082 - 0.024 - 0.220) * (0.85 + overallMult * 0.15)

        // 안전장치: 전체 확률 합이 정확히 1.0이 되도록 정규화
        val norm = normalizeOutcomeProbs(bbRaw, kRaw, hrRaw, hitRaw, outRaw)

        val oppRatio = ((oppTeamOvr - 20) / 80.0).coerceIn(0.0, 1.0)
        val tripleShare = ((0.014 + oppRatio * 0.014) * dTripleMult).coerceIn(0.009, 0.036)
        val doubleShare = ((0.192 + oppRatio * 0.075) * dDoubleMult).coerceIn(0.14, 0.32)
        return PitcherMatchupProbs(
            kProb = norm.k,
            bbProb = norm.bb,
            hrProb = norm.hr,
            hitProb = norm.hit,
            myPitScore = myPitScore,
            oppBatScore = oppBatScore,
            delta = delta,
            doubleProb = norm.hit * doubleShare,
            tripleProb = norm.hit * tripleShare,
            outProb = norm.out,
            matchupMultiplier = overallMult
        )
    }

    fun getPitcherFatiguePenalty(pitchCount: Int, pitchStamina: Int = 55): Double {
        val threshold = (75 + ((pitchStamina - 55) * 0.35).roundToInt()).coerceIn(60, 95)
        if (pitchCount <= threshold) return 0.0
        val decayRate = (0.0045 * (1.0 - (pitchStamina - 55) * 0.006)).coerceIn(0.0028, 0.0060)
        return min(0.22, (pitchCount - threshold) * decayRate)
    }

    private fun computeFameRank(fp: Int): String = when {
        fp >= 500 -> "월드 슈퍼스타"
        fp >= 250 -> "국가대표 에이스"
        fp >= 120 -> "리그 간판스타"
        fp >= 50 -> "주전 유망주"
        else -> "야구부 막내"
    }
}
