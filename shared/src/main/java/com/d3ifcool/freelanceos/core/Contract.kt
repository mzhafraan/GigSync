package com.d3ifcool.freelanceos.core.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Serializable
enum class EscrowStatus {
    HELD,
    RELEASED,
    REFUNDED
}

@Serializable
enum class ContractStatus {
    ACTIVE,
    UNDER_REVIEW,
    REVISION,
    COMPLETED,
    CANCELLED
}

@Immutable
@Serializable
data class Contract(
    val id: Long,
    val jobId: Long,
    val jobTitle: String? = null,
    val clientId: Long,
    val clientName: String? = null,
    val freelancerId: Long,
    val freelancerName: String? = null,
    val agreedAmount: Double,
    val escrowStatus: EscrowStatus = EscrowStatus.HELD,
    val contractStatus: ContractStatus = ContractStatus.ACTIVE,
    val submissionNotes: String? = null,
    val submissionUrl: String? = null,
    val createdAt: String? = null
)
