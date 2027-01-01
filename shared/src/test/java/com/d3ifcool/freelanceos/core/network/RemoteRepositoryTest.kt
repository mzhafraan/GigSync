package com.d3ifcool.freelanceos.core.network

import com.d3ifcool.freelanceos.core.model.BudgetType
import com.d3ifcool.freelanceos.core.model.Job
import com.d3ifcool.freelanceos.core.model.JobStatus
import com.d3ifcool.freelanceos.core.model.Proposal
import com.d3ifcool.freelanceos.core.model.ProposalStatus
import com.d3ifcool.freelanceos.core.network.api.JobApiService
import com.d3ifcool.freelanceos.core.network.api.ProposalApiService
import com.d3ifcool.freelanceos.core.network.model.ApiResponse
import com.d3ifcool.freelanceos.core.network.model.CreateJobRequest
import com.d3ifcool.freelanceos.core.network.model.SubmitProposalRequest
import com.d3ifcool.freelanceos.core.network.model.UpdateProposalStatusRequest
import com.d3ifcool.freelanceos.core.network.repository.FakeJobRepository
import com.d3ifcool.freelanceos.core.network.repository.RemoteJobRepository
import com.d3ifcool.freelanceos.core.network.repository.RemoteProposalRepository
import com.d3ifcool.freelanceos.core.network.repository.RepositoryProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonElement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteRepositoryTest {

    private val sampleJob = Job(
        id = 10L,
        clientId = 2L,
        clientName = "PT Inovasi",
        title = "Pekerjaan Remote Compose",
        description = "Membangun modul Compose",
        categoryId = 1,
        budgetType = BudgetType.FIXED,
        budgetAmount = 5000000.0,
        deadline = "2026-12-31",
        status = JobStatus.OPEN
    )

    private val sampleProposal = Proposal(
        id = 100L,
        jobId = 10L,
        freelancerId = 5L,
        bidAmount = 4500000.0,
        estimatedDays = 14,
        coverLetter = "Siap mengerjakan sesuai timeline",
        status = ProposalStatus.PENDING
    )

    private val mockJobApiService = object : JobApiService {
        override suspend fun getJobs(query: String?, categoryId: Int?): ApiResponse<List<Job>> {
            return ApiResponse(success = true, message = "OK", data = listOf(sampleJob))
        }

        override suspend fun getClientJobs(): ApiResponse<List<Job>> {
            return ApiResponse(success = true, message = "OK", data = listOf(sampleJob))
        }

        override suspend fun getJobDetail(id: Long): ApiResponse<Job> {
            return ApiResponse(success = true, message = "OK", data = sampleJob.copy(id = id))
        }

        override suspend fun createJob(request: CreateJobRequest): ApiResponse<Job> {
            return ApiResponse(
                success = true,
                message = "Created",
                data = sampleJob.copy(title = request.title, budgetAmount = request.budgetAmount)
            )
        }
    }

    private val mockProposalApiService = object : ProposalApiService {
        override suspend fun getProposalsForJob(jobId: Long): ApiResponse<List<Proposal>> {
            return ApiResponse(success = true, message = "OK", data = listOf(sampleProposal))
        }

        override suspend fun getMyProposals(): ApiResponse<List<Proposal>> {
            return ApiResponse(success = true, message = "OK", data = listOf(sampleProposal))
        }

        override suspend fun submitProposal(
            jobId: Long,
            request: SubmitProposalRequest
        ): ApiResponse<Proposal> {
            return ApiResponse(
                success = true,
                message = "Submitted",
                data = sampleProposal.copy(jobId = jobId, bidAmount = request.bidAmount)
            )
        }

        override suspend fun updateProposalStatus(
            id: Long,
            request: UpdateProposalStatusRequest
        ): ApiResponse<JsonElement?> {
            return ApiResponse(success = true, message = "Updated", data = null)
        }
    }

    @Test
    fun testRemoteJobRepositoryGetJobsAndDetail() = runTest {
        val repo = RemoteJobRepository(mockJobApiService)

        val jobs = repo.getJobs().first()
        assertEquals(1, jobs.size)
        assertEquals("Pekerjaan Remote Compose", jobs[0].title)

        val detail = repo.getJobDetail(99L).first()
        assertNotNull(detail)
        assertEquals(99L, detail?.id)

        val clientJobs = repo.getClientJobs().first()
        assertEquals(1, clientJobs.size)
        assertEquals("Pekerjaan Remote Compose", clientJobs[0].title)
    }

    @Test
    fun testRemoteJobRepositoryCreateJob() = runTest {
        val repo = RemoteJobRepository(mockJobApiService)

        val result = repo.createJob(
            CreateJobRequest(
                title = "Job Baru",
                description = "Deskripsi",
                categoryId = 1,
                budgetType = BudgetType.FIXED,
                budgetAmount = 2500000.0,
                deadline = "2026-11-20"
            )
        )

        assertTrue(result.isSuccess)
        assertEquals("Job Baru", result.getOrNull()?.title)
    }

    @Test
    fun testRemoteProposalRepositoryAllFlows() = runTest {
        val repo = RemoteProposalRepository(mockProposalApiService)

        val proposals = repo.getProposalsForJob(10L).first()
        assertEquals(1, proposals.size)

        val myProposals = repo.getMyProposals().first()
        assertEquals(1, myProposals.size)

        val submitResult = repo.submitProposal(
            jobId = 10L,
            request = SubmitProposalRequest(
                bidAmount = 3000000.0,
                estimatedDays = 7,
                coverLetter = "Cover letter test"
            )
        )
        assertTrue(submitResult.isSuccess)

        val updateResult = repo.updateProposalStatus(100L, ProposalStatus.ACCEPTED)
        assertTrue(updateResult.isSuccess)
    }

    @Test
    fun testRepositoryProviderDynamicIpAndSwitch() {
        RepositoryProvider.setServerIp("192.168.100.25", port = 8000)
        assertEquals("http://192.168.100.25:8000/", RetrofitClient.defaultBaseUrl)

        RepositoryProvider.useFake = true
        assertTrue(RepositoryProvider.getJobRepository() is FakeJobRepository)

        RepositoryProvider.useFake = false
        assertTrue(RepositoryProvider.getJobRepository() is RemoteJobRepository)
    }
}
