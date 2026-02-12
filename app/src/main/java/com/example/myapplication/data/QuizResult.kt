package com.example.myapplication.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quiz_results")
data class QuizResult(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val quizId: Int,
    val studentId: String, // Assuming username as ID for simplicity, or use int ID
    val score: Int,
    val totalQuestions: Int,
    val timestamp: Long
)
