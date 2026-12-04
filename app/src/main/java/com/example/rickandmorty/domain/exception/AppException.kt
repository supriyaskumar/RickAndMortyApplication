package com.example.rickandmorty.domain.exception

/**
 * The app's own error types. The repository converts every failure into one of these, and the
 * message is written for the user. [cause] keeps the original exception for debugging.
 */
sealed class AppException(message: String, cause: Throwable? = null) : Exception(message, cause) {
    /** The request could not reach the server. */
    class NetworkException(message: String, cause: Throwable? = null) : AppException(message, cause)
    /** The server responded with an error, or the request was invalid. */
    class ApiException(message: String, cause: Throwable? = null) : AppException(message, cause)
    /** Any failure that fits neither of the above. */
    class UnknownException(message: String, cause: Throwable? = null) : AppException(message, cause)
}

/** The user-facing message: an [AppException] carries its own, anything else gets a generic one. */
fun Throwable.toErrorMessage(): String =
    (this as? AppException)?.message ?: "An error occurred"
