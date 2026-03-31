package com.example.todo

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Hilt Application class, required for dependency injection.
 */
@HiltAndroidApp
class TodoApplication : Application()
