package com.d3ifcool.freelanceos.freelancer.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.d3ifcool.freelanceos.core.network.repository.ProposalRepository
import kotlinx.coroutines.flow.first
import java.text.NumberFormat
import java.util.Locale


@Composable
fun ProposalDetailScreen(
    proposalId: Long,
    proposalRepository: ProposalRepository,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var proposal by remember(proposalId, proposalRepository) {
        mutableStateOf<Proposal?>(null)
    }

    var isLoading by remember(proposalId, proposalRepository) {
        mutableStateOf(true)
    }

    LaunchedEffect(proposalId, proposalRepository) {
        isLoading = true
        proposal = try {
            proposalRepository.getMyProposals()
                .first()
                .firstOrNull { it.id == proposalId }
        } catch (_: Exception) {
            null
        }
        isLoading = false
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            GigSyncTopBar(
                title = "Detail Proposal",
                canNavigateBack = true,
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            proposal == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Proposal tidak ditemukan.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            else -> {
                val selectedProposal = proposal!!

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = selectedProposal.jobTitle
                                        ?: "Lowongan #${selectedProposal.jobId}",
                                    style = MaterialTheme.typography.titleLarge
                                )

                                StatusBadge(
                                    label = statusLabel(selectedProposal.status),
                                    variant = statusVariant(selectedProposal.status)
                                )
                            }
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = "Ringkasan Penawaran",
                                    style = MaterialTheme.typography.titleMedium
                                )

                                DetailRow(
                                    label = "Nilai penawaran",
                                    value = formatProposalAmount(
                                        selectedProposal.bidAmount
                                    )
                                )

                                DetailRow(
                                    label = "Biaya platform (10%)",
                                    value = formatProposalAmount(
                                        selectedProposal.bidAmount * 0.10
                                    )
                                )

                                DetailRow(
                                    label = "Estimasi pendapatan bersih",
                                    value = formatProposalAmount(
                                        selectedProposal.bidAmount * 0.90
                                    )
                                )

                                DetailRow(
                                    label = "Estimasi pengerjaan",
                                    value = "${selectedProposal.estimatedDays} hari"
                                )

                                selectedProposal.createdAt?.let { date ->
                                    DetailRow(
                                        label = "Tanggal pengajuan",
                                        value = date
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Cover Letter",
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    text = selectedProposal.coverLetter,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    selectedProposal.attachmentUrl?.let { attachment ->
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Lampiran Portofolio",
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                    Text(
                                        text = attachment,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = value,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

private fun statusLabel(status: ProposalStatus): String {
    return when (status) {
        ProposalStatus.PENDING -> "Terkirim · Menunggu keputusan"
        ProposalStatus.ACCEPTED -> "Diterima"
        ProposalStatus.REJECTED -> "Ditolak"
    }
}

private fun statusVariant(status: ProposalStatus): BadgeVariant {
    return when (status) {
        ProposalStatus.PENDING -> BadgeVariant.PENDING
        ProposalStatus.ACCEPTED -> BadgeVariant.SUCCESS
        ProposalStatus.REJECTED -> BadgeVariant.ERROR
    }
}

private fun formatProposalAmount(amount: Double): String {
    return NumberFormat.getCurrencyInstance(
        Locale.forLanguageTag("id-ID")
    ).apply {
        maximumFractionDigits = 0
    }.format(amount)
}




