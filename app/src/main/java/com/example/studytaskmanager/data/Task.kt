package com.example.studytaskmanager.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Task priority levels. Ordinal order (LOW < MEDIUM < HIGH) is used for sorting. */
enum class Priority { LOW, MEDIUM, HIGH }

/**
 * Room entity representing a single study task.
 *
 * Dates are stored as epoch milliseconds (Long) rather than Strings so that
 * date comparisons (overdue checks, sorting, weekly analytics) are trivial.
 *
 * [completedAt] records WHEN a task was completed (null if not completed).
 * This exists so future analytics can bucket completions by day.
 */
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val dueDate: Long,              // epoch millis
    val category: String,
    val priority: Priority,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null   // epoch millis when marked complete
)
