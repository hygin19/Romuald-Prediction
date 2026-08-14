package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.AviatorRound
import kotlinx.coroutines.flow.Flow

@Dao
interface AviatorRoundDao {
    @Query("SELECT * FROM aviator_rounds ORDER BY timestampMillis DESC")
    fun getAllRounds(): Flow<List<AviatorRound>>

    @Query("SELECT * FROM aviator_rounds ORDER BY timestampMillis DESC LIMIT :limit")
    fun getRecentRounds(limit: Int): Flow<List<AviatorRound>>

    @Query("SELECT * FROM aviator_rounds WHERE categoryName = :category ORDER BY timestampMillis DESC")
    fun getRoundsByCategory(category: String): Flow<List<AviatorRound>>

    @Query("SELECT COUNT(*) FROM aviator_rounds")
    fun getCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRound(round: AviatorRound): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRounds(rounds: List<AviatorRound>)

    @Query("DELETE FROM aviator_rounds WHERE id = :id")
    suspend fun deleteRoundById(id: Long)

    @Query("DELETE FROM aviator_rounds")
    suspend fun clearAllRounds()
}
