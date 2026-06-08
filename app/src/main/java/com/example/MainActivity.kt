package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.PresencaDatabase
import com.example.data.PresencaRepository
import com.example.ui.screens.MainScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.PresencaViewModel
import com.example.viewmodel.PresencaViewModelFactory

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val database = PresencaDatabase.getDatabase(applicationContext)
    val dao = database.presencaDao()
    val repository = PresencaRepository(dao)
    val factory = PresencaViewModelFactory(repository)
    val viewModel = ViewModelProvider(this, factory)[PresencaViewModel::class.java]

    setContent {
      MyApplicationTheme {
        MainScreen(viewModel = viewModel)
      }
    }
  }
}
