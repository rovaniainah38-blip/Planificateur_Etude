package com.example.planificateur.data.local

import androidx.room.Embedded
import androidx.room.Relation

data class SubjectWithTasks(
    @Embedded val subject: SubjectEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "subjectId"
    )
    val tasks: List<StudyTaskEntity>
)