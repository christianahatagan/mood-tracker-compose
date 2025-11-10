package com.example.semester5.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MoodDao {
    @Query("SELECT * FROM moods WHERE userId = :userId ORDER BY date DESC")
    fun observeMoods(userId: Int): Flow<List<MoodEntry>>

    @Insert suspend fun insert(mood: MoodEntry): Long
    @Update suspend fun update(mood: MoodEntry)
    @Query("DELETE FROM moods WHERE id = :id") suspend fun deleteById(id: Int)
}
