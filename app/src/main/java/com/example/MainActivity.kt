package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.HelpTumeApp
import com.example.ui.HelpTumeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Record any uncaught crash locally so standalone APKs can display the exact error next launch.
        StartupCrashGuard.install(this)

        // Configure Firebase App Check with launch intent before any UI or ViewModel creation.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            val helpTumeViewModel: HelpTumeViewModel = viewModel()
            HelpTumeApp(viewModel = helpTumeViewModel)
        }
    }
}
