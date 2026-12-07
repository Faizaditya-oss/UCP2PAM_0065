package com.faiz.ternakku.data.repository

import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException
import com.google.gson.JsonParser

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String, val code: Int? = null) : Result<Nothing>()
    data object Unauthorized : Result<Nothing>()
    data object Loading : Result<Nothing>()
}

internal suspend fun <T> executeApiCall(
    unauthorizedOnAuthError: Boolean = false,
    call: suspend () -> Response<T>
): Result<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                Result.Success(body)
            } else {
                Result.Error("Respons server kosong")
            }
        } else if (unauthorizedOnAuthError && response.code() in setOf(401, 403)) {
            Result.Unauthorized
        } else {
            Result.Error(readErrorMessage(response), response.code())
        }
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: IOException) {
        Result.Error("Tidak dapat terhubung ke server")
    } catch (_: Exception) {
        Result.Error("Terjadi kesalahan. Silakan coba lagi.")
    }
}

private fun readErrorMessage(response: Response<*>): String {
    if (response.code() >= 500) {
        return "Server sedang bermasalah. Silakan coba lagi nanti."
    }

    val body = response.errorBody()?.string()
    val errorObject = try {
        body?.let(JsonParser::parseString)
            ?.takeIf { it.isJsonObject }
            ?.asJsonObject
    } catch (_: Exception) {
        null
    }

    val message = errorObject
        ?.get("message")
        ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }
        ?.asString
    val validationMessage = errorObject
        ?.get("errors")
        ?.takeIf { it.isJsonArray }
        ?.asJsonArray
        ?.firstNotNullOfOrNull { error ->
            error.takeIf { it.isJsonObject }
                ?.asJsonObject
                ?.get("msg")
                ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }
                ?.asString
        }

    sequenceOf(validationMessage, message)
        .filterNotNull()
        .firstOrNull {
            it.isNotBlank() && !it.looksLikeStackTrace() && !it.isGenericError()
        }
        ?.let { return it }

    return when {
        response.code() >= 500 -> "Server sedang bermasalah. Silakan coba lagi nanti."
        response.code() >= 400 -> "Permintaan gagal. Silakan periksa data dan coba lagi."
        else -> "Terjadi kesalahan. Silakan coba lagi."
    }
}

private fun String.looksLikeStackTrace(): Boolean =
    contains("\tat ") ||
        contains("\n at ") ||
        contains("Exception") ||
        contains("java.")

private fun String.isGenericError(): Boolean {
    val normalized = trim().lowercase()
    return normalized.startsWith("terjadi kesalahan") ||
        normalized.startsWith("internal server error") ||
        normalized.startsWith("permintaan gagal")
}

internal fun <T, R> Result<T>.mapSuccess(transform: (T) -> R): Result<R> {
    return when (this) {
        is Result.Success -> Result.Success(transform(data))
        is Result.Error -> Result.Error(message, code)
        Result.Unauthorized -> Result.Unauthorized
        Result.Loading -> Result.Loading
    }
}
