package com.example.rickandmorty.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.Flow

/** Collects one-off [effects] while the screen is at least started. */
@Composable
fun <Effect> CollectEffects(effects: Flow<Effect>, onEffect: (Effect) -> Unit) {
    // The screen's lifecycle, used to pause collection while it is not visible.
    val lifecycleOwner = LocalLifecycleOwner.current
    // Always call the newest lambda, even though the coroutine below is started only once.
    val currentOnEffect by rememberUpdatedState(onEffect)
    LaunchedEffect(effects, lifecycleOwner) {
        // Collect only while started; effects sent in the background wait until the user returns.
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            effects.collect { currentOnEffect(it) }
        }
    }
}
