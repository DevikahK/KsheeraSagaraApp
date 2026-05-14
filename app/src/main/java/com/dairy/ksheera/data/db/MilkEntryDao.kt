package com.dairy.ksheera.data.db

import androidx.lifecycle.LiveData
import androidx.room.*
import com.dairy.ksheera.data.model.MilkEntry

@Dao
interface MilkEntryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: MilkEntry)

    @Delete
    suspend fun deleteEntry(entry: MilkEntry)

    @Query("SELECT * FROM milk_entries WHERE month = :month ORDER BY date DESC")
    fun getEntriesByMonth(month: String): LiveData<List<MilkEntry>>

    @Query("SELECT * FROM milk_entries WHERE month = :month ORDER BY date DESC")
    suspend fun getEntriesByMonthOnce(month: String): List<MilkEntry>

    @Query("SELECT * FROM milk_entries WHERE cowId = :cowId AND month = :month ORDER BY date DESC")
    fun getEntriesByCowAndMonth(cowId: Int, month: String): LiveData<List<MilkEntry>>

    @Query("SELECT SUM(totalAmount) FROM milk_entries WHERE month = :month")
    fun getTotalIncomeByMonth(month: String): LiveData<Double?>

    @Query("SELECT SUM(liters) FROM milk_entries WHERE month = :month")
    fun getTotalLitersByMonth(month: String): LiveData<Double?>

    @Query("DELETE FROM milk_entries")
    suspend fun deleteAllEntries()
}