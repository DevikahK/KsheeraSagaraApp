package com.dairy.ksheera.data.db

import androidx.lifecycle.LiveData
import androidx.room.*
import com.dairy.ksheera.data.model.ExpenseEntry

@Dao
interface ExpenseEntryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: ExpenseEntry)

    @Delete
    suspend fun deleteEntry(entry: ExpenseEntry)

    @Query("SELECT * FROM expense_entries WHERE month = :month ORDER BY date DESC")
    fun getEntriesByMonth(month: String): LiveData<List<ExpenseEntry>>

    @Query("SELECT * FROM expense_entries WHERE month = :month ORDER BY date DESC")
    suspend fun getEntriesByMonthOnce(month: String): List<ExpenseEntry>

    @Query("SELECT * FROM expense_entries WHERE cowId = :cowId AND month = :month ORDER BY date DESC")
    fun getEntriesByCowAndMonth(cowId: Int, month: String): LiveData<List<ExpenseEntry>>

    @Query("SELECT SUM(amount) FROM expense_entries WHERE month = :month")
    fun getTotalExpenseByMonth(month: String): LiveData<Double?>

    @Query("SELECT SUM(amount) FROM expense_entries WHERE category = :category AND month = :month")
    fun getTotalByCategory(category: String, month: String): LiveData<Double?>

    @Query("DELETE FROM expense_entries")
    suspend fun deleteAllEntries()
}