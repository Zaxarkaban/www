package com.example.a2_vers

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.a2_vers.navigation.NavGraph
import com.example.a2_vers.ui.theme._2_versTheme
import com.example.a2_vers.ui.viewmodel.BirthdayEditViewModel
import com.example.a2_vers.ui.viewmodel.BirthdayListViewModel

/**
 * Главная активность приложения
 */
class MainActivity : ComponentActivity() {
    
    // Запрос разрешения на уведомления для Android 13+
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Запрашиваем разрешение на уведомления для Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        
        val app = application as BirthdayApp
        
        setContent {
            _2_versTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    BirthdayAppContent(app)
                }
            }
        }
    }
}

@Composable
fun BirthdayAppContent(app: BirthdayApp) {
    val navController = rememberNavController()
    
    // Создаем ViewModels
    val listViewModel: BirthdayListViewModel = viewModel(
        factory = ViewModelFactory(
            app.birthdayRepository,
            app.notificationScheduler
        )
    )
    
    val editViewModel: BirthdayEditViewModel = viewModel(
        factory = ViewModelFactory(
            app.birthdayRepository,
            app.notificationScheduler
        )
    )
    
    NavGraph(
        navController = navController,
        listViewModel = listViewModel,
        editViewModel = editViewModel
    )
}
