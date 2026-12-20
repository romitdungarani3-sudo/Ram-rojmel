package com.romit.ramrojmel.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.romit.ramrojmel.R
import com.romit.ramrojmel.data.db.TxType
import com.romit.ramrojmel.ui.components.BudgetProgressBar
import com.romit.ramrojmel.viewmodel.RojmelViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(viewModel: RojmelViewModel) {
    val transactions by viewModel.transactions.collectAsState()
    val budgets by viewModel.budgets.collectAsState()
    val currency by viewModel.currencySymbol.collectAsState()
    var showDrillDownDialog by remember { mutableStateOf(false) }

    val totalIncome = transactions.filter { it.type == TxType.INCOME }.sumOf { it.amount }
    val totalExpense = transactions.filter { it.type == TxType.EXPENSE }.sumOf { it.amount }
    val monthlyLimit = budgets.firstOrNull()?.monthlyLimit ?: 25000.0

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(modifier = Modifier.weight(1f)) {
                    Column(Modifier.padding(14.dp)) {
                        Text(stringResource(R.string.income), style = MaterialTheme.typography.bodyMedium)
                        Text("$currency${totalIncome.toInt()}", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleLarge)
                    }
                }
                Card(modifier = Modifier.weight(1f)) {
                    Column(Modifier.padding(14.dp)) {
                        Text(stringResource(R.string.expense), style = MaterialTheme.typography.bodyMedium)
                        Text("$currency${totalExpense.toInt()}", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }
        item { BudgetProgressBar(totalExpense, monthlyLimit, currency) { showDrillDownDialog = true } }
        items(transactions) { tx ->
            val dateStr = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(tx.timestamp))
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(tx.category, style = MaterialTheme.typography.titleMedium)
                        if (tx.note.isNotBlank()) Text(tx.note, style = MaterialTheme.typography.bodyMedium)
                        Text(dateStr, style = MaterialTheme.typography.bodySmall)
                    }
                    val sign = if (tx.type == TxType.INCOME) "+" else "-"
                    val color = if (tx.type == TxType.INCOME) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    Text("$sign$currency${tx.amount.toInt()}", color = color, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
    if (showDrillDownDialog) {
        AlertDialog(
            onDismissRequest = { showDrillDownDialog = false },
            confirmButton = { TextButton(onClick = { showDrillDownDialog = false }) { Text("OK") } },
            title = { Text("Period Drill-Down (${transactions.size} entries)") },
            text = { Text("Total Jama: $currency${totalIncome.toInt()}\nTotal Udhar: $currency${totalExpense.toInt()}\nNet Balance: $currency${(totalIncome - totalExpense).toInt()}") }
        )
    }
}
