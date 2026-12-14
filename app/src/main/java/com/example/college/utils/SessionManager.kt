package com.example.college.utils

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("CollegePrefs", Context.MODE_PRIVATE)

    fun saveSession(email: String, role: String) {
        prefs.edit().putString("USER_EMAIL", email).putString("USER_ROLE", role).apply()
    }

    fun getUserRole(): String? = prefs.getString("USER_ROLE", null)
    fun getUserEmail(): String? = prefs.getString("USER_EMAIL", null)

    fun clearSession() {
        prefs.edit().clear().apply()
    }
}