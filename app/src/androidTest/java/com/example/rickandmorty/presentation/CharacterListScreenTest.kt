package com.example.rickandmorty.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import com.example.rickandmorty.ui.theme.RickAndMortyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/**
 * UI test for the stateless [CharacterListScreen]. It runs on a device or emulator and needs no
 * ViewModel: the test supplies the state and records the intents the screen sends back.
 */
class CharacterListScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun idleScreen_showsPrompt_andTypingSendsQueryChangedIntent() {
        // Every intent the screen sends ends up in this list.
        val intents = mutableListOf<CharacterListIntent>()
        composeRule.setContent {
            RickAndMortyApplicationTheme {
                CharacterListScreen(state = CharacterListState(), onIntent = { intents += it })
            }
        }

        // The idle state shows the prompt.
        composeRule.onNodeWithText("Start searching for characters").assertIsDisplayed()

        // Typing into the search field (the only editable node) …
        composeRule.onNode(hasSetTextAction()).performTextInput("rick")

        // … is reported as a single QueryChanged intent.
        assertEquals(listOf(CharacterListIntent.QueryChanged("rick")), intents)
    }
}
