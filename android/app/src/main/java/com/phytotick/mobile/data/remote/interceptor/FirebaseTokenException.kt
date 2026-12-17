package com.phytotick.mobile.data.remote.interceptor

import java.io.IOException

class FirebaseTokenException(
    cause: Throwable,
) : IOException("Unable to obtain Firebase ID token", cause)
