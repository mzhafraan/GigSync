package com.d3ifcool.freelanceos.shared

object SharedConfig {
    const val PLATFORM_NAME = "GigSync"
    const val PLATFORM_FEE_PERCENTAGE = 0.10 // 10% Platform Escrow Fee
    const val MINIMUM_BID_AMOUNT = 50_000.0

    /**
     * Menghitung nilai bersih yang diterima freelancer setelah potongan biaya platform
     */
    fun calculateNetEarnings(bidAmount: Double): Double {
        return bidAmount * (1.0 - PLATFORM_FEE_PERCENTAGE)
    }

    /**
     * Menghitung nominal fee yang dipotong oleh platform
     */
    fun calculatePlatformFee(bidAmount: Double): Double {
        return bidAmount * PLATFORM_FEE_PERCENTAGE
    }
}
