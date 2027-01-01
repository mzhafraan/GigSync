package com.d3ifcool.freelanceos.core.network.repository

import com.d3ifcool.freelanceos.core.model.Proposal
import com.d3ifcool.freelanceos.core.model.ProposalStatus
import com.d3ifcool.freelanceos.core.network.RetrofitClient
import com.d3ifcool.freelanceos.core.network.api.ProposalApiService
import com.d3ifcool.freelanceos.core.network.model.SubmitProposalRequest
import com.d3ifcool.freelanceos.core.network.model.UpdateProposalStatusRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class RemoteProposalRepository(
    private val apiService: ProposalApiService = RetrofitClient.proposalApiService
) : ProposalRepository {

    override fun getProposalsForJob(jobId: Long): Flow<List<Proposal>> = flow {
        val proposals = try {
            val response = apiService.getProposalsForJob(jobId)
            if (response.success && response.data != null) response.data else emptyList()
        } catch (e: Exception) {
            emptyList()
        }
        emit(proposals)
    }

    override fun getMyProposals(): Flow<List<Proposal>> = flow {
        val proposals = try {
            val response = apiService.getMyProposals()
            if (response.success && response.data != null) response.data else emptyList()
        } catch (e: Exception) {
            emptyList()
        }
        emit(proposals)
    }

    override suspend fun submitProposal(
        jobId: Long,
        request: SubmitProposalRequest
    ): Result<Proposal> {
        return try {
            val response = apiService.submitProposal(jobId, request)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message.ifBlank { "Gagal mengajukan proposal" }))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateProposalStatus(
        proposalId: Long,
        status: ProposalStatus
    ): Result<Unit> {
        return try {
            val response = apiService.updateProposalStatus(
                id = proposalId,
                request = UpdateProposalStatusRequest(status = status)
            )
            if (response.success) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message.ifBlank { "Gagal memperbarui status proposal" }))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
