package com.portfolio.queueflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.lifecycleScope
import com.portfolio.queueflow.app.QueueFlowNavHost
import com.portfolio.queueflow.ui.theme.ThemeSettings
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val ComponentActivity.settings by preferencesDataStore("queueflow_settings")
private val darkKey = booleanPreferencesKey("dark")

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch {
            settings.data.map { it[darkKey] ?: false }.collect { ThemeSettings.dark.value = it }
        }
        setContent {
            QueueFlowNavHost(onDarkChange = { dark ->
                ThemeSettings.dark.value = dark
                lifecycleScope.launch { settings.edit { it[darkKey] = dark } }
            })
        }
    }
}
