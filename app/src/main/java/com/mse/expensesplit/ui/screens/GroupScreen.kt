package com.mse.expensesplit.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.mse.expensesplit.data.*
import com.mse.expensesplit.ui.components.*
import com.mse.expensesplit.ui.theme.Dimens
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupScreen(groupId: String) {
    val group = GroupStore.groupById(groupId)
    Scaffold(topBar = { TopAppBar(title = { Text(group?.name ?: "Group") }) }) { padding ->
        if (group == null) {
            Text("Group not found", Modifier.padding(padding))
        } else {
            Column(
                Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
                    .padding(Dimens.ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(Dimens.spacingMd)
            ) {
                var memberName by rememberSaveable { mutableStateOf("") }
                var memberError by rememberSaveable { mutableStateOf(false) }
                Text("Members", style = MaterialTheme.typography.titleLarge)
                if (group.members.isEmpty()) Text("No members yet")
                else Text(group.members.joinToString { it.name })
                TextInput("Member name", memberName, { memberName = it; memberError = false })
                if (memberError) ErrorText("Enter a member name")
                SecondaryButton("Add member", {
                    memberError = memberName.isBlank()
                    if (!memberError) {
                        GroupStore.addMember(groupId, memberName.trim())
                        memberName = ""
                    }
                }, Modifier.fillMaxWidth())

                HorizontalDivider()
                Text("Add expense", style = MaterialTheme.typography.titleLarge)
                ExpenseForm(group)
                HorizontalDivider()
                Receipt(group)
            }
        }
    }
}

@Composable
private fun ExpenseForm(group: Group) {
    var title by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    var payer by rememberSaveable { mutableStateOf<String?>(null) }
    var participants by remember { mutableStateOf(setOf<String>()) }
    var attempted by rememberSaveable { mutableStateOf(false) }
    val errors = ExpenseValidator.validate(title, amount, payer, participants.toList(), group.members, group.expenses.sumOf { it.amount })
    val labels = group.members.mapIndexed { index, member ->
        if (group.members.count { it.name == member.name } > 1) "${member.name} (${index + 1})" else member.name
    }
    TextInput("Expense title", title, { title = it })
    if (attempted) errors.title?.let { ErrorText(it) }
    NumberInput("Amount (tomans)", amount, { amount = it })
    if (attempted) errors.amount?.let { ErrorText(it) }
    SelectInput("Payer", labels, group.members.indexOfFirst { it.id == payer }.let { labels.getOrNull(it) },
        { choice -> payer = group.members[labels.indexOf(choice)].id }, Modifier.fillMaxWidth(),
        enabled = group.members.isNotEmpty())
    if (attempted) errors.payer?.let { ErrorText(it) }
    Text("Participants", style = MaterialTheme.typography.titleMedium)
    group.members.forEach { member ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(member.id in participants, { checked ->
                participants = if (checked) participants + member.id else participants - member.id
            })
            Text(member.name)
        }
    }
    if (attempted) errors.participants?.let { ErrorText(it) }
    PrimaryButton("Save expense", {
        attempted = true
        if (errors.valid) {
            GroupStore.addExpense(group.id, Expense(title = title.trim(), amount = amount.toLong(),
                paidById = checkNotNull(payer), participantIds = group.members.filter { it.id in participants }.map { it.id }))
            title = ""; amount = ""; payer = null; participants = emptySet(); attempted = false
        }
    }, Modifier.fillMaxWidth())
}

@Composable
private fun ErrorText(message: String) {
    Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun Receipt(group: Group) {
    val format = NumberFormat.getIntegerInstance(Locale.US)
    fun name(id: String) = group.members.firstOrNull { it.id == id }?.name ?: id
    Text("Receipt", style = MaterialTheme.typography.titleLarge)
    val transfers = SettlementCalculator.calculateTransfers(group.members, group.expenses)
    if (group.expenses.isEmpty()) Text("No expenses yet")
    group.expenses.forEach { expense ->
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(Dimens.spacingMd)) {
                Text(expense.title, style = MaterialTheme.typography.titleMedium)
                Text("${format.format(expense.amount)} tomans · Paid by ${name(expense.paidById)}")
                Text("Shared by: ${expense.participantIds.joinToString { name(it) }}")
            }
        }
    }
    Text("Total: ${format.format(group.expenses.sumOf { it.amount })} tomans",
        style = MaterialTheme.typography.titleMedium)
    Text("Settlement", style = MaterialTheme.typography.titleLarge)
    if (transfers.isEmpty()) Text("No debts")
    transfers.forEach { transfer ->
        Text("${name(transfer.fromId)} → ${name(transfer.toId)}: ${format.format(transfer.amount)} tomans")
    }
}
