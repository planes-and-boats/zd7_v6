package com.example.college.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertStudent(student: StudentEntity): Long
    @Update suspend fun updateStudent(student: StudentEntity)
    @Delete suspend fun deleteStudent(student: StudentEntity)

    @Query("SELECT * FROM students ORDER BY fullName ASC") fun getAllStudents(): Flow<List<StudentEntity>>
    @Query("SELECT * FROM students WHERE groupName = :groupName ORDER BY fullName ASC") fun getStudentsByGroup(groupName: String): Flow<List<StudentEntity>>
    @Query("SELECT * FROM students WHERE fullName LIKE '%' || :query || '%'") fun searchStudents(query: String): Flow<List<StudentEntity>>
    @Query("SELECT * FROM students WHERE id = :id") suspend fun getStudentById(id: Long): StudentEntity?

    @Query("SELECT * FROM students WHERE email = :email") suspend fun getStudentByEmail(email: String): StudentEntity?
    @Query("DELETE FROM student_specialty_cross_ref WHERE studentId = :studentId") suspend fun deleteSpecialtiesForStudent(studentId: Long)
    @Query("SELECT * FROM student_specialty_cross_ref WHERE studentId = :studentId") suspend fun getSpecialtiesForStudent(studentId: Long): List<StudentSpecialtyCrossRef>

    @Query("""
        SELECT DISTINCT s.* FROM students s
        INNER JOIN student_specialty_cross_ref ss ON s.id = ss.studentId
        INNER JOIN teacher_specialty_cross_ref ts ON ss.specialtyId = ts.specialtyId
        WHERE ts.teacherId = :teacherId
        ORDER BY s.fullName ASC
    """)
    fun getStudentsForTeacher(teacherId: Long): Flow<List<StudentEntity>>

    @Query("""
        SELECT DISTINCT s.* FROM students s
        INNER JOIN student_specialty_cross_ref ss ON s.id = ss.studentId
        INNER JOIN teacher_specialty_cross_ref ts ON ss.specialtyId = ts.specialtyId
        WHERE ts.teacherId = :teacherId AND s.groupName = :groupName
        ORDER BY s.fullName ASC
    """)
    fun getStudentsForTeacherByGroup(teacherId: Long, groupName: String): Flow<List<StudentEntity>>

    @Query("""
        SELECT DISTINCT s.* FROM students s
        INNER JOIN student_specialty_cross_ref ss ON s.id = ss.studentId
        INNER JOIN teacher_specialty_cross_ref ts ON ss.specialtyId = ts.specialtyId
        WHERE ts.teacherId = :teacherId AND s.fullName LIKE '%' || :query || '%'
        ORDER BY s.fullName ASC
    """)
    fun searchStudentsForTeacher(teacherId: Long, query: String): Flow<List<StudentEntity>>

    // НОВЫЙ МЕТОД: ПОЛУЧАЕМ ПРЕПОДАВАТЕЛЕЙ СО СПЕЦИАЛЬНОСТЯМИ ДЛЯ СТУДЕНТА
    @Query("""
        SELECT t.id, t.fullName, t.email, t.photoUrl, t.currentHours,
               GROUP_CONCAT(s.name, ', ') as specialties
        FROM teachers t
        INNER JOIN teacher_specialty_cross_ref ts ON t.id = ts.teacherId
        INNER JOIN specialties s ON ts.specialtyId = s.id
        INNER JOIN student_specialty_cross_ref ss ON ts.specialtyId = ss.specialtyId
        WHERE ss.studentId = :studentId
        GROUP BY t.id
    """)
    fun getTeachersWithSpecialties(studentId: Long): Flow<List<TeacherWithSpecialties>>

    // СТАРЫЙ МЕТОД (ОСТАВЛЯЕМ, ОН ИСПОЛЬЗУЕТСЯ В ДЕТАЛЯХ)
    @Query("""
        SELECT DISTINCT t.* FROM teachers t
        INNER JOIN teacher_specialty_cross_ref ts ON t.id = ts.teacherId
        INNER JOIN student_specialty_cross_ref ss ON ts.specialtyId = ss.specialtyId
        WHERE ss.studentId = :studentId
    """)
    fun getTeachersForStudent(studentId: Long): Flow<List<TeacherEntity>>
}