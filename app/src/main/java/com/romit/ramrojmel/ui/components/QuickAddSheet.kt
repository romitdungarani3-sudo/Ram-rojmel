package com.romit.ramrojmel.ui.components

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.romit.ramrojmel.R
import com.romit.ramrojmel.data.db.TxType
import com.romit.ramrojmel.data.voice.VoiceParser

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddSheet(onDismiss: () -> Unit, onSave: (Double, TxType, String, String, Boolean) -> Unit) {
    var amountText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("General / સામાન્ય") }
    var note by remember { mutableStateOf("") }
    var txType by remember { mutableStateOf(TxType.EXPENSE) }
    var isRecurring by remember { mutableStateOf(false) }

    val speechLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                val parsed = VoiceParser.parse(spoken)
                if (parsed.amount > 0) amountText = parsed.amount.toInt().toString()
                txType = parsed.type; category = parsed.category; note = parsed.note
            }
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.add_entry), style = MaterialTheme.typography.titleLarge)
                FilledTonalIconButton(onClick = {
                    val isGujarati = AppCompatDelegate.getApplicationLocales().toLanguageTags().startsWith("gu")
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (isGujarati) "gu-IN" else "en-IN")
                    }
                    speechLauncher.launch(intent)
                }) { Icon(Icons.Default.Mic, contentDescription = "Voice") }
            }
            Text(stringResource(R.string.voice_hint), style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = txType == TxType.EXPENSE, onClick = { txType = TxType.EXPENSE }, label = { Text(stringResource(R.string.expense)) })
                FilterChip(selected = txType == TxType.INCOME, onClick = { txType = TxType.INCOME }, label = { Text(stringResource(R.string.income)) })
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = amountText, onValueChange = { amountText = it }, label = { Text(stringResource(R.string.amount)) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text(stringResource(R.string.category)) }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text(stringResource(R.string.note)) }, modifier = Modifier.fillMaxWidth())
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = isRecurring, onCheckedChange = { isRecurring = it })
                Text("Recurring Bill / નિયમિત બિલ")
            }
            Button(onClick = {
                val amt = amountText.toDoubleOrNull() ?: 0.0
                if (amt > 0) { onSave(amt, txType, category, note, isRecurring); onDismiss() }
            }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.save)) }
            Spacer(Modifier.height(24.dp))
        }
    }
}
