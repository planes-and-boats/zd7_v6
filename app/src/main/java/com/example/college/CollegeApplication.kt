package com.example.college

import android.app.Application
import com.example.college.data.local.AppDatabase
import com.example.college.data.local.DatabaseSeeder

class CollegeApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        DatabaseSeeder.seedDatabase(this, AppDatabase.getDatabase(this))
    }
}