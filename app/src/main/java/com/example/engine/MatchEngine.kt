package com.example.engine

import com.example.audio.MatchSoundCue
import com.example.data.*
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

object MatchEngine {

    private val OPP_PITCHER_SURNAMES = listOf("김", "이", "박", "최", "강", "윤", "정", "한", "조", "오")
    private val OPP_PITCHER_GIVEN = listOf("민수", "준영", "태훈", "도현", "지성", "성민", "재원", "우진", "현수", "승호")
    private val LINEUP_POS = listOf("SS", "CF", "LF", "3B", "C", "DH", "2B", "RF", "1B")

    private fun generateLineup(
        state: GameState,
        isHome: Boolean,
        random: Random
    ): List<LineupPlayer> {
        val p = state.player
        val seasonAvg = if (state.seasonStats.ab > 0) {
            state.seasonStats.hits.toDouble() / state.seasonStats.ab
        } else {
            0.312
        }
        val tierLabel = if (p.leagueIdx <= 2) "${p.gradeYear}학년" else if (state.isFuturesLeague) "2군" else "1군"
        val heroSlotIdx = if (p.role == "batter") (state.battingOrder - 1).coerceIn(0, 8) else 8
        return LINEUP_POS.mapIndexed { idx, pos ->
            if (isHome && idx == heroSlotIdx) {
                LineupPlayer(
                    pos = p.pos,
                    name = p.name,
                    yr = tierLabel,
                    avg = seasonAvg,
                    lastTag = "대기",
                    isHero = true
                )
            } else {
                val surname = OPP_PITCHER_SURNAMES.random(random)
                val given = OPP_PITCHER_GIVEN.random(random)
                val baseAvg = (0.215 + random.nextDouble() * 0.165)
                LineupPlayer(
                    pos = pos,
                    name = "$surname$given",
                    yr = if (p.leagueIdx <= 2) listOf("2학년", "3학년").random(random) else "프로",
                    avg = baseAvg,
                    lastTag = "0-0",
                    isHero = false
                )
            }
        }
    }

    fun createInitialMatchSim(state: GameState, random: Random = Random.Default): MatchSimState {
        val p = state.player
        val league = GameCatalog.LEAGUES.getOrElse(p.leagueIdx) { GameCatalog.LEAGUES[0] }
        val isIntl = state.activeIntlEvent != null
        val postseasonStage = if (!isIntl) state.activePostseasonStage else null
        val intlOpponents = listOf("일본 대표팀", "미국 대표팀", "대만 대표팀")
        val oppTeam = if (isIntl) {
            if (state.date.nextOpponent in intlOpponents) state.date.nextOpponent else intlOpponents.random(random)
        } else {
            state.date.nextOpponent
        }
        val myTeam = if (isIntl) "대한민국 대표팀" else p.team
        val track = GameCatalog.resolveWorldLeagueTrack(state)
        val leagueTitle = when {
            isIntl -> state.activeIntlEvent.orEmpty()
            postseasonStage != null -> "🏆 $postseasonStage"
            else -> track.fullName
        }
        val ovr = BaseballEngine.calculateOVR(state)
        val myTeamOvr = (ovr * 0.4 + 28 + league.tier * 8).roundToInt().coerceIn(32, 92)
        val oppTeamOvr = when {
            isIntl -> (myTeamOvr + random.nextInt(0, 6)).coerceIn(45, 95)
            postseasonStage != null -> (myTeamOvr + random.nextInt(1, 5)).coerceIn(38, 94)
            else -> (myTeamOvr + random.nextInt(-4, 5)).coerceIn(30, 92)
        }
        val oppPitcherName = "$oppTeam 에이스 ${OPP_PITCHER_SURNAMES.random(random)}${OPP_PITCHER_GIVEN.random(random)}"
        val oppVel = (oppTeamOvr + random.nextInt(-4, 6)).coerceIn(38, 96)
        val oppCtrl = (oppTeamOvr + random.nextInt(-5, 5)).coerceIn(35, 95)
        val eraNum = (4.80 - (oppTeamOvr - 40) * 0.045).coerceIn(1.85, 5.40)
        val myPitcherName = if (p.role == "pitcher") {
            p.name
        } else {
            "${OPP_PITCHER_SURNAMES.random(random)}${OPP_PITCHER_GIVEN.random(random)}"
        }
        val myEraNum = if (p.role == "pitcher" && state.seasonStats.ipOuts > 0) {
            ((state.seasonStats.er * 27.0) / state.seasonStats.ipOuts).coerceIn(0.0, 9.99)
        } else {
            (4.70 - (myTeamOvr - 40) * 0.042).coerceIn(1.90, 5.30)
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
            awayLineup = generateLineup(state, isHome = false, random = random),
            homeLineup = generateLineup(state, isHome = true, random = random),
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
            lastSoundCue = MatchSoundCue.CROWD_CHEER,
            logs = listOf(MatchPlayLog("🏟️ $leagueTitle [$myTeam vs $oppTeam] 경기 시작!", "hero-event"))
        )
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
     * 1구 단위 정밀 시뮬레이션 (BSO 볼카운트 업데이트 + 이닝별 득점표 + 타순 갱신)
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
        val con = eff["contact"] ?: 20
        val pow = eff["power"] ?: 20
        val spd = eff["speed"] ?: 20
        val rng = eff["range"] ?: 20
        val hnd = eff["handling"] ?: 20
        val vel = eff["velocity"] ?: 20
        val ctrl = eff["control"] ?: 20
        val pitStam = eff["pitchStamina"] ?: 20
        val manualBoost = sim.manualBoost

        val isPitchingHalf = !m.isBottom
        m = if (isPitchingHalf) {
            m.copy(myStaffPitches = m.myStaffPitches + 1, manualBoost = null)
        } else {
            m.copy(oppPitcherPitches = m.oppPitcherPitches + 1, manualBoost = null)
        }
        val formBonus = ((gameState.resources.condition - 50) + (gameState.resources.motivation - 50)) * 0.0008
        val stamLossMult = max(0.55f, 1f - (pitStam - 20) * 0.004f)
        val defSuppress = if (isPitchingHalf) {
            ((rng + hnd) * 0.5 * 0.0018) + (spd * 0.0010)
        } else {
            0.0
        }
        val fatiguePen = if (isPitchingHalf) getPitcherFatiguePenalty(m.myStaffPitches) else 0.0
        val manualBatHitAdd = when {
            !isPitchingHalf && manualBoost == "contact" -> 0.15
            !isPitchingHalf && manualBoost == "power" -> 0.08
            else -> 0.0
        }
        val manualBatHrAdd = if (!isPitchingHalf && manualBoost == "power") 0.15 else 0.0
        val manualPitAdd = when {
            isPitchingHalf && manualBoost == "fastball" -> 0.14
            isPitchingHalf && manualBoost == "slider" -> 0.12
            isPitchingHalf && manualBoost == "pitch" -> 0.12
            else -> 0.0
        }

        if (isPitchingHalf && p.role == "pitcher" && h.stamina > 18f && h.pitches < 98 && m.inning <= 6) {
            h = h.copy(pitches = h.pitches + 1, stamina = max(0f, h.stamina - 0.85f * stamLossMult))
        }

        val skillBias = if (p.role == "batter" && !isPitchingHalf) {
            ((con * 0.5 + pow * 0.3 + eye * 0.2) - (m.oppPitcherVel * 0.5 + m.oppPitcherCtrl * 0.5)) * 0.0022 + formBonus
        } else if (p.role == "pitcher" && isPitchingHalf) {
            ((vel * 0.5 + ctrl * 0.5) - m.oppTeamOvr) * 0.0022 + formBonus + defSuppress + manualPitAdd - fatiguePen
        } else {
            ((m.myTeamOvr - m.oppTeamOvr) * 0.0022).coerceIn(-0.04, 0.04) + defSuppress + manualPitAdd - fatiguePen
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

        val r = random.nextDouble()
        when {
            r < (0.31 - if (isPitchingHalf) skillBias else -skillBias * 0.4).coerceIn(0.18, 0.44) -> {
                val nextBalls = m.balls + 1
                pitcherLog = "볼! 보더라인을 살짝 벗어납니다. (${nextBalls}B-${m.strikes}S)"
                lastBanner = "볼 (${nextBalls}-${m.strikes})"
                if (nextBalls >= 4) {
                    val (nextBases, sc) = advanceBases(m.bases, 1, isWalk = true)
                    if (isPitchingHalf) {
                        if (p.role == "pitcher") h = h.copy(bb = h.bb + 1, er = h.er + sc)
                        m = m.copy(
                            balls = 0, strikes = 0, bases = nextBases,
                            oppWalks = m.oppWalks + 1,
                            oppScore = m.oppScore + sc,
                            awayInnings = addInningRuns(m.awayInnings, m.inning, sc)
                        )
                        newLogs.add(MatchPlayLog("[$innTag] 볼넷 출루 허용${if (sc > 0) " (밀어내기 ${sc}실점)" else ""}.", if (sc > 0) "score-event" else ""))
                    } else {
                        if (isHeroAtPlate) h = h.copy(pa = h.pa + 1, walks = h.walks + 1, rbi = h.rbi + sc, lastResult = "볼넷 출루")
                        m = m.copy(
                            balls = 0, strikes = 0, bases = nextBases,
                            myWalks = m.myWalks + 1,
                            myScore = m.myScore + sc,
                            homeInnings = addInningRuns(m.homeInnings, m.inning, sc)
                        )
                        batterLog = "$activeName, 침착한 선구안으로 볼넷 출루!"
                        newLogs.add(MatchPlayLog("[$innTag] 👀 $activeName, 볼넷 출루!${if (sc > 0) " (밀어내기 ${sc}득점)" else ""}", if (isHeroAtPlate) "hero-event" else ""))
                    }
                    completePlateAppearance("볼넷", "bb")
                } else {
                    m = m.copy(balls = nextBalls)
                }
            }
            r < 0.68 -> {
                val isFoulWith2S = m.strikes >= 2 && random.nextDouble() < 0.35
                if (isFoulWith2S) {
                    animType = "out"
                    soundCue = MatchSoundCue.BAT_CRACK
                    lastBanner = "파울 커트 (${m.balls}-${m.strikes})"
                    batterLog = "끈질긴 파울 커트! 풀승부를 이어갑니다. (${m.balls}B-2S)"
                    pitcherLog = "파울! 2스트라이크 이후 결정구가 걷어내집니다."
                } else {
                    val nextStrikes = m.strikes + 1
                    val whiff = random.nextDouble() < 0.45
                    soundCue = if (whiff) MatchSoundCue.SWING_MISS else MatchSoundCue.MITT_POP
                    pitcherLog = when {
                        isPitchingHalf && manualBoost == "fastball" -> "하이패스트볼 헛스윙! (${m.balls}B-${nextStrikes}S)"
                        isPitchingHalf && manualBoost == "slider" -> "바깥쪽 슬라이더 루킹! (${m.balls}B-${nextStrikes}S)"
                        else -> "${if (whiff) "헛스윙" else "루킹"} 스트라이크! (${m.balls}B-${nextStrikes}S)"
                    }
                    lastBanner = "스트라이크 (${m.balls}-${nextStrikes})"
                    if (nextStrikes >= 3) {
                        animType = "strike"
                        if (isPitchingHalf) {
                            if (p.role == "pitcher") h = h.copy(so = h.so + 1, ipOuts = h.ipOuts + 1)
                            m = m.copy(
                                balls = 0, strikes = 0, outs = m.outs + 1,
                                myStaffOuts = m.myStaffOuts + 1, myStaffSo = m.myStaffSo + 1
                            )
                            batterLog = "상대 타자 삼진 아웃! 결정구가 꽂혔습니다."
                            newLogs.add(MatchPlayLog("[$innTag] 🌪️ 삼진 아웃 처리!", if (p.role == "pitcher") "hero-event" else ""))
                        } else {
                            if (isHeroAtPlate) h = h.copy(pa = h.pa + 1, ab = h.ab + 1, soBat = h.soBat + 1, lastResult = "삼진")
                            m = m.copy(
                                balls = 0, strikes = 0, outs = m.outs + 1,
                                oppPitcherOuts = m.oppPitcherOuts + 1, oppPitcherSo = m.oppPitcherSo + 1
                            )
                            batterLog = "$activeName, 아쉬운 삼진 아웃."
                            newLogs.add(MatchPlayLog("[$innTag] $activeName, 헛스윙 삼진 아웃."))
                        }
                        completePlateAppearance("삼진", "out")
                    } else {
                        m = m.copy(strikes = nextStrikes)
                    }
                }
            }
            else -> {
                val hitChance = (0.28 + if (!isPitchingHalf) skillBias + manualBatHitAdd else -skillBias).coerceIn(0.15, 0.44)
                val isHit = random.nextDouble() < hitChance
                if (isHit) {
                    val hrRoll = random.nextDouble()
                    val hrThreshold = if (!isPitchingHalf && p.role == "batter") {
                        (0.055 + (pow - 20) * 0.0016 + manualBatHrAdd).coerceIn(0.04, 0.30)
                    } else {
                        (0.095 + manualBatHrAdd).coerceIn(0.05, 0.26)
                    }
                    val isHr = hrRoll < hrThreshold
                    val isDouble = !isHr && random.nextDouble() < 0.24
                    val stepCount = when {
                        isHr -> 4
                        isDouble -> 2
                        else -> 1
                    }
                    val (nextBases, sc) = advanceBases(m.bases, stepCount, isWalk = false)
                    animType = if (isHr) "hr" else "hit"
                    soundCue = if (isHr) MatchSoundCue.HOME_RUN else MatchSoundCue.BAT_CRACK
                    val tag = if (isHr) "홈런" else if (isDouble) "2루타" else "안타"

                    if (isPitchingHalf) {
                        if (p.role == "pitcher") {
                            h = h.copy(ha = h.ha + 1, hra = h.hra + if (isHr) 1 else 0, er = h.er + sc)
                        }
                        m = m.copy(
                            balls = 0, strikes = 0, bases = nextBases,
                            oppHits = m.oppHits + 1, oppScore = m.oppScore + sc,
                            awayInnings = addInningRuns(m.awayInnings, m.inning, sc)
                        )
                        pitcherLog = if (isHr) "장타 피홈런 허용 (${sc}실점)" else "$tag 허용"
                        newLogs.add(MatchPlayLog("[$innTag] 상대팀 ${if (isHr) "홈런포" else tag}${if (sc > 0) " (${sc}실점)" else ""}.", if (sc > 0) "score-event" else ""))
                    } else {
                        if (isHeroAtPlate) {
                            h = h.copy(
                                pa = h.pa + 1, ab = h.ab + 1, hits = h.hits + 1,
                                doubles = h.doubles + if (isDouble) 1 else 0,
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
                            isHr -> "💥 $activeName, 초대형 ${sc}점 홈런!! 완벽한 배트 중심 타격!"
                            isDouble -> "⚡ $activeName, 좌중간을 가르는 통렬한 2루타!${if (sc > 0) " (${sc}타점)" else ""}"
                            else -> "🔥 $activeName, 깨끗한 중전 안타!${if (sc > 0) " (${sc}타점)" else ""}"
                        }
                        newLogs.add(MatchPlayLog("[$innTag] $batterLog", if (isHr || sc > 0 || isHeroAtPlate) "hero-event" else ""))
                    }
                    completePlateAppearance(tag, if (isHr) "hr" else "hit")
                } else {
                    animType = "out"
                    soundCue = MatchSoundCue.BAT_CRACK
                    if (isPitchingHalf) {
                        if (p.role == "pitcher") h = h.copy(ipOuts = h.ipOuts + 1)
                        m = m.copy(balls = 0, strikes = 0, outs = m.outs + 1, myStaffOuts = m.myStaffOuts + 1)
                        pitcherLog = "범타 유도! 내야 땅볼/외야 뜬공 아웃 처리."
                        newLogs.add(MatchPlayLog("[$innTag] 야수 정면 범타 아웃."))
                    } else {
                        if (isHeroAtPlate) h = h.copy(pa = h.pa + 1, ab = h.ab + 1, lastResult = "범타")
                        m = m.copy(balls = 0, strikes = 0, outs = m.outs + 1, oppPitcherOuts = m.oppPitcherOuts + 1)
                        batterLog = "$activeName, 잘 맞은 타구가 수비수 정면으로 향합니다."
                        newLogs.add(MatchPlayLog("[$innTag] $activeName, 잘 맞은 타구 범타 아웃."))
                    }
                    completePlateAppearance("아웃", "out")
                }
            }
        }

        if (m.outs >= 3) {
            m = if (!m.isBottom) {
                m.copy(outs = 0, balls = 0, strikes = 0, bases = listOf(false, false, false), isBottom = true)
            } else {
                m.copy(outs = 0, balls = 0, strikes = 0, bases = listOf(false, false, false), isBottom = false, inning = m.inning + 1)
            }
        }

        return m.copy(
            hero = h,
            batterLog = batterLog,
            pitcherLog = pitcherLog,
            lastPlayBanner = lastBanner,
            logs = newLogs.takeLast(80),
            ballAnimActive = animActive,
            ballAnimType = animType,
            lastSoundCue = soundCue,
            finished = isMatchComplete(m)
        )
    }

    /**
     * 타석 단위 빠른 진행 (자동 중계 및 스킵 겸용 + 이닝 라인스코어/라인업/최근 배지 동기화)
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

        val formBonus = ((gameState.resources.condition - 50) + (gameState.resources.motivation - 50)) * 0.0012
        val chemBonus = if (gameState.activePostseasonStage != null) ((gameState.teamChemistry - 70).coerceAtLeast(0) * 0.0025) else 0.0
        val teamDiff = ((m.myTeamOvr - m.oppTeamOvr) * 0.0025 + formBonus + chemBonus).coerceIn(-0.055, 0.065)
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

        if (isTop) {
            val isHeroPitching = p.role == "pitcher" && h.stamina > 18f && h.pitches < 98 && m.inning <= 6
            if (isHeroPitching) {
                val eff = BaseballEngine.computeEffectiveStatsMap(gameState)
                val pitchesThisAB = 3 + random.nextInt(4)
                val nextPitches = h.pitches + pitchesThisAB
                val stamLossMult = max(0.55f, 1f - ((eff["pitchStamina"] ?: 20) - 20) * 0.004f)
                val nextStam = max(0f, h.stamina - pitchesThisAB * 0.85f * stamLossMult)
                h = h.copy(pitches = nextPitches, stamina = nextStam)
                m = m.copy(myStaffPitches = m.myStaffPitches + pitchesThisAB)

                val vel = eff["velocity"] ?: 20
                val ctrl = eff["control"] ?: 20
                val kStat = eff["kRate"] ?: 20
                val hrSup = eff["hrSuppress"] ?: 20
                val skillRatio = (((vel + ctrl + kStat) / 3.0 - 20.0) / 79.0).coerceIn(0.0, 1.0)
                val tiredPenalty = if (nextStam < 28f) 0.06 else 0.0
                val oppBatThreat = ((m.oppTeamOvr - 48.0) * 0.0012).coerceIn(-0.02, 0.05)

                val kProb = (0.145 + skillRatio * 0.125 + formBonus - tiredPenalty * 0.5 - oppBatThreat * 0.45).coerceIn(0.11, 0.30)
                val bbProb = max(0.045, 0.105 - ((ctrl - 20) / 79.0) * 0.055 + tiredPenalty * 0.5 + oppBatThreat * 0.2)
                val hrProb = max(0.012, 0.032 - ((hrSup - 20) / 79.0) * 0.018 + tiredPenalty * 0.35 + oppBatThreat * 0.25)
                val hitProb = max(0.185, 0.245 - skillRatio * 0.055 + tiredPenalty + oppBatThreat * 0.65)

                val r = random.nextDouble()
                when {
                    r < kProb -> {
                        h = h.copy(so = h.so + 1, ipOuts = h.ipOuts + 1)
                        m = m.copy(outs = m.outs + 1, myStaffOuts = m.myStaffOuts + 1, myStaffSo = m.myStaffSo + 1)
                        animActive = true; animType = "strike"; soundCue = MatchSoundCue.MITT_POP
                        pitcherLog = "결정구 삼진 아웃! (${nextPitches}구)"
                        newLogs.add(MatchPlayLog("[$innTag] ${p.name}, 결정구로 루킹/헛스윙 삼진! (${nextPitches}구)", "hero-event"))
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
                        soundCue = MatchSoundCue.MITT_POP
                        pitcherLog = "풀카운트 끝 볼넷 허용${if (scored > 0) " (${scored}실점)" else ""}"
                        newLogs.add(MatchPlayLog("[$innTag] ${p.name}, 풀카운트 승부 끝 볼넷 허용${if (scored > 0) " (밀어내기 ${scored}실점)" else ""}.", if (scored > 0) "score-event" else ""))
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
                        pitcherLog = "장타 피홈런 허용 (${scored}실점)"
                        newLogs.add(MatchPlayLog("[$innTag] 💥 ${p.name}, 담장 넘어가는 피홈런 허용 (${scored}실점)", "score-event"))
                        recordBatterResult("홈런", "hr", false)
                    }
                    r < kProb + bbProb + hrProb + hitProb -> {
                        val basesHit = if (random.nextDouble() < 0.22) 2 else 1
                        val (nextBases, scored) = advanceBases(m.bases, basesHit, isWalk = false)
                        h = h.copy(ha = h.ha + 1, er = h.er + scored)
                        m = m.copy(
                            bases = nextBases, oppHits = m.oppHits + 1,
                            oppScore = m.oppScore + scored,
                            awayInnings = addInningRuns(m.awayInnings, m.inning, scored)
                        )
                        animActive = true; animType = "hit"; soundCue = MatchSoundCue.BAT_CRACK
                        val tag = if (basesHit == 2) "2루타" else "안타"
                        pitcherLog = "$tag 허용${if (scored > 0) " (${scored}실점)" else ""}"
                        newLogs.add(MatchPlayLog("[$innTag] ${p.name}, $tag 허용${if (scored > 0) " (${scored}실점)" else ""}.", if (scored > 0) "score-event" else ""))
                        recordBatterResult(tag, "hit", false)
                    }
                    else -> {
                        h = h.copy(ipOuts = h.ipOuts + 1)
                        m = m.copy(outs = m.outs + 1, myStaffOuts = m.myStaffOuts + 1)
                        animActive = true; animType = "out"; soundCue = MatchSoundCue.BAT_CRACK
                        pitcherLog = "범타 유도 아웃 처리"
                        newLogs.add(MatchPlayLog("[$innTag] ${p.name}, 내야 땅볼/외야 뜬공 범타 유도."))
                        recordBatterResult("아웃", "out", false)
                    }
                }
            } else {
                val aiPitches = 3 + random.nextInt(4)
                m = m.copy(myStaffPitches = m.myStaffPitches + aiPitches)
                val r = random.nextDouble()
                when {
                    r < 0.655 + teamDiff -> {
                        val isAiK = random.nextDouble() < 0.25
                        m = m.copy(
                            outs = m.outs + 1,
                            myStaffOuts = m.myStaffOuts + 1,
                            myStaffSo = m.myStaffSo + if (isAiK) 1 else 0
                        )
                        pitcherLog = if (isAiK) "상대 타자 삼진 처리" else "상대 공격 범타 처리"
                        recordBatterResult(if (isAiK) "삼진" else "아웃", "out", false)
                    }
                    r < 0.735 + teamDiff -> {
                        val (nextBases, scored) = advanceBases(m.bases, 1, isWalk = true)
                        m = m.copy(
                            bases = nextBases, oppWalks = m.oppWalks + 1,
                            oppScore = m.oppScore + scored,
                            awayInnings = addInningRuns(m.awayInnings, m.inning, scored)
                        )
                        recordBatterResult("볼넷", "bb", false)
                    }
                    r < 0.978 -> {
                        val bHit = if (random.nextDouble() < 0.20) 2 else 1
                        val (nextBases, scored) = advanceBases(m.bases, bHit, isWalk = false)
                        m = m.copy(
                            bases = nextBases, oppHits = m.oppHits + 1,
                            oppScore = m.oppScore + scored,
                            awayInnings = addInningRuns(m.awayInnings, m.inning, scored)
                        )
                        if (scored > 0) newLogs.add(MatchPlayLog("[$innTag] 상대팀 적시타로 ${scored}실점.", "score-event"))
                        recordBatterResult(if (bHit == 2) "2루타" else "안타", "hit", false)
                    }
                    else -> {
                        val (nextBases, scored) = advanceBases(m.bases, 4, isWalk = false)
                        m = m.copy(
                            bases = nextBases, oppHits = m.oppHits + 1,
                            oppScore = m.oppScore + scored,
                            awayInnings = addInningRuns(m.awayInnings, m.inning, scored)
                        )
                        newLogs.add(MatchPlayLog("[$innTag] 상대팀 홈런포 허용 (${scored}실점).", "score-event"))
                        recordBatterResult("홈런", "hr", false)
                    }
                }
            }

            if (m.outs >= 3) {
                m = m.copy(outs = 0, balls = 0, strikes = 0, bases = listOf(false, false, false), isBottom = true)
            }
        } else {
            val oppAbPitches = 3 + random.nextInt(4)
            m = m.copy(oppPitcherPitches = m.oppPitcherPitches + oppAbPitches)
            val activeHomeBatter = m.homeLineup.getOrNull(m.homeBatterIdx % max(1, m.homeLineup.size))
            val isHeroBatting = p.role == "batter" && (activeHomeBatter?.isHero == true) && h.pa < 5
            if (isHeroBatting) {
                val eff = BaseballEngine.computeEffectiveStatsMap(gameState)
                val con = eff["contact"] ?: 20
                val pow = eff["power"] ?: 20
                val eye = eff["eye"] ?: 20
                val clutch = eff["clutch"] ?: 20
                val hasRisp = m.bases[1] || m.bases[2]

                val conRatio = ((con - 20) / 79.0).coerceIn(0.0, 1.0)
                val powRatio = ((pow - 20) / 79.0).coerceIn(0.0, 1.0)
                val eyeRatio = ((eye - 20) / 79.0).coerceIn(0.0, 1.0)
                val clutchBoost = (if (hasRisp) ((clutch - 20) / 79.0) * 0.030 else 0.0) + formBonus
                val oppPitOvr = (m.oppPitcherVel * 0.5 + m.oppPitcherCtrl * 0.5)
                val pitResist = ((oppPitOvr - 48.0) / 100.0).coerceIn(-0.02, 0.055)

                val bbProb = (0.055 + eyeRatio * 0.075 - pitResist * 0.25).coerceIn(0.04, 0.14)
                val hrProb = (0.008 + powRatio * 0.050 + clutchBoost * 0.25 - pitResist * 0.22).coerceIn(0.006, 0.068)
                val hitProb = (0.195 + conRatio * 0.078 + clutchBoost * 0.7 - pitResist * 0.65).coerceIn(0.14, 0.29)
                val kProb = (0.24 - conRatio * 0.09 + pitResist * 0.55).coerceIn(0.11, 0.29)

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
                        soundCue = MatchSoundCue.MITT_POP
                        batterLog = "볼넷 출루! 선구안($eye)으로 출루 성공"
                        newLogs.add(MatchPlayLog("[$innTag] 👀 ${p.name}, 유인구를 참아내며 볼넷 출루!", "hero-event"))
                        recordBatterResult("볼넷", "bb", true)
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
                        batterLog = "🔥 완벽한 스윙으로 ${sc}점 홈런!!"
                        newLogs.add(MatchPlayLog("[$innTag] 🔥 ${p.name}, 완벽한 스윙으로 ${sc}점 홈런!!", "hero-event"))
                        recordBatterResult("홈런", "hr", true)
                    }
                    r < bbProb + hrProb + hitProb -> {
                        val isDouble = random.nextDouble() < (0.18 + powRatio * 0.15)
                        val basesHit = if (isDouble) 2 else 1
                        val (nextBases, sc) = advanceBases(m.bases, basesHit, isWalk = false)
                        val tag = if (isDouble) "2루타" else "안타"
                        h = h.copy(
                            pa = h.pa + 1, ab = h.ab + 1, hits = h.hits + 1,
                            doubles = h.doubles + if (isDouble) 1 else 0,
                            rbi = h.rbi + sc,
                            lastResult = tag
                        )
                        m = m.copy(
                            bases = nextBases, myHits = m.myHits + 1,
                            myScore = m.myScore + sc,
                            homeInnings = addInningRuns(m.homeInnings, m.inning, sc)
                        )
                        animActive = true; animType = "hit"; soundCue = MatchSoundCue.BAT_CRACK
                        batterLog = "⚡ ${if (isDouble) "좌중간 2루타" else "중전 안타"}!${if (sc > 0) " (${sc}타점)" else ""}"
                        newLogs.add(MatchPlayLog("[$innTag] ⚡ ${p.name}, 날카로운 ${if (isDouble) "좌중간 2루타" else "중전 안타"}!${if (sc > 0) " (${sc}타점)" else ""}", "hero-event"))
                        recordBatterResult(tag, "hit", true)
                    }
                    else -> {
                        val isK = r < bbProb + hrProb + hitProb + kProb
                        val resTxt = if (isK) "삼진" else "범타"
                        h = h.copy(pa = h.pa + 1, ab = h.ab + 1, soBat = h.soBat + if (isK) 1 else 0, lastResult = resTxt)
                        m = m.copy(
                            outs = m.outs + 1,
                            oppPitcherOuts = m.oppPitcherOuts + 1,
                            oppPitcherSo = m.oppPitcherSo + if (isK) 1 else 0
                        )
                        animActive = true; animType = "out"
                        soundCue = if (isK) MatchSoundCue.SWING_MISS else MatchSoundCue.BAT_CRACK
                        batterLog = "아쉽게 ${resTxt}로 물러납니다."
                        newLogs.add(MatchPlayLog("[$innTag] ${p.name}, 아쉽게 ${resTxt}로 물러납니다."))
                        recordBatterResult(resTxt, "out", true)
                    }
                }
            } else {
                val r = random.nextDouble()
                when {
                    r < 0.655 - teamDiff -> {
                        val isOppK = random.nextDouble() < 0.24
                        m = m.copy(
                            outs = m.outs + 1,
                            oppPitcherOuts = m.oppPitcherOuts + 1,
                            oppPitcherSo = m.oppPitcherSo + if (isOppK) 1 else 0
                        )
                        recordBatterResult(if (isOppK) "삼진" else "아웃", "out", false)
                    }
                    r < 0.735 - teamDiff -> {
                        val (nextBases, sc) = advanceBases(m.bases, 1, isWalk = true)
                        m = m.copy(
                            bases = nextBases, myWalks = m.myWalks + 1,
                            myScore = m.myScore + sc,
                            homeInnings = addInningRuns(m.homeInnings, m.inning, sc)
                        )
                        recordBatterResult("볼넷", "bb", false)
                    }
                    r < 0.978 -> {
                        val bHit = if (random.nextDouble() < 0.20) 2 else 1
                        val (nextBases, sc) = advanceBases(m.bases, bHit, isWalk = false)
                        m = m.copy(
                            bases = nextBases, myHits = m.myHits + 1,
                            myScore = m.myScore + sc,
                            homeInnings = addInningRuns(m.homeInnings, m.inning, sc)
                        )
                        if (sc > 0) {
                            soundCue = MatchSoundCue.CROWD_CHEER
                            newLogs.add(MatchPlayLog("[$innTag] ${m.myTeam} 적시타로 ${sc}득점!", "score-event"))
                        }
                        recordBatterResult(if (bHit == 2) "2루타" else "안타", "hit", false)
                    }
                    else -> {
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
                }
            }

            if (m.outs >= 3) {
                m = m.copy(outs = 0, balls = 0, strikes = 0, bases = listOf(false, false, false), isBottom = false, inning = m.inning + 1)
            }
        }

        return m.copy(
            hero = h,
            batterLog = batterLog,
            pitcherLog = pitcherLog,
            lastPlayBanner = lastBanner,
            logs = newLogs.takeLast(80),
            ballAnimActive = animActive,
            ballAnimType = animType,
            lastSoundCue = soundCue,
            finished = isMatchComplete(m)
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
        val stolenBase = if (p.role == "batter" && h.hits > 0 && random.nextDouble() < 0.25) 1 else 0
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
            "${h.ab}타수 ${h.hits}안타 ${h.hr}홈런 ${h.rbi}타점"
        } else {
            val ipWhole = h.ipOuts / 3
            val ipRem = h.ipOuts % 3
            "$ipWhole.${ipRem}이닝 ${h.so}삼진 ${h.bb}볼넷 ${h.ha}피안타 ${h.hra}피홈런"
        }

        val resLabel = when {
            isWin -> "승 (${sim.myScore}:${sim.oppScore})"
            isDraw -> "무 (${sim.myScore}:${sim.oppScore})"
            else -> "패 (${sim.myScore}:${sim.oppScore})"
        }

        val dateStr = "${state.date.month}/${state.date.day}"
        val logEntry = GameLogEntry(date = dateStr, opponent = sim.oppTeam, result = resLabel, summary = summaryStr)

        val rawPerf = if (p.role == "batter") {
            30 + h.hits * 35 + h.hr * 60 + h.rbi * 20 + h.walks * 15
        } else {
            30 + h.ipOuts * 8 + h.so * 22 - h.er * 12
        }
        val perfExp = max(25, rawPerf)

        val targetKeys = if (p.role == "batter") {
            listOf("contact", "power", "eye", "clutch", "momentum")
        } else {
            listOf("velocity", "control", "kRate", "movement", "pitchStamina")
        }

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

        // 실시간 경기 성적 -> 동기부여 & 컨디션 피드백
        val strongPerf = if (p.role == "batter") h.hits >= 2 || h.hr >= 1 else h.so >= 5 || (h.ipOuts >= 15 && h.er <= 2)
        val motDelta = (if (isWin) 5 else if (isDraw) 1 else -4) + if (strongPerf) 4 else 0
        val condDelta = (if (isWin) 0 else -4) + if (strongPerf) 2 else 0
        val nextMot = (state.resources.motivation + motDelta).coerceIn(15, 100)
        val nextCond = (state.resources.condition + condDelta).coerceIn(20, 100)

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
            if (isWin) {
                nextTitles.add("${state.date.year} $wasPostseason 우승 · MVP")
                newsList.add(
                    0,
                    NewsArticle(
                        category = "포스트시즌",
                        title = "🏆 [$wasPostseason 우승] ${p.team} 정상 등극 · ${p.name} MVP 수상!",
                        body = "${p.team}이(가) 대망의 $wasPostseason 무대를 제패했습니다! ${p.name} 선수는 시리즈 MVP 영예와 함께 명예의 전당 포인트 +1점을 획득했습니다.",
                        dateStr = dateStr
                    )
                )
            } else {
                newsList.add(
                    0,
                    NewsArticle(
                        category = "포스트시즌",
                        title = "🔥 [$wasPostseason 종료] ${p.team}, 치열한 승부 끝 준우승",
                        body = "${p.team}의 $wasPostseason 도전이 막을 내렸습니다. 다음 시즌 더 강한 모습으로 복귀를 다짐합니다.",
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
            } else if (wasPostseason == null && nextPostseasonStage == null) {
                val triggeredStage = when {
                    p.leagueIdx <= 2 && gamesDone == 10 -> "전국고교야구 결승"
                    p.leagueIdx in 3..4 && gamesDone > 0 && gamesDone % 12 == 0 -> "한국시리즈"
                    p.leagueIdx == 5 && gamesDone > 0 && gamesDone % 12 == 0 -> "일본시리즈"
                    p.leagueIdx in 6..7 && gamesDone > 0 && gamesDone % 12 == 0 -> "월드시리즈"
                    else -> null
                }
                if (triggeredStage != null) {
                    nextPostseasonStage = triggeredStage
                    newsList.add(
                        0,
                        NewsArticle(
                            category = "포스트시즌",
                            title = "🔥 [포스트시즌 진출] ${p.team}, 대망의 $triggeredStage 돌입!",
                            body = "정규 라운드 순위 경쟁을 돌파한 ${p.team}이(가) $triggeredStage 단기전 우승에 도전합니다!",
                            dateStr = dateStr
                        )
                    )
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
            nextPostseasonStage != null -> "${state.date.month}/${min(30, state.date.day + 6)} · 🏆 $nextPostseasonStage"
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

        var nextFutures = state.isFuturesLeague
        var nextSlump = state.slumpScore
        var nextOrder = state.battingOrder.coerceIn(1, 9)
        val leagueAvg = BaseballEngine.getLeagueAverageOvr(p.leagueIdx)
        val leagueLabel = GameCatalog.resolveWorldLeagueTrack(state).fullName
        if (nextFutures && (h.hits >= 2 || h.hr >= 1 || h.so >= 4 || updatedOvr >= leagueAvg)) {
            nextFutures = false
            nextSlump = 0
            nextOrder = 6
            newsList.add(
                0,
                NewsArticle(
                    category = "1군 콜업",
                    title = "🚀 [$leagueLabel 전격 콜업!] ${p.name}, 주전 엔트리 등록!",
                    body = "눈부신 활약으로 주전/1군 로스터 콜업 및 6번 타자 배치를 확정했습니다.",
                    dateStr = dateStr
                )
            )
        } else if (!nextFutures) {
            val weakGame = if (p.role == "batter") h.hits <= 1 else (h.er >= 4 || h.ipOuts < 9)
            nextSlump = if (weakGame) nextSlump + 1 else max(0, nextSlump - 1)
            if (nextSlump >= 4 && updatedOvr < leagueAvg + 2) {
                nextFutures = true
                nextSlump = 0
                nextOrder = 8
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
            val insertIdx = if (topCat in listOf("국가대표", "포스트시즌", "1군 콜업")) 1 else 0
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

        var nextState = state.copy(
            player = p.copy(famePoints = nextFamePoints, fameRank = nextFameRank),
            date = state.date.copy(
                nextOpponent = nextOpp,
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
            teamStandings = updatedStandings,
            worldRankings = updatedWorldRankings,
            pitcherFatigue = nextPitcherFatigue,
            pitcherRestDays = nextPitcherRestDays,
            activeIntlEvent = nextIntlEvent,
            activePostseasonStage = nextPostseasonStage,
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

    fun getPitcherFatiguePenalty(pitchCount: Int): Double {
        if (pitchCount <= 75) return 0.0
        return min(0.22, (pitchCount - 75) * 0.0045)
    }

    private fun computeFameRank(fp: Int): String = when {
        fp >= 500 -> "월드 슈퍼스타"
        fp >= 250 -> "국가대표 에이스"
        fp >= 120 -> "리그 간판스타"
        fp >= 50 -> "주전 유망주"
        else -> "야구부 막내"
    }
}
