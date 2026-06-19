package com.example

import android.app.Application
import com.example.data.database.SchoolDatabase
import com.example.data.repository.SchoolRepository
import com.example.data.repository.SchoolRepositoryImpl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SchoolTrackApplication : Application() {

    // Dependency Injection Container
    lateinit var schoolRepository: SchoolRepository
    private val applicationScope = CoroutineScope(SupervisorJob())

    override fun onCreate() {
        super.onCreate()

        // Initialize local Room database
        val database = SchoolDatabase.getDatabase(this)

        // Initialize repository
        schoolRepository = SchoolRepositoryImpl(this, database)

        // Seed mock data in the background if the database is blank
        applicationScope.launch {
            schoolRepository.seedMockDataIfEmpty()
        }
    }
}
