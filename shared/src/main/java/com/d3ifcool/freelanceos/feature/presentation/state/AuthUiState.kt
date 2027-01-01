package com.d3ifcool.freelanceos.feature.auth.presentation.state

import com.d3ifcool.freelanceos.core.model.User

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isAuthenticated: Boolean = false,
    val user: User? = null
)
