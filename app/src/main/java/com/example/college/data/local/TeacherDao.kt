package com.example.college.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TeacherDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertTeacher(teacher: TeacherEntity): Long
    @Update suspend fun updateTeacher(teacher: TeacherEntity)
    @Delete suspend fun deleteTeacher(teacher: TeacherEntity)

    @Query("SELECT * FROM teachers ORDER BY fullName ASC") fun getAllTeachers(): Flow<List<TeacherEntity>>
    @Query("SELECT * FROM teachers WHERE id = :id") suspend fun getTeacherById(id: Long): TeacherEntity?

    // НОВЫЕ МЕТОДЫ ДЛЯ EMAIL
    @Query("SELECT * FROM teachers WHERE email = :email") suspend fun getTeacherByEmail(email: String): TeacherEntity?
    @Query("DELETE FROM teacher_specialty_cross_ref WHERE teacherId = :teacherId") suspend fun deleteSpecialtiesForTeacher(teacherId: Long)
    @Query("SELECT * FROM teacher_specialty_cross_ref WHERE teacherId = :teacherId") suspend fun getTeacherSpecialtyLinks(teacherId: Long): List<TeacherSpecialtyCrossRef>

    @Query("""
        SELECT s.* FROM specialties s
        INNER JOIN teacher_specialty_cross_ref ts ON s.id = ts.specialtyId
        WHERE ts.teacherId = :teacherId
    """)
    fun getSpecialtiesForTeacher(teacherId: Long): Flow<List<SpecialtyEntity>>

    @Query("""
        SELECT s.id, s.name, s.code, 
               (SELECT COUNT(*) FROM student_specialty_cross_ref ss WHERE ss.specialtyId = s.id) as studentCount
        FROM specialties s
        INNER JOIN teacher_specialty_cross_ref ts ON s.id = ts.specialtyId
        WHERE ts.teacherId = :teacherId
        GROUP BY s.id
    """)
    fun getSpecialtiesWithCountForTeacher(teacherId: Long): Flow<List<SpecialtyWithCount>>
}