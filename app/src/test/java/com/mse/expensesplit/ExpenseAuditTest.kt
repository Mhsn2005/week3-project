package com.mse.expensesplit

import com.mse.expensesplit.data.*
import org.junit.Assert.*
import org.junit.Test

class ExpenseAuditTest {
    private val sara = Member("sara", "Sara")
    private val ali = Member("ali", "Ali")
    private val nima = Member("nima", "Nima")
    private val members = listOf(sara, ali, nima)
    private val participants = members.map { it.id }

    @Test fun invalidAmountsAndEmptyTitle() {
        for (amount in listOf("", "0", "-1", "1.5", "9223372036854775808")) {
            assertNotNull(amount, ExpenseValidator.validate("Taxi", amount, sara.id, participants, members).amount)
        }
        assertNotNull(ExpenseValidator.validate("", "1", sara.id, participants, members).title)
        assertTrue(ExpenseValidator.validate("Taxi", Long.MAX_VALUE.toString(), sara.id, participants, members).valid)
    }

    @Test fun payerAndParticipantsMustBelongToGroup() {
        for (payer in listOf(null, "outside")) {
            assertNotNull(ExpenseValidator.validate("Taxi", "90000", payer, participants, members).payer)
        }
        for (selected in listOf(emptyList(), listOf("outside"), listOf(sara.id, "outside"))) {
            assertNotNull(ExpenseValidator.validate("Taxi", "90000", sara.id, selected, members).participants)
        }
    }

    @Test fun expensesAreIsolatedBetweenGroups() {
        val first = GroupStore.createGroup("First audit group")
        val second = GroupStore.createGroup("Second audit group")
        val payer = GroupStore.addMember(first.id, "Sara")
        val participant = GroupStore.addMember(first.id, "Ali")
        GroupStore.addMember(second.id, "Nima")
        val taxi = Expense(title = "Taxi", amount = 90000, paidById = payer.id, participantIds = listOf(participant.id))
        GroupStore.addExpense(first.id, taxi)
        assertEquals(listOf(taxi), GroupStore.groupById(first.id)!!.expenses)
        assertTrue(GroupStore.groupById(second.id)!!.expenses.isEmpty())
    }

    @Test fun aggregateOverflowDoesNotModifyReceipt() {
        val group = GroupStore.createGroup("Overflow audit")
        val payer = GroupStore.addMember(group.id, "Sara")
        val maximum = Expense(title = "Maximum", amount = Long.MAX_VALUE, paidById = payer.id, participantIds = listOf(payer.id))
        GroupStore.addExpense(group.id, maximum)
        val extra = Expense(title = "Extra", amount = 1, paidById = payer.id, participantIds = listOf(payer.id))
        assertThrows(IllegalArgumentException::class.java) { GroupStore.addExpense(group.id, extra) }
        assertEquals(listOf(maximum), GroupStore.groupById(group.id)!!.expenses)
    }

    @Test fun exactSettlementAndEmptyAndNoDebtStates() {
        assertTrue(SettlementCalculator.calculateTransfers(members, emptyList()).isEmpty())
        fun expense(title: String, amount: Long, payer: Member, selected: List<String> = participants) =
            Expense(title = title, amount = amount, paidById = payer.id, participantIds = selected)
        val taxi = expense("Taxi", 90000, sara)
        assertEquals(listOf(Transfer(ali.id, sara.id, 30000), Transfer(nima.id, sara.id, 30000)),
            SettlementCalculator.calculateTransfers(members, listOf(taxi)))
        val dinner = expense("Dinner", 60000, ali)
        assertEquals(150000L, listOf(taxi, dinner).sumOf { it.amount })
        assertEquals(listOf(Transfer(nima.id, sara.id, 40000), Transfer(nima.id, ali.id, 10000)),
            SettlementCalculator.calculateTransfers(members, listOf(taxi, dinner)))
        val indivisible = expense("Rounding", 100000, sara)
        assertEquals(listOf(Transfer(ali.id, sara.id, 33333), Transfer(nima.id, sara.id, 33333)),
            SettlementCalculator.calculateTransfers(members, listOf(indivisible)))
        assertTrue(SettlementCalculator.calculateTransfers(members, listOf(expense("Own", 1, sara, listOf(sara.id)))).isEmpty())
    }

    @Test fun exactAggregateLimitIsAccepted() {
        val group = GroupStore.createGroup("Exact limit audit")
        val payer = GroupStore.addMember(group.id, "Sara")
        val first = Expense(title = "First", amount = Long.MAX_VALUE - 1, paidById = payer.id, participantIds = listOf(payer.id))
        val last = Expense(title = "Last", amount = 1, paidById = payer.id, participantIds = listOf(payer.id))
        assertTrue(ExpenseValidator.validate(last.title, "1", payer.id, last.participantIds, listOf(payer), first.amount).valid)
        GroupStore.addExpense(group.id, first)
        GroupStore.addExpense(group.id, last)
        val saved = GroupStore.groupById(group.id)!!
        assertEquals(Long.MAX_VALUE, saved.expenses.sumOf { it.amount })
        assertTrue(SettlementCalculator.calculateTransfers(saved.members, saved.expenses).isEmpty())
        assertNotNull(ExpenseValidator.validate("Extra", "1", payer.id, listOf(payer.id), listOf(payer), Long.MAX_VALUE).amount)
    }
}
