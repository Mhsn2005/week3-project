package com.mse.expensesplit

import com.mse.expensesplit.data.*
import org.junit.Assert.*
import org.junit.Test

class ExpenseValidatorTest {
    private val sara = Member("sara", "Sara")
    private val ali = Member("ali", "Ali")
    private val members = listOf(sara, ali)

    @Test fun rejectZeroAmount() {
        assertNotNull(ExpenseValidator.validate("Taxi", "0", sara.id, listOf(ali.id), members).amount)
    }

    @Test fun rejectNoParticipants() {
        assertNotNull(ExpenseValidator.validate("Taxi", "90000", sara.id, emptyList(), members).participants)
    }

    @Test fun rejectBlankTitle() {
        assertNotNull(ExpenseValidator.validate(" ", "90000", sara.id, listOf(ali.id), members).title)
    }
}
