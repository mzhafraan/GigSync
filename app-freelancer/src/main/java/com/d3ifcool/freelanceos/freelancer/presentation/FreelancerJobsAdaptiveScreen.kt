package com.d3ifcool.freelanceos.freelancer.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.d3ifcool.freelanceos.core.designsystem.component.GigSyncTopBar
import com.d3ifcool.freelanceos.core.designsystem.theme.GigSyncTheme
import com.d3ifcool.freelanceos.core.network.repository.FakeJobRepository
import com.d3ifcool.freelanceos.core.network.repository.FakeProposalRepository
import com.d3ifcool.freelanceos.core.network.repository.JobRepository
import com.d3ifcool.freelanceos.core.network.repository.ProposalRepository
import com.d3ifcool.freelanceos.core.network.repository.RepositoryProvider
import com.d3ifcool.freelanceos.freelancer.R

@Composable
fun FreelancerJobsAdaptiveScreen(
    proposalRepository: ProposalRepository,
    currentFreelancerId: Long,
    onJobClick: (Long) -> Unit,
    onApplyClick: (Long) -> Unit = {},
    onProfileClick: () -> Unit = {},
    onSwitchToClientClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    jobRepository: JobRepository = androidx.compose.runtime.remember {
        RepositoryProvider.getJobRepository()
    }
) {
    var selectedJobId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {
        if (maxWidth >= 840.dp) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                FreelancerJobFeedScreen(
                    jobRepository = jobRepository,
                    onJobClick = { jobId ->
                        selectedJobId = jobId
                    },
                    onProfileClick = onProfileClick,
                    onSwitchToClientClick = onSwitchToClientClick,
                    modifier = Modifier.weight(0.95f)
                )

                val currentJobId = selectedJobId

                if (currentJobId == null) {
                    JobDetailSelectionPlaceholder(
                        modifier = Modifier.weight(1.05f)
                    )
                } else {
                    FreelancerJobDetailScreen(
                        jobRepository = jobRepository,
                        jobId = currentJobId,
                        proposalRepository = proposalRepository,
                        currentFreelancerId = currentFreelancerId,
                        onApplyClick = onApplyClick,
                        modifier = Modifier.weight(1.05f)
                    )
                }
            }
        } else {
            FreelancerJobFeedScreen(
                jobRepository = jobRepository,
                onJobClick = onJobClick,
                onProfileClick = onProfileClick,
                onSwitchToClientClick = onSwitchToClientClick,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun JobDetailSelectionPlaceholder(
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            GigSyncTopBar(
                title = stringResource(
                    R.string.freelancer_jobs_detail_placeholder_title
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(
                            R.string.freelancer_jobs_detail_placeholder_message
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview(
    name = "SCR-08 Adaptive Phone",
    showBackground = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun FreelancerJobsAdaptivePhonePreview() {
    GigSyncTheme {
        FreelancerJobsAdaptiveScreen(
            proposalRepository = FakeProposalRepository(
                simulatedDelayMs = 0
            ),
            currentFreelancerId = 1L,
            onJobClick = {},
            jobRepository = FakeJobRepository(
                simulatedDelayMs = 0
            )
        )
    }
}

@Preview(
    name = "SCR-08 Adaptive Tablet",
    showBackground = true,
    widthDp = 1000,
    heightDp = 850
)
@Composable
private fun FreelancerJobsAdaptiveTabletPreview() {
    GigSyncTheme {
        FreelancerJobsAdaptiveScreen(
            proposalRepository = FakeProposalRepository(
                simulatedDelayMs = 0
            ),
            currentFreelancerId = 1L,
            onJobClick = {},
            jobRepository = FakeJobRepository(
                simulatedDelayMs = 0
            )
        )
    }
}