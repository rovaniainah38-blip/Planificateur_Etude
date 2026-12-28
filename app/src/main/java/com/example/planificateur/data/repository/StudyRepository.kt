package com.example.planificateur.data.repository

import com.example.planificateur.data.local.StudyDao
import com.example.planificateur.data.local.StudyTaskEntity
import com.example.planificateur.data.local.SubjectEntity
import com.example.planificateur.data.local.SubjectWithTasks
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StudyRepository @Inject constructor(
    private val dao: StudyDao
) {
    val subjectsWithTasks: Flow<List<SubjectWithTasks>> = dao.observeSubjectsWithTasks()
    val allTasks: Flow<List<StudyTaskEntity>> = dao.observeAllTasks()

    suspend fun addSubject(name: String, colorHex: Long) {
        dao.insertSubject(SubjectEntity(name = name.trim(), colorHex = colorHex))
    }

    suspend fun updateSubject(subject: SubjectEntity) = dao.updateSubject(subject)
    suspend fun deleteSubject(subject: SubjectEntity) = dao.deleteSubject(subject)

    suspend fun addTask(task: StudyTaskEntity) = dao.insertTask(task)
    suspend fun updateTask(task: StudyTaskEntity) = dao.updateTask(task)
    suspend fun deleteTask(task: StudyTaskEntity) = dao.deleteTask(task)
}