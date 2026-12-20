package com.romit.ramrojmel.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.romit.ramrojmel.R
import com.romit.ramrojmel.data.security.KeystoreManager

@Composable
fun LockScreen(onTriggerBiometric: () -> Unit, onUnlockSuccess: () -> Unit) {
    val context = LocalContext.current
    var pinInput by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { onTriggerBiometric() }
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(56.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.unlock_title), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.unlock_subtitle), style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(24.dp))
            OutlinedTextField(
                value = pinInput,
                onValueChange = { pinInput = it; if (it == KeystoreManager.getPin(context)) onUnlockSuccess() },
                label = { Text("Fallback PIN (Default: 1234)") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
            )
            Spacer(Modifier.height(16.dp))
            Button(onClick = onTriggerBiometric) { Text(stringResource(R.string.unlock_btn)) }
        }
    }
}
