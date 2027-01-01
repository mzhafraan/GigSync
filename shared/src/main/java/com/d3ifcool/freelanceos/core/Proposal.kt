package com.d3ifcool.freelanceos.core.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Serializable
enum class ProposalStatus {
    PENDING,
    ACCEPTED,
    REJECTED
}

@Immutable
@Serializable
data class Proposal(
    val id: Long,
    val jobId: Long,
    val jobTitle: String? = null,
    val freelancerId: Long,
    val freelancerName: String? = null,
    val freelancerAvatarUrl: String? = null,
    val freelancerHeadline: String? = null,
    val bidAmount: Double,
    val estimatedDays: Int,
    val coverLetter: String,
    val attachmentUrl: String? = null,
    val status: ProposalStatus = ProposalStatus.PENDING,
    val createdAt: String? = null
)
