package com.example

import android.app.Application
import com.example.data.repository.FirebaseManager

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseManager.init(this)
    }
}
