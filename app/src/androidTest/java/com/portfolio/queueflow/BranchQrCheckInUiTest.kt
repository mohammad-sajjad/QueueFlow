package com.portfolio.queueflow

import androidx.activity.compose.setContent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.portfolio.queueflow.data.checkin.BranchQrScanner
import com.portfolio.queueflow.domain.queue.Token
import com.portfolio.queueflow.domain.queue.TokenStatus
import com.portfolio.queueflow.feature.customer.CheckInScreen
import com.portfolio.queueflow.ui.theme.QueueTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class BranchQrCheckInUiTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test fun scannedCodeUsesTheSameCheckInSubmission() {
        var submittedCode: String? = null
        val token = Token("token-1", "central", "service-1", "customer-1", 1, TokenStatus.WAITING, 0, 1)
        val scanner = object : BranchQrScanner {
            override suspend fun scan() = "queueflow://branch/central"
        }

        rule.runOnUiThread {
            rule.activity.setContent {
                QueueTheme {
                    CheckInScreen(token, false, scanner, { submittedCode = it }, {})
                }
            }
        }

        rule.onNodeWithTag("scan_branch_qr").performClick()
        rule.waitUntil(5_000) { submittedCode != null }
        assertEquals("queueflow://branch/central", submittedCode)
        rule.onNodeWithText("Branch code").assertIsDisplayed()
    }
}
