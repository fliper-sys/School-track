package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.dao.SchoolDao
import com.example.data.model.*

@Database(
    entities = [
        Family::class,
        Student::class,
        Term::class,
        FeeCategory::class,
        StudentFeeAssignment::class,
        Payment::class,
        SchoolEvent::class,
        EventPayment::class,
        Staff::class,
        StaffPayment::class,
        InventoryItem::class,
        InventoryTransaction::class,
        AlertLog::class
    ],
    version = 2,
    exportSchema = false
)
abstract class SchoolDatabase : RoomDatabase() {

    abstract fun schoolDao(): SchoolDao

    companion object {
        @Volatile
        private var INSTANCE: SchoolDatabase? = null

        fun getDatabase(context: Context): SchoolDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SchoolDatabase::class.java,
                    "school_track_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
