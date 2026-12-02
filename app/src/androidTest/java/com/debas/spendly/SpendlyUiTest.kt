package com.debas.spendly

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SpendlyUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun expenseCanBeAddedAndAppearsOnHome() {
        composeRule.onNodeWithTag("add_expense_fab").performClick()
        composeRule.onNodeWithTag("amount_input").performTextInput("432.09")
        composeRule.onNodeWithTag("save_expense").performScrollTo().performClick()

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("432.09", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onAllNodesWithText("432.09", substring = true).onFirst().assertExists()
    }

    @Test
    fun monthlyBudgetShowsProgressOnHome() {
        composeRule.onNodeWithText("Settings").performClick()
        composeRule.onNodeWithTag("budget_input")
            .performScrollTo()
            .performTextReplacement("6789")
        composeRule.onNodeWithTag("save_budget").performScrollTo().performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Current budget", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("Home").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("left this month", substring = true)
                .fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithText("over budget", substring = true)
                    .fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun insightsScreenIsReachable() {
        composeRule.onNodeWithText("Insights").performClick()
        composeRule.onNodeWithText("Last 6 months").assertExists()
        composeRule.onNodeWithText("By category").assertExists()
    }

    @Test
    fun datePickerOpensFromEditor() {
        composeRule.onNodeWithTag("add_expense_fab").performClick()
        composeRule.onNodeWithTag("date_row").performScrollTo().performClick()
        composeRule.onNodeWithText("Select date").assertExists()
    }
}
