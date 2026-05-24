package com.example

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_matrices")
data class SavedMatrix(
    @PrimaryKey val name: String, // E.g., "A", "B", "C"
    val rows: Int,
    val cols: Int,
    val dataString: String, // Space-separated numbers, newline for next row
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "calc_history")
data class CalcHistory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String, // E.g., "Cộng ma trận", "Giải hệ phương trình"
    val expression: String, // E.g., "A + B", "Gauss Jordan"
    val result: String, // Display formatted results
    val timestamp: Long = System.currentTimeMillis()
)
