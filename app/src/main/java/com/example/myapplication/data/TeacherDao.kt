package com.example.myapplication.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface TeacherDao {
    @Insert
    suspend fun insert(teacher:Teacher)

    @Query("SELECT * FROM teachers WHERE username = :username")
    suspend fun getTeacherByUsername(username: String): Teacher?
}
