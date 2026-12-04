package com.example.rickandmorty.presentation.viewModels

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

/**
 * Base class for the MVI loop: the UI sends [Intent]s, the ViewModel reduces them into a single
 * immutable [State], and one-off events that are not state (navigation) go out as [Effect]s.
 */
abstract class MviViewModel<State, Intent, Effect>(initialState: State) : ViewModel() {

    // The single source of truth for the screen. Only this class can change it.
    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<State> = _state.asStateFlow()

    // A channel, not a StateFlow: each effect is delivered once and is not replayed on rotation.
    private val _effects = Channel<Effect>(Channel.BUFFERED)
    val effects: Flow<Effect> = _effects.receiveAsFlow()

    /** The only way the UI talks to the ViewModel. */
    abstract fun onIntent(intent: Intent)

    /** Produces the next state from the current one, atomically. */
    protected fun setState(reduce: State.() -> State) = _state.update(reduce)

    /** Queues a one-off effect; it waits in the buffer if the screen is not collecting yet. */
    protected fun sendEffect(effect: Effect) {
        _effects.trySend(effect)
    }
}
