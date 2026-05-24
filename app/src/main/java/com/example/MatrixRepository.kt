package com.example

import kotlinx.coroutines.flow.Flow

class MatrixRepository(private val matrixDao: MatrixDao) {
    val allSavedMatrices: Flow<List<SavedMatrix>> = matrixDao.getAllSavedMatrices()
    val calcHistory: Flow<List<CalcHistory>> = matrixDao.getCalcHistory()

    suspend fun saveMatrix(matrix: SavedMatrix) {
        matrixDao.insertMatrix(matrix)
    }

    suspend fun deleteMatrix(name: String) {
        matrixDao.deleteMatrixByName(name)
    }

    suspend fun saveHistory(history: CalcHistory) {
        matrixDao.insertHistory(history)
    }

    suspend fun deleteHistoryItem(id: Long) {
        matrixDao.deleteHistoryById(id)
    }

    suspend fun clearHistory() {
        matrixDao.clearHistory2()
    }
}
