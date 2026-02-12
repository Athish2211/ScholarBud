package com.example.myapplication.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AnnouncementDao {
    @Query("SELECT * FROM announcements WHERE classroomId = :classroomId ORDER BY timestamp DESC")
    fun getAnnouncementsByClassroom(classroomId: Int): Flow<List<Announcement>>

    @Query("SELECT * FROM announcements WHERE classroomId = :classroomId AND attachmentUri IS NOT NULL ORDER BY timestamp DESC")
    fun getMaterialsByClassroom(classroomId: Int): Flow<List<Announcement>>

    @Insert
    suspend fun insert(announcement: Announcement)

    @Delete
    suspend fun delete(announcement: Announcement)
}
