package com.example.todo.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.todo.data.local.OnboardingPrefs
import com.example.todo.data.remote.AuthManager
import com.example.todo.ui.auth.AuthScreen
import com.example.todo.ui.auth.IntroScreen
import com.example.todo.ui.list.TaskListScreen
import com.example.todo.ui.stats.StatisticsScreen
import com.example.todo.ui.task.TaskDetailScreen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun TodoNavHost(
    navController: NavHostController = rememberNavController(),
    authManager: AuthManager,
    onboardingPrefs: OnboardingPrefs,
) {
    val scope = rememberCoroutineScope()
    var startDestination by remember { mutableStateOf<String?>(null) }

    // Logic to determine start destination
    LaunchedEffect(Unit) {
        val onboardingCompleted = onboardingPrefs.isOnboardingCompleted.first()
        val userSignedIn = authManager.isUserSignedIn()

        startDestination = when {
            !onboardingCompleted -> "intro"
            !userSignedIn -> "auth"
            else -> Destinations.TASK_LIST
        }
    }

    if (startDestination == null) {
        // Loading state (Splash screen handles this usually)
        return
    }

    NavHost(
        navController = navController,
        startDestination = startDestination!!,
    ) {
        composable("intro") {
            IntroScreen(
                onFinished = {
                    scope.launch {
                        onboardingPrefs.setOnboardingCompleted(true)
                        navController.navigate("auth") {
                            popUpTo("intro") { inclusive = true }
                        }
                    }
                },
            )
        }
        composable("auth") {
            var isLoading by remember { mutableStateOf(false) }
            AuthScreen(
                onSignInClick = {
                    isLoading = true
                    scope.launch {
                        val success = authManager.signInWithGoogle()
                        isLoading = false
                        if (success) {
                            navController.navigate(Destinations.TASK_LIST) {
                                popUpTo("auth") { inclusive = true }
                            }
                        }
                    }
                },
                onSkipClick = {
                    scope.launch {
                        authManager.getUserId() // Anonymous sign-in
                        navController.navigate(Destinations.TASK_LIST) {
                            popUpTo("auth") { inclusive = true }
                        }
                    }
                },
                isLoading = isLoading,
            )
        }
        composable(Destinations.TASK_LIST) {
            TaskListScreen(
                onTaskClick = { taskId ->
                    val id = taskId ?: "-1"
                    navController.navigate(Destinations.taskDetailRoute(id))
                },
                onNavigateToStats = {
                    navController.navigate(Destinations.STATISTICS)
                },
                onLogout = {
                    navController.navigate("intro") {
                        popUpTo(Destinations.TASK_LIST) { inclusive = true }
                    }
                }
            )
        }
        composable(Destinations.TASK_DETAIL) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString(Destinations.NAV_ARG_TASK_ID) ?: "-1"
            TaskDetailScreen(
                taskId = taskId,
                onNavigateBack = { navController.popBackStack() },
            )
        }
        composable(Destinations.STATISTICS) {
            StatisticsScreen(
                onBack = { navController.popBackStack() },
            )
        }
    }
}
