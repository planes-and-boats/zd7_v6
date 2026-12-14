package com.example.college.data.local

data class TeacherWithSpecialties(
    val id: Long,
    val fullName: String,
    val email: String,
    val photoUrl: String?,
    val currentHours: Int,
    val specialties: String
)