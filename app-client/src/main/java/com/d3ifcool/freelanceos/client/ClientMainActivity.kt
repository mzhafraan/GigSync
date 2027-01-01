package com.d3ifcool.freelanceos.client

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.d3ifcool.freelanceos.core.designsystem.theme.GigSyncTheme
import com.d3ifcool.freelanceos.core.network.repository.RepositoryProvider
import com.d3ifcool.freelanceos.feature.auth.navigation.ROUTE_SPLASH
import com.d3ifcool.freelanceos.feature.auth.navigation.authGraph
import com.d3ifcool.freelanceos.feature.auth.presentation.viewmodel.AuthViewModel
import com.d3ifcool.freelanceos.client.presentation.ClientJobDashboardScreen
import com.d3ifcool.freelanceos.client.presentation.PostJobScreen
import com.d3ifcool.freelanceos.client.presentation.ApplicantListScreen

class ClientMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GigSyncTheme {
                val navController = rememberNavController()
                val authViewModel: AuthViewModel = viewModel()
                val authUiState by authViewModel.uiState.collectAsState()
                val currentClientId = authUiState.user?.id ?: 1L

                val proposalRepository = remember(currentClientId) {
                    RepositoryProvider.getProposalRepository()
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_SPLASH
                ) {
                    authGraph(
                        navController = navController,
                        authViewModel = authViewModel,
                        onAuthSuccess = {
                            navController.navigate("client_dashboard") {
                                popUpTo(ROUTE_SPLASH) { inclusive = true }
                            }
                        }
                    )

                    composable("client_dashboard") {
                        ClientJobDashboardScreen(
                            onPostJobClick = {
                                navController.navigate("post_job")
                            },
                            onJobClick = { jobId ->
                                navController.navigate("job_applicants/$jobId")
                            },
                            onProfileClick = {
                                navController.navigate("profile")
                            },
                            onSwitchToFreelancerClick = null
                        )
                    }

                    composable("post_job") {
                        PostJobScreen(
                            onBackClick = {
                                navController.popBackStack()
                            },
                            onJobCreated = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(
                        route = "job_applicants/{jobId}",
                        arguments = listOf(
                            navArgument("jobId") {
                                type = NavType.LongType
                            }
                        )
                    ) { backStackEntry ->
                        val jobId = backStackEntry.arguments?.getLong("jobId") ?: return@composable

                        ApplicantListScreen(
                            jobId = jobId,
                            proposalRepository = proposalRepository,
                            onNavigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}
