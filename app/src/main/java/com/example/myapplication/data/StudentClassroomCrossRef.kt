package com.example.myapplication.data

import androidx.room.Entity

@Entity(primaryKeys = ["studentId", "classroomId"])
data class StudentClassroomCrossRef(
    val studentId: Int,
    val classroomId: Int
)
