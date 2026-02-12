package com.example.myapplication.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "announcements")
data class Announcement(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val classroomId: Int,
    val authorName: String,
    val content: String,
    val timestamp: Long,
    val attachmentUri: String? = null,
    val attachmentName: String? = null,
    val attachmentType: String? = null
)
