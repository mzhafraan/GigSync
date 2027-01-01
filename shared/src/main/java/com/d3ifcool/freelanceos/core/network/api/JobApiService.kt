package com.d3ifcool.freelanceos.core.network.api

import com.d3ifcool.freelanceos.core.model.Job
import com.d3ifcool.freelanceos.core.network.model.ApiResponse
import com.d3ifcool.freelanceos.core.network.model.CreateJobRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface JobApiService {

    @GET("api/v1/jobs")
    suspend fun getJobs(
        @Query("search") query: String? = null,
        @Query("category_id") categoryId: Int? = null
    ): ApiResponse<List<Job>>

    @GET("api/v1/jobs/{id}")
    suspend fun getJobDetail(
        @Path("id") id: Long
    ): ApiResponse<Job>

    @GET("api/v1/client/jobs")
    suspend fun getClientJobs(): ApiResponse<List<Job>>

    @POST("api/v1/jobs")
    suspend fun createJob(
        @Body request: CreateJobRequest
    ): ApiResponse<Job>
}
