package com.example.myapplication.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ClassroomDao {
    @Insert
    suspend fun insert(classroom: Classroom)

    @Query("SELECT * FROM classrooms")
    suspend fun getAllClassrooms(): List<Classroom>

    @Query("SELECT * FROM classrooms WHERE creatorId = :creatorId")
    suspend fun getClassroomsByCreator(creatorId: String): List<Classroom>

    @Query("SELECT * FROM classrooms WHERE code = :code")
    suspend fun getClassroomByCode(code: String): Classroom?

    @Query("SELECT * FROM classrooms WHERE id IN (:ids)")
    suspend fun getClassroomsByIds(ids: List<Int>): List<Classroom>

    @Query("SELECT * FROM classrooms WHERE id = :id")
    suspend fun getClassroomById(id: Int): Classroom?

    @Delete
    suspend fun delete(classroom: Classroom)
}
