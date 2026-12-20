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
import com.romit.ramrojmel.viewmodel.RojmelViewModel

@Composable
fun WalletsLoansScreen(viewModel: RojmelViewModel) {
    val wallets by viewModel.wallets.collectAsState()
    val loans by viewModel.loans.collectAsState()
    val chitFunds by viewModel.chitFunds.collectAsState()
    val currency by viewModel.currencySymbol.collectAsState()
    var personName by remember { mutableStateOf("") }
    var loanAmt by remember { mutableStateOf("") }
    var chitName by remember { mutableStateOf("") }
    var chitAmt by remember { mutableStateOf("") }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text(stringResource(R.string.wallets), style = MaterialTheme.typography.titleLarge) }
        items(wallets) { w ->
            Card(Modifier.fillMaxWidth()) { Row(Modifier.padding(14.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(w.name); Text("$currency${w.balance.toInt()}") } }
        }
        item {
            HorizontalDivider(); Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.loans), style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = personName, onValueChange = { personName = it }, label = { Text("Name / નામ") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = loanAmt, onValueChange = { loanAmt = it }, label = { Text("Amount") }, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { val a = loanAmt.toDoubleOrNull() ?: 0.0; if (personName.isNotBlank() && a > 0) { viewModel.addLoan(personName, a, true, "Lent"); personName = ""; loanAmt = "" } }) { Text("+ Lent (લેવાના)") }
                OutlinedButton(onClick = { val a = loanAmt.toDoubleOrNull() ?: 0.0; if (personName.isNotBlank() && a > 0) { viewModel.addLoan(personName, a, false, "Borrowed"); personName = ""; loanAmt = "" } }) { Text("+ Borrowed (દેવાના)") }
            }
        }
        items(loans) { l ->
            Card(Modifier.fillMaxWidth()) { Row(Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("${l.personName} (${if (l.isLentByMe) "લેવાના" else "દેવાના"})"); Text("$currency${l.amount.toInt()}") } }
        }
        item {
            HorizontalDivider(); Spacer(Modifier.height(8.dp))
            Text(stringResource(R.string.chit_funds), style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = chitName, onValueChange = { chitName = it }, label = { Text("Bhishi Name") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = chitAmt, onValueChange = { chitAmt = it }, label = { Text("Monthly ₹") }, modifier = Modifier.weight(1f))
            }
            Button(onClick = { val a = chitAmt.toDoubleOrNull() ?: 0.0; if (chitName.isNotBlank() && a > 0) { viewModel.addChitFund(chitName, a, 12, 1); chitName = ""; chitAmt = "" } }) { Text("+ Add Savings Circle / ભીસી") }
        }
        items(chitFunds) { c ->
            Card(Modifier.fillMaxWidth()) { Row(Modifier.padding(12.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("${c.groupName} (${c.paidMonths}/${c.totalMonths})"); Text("$currency${c.monthlyInstallment.toInt()}/mo") } }
        }
    }
}
