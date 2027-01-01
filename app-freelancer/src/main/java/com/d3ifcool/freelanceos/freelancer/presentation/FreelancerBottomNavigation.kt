package com.d3ifcool.freelanceos.freelancer.presentation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.d3ifcool.freelanceos.freelancer.presentation.freelancerNavItems

private data class FreelancerNavItem(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private val freelancerNavItems = listOf(
    FreelancerNavItem ("home", "Feed", Icons.Default.Home),
    FreelancerNavItem("my_proposals","My Proposals", Icons.Default.FolderOpen),
    FreelancerNavItem ("profile", "Profile", Icons.Default.Person)
)

@Composable
fun FreelancerBottomNavigation(
   currentRoute: String?,
   onNavigate: (String) -> Unit
) {
    NavigationBar {
        freelancerNavItems.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = {
                    if ( currentRoute != item.route) {
                        onNavigate(item.route)
                    }
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(item.label)
                }
            )
        }
    }
}