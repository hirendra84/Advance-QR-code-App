package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.data.AppDatabase
import com.example.data.ScanRepository
import com.example.navigation.AppNavigation
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.ScanViewModel
import com.example.viewmodel.ScanViewModelFactory

class MainActivity : ComponentActivity() {
    
    private val database by lazy { AppDatabase.getDatabase(applicationContext) }
    private val repository by lazy { ScanRepository(database.scanRecordDao()) }
    
    private val viewModel: ScanViewModel by viewModels {
        ScanViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        enableEdgeToEdge()
        
        setContent {
            val isDarkTheme by viewModel.isDarkTheme.collectAsState()
            
            MyApplicationTheme(darkTheme = isDarkTheme) {
                // Main Scaffold container respecting Edge to Edge
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    // Set up local safe toast handler matching MVVM guidelines
                    val toastMessage by viewModel.toastEvent.collectAsState()
                    LaunchedEffect(toastMessage) {
                        toastMessage?.let {
                            Toast.makeText(this@MainActivity, it, Toast.LENGTH_SHORT).show()
                            viewModel.clearToast()
                        }
                    }

                    // Main Navigation Graph
                    AppNavigation(viewModel = viewModel)
                }
            }
        }
    }
}
