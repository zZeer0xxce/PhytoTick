package com.phytotick.mobile.data.repository

import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.phytotick.mobile.domain.error.DomainError
import com.phytotick.mobile.domain.error.DomainException
import com.phytotick.mobile.domain.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class AuthRepositoryImpl
    @Inject
    constructor(
        private val firebaseAuth: FirebaseAuth,
    ) : AuthRepository {
        override suspend fun signIn(
            email: String,
            password: String,
        ) {
            try {
                withContext(Dispatchers.IO) {
                    Tasks.await(
                        firebaseAuth.signInWithEmailAndPassword(
                            email.trim(),
                            password,
                        ),
                        30,
                        TimeUnit.SECONDS,
                    )
                }

                if (firebaseAuth.currentUser?.email.isNullOrBlank()) {
                    throw DomainException(
                        DomainError.AuthenticationFailed,
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: DomainException) {
                throw exception
            } catch (exception: Exception) {
                throw DomainException(
                    error = DomainError.AuthenticationFailed,
                    cause = exception,
                )
            }
        }

        override suspend fun register(
            name: String,
            email: String,
            password: String,
        ) {
            try {
                withContext(Dispatchers.IO) {
                    val result =
                        Tasks.await(
                            firebaseAuth.createUserWithEmailAndPassword(
                                email.trim(),
                                password,
                            ),
                            30,
                            TimeUnit.SECONDS,
                        )

                    val user =
                        result.user
                            ?: throw DomainException(
                                DomainError.RegistrationFailed,
                            )

                    val profileRequest =
                        UserProfileChangeRequest
                            .Builder()
                            .setDisplayName(name.trim())
                            .build()

                    runCatching {
                        Tasks.await(
                            user.updateProfile(profileRequest),
                            15,
                            TimeUnit.SECONDS,
                        )
                    }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: DomainException) {
                throw exception
            } catch (exception: Exception) {
                throw DomainException(
                    error = DomainError.RegistrationFailed,
                    cause = exception,
                )
            }
        }

        override fun isSignedIn(): Boolean = !firebaseAuth.currentUser?.email.isNullOrBlank()

        override fun signOut() {
            firebaseAuth.signOut()
        }
    }
