package com.d3ifcool.freelanceos.core.network.repository

import com.d3ifcool.freelanceos.core.model.Proposal
import com.d3ifcool.freelanceos.core.model.ProposalStatus
import com.d3ifcool.freelanceos.core.network.model.SubmitProposalRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeProposalRepository(
    private val simulatedDelayMs: Long = 300L,
    private val currentFreelancerId: Long = 1L
) : ProposalRepository {

    private val proposalsState = MutableStateFlow<List<Proposal>>(createInitialProposals())

    override fun getProposalsForJob(jobId: Long): Flow<List<Proposal>> {
        return proposalsState.map { currentList ->
            if (simulatedDelayMs > 0) delay(simulatedDelayMs)
            currentList.filter { it.jobId == jobId }
        }
    }

    override fun getMyProposals(): Flow<List<Proposal>> {
        return proposalsState.map { currentList ->
            if (simulatedDelayMs > 0) delay(simulatedDelayMs)
            currentList
        }
    }

    override suspend fun submitProposal(jobId: Long, request: SubmitProposalRequest): Result<Proposal> {
        if (simulatedDelayMs > 0) delay(simulatedDelayMs)
        val newId = (proposalsState.value.maxOfOrNull { it.id } ?: 0L) + 1L
        val newProposal = Proposal(
            id = newId,
            jobId = jobId,
            jobTitle = "Lowongan Pekerjaan #$jobId",
            freelancerId = currentFreelancerId,
            freelancerName = "Riza Fahmi",
            freelancerAvatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e",
            freelancerHeadline = "Mobile Specialist",
            bidAmount = request.bidAmount,
            estimatedDays = request.estimatedDays,
            coverLetter = request.coverLetter,
            attachmentUrl = request.attachmentUrl,
            status = ProposalStatus.PENDING,
            createdAt = "2026-10-07"
        )

        proposalsState.value = listOf(newProposal) + proposalsState.value
        return Result.success(newProposal)
    }

    override suspend fun updateProposalStatus(proposalId: Long, status: ProposalStatus): Result<Unit> {
        if (simulatedDelayMs > 0) delay(simulatedDelayMs)
        val currentList = proposalsState.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == proposalId }
        if (index != -1) {
            val updated = currentList[index].copy(status = status)
            currentList[index] = updated
            proposalsState.value = currentList
            return Result.success(Unit)
        }
        return Result.failure(IllegalArgumentException("Proposal with id $proposalId not found"))
    }

    private fun createInitialProposals(): List<Proposal> {
        return listOf(
            Proposal(
                id = 1L,
                jobId = 1L,
                jobTitle = "Pengembangan Aplikasi Android GigSync",
                freelancerId = 10L,
                freelancerName = "Riza Fahmi",
                freelancerAvatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e",
                freelancerHeadline = "Senior Android Compose Engineer",
                bidAmount = 4500000.0,
                estimatedDays = 21,
                coverLetter = "Saya telah membangun aplikasi Android berbasis Jetpack Compose dan arsitektur Multi-Module. Siap mengintegrasikan Room database dan Retrofit.",
                status = ProposalStatus.PENDING,
                createdAt = "2026-10-02"
            ),
            Proposal(
                id = 2L,
                jobId = 1L,
                jobTitle = "Pengembangan Aplikasi Android GigSync",
                freelancerId = 11L,
                freelancerName = "Budi Pratama",
                freelancerAvatarUrl = "https://images.unsplash.com/photo-1472099645785-5658abf4ff4e",
                freelancerHeadline = "Kotlin Mobile Developer",
                bidAmount = 4800000.0,
                estimatedDays = 25,
                coverLetter = "Siap membantu proyek ini sesuai timeline dan best practices.",
                status = ProposalStatus.PENDING,
                createdAt = "2026-10-03"
            )
        )
    }
}
