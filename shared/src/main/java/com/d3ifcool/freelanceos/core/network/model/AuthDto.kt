package com.d3ifcool.freelanceos.core.network.model

import com.d3ifcool.freelanceos.core.model.User
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val passwordConfirmation: String
)

@Serializable
data class GoogleAuthRequest(
    val idToken: String
)

@Serializable
data class AuthResponse(
    val token: String,
    val user: User
)

@Serializable
data class UpdateProfileRequest(
    val name: String? = null,
    val headline: String? = null,
    val bio: String? = null,
    val hourlyRate: Double? = null
)
