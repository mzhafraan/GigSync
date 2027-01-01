package com.d3ifcool.freelanceos.core.network.model

import com.d3ifcool.freelanceos.core.model.ProposalStatus
import kotlinx.serialization.Serializable

@Serializable
data class SubmitProposalRequest(
    val bidAmount: Double,
    val estimatedDays: Int,
    val coverLetter: String,
    val attachmentUrl: String? = null
)

@Serializable
data class UpdateProposalStatusRequest(
    val status: ProposalStatus
)
