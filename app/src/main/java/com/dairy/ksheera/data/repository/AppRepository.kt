package com.dairy.ksheera.data.repository

import androidx.lifecycle.LiveData
import com.dairy.ksheera.data.db.AppDatabase
import com.dairy.ksheera.data.model.*

class AppRepository(private val db: AppDatabase) {

    // ── Farmer ──────────────────────────────
    fun getFarmer() = db.farmerDao().getFarmer()
    suspend fun insertFarmer(farmer: Farmer) = db.farmerDao().insertFarmer(farmer)
    suspend fun getFarmerOnce() = db.farmerDao().getFarmerOnce()
    suspend fun deleteFarmer() = db.farmerDao().deleteAll()

    // ── Cows ────────────────────────────────
    fun getAllCows() = db.cowDao().getAllCows()
    suspend fun getAllCowsOnce() = db.cowDao().getAllCowsOnce()
    suspend fun insertCow(cow: Cow) = db.cowDao().insertCow(cow)
    suspend fun updateCow(cow: Cow) = db.cowDao().updateCow(cow)
    suspend fun deleteCow(cow: Cow) = db.cowDao().deleteCow(cow)
    suspend fun getCowById(id: Int) = db.cowDao().getCowById(id)
    fun getCowCount() = db.cowDao().getCowCount()

    // ── Milk Entries ────────────────────────
    suspend fun insertMilkEntry(entry: MilkEntry) = db.milkEntryDao().insertEntry(entry)
    suspend fun deleteMilkEntry(entry: MilkEntry) = db.milkEntryDao().deleteEntry(entry)
    fun getMilkEntriesByMonth(month: String) = db.milkEntryDao().getEntriesByMonth(month)
    suspend fun getMilkEntriesByMonthOnce(month: String) = db.milkEntryDao().getEntriesByMonthOnce(month)
    fun getMilkEntriesByCowAndMonth(cowId: Int, month: String) = db.milkEntryDao().getEntriesByCowAndMonth(cowId, month)
    fun getTotalIncomeByMonth(month: String) = db.milkEntryDao().getTotalIncomeByMonth(month)
    fun getTotalLitersByMonth(month: String) = db.milkEntryDao().getTotalLitersByMonth(month)

    // ── Expense Entries ─────────────────────
    suspend fun insertExpenseEntry(entry: ExpenseEntry) = db.expenseEntryDao().insertEntry(entry)
    suspend fun deleteExpenseEntry(entry: ExpenseEntry) = db.expenseEntryDao().deleteEntry(entry)
    fun getExpenseEntriesByMonth(month: String) = db.expenseEntryDao().getEntriesByMonth(month)
    suspend fun getExpenseEntriesByMonthOnce(month: String) = db.expenseEntryDao().getEntriesByMonthOnce(month)
    fun getExpenseEntriesByCowAndMonth(cowId: Int, month: String) = db.expenseEntryDao().getEntriesByCowAndMonth(cowId, month)
    fun getTotalExpenseByMonth(month: String) = db.expenseEntryDao().getTotalExpenseByMonth(month)
    fun getTotalByCategory(category: String, month: String) = db.expenseEntryDao().getTotalByCategory(category, month)

    suspend fun clearAllData() = db.clearAllData()
}