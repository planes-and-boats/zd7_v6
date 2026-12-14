package com.example.college.data.local

import androidx.room.Entity
import androidx.room.ForeignKey

@Entity(
    tableName = "teacher_specialty_cross_ref",
    primaryKeys = ["teacherId", "specialtyId"],
    foreignKeys = [
        ForeignKey(entity = TeacherEntity::class, parentColumns = ["id"], childColumns = ["teacherId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = SpecialtyEntity::class, parentColumns = ["id"], childColumns = ["specialtyId"], onDelete = ForeignKey.CASCADE)
    ]
)
data class TeacherSpecialtyCrossRef(
    val teacherId: Long,
    val specialtyId: Long,
    val hours: Int
)