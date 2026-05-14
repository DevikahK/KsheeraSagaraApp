package com.dairy.ksheera.data.db

import androidx.lifecycle.LiveData
import androidx.room.*
import com.dairy.ksheera.data.model.Cow

@Dao
interface CowDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCow(cow: Cow)

    @Update
    suspend fun updateCow(cow: Cow)

    @Delete
    suspend fun deleteCow(cow: Cow)

    @Query("SELECT * FROM cows ORDER BY name ASC")
    fun getAllCows(): LiveData<List<Cow>>

    @Query("SELECT * FROM cows ORDER BY name ASC")
    suspend fun getAllCowsOnce(): List<Cow>

    @Query("SELECT * FROM cows WHERE id = :cowId")
    suspend fun getCowById(cowId: Int): Cow?

    @Query("SELECT COUNT(*) FROM cows")
    fun getCowCount(): LiveData<Int>

    @Query("DELETE FROM cows")
    suspend fun deleteAllCows()
}