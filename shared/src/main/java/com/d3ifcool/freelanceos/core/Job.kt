package com.d3ifcool.freelanceos.core.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Serializable
enum class BudgetType {
    FIXED,
    HOURLY
}

@Serializable
enum class JobStatus {
    OPEN,
    IN_PROGRESS,
    COMPLETED,
    CLOSED
}

@Immutable
@Serializable
data class Job(
    val id: Long,
    val clientId: Long,
    val clientName: String? = null,
    val clientAvatarUrl: String? = null,
    val title: String,
    val description: String,
    val categoryId: Int = 1,
    val categoryName: String? = null,
    val budgetType: BudgetType = BudgetType.FIXED,
    val budgetAmount: Double = 0.0,
    val deadline: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationName: String? = null,
    val skills: List<String> = emptyList(),
    val status: JobStatus = JobStatus.OPEN,
    val proposalsCount: Int = 0,
    val createdAt: String? = null
)
