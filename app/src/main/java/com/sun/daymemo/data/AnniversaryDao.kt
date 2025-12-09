package com.sun.daymemo.data

import androidx.room.*
import com.sun.daymemo.model.Anniversary
import kotlinx.coroutines.flow.Flow

@Dao
interface AnniversaryDao {
    @Query("SELECT * FROM anniversaries ORDER BY date ASC")
    fun getAllAnniversaries(): Flow<List<Anniversary>>

    @Query("SELECT * FROM anniversaries WHERE id = :id")
    suspend fun getAnniversaryById(id: Int): Anniversary?

    @Query("SELECT * FROM anniversaries WHERE isReminderEnabled = 1")
    suspend fun getAnniversariesWithReminder(): List<Anniversary>

    @Query("SELECT COUNT(*) FROM anniversaries")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(anniversary: Anniversary): Long

    @Update
    suspend fun update(anniversary: Anniversary)

    @Delete
    suspend fun delete(anniversary: Anniversary)

    @Query("DELETE FROM anniversaries WHERE id = :id")
    suspend fun deleteById(id: Int)
}
