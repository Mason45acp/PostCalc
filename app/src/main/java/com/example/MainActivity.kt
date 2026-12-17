package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CalculationRepository
import com.example.data.PostCalcDatabase
import com.example.ui.PostCalcApp
import com.example.ui.PostCalcViewModel
import com.example.ui.theme.PostCalcTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = PostCalcDatabase.getInstance(applicationContext)
        val repository = CalculationRepository(
            context = applicationContext,
            dao = database.savedCalculationDao()
        )
        val viewModelFactory = PostCalcViewModel.Factory(repository)

        setContent {
            val viewModel: PostCalcViewModel = viewModel(factory = viewModelFactory)
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            PostCalcTheme(themeMode = uiState.preferences.themeMode) {
                PostCalcApp(viewModel = viewModel)
            }
        }
    }
}
