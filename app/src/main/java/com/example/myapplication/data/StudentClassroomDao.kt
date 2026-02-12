package com.example.myapplication.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface StudentClassroomDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(crossRef: StudentClassroomCrossRef)

    @Query("SELECT * FROM StudentClassroomCrossRef WHERE studentId = :studentId AND classroomId = :classroomId")
    suspend fun getStudentClassroomCrossRef(studentId: Int, classroomId: Int): StudentClassroomCrossRef?

    @Query("SELECT classroomId FROM StudentClassroomCrossRef WHERE studentId = :studentId")
    suspend fun getClassroomIdsForStudent(studentId: Int): List<Int>

    @Query("SELECT * FROM students INNER JOIN StudentClassroomCrossRef ON students.id = StudentClassroomCrossRef.studentId WHERE StudentClassroomCrossRef.classroomId = :classroomId")
    suspend fun getStudentsByClassroom(classroomId: Int): List<Student>
    
    @Query("DELETE FROM StudentClassroomCrossRef WHERE studentId = :studentId AND classroomId = :classroomId")
    suspend fun removeStudentFromClassroom(studentId: Int, classroomId: Int)
}
