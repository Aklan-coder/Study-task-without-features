package com.example.studytaskmanager.data

import kotlinx.coroutines.flow.Flow

/**
 * Repository: single source of truth for task data.
 * Abstracts the DAO away from the ViewModel (MVVM + Repository pattern).
 */
class TaskRepository(private val taskDao: TaskDao) {

    val allTasks: Flow<List<Task>> = taskDao.getAllTasks()

    suspend fun getTaskById(id: Int): Task? = taskDao.getTaskById(id)

    suspend fun insert(task: Task) = taskDao.insert(task)

    suspend fun update(task: Task) = taskDao.update(task)

    suspend fun delete(task: Task) = taskDao.delete(task)
}
