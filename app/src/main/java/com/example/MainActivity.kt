package com.example

import android.content.Context
import android.content.ContextWrapper
import android.content.res.AssetManager
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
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

private class LocalizedActivityContextWrapper(
    base: Context,
    private val localizedResources: Resources
) : ContextWrapper(base) {
    override fun getResources(): Resources = localizedResources
    override fun getAssets(): AssetManager = localizedResources.assets
}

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
                val configContext = baseContext.createConfigurationContext(config)
                LocalizedActivityContextWrapper(baseContext, configContext.resources)
            }
            CompositionLocalProvider(
                LocalAppLocale provides activeLocale,
                LocalContext provides localizedContext,
                LocalActivityResultRegistryOwner provides this@MainActivity,
                LocalOnBackPressedDispatcherOwner provides this@MainActivity
            ) {
                PocketLabTheme(themeMode = themeMode) {
                    PocketLabApp(viewModel = viewModel)
                }
            }
        }
    }
}
