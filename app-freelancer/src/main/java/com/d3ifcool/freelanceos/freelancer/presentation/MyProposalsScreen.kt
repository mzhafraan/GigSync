package com.d3ifcool.freelanceos.freelancer.presentation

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.d3ifcool.freelanceos.core.designsystem.component.BadgeVariant
import com.d3ifcool.freelanceos.core.designsystem.component.GigSyncTopBar
import com.d3ifcool.freelanceos.core.designsystem.component.StatusBadge
import com.d3ifcool.freelanceos.core.model.Proposal
import com.d3ifcool.freelanceos.core.model.ProposalStatus
import com.d3ifcool.freelanceos.core.network.repository.FakeProposalRepository
import com.d3ifcool.freelanceos.core.network.repository.ProposalRepository
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.d3ifcool.freelanceos.freelancer.R
import com.d3ifcool.freelanceos.core.designsystem.theme.GigSyncTheme

@Composable
fun MyProposalsScreen(
    proposalRepository: ProposalRepository = remember {
        FakeProposalRepository()
    },
    currentFreelancerId: Long = 1L,
    onProposalClick: (Long) -> Unit = {},
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedTabIndex by rememberSaveable {
        mutableIntStateOf(0)
    }

    val proposalsFlow = remember(proposalRepository) {
        proposalRepository.getMyProposals()
    }

    val proposals by proposalsFlow.collectAsStateWithLifecycle(
        initialValue = emptyList()
    )

    val myProposals = proposals.filter {
        it.freelancerId == currentFreelancerId
    }

    val tabs = listOf(
        stringResource(R.string.my_proposals_tab_submitted),
        stringResource(R.string.my_proposals_tab_accepted),
        stringResource(R.string.my_proposals_tab_rejected)
    )

    val selectedStatus = when (selectedTabIndex) {
        1 -> ProposalStatus.ACCEPTED
        2 -> ProposalStatus.REJECTED
        else -> ProposalStatus.PENDING
    }

    val visibleProposals = myProposals.filter {
        it.status == selectedStatus
    }

    Scaffold(
        topBar = {
            GigSyncTopBar(
                title = stringResource(R.string.my_proposals_title),
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PrimaryTabRow(
                selectedTabIndex = selectedTabIndex
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = {
                            selectedTabIndex = index
                        },
                        text = {
                            Text(title)
                        }
                    )
                }
            }

            if (visibleProposals.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = when (selectedStatus) {
                            ProposalStatus.PENDING ->
                                stringResource(R.string.my_proposals_empty_submitted)

                            ProposalStatus.ACCEPTED ->
                                stringResource(R.string.my_proposals_empty_accepted)

                            ProposalStatus.REJECTED ->
                                stringResource(R.string.my_proposals_empty_rejected)
                        },
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = visibleProposals,
                        key = { it.id }
                    ) { proposal ->
                        ProposalCard(
                            proposal = proposal,
                            onClick = {
                                onProposalClick(proposal.id)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProposalCard(
    proposal: Proposal,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = proposal.jobTitle
                        ?: stringResource(
                            R.string.my_proposals_job_fallback,
                            proposal.jobId
                        ),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium
                )

                StatusBadge(
                    label = when (proposal.status) {
                        ProposalStatus.PENDING ->
                            stringResource(R.string.my_proposals_status_pending)

                        ProposalStatus.ACCEPTED ->
                            stringResource(R.string.my_proposals_status_accepted)

                        ProposalStatus.REJECTED ->
                            stringResource(R.string.my_proposals_status_rejected)
                    },
                    variant = when (proposal.status) {
                        ProposalStatus.PENDING ->
                            BadgeVariant.PENDING

                        ProposalStatus.ACCEPTED ->
                            BadgeVariant.SUCCESS

                        ProposalStatus.REJECTED ->
                            BadgeVariant.ERROR
                    }
                )
            }

            Text(
                text = stringResource(
                    R.string.my_proposals_bid_amount,
                    formatProposalAmount(proposal.bidAmount)
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = stringResource(
                    R.string.my_proposals_estimated_duration,
                    proposal.estimatedDays
                ),
                style = MaterialTheme.typography.bodyMedium
            )

            proposal.createdAt?.let { date ->
                Text(
                    text = stringResource(
                        R.string.my_proposals_submitted_date,
                        date
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(
                modifier = Modifier.height(2.dp)
            )

            Text(
                text = stringResource(R.string.my_proposals_view_detail),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

private fun formatProposalAmount(amount: Double): String {
    val formatter = NumberFormat.getNumberInstance(
        Locale.forLanguageTag("id-ID")
    )
    formatter.maximumFractionDigits = 0

    return formatter.format(amount)
}
@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "My Proposals Screen"
)
@Composable
private fun MyProposalsScreenPreview() {
    GigSyncTheme {
        MyProposalsScreen(
            proposalRepository = FakeProposalRepository(
                simulatedDelayMs = 0
            ),
            currentFreelancerId = 1L
        )
    }
}
