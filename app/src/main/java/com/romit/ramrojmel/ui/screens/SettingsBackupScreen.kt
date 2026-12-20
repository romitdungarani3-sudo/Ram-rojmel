package com.romit.ramrojmel.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.romit.ramrojmel.R
import com.romit.ramrojmel.data.security.BackupManager
import com.romit.ramrojmel.viewmodel.RojmelViewModel

@Composable
fun SettingsBackupScreen(viewModel: RojmelViewModel) {
    val context = LocalContext.current
    val currency by viewModel.currencySymbol.collectAsState()
    var backupPassword by remember { mutableStateOf("ramrojmel2026") }
    var peerIp by remember { mutableStateOf("192.168.1.") }
    var statusMessage by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(stringResource(R.string.currency), style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("₹", "$", "€", "£", "GHS").forEach { sym ->
                FilterChip(selected = currency == sym, onClick = { viewModel.setCurrency(sym) }, label = { Text(sym) })
            }
        }
        HorizontalDivider()
        OutlinedTextField(value = backupPassword, onValueChange = { backupPassword = it }, label = { Text("Backup Password") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = {
            val res = BackupManager.exportEncryptedBackup(context, backupPassword)
            statusMessage = res.fold(onSuccess = { "Saved: ${it.name}" }, onFailure = { "Error: ${it.message}" })
        }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.export_backup)) }

        HorizontalDivider()
        Text(stringResource(R.string.wifi_sync), style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(value = peerIp, onValueChange = { peerIp = it }, label = { Text("Receiver Local IP") }, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = {
                statusMessage = "Listening on Port 8988..."
                BackupManager.startLocalWifiReceiver(context, backupPassword) { statusMessage = if (it) "Received!" else "Sync Error" }
            }) { Text("Receive (Host)") }
            Button(onClick = {
                BackupManager.sendLocalWifiBackup(context, peerIp, backupPassword) { statusMessage = if (it) "Sent!" else "Failed IP" }
            }) { Text("Send Backup") }
        }
        if (statusMessage.isNotBlank()) Text(statusMessage, color = MaterialTheme.colorScheme.primary)
    }
}
