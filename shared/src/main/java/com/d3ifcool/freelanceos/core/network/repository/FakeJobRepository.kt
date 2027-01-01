package com.d3ifcool.freelanceos.core.network.repository

import com.d3ifcool.freelanceos.core.model.BudgetType
import com.d3ifcool.freelanceos.core.model.Job
import com.d3ifcool.freelanceos.core.model.JobStatus
import com.d3ifcool.freelanceos.core.network.model.CreateJobRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeJobRepository(
    private val simulatedDelayMs: Long = 300L,
) : JobRepository {

    private val jobsState = MutableStateFlow<List<Job>>(createInitialJobs())

    override fun getJobs(query: String?, categoryId: Int?): Flow<List<Job>> {
        return jobsState.map { currentList ->
            if (simulatedDelayMs > 0) delay(simulatedDelayMs)
            currentList.filter { job ->
                val matchesQuery = query.isNullOrBlank() ||
                        job.title.contains(query, ignoreCase = true) ||
                        job.description.contains(query, ignoreCase = true) ||
                        job.skills.any { it.contains(query, ignoreCase = true) }

                val matchesCategory = categoryId == null || job.categoryId == categoryId

                matchesQuery && matchesCategory
            }
        }
    }

    override fun getClientJobs(): Flow<List<Job>> {
        return jobsState.map { currentList ->
            if (simulatedDelayMs > 0) delay(simulatedDelayMs)
            currentList.filter { it.clientId == 1L }
        }
    }

    override fun getJobDetail(id: Long): Flow<Job?> {
        return jobsState.map { currentList ->
            if (simulatedDelayMs > 0) delay(simulatedDelayMs)
            currentList.find { it.id == id }
        }
    }

    override suspend fun createJob(request: CreateJobRequest): Result<Job> {
        if (simulatedDelayMs > 0) delay(simulatedDelayMs)
        val newId = (jobsState.value.maxOfOrNull { it.id } ?: 0L) + 1L
        val newJob = Job(
            id = newId,
            clientId = 1L,
            clientName = "Maikel Buala",
            clientAvatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb",
            title = request.title,
            description = request.description,
            categoryId = request.categoryId,
            categoryName = "Mobile Development",
            budgetType = request.budgetType,
            budgetAmount = request.budgetAmount,
            deadline = request.deadline,
            latitude = request.latitude,
            longitude = request.longitude,
            locationName = request.locationName,
            skills = request.skills,
            status = JobStatus.OPEN,
            proposalsCount = 0,
            createdAt = "2026-10-07"
        )

        jobsState.value = listOf(newJob) + jobsState.value
        return Result.success(newJob)
    }

    private fun createInitialJobs(): List<Job> {
        return listOf(
            Job(
                id = 1L,
                clientId = 1L,
                clientName = "PT Inovasi Digital",
                clientAvatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb",
                title = "Pengembangan Aplikasi Android GigSync",
                description = "Membangun antarmuka deklaratif menggunakan Jetpack Compose dengan Clean Architecture dan Room offline caching.",
                categoryId = 1,
                categoryName = "Mobile Development",
                budgetType = BudgetType.FIXED,
                budgetAmount = 5000000.0,
                deadline = "2026-11-30",
                latitude = -6.973007,
                longitude = 107.630346,
                locationName = "Telkom University, Bandung",
                skills = listOf("Kotlin", "Jetpack Compose", "Clean Architecture", "Room"),
                status = JobStatus.OPEN,
                proposalsCount = 4,
                createdAt = "2026-10-01"
            ),
            Job(
                id = 2L,
                clientId = 102L,
                clientName = "Studio Desain Kreatif",
                clientAvatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d",
                title = "UI/UX Redesign untuk Dashboard Klien",
                description = "Mendesain ulang antarmuka dashboard manajemen proyek dengan pedoman Material Design 3.",
                categoryId = 2,
                categoryName = "UI/UX Design",
                budgetType = BudgetType.HOURLY,
                budgetAmount = 150000.0,
                deadline = "2026-12-15",
                latitude = -6.917464,
                longitude = 107.619123,
                locationName = "Bandung Creative Hub",
                skills = listOf("Figma", "Design System", "Material 3"),
                status = JobStatus.OPEN,
                proposalsCount = 2,
                createdAt = "2026-10-03"
            ),
            Job(
                id = 3L,
                clientId = 103L,
                clientName = "Techno Solusindo",
                clientAvatarUrl = "https://images.unsplash.com/photo-1492562080023-ab3db95bfbce",
                title = "Integrasi REST API Laravel & WebSockets",
                description = "Menghubungkan aplikasi mobile dengan server mandiri Laravel 11 dan fitur chat instan WebSocket.",
                categoryId = 3,
                categoryName = "Backend & API",
                budgetType = BudgetType.FIXED,
                budgetAmount = 3500000.0,
                deadline = "2026-11-20",
                latitude = -6.2088,
                longitude = 106.8456,
                locationName = "Jakarta Selatan",
                skills = listOf("Laravel", "MySQL", "WebSocket", "REST API"),
                status = JobStatus.OPEN,
                proposalsCount = 6,
                createdAt = "2026-10-05"
            )
        )
    }
}
