package com.d3ifcool.freelanceos.freelancer.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.d3ifcool.freelanceos.core.designsystem.component.GigSyncTopBar
import com.d3ifcool.freelanceos.core.designsystem.theme.GigSyncTheme
import com.d3ifcool.freelanceos.core.model.BudgetType
import com.d3ifcool.freelanceos.core.model.Job
import com.d3ifcool.freelanceos.core.model.JobStatus
import com.d3ifcool.freelanceos.core.network.repository.FakeJobRepository
import com.d3ifcool.freelanceos.core.network.repository.FakeProposalRepository
import com.d3ifcool.freelanceos.core.network.repository.JobRepository
import com.d3ifcool.freelanceos.core.network.repository.ProposalRepository
import com.d3ifcool.freelanceos.core.network.repository.RepositoryProvider
import com.d3ifcool.freelanceos.freelancer.R
import java.text.NumberFormat
import java.util.Locale

@Composable
fun FreelancerJobDetailScreen(
    jobId: Long,
    jobRepository: JobRepository = remember {
        RepositoryProvider.getJobRepository()
    },
    proposalRepository: ProposalRepository = remember {
        RepositoryProvider.getProposalRepository()
    },
    currentFreelancerId: Long = 1L,
    onApplyClick: (Long) -> Unit = {},
    onNavigateBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val jobFlow = remember(jobRepository, jobId) {
        jobRepository.getJobDetail(jobId)
    }

    val job by jobFlow.collectAsStateWithLifecycle(
        initialValue = null
    )

    val proposalsFlow = remember(proposalRepository) {
        proposalRepository.getMyProposals()
    }

    val proposals by proposalsFlow.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    val hasApplied = proposals.any { proposal ->
        proposal.jobId == jobId &&
                proposal.freelancerId == currentFreelancerId
    }

    Scaffold(
        topBar = {
            GigSyncTopBar(
                title = stringResource(
                    R.string.freelancer_job_detail_title
                ),
                canNavigateBack = onNavigateBack != null,
                onNavigateBack = {
                    onNavigateBack?.invoke()
                }
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        val currentJob = job

        if (currentJob == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            JobDetailContent(
                job = currentJob,
                hasApplied = hasApplied,
                onApplyClick = {
                    onApplyClick(currentJob.id)
                },
                contentPadding = innerPadding
            )
        }
    }
}

@Composable
private fun JobDetailContent(
    job: Job,
    onApplyClick: () -> Unit,
    hasApplied: Boolean,
    contentPadding: PaddingValues
) {
    val statusLabel = when (job.status) {
        JobStatus.OPEN ->
            stringResource(R.string.freelancer_job_detail_status_open)

        JobStatus.IN_PROGRESS ->
            stringResource(
                R.string.freelancer_job_detail_status_in_progress
            )

        JobStatus.COMPLETED ->
            stringResource(
                R.string.freelancer_job_detail_status_completed
            )

        JobStatus.CLOSED ->
            stringResource(
                R.string.freelancer_job_detail_status_closed
            )
    }

    val budgetTypeLabel = when (job.budgetType) {
        BudgetType.FIXED ->
            stringResource(
                R.string.freelancer_job_detail_budget_fixed
            )

        BudgetType.HOURLY ->
            stringResource(
                R.string.freelancer_job_detail_budget_hourly
            )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = job.categoryName
                ?: stringResource(
                    R.string.freelancer_job_detail_category_fallback
                ),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = job.title,
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = job.clientName
                ?: stringResource(
                    R.string.freelancer_job_detail_client_fallback
                ),
            style = MaterialTheme.typography.titleMedium
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(
                        R.string.freelancer_job_detail_budget_label
                    ),
                    style = MaterialTheme.typography.labelLarge
                )

                Text(
                    text = stringResource(
                        R.string.freelancer_job_detail_budget_amount,
                        formatBudgetNumber(job.budgetAmount)
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = stringResource(
                        R.string.freelancer_job_detail_budget_type,
                        budgetTypeLabel
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Text(
            text = stringResource(
                R.string.freelancer_job_detail_description_title
            ),
            style = MaterialTheme.typography.labelLarge
        )

        Text(
            text = job.description,
            style = MaterialTheme.typography.bodyLarge
        )

        Text(
            text = stringResource(
                R.string.freelancer_job_detail_skills_title
            ),
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = job.skills
                .takeIf { it.isNotEmpty() }
                ?.joinToString(" • ")
                ?: stringResource(
                    R.string.freelancer_job_detail_skills_empty
                ),
            style = MaterialTheme.typography.bodyMedium
        )

        Text(
            text = stringResource(
                R.string.freelancer_job_detail_information_title
            ),
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = stringResource(
                R.string.freelancer_job_detail_deadline,
                job.deadline
            ),
            style = MaterialTheme.typography.bodyMedium
        )

        Text(
            text = stringResource(
                R.string.freelancer_job_detail_status,
                statusLabel
            ),
            style = MaterialTheme.typography.bodyMedium
        )

        job.locationName?.let { location ->
            Text(
                text = stringResource(
                    R.string.freelancer_job_detail_location,
                    location
                ),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Text(
            text = stringResource(
                R.string.freelancer_job_detail_proposal_count,
                job.proposalsCount
            ),
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        Button(
            onClick = onApplyClick,
            enabled = !hasApplied,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(
                    if (hasApplied) {
                        R.string.freelancer_job_detail_already_applied
                    } else {
                        R.string.freelancer_job_detail_apply
                    }
                )
            )
        }
    }
}

private fun formatBudgetNumber(amount: Double): String {
    return NumberFormat.getNumberInstance(
        Locale.forLanguageTag("id-ID")
    ).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }.format(amount)
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "SCR-08 Job Detail"
)
@Composable
private fun FreelancerJobDetailScreenPreview() {
    GigSyncTheme {
        FreelancerJobDetailScreen(
            jobId = 1L,
            jobRepository = FakeJobRepository(
                simulatedDelayMs = 0
            ),
            proposalRepository = FakeProposalRepository(
                simulatedDelayMs = 0
            ),
            currentFreelancerId = 1L
        )
    }
}