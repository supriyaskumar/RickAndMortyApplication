package com.example.rickandmorty.presentation

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.rickandmorty.domain.model.Character
import com.example.rickandmorty.presentation.viewModels.CharacterDetailViewModel
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/** Stateful entry point: owns the ViewModel, feeds state down and turns effects into navigation. */
@Composable
fun CharacterDetailRoute(
    onNavigateBack: () -> Unit,
    viewModel: CharacterDetailViewModel = hiltViewModel(),
) {
    // Re-renders whenever the ViewModel publishes a new state; stops collecting in the background.
    val state by viewModel.state.collectAsStateWithLifecycle()

    // One-off events from the ViewModel, handled once.
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            CharacterDetailEffect.NavigateBack -> onNavigateBack()
        }
    }

    CharacterDetailScreen(state = state, onIntent = viewModel::onIntent)
}

/** Stateless screen: renders [state] and reports every user action through [onIntent]. */
@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
fun CharacterDetailScreen(
    state: CharacterDetailState,
    onIntent: (CharacterDetailIntent) -> Unit,
) {
    val configuration = LocalConfiguration.current
    // 600dp is the usual tablet / landscape breakpoint: use the side-by-side layout from there.
    val isWideScreen = configuration.screenWidthDp >= 600

    Scaffold(
        contentWindowInsets = WindowInsets.safeContent,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    // Show the character's name once it has loaded, a generic title until then.
                    val name = (state as? CharacterDetailState.Success)?.character?.name
                    Text(text = name ?: "Character Details")
                },
                navigationIcon = {
                    IconButton(onClick = { onIntent(CharacterDetailIntent.BackClicked) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        }
    ) { paddingValues ->
        // Below the top bar, show exactly one of the three states.
        when (state) {
            is CharacterDetailState.Success -> {
                if (isWideScreen) {
                    DetailContentLandscape(character = state.character, paddingValues)
                } else {
                    DetailContentPortrait(character = state.character, paddingValues)
                }
            }

            is CharacterDetailState.Loading -> {
                LoadingDetailState(paddingValues)
            }

            is CharacterDetailState.Error -> {
                ErrorDetailState(message = state.message, paddingValues)
            }
        }
    }
}

/** Narrow layout: a large image on top, the details in a scrolling column beneath it. */
@Composable
private fun DetailContentPortrait(
    character: Character,
    paddingValues: PaddingValues
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .verticalScroll(rememberScrollState())
            .background(MaterialTheme.colorScheme.background)
    ) {

        AsyncImage(

            model = character.image,
            contentDescription = character.name,
            modifier = Modifier
                .fillMaxWidth()
                .height(400.dp),
            contentScale = ContentScale.Crop,
        )

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = character.name.orEmpty(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            CharacterInfoRows(character = character, showType = true)
        }
    }
}

/** Wide layout: the image fixed on the left, the details scrolling on the right. */
@Composable
private fun DetailContentLandscape(
    character: Character,
    paddingValues: PaddingValues
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .background(MaterialTheme.colorScheme.background)
    ) {

        Box(
            modifier = Modifier
                .width(250.dp)
                .fillMaxHeight()
                .padding(bottom = 16.dp, start = 16.dp)
        ) {
            AsyncImage(
                model = character.image,
                contentDescription = character.name,
                modifier = Modifier
                    .fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Text(
                text = character.name.orEmpty(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp),
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!character.type.isNullOrEmpty()) {
                Text(
                    text = character.type,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }
            HorizontalDivider(modifier = Modifier.padding(bottom = 12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CharacterInfoRows(character = character, showType = false)
            }
        }
    }
}

/** Shown when the character could not be loaded, with the reason underneath. */
@Composable
private fun ErrorDetailState(
    message: String,
    paddingValues: PaddingValues
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = "Failed to load character",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

/** Full-size spinner shown while the character is loading. */
@Composable
private fun LoadingDetailState(paddingValues: PaddingValues) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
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
                text = "Loading character...",
                modifier = Modifier.padding(top = 16.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** The labeled rows shared by the portrait and wide layouts. */
@Composable
private fun CharacterInfoRows(character: Character, showType: Boolean) {
    // Date formatting is not free; redo it only when the value changes.
    val created = remember(character.created) { formatDate(character.created) }
    DetailRow(label = "Species", value = character.species)
    DetailRow(label = "Status", value = character.status)
    DetailRow(label = "Origin", value = character.origin?.name)
    if (showType && !character.type.isNullOrEmpty()) {
        DetailRow(label = "Type", value = character.type)
    }
    DetailRow(label = "Created", value = created)
}

/** A small label with its value underneath; a missing value is shown as "Unknown". */
@Composable
private fun DetailRow(
    label: String, value: String?
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(end = 4.dp)
        )
        Text(
            text = value ?: "Unknown",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

/**
 * Turns the API's timestamp (for example `2017-11-04T18:48:46.250Z`) into a short date such as
 * "Nov 4, 2017". Returns the input unchanged if it cannot be parsed, and null for null.
 */
private fun formatDate(dateString: String?): String? {
    if (dateString == null) return null
    return try {
        // The API sends UTC timestamps; the 'Z' is matched literally, so set the zone explicitly.
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        inputFormat.timeZone = TimeZone.getTimeZone("UTC")
        // Display in the user's own locale and time zone.
        val outputFormat = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
        val date = inputFormat.parse(dateString)
        date?.let { outputFormat.format(it) } ?: dateString
    } catch (_: Exception) {
        dateString
    }
}