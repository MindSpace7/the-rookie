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
            throw AssertionError("Timed out waiting for tag '$tag'. Semantics:\n${composeTestRule.onRoot().printToString()}", t)
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun navigateAcrossTabsAndTestV2Controls() {
        waitForTag("sound_toggle_button")
        composeTestRule.onNodeWithTag("sound_toggle_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("recover_button"))
        composeTestRule.onNodeWithTag("recover_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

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
        waitForTag("league_modal_close")
        composeTestRule.onNodeWithTag("nat_ranking_card").assertIsDisplayed()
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

        composeTestRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("next_match_card"))
        composeTestRule.onNodeWithTag("next_match_card").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_records").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("순위").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("records_nat_rank_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("records_lazy_column").performScrollToNode(hasTestTag("open_league_modal_button"))
        composeTestRule.onNodeWithTag("open_league_modal_button").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_goals").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_info").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("info_compact_profile_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("info_stats_lazy_column").performScrollToNode(hasTestTag("info_season_career_grid"))
        composeTestRule.onNodeWithTag("info_season_career_grid").assertIsDisplayed()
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
        composeTestRule.onNodeWithTag("core_fac_train_batting").assertIsDisplayed()
        composeTestRule.onNodeWithTag("items_lazy_column").performScrollToNode(hasTestTag("fan_event_signing"))
        composeTestRule.onNodeWithTag("fan_event_signing").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_settings").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("create_player_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_hof_button").assertIsDisplayed().performClick()
        waitForTag("hof_modal_close")
        composeTestRule.onNodeWithTag("hof_modal_close").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("sound_toggle_settings_button"))
        composeTestRule.onNodeWithTag("sound_toggle_settings_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("quick_next_match_button"))
        composeTestRule.onNodeWithTag("quick_next_match_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("test_career_modal_button"))
        composeTestRule.onNodeWithTag("test_career_modal_button").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_home").performClick()
        composeTestRule.waitForIdle()
    }

    @Test
    fun matchBroadcastCleanupAndSettlementCardVisible() {
        waitForTag("nav_settings")
        composeTestRule.onNodeWithTag("nav_settings").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("quick_next_match_button"))
        composeTestRule.onNodeWithTag("quick_next_match_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_home").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("next_match_card"))
        composeTestRule.onNodeWithTag("next_match_card").assertIsDisplayed().performClick()

        waitForTag("skip_match_button")
        composeTestRule.onNodeWithTag("linescore_table").assertIsDisplayed()
        composeTestRule.onNodeWithTag("win_prob_hud").assertIsDisplayed()
        composeTestRule.onNodeWithTag("speed_1_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("speed_2_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("speed_5_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("auto_play_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("skip_match_button").assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodesWithText("플레이볼!", substring = true).fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithText("이 타자 이전").fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithText("BATTER", substring = true).fetchSemanticsNodes().size)
        assertEquals(0, composeTestRule.onAllNodesWithText("PITCHER", substring = true).fetchSemanticsNodes().size)
        assertEquals(true, composeTestRule.onAllNodesWithText("0 - 0").fetchSemanticsNodes().isNotEmpty())
        assertEquals(true, composeTestRule.onAllNodesWithTag("away_pitcher_footer").fetchSemanticsNodes().isNotEmpty())
        assertEquals(true, composeTestRule.onAllNodesWithTag("home_pitcher_footer").fetchSemanticsNodes().isNotEmpty())

        composeTestRule.onNodeWithTag("skip_match_button").performClick()
        waitForTag("match_result_settlement_card")
        composeTestRule.onNodeWithTag("match_result_settlement_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("match_finish_close_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
    }
}

