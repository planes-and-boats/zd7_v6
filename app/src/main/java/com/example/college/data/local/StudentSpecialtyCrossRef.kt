package com.example.college.data.local

import androidx.room.Entity
import androidx.room.ForeignKey

@Entity(
    tableName = "student_specialty_cross_ref",
    primaryKeys = ["studentId", "specialtyId"],
    foreignKeys = [
        ForeignKey(entity = StudentEntity::class, parentColumns = ["id"], childColumns = ["studentId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = SpecialtyEntity::class, parentColumns = ["id"], childColumns = ["specialtyId"], onDelete = ForeignKey.CASCADE)
    ]
)
data class StudentSpecialtyCrossRef(
    val studentId: Long,
    val specialtyId: Long,
    val isBudget: Boolean
)