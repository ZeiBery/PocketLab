package com.example

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.localization.LocalAppLocale
import com.example.ui.PocketLabApp
import com.example.ui.PocketLabViewModel
import com.example.ui.theme.PocketLabTheme

class MainActivity : ComponentActivity() {
    private val viewModel: PocketLabViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            val activeLocale by viewModel.activeLocale.collectAsStateWithLifecycle()
            val baseContext = LocalContext.current
            val localizedContext = remember(baseContext, activeLocale) {
                val config = Configuration(baseContext.resources.configuration)
                config.setLocale(activeLocale.toJavaLocale())
                baseContext.createConfigurationContext(config)
            }
            CompositionLocalProvider(
                LocalAppLocale provides activeLocale,
                LocalContext provides localizedContext
            ) {
                PocketLabTheme(themeMode = themeMode) {
                    PocketLabApp(viewModel = viewModel)
                }
            }
        }
    }
}
