package org.umn.multimedianusantaraclinic

import org.umn.multimedianusantaraclinic.data.local.auth.Auth

sealed interface AuthSessionState {
    data object Initializing : AuthSessionState
    data object Unauthenticated : AuthSessionState
    data class NeedsAccountSetup(val email: String) : AuthSessionState
    data class Authenticated(val auth: Auth) : AuthSessionState
}