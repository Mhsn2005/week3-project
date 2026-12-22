package com.mse.expensesplit

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.mse.expensesplit.data.Expense
import com.mse.expensesplit.data.GroupStore
import com.mse.expensesplit.ui.screens.GroupScreen
import com.mse.expensesplit.ui.theme.ExpenseSplitTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class ExpenseAuditUiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun emptyAndWhitespaceMemberNamesAreRejected() {
        val group = GroupStore.createGroup("Blank member audit")
        compose.setContent { ExpenseSplitTheme { GroupScreen(group.id) } }
        compose.onNodeWithText("Add member").performClick()
        compose.onNodeWithText("Enter a member name").assertIsDisplayed()
        compose.onNode(hasSetTextAction() and hasText("Member name")).performTextReplacement("   ")
        compose.onNodeWithText("Add member").performClick()
        compose.onNodeWithText("Enter a member name").assertIsDisplayed()
        compose.runOnIdle { assertTrue(GroupStore.groupById(group.id)!!.members.isEmpty()) }
    }

    @Test fun invalidSubmissionPreservesReceiptAndOtherGroupMembersAreAbsent() {
        val group = GroupStore.createGroup("Receipt audit")
        val sara = GroupStore.addMember(group.id, "Sara")
        val outside = GroupStore.createGroup("Other audit")
        GroupStore.addMember(outside.id, "Outside only")
        val saved = Expense(title = "Own fare", amount = 100, paidById = sara.id, participantIds = listOf(sara.id))
        GroupStore.addExpense(group.id, saved)
        compose.setContent { ExpenseSplitTheme { GroupScreen(group.id) } }
        compose.onNodeWithText("Outside only").assertDoesNotExist()
        compose.onNodeWithText("Payer").performScrollTo().performClick()
        compose.onNodeWithText("Outside only").assertDoesNotExist()
        compose.onNode(hasText("Sara") and hasClickAction()).performClick()
        compose.onNodeWithText("Save expense").performScrollTo().performClick()
        compose.onNodeWithText("Total: 100 tomans").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("No debts").performScrollTo().assertIsDisplayed()
        compose.runOnIdle {
            assertEquals(listOf(saved), GroupStore.groupById(group.id)!!.expenses)
            assertTrue(GroupStore.groupById(outside.id)!!.expenses.isEmpty())
        }
    }
}
