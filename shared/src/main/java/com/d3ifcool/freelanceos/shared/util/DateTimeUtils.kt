package com.d3ifcool.freelanceos.shared.util

object DateTimeUtils {
    fun formatEstimatedDays(days: Int): String {
        return when {
            days <= 0 -> "Langsung Selesai"
            days == 1 -> "1 Hari"
            days < 7 -> "$days Hari"
            days == 7 -> "1 Minggu"
            days < 30 -> "${days / 7} Minggu (${days % 7} Hari)"
            days == 30 -> "1 Bulan"
            else -> "${days / 30} Bulan"
        }
    }
}
