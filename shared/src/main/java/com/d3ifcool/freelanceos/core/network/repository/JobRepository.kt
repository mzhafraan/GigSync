package com.d3ifcool.freelanceos.core.network.repository

import com.d3ifcool.freelanceos.core.model.Job
import com.d3ifcool.freelanceos.core.network.model.CreateJobRequest
import kotlinx.coroutines.flow.Flow

interface JobRepository {
    fun getJobs(query: String? = null, categoryId: Int? = null): Flow<List<Job>>
    fun getClientJobs(): Flow<List<Job>>
    fun getJobDetail(id: Long): Flow<Job?>
    suspend fun createJob(request: CreateJobRequest): Result<Job>
}
