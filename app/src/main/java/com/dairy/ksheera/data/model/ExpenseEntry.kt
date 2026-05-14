package com.dairy.ksheera.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expense_entries")
data class ExpenseEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val cowId: Int = -1,    // -1 means general expense
    val cowName: String = "General",
    val date: String,       // format: yyyy-MM-dd
    val category: String,   // Fodder, Medical, Labor, Electricity, Other
    val amount: Double,
    val notes: String = "",
    val month: String       // format: yyyy-MM
)