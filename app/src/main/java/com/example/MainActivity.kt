package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
            PocketLabTheme(themeMode = themeMode) {
                PocketLabApp(viewModel = viewModel)
            }
        }
    }
}
