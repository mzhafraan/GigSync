package com.d3ifcool.freelanceos.core.model

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelSerializationTest {

    private val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
        prettyPrint = false
    }

    @Test
    fun testUserSerializationAndDeserialization() {
        val user = User(
            id = 1L,
            googleId = "google_12345",
            name = "Muhammad Zhafran",
            email = "zhafran@example.com",
            activeRole = UserRole.FREELANCER,
            headline = "Android Developer",
            bio = "Mahasiswa D3 RPLA Telkom University",
            hourlyRate = 50.0,
            avatarUrl = "https://example.com/avatar.jpg",
            walletBalance = 1500000.0
        )

        val jsonString = json.encodeToString(user)
        assertTrue(jsonString.contains("Muhammad Zhafran"))
        assertTrue(jsonString.contains("FREELANCER"))

        val deserializedUser = json.decodeFromString<User>(jsonString)
        assertEquals(user.id, deserializedUser.id)
        assertEquals(user.name, deserializedUser.name)
        assertEquals(user.email, deserializedUser.email)
        assertEquals(user.activeRole, deserializedUser.activeRole)
        assertEquals(user.walletBalance, deserializedUser.walletBalance, 0.001)
    }

    @Test
    fun testJobSerializationAndDeserialization() {
        val job = Job(
            id = 101L,
            clientId = 2L,
            clientName = "Maikel",
            title = "Aplikasi Android Freelance Marketplace",
            description = "Membuat aplikasi native Android dengan Jetpack Compose",
            categoryId = 1,
            categoryName = "Mobile Development",
            budgetType = BudgetType.FIXED,
            budgetAmount = 2500000.0,
            deadline = "2026-12-31",
            latitude = -6.973,
            longitude = 107.630,
            locationName = "Telkom University",
            skills = listOf("Kotlin", "Jetpack Compose", "Retrofit"),
            status = JobStatus.OPEN,
            proposalsCount = 3
        )

        val jsonString = json.encodeToString(job)
        assertTrue(jsonString.contains("Jetpack Compose"))
        assertTrue(jsonString.contains("FIXED"))
        assertTrue(jsonString.contains("OPEN"))

        val deserializedJob = json.decodeFromString<Job>(jsonString)
        assertEquals(job.id, deserializedJob.id)
        assertEquals(job.title, deserializedJob.title)
        assertEquals(job.budgetAmount, deserializedJob.budgetAmount, 0.001)
        assertEquals(job.skills.size, deserializedJob.skills.size)
        assertEquals("Kotlin", deserializedJob.skills[0])
        assertEquals(JobStatus.OPEN, deserializedJob.status)
    }

    @Test
    fun testProposalSerializationAndDeserialization() {
        val proposal = Proposal(
            id = 201L,
            jobId = 101L,
            jobTitle = "Aplikasi Android",
            freelancerId = 1L,
            freelancerName = "Riza",
            bidAmount = 2300000.0,
            estimatedDays = 14,
            coverLetter = "Saya berpengalaman dengan Jetpack Compose dan arsitektur Multi-Module.",
            status = ProposalStatus.PENDING
        )

        val jsonString = json.encodeToString(proposal)
        assertTrue(jsonString.contains("Riza"))
        assertTrue(jsonString.contains("PENDING"))

        val deserializedProposal = json.decodeFromString<Proposal>(jsonString)
        assertEquals(proposal.id, deserializedProposal.id)
        assertEquals(proposal.bidAmount, deserializedProposal.bidAmount, 0.001)
        assertEquals(proposal.estimatedDays, deserializedProposal.estimatedDays)
        assertEquals(ProposalStatus.PENDING, deserializedProposal.status)
    }

    @Test
    fun testContractSerializationAndDeserialization() {
        val contract = Contract(
            id = 301L,
            jobId = 101L,
            clientId = 2L,
            freelancerId = 1L,
            agreedAmount = 2300000.0,
            escrowStatus = EscrowStatus.HELD,
            contractStatus = ContractStatus.ACTIVE
        )

        val jsonString = json.encodeToString(contract)
        assertTrue(jsonString.contains("HELD"))
        assertTrue(jsonString.contains("ACTIVE"))

        val deserializedContract = json.decodeFromString<Contract>(jsonString)
        assertEquals(contract.id, deserializedContract.id)
        assertEquals(EscrowStatus.HELD, deserializedContract.escrowStatus)
        assertEquals(ContractStatus.ACTIVE, deserializedContract.contractStatus)
    }
}
