package com.example.rickandmorty.presentation

import androidx.compose.runtime.Immutable
import com.example.rickandmorty.domain.model.Character
import kotlinx.collections.immutable.ImmutableList

// MVI contract for the character list screen: the State it renders, the Intents the user can
// send, and the one-off Effects the ViewModel can emit.

/** Everything the list screen needs to draw itself. */
@Immutable
data class CharacterListState(
    // The text currently in the search field.
    val query: String = "",
    // What the search for that text has produced so far.
    val result: SearchResult = SearchResult.Idle,
) {
    // Derived, so it can never disagree with [result]; drives the spinner in the search field.
    val isSearching: Boolean get() = result is SearchResult.Loading
}

/** The stages of a search. Exactly one applies at a time. */
@Immutable
sealed interface SearchResult {
    /** Nothing has been searched yet, or the field was cleared. */
    data object Idle : SearchResult
    /** A request is in flight. */
    data object Loading : SearchResult
    /** The request finished; [characters] may be empty. */
    data class Success(val characters: ImmutableList<Character>) : SearchResult
    /** The request failed; [message] is shown to the user. */
    data class Error(val message: String) : SearchResult
}

/** Everything the user can do on the list screen. */
sealed interface CharacterListIntent {
    /** The user edited the search field. */
    data class QueryChanged(val query: String) : CharacterListIntent
    /** The user tapped a character card. */
    data class CharacterClicked(val characterId: Int) : CharacterListIntent
}

/** One-off events that are not state and must be handled once. */
sealed interface CharacterListEffect {
    /** Open the detail screen for [characterId]. */
    data class NavigateToDetail(val characterId: Int) : CharacterListEffect
}
