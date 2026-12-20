package com.romit.ramrojmel

import android.Manifest
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.romit.ramrojmel.ui.components.LanguageToggle
import com.romit.ramrojmel.ui.components.QuickAddSheet
import com.romit.ramrojmel.ui.screens.*
import com.romit.ramrojmel.ui.theme.RamRojmelTheme
import com.romit.ramrojmel.viewmodel.RojmelViewModel

class MainActivity : AppCompatActivity() {
    private var isUnlockedState = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {}.launch(Manifest.permission.RECORD_AUDIO)
        setContent {
            RamRojmelTheme {
                val unlocked by isUnlockedState
                if (!unlocked) {
                    LockScreen(onTriggerBiometric = { promptBiometric() }, onUnlockSuccess = { isUnlockedState.value = true })
                } else {
                    MainAppScaffold()
                }
            }
        }
    }

    private fun promptBiometric() {
        val manager = BiometricManager.from(this)
        if (manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) != BiometricManager.BIOMETRIC_SUCCESS) return
        val prompt = BiometricPrompt(this, ContextCompat.getMainExecutor(this), object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result); isUnlockedState.value = true
            }
        })
        prompt.authenticate(BiometricPrompt.PromptInfo.Builder().setTitle(getString(R.string.unlock_title)).setNegativeButtonText("Use PIN").build())
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScaffold(viewModel: RojmelViewModel = viewModel()) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }, actions = { LanguageToggle() }) },
        floatingActionButton = {
            if (selectedTab == 0) FloatingActionButton(onClick = { showAddSheet = true }) { Icon(Icons.Default.Add, contentDescription = "Add") }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(selected = selectedTab == 0, onClick = { selectedTab = 0 }, icon = { Icon(Icons.Default.AccountBalanceWallet, null) }, label = { Text(stringResource(R.string.tab_rojmel)) })
                NavigationBarItem(selected = selectedTab == 1, onClick = { selectedTab = 1 }, icon = { Icon(Icons.Default.Group, null) }, label = { Text(stringResource(R.string.tab_accounts)) })
                NavigationBarItem(selected = selectedTab == 2, onClick = { selectedTab = 2 }, icon = { Icon(Icons.Default.Settings, null) }, label = { Text(stringResource(R.string.tab_settings)) })
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (selectedTab) {
                0 -> DashboardScreen(viewModel)
                1 -> WalletsLoansScreen(viewModel)
                2 -> SettingsBackupScreen(viewModel)
            }
        }
    }
    if (showAddSheet) {
        QuickAddSheet(onDismiss = { showAddSheet = false }, onSave = { a, t, c, n, r -> viewModel.addTransaction(a, t, c, n, r) })
    }
}
