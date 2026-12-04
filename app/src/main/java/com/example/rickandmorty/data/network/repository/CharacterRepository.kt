package com.example.rickandmorty.data.network.repository

import com.example.rickandmorty.domain.exception.AppException
import com.example.rickandmorty.domain.model.Character
import com.example.rickandmorty.domain.model.Characters
import kotlinx.coroutines.CancellationException
import java.io.IOException
import retrofit2.HttpException
import javax.inject.Inject

/**
 * The single entry point the ViewModels use for character data. It wraps [CharactersApi] and
 * converts every failure into an [AppException] that carries a user-facing message.
 */
class CharacterRepository @Inject constructor(private val api: CharactersApi) {

    /** Searches characters by [name]. */
    suspend fun getCharacters(name: String): Characters =
        safeApiCall(notFoundMessage = "Characters not found") {
            api.getCharacters(name)
        }

    /** Loads one character. Rejects ids the API can never have before making a request. */
    suspend fun getCharacterById(id: Int): Character =
        safeApiCall(notFoundMessage = "Character not found") {
            if (id <= 0) {
                throw AppException.ApiException("Invalid character id")
            }
            api.getCharacterById(id)
        }

    /**
     * Runs [call] and maps any failure to an [AppException], keeping the original as its cause.
     * No dispatcher switch is needed: Retrofit suspend functions are already main-safe.
     */
    private suspend fun <T> safeApiCall(
        notFoundMessage: String,
        call: suspend () -> T,
    ): T =
        try {
            call()
        } catch (e: CancellationException) {
            // Cancellation is not a failure: rethrow so the coroutine stops normally.
            throw e
        } catch (e: AppException) {
            // Already in our own format (thrown by the checks above): pass it through.
            throw e
        } catch (e: HttpException) {
            // The server answered, but with an error status code.
            val message = when (e.code()) {
                404 -> notFoundMessage
                in 500..599 -> "Server error, Please try again later"
                else -> "Something went wrong"
            }
            throw AppException.ApiException(message, e)
        } catch (e: IOException) {
            // The request never completed: no connection, timeout, DNS failure.
            throw AppException.NetworkException("Please check your internet connection", e)
        } catch (e: Exception) {
            // Anything else, for example a response that could not be parsed.
            throw AppException.UnknownException(e.message ?: "Something went wrong", e)
        }
}
