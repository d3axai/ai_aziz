package com.aziz.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.activity.viewModels
import androidx.compose.runtime.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aziz.ai.data.LocalSettings
import com.aziz.ai.presentation.*
import com.aziz.ai.utils.localized

class MainActivity : ComponentActivity() {
    private val permissions by viewModels<com.aziz.ai.permissions.PermissionViewModel> {
        viewModelFactory { initializer {
            com.aziz.ai.permissions.PermissionViewModel(com.aziz.ai.permissions.PermissionManager(applicationContext))
        } }
    }
    private val model by viewModels<MainViewModel> {
        viewModelFactory { initializer { MainViewModel(LocalSettings(applicationContext)) } }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by model.state.collectAsStateWithLifecycle()
            val prefs = state.preferences ?: return@setContent
            val config = LocalConfiguration.current
            val context = remember(config, prefs.english) { localized(prefs.english) }
            LaunchedEffect(prefs.light) {
                val style = if (prefs.light) SystemBarStyle.light(0, 0) else SystemBarStyle.dark(0)
                enableEdgeToEdge(style, style)
            }
            CompositionLocalProvider(
                androidx.activity.compose.LocalActivityResultRegistryOwner provides this@MainActivity,
                LocalContext provides context,
                LocalConfiguration provides context.resources.configuration,
                LocalLayoutDirection provides if (prefs.english) LayoutDirection.Ltr else LayoutDirection.Rtl
            ) { App(state, prefs, model, permissions) }
        }
    }
}
