package com.example.rickandmorty

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class, registered in the manifest. `@HiltAndroidApp` makes Hilt generate the
 * app-wide dependency container here, which is why the class is needed even though it is empty.
 */
@HiltAndroidApp
class RickAndMortyApplication : Application() {
}