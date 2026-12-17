package com.phytotick.mobile.domain.usecase.camera

import com.phytotick.mobile.domain.fake.FakeCameraGateway
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class CapturePhotoUseCaseTest {
    @Test
    fun capturePhotoReturnsPath() =
        runBlocking {
            val gateway =
                FakeCameraGateway(
                    photoPath = "/fake/monstera.jpg",
                )

            val useCase = CapturePhotoUseCase(gateway)

            val result = useCase()

            assertTrue(result.isSuccess)
            assertEquals(
                "/fake/monstera.jpg",
                result.getOrNull(),
            )
            assertEquals(1, gateway.captureCalls)
        }

    @Test
    fun capturePhotoRejectsBlankPath() =
        runBlocking {
            val gateway =
                FakeCameraGateway(
                    photoPath = "   ",
                )

            val useCase = CapturePhotoUseCase(gateway)

            val result = useCase()

            assertTrue(result.isFailure)

            assertTrue(
                result.exceptionOrNull() is IllegalArgumentException,
            )
        }

    @Test
    fun capturePhotoHandlesCameraError() =
        runBlocking {
            val error =
                IOException("Camera unavailable")

            val gateway =
                FakeCameraGateway(
                    error = error,
                )

            val useCase = CapturePhotoUseCase(gateway)

            val result = useCase()

            assertTrue(result.isFailure)

            assertSame(
                error,
                result.exceptionOrNull(),
            )
        }

    @Test
    fun capturePhotoDoesNotSwallowCancellation() =
        runBlocking {
            val gateway =
                FakeCameraGateway(
                    error = CancellationException("Cancelled"),
                )

            val useCase = CapturePhotoUseCase(gateway)

            val result =
                runCatching {
                    useCase()
                }

            assertTrue(
                result.exceptionOrNull() is CancellationException,
            )
        }
}
