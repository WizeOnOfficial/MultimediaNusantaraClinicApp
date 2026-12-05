package org.umn.multimedianusantaraclinic.ui.screen.auth

object SignInValidator {
    const val MIN_PASSWORD_LENGTH = 8

    private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@(?:student\\.)?umn\\.ac\\.id\$")

    fun email(email: String): String? = when {
        email.isBlank() -> "Email is required"
        !emailRegex.matches(email.trim()) -> "Enter a valid email address"
        else -> null
    }

    fun password(password: String): String? = when {
        password.isEmpty() -> "Password is required"
        password.length < MIN_PASSWORD_LENGTH ->
            "Password must be at least $MIN_PASSWORD_LENGTH characters"
        else -> null
    }

    fun confirm(password: String, confirm: String): String? =
        if (password != confirm) "Passwords do not match" else null
}