package org.umn.multimedianusantaraclinic.ui.screen

data class HotlineUIState(
    val phoneNumber: String = "112",
    val errorMessage: String? = null,
    val shouldStartBiometricAuth: Boolean = false,
    val shouldLaunchDialer: Boolean = false
)