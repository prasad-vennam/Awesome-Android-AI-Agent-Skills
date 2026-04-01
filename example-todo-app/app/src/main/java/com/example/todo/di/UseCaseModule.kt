package com.example.todo.di

import com.example.todo.domain.repository.FolderRepository
import com.example.todo.domain.repository.TaskRepository
import com.example.todo.domain.usecase.folder.AddFolder
import com.example.todo.domain.usecase.folder.DeleteFolder
import com.example.todo.domain.usecase.folder.FolderUseCases
import com.example.todo.domain.usecase.folder.GetFolder
import com.example.todo.domain.usecase.folder.GetFolders
import com.example.todo.domain.usecase.folder.SyncFoldersFromCloud
import com.example.todo.domain.usecase.task.AddTask
import com.example.todo.domain.usecase.task.DeleteTask
import com.example.todo.domain.usecase.task.GetTask
import com.example.todo.domain.usecase.task.GetTasks
import com.example.todo.domain.usecase.task.SyncTasksFromCloud
import com.example.todo.domain.usecase.task.TaskUseCases
import com.example.todo.domain.usecase.task.UpdateTask
import com.example.todo.domain.usecase.user.LogoutUseCase
import com.example.todo.domain.usecase.user.UserUseCases
import com.example.todo.data.local.AppDatabase
import com.example.todo.data.remote.AuthManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {
    @Provides
    @Singleton
    fun provideTaskUseCases(repository: TaskRepository): TaskUseCases {
        return TaskUseCases(
            getTasks = GetTasks(repository),
            getTask = GetTask(repository),
            addTask = AddTask(repository),
            deleteTask = DeleteTask(repository),
            updateTask = UpdateTask(repository),
            syncTasksFromCloud = SyncTasksFromCloud(repository),
        )
    }

    @Provides
    @Singleton
    fun provideFolderUseCases(repository: FolderRepository): FolderUseCases {
        return FolderUseCases(
            getFolders = GetFolders(repository),
            getFolder = GetFolder(repository),
            addFolder = AddFolder(repository),
            deleteFolder = DeleteFolder(repository),
            syncFoldersFromCloud = SyncFoldersFromCloud(repository),
        )
    }

    @Provides
    @Singleton
    fun provideUserUseCases(
        authManager: AuthManager,
        database: AppDatabase,
        onboardingPrefs: com.example.todo.data.local.OnboardingPrefs,
    ): UserUseCases {
        return UserUseCases(
            logout = LogoutUseCase(authManager, database, onboardingPrefs)
        )
    }
}
