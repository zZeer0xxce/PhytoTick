package com.phytotick.mobile.domain.repository

interface AuthRepository {
    suspend fun signIn(
        email: String,
        password: String,
    )

    fun isSignedIn(): Boolean

    fun signOut()
}
