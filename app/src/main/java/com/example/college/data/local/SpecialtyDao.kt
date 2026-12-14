package com.example.college.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// Создадим вспомогательный класс для результата
data class SpecialtyWithCount(
    val id: Long,
    val name: String,
    val code: String,
    val studentCount: Int
)

@Dao
interface SpecialtyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertSpecialty(specialty: SpecialtyEntity): Long
    @Update suspend fun updateSpecialty(specialty: SpecialtyEntity)
    @Delete suspend fun deleteSpecialty(specialty: SpecialtyEntity)

    @Query("SELECT * FROM specialties ORDER BY name ASC")
    fun getAllSpecialties(): Flow<List<SpecialtyEntity>>

    @Query("""
    SELECT s.id, s.name, s.code, COUNT(ss.studentId) as studentCount
    FROM specialties s
    LEFT JOIN student_specialty_cross_ref ss ON s.id = ss.specialtyId
    GROUP BY s.id
    ORDER BY s.name ASC
""")
    fun getSpecialtiesWithCount(): Flow<List<SpecialtyWithCount>>

    @Query("SELECT * FROM specialties WHERE id = :id")
    suspend fun getSpecialtyById(id: Long): SpecialtyEntity?

}