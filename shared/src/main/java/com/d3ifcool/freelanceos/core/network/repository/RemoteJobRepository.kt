package com.d3ifcool.freelanceos.core.network.repository

import com.d3ifcool.freelanceos.core.model.Job
import com.d3ifcool.freelanceos.core.network.RetrofitClient
import com.d3ifcool.freelanceos.core.network.api.JobApiService
import com.d3ifcool.freelanceos.core.network.model.CreateJobRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class RemoteJobRepository(
    private val apiService: JobApiService = RetrofitClient.jobApiService
) : JobRepository {

    override fun getJobs(query: String?, categoryId: Int?): Flow<List<Job>> = flow {
        val jobs = try {
            val response = apiService.getJobs(
                query = if (query.isNullOrBlank()) null else query.trim(),
                categoryId = categoryId
            )
            if (response.success && response.data != null) response.data else emptyList()
        } catch (e: Exception) {
            emptyList()
        }
        emit(jobs)
    }

    override fun getClientJobs(): Flow<List<Job>> = flow {
        val jobs = try {
            val response = apiService.getClientJobs()
            if (response.success && response.data != null) response.data else emptyList()
        } catch (e: Exception) {
            emptyList()
        }
        emit(jobs)
    }

    override fun getJobDetail(id: Long): Flow<Job?> = flow {
        val job = try {
            val response = apiService.getJobDetail(id)
            if (response.success) response.data else null
        } catch (e: Exception) {
            null
        }
        emit(job)
    }

    override suspend fun createJob(request: CreateJobRequest): Result<Job> {
        return try {
            val response = apiService.createJob(request)
            if (response.success && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(Exception(response.message.ifBlank { "Gagal membuat lowongan baru" }))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
