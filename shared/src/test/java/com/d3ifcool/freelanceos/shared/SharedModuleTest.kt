package com.d3ifcool.freelanceos.shared

import com.d3ifcool.freelanceos.shared.util.CurrencyFormatter
import com.d3ifcool.freelanceos.shared.util.DateTimeUtils
import com.d3ifcool.freelanceos.shared.util.ValidationUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SharedModuleTest {

    @Test
    fun testCurrencyFormatter() {
        val formatted = CurrencyFormatter.formatRupiah(1_500_000.0)
        assertTrue("Formatted currency should contain digits", formatted.contains("1.500.000") || formatted.contains("1,500,000"))
    }

    @Test
    fun testValidationUtils() {
        assertTrue(ValidationUtils.isValidEmail("user@example.com"))
        assertFalse(ValidationUtils.isValidEmail("invalid-email"))
        assertFalse(ValidationUtils.isValidEmail(""))

        assertTrue(ValidationUtils.isValidPassword("password123"))
        assertFalse(ValidationUtils.isValidPassword("short"))
    }

    @Test
    fun testDateTimeUtils() {
        assertEquals("Langsung Selesai", DateTimeUtils.formatEstimatedDays(0))
        assertEquals("1 Hari", DateTimeUtils.formatEstimatedDays(1))
        assertEquals("5 Hari", DateTimeUtils.formatEstimatedDays(5))
        assertEquals("1 Minggu", DateTimeUtils.formatEstimatedDays(7))
    }

    @Test
    fun testSharedConfigCalculations() {
        val bidAmount = 1_000_000.0
        val fee = SharedConfig.calculatePlatformFee(bidAmount)
        val net = SharedConfig.calculateNetEarnings(bidAmount)

        assertEquals(100_000.0, fee, 0.001)
        assertEquals(900_000.0, net, 0.001)
    }
}
