
package com.phytotick.mobile.data.remote.auth

interface FirebaseTokenProvider {
    fun getIdToken(): String?

    fun getCurrentUserId(): String?
}
