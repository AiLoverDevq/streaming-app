package com.vesper.app.tv

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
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
}
