package com.dairy.ksheera.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.dairy.ksheera.data.model.*

@Database(
    entities = [Farmer::class, Cow::class, MilkEntry::class, ExpenseEntry::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun farmerDao(): FarmerDao
    abstract fun cowDao(): CowDao
    abstract fun milkEntryDao(): MilkEntryDao
    abstract fun expenseEntryDao(): ExpenseEntryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ksheera_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
    suspend fun clearAllData() {
        farmerDao().deleteAll()
        cowDao().deleteAllCows()
        milkEntryDao().deleteAllEntries()
        expenseEntryDao().deleteAllEntries()
    }
}