package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.printToString
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun readAppNameFromContext() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("THE ROOKIE", appName)
    }

    private fun waitForTag(tag: String) {
        try {
            composeTestRule.waitUntil(timeoutMillis = 3_000) {
                composeTestRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
            }
        } catch (t: Throwable) {
            val rootsDump = composeTestRule.onAllNodes(androidx.compose.ui.test.isRoot()).printToString()
            throw AssertionError("Timed out waiting for tag '$tag'. Roots:\n$rootsDump", t)
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun navigateAcrossTabsAndTestV2Controls() {
        waitForTag("home_money_pill")
        composeTestRule.onNodeWithTag("home_money_pill").assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodesWithTag("sound_toggle_button").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithTag("home_rival_badge").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithText("💎", substring = true).fetchSemanticsNodes().size)
        composeTestRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("recover_button"))
        composeTestRule.onNodeWithText("동기부여").assertIsDisplayed()
        composeTestRule.onNodeWithTag("recover_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("train_card_0"))
        val trainCardBounds = composeTestRule.onNodeWithTag("train_card_0").fetchSemanticsNode().boundsInRoot
        val trainCardHeightDp = with(composeTestRule.density) { (trainCardBounds.bottom - trainCardBounds.top).toDp().value }
        org.junit.Assert.assertTrue("Training session card height should be >= 64.5dp (+15%), got $trainCardHeightDp", trainCardHeightDp >= 64.5f)

        composeTestRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("news_ticker_card"))
        composeTestRule.onNodeWithTag("news_ticker_card").assertIsDisplayed().performClick()
        waitForTag("news_modal_close")
        composeTestRule.onNodeWithTag("news_modal_close").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("home_league_pill"))
        composeTestRule.onNodeWithTag("home_league_pill").assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodesWithTag("home_fan_badge").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithTag("home_rel_badge").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithTag("home_league_scale_card").fetchSemanticsNodes().size)

        composeTestRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("team_emblem_badge"))
        composeTestRule.onNodeWithTag("team_emblem_badge").assertIsDisplayed().performClick()
        waitForTag("league_schedule_popup_dialog")
        composeTestRule.onNodeWithTag("league_schedule_popup_close").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("auto_training_toggle_button"))
        composeTestRule.onNodeWithTag("auto_training_toggle_button").assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodesWithTag("home_v27_action_card").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithTag("home_v28_career_media_card").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithTag("home_v29_milestones_missions_card").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithTag("home_sponsor_claim_button").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithTag("home_media_humble_button").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithTag("home_v30_franchise_hub_card").fetchSemanticsNodes().size)
        composeTestRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("next_match_card"))
        composeTestRule.onNodeWithTag("next_match_card").assertIsDisplayed().performClick()
        waitForTag("league_schedule_popup_dialog")
        composeTestRule.onNodeWithTag("league_schedule_popup_close").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_records").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("records_lazy_column").performScrollToNode(hasTestTag("records_career_archive_card"))
        composeTestRule.onNodeWithTag("records_career_archive_card").assertIsDisplayed()
        composeTestRule.onNodeWithText("수상").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("records_lazy_column").performScrollToNode(hasTestTag("awards_auto_fanvote_card"))
        composeTestRule.onNodeWithTag("awards_auto_fanvote_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("records_lazy_column").performScrollToNode(hasTestTag("records_open_hof_button"))
        composeTestRule.onNodeWithTag("records_open_hof_button").assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodesWithTag("claim_pitching_titles_button").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithTag("designate_retired_number_button").fetchSemanticsNodes().size)
        composeTestRule.onNodeWithText("순위").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("records_lazy_column").performScrollToNode(hasTestTag("standings_subtab_row"))
        composeTestRule.onNodeWithTag("standings_chip_batter").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("standings_chip_pitcher").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("standings_chip_draft").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("records_lazy_column").performScrollToNode(hasTestTag("draft_rankings_card"))
        composeTestRule.onNodeWithTag("draft_rankings_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("records_lazy_column").performScrollToNode(hasTestTag("records_nat_rank_card"))
        composeTestRule.onNodeWithTag("records_nat_rank_card").assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodesWithText("모의 빅보드", substring = true).fetchSemanticsNodes().size)
        composeTestRule.onNodeWithTag("records_lazy_column").performScrollToNode(hasTestTag("standings_subtab_row"))
        composeTestRule.onNodeWithTag("standings_chip_team").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_goals").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("퀘스트 (1000)").assertIsDisplayed()
        composeTestRule.onNodeWithText("마일스톤").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("goals_lazy_column").performScrollToNode(hasTestTag("goals_career_countdown_card"))
        composeTestRule.onNodeWithTag("goals_career_countdown_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("goals_lazy_column").performScrollToNode(hasTestTag("goals_one_time_missions_achievements_card"))
        composeTestRule.onNodeWithTag("goals_one_time_missions_achievements_card").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_info").performClick()
        composeTestRule.waitForIdle()
        assertEquals(0, composeTestRule.onAllNodesWithText("교우").fetchSemanticsNodes().size)
        composeTestRule.onNodeWithTag("info_compact_profile_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("info_stats_lazy_column").performScrollToNode(hasTestTag("info_substats_card"))
        composeTestRule.onNodeWithTag("info_substats_card").assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodesWithText("다음레벨 EXP%", substring = true).fetchSemanticsNodes().size)
        composeTestRule.onNodeWithText("스킬").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("skill_codex_bar").assertIsDisplayed()
        composeTestRule.onNodeWithText("카드 뽑기").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("skills_lazy_column").performScrollToNode(hasTestTag("open_gacha_modal_button"))
        composeTestRule.onNodeWithTag("open_gacha_modal_button").assertIsDisplayed().performClick()
        waitForTag("gacha_pull_1_button")
        composeTestRule.onNodeWithTag("gacha_pull_1_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("gacha_modal_close").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("아이템").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("훈련 시설 (20종)").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("items_lazy_column").performScrollToNode(hasTestTag("invest_agent"))
        composeTestRule.onNodeWithTag("invest_agent").assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodesWithTag("core_fac_train_batting").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithText("아르바이트", substring = true).fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithText("커플 동반 훈련", substring = true).fetchSemanticsNodes().size)

        composeTestRule.onNodeWithTag("nav_settings").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("create_player_button").assertIsDisplayed().performClick()
        waitForTag("create_player_next_profile")
        assertEquals(0, composeTestRule.onAllNodesWithText("유망주 배경").fetchSemanticsNodes().size)
        composeTestRule.onNodeWithTag("create_player_next_profile").performClick()
        waitForTag("create_player_confirm")
        composeTestRule.onNodeWithText("‹ 다시 수정").performClick()
        waitForTag("create_player_next_profile")
        composeTestRule.onNodeWithText("취소").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_hof_button").assertIsDisplayed().performClick()
        waitForTag("hof_modal_close")
        composeTestRule.onNodeWithTag("hof_modal_close").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("sound_toggle_settings_button"))
        composeTestRule.onNodeWithTag("sound_toggle_settings_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("settings_league_info_summary"))
        composeTestRule.onNodeWithTag("settings_league_info_summary").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("settings_league_info_button"))
        composeTestRule.onNodeWithTag("settings_league_info_button").assertIsDisplayed().performClick()
        waitForTag("league_modal_close")
        composeTestRule.onNodeWithTag("world_rankings_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("league_modal_lazy_column").performScrollToNode(hasTestTag("world_league_roadmap_card"))
        composeTestRule.onNodeWithTag("world_league_roadmap_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ctab_JP").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ctab_US").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ctab_KR").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(0, composeTestRule.onAllNodesWithTag("league_filter_CPBL").fetchSemanticsNodes().size)
        composeTestRule.onNodeWithTag("league_filter_MLB").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("league_modal_close").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_lazy_column").performScrollToNode(androidx.compose.ui.test.hasText("v30.0 · 자동저장 ON"))
        composeTestRule.onNodeWithText("v30.0 · 자동저장 ON").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_home").performClick()
        composeTestRule.waitForIdle()
    }

    @Test
    fun matchBroadcastCleanupAndSettlementCardVisible() {
        waitForTag("home_lazy_column")
        composeTestRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("recover_button"))
        repeat(14) {
            if (composeTestRule.onAllNodesWithText("오늘 경기 출전!").fetchSemanticsNodes().isEmpty()) {
                composeTestRule.onNodeWithTag("recover_button").performClick()
                composeTestRule.waitForIdle()
            }
        }
        composeTestRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("next_match_card"))
        composeTestRule.onNodeWithTag("next_match_card").assertIsDisplayed().performClick()
        waitForTag("match_start_popup_dialog")
        composeTestRule.onNodeWithTag("match_start_confirm_button").assertIsDisplayed().performClick()

        waitForTag("skip_match_button")
        composeTestRule.onNodeWithTag("linescore_table").assertIsDisplayed()
        composeTestRule.onNodeWithTag("win_prob_hud").assertIsDisplayed()
        composeTestRule.onNodeWithTag("pitch_telemetry_label").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("mini_strike_zone_grid").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("speed_1_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("speed_2_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("speed_5_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("auto_play_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("skip_match_button").assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodesWithText("플레이볼!", substring = true).fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithText("이 타자 이전").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithText("BATTER", substring = true).fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithText("PITCHER", substring = true).fetchSemanticsNodes().size)
        assertEquals(true, composeTestRule.onAllNodesWithText("0").fetchSemanticsNodes().isNotEmpty())
        assertEquals(true, composeTestRule.onAllNodesWithTag("away_pitcher_footer").fetchSemanticsNodes().isNotEmpty())
        assertEquals(true, composeTestRule.onAllNodesWithTag("home_pitcher_footer").fetchSemanticsNodes().isNotEmpty())
        assertEquals(true, composeTestRule.onAllNodesWithTag("text_broadcast_section").fetchSemanticsNodes().isNotEmpty())
        composeTestRule.onNodeWithTag("text_broadcast_section").performScrollTo().assertIsDisplayed()
        assertEquals(true, composeTestRule.onAllNodesWithText("실시간 문자 중계", substring = true).fetchSemanticsNodes().isNotEmpty())

        composeTestRule.onNodeWithTag("skip_match_button").performClick()
        waitForTag("match_result_settlement_card")
        composeTestRule.onNodeWithTag("match_result_settlement_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("match_finish_close_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
    }
}

