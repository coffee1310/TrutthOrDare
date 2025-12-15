package com.example.truthordare

import android.app.Application
import com.example.truthordare.data.db.DatabaseInitializer

class TruthOrDareApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        DatabaseInitializer(this).initializeDatabase()
    }
}