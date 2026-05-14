package com.dairy.ksheera.data.db

import androidx.lifecycle.LiveData
import androidx.room.*
import com.dairy.ksheera.data.model.Farmer

@Dao
interface FarmerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFarmer(farmer: Farmer)

    @Query("SELECT * FROM farmer LIMIT 1")
    fun getFarmer(): LiveData<Farmer?>

    @Query("SELECT * FROM farmer LIMIT 1")
    suspend fun getFarmerOnce(): Farmer?

    @Query("DELETE FROM farmer")
    suspend fun deleteAll()
}