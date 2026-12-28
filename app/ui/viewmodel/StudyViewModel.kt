package com.example.planificateur.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planificateur.data.local.StudyTaskEntity
import com.example.planificateur.data.local.SubjectEntity
import com.example.planificateur.data.local.SubjectWithTasks
import com.example.planificateur.data.local.TaskPriority
import com.example.planificateur.data.local.TaskStatus
import com.example.planificateur.data.repository.StudyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

enum class TaskSortOption { DUE_DATE, PRIORITY }

data class StudyUiState(
    val subjectsWithTasks: List<SubjectWithTasks> = emptyList(),
    val filteredTasks: List<StudyTaskEntity> = emptyList(),
    val allTasks: List<StudyTaskEntity> = emptyList(),
    val selectedSubjectId: Long? = null,
    val selectedStatus: TaskStatus? = null,
    val sortBy: TaskSortOption = TaskSortOption.DUE_DATE,
    val searchQuery: String = "",
    val errorMessage: String? = null
) {
    val completedCount: Int get() = allTasks.count { it.status == TaskStatus.DONE }
    val totalCount: Int get() = allTasks.size
    val overdueTasks: List<StudyTaskEntity>
        get() = allTasks.filter { it.status != TaskStatus.DONE && it.dueDate.isBefore(LocalDate.now()) }
}

@HiltViewModel
class StudyViewModel @Inject constructor(
    private val repository: StudyRepository
) : ViewModel() {

    private val selectedSubjectId = MutableStateFlow<Long?>(null)
    private val selectedStatus = MutableStateFlow<TaskStatus?>(null)
    private val sortBy = MutableStateFlow(TaskSortOption.DUE_DATE)
    private val searchQuery = MutableStateFlow("")
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<StudyUiState> = combine(
        repository.subjectsWithTasks,
        repository.allTasks,
        selectedSubjectId,
        selectedStatus,
        sortBy
    ) { subjects, tasks, subjId, status, sort ->
        val filtered = tasks
            .filter { subjId == null || it.subjectId == subjId }
            .filter { status == null || it.status == status }
            .let { list ->
                when (sort) {
                    TaskSortOption.DUE_DATE -> list.sortedBy { it.dueDate }
                    TaskSortOption.PRIORITY -> list.sortedByDescending { it.priority.ordinal }
                }
            }

        StudyUiState(
            subjectsWithTasks = subjects,
            filteredTasks = filtered,
            allTasks = tasks,
            selectedSubjectId = subjId,
            selectedStatus = status,
            sortBy = sort
        )
    }.combine(searchQuery) { state, query ->
        val q = query.trim().lowercase()
        val bySearch = if (q.isEmpty()) state.filteredTasks else {
            state.filteredTasks.filter {
                it.title.lowercase().contains(q) || it.description.lowercase().contains(q)
            }
        }
        state.copy(filteredTasks = bySearch, searchQuery = query)
    }.combine(errorMessage) { state, err ->
        state.copy(errorMessage = err)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StudyUiState())

    fun setSubjectFilter(id: Long?) { selectedSubjectId.value = id }
    fun setStatusFilter(status: TaskStatus?) { selectedStatus.value = status }
    fun setSortOption(option: TaskSortOption) { sortBy.value = option }
    fun setSearchQuery(query: String) { searchQuery.value = query }
    fun clearError() { errorMessage.value = null }

    fun saveSubject(id: Long?, name: String, colorHex: Long) {
        if (name.isBlank()) {
            errorMessage.value = "Le nom de la matière est obligatoire."
            return
        }
        viewModelScope.launch {
            if (id == null) repository.addSubject(name, colorHex)
            else repository.updateSubject(SubjectEntity(id = id, name = name.trim(), colorHex = colorHex))
        }
    }

    fun deleteSubject(subject: SubjectEntity) {
        viewModelScope.launch { repository.deleteSubject(subject) }
    }

    fun saveTask(
        id: Long?,
        subjectId: Long?,
        title: String,
        description: String,
        dueDate: LocalDate,
        plannedDate: LocalDate?,
        priority: TaskPriority,
        status: TaskStatus,
        estimatedMinutes: Int
    ) {
        if (title.isBlank()) {
            errorMessage.value = "Le titre de la tâche est obligatoire."
            return
        }
        if (subjectId == null) {
            errorMessage.value = "Veuillez sélectionner une matière."
            return
        }
        viewModelScope.launch {
            val entity = StudyTaskEntity(
                id = id ?: 0L,
                subjectId = subjectId,
                title = title.trim(),
                description = description.trim(),
                dueDate = dueDate,
                plannedDate = plannedDate,
                priority = priority,
                status = status,
                estimatedMinutes = estimatedMinutes.coerceAtLeast(5)
            )
            if (id == null) repository.addTask(entity) else repository.updateTask(entity)
        }
    }

    fun updateTaskStatus(task: StudyTaskEntity, newStatus: TaskStatus) {
        viewModelScope.launch { repository.updateTask(task.copy(status = newStatus)) }
    }

    fun deleteTask(task: StudyTaskEntity) {
        viewModelScope.launch { repository.deleteTask(task) }
    }
}