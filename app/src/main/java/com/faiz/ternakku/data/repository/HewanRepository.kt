package com.faiz.ternakku.data.repository

import com.faiz.ternakku.data.model.Hewan
import com.faiz.ternakku.data.model.HewanRequest
import com.faiz.ternakku.data.remote.ApiService

class HewanRepository(
    private val apiService: ApiService
) {
    suspend fun getHewan(): Result<List<Hewan>> =
        executeApiCall(unauthorizedOnAuthError = true) { apiService.getHewan() }
            .mapSuccess { it.data }

    suspend fun getHewanById(id: Int): Result<Hewan> =
        executeApiCall(unauthorizedOnAuthError = true) { apiService.getHewanById(id) }
            .mapSuccess { it.data }

    suspend fun createHewan(request: HewanRequest): Result<Hewan> =
        executeApiCall(unauthorizedOnAuthError = true) { apiService.createHewan(request) }
            .mapSuccess { it.data }

    suspend fun updateHewan(id: Int, request: HewanRequest): Result<Hewan> =
        executeApiCall(unauthorizedOnAuthError = true) { apiService.updateHewan(id, request) }
            .mapSuccess { it.data }

    suspend fun deleteHewan(id: Int): Result<String> =
        executeApiCall(unauthorizedOnAuthError = true) { apiService.deleteHewan(id) }
            .mapSuccess { it.message }
}
