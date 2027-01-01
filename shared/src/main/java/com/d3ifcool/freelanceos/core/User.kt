package com.d3ifcool.freelanceos.core.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Serializable
enum class UserRole {
    CLIENT,
    FREELANCER
}

@Immutable
@Serializable
data class User(
    val id: Long,
    val googleId: String? = null,
    val name: String,
    val email: String,
    val activeRole: UserRole = UserRole.FREELANCER,
    val headline: String? = null,
    val bio: String? = null,
    val hourlyRate: Double = 0.0,
    val avatarUrl: String? = null,
    val walletBalance: Double = 0.0
)
