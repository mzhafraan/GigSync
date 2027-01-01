package com.d3ifcool.freelanceos.core.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class Review(
    val id: Long,
    val contractId: Long,
    val reviewerId: Long,
    val reviewerName: String? = null,
    val revieweeId: Long,
    val rating: Int,
    val comment: String? = null,
    val createdAt: String? = null
)
