package com.example

import android.app.Application
import com.example.data.local.RakazoDatabase
import com.example.data.local.SessionPreferences
import com.example.data.repository.RakazoRepository

class RakazoApplication : Application() {
    val database: RakazoDatabase by lazy { RakazoDatabase.getInstance(this) }
    val preferences: SessionPreferences by lazy { SessionPreferences(this) }
    val repository: RakazoRepository by lazy { RakazoRepository(database.dao(), preferences) }
}
