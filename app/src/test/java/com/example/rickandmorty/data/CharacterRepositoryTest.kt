package com.example.rickandmorty.data

import com.example.rickandmorty.data.network.repository.CharacterRepository
import com.example.rickandmorty.data.network.repository.CharactersApi
import com.example.rickandmorty.domain.exception.AppException
import com.example.rickandmorty.domain.model.Character
import com.example.rickandmorty.domain.model.Characters
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

/** JVM unit test for [CharacterRepository]: no Android device and no real network involved. */
class CharacterRepositoryTest {

    /** An API that answers every search with HTTP 404, as the real one does for no matches. */
    private val notFoundApi = object : CharactersApi {
        override suspend fun getCharacters(name: String): Characters =
            throw HttpException(Response.error<Characters>(404, "".toResponseBody()))

        override suspend fun getCharacterById(id: Int): Character =
            throw HttpException(Response.error<Character>(404, "".toResponseBody()))
    }

    @Test
    fun getCharacters_whenApiReturns404_throwsApiExceptionWithNotFoundMessage() = runBlocking {
        // Given a repository whose API always answers 404
        val repository = CharacterRepository(notFoundApi)

        // When a search runs, then the 404 is reported as an ApiException with a readable message
        try {
            repository.getCharacters("nobody")
            fail("Expected an ApiException")
        } catch (e: AppException.ApiException) {
            assertEquals("Characters not found", e.message)
        }
    }
}
