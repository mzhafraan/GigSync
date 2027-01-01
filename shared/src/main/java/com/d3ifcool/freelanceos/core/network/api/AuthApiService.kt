package com.d3ifcool.freelanceos.core.network.api

import com.d3ifcool.freelanceos.core.model.User
import com.d3ifcool.freelanceos.core.network.model.ApiResponse
import com.d3ifcool.freelanceos.core.network.model.AuthResponse
import com.d3ifcool.freelanceos.core.network.model.GoogleAuthRequest
import com.d3ifcool.freelanceos.core.network.model.LoginRequest
import com.d3ifcool.freelanceos.core.network.model.RegisterRequest
import com.d3ifcool.freelanceos.core.network.model.UpdateProfileRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

interface AuthApiService {

    @POST("api/v1/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): ApiResponse<AuthResponse>

    @POST("api/v1/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): ApiResponse<AuthResponse>

    @POST("api/v1/auth/google")
    suspend fun googleLogin(
        @Body request: GoogleAuthRequest
    ): ApiResponse<AuthResponse>

    @POST("api/v1/auth/logout")
    suspend fun logout(): ApiResponse<Unit?>

    @GET("api/v1/auth/me")
    suspend fun getProfile(): ApiResponse<User>

    @PUT("api/v1/users/profile")
    suspend fun updateProfile(
        @Body request: UpdateProfileRequest
    ): ApiResponse<User>
}
