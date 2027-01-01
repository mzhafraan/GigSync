package com.d3ifcool.freelanceos.shared.util

import java.text.NumberFormat
import java.util.Locale

object CurrencyFormatter {
    private val indonesianLocale = Locale.Builder().setLanguage("id").setRegion("ID").build()

    fun formatRupiah(amount: Double): String {
        val format = NumberFormat.getCurrencyInstance(indonesianLocale).apply {
            maximumFractionDigits = 0
            minimumFractionDigits = 0
        }
        return format.format(amount)
    }

    fun formatRupiah(amount: Long): String {
        return formatRupiah(amount.toDouble())
    }
}
