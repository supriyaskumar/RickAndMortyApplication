package com.example.rickandmorty.presentation.viewModels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.rickandmorty.data.network.repository.CharacterRepository
import com.example.rickandmorty.domain.exception.toErrorMessage
import com.example.rickandmorty.presentation.CharacterDetailEffect
import com.example.rickandmorty.presentation.CharacterDetailIntent
import com.example.rickandmorty.presentation.CharacterDetailState
import com.example.rickandmorty.presentation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the character detail screen. It reads the character id from the navigation
 * argument and loads that character once, when it is created.
 */
@HiltViewModel
class CharacterDetailViewModel @Inject constructor(
    private val repo: CharacterRepository,
    savedStateHandle: SavedStateHandle,
) : MviViewModel<CharacterDetailState, CharacterDetailIntent, CharacterDetailEffect>(
    CharacterDetailState.Loading
) {
    // Filled in by Navigation from the route argument.
    private val characterId: Int = checkNotNull(savedStateHandle[Routes.CHARACTER_ID_ARG])

    // Load immediately; the ViewModel survives rotation, so this runs once per visit.
    init {
        loadCharacter()
    }

    override fun onIntent(intent: CharacterDetailIntent) {
        when (intent) {
            // Navigation is not state, so it goes out as an effect.
            CharacterDetailIntent.BackClicked -> sendEffect(CharacterDetailEffect.NavigateBack)
        }
    }

    /** Fetches the character and replaces the Loading state with the outcome. */
    private fun loadCharacter() {
        viewModelScope.launch {
            val result = try {
                CharacterDetailState.Success(repo.getCharacterById(characterId))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                CharacterDetailState.Error(e.toErrorMessage())
            }
            setState { result }
        }
    }
}
