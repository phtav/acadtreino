package com.example.treinos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.treinos.ui.navigation.AppNavigation
import com.example.treinos.ui.theme.TreinosTheme

/** Única Activity do app. Toda a interface é Jetpack Compose e a navegação usa Navigation 3. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TreinosTheme {
                AppNavigation()
            }
        }
    }
}
