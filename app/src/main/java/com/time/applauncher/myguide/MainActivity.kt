package com.time.applauncher.myguide

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.time.applauncher.myguide.presentation.navigation.NavGraph
import com.time.applauncher.myguide.ui.theme.MyGuideTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyGuideTheme {
                val navController = rememberNavController()
                NavGraph(navController = navController)
            }
        }
    }
}
