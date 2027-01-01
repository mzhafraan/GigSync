package com.d3ifcool.freelanceos.core.network.repository

import com.d3ifcool.freelanceos.core.model.Proposal
import com.d3ifcool.freelanceos.core.model.ProposalStatus
import com.d3ifcool.freelanceos.core.network.model.SubmitProposalRequest
import kotlinx.coroutines.flow.Flow

interface ProposalRepository {
    fun getProposalsForJob(jobId: Long): Flow<List<Proposal>>
    fun getMyProposals(): Flow<List<Proposal>>
    suspend fun submitProposal(jobId: Long, request: SubmitProposalRequest): Result<Proposal>
    suspend fun updateProposalStatus(proposalId: Long, status: ProposalStatus): Result<Unit>
}
