package com.myhome.aidesign

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.lifecycleScope
import com.myhome.aidesign.data.PreferencesManager
import com.myhome.aidesign.navigation.MyHomeAppNavigation
import com.myhome.aidesign.ui.theme.MyHomeAIDesignTheme
import com.myhome.aidesign.utils.MediaUtils
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        lifecycleScope.launch {
            MediaUtils.cleanupTempCache(applicationContext)
            val prefs = PreferencesManager(applicationContext)
            val isSelected = prefs.isLanguageSelected.first()
            if (isSelected) {
                val lang = prefs.selectedLanguageCode.first()
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(lang))
            }
        }

        setContent {
            MyHomeAIDesignTheme {
                MyHomeAppNavigation()
            }
        }
    }
}