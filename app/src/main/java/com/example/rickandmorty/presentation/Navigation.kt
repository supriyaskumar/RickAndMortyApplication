package com.example.rickandmorty.presentation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

/** Route strings for the navigation graph, kept in one place so they cannot drift apart. */
internal object Routes {
    // The start destination: search and results.
    const val CHARACTER_LIST = "characterList"

    // The detail route carries the character id as a path argument.
    const val CHARACTER_ID_ARG = "characterId"
    const val CHARACTER_DETAIL = "characterDetail/{$CHARACTER_ID_ARG}"

    /** Builds the concrete detail route for [characterId]. */
    fun characterDetail(characterId: Int) = "characterDetail/$characterId"
}

/** The app's navigation graph: the character list, and a detail screen opened from it. */
@Composable
fun Navigation() {
    // Remembers the back stack across recompositions and configuration changes.
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Routes.CHARACTER_LIST) {
        composable(Routes.CHARACTER_LIST) {
            CharacterListRoute(
                onNavigateToDetail = { characterId ->
                    navController.navigate(Routes.characterDetail(characterId)) {
                        // A quick double tap must not open the same detail screen twice.
                        launchSingleTop = true
                    }
                },
            )
        }
        composable(
            route = Routes.CHARACTER_DETAIL,
            // CharacterDetailViewModel reads this argument from its SavedStateHandle.
            arguments = listOf(navArgument(Routes.CHARACTER_ID_ARG) { type = NavType.IntType }),
        ) {
            CharacterDetailRoute(onNavigateBack = { navController.navigateUp() })
        }
    }
}
