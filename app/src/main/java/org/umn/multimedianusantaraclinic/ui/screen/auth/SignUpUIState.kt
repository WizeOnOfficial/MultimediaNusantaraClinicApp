package org.umn.multimedianusantaraclinic.ui.screen.auth

data class SignUpUIState(
    val loading: Boolean = false,
    val registeredEmail: String = "",
    val isSignUpComplete: Boolean = false,
    val error: String? = null,
    val info: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null
)