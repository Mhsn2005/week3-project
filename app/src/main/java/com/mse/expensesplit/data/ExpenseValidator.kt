package com.mse.expensesplit.data

data class ExpenseErrors(
    val title: String? = null,
    val amount: String? = null,
    val payer: String? = null,
    val participants: String? = null
) {
    val valid: Boolean get() = listOf(title, amount, payer, participants).all { it == null }
}

object ExpenseValidator {
    fun validate(title: String, amountText: String, payerId: String?, participantIds: List<String>, members: List<Member>): ExpenseErrors {
        val ids = members.map { it.id }.toSet()
        return ExpenseErrors(
            title = if (title.isBlank()) "Enter an expense title" else null,
            amount = if ((amountText.toLongOrNull() ?: 0L) <= 0L) "Enter a positive whole amount" else null,
            payer = if (payerId !in ids) "Select a payer" else null,
            participants = if (participantIds.isEmpty() || participantIds.any { it !in ids }) "Choose at least one group member" else null
        )
    }
}



