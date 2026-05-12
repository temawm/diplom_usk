package com.diplom.food_visor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.diplom.food_visor.ui.navigation.NavGraph
import com.diplom.food_visor.ui.theme.Food_visorTheme

@androidx.camera.core.ExperimentalGetImage
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Food_visorTheme {
                val navController = rememberNavController()
                NavGraph(navController = navController)
            }
        }
    }
}
