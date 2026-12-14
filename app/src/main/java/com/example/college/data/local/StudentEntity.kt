package com.example.college.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val email: String,
    val fullName: String,
    val birthDate: String,
    val photoUrl: String?,
    val course: Int,
    val groupName: String,
    val ticketNumber: String,
    val isBudget: Boolean = false
)