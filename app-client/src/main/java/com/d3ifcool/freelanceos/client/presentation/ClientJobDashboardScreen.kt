package com.d3ifcool.freelanceos.client.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwitchAccount
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.d3ifcool.freelanceos.core.designsystem.component.BadgeVariant
import com.d3ifcool.freelanceos.core.designsystem.component.GigSyncTopBar
import com.d3ifcool.freelanceos.core.designsystem.component.StatusBadge
import com.d3ifcool.freelanceos.core.designsystem.theme.GigSyncTheme
import com.d3ifcool.freelanceos.core.model.Job
import com.d3ifcool.freelanceos.core.model.JobStatus
import com.d3ifcool.freelanceos.core.network.repository.FakeJobRepository
import com.d3ifcool.freelanceos.core.network.repository.JobRepository
import com.d3ifcool.freelanceos.core.network.repository.RepositoryProvider
import com.d3ifcool.freelanceos.client.R

@Composable
fun ClientJobDashboardScreen(
    jobRepository: JobRepository = remember {
        RepositoryProvider.getJobRepository()
    },
    onPostJobClick: () -> Unit = {},
    onJobClick: (Long) -> Unit = {},
    onProfileClick: () -> Unit = {},
    onSwitchToFreelancerClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var refreshKey by remember { mutableIntStateOf(0) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        refreshKey++
    }

    val jobs by remember(refreshKey) {
        jobRepository.getClientJobs()
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    var selectedTabIndex by remember {
        mutableIntStateOf(0)
    }

    val tabs = listOf(
        stringResource(R.string.client_job_tab_active),
        stringResource(R.string.client_job_tab_draft),
        stringResource(R.string.client_job_tab_completed)
    )

    val filteredJobs = remember(jobs, selectedTabIndex) {
        when (selectedTabIndex) {
            0 -> jobs.filter {
                it.status == JobStatus.OPEN ||
                        it.status == JobStatus.IN_PROGRESS
            }

            1 -> jobs.filter {
                it.status.name.equals("DRAFT", ignoreCase = true)
            }

            2 -> jobs.filter {
                it.status == JobStatus.COMPLETED ||
                        it.status == JobStatus.CLOSED
            }

            else -> jobs
        }
    }

    val emptyMessage = when (selectedTabIndex) {
        0 -> R.string.client_job_empty_active
        1 -> R.string.client_job_empty_draft
        2 -> R.string.client_job_empty_completed
        else -> R.string.client_job_empty_state
    }

    Scaffold(
        topBar = {
            GigSyncTopBar(
                title = stringResource(
                    R.string.client_job_dashboard_title
                ),
                actions = {
                    IconButton(onClick = onProfileClick) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profil & Pengaturan Akun"
                        )
                    }
                    if (onSwitchToFreelancerClick != null) {
                        IconButton(onClick = onSwitchToFreelancerClick) {
                            Icon(
                                imageVector = Icons.Default.SwitchAccount,
                                contentDescription = "Beralih ke Mode Freelancer"
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onPostJobClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(
                        R.string.client_job_posting_content_description
                    )
                )
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(
                selectedTabIndex = selectedTabIndex
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = {
                            selectedTabIndex = index
                        },
                        text = {
                            Text(text = title)
                        }
                    )
                }
            }

            if (filteredJobs.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(emptyMessage),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(
                        vertical = 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = filteredJobs,
                        key = { job -> job.id }
                    ) { job ->
                        ClientJobItemCard(
                            job = job,
                            onClick = {
                                onJobClick(job.id)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ClientJobItemCard(
    job: Job,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusLabel = when (job.status) {
        JobStatus.OPEN ->
            stringResource(R.string.client_job_status_open)

        JobStatus.IN_PROGRESS ->
            stringResource(R.string.client_job_status_in_progress)

        JobStatus.COMPLETED ->
            stringResource(R.string.client_job_status_completed)

        JobStatus.CLOSED ->
            stringResource(R.string.client_job_status_closed)
    }

    val statusVariant = when (job.status) {
        JobStatus.OPEN -> BadgeVariant.SUCCESS
        JobStatus.IN_PROGRESS -> BadgeVariant.PENDING
        JobStatus.COMPLETED -> BadgeVariant.SUCCESS
        JobStatus.CLOSED -> BadgeVariant.ERROR
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = job.title,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                StatusBadge(
                    label = statusLabel,
                    variant = statusVariant
                )
            }

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = stringResource(
                    R.string.client_job_applicant_count,
                    job.proposalsCount
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "Client Job Dashboard"
)
@Composable
private fun ClientJobDashboardScreenPreview() {
    GigSyncTheme {
        ClientJobDashboardScreen(
            jobRepository = FakeJobRepository(
                simulatedDelayMs = 0
            )
        )
    }
}

@Preview(
    showBackground = true,
    name = "Client Job Item Card"
)
@Composable
private fun ClientJobItemCardPreview() {
    GigSyncTheme {
        ClientJobItemCard(
            job = Job(
                id = 1L,
                clientId = 1L,
                clientName = "PT Telkom Digital Solusindo",
                title = "Pengembangan Fitur Peta Android GigSync",
                description = "Integrasi peta pada aplikasi GigSync",
                categoryName = "Mobile Development",
                budgetAmount = 4500000.0,
                deadline = "2026-11-06",
                locationName = "Telkom University",
                skills = listOf(
                    "Android",
                    "Kotlin",
                    "Jetpack Compose"
                ),
                status = JobStatus.OPEN,
                proposalsCount = 3
            ),
            onClick = {}
        )
    }
}