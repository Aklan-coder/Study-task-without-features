package com.example.studytaskmanager.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.studytaskmanager.TaskApplication
import com.example.studytaskmanager.data.SettingsDataStore
import com.example.studytaskmanager.data.SortOrder
import com.example.studytaskmanager.data.Task
import com.example.studytaskmanager.data.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Filter chips shown on the Home screen. */
enum class TaskFilter { ALL, COMPLETED, PENDING, OVERDUE }

/**
 * Single ViewModel for the app (MVVM). Exposes UI state as StateFlows and
 * delegates all data operations to the repository / DataStore.
 */
class TaskViewModel(
    private val repository: TaskRepository,
    private val settings: SettingsDataStore
) : ViewModel() {

    // ---- Settings (DataStore-backed) ----
    val darkMode: StateFlow<Boolean> = settings.darkMode
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    /** The persisted default sort order (shown in Settings). */
    val defaultSortOrder: StateFlow<SortOrder> = settings.sortOrder
        .stateIn(viewModelScope, SharingStarted.Eagerly, SortOrder.DUE_DATE)

    // ---- Transient UI state ----
    private val _filter = MutableStateFlow(TaskFilter.ALL)
    val filter: StateFlow<TaskFilter> = _filter.asStateFlow()

    // Session-only override; falls back to the DataStore default when null.
    private val _sortOverride = MutableStateFlow<SortOrder?>(null)

    /** Effective sort order = session override, else persisted default. */
    val sortOrder: StateFlow<SortOrder> =
        combine(_sortOverride, settings.sortOrder) { override, default -> override ?: default }
            .stateIn(viewModelScope, SharingStarted.Eagerly, SortOrder.DUE_DATE)

    // ---- Task list: DB stream combined with filter + sort ----
    val tasks: StateFlow<List<Task>> =
        combine(repository.allTasks, sortOrder, _filter) { list, sort, filter ->
            val now = System.currentTimeMillis()
            val filtered = when (filter) {
                TaskFilter.ALL -> list
                TaskFilter.COMPLETED -> list.filter { it.isCompleted }
                TaskFilter.PENDING -> list.filter { !it.isCompleted && it.dueDate >= now }
                // Overdue = past due date AND not completed
                TaskFilter.OVERDUE -> list.filter { !it.isCompleted && it.dueDate < now }
            }
            when (sort) {
                SortOrder.DUE_DATE -> filtered.sortedBy { it.dueDate }
                SortOrder.PRIORITY -> filtered.sortedByDescending { it.priority.ordinal }
                SortOrder.CATEGORY -> filtered.sortedBy { it.category.lowercase() }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ---- UI events ----
    fun setFilter(f: TaskFilter) { _filter.value = f }

    fun setSortOrder(s: SortOrder) { _sortOverride.value = s }

    fun addTask(task: Task) = viewModelScope.launch { repository.insert(task) }

    fun updateTask(task: Task) = viewModelScope.launch { repository.update(task) }

    fun deleteTask(task: Task) = viewModelScope.launch { repository.delete(task) }

    /** Toggles completion and stamps/clears completedAt accordingly. */
    fun toggleCompleted(task: Task) = viewModelScope.launch {
        val nowCompleted = !task.isCompleted
        repository.update(
            task.copy(
                isCompleted = nowCompleted,
                completedAt = if (nowCompleted) System.currentTimeMillis() else null
            )
        )
    }

    suspend fun getTask(id: Int): Task? = repository.getTaskById(id)

    fun setDarkMode(enabled: Boolean) = viewModelScope.launch { settings.setDarkMode(enabled) }

    fun setDefaultSortOrder(s: SortOrder) = viewModelScope.launch { settings.setSortOrder(s) }

    companion object {
        /** Factory pulling dependencies from the Application container. */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TaskApplication
                TaskViewModel(app.repository, app.settings)
            }
        }
    }
}
