package com.example.todo

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Main application class for To-Do app.
 * Required for Hilt dependency injection.
 */
@HiltAndroidApp
class TodoApplication : Application()
