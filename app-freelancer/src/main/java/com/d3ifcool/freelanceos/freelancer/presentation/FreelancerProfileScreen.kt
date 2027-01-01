
package com.d3ifcool.freelanceos.freelancer.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.d3ifcool.freelanceos.feature.auth.presentation.screen.ProfileScreen
import com.d3ifcool.freelanceos.feature.auth.presentation.viewmodel.AuthViewModel

@Composable
fun FreelancerProfileScreen(
    viewModel: AuthViewModel,
    onNavigateBack: () -> Unit = {},
    onLogoutSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    ProfileScreen(
        viewModel = viewModel,
        onNavigateBack = onNavigateBack,
        onLogoutSuccess = onLogoutSuccess,
        modifier = modifier
    )
}
