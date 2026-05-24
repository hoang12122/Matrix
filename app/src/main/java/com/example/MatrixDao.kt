package com.example

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MatrixDao {
    @Query("SELECT * FROM saved_matrices ORDER BY timestamp DESC")
    fun getAllSavedMatrices(): Flow<List<SavedMatrix>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatrix(matrix: SavedMatrix)

    @Query("DELETE FROM saved_matrices WHERE name = :name")
    suspend fun deleteMatrixByName(name: String)

    @Query("SELECT * FROM calc_history ORDER BY timestamp DESC")
    fun getCalcHistory(): Flow<List<CalcHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: CalcHistory)

    @Query("DELETE FROM calc_history")
    suspend fun clearHistory2()

    @Query("DELETE FROM calc_history WHERE id = :id")
    suspend fun deleteHistoryById(id: Long)
}
