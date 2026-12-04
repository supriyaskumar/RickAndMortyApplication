package com.example.rickandmorty.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.rickandmorty.domain.model.Character
import com.example.rickandmorty.presentation.viewModels.CharacterListViewModel
import com.example.rickandmorty.ui.theme.OnStatusAliveGreen
import com.example.rickandmorty.ui.theme.OnStatusAliveGreenDark
import com.example.rickandmorty.ui.theme.StatusAliveGreen
import com.example.rickandmorty.ui.theme.StatusAliveGreenDark
import kotlinx.collections.immutable.ImmutableList

/** Stateful entry point: owns the ViewModel, feeds state down and turns effects into navigation. */
@Composable
fun CharacterListRoute(
    onNavigateToDetail: (Int) -> Unit,
    viewModel: CharacterListViewModel = hiltViewModel(),
) {
    // Re-renders whenever the ViewModel publishes a new state; stops collecting in the background.
    val state by viewModel.state.collectAsStateWithLifecycle()

    // One-off events from the ViewModel, handled once.
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is CharacterListEffect.NavigateToDetail -> onNavigateToDetail(effect.characterId)
        }
    }

    CharacterListScreen(state = state, onIntent = viewModel::onIntent)
}

/** Stateless screen: renders [state] and reports every user action through [onIntent]. */
@Composable
fun CharacterListScreen(
    state: CharacterListState,
    onIntent: (CharacterListIntent) -> Unit,
    color: Color = MaterialTheme.colorScheme.surface,
) {
    // Scaffold supplies the insets that keep content clear of the system bars.
    Scaffold(
        contentWindowInsets = WindowInsets.safeContent
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .background(color)
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp)
                .fillMaxSize()
        ) {
            Text(
                text = "Rick & Morty",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(vertical = 16.dp)
            )
            SearchBarWithProgress(
                query = state.query,
                onSearchQueryChanged = { onIntent(CharacterListIntent.QueryChanged(it)) },
                isSearching = state.isSearching
            )
            // Below the search bar, show exactly one of the four search stages.
            when (val result = state.result) {
                is SearchResult.Idle -> IdleState()
                is SearchResult.Loading -> LoadingState()

                is SearchResult.Success -> {
                    if (result.characters.isEmpty()) {
                        EmptyState(state.query)
                    } else {
                        CharacterGrid(
                            characters = result.characters,
                            onCharacterClick = { onIntent(CharacterListIntent.CharacterClicked(it)) }
                        )
                    }
                }

                is SearchResult.Error -> ErrorState(message = result.message)
            }
        }
    }
}

/** Shown before the first search and after the field is cleared. */
@Composable
private fun IdleState() {
    MessageState(title = "Start searching for characters")
}

/** The search field, with a small spinner at its end while a request is running. */
@Composable
private fun SearchBarWithProgress(
    query: String,
    onSearchQueryChanged: (String) -> Unit = {},
    isSearching: Boolean
) {
    OutlinedTextField(
        value = query,
        onValueChange = onSearchQueryChanged,
        shape = RoundedCornerShape(8.dp),
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        placeholder = {
            Text(
                "Search characters...",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = MaterialTheme.colorScheme.primary
            )
        },
        trailingIcon = {
            AnimatedVisibility(
                visible = isSearching,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 2.dp
                )
            }
        }
    )
}

/** Scrollable grid of result cards; the column count adapts to the screen width. */
@Composable
private fun CharacterGrid(
    characters: ImmutableList<Character>,
    onCharacterClick: (Int) -> Unit = {}
) {
    LazyVerticalGrid(
        // As many columns as fit, each at least 140dp wide.
        columns = GridCells.Adaptive(140.dp),
        modifier = Modifier
            .fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(
            items = characters,
            // Stable keys let the grid keep item state and scroll position when the list changes.
            key = { character -> character.id ?: character.hashCode() }
        ) { character ->
            CharacterCard(
                character = character,
                onCharacterClick = { character.id?.let(onCharacterClick) }
            )
        }
    }
}

/** One result: the character's image with a status badge on top, and the name below. */
@Composable
private fun CharacterCard(
    character: Character,
    onCharacterClick: () -> Unit
) {
    Card(
        onClick = onCharacterClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.onSurfaceVariant)
            ) {
                AsyncImage(
                    model = character.image,
                    contentDescription = character.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentScale = ContentScale.Crop,
                )
                if (!character.status.isNullOrEmpty()) {
                    StatusBadge(
                        status = character.status,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = character.name.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

/** Colored pill showing whether the character is alive, dead or unknown. */
@Composable
private fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    // Alive is green, Dead uses the error color, anything else a neutral one.
    val darkTheme = isSystemInDarkTheme()
    val [backgroundColor, textColor] = when (status) {
        "Alive" -> if (darkTheme) {
            Pair(StatusAliveGreenDark, OnStatusAliveGreenDark)
        } else {
            Pair(StatusAliveGreen, OnStatusAliveGreen)
        }
        "Dead" -> Pair(MaterialTheme.colorScheme.error, MaterialTheme.colorScheme.onError)
        else -> Pair(MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.onSecondary)
    }
    Box(
        modifier = modifier
            .background(backgroundColor, RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(
            text = status,
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
        )
    }
}

/** Full-size spinner shown while a search is running. */
@Composable
private fun LoadingState() {
    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(48.dp),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Loading characters...",
                modifier = Modifier.padding(top = 16.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

/** Shown when a search fails, with the reason underneath. */
@Composable
private fun ErrorState(message: String) {
    MessageState(
        title = "Something went wrong",
        subtitle = message,
        subtitleColor = MaterialTheme.colorScheme.error
    )
}

/** Shown when a search succeeds but returns no characters. */
@Composable
private fun EmptyState(searchQuery: String = "") {
    if (searchQuery.isEmpty()) {
        MessageState(title = "Search for a character")
    } else {
        MessageState(
            title = "No characters found",
            subtitle = "Try searching for a different character"
        )
    }
}

/** Centered headline with an optional line of supporting text, used for idle, empty and error. */
@Composable
private fun MessageState(
    title: String,
    subtitle: String? = null,
    subtitleColor: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = subtitleColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
