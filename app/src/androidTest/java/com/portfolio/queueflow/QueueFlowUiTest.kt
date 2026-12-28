package com.portfolio.queueflow

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.portfolio.queueflow.MainActivity
import org.junit.Rule
import org.junit.Test

class QueueFlowUiTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private fun openDemoRoles() {
        rule.waitUntil(5_000) {
            rule.onAllNodesWithText("Get started").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("Get started").performClick()
        rule.onNodeWithTag("login_email").performTextInput("demo@queueflow.app")
        rule.onNodeWithTag("login_password").performTextInput("demo1234")
        rule.onNodeWithTag("login_sign_in").performScrollTo().performClick()
        rule.waitUntil(5_000) {
            rule.onAllNodesWithText("Continue as customer").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("Continue as customer").assertIsDisplayed()
    }

    @Test fun customerCanJoin() {
        openDemoRoles()
        rule.onNodeWithText("Continue as customer").performClick()
        rule.waitUntil(5_000) {
            rule.onAllNodesWithText("Central Clinic").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("Central Clinic").performClick()
        rule.onAllNodesWithText("Join queue")[0].performClick()
        rule.onNodeWithTag("confirm_join").performClick()
        rule.onNodeWithText("Your active token").assertIsDisplayed()
    }
    @Test fun staffCanCallNext() {
        openDemoRoles()
        rule.onNodeWithText("Continue as staff").performClick()
        rule.onNodeWithTag("call_next").assertIsDisplayed()
        rule.onNodeWithText("Add demo customer").performClick()
        rule.waitUntil(5_000) {
            rule.onAllNodesWithText("Waiting").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithTag("call_next").performClick()
        rule.waitUntil(5_000) {
            rule.onAllNodesWithText("Start service").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test fun loginBackReturnsToSplash() {
        rule.onNodeWithText("Get started").performClick()
        rule.onNodeWithTag("login_sign_in").assertIsDisplayed()
        rule.waitForIdle()
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.onNodeWithText("Get started").assertIsDisplayed()
    }

    @Test fun roleSwitchClearsCustomerBackStack() {
        openDemoRoles()
        rule.onNodeWithText("Continue as customer").performClick()
        rule.waitUntil(5_000) {
            rule.onAllNodesWithText("Central Clinic").fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("Central Clinic").performClick()
        rule.onAllNodesWithText("Join queue")[0].performClick()
        rule.onNodeWithTag("confirm_join").performClick()
        rule.waitUntil(5_000) {
            rule.onAllNodesWithText("Your active token").fetchSemanticsNodes().isNotEmpty()
        }
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.onNodeWithText("Find a branch").assertIsDisplayed()
        rule.onNodeWithText("Settings").performClick()
        rule.onNodeWithText("Continue as staff").performClick()
        rule.onNodeWithText("Staff dashboard").assertIsDisplayed()
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.onNodeWithText("Choose your role").assertIsDisplayed()
    }
}
