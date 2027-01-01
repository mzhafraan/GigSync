package com.d3ifcool.freelanceos.core.network.repository

import com.d3ifcool.freelanceos.core.network.RetrofitClient

/**
 * Penyedia repository terpusat untuk aplikasi GigSync (FreelanceOS).
 *
 * Mengizinkan switching otomatis antara Live Backend Laravel (Remote)
 * dan Mock In-Memory (Fake) untuk keperluan testing atau demo offline.
 */
object RepositoryProvider {

    /**
     * Mode penentu sumber data:
     * - false: Menggunakan RemoteJobRepository & RemoteProposalRepository (Terhubung ke Laravel Server).
     * - true: Menggunakan FakeJobRepository & FakeProposalRepository (In-Memory Mock).
     */
    var useFake: Boolean = false

    private val fakeJobRepository by lazy { FakeJobRepository(simulatedDelayMs = 250L) }
    private val remoteJobRepository by lazy { RemoteJobRepository() }

    private val fakeProposalRepository by lazy { FakeProposalRepository(simulatedDelayMs = 250L) }
    private val remoteProposalRepository by lazy { RemoteProposalRepository() }

    fun getJobRepository(): JobRepository {
        return if (useFake) fakeJobRepository else remoteJobRepository
    }

    fun getProposalRepository(): ProposalRepository {
        return if (useFake) fakeProposalRepository else remoteProposalRepository
    }

    /**
     * Mengatur IP laptop / server lokal dengan port default 8000.
     * Contoh: RepositoryProvider.setServerIp("192.168.18.102")
     */
    fun setServerIp(ip: String, port: Int = 8000) {
        RetrofitClient.setServerIp(ip, port)
    }

    /**
     * Mengatur URL lengkap (misal: "https://api.gigsync.my.id/")
     */
    fun setCustomBaseUrl(url: String) {
        RetrofitClient.customBaseUrl = url
    }
}
