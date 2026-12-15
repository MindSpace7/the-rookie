package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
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

        composeTestRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("team_emblem_badge"))
        composeTestRule.onNodeWithTag("team_emblem_badge").assertIsDisplayed().performClick()
        waitForTag("league_modal_close")
        composeTestRule.onNodeWithTag("league_modal_close").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("compact_stats_card"))
        composeTestRule.onNodeWithTag("home_hof_button").assertIsDisplayed().performClick()
        waitForTag("hof_modal_close")
        composeTestRule.onNodeWithTag("hof_modal_close").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("home_character_button").assertIsDisplayed()
        composeTestRule.onNodeWithText("핵심 능력치").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("next_match_card"))
        composeTestRule.onNodeWithTag("home_gacha_button").assertIsDisplayed().performClick()
        waitForTag("gacha_pull_1_button")
        composeTestRule.onNodeWithTag("gacha_pull_1_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("gacha_modal_close").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("home_combine_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_home").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_records").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("순위").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("records_lazy_column").performScrollToNode(hasTestTag("open_league_modal_button"))
        composeTestRule.onNodeWithTag("open_league_modal_button").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_goals").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_info").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_settings").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("create_player_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("sound_toggle_settings_button"))
        composeTestRule.onNodeWithTag("sound_toggle_settings_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("quick_next_match_button"))
        composeTestRule.onNodeWithTag("quick_next_match_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("test_career_modal_button"))
        composeTestRule.onNodeWithTag("test_career_modal_button").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_home").performClick()
        composeTestRule.waitForIdle()
    }
}

