package com.boneclaw.core.network.interceptor

import com.boneclaw.core.common.result.AppException
import com.boneclaw.core.network.dto.ErrorResponseDto
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject

class ErrorInterceptor @Inject constructor(
    private val json: Json
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        val response = try {
            chain.proceed(request)
        } catch (e: UnknownHostException) {
            throw AppException.Network.NoConnection
        } catch (e: SocketTimeoutException) {
            throw AppException.Network.Timeout
        } catch (e: IOException) {
            throw AppException.Network.Unknown(e.message, e)
        }

        // Don't throw exceptions for error responses - let Retrofit handle them
        // This prevents crashes on the OkHttp dispatcher thread
        return response
    }

    private fun parseError(code: Int, errorBody: String?): AppException {
        return when (code) {
            401 -> AppException.Api.Unauthorized
            404 -> {
                val error = tryParseErrorBody(errorBody)
                AppException.Api.NotFound(error?.error ?: "Resource")
            }
            in 400..499 -> {
                val error = tryParseErrorBody(errorBody)
                if (error != null) {
                    AppException.Api.BadRequest(error.error, error.message)
                } else {
                    AppException.Api.BadRequest("Bad Request", "Invalid request")
                }
            }
            in 500..599 -> AppException.Api.ServerError(code)
            else -> AppException.Unknown("HTTP $code")
        }
    }

    private fun tryParseErrorBody(errorBody: String?): ErrorResponseDto? {
        if (errorBody.isNullOrBlank()) return null
        return try {
            json.decodeFromString<ErrorResponseDto>(errorBody)
        } catch (e: Exception) {
            null
        }
    }
}
