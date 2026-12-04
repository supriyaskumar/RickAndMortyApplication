package com.example.rickandmorty

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.rickandmorty.presentation.Navigation
import com.example.rickandmorty.ui.theme.RickAndMortyApplicationTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * The app's only activity. It hosts the Compose UI; every screen is a destination in [Navigation].
 * `@AndroidEntryPoint` lets Hilt inject into this activity and the ViewModels created under it.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Draw behind the status and navigation bars; each screen's Scaffold applies the insets.
        enableEdgeToEdge()
        setContent {
            RickAndMortyApplicationTheme {
                Navigation()
            }
        }
    }
}
