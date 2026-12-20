package com.romit.ramrojmel.ui.components

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.core.os.LocaleListCompat

@Composable
fun LanguageToggle() {
    val currentLang = AppCompatDelegate.getApplicationLocales().toLanguageTags()
    val isGujarati = currentLang.startsWith("gu")
    OutlinedButton(onClick = {
        val nextLocale = if (isGujarati) "en" else "gu"
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(nextLocale))
    }) {
        Text(text = if (isGujarati) "English" else "ગુજરાતી")
    }
}
