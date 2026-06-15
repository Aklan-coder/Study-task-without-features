package com.example.studytaskmanager.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.studytaskmanager.data.Priority
import com.example.studytaskmanager.data.Task
import com.example.studytaskmanager.ui.TaskViewModel
import com.example.studytaskmanager.util.formatDate

private val CATEGORY_OPTIONS = listOf("Math", "Science", "History", "English", "Work", "Other")

/**
 * Form screen used for BOTH creating (taskId == -1) and editing (taskId >= 0) a task.
 * Fields: title, description, category dropdown, priority dropdown, date picker, completed switch.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTaskScreen(
    viewModel: TaskViewModel,
    taskId: Int,
    onBack: () -> Unit
) {
    val isEdit = taskId >= 0

    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf(CATEGORY_OPTIONS.first()) }
    var priority by rememberSaveable { mutableStateOf(Priority.MEDIUM) }
    var dueDate by rememberSaveable { mutableStateOf(System.currentTimeMillis()) }
    var completed by rememberSaveable { mutableStateOf(false) }
    var titleError by rememberSaveable { mutableStateOf(false) }
    var loaded by rememberSaveable { mutableStateOf(false) }

    // Original task (kept so completedAt is preserved correctly on edit)
    var existingTask by remember { mutableStateOf<Task?>(null) }

    // Load the task once when editing
    LaunchedEffect(taskId) {
        if (isEdit && !loaded) {
            viewModel.getTask(taskId)?.let { t ->
                existingTask = t
                title = t.title
                description = t.description
                category = t.category
                priority = t.priority
                dueDate = t.dueDate
                completed = t.isCompleted
            }
            loaded = true
        }
    }

    fun save() {
        if (title.isBlank()) {
            titleError = true
            return
        }
        // completedAt logic: stamp when newly completed, clear when un-completed,
        // preserve the original timestamp if it was already completed.
        val completedAt = when {
            !completed -> null
            existingTask?.isCompleted == true -> existingTask?.completedAt
            else -> System.currentTimeMillis()
        }
        val task = Task(
            id = if (isEdit) taskId else 0,
            title = title.trim(),
            description = description.trim(),
            dueDate = dueDate,
            category = category,
            priority = priority,
            isCompleted = completed,
            completedAt = completedAt
        )
        if (isEdit) viewModel.updateTask(task) else viewModel.addTask(task)
        onBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Edit Task" else "Add Task") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (isEdit) {
                        IconButton(onClick = {
                            existingTask?.let { viewModel.deleteTask(it) }
                            onBack()
                        }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete")
                        }
                    }
                    TextButton(onClick = { save() }) { Text("Save") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    titleError = false
                },
                label = { Text("Title") },
                isError = titleError,
                supportingText = { if (titleError) Text("Title is required") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            DropdownField(
                label = "Category",
                options = CATEGORY_OPTIONS,
                selected = category,
                onSelected = { category = it }
            )

            Spacer(Modifier.height(12.dp))

            DropdownField(
                label = "Priority",
                options = Priority.entries.map { it.name.lowercase().replaceFirstChar(Char::uppercase) },
                selected = priority.name.lowercase().replaceFirstChar(Char::uppercase),
                onSelected = { priority = Priority.valueOf(it.uppercase()) }
            )

            Spacer(Modifier.height(12.dp))

            DueDateField(dueDate = dueDate, onDateSelected = { dueDate = it })

            Spacer(Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Completed", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Switch(checked = completed, onCheckedChange = { completed = it })
            }
        }
    }
}

/** Reusable read-only exposed dropdown. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DropdownField(
    label: String,
    options: List<String>,
    selected: String,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

/** Read-only date field that opens a Material3 DatePickerDialog. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DueDateField(dueDate: Long, onDateSelected: (Long) -> Unit) {
    var showPicker by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = formatDate(dueDate),
        onValueChange = {},
        readOnly = true,
        label = { Text("Due Date") },
        trailingIcon = {
            IconButton(onClick = { showPicker = true }) {
                Icon(Icons.Filled.DateRange, contentDescription = "Pick date")
            }
        },
        modifier = Modifier.fillMaxWidth()
    )

    if (showPicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = dueDate)
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let(onDateSelected)
                    showPicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = state)
        }
    }
}
