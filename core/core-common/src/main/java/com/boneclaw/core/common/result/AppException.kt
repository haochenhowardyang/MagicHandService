package com.boneclaw.core.common.result

sealed class AppException(
    override val message: String? = null,
    override val cause: Throwable? = null
) : RuntimeException(message, cause) {

    sealed class Network(message: String? = null, cause: Throwable? = null) : AppException(message, cause) {
        data object NoConnection : Network("No internet connection")
        data object Timeout : Network("Request timed out")
        data class Unknown(override val message: String? = null, override val cause: Throwable? = null) : Network(message, cause)
    }

    sealed class Api(message: String? = null, cause: Throwable? = null) : AppException(message, cause) {
        data class NotFound(val resource: String) : Api("$resource not found")
        data class BadRequest(val error: String, override val message: String) : Api(message)
        data class ServerError(val code: Int) : Api("Server error: $code")
        data object Unauthorized : Api("Unauthorized")
    }

    sealed class Local(message: String? = null, cause: Throwable? = null) : AppException(message, cause) {
        data class DatabaseError(override val message: String? = null, override val cause: Throwable? = null) : Local(message, cause)
    }

    data class Unknown(
        override val message: String? = null,
        override val cause: Throwable? = null
    ) : AppException(message, cause)
}

fun AppException.toUserMessage(): String = when (this) {
    is AppException.Network.NoConnection -> "No internet connection. Please check your network."
    is AppException.Network.Timeout -> "Request timed out. Please try again."
    is AppException.Network.Unknown -> message ?: "Network error occurred."
    is AppException.Api.NotFound -> "$resource not found."
    is AppException.Api.BadRequest -> message
    is AppException.Api.ServerError -> "Server error. Please try again later."
    is AppException.Api.Unauthorized -> "Session expired. Please log in again."
    is AppException.Local.DatabaseError -> "Local storage error."
    is AppException.Unknown -> message ?: "An unexpected error occurred."
}
