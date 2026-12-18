package com.example.receipted

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import android.Manifest
import androidx.test.rule.GrantPermissionRule
import org.junit.Rule
import org.junit.Test
import androidx.compose.ui.test.performTextClearance

// runs the real app on the emulator and taps through it like a user would
class ReceiptedAppTest {

    // allow notifications before the app starts, so android's permission popup doesn't cover the app during a test
    @get:Rule(order = 0)
    val notificationPermission: GrantPermissionRule = GrantPermissionRule.grant(Manifest.permission.POST_NOTIFICATIONS)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    // --- navigation ---

    @Test
    fun appOpens_onHomeScreen() {
        composeTestRule.onNodeWithText("Budgets").assertIsDisplayed()
        composeTestRule.onNodeWithText("Coming up").assertIsDisplayed()
    }

    @Test
    fun billsTab_opensBillsAndSubscriptions() {
        composeTestRule.onNodeWithTag("tab_Bills").performClick()
        composeTestRule.onNodeWithText("Bills & Subscriptions").assertIsDisplayed()
    }

    @Test
    fun settingsIcon_opensSettings() {
        composeTestRule.onNodeWithContentDescription("Settings").performClick()
        composeTestRule.onNodeWithText("Categories and monthly budgets").assertIsDisplayed()
    }

    // --- add expense form ---

    @Test
    fun addExpense_saveDisabledUntilFormIsFilled() {
        composeTestRule.onNodeWithContentDescription("Add expense").performClick()
        composeTestRule.onNodeWithText("Save").assertIsNotEnabled()

        fillInExpense("Test coffee")

        composeTestRule.onNodeWithText("Save").assertIsEnabled()
    }

    @Test
    fun addExpense_titleTypedThenCleared_showsTitleError() {
        composeTestRule.onNodeWithContentDescription("Add expense").performClick()
        // typing in another field doesn't show the title error yet
        composeTestRule.onNodeWithText("Amount").performTextInput("3.50")
        composeTestRule.onNodeWithText("Enter a title").assertDoesNotExist()
        // typing in the title then clearing it does
        composeTestRule.onNodeWithText("Title").performTextInput("Coffee")
        composeTestRule.onNodeWithText("Title").performTextClearance()
        composeTestRule.onNodeWithText("Enter a title").assertIsDisplayed()
    }

    @Test
    fun addExpense_cancelWithChanges_asksToDiscard() {
        composeTestRule.onNodeWithContentDescription("Add expense").performClick()
        composeTestRule.onNodeWithText("Title").performTextInput("Test coffee")
        composeTestRule.onNodeWithText("Cancel").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Discard changes?").assertIsDisplayed()
    }

    @Test
    fun addExpense_save_showsInExpensesList() {
        // a different title every run, so it can't match an old test expense
        val title = "UI test ${System.currentTimeMillis()}"

        composeTestRule.onNodeWithContentDescription("Add expense").performClick()
        fillInExpense(title)
        composeTestRule.onNodeWithText("Save").performScrollTo().performClick()

        composeTestRule.onNodeWithTag("tab_Expenses").performClick()
        composeTestRule.onNodeWithText(title).assertIsDisplayed()
    }

    // types a title and amount and picks the Groceries category
    private fun fillInExpense(title: String) {
        composeTestRule.onNodeWithText("Title").performTextInput(title)
        composeTestRule.onNodeWithText("Amount").performTextInput("3.50")
        composeTestRule.onNodeWithText("Category").performClick()
        composeTestRule.onNodeWithText("Groceries").performClick()
    }
}