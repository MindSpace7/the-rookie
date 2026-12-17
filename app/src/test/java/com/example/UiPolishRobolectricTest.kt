package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class UiPolishRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    private fun waitForTag(tag: String) {
        composeTestRule.waitUntil(timeoutMillis = 4_000) {
            composeTestRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.waitForIdle()
    }

    @Test
    fun homeNatRankSettingsLeagueInfoAndInfoStatsPolishWorkEndToEnd() {
        waitForTag("home_nat_badge")

        // 0. Console-grade PBR hero viewport: 15% reduced heightIn(min = 224.dp) with zero HUD clipping + default batter pose + cap/chest crests & number
        val heroBounds = composeTestRule.onNodeWithTag("home_hero_viewport").fetchSemanticsNode().boundsInRoot
        val heroHeightDp = with(composeTestRule.density) { (heroBounds.bottom - heroBounds.top).toDp().value }
        assertTrue("Expected hero viewport height >= 224dp, got $heroHeightDp", heroHeightDp >= 223.5f)
        val natBounds = composeTestRule.onNodeWithTag("home_nat_badge").fetchSemanticsNode().boundsInRoot
        val radarBounds = composeTestRule.onNodeWithTag("home_radar_pod").fetchSemanticsNode().boundsInRoot
        val statsBounds = composeTestRule.onNodeWithTag("home_mini_stats_card").fetchSemanticsNode().boundsInRoot
        assertTrue("HUD badges/stats must stay inside hero viewport", natBounds.bottom <= heroBounds.bottom + 1f && radarBounds.bottom <= heroBounds.bottom + 1f && statsBounds.bottom <= heroBounds.bottom + 1f)
        composeTestRule.onNodeWithTag("hero_pbr_batter").assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodesWithTag("hero_pbr_pitcher").fetchSemanticsNodes().size)
        composeTestRule.onNodeWithTag("hero_cap_crest").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hero_chest_crest").assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodesWithTag("hero_jersey_number").fetchSemanticsNodes().size)

        // 1. Home viewport badges & national ranking popup (Top 20 + My Character)
        composeTestRule.onNodeWithTag("home_league_pill").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_coach_care_badge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_nat_badge").assertIsDisplayed().performClick()
        waitForTag("nat_rank_popup_dialog")
        composeTestRule.onNodeWithTag("nat_rank_popup_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nat_rank_popup_list").performScrollToNode(hasTestTag("nat_outside_top20_divider"))
        composeTestRule.onNodeWithTag("nat_outside_top20_divider").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nat_popup_chip_SP").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nat_rank_popup_list").performScrollToNode(hasTestTag("nat_pinned_my_row"))
        composeTestRule.onNodeWithTag("nat_pinned_my_row").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nat_rank_popup_close").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(0, composeTestRule.onAllNodesWithTag("nat_rank_popup_dialog").fetchSemanticsNodes().size)

        // 2. Settings League Info inline summary & "세계 리그 정보" modal
        composeTestRule.onNodeWithTag("nav_settings").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("settings_league_info_summary"))
        composeTestRule.onNodeWithTag("settings_league_info_summary").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("settings_league_info_button"))
        composeTestRule.onNodeWithTag("settings_league_info_button").assertIsDisplayed().performClick()
        waitForTag("league_modal_close")
        composeTestRule.onNodeWithTag("league_modal_close").assertIsDisplayed()
        composeTestRule.onNodeWithText("세계 리그 정보").assertIsDisplayed()
        composeTestRule.onNodeWithTag("league_modal_lazy_column").performScrollToNode(hasTestTag("world_league_roadmap_card"))
        composeTestRule.onNodeWithTag("world_league_roadmap_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("league_modal_close").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(0, composeTestRule.onAllNodesWithTag("league_modal_close").fetchSemanticsNodes().size)

        // 3. Info tab: profile details deleted, "올해" legend without "(XX년)", and GradeBadge on Skills/Items
        composeTestRule.onNodeWithTag("nav_info").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("info_compact_profile_card").assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodesWithTag("info_player_profile_details").fetchSemanticsNodes().size)
        composeTestRule.onNodeWithTag("info_stats_lazy_column").performScrollToNode(hasText("올해", substring = false))
        assertTrue(composeTestRule.onAllNodesWithText("올해", substring = false).fetchSemanticsNodes().isNotEmpty())
        assertEquals(0, composeTestRule.onAllNodesWithText("올해(", substring = true).fetchSemanticsNodes().size)

        composeTestRule.onNodeWithText("아이템").performClick()
        composeTestRule.waitForIdle()
        assertTrue(composeTestRule.onAllNodesWithText("브론즈", substring = false).fetchSemanticsNodes().isNotEmpty())

        // 4. Switch character role to Pitcher and confirm PBR hero viewport auto-switches to pitcher pose
        composeTestRule.onNodeWithTag("nav_settings").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_lazy_column").performScrollToNode(hasTestTag("create_player_button"))
        composeTestRule.onNodeWithTag("create_player_button").assertIsDisplayed().performClick()
        waitForTag("create_role_pitcher")
        composeTestRule.onNodeWithTag("create_role_pitcher").performClick()
        composeTestRule.onNodeWithTag("create_player_next_profile").performClick()
        waitForTag("create_player_confirm")
        composeTestRule.onNodeWithTag("create_player_confirm").performClick()
        waitForTag("hero_pbr_pitcher")
        composeTestRule.onNodeWithTag("hero_pbr_pitcher").assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodesWithTag("hero_pbr_batter").fetchSemanticsNodes().size)
        composeTestRule.onNodeWithTag("hero_cap_crest").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hero_chest_crest").assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodesWithTag("hero_jersey_number").fetchSemanticsNodes().size)

        // 5. Records screen: sortable batter & pitcher leaderboard headers
        composeTestRule.onNodeWithTag("nav_records").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("순위").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("standings_chip_batter").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("sort_bat_avg").assertIsDisplayed()
        composeTestRule.onNodeWithTag("sort_bat_rbi").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("sort_bat_hr").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("standings_chip_pitcher").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("sort_pit_era").assertIsDisplayed()
        composeTestRule.onNodeWithTag("sort_pit_so").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
    }

    @Test
    fun skillCardsCoreFacilitiesAndHomeHudIconsWorkEndToEnd() {
        waitForTag("home_sound_toggle")
        composeTestRule.onNodeWithTag("home_sound_toggle").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_sound_toggle").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        // Navigate to Info -> Stats tab -> verify equipped skill strip and open tooltip dialog
        composeTestRule.onNodeWithTag("nav_info").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("info_stats_lazy_column").performScrollToNode(hasTestTag("info_equipped_skills_strip"))
        composeTestRule.onNodeWithTag("info_equipped_skills_strip").assertIsDisplayed()
        composeTestRule.onNodeWithTag("info_equipped_skill_u_1").assertIsDisplayed().performClick()
        waitForTag("skill_tooltip_dialog")
        composeTestRule.onNodeWithTag("skill_tooltip_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("skill_tooltip_close").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(0, composeTestRule.onAllNodesWithTag("skill_tooltip_dialog").fetchSemanticsNodes().size)

        // Navigate to 아이템 -> 훈련 시설 (20종) -> verify core 3D facilities & trigger training
        composeTestRule.onNodeWithText("아이템").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("훈련 시설 (20종)").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("core_facility_card_batting").assertIsDisplayed()
        composeTestRule.onNodeWithTag("core_facility_train_batting").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("core_facility_upgrade_batting").assertIsDisplayed()
    }
}
