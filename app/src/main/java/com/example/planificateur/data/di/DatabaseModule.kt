package com.example.planificateur.di

import android.content.Context
import androidx.room.Room
import com.example.planificateur.data.local.StudyDao
import com.example.planificateur.data.local.StudyDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): StudyDatabase =
        Room.databaseBuilder(context, StudyDatabase::class.java, "study_planner.db")
            .build()

    @Provides
    fun provideStudyDao(db: StudyDatabase): StudyDao = db.studyDao()
}