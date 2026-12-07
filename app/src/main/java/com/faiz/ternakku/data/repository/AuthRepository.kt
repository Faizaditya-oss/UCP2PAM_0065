package com.faiz.ternakku.data.repository

import com.faiz.ternakku.data.model.LoginRequest
import com.faiz.ternakku.data.model.LoginResponse
import com.faiz.ternakku.data.model.RegisterRequest
import com.faiz.ternakku.data.model.RegisterResponse
import com.faiz.ternakku.data.remote.ApiService

class AuthRepository(
    private val apiService: ApiService
) {
    suspend fun register(request: RegisterRequest): Result<RegisterResponse> =
        executeApiCall { apiService.register(request) }

    suspend fun login(request: LoginRequest): Result<LoginResponse> =
        executeApiCall { apiService.login(request) }
}
