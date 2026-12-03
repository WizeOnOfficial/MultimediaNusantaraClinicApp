package org.umn.multimedianusantaraclinic.data.repository

interface AuthRepository {
    suspend fun signUp(email: String, password: String): Boolean

    suspend fun signIn(email: String, password: String)

    suspend fun signOut()

    fun currentUserEmail(): String?
}