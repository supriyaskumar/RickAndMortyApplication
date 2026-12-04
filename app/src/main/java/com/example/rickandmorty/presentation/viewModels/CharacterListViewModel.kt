package com.example.rickandmorty.presentation.viewModels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.rickandmorty.data.network.repository.CharacterRepository
import com.example.rickandmorty.domain.exception.toErrorMessage
import com.example.rickandmorty.presentation.CharacterListEffect
import com.example.rickandmorty.presentation.CharacterListIntent
import com.example.rickandmorty.presentation.CharacterListState
import com.example.rickandmorty.presentation.SearchResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the character list. It keeps the search text in [SavedStateHandle] so it
 * survives process death, debounces it, and runs the search.
 */
@HiltViewModel
class CharacterListViewModel @Inject constructor(
    private val repo: CharacterRepository,
    private val savedStateHandle: SavedStateHandle,
) : MviViewModel<CharacterListState, CharacterListIntent, CharacterListEffect>(
    CharacterListState(query = savedStateHandle[KEY_QUERY] ?: "")
) {

    // Start watching the query as soon as the ViewModel exists.
    init {
        observeQuery()
    }

    override fun onIntent(intent: CharacterListIntent) {
        when (intent) {
            // Show the new text at once; saving it also feeds the debounced search below.
            is CharacterListIntent.QueryChanged -> {
                setState { copy(query = intent.query) }
                savedStateHandle[KEY_QUERY] = intent.query
            }

            // Navigation is not state, so it goes out as an effect.
            is CharacterListIntent.CharacterClicked ->
                sendEffect(CharacterListEffect.NavigateToDetail(intent.characterId))
        }
    }

    /** Runs a search whenever the saved query changes. */
    @OptIn(FlowPreview::class)
    private fun observeQuery() {
        viewModelScope.launch {
            savedStateHandle.getStateFlow(KEY_QUERY, "")
                // Clearing the field resets at once; typing waits for a pause.
                .debounce { query -> if (query.isEmpty()) 0L else SEARCH_DEBOUNCE_MS }
                // collectLatest cancels the previous search when a newer query arrives.
                .collectLatest { query -> search(query) }
        }
    }

    /** Performs one search and writes each stage of it into the state. */
    private suspend fun search(query: String) {
        // An empty field means "no search", not "search for everything".
        if (query.isEmpty()) {
            setState { copy(result = SearchResult.Idle) }
            return
        }
        setState { copy(result = SearchResult.Loading) }
        val result = try {
            // Drop null entries so the UI only deals with real characters.
            val characters = repo.getCharacters(query).results.orEmpty().filterNotNull()
            SearchResult.Success(characters.toImmutableList())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            SearchResult.Error(e.toErrorMessage())
        }
        setState { copy(result = result) }
    }

    private companion object {
        // Key under which the query is stored in SavedStateHandle.
        const val KEY_QUERY = "query"
        // How long the user must stop typing before a request is sent.
        const val SEARCH_DEBOUNCE_MS = 500L
    }
}
