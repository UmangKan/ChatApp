package com.example.frontend.network

import com.example.frontend.model.AuthResponse
import com.example.frontend.model.LoginRequest
import com.example.frontend.model.MessageResponse
import com.example.frontend.model.RegisterRequest
import com.example.frontend.model.UserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("auth/logout")
    suspend fun logout(): Response<Map<String, Any>>

    @GET("chat/conversations/{otherUserId}")
    suspend fun getConversation(
        @Path("otherUserId") otherUserId: String,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20,
        @Header("Authorization") token: String
    ): Response<List<MessageResponse>>

    @GET("users")
    suspend fun getUsers(
        @Header("Authorization") token: String
    ) : Response<List<UserDto>>

}