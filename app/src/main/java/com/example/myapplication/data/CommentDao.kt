package com.example.myapplication.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CommentDao {
    @Query("SELECT * FROM comments WHERE announcementId = :announcementId ORDER BY timestamp ASC")
    fun getCommentsByAnnouncement(announcementId: Int): Flow<List<Comment>>

    @Query("SELECT COUNT(*) FROM comments WHERE announcementId = :announcementId")
    fun getCommentCountForAnnouncement(announcementId: Int): Flow<Int>

    @Insert
    suspend fun insert(comment: Comment)
}
