package org.umn.multimedianusantaraclinic.ui.screen.auth

data class SignInUIState(
    val loading: Boolean = false,
    val error: String? = null,
    val info: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmError: String? = null
)