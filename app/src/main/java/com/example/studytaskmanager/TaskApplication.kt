package com.example.studytaskmanager

import android.app.Application
import com.example.studytaskmanager.data.SettingsDataStore
import com.example.studytaskmanager.data.TaskDatabase
import com.example.studytaskmanager.data.TaskRepository

/**
 * Application class acting as a simple manual dependency container.
 * Database, repository and settings are created lazily and shared app-wide.
 */
class TaskApplication : Application() {
    private val database by lazy { TaskDatabase.getDatabase(this) }
    val repository by lazy { TaskRepository(database.taskDao()) }
    val settings by lazy { SettingsDataStore(this) }
}
