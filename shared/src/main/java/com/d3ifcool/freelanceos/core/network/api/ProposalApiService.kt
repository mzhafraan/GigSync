package com.d3ifcool.freelanceos.core.network.api

import com.d3ifcool.freelanceos.core.model.Proposal
import com.d3ifcool.freelanceos.core.network.model.ApiResponse
import com.d3ifcool.freelanceos.core.network.model.SubmitProposalRequest
import com.d3ifcool.freelanceos.core.network.model.UpdateProposalStatusRequest
import kotlinx.serialization.json.JsonElement
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ProposalApiService {

    @GET("api/v1/jobs/{jobId}/proposals")
    suspend fun getProposalsForJob(
        @Path("jobId") jobId: Long
    ): ApiResponse<List<Proposal>>

    @GET("api/v1/my-proposals")
    suspend fun getMyProposals(): ApiResponse<List<Proposal>>

    @POST("api/v1/jobs/{jobId}/proposals")
    suspend fun submitProposal(
        @Path("jobId") jobId: Long,
        @Body request: SubmitProposalRequest
    ): ApiResponse<Proposal>

    @PUT("api/v1/proposals/{id}/status")
    suspend fun updateProposalStatus(
        @Path("id") id: Long,
        @Body request: UpdateProposalStatusRequest
    ): ApiResponse<JsonElement?>
}
