package com.example.myapplication.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface QuizResultDao {
    @Insert
    suspend fun insert(quizResult: QuizResult)

    @Query("SELECT * FROM quiz_results WHERE quizId = :quizId ORDER BY score DESC")
    suspend fun getResultsByQuiz(quizId: Int): List<QuizResult>

    @Query("SELECT * FROM quiz_results WHERE quizId = :quizId AND studentId = :studentId")
    suspend fun getResultForStudent(quizId: Int, studentId: String): QuizResult?
}
