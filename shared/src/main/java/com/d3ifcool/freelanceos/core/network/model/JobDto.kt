package com.d3ifcool.freelanceos.core.network.model

import com.d3ifcool.freelanceos.core.model.BudgetType
import kotlinx.serialization.Serializable

@Serializable
data class CreateJobRequest(
    val title: String,
    val description: String,
    val categoryId: Int,
    val budgetType: BudgetType,
    val budgetAmount: Double,
    val deadline: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationName: String? = null,
    val skills: List<String> = emptyList()
)
