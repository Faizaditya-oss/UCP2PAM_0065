package com.faiz.ternakku.data.remote

import com.faiz.ternakku.data.model.HewanListResponse
import com.faiz.ternakku.data.model.HewanRequest
import com.faiz.ternakku.data.model.HewanResponse
import com.faiz.ternakku.data.model.LoginRequest
import com.faiz.ternakku.data.model.LoginResponse
import com.faiz.ternakku.data.model.MessageResponse
import com.faiz.ternakku.data.model.RegisterRequest
import com.faiz.ternakku.data.model.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {
    @POST("api/v1/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<RegisterResponse>

    @POST("api/v1/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @GET("api/v1/hewan")
    suspend fun getHewan(): Response<HewanListResponse>

    @GET("api/v1/hewan/{id}")
    suspend fun getHewanById(
        @Path("id") id: Int
    ): Response<HewanResponse>

    @POST("api/v1/hewan")
    suspend fun createHewan(
        @Body request: HewanRequest
    ): Response<HewanResponse>

    @PUT("api/v1/hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<HewanResponse>

    @DELETE("api/v1/hewan/{id}")
    suspend fun deleteHewan(
        @Path("id") id: Int
    ): Response<MessageResponse>
}
