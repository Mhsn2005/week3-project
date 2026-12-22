package com.mse.expensesplit

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.mse.expensesplit.data.GroupStore
import com.mse.expensesplit.ui.screens.GroupScreen
import com.mse.expensesplit.ui.theme.ExpenseSplitTheme
import org.junit.Rule
import org.junit.Test

class ExpenseFormUiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun incompleteFormKeepsReceiptEmpty() {
        val group = GroupStore.createGroup("UI test")
        listOf("Sara", "Ali", "Nima").forEach { GroupStore.addMember(group.id, it) }
        compose.setContent { ExpenseSplitTheme { GroupScreen(group.id) } }
        compose.onNodeWithText("Save expense").performScrollTo().performClick()
        compose.onNodeWithText("Enter an expense title").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Enter a positive whole amount").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Select a payer").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Choose at least one group member").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Total: 0 tomans").performScrollTo().assertIsDisplayed()
    }
}
