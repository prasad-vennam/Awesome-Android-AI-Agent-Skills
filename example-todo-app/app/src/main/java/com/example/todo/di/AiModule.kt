package com.example.todo.di

import com.example.todo.BuildConfig
import com.example.todo.data.remote.GeminiAIService
import com.example.todo.data.service.TaskStatisticsServiceImpl
import com.example.todo.domain.service.AIService
import com.example.todo.domain.service.StatisticsService
import com.google.firebase.Firebase
import com.google.firebase.vertexai.vertexAI
import com.google.firebase.vertexai.GenerativeModel
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AiModule {

    @Provides
    @Singleton
    fun provideGson(): Gson = Gson()

    @Provides
    @Singleton
    fun provideGenerativeModel(): GenerativeModel {
        // Vertex AI for Firebase doesn't require manual API key passing 
        // if google-services.json is present.
        return Firebase.vertexAI.generativeModel(
            modelName = "gemini-2.5-flash-lite"
        )
    }

    @Provides
    @Singleton
    fun provideAIService(
        generativeModel: GenerativeModel,
        gson: Gson
    ): AIService {
        return GeminiAIService(generativeModel, gson)
    }

    @Provides
    @Singleton
    fun provideStatisticsService(
        impl: TaskStatisticsServiceImpl
    ): StatisticsService = impl
}
