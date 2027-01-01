package com.d3ifcool.freelanceos.client.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.d3ifcool.freelanceos.core.designsystem.component.BadgeVariant
import com.d3ifcool.freelanceos.core.designsystem.component.GigSyncTopBar
import com.d3ifcool.freelanceos.core.designsystem.component.PrimaryButton
import com.d3ifcool.freelanceos.core.designsystem.component.StatusBadge
import com.d3ifcool.freelanceos.core.designsystem.theme.GigSyncTheme
import com.d3ifcool.freelanceos.core.model.Proposal
import com.d3ifcool.freelanceos.core.model.ProposalStatus
import com.d3ifcool.freelanceos.core.network.repository.FakeProposalRepository
import com.d3ifcool.freelanceos.core.network.repository.ProposalRepository
import com.d3ifcool.freelanceos.core.network.repository.RepositoryProvider
import com.d3ifcool.freelanceos.client.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.material3.MaterialTheme

@Composable
fun ApplicantListScreen(
    jobId: Long,
    proposalRepository: ProposalRepository = remember {
        RepositoryProvider.getProposalRepository()
    },
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val proposals by proposalRepository
        .getProposalsForJob(jobId)
        .collectAsStateWithLifecycle(initialValue = emptyList())

    Scaffold(
        topBar = {
            GigSyncTopBar(
                title = stringResource(R.string.applicant_list_title),
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        if (proposals.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(
                        R.string.applicant_empty_state
                    )
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    vertical = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = proposals,
                    key = { proposal -> proposal.id }
                ) { proposal ->
                    ApplicantCardItem(
                        proposal = proposal,
                        onAccept = {
                            proposalRepository.updateProposalStatus(
                                proposal.id,
                                ProposalStatus.ACCEPTED
                            )
                        },
                        onReject = {
                            proposalRepository.updateProposalStatus(
                                proposal.id,
                                ProposalStatus.REJECTED
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ApplicantCardItem(
    proposal: Proposal,
    onAccept: suspend () -> Result<Unit>,
    onReject: suspend () -> Result<Unit>,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()

    var isLoading by remember(proposal.id) {
        mutableStateOf(false)
    }

    var actionError by remember(proposal.id) {
        mutableStateOf<String?>(null)
    }

    val genericError = stringResource(
        R.string.applicant_action_error
    )

    val statusLabel = when (proposal.status) {
        ProposalStatus.PENDING ->
            stringResource(R.string.applicant_status_pending)

        ProposalStatus.ACCEPTED ->
            stringResource(R.string.applicant_status_accepted)

        ProposalStatus.REJECTED ->
            stringResource(R.string.applicant_status_rejected)
    }

    val statusVariant = when (proposal.status) {
        ProposalStatus.PENDING -> BadgeVariant.PENDING
        ProposalStatus.ACCEPTED -> BadgeVariant.SUCCESS
        ProposalStatus.REJECTED -> BadgeVariant.ERROR
    }

    val formattedBid = remember(proposal.bidAmount) {
        NumberFormat.getCurrencyInstance(Locale("id", "ID"))
            .apply {
                maximumFractionDigits = 0
                minimumFractionDigits = 0
            }
            .format(proposal.bidAmount)
    }

    fun executeAction(
        action: suspend () -> Result<Unit>
    ) {
        if (isLoading) return

        coroutineScope.launch {
            isLoading = true
            actionError = null

            try {
                action().onFailure { exception ->
                    actionError = exception.message ?: genericError
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                actionError = exception.message ?: genericError
            } finally {
                isLoading = false
            }
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = proposal.freelancerName
                        ?: stringResource(
                            R.string.applicant_freelancer_fallback
                        ),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                StatusBadge(
                    label = statusLabel,
                    variant = statusVariant
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(
                    R.string.applicant_bid_summary,
                    formattedBid,
                    proposal.estimatedDays
                ),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = proposal.coverLetter,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            actionError?.let { message ->
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (proposal.status == ProposalStatus.PENDING) {
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            executeAction(onReject)
                        },
                        enabled = !isLoading,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text(
                            text = stringResource(
                                R.string.applicant_action_reject
                            )
                        )
                    }

                    PrimaryButton(
                        text = stringResource(
                            R.string.applicant_action_accept_hire
                        ),
                        onClick = {
                            executeAction(onAccept)
                        },
                        isLoading = isLoading,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "Applicant List"
)
@Composable
private fun ApplicantListScreenPreview() {
    GigSyncTheme {
        ApplicantListScreen(
            jobId = 1L,
            proposalRepository = FakeProposalRepository(
                simulatedDelayMs = 0
            )
        )
    }
}