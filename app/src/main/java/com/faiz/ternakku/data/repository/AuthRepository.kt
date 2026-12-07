package com.faiz.ternakku.data.repository

import android.util.Log
import com.google.gson.JsonParser
import com.google.gson.JsonSyntaxException
import com.faiz.ternakku.data.model.LoginRequest
import com.faiz.ternakku.data.model.LoginResponse
import com.faiz.ternakku.data.model.RegisterRequest
import com.faiz.ternakku.data.model.RegisterResponse
import com.faiz.ternakku.data.remote.ApiService
import java.io.IOException

class AuthRepository(
    private val apiService: ApiService
) {
    suspend fun register(request: RegisterRequest): Result<RegisterResponse?> {
        return try {
            val response = apiService.register(request)
            Log.d("TernakKU", "Register HTTP ${response.code()}")
            if (response.isSuccessful) {
                response.body()?.close()
                Result.Success(null)
            } else {
                val code = response.code()
                val message = response.errorBody()?.use { errorBody ->
                    try {
                        JsonParser.parseString(errorBody.string())
                            .takeIf { it.isJsonObject }
                            ?.asJsonObject
                            ?.get("message")
                            ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }
                            ?.asString
                    } catch (e: Exception) {
                        Log.e("TernakKU", "Register gagal: ${e::class.simpleName} ${e.message}", e)
                        null
                    }
                } ?: if (code >= 500) "Server bermasalah ($code)" else "Permintaan gagal ($code)"
                Result.Error(message, code)
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("TernakKU", "Register gagal: ${e::class.simpleName} ${e.message}", e)
            Result.Error(
                if (e is IOException) "Tidak dapat terhubung ke server"
                else "Terjadi kesalahan. Silakan coba lagi."
            )
        }
    }

    suspend fun login(request: LoginRequest): Result<LoginResponse> {
        return try {
            val response = apiService.login(request)
            Log.d("TernakKU", "Login HTTP ${response.code()}")
            if (response.isSuccessful) {
                response.body()?.let { Result.Success(it) }
                    ?: Result.Error("Format balasan server tidak sesuai")
            } else {
                val code = response.code()
                val message = if (code >= 500) {
                    "Server bermasalah ($code)"
                } else {
                    val errorBody = response.errorBody()?.string()
                    try {
                        errorBody?.let(JsonParser::parseString)
                            ?.takeIf { it.isJsonObject }
                            ?.asJsonObject
                            ?.get("message")
                            ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }
                            ?.asString
                    } catch (_: Exception) {
                        Log.e("TernakKU", "Login gagal: format errorBody tidak valid")
                        null
                    } ?: "Permintaan gagal ($code)"
                }
                Result.Error(message, code)
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: IOException) {
            Log.e("TernakKU", "Login gagal: ${e::class.simpleName} ${e.message}", e)
            Result.Error("Tidak dapat terhubung ke server")
        } catch (e: JsonSyntaxException) {
            Log.e("TernakKU", "Login gagal: ${e::class.simpleName} ${e.message}", e)
            Result.Error("Format balasan server tidak sesuai")
        } catch (e: Exception) {
            Log.e("TernakKU", "Login gagal: ${e::class.simpleName} ${e.message}", e)
            Result.Error("Terjadi kesalahan. Silakan coba lagi.")
        }
    }
}
