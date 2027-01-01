package com.d3ifcool.freelanceos.core.network

import com.d3ifcool.freelanceos.core.model.BudgetType
import com.d3ifcool.freelanceos.core.model.ProposalStatus
import com.d3ifcool.freelanceos.core.network.model.CreateJobRequest
import com.d3ifcool.freelanceos.core.network.model.SubmitProposalRequest
import com.d3ifcool.freelanceos.core.network.repository.FakeJobRepository
import com.d3ifcool.freelanceos.core.network.repository.FakeProposalRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeRepositoryTest {

    @Test
    fun testFakeJobRepositoryReturnsJobsAndFilters() = runTest {
        val repository = FakeJobRepository(simulatedDelayMs = 0L)

        val allJobs = repository.getJobs().first()
        assertEquals(3, allJobs.size)

        val filteredJobs = repository.getJobs(query = "GigSync").first()
        assertEquals(1, filteredJobs.size)
        assertEquals("Pengembangan Aplikasi Android GigSync", filteredJobs[0].title)

        val detailJob = repository.getJobDetail(1L).first()
        assertNotNull(detailJob)
        assertEquals(1L, detailJob?.id)

        val clientJobs = repository.getClientJobs().first()
        assertEquals(1, clientJobs.size)
        assertEquals(1L, clientJobs[0].clientId)
        assertEquals("Pengembangan Aplikasi Android GigSync", clientJobs[0].title)
    }

    @Test
    fun testFakeJobRepositoryCreateJob() = runTest {
        val repository = FakeJobRepository(simulatedDelayMs = 0L)

        val request = CreateJobRequest(
            title = "Aplikasi Flutter ke Jetpack Compose Migrasi",
            description = "Migrasi penuh aplikasi dari Flutter ke Jetpack Compose natif.",
            categoryId = 1,
            budgetType = BudgetType.FIXED,
            budgetAmount = 7000000.0,
            deadline = "2026-12-01",
            skills = listOf("Kotlin", "Compose")
        )

        val result = repository.createJob(request)
        assertTrue(result.isSuccess)

        val createdJob = result.getOrNull()
        assertNotNull(createdJob)
        assertEquals("Aplikasi Flutter ke Jetpack Compose Migrasi", createdJob?.title)

        val allJobs = repository.getJobs().first()
        assertEquals(4, allJobs.size)
        assertEquals(createdJob?.id, allJobs[0].id)
    }

    @Test
    fun testFakeProposalRepositorySubmitAndStatusUpdate() = runTest {
        val repository = FakeProposalRepository(simulatedDelayMs = 0L)

        val proposals = repository.getProposalsForJob(1L).first()
        assertEquals(2, proposals.size)

        val submitRequest = SubmitProposalRequest(
            bidAmount = 4000000.0,
            estimatedDays = 18,
            coverLetter = "Saya tertarik mengerjakan proyek ini dengan standar clean architecture."
        )

        val submitResult = repository.submitProposal(1L, submitRequest)
        assertTrue(submitResult.isSuccess)

        val updatedProposals = repository.getProposalsForJob(1L).first()
        assertEquals(3, updatedProposals.size)

        val updateStatusResult = repository.updateProposalStatus(1L, ProposalStatus.ACCEPTED)
        assertTrue(updateStatusResult.isSuccess)

        val finalProposals = repository.getProposalsForJob(1L).first()
        val acceptedProposal = finalProposals.find { it.id == 1L }
        assertEquals(ProposalStatus.ACCEPTED, acceptedProposal?.status)
    }
}
