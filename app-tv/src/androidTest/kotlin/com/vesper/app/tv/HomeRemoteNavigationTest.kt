package com.vesper.app.tv

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalTestApi::class)
class HomeRemoteNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun dpadMovesFocusAndSelectOpensLocalPlayer() {
        composeRule.waitUntil(timeoutMillis = 15_000L) {
            composeRule.onAllNodesWithText("LOCAL TEST MEDIA", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Play local sample", useUnmergedTree = true).assertIsFocused()

        composeRule.onRoot().performKeyInput { pressKey(androidx.compose.ui.input.key.Key.DirectionRight) }
        composeRule.onNodeWithText("About", useUnmergedTree = true).assertIsFocused()

        composeRule.onRoot().performKeyInput { pressKey(androidx.compose.ui.input.key.Key.DirectionLeft) }
        composeRule.onNodeWithText("Play local sample", useUnmergedTree = true).assertIsFocused()
        composeRule.onRoot().performKeyInput { pressKey(androidx.compose.ui.input.key.Key.DirectionCenter) }

        composeRule.onNodeWithText("LOCAL PLAYBACK TEST", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("Generated local audio · no network required", useUnmergedTree = true).assertIsDisplayed()

        composeRule.runOnUiThread {
            composeRule.activity.onBackPressedDispatcher.onBackPressed()
        }
        composeRule.onNodeWithText("LOCAL TEST MEDIA", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("Play local sample", useUnmergedTree = true).assertIsFocused()
    }

    @Test
    fun detailsIsAFullScreenRouteAndBackRestoresHeroFocus() {
        composeRule.waitUntil(timeoutMillis = 15_000L) {
            composeRule.onAllNodesWithText("LOCAL TEST MEDIA", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onRoot().performKeyInput { pressKey(androidx.compose.ui.input.key.Key.DirectionRight) }
        composeRule.onRoot().performKeyInput { pressKey(androidx.compose.ui.input.key.Key.DirectionCenter) }

        composeRule.onNodeWithText("TITLE DETAILS", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("Signals from the North", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("Play local sample", useUnmergedTree = true).assertIsFocused()

        composeRule.runOnUiThread {
            composeRule.activity.onBackPressedDispatcher.onBackPressed()
        }
        composeRule.onNodeWithText("LOCAL TEST MEDIA", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("Play local sample", useUnmergedTree = true).assertIsFocused()
    }

    @Test
    fun browseOnlyTitleNeverShowsAPlayAction() {
        composeRule.waitUntil(timeoutMillis = 15_000L) {
            composeRule.onAllNodesWithText("The Quiet Atlas", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("The Quiet Atlas").performClick()

        composeRule.onNodeWithText(
            "Playback is not available for this browse-only title in this local build.",
            useUnmergedTree = true,
        ).assertIsDisplayed()
        composeRule.onAllNodesWithText("Play local sample", useUnmergedTree = true).assertCountEquals(0)
    }

    @Test
    fun favoritedTitleAppearsInMyList() {
        composeRule.waitUntil(timeoutMillis = 15_000L) {
            composeRule.onAllNodesWithText("The Quiet Atlas", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("The Quiet Atlas").performClick()
        val alreadySaved = composeRule.onAllNodesWithText("Remove from My List", useUnmergedTree = true)
            .fetchSemanticsNodes().isNotEmpty()
        if (alreadySaved) {
            composeRule.onNodeWithText("Remove from My List", useUnmergedTree = true).performClick()
        }
        composeRule.onNodeWithText("Add to My List", useUnmergedTree = true).performClick()

        composeRule.runOnUiThread {
            composeRule.activity.onBackPressedDispatcher.onBackPressed()
        }
        composeRule.onNodeWithText("My List", useUnmergedTree = true).performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithText("The Quiet Atlas", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("The Quiet Atlas", useUnmergedTree = true).assertIsDisplayed()
    }

}
