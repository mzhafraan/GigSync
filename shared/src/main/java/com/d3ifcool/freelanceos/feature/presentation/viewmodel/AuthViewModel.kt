package com.d3ifcool.freelanceos.feature.auth.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.d3ifcool.freelanceos.core.network.RetrofitClient
import com.d3ifcool.freelanceos.core.network.api.AuthApiService
import com.d3ifcool.freelanceos.core.network.model.GoogleAuthRequest
import com.d3ifcool.freelanceos.core.network.model.LoginRequest
import com.d3ifcool.freelanceos.core.network.model.RegisterRequest
import com.d3ifcool.freelanceos.core.network.model.UpdateProfileRequest
import com.d3ifcool.freelanceos.feature.auth.presentation.state.AuthUiState
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import retrofit2.HttpException

class AuthViewModel(
    private val apiService: AuthApiService = RetrofitClient.authApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(error = "Email dan password wajib diisi") }
            return
        }

        if (!email.contains("@") || !email.contains(".")) {
            _uiState.update { it.copy(error = "Format email tidak valid") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val response = apiService.login(LoginRequest(email = email.trim(), password = password))
                val authData = response.data
                if (response.success && authData != null) {
                    RetrofitClient.authToken = authData.token
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAuthenticated = true,
                            user = authData.user,
                            error = null
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = response.message
                        )
                    }
                }
            } catch (e: Exception) {
                val errorMsg = extractErrorMessage(e, "Gagal terhubung ke server. Pastikan backend aktif.")
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = errorMsg
                    )
                }
            }
        }
    }

    fun register(name: String, email: String, password: String, confirmPassword: String) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(error = "Seluruh kolom formulir wajib diisi") }
            return
        }

        if (password != confirmPassword) {
            _uiState.update { it.copy(error = "Konfirmasi password tidak cocok") }
            return
        }

        if (password.length < 8) {
            _uiState.update { it.copy(error = "Password minimal terdiri dari 8 karakter") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val response = apiService.register(
                    RegisterRequest(
                        name = name.trim(),
                        email = email.trim(),
                        password = password,
                        passwordConfirmation = confirmPassword
                    )
                )
                val authData = response.data
                if (response.success && authData != null) {
                    RetrofitClient.authToken = authData.token
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAuthenticated = true,
                            user = authData.user,
                            error = null
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = response.message
                        )
                    }
                }
            } catch (e: Exception) {
                val errorMsg = extractErrorMessage(e, "Gagal mendaftarkan akun. Silakan coba lagi.")
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = errorMsg
                    )
                }
            }
        }
    }

    fun loginWithGoogle(idToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val response = apiService.googleLogin(GoogleAuthRequest(idToken = idToken))
                val authData = response.data
                if (response.success && authData != null) {
                    RetrofitClient.authToken = authData.token
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAuthenticated = true,
                            user = authData.user,
                            error = null
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = response.message
                        )
                    }
                }
            } catch (e: Exception) {
                val errorMsg = extractErrorMessage(e, "Gagal masuk dengan Google. Pastikan server aktif.")
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = errorMsg
                    )
                }
            }
        }
    }

    private fun extractErrorMessage(e: Throwable, fallback: String): String {
        Log.e("AuthViewModel", "Auth API error", e)
        if (e is HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            if (!errorBody.isNullOrBlank()) {
                try {
                    val jsonObj = Json.parseToJsonElement(errorBody).jsonObject
                    val message = jsonObj["message"]?.jsonPrimitive?.content
                    if (!message.isNullOrBlank()) {
                        return message
                    }
                } catch (_: Exception) {
                    return errorBody
                }
            }
        }
        return e.localizedMessage ?: fallback
    }

    fun fetchProfile() {
        viewModelScope.launch {
            try {
                val response = apiService.getProfile()
                if (response.success && response.data != null) {
                    _uiState.update { it.copy(user = response.data) }
                }
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Failed to fetch profile", e)
            }
        }
    }

    fun updateProfile(
        name: String,
        headline: String? = null,
        bio: String? = null,
        hourlyRate: Double? = null,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val request = UpdateProfileRequest(
                    name = name.trim().ifBlank { null },
                    headline = headline?.trim()?.ifBlank { null },
                    bio = bio?.trim()?.ifBlank { null },
                    hourlyRate = hourlyRate
                )
                val response = apiService.updateProfile(request)
                if (response.success && response.data != null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            user = response.data,
                            error = null
                        )
                    }
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = response.message
                        )
                    }
                }
            } catch (e: Exception) {
                val errorMsg = extractErrorMessage(e, "Gagal memperbarui profil")
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = errorMsg
                    )
                }
            }
        }
    }

    fun logout(onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                apiService.logout()
            } catch (e: Exception) {
                Log.e("AuthViewModel", "Logout API failed (proceeding locally)", e)
            } finally {
                RetrofitClient.authToken = null
                _uiState.update {
                    AuthUiState(
                        isLoading = false,
                        isAuthenticated = false,
                        user = null,
                        error = null
                    )
                }
                onSuccess()
            }
        }
    }

    fun setError(message: String) {
        _uiState.update { it.copy(error = message, isLoading = false) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
