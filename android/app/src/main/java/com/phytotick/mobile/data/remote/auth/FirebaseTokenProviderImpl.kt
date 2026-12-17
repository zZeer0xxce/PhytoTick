
package com.phytotick.mobile.data.remote.auth

import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class FirebaseTokenProviderImpl
    @Inject
    constructor(
        private val firebaseAuth: FirebaseAuth,
    ) : FirebaseTokenProvider {
        override fun getIdToken(): String? {
            val user = firebaseAuth.currentUser ?: return null

            return Tasks
                .await(
                    user.getIdToken(false),
                    15,
                    TimeUnit.SECONDS,
                ).token
        }

        override fun getCurrentUserId(): String? = firebaseAuth.currentUser?.uid
    }
