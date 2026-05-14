package com.dairy.ksheera.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "milk_entries")
data class MilkEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val cowId: Int,
    val cowName: String,
    val date: String,       // format: yyyy-MM-dd
    val liters: Double,
    val fatPercent: Double,
    val ratePerLiter: Double,
    val totalAmount: Double,
    val month: String       // format: yyyy-MM
)