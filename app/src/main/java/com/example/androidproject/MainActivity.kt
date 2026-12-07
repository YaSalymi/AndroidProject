package com.example.androidproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.example.androidproject.navigation.ShuttleNavigation

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = (application as ShuttleApplication).repository
        setContent {
            MaterialTheme {
                ShuttleNavigation(repository = repository)
            }
        }
    }
}