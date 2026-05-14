package com.dairy.ksheera.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "farmer")
data class Farmer(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val phone: String
)