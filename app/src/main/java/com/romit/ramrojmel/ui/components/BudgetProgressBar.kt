package com.romit.ramrojmel.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.romit.ramrojmel.R

@Composable
fun BudgetProgressBar(spent: Double, limit: Double, currency: String, onDrillDownClick: () -> Unit) {
    val progress = if (limit > 0) (spent / limit).toFloat().coerceIn(0f, 1f) else 0f
    val barColor = when {
        progress >= 0.9f -> MaterialTheme.colorScheme.error
        progress >= 0.7f -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.primary
    }
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onDrillDownClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.budget_vs_spending), style = MaterialTheme.typography.titleMedium)
                Text("$currency${spent.toInt()} / $currency${limit.toInt()}", color = barColor)
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(10.dp), color = barColor)
            Spacer(Modifier.height(6.dp))
            Text("Tap to view all transactions in this period • વિગત જોવા ટેપ કરો", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
