package com.example.androidproject

import android.app.Application
import com.example.androidproject.data.ShuttleRepository

class ShuttleApplication : Application() {
    val repository = ShuttleRepository()
}