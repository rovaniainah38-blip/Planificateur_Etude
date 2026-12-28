package com.example.planificateur.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.planificateur.data.local.StudyTaskEntity
import com.example.planificateur.data.local.TaskStatus
import com.example.planificateur.ui.components.ConfirmDeleteDialog
import com.example.planificateur.ui.components.TaskFormDialog
import com.example.planificateur.ui.viewmodel.StudyUiState
import com.example.planificateur.ui.viewmodel.StudyViewModel
import com.example.planificateur.ui.viewmodel.TaskSortOption
import java.time.LocalDate

@Composable
fun TasksScreen(uiState: StudyUiState, viewModel: StudyViewModel) {
    var showCreate by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<StudyTaskEntity?>(null) }
    var deletingTask by remember { mutableStateOf<StudyTaskEntity?>(null) }
    val subjects = uiState.subjectsWithTasks.map { it.subject }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreate = true }) { Text("+") }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { Text("Tâches d'étude", style = MaterialTheme.typography.headlineMedium) }
            item {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::setSearchQuery,
                    label = { Text("Rechercher (bonus)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = uiState.selectedSubjectId == null,
                            onClick = { viewModel.setSubjectFilter(null) },
                            label = { Text("Toutes matières") }
                        )
                    }
                    items(subjects, key = { it.id }) { subj ->
                        FilterChip(
                            selected = uiState.selectedSubjectId == subj.id,
                            onClick = { viewModel.setSubjectFilter(subj.id) },
                            label = { Text(subj.name) }
                        )
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = uiState.sortBy == TaskSortOption.DUE_DATE,
                        onClick = { viewModel.setSortOption(TaskSortOption.DUE_DATE) },
                        label = { Text("Tri: Échéance") }
                    )
                    FilterChip(
                        selected = uiState.sortBy == TaskSortOption.PRIORITY,
                        onClick = { viewModel.setSortOption(TaskSortOption.PRIORITY) },
                        label = { Text("Tri: Priorité") }
                    )
                }
            }
            items(uiState.filteredTasks, key = { it.id }) { task ->
                val isOverdue = task.status != TaskStatus.DONE && task.dueDate.isBefore(LocalDate.now())
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(task.title, style = MaterialTheme.typography.titleMedium)
                        Text("Échéance: ${task.dueDate} • Priorité: ${task.priority} • Statut: ${task.status}")
                        if (isOverdue) {
                            Text("En retard", color = MaterialTheme.colorScheme.error)
                        }
                        Row {
                            TextButton(onClick = {
                                val next = when (task.status) {
                                    TaskStatus.TODO -> TaskStatus.IN_PROGRESS
                                    TaskStatus.IN_PROGRESS -> TaskStatus.DONE
                                    TaskStatus.DONE -> TaskStatus.TODO
                                }
                                viewModel.updateTaskStatus(task, next)
                            }) { Text("Statut suivant") }
                            TextButton(onClick = { editingTask = task }) { Text("Modifier") }
                            TextButton(onClick = { deletingTask = task }) { Text("Supprimer") }
                        }
                    }
                }
            }
        }
    }

    if (showCreate || editingTask != null) {
        TaskFormDialog(
            existing = editingTask,
            subjects = subjects,
            onSave = { id, subjId, title, desc, due, planned, prio, status, mins ->
                viewModel.saveTask(id, subjId, title, desc, due, planned, prio, status, mins)
            },
            onDismiss = { showCreate = false; editingTask = null }
        )
    }

    deletingTask?.let { task ->
        ConfirmDeleteDialog(
            title = "Supprimer la tâche",
            message = "Supprimer « ${task.title} » ?",
            onConfirm = { viewModel.deleteTask(task); deletingTask = null },
            onDismiss = { deletingTask = null }
        )
    }
}

@Composable
fun ScheduleScreen(uiState: StudyUiState, viewModel: StudyViewModel) {
    val today = LocalDate.now()
    val endOfWeek = today.plusDays(6)
    val todayTasks = uiState.allTasks.filter { it.plannedDate == today }
    val weekTasks = uiState.allTasks.filter {
        val d = it.plannedDate
        d != null && !d.isBefore(today) && !d.isAfter(endOfWeek)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { Text("Planning", style = MaterialTheme.typography.headlineMedium) }
        item { Text("Aujourd'hui ($today)", style = MaterialTheme.typography.titleMedium) }
        items(todayTasks, key = { "today_${it.id}" }) { task ->
            Card(Modifier.fillMaxWidth()) {
                Text("${task.title} (${task.estimatedMinutes} min)", Modifier.padding(12.dp))
            }
        }
        item { Text("Cette semaine ($today → $endOfWeek)", style = MaterialTheme.typography.titleMedium) }
        items(weekTasks, key = { "week_${it.id}" }) { task ->
            Card(Modifier.fillMaxWidth()) {
                Text("${task.plannedDate} • ${task.title}", Modifier.padding(12.dp))
            }
        }
    }
}

@Composable
fun DeadlinesScreen(uiState: StudyUiState, viewModel: StudyViewModel) {
    val today = LocalDate.now()
    val sorted = uiState.allTasks
        .filter { it.status != TaskStatus.DONE }
        .sortedBy { it.dueDate }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { Text("Échéances", style = MaterialTheme.typography.headlineMedium) }
        items(sorted, key = { it.id }) { task ->
            val overdue = task.dueDate.isBefore(today)
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(task.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = if (overdue) "EN RETARD • ${task.dueDate}" else "Échéance • ${task.dueDate}",
                        color = if (overdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}