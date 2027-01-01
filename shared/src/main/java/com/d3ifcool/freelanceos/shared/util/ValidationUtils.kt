package com.d3ifcool.freelanceos.shared.util

object ValidationUtils {
    fun isValidEmail(email: String): Boolean {
        if (email.isBlank()) return false
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$".toRegex()
        return emailRegex.matches(email.trim())
    }

    fun isValidPassword(password: String, minLength: Int = 8): Boolean {
        return password.length >= minLength
    }
}
