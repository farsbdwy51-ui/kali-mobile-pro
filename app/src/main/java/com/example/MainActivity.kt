package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.configureAppCheck
import com.example.kali.KaliDesktopViewModel
import com.example.ui.desktop.XfceDesktopScreen
import com.example.ui.theme.KaliMobileProTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before UI, ViewModels, or AI operations
        configureAppCheck(this, intent)

        // STEP 2: Enable Edge-to-Edge full-screen XFCE workspace
        enableEdgeToEdge()

        setContent {
            KaliMobileProTheme {
                val desktopViewModel: KaliDesktopViewModel = viewModel()
                XfceDesktopScreen(viewModel = desktopViewModel)
            }
        }
    }
}
