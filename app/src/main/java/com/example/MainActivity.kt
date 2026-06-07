package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.AppDatabase
import com.example.data.DrivingRepository
import com.example.data.GeminiRepository
import com.example.ui.DrivingViewModel
import com.example.ui.DrivingViewModelFactory
import com.example.ui.screens.MainAppContent
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize local SQLite Room Database instance
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = DrivingRepository(database.drivingDao())
        val geminiRepository = GeminiRepository()

        // Hook up state manager with standard factory definitions
        val factory = DrivingViewModelFactory(repository, geminiRepository)
        val viewModel = ViewModelProvider(this, factory)[DrivingViewModel::class.java]

        setContent {
            MyApplicationTheme {
                MainAppContent(viewModel = viewModel)
            }
        }
    }
}

