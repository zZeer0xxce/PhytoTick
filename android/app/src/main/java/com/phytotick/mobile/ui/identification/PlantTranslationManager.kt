
package com.phytotick.mobile.ui.identification

import android.util.Log
import com.google.android.gms.tasks.Task
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class PlantTranslationManager(
    targetLanguage: String,
) : AutoCloseable {
    private val translator: Translator? =
        if (isRussian(targetLanguage)) {
            Translation.getClient(
                TranslatorOptions
                    .Builder()
                    .setSourceLanguage(TranslateLanguage.ENGLISH)
                    .setTargetLanguage(TranslateLanguage.RUSSIAN)
                    .build(),
            )
        } else {
            null
        }

    private var prepared = false

    init {
        Log.d(TAG, "Selected language: $targetLanguage")
        Log.d(TAG, "Translation enabled: ${translator != null}")
    }

    suspend fun prepare() {
        val client = translator ?: return

        if (prepared) return

        Log.d(TAG, "Starting language model download")

        try {
            val conditions =
                DownloadConditions.Builder().build()

            client.downloadModelIfNeeded(conditions).awaitResult()

            prepared = true

            Log.d(TAG, "Language model is ready")
        } catch (exception: CancellationException) {
            Log.w(TAG, "Model download waiting cancelled", exception)
            throw exception
        } catch (exception: Exception) {
            Log.e(TAG, "Language model download failed", exception)
            throw exception
        }
    }

    suspend fun translate(text: String?): String? {
        if (text.isNullOrBlank()) return text

        val client = translator ?: return text

        return try {
            prepare()

            Log.d(TAG, "Translating: ${text.take(80)}")

            val translatedText =
                client.translate(text).awaitResult()

            Log.d(
                TAG,
                "Translation result: ${translatedText.take(80)}",
            )

            translatedText
        } catch (exception: CancellationException) {
            Log.w(TAG, "Translation cancelled", exception)
            throw exception
        } catch (exception: Exception) {
            Log.e(TAG, "Translation failed", exception)
            text
        }
    }

    override fun close() {
        Log.d(TAG, "Closing translator")
        translator?.close()
    }

    private suspend fun <T> Task<T>.awaitResult(): T =
        suspendCancellableCoroutine { continuation ->
            addOnSuccessListener { result ->
                if (continuation.isActive) {
                    continuation.resume(result)
                }
            }

            addOnFailureListener { exception ->
                Log.e(TAG, "ML Kit task failed", exception)

                if (continuation.isActive) {
                    continuation.resumeWithException(exception)
                }
            }

            addOnCanceledListener {
                Log.w(TAG, "ML Kit task cancelled")
                continuation.cancel()
            }
        }

    companion object {
        private const val TAG = "PhytoTranslation"

        fun isRussian(language: String): Boolean =
            language.trim().lowercase() in
                setOf("русский", "russian", "ru", "ru-ru")
    }
}
