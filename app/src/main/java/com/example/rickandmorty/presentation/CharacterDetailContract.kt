package com.example.rickandmorty.presentation

import androidx.compose.runtime.Immutable
import com.example.rickandmorty.domain.model.Character

// MVI contract for the character detail screen: the State it renders, the Intents the user can
// send, and the one-off Effects the ViewModel can emit.

/** What the detail screen shows. Exactly one applies at a time. */
@Immutable
sealed interface CharacterDetailState {
    /** The character is being fetched. */
    data object Loading : CharacterDetailState
    /** The character loaded. */
    data class Success(val character: Character) : CharacterDetailState
    /** Loading failed; [message] is shown to the user. */
    data class Error(val message: String) : CharacterDetailState
}

/** Everything the user can do on the detail screen. */
sealed interface CharacterDetailIntent {
    /** The user tapped the back arrow in the top bar. */
    data object BackClicked : CharacterDetailIntent
}

/** One-off events that are not state and must be handled once. */
sealed interface CharacterDetailEffect {
    /** Leave the detail screen. */
    data object NavigateBack : CharacterDetailEffect
}
