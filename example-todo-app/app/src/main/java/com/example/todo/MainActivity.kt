package com.example.todo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.todo.data.local.OnboardingPrefs
import com.example.todo.data.remote.AuthManager
import com.example.todo.ui.navigation.TodoNavHost
import com.example.todo.ui.theme.TodoAppTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Main activity where the app's UI is hosted.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    @Suppress("LateinitUsage")
    lateinit var authManager: AuthManager
    
    @Inject
    @Suppress("LateinitUsage")
    lateinit var onboardingPrefs: OnboardingPrefs

    override fun onCreate(savedInstanceState: Bundle?) {
        // Handle the splash screen transition.
        installSplashScreen()
        
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            TodoAppTheme {
                TodoNavHost(
                    authManager = authManager,
                    onboardingPrefs = onboardingPrefs
                )
            }
        }
    }
}
