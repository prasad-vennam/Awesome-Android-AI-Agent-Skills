package com.example.todo.domain.usecase.user

import com.example.todo.data.local.AppDatabase
import com.example.todo.data.local.OnboardingPrefs
import com.example.todo.data.remote.AuthManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class LogoutUseCase @Inject constructor(
    private val authManager: AuthManager,
    private val database: AppDatabase,
    private val onboardingPrefs: OnboardingPrefs,
) {
    suspend operator fun invoke() {
        authManager.signOut()
        withContext(Dispatchers.IO) {
            database.clearAllTables()
        }
        onboardingPrefs.clear()
    }
}

data class UserUseCases(
    val logout: LogoutUseCase
)
