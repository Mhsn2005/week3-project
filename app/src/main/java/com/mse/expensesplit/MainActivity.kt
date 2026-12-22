package com.mse.expensesplit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import com.mse.expensesplit.ui.screens.GroupScreen
import com.mse.expensesplit.ui.screens.HomeScreen
import com.mse.expensesplit.ui.theme.ExpenseSplitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ExpenseSplitTheme {
                var groupId by rememberSaveable { mutableStateOf<String?>(null) }
                BackHandler(groupId != null) { groupId = null }
                val id = groupId
                if (id == null) HomeScreen { groupId = it } else GroupScreen(id)
            }
        }
    }
}
