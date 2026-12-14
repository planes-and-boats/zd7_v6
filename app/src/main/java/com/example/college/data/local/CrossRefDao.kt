package com.example.college.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy

@Dao
interface CrossRefDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudentSpecialty(crossRef: StudentSpecialtyCrossRef)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeacherSpecialty(crossRef: TeacherSpecialtyCrossRef)
}