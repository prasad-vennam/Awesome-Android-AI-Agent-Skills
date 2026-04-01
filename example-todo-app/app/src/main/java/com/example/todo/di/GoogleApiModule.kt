package com.example.todo.di

import android.content.Context
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.calendar.Calendar
import com.google.api.services.calendar.CalendarScopes
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object GoogleApiModule {
    @Provides
    @Singleton
    fun provideCalendarApiClient(
        @ApplicationContext context: Context,
    ): Calendar {
        // Rule applied: Proper OAuth construction using modern scope standards.
        // NOTE: In a real flow, a selectedAccount name is assigned through CredentialManager before firing requests.
        val credential =
            GoogleAccountCredential.usingOAuth2(
                context,
                listOf(CalendarScopes.CALENDAR_EVENTS),
            )

        return Calendar.Builder(
            NetHttpTransport(),
            GsonFactory.getDefaultInstance(),
            credential,
        ).setApplicationName("Example Todo App").build()
    }
}
