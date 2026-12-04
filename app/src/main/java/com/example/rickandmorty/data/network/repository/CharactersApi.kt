package com.example.rickandmorty.data.network.repository

import com.example.rickandmorty.domain.model.Characters
import com.example.rickandmorty.domain.model.Character
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** Retrofit description of the Rick and Morty REST endpoints. Failures surface as exceptions. */
interface CharactersApi {
    /** Searches characters by [name]. The API answers 404 when nothing matches. */
    @GET("character")
    suspend fun getCharacters(@Query("name") name: String): Characters

    /** Fetches a single character by its [id]. */
    @GET("character/{id}")
    suspend fun getCharacterById(@Path("id") id: Int): Character
}