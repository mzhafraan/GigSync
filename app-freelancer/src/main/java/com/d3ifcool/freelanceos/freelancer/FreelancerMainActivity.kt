package com.d3ifcool.freelanceos.freelancer

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.d3ifcool.freelanceos.core.designsystem.theme.GigSyncTheme
import com.d3ifcool.freelanceos.core.network.RetrofitClient
import com.d3ifcool.freelanceos.core.network.repository.RepositoryProvider
import com.d3ifcool.freelanceos.feature.auth.navigation.ROUTE_LOGIN
import com.d3ifcool.freelanceos.feature.auth.navigation.ROUTE_REGISTER
import com.d3ifcool.freelanceos.feature.auth.navigation.ROUTE_SPLASH
import com.d3ifcool.freelanceos.feature.auth.presentation.screen.SplashScreen
import com.d3ifcool.freelanceos.feature.auth.presentation.viewmodel.AuthViewModel
import com.d3ifcool.freelanceos.freelancer.presentation.FreelancerBottomNavigation
import com.d3ifcool.freelanceos.freelancer.presentation.FreelancerJobDetailScreen
import com.d3ifcool.freelanceos.freelancer.presentation.FreelancerJobsAdaptiveScreen
import com.d3ifcool.freelanceos.freelancer.presentation.FreelancerLoginScreen
import com.d3ifcool.freelanceos.freelancer.presentation.FreelancerProfileScreen
import com.d3ifcool.freelanceos.freelancer.presentation.FreelancerRegisterScreen
import com.d3ifcool.freelanceos.freelancer.presentation.MyProposalsScreen
import com.d3ifcool.freelanceos.freelancer.presentation.ProposalDetailScreen
import com.d3ifcool.freelanceos.freelancer.presentation.SubmitProposalScreen

class FreelancerMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GigSyncTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                val bottomNavRoutes = setOf(
                    "home",
                    "my_proposals",
                    "profile"
                )
                val authViewModel: AuthViewModel = viewModel()
                val authUiState by authViewModel.uiState.collectAsState()
                val currentFreelancerId = authUiState.user?.id ?: 1L

                val proposalRepository = remember(currentFreelancerId) {
                    RepositoryProvider.getProposalRepository()
                }

                Scaffold(
                    bottomBar = {
                        if (currentRoute in bottomNavRoutes) {
                            FreelancerBottomNavigation(
                                currentRoute = currentRoute,
                                onNavigate = { route ->
                                    navController.navigate(route) {
                                        popUpTo("home") {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_SPLASH,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("my_proposals") {
                            MyProposalsScreen(
                                proposalRepository = proposalRepository,
                                currentFreelancerId = currentFreelancerId,
                                onProposalClick = { proposalId ->
                                    navController.navigate("proposal_detail/$proposalId")
                                },
                                onNavigateBack = {
                                    navController.navigate("home") {
                                        popUpTo("home") {
                                            inclusive = false
                                        }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        composable(
                            route = "proposal_detail/{proposalId}",
                            arguments = listOf(
                                navArgument("proposalId") {
                                    type = NavType.LongType
                                }
                            )
                        ) { backStackEntry ->
                            val proposalId =
                                backStackEntry.arguments?.getLong("proposalId")
                                    ?: return@composable

                            ProposalDetailScreen(
                                proposalId = proposalId,
                                proposalRepository = proposalRepository,
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("profile") {
                            FreelancerProfileScreen(
                                viewModel = authViewModel,
                                onNavigateBack = {
                                    navController.navigate("home") {
                                        popUpTo("home") {
                                            inclusive = false
                                        }
                                        launchSingleTop = true
                                    }
                                },
                                onLogoutSuccess = {
                                    val intent = Intent(
                                        this@FreelancerMainActivity,
                                        FreelancerMainActivity::class.java
                                    ).apply {
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                                                Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    }

                                    startActivity(intent)
                                    finish()
                                }
                            )
                        }

                    composable(ROUTE_SPLASH) {
                        SplashScreen(
                            onTimeout = {
                                navController.navigate(ROUTE_LOGIN) {
                                    popUpTo(ROUTE_SPLASH) {
                                        inclusive = true
                                    }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(ROUTE_LOGIN) {
                        FreelancerLoginScreen(
                            viewModel = authViewModel,
                            onNavigateToRegister = {
                                navController.navigate(ROUTE_REGISTER)
                            },
                            onLoginSuccess = {
                                navController.navigate("home") {
                                    popUpTo(ROUTE_LOGIN) {
                                        inclusive = true
                                    }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(ROUTE_REGISTER) {
                        FreelancerRegisterScreen(
                            viewModel = authViewModel,
                            onNavigateToLogin = {
                                navController.popBackStack()
                            },
                            onRegisterSuccess = {
                                navController.navigate("home") {
                                    popUpTo(ROUTE_LOGIN) {
                                        inclusive = true
                                    }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable("home") {
                        FreelancerJobsAdaptiveScreen(
                            proposalRepository = proposalRepository,
                            currentFreelancerId = currentFreelancerId,
                            onJobClick = { jobId ->
                                navController.navigate("job_detail/$jobId")
                            },
                            onApplyClick = { jobId ->
                                navController.navigate("submit_proposal/$jobId")
                            },
                            onProfileClick = {
                                navController.navigate("profile")
                            },
                            onSwitchToClientClick = null
                        )
                    }

                    composable(
                        route = "job_detail/{jobId}",
                        arguments = listOf(
                            navArgument("jobId") {
                                type = NavType.LongType
                            }
                        )
                    ) { backStackEntry ->
                        val jobId = backStackEntry.arguments?.getLong("jobId") ?: return@composable

                        FreelancerJobDetailScreen(
                            jobId = jobId,
                            proposalRepository = proposalRepository,
                            currentFreelancerId = currentFreelancerId,
                            onApplyClick = { selectedJobId ->
                                navController.navigate("submit_proposal/$selectedJobId")
                            },
                            onNavigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(
                        route = "submit_proposal/{jobId}",
                        arguments = listOf(
                            navArgument("jobId") {
                                type = NavType.LongType
                            }
                        )
                    ) { backStackEntry ->
                        val jobId = backStackEntry.arguments?.getLong("jobId") ?: return@composable

                        SubmitProposalScreen(
                            jobId = jobId,
                            proposalRepository = proposalRepository,
                            onNavigateBack = {
                                navController.popBackStack()
                            },
                            onSubmitSuccess = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
            }

        }

    }
    private fun logoutLocally() {
        RetrofitClient.authToken = null

        val intent = Intent(
            this,
            FreelancerMainActivity::class.java
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        startActivity(intent)
        finish()
    }
}
