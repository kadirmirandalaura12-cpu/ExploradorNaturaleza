package com.upb.exploradornaturaleza

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.upb.exploradornaturaleza.ui.navigation.AppNavigation
import com.upb.exploradornaturaleza.ui.theme.ExploradorNaturalezaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExploradorNaturalezaTheme {
                AppNavigation()
            }
        }
    }
}
