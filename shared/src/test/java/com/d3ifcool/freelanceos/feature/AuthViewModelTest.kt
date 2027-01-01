package com.d3ifcool.freelanceos.feature.auth

import com.d3ifcool.freelanceos.core.model.User
import com.d3ifcool.freelanceos.core.model.UserRole
import com.d3ifcool.freelanceos.core.network.RetrofitClient
import com.d3ifcool.freelanceos.core.network.api.AuthApiService
import com.d3ifcool.freelanceos.core.network.model.ApiResponse
import com.d3ifcool.freelanceos.core.network.model.AuthResponse
import com.d3ifcool.freelanceos.core.network.model.GoogleAuthRequest
import com.d3ifcool.freelanceos.core.network.model.LoginRequest
import com.d3ifcool.freelanceos.core.network.model.RegisterRequest
import com.d3ifcool.freelanceos.feature.auth.presentation.viewmodel.AuthViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: AuthViewModel

    private val fakeApiService = object : AuthApiService {
        override suspend fun login(request: LoginRequest): ApiResponse<AuthResponse> {
            return ApiResponse(
                success = true,
                message = "Login berhasil",
                data = AuthResponse(
                    token = "fake-token",
                    user = User(
                        id = 1L,
                        name = "Muhammad Zhafran",
                        email = request.email,
                        activeRole = UserRole.FREELANCER,
                        walletBalance = 1500000.0
                    )
                )
            )
        }

        override suspend fun register(request: RegisterRequest): ApiResponse<AuthResponse> {
            return ApiResponse(
                success = true,
                message = "Registrasi berhasil",
                data = AuthResponse(
                    token = "fake-token",
                    user = User(
                        id = 2L,
                        name = request.name,
                        email = request.email,
                        activeRole = UserRole.FREELANCER
                    )
                )
            )
        }

        override suspend fun googleLogin(request: GoogleAuthRequest): ApiResponse<AuthResponse> {
            return ApiResponse(success = true, message = "OK", data = null)
        }

        override suspend fun logout(): ApiResponse<Unit?> {
            return ApiResponse(success = true, message = "Berhasil logout", data = null)
        }

        override suspend fun getProfile(): ApiResponse<User> {
            return ApiResponse(
                success = true,
                message = "Profil didapatkan",
                data = User(
                    id = 1L,
                    name = "Muhammad Zhafran",
                    email = "zhafran@example.com",
                    activeRole = UserRole.FREELANCER,
                    headline = "Senior Android Engineer",
                    bio = "Building Kotlin Compose & Laravel multiplatform apps",
                    hourlyRate = 150000.0,
                    walletBalance = 2500000.0
                )
            )
        }

        override suspend fun updateProfile(request: com.d3ifcool.freelanceos.core.network.model.UpdateProfileRequest): ApiResponse<User> {
            return ApiResponse(
                success = true,
                message = "Profil diperbarui",
                data = User(
                    id = 1L,
                    name = request.name ?: "Updated Name",
                    email = "zhafran@example.com",
                    activeRole = UserRole.FREELANCER,
                    headline = request.headline,
                    bio = request.bio,
                    hourlyRate = request.hourlyRate ?: 0.0,
                    walletBalance = 2500000.0
                )
            )
        }
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = AuthViewModel(fakeApiService)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testEmptyEmailLoginShowsError() {
        viewModel.login(email = "", password = "password123")

        val state = viewModel.uiState.value
        assertFalse(state.isAuthenticated)
        assertEquals("Email dan password wajib diisi", state.error)
    }

    @Test
    fun testInvalidEmailFormatShowsError() {
        viewModel.login(email = "zhafranexamplecom", password = "password123")

        val state = viewModel.uiState.value
        assertFalse(state.isAuthenticated)
        assertEquals("Format email tidak valid", state.error)
    }

    @Test
    fun testValidLoginSetsAuthenticatedState() = runTest {
        viewModel.login(email = "zhafran@example.com", password = "password123")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.isAuthenticated)
        assertFalse(state.isLoading)
        assertNull(state.error)
        assertNotNull(state.user)
        assertEquals("Muhammad Zhafran", state.user?.name)
    }

    @Test
    fun testRegisterPasswordMismatchShowsError() {
        viewModel.register(
            name = "Zhafran",
            email = "zhafran@example.com",
            password = "password123",
            confirmPassword = "password321"
        )

        val state = viewModel.uiState.value
        assertFalse(state.isAuthenticated)
        assertEquals("Konfirmasi password tidak cocok", state.error)
    }

    @Test
    fun testValidRegisterSetsAuthenticatedState() = runTest {
        viewModel.register(
            name = "Riza Fahmi",
            email = "riza@example.com",
            password = "password123",
            confirmPassword = "password123"
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.isAuthenticated)
        assertNull(state.error)
        assertNotNull(state.user)
        assertEquals("Riza Fahmi", state.user?.name)
    }

    @Test
    fun testFetchProfileUpdatesUser() = runTest {
        viewModel.fetchProfile()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.user)
        assertEquals("Muhammad Zhafran", state.user?.name)
        assertEquals("Senior Android Engineer", state.user?.headline)
        assertEquals(2500000.0, state.user?.walletBalance ?: 0.0, 0.01)
    }

    @Test
    fun testLogoutClearsSessionAndState() = runTest {
        // Log in first
        viewModel.login("zhafran@example.com", "password123")
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.isAuthenticated)

        // Then logout
        var logoutCallbackCalled = false
        viewModel.logout {
            logoutCallbackCalled = true
        }
        advanceUntilIdle()

        assertTrue(logoutCallbackCalled)
        val state = viewModel.uiState.value
        assertFalse(state.isAuthenticated)
        assertNull(state.user)
        assertNull(RetrofitClient.authToken)
    }
}
