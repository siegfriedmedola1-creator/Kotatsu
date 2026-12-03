package org.koitharu.kotatsu.reader.domain.translation

import com.google.android.gms.tasks.Task
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * On-device English-to-French translation.
 *
 * The first translation may download the language model. Subsequent translations can
 * run offline while the downloaded model remains available on the device.
 */
class MlKitEnglishFrenchTranslator : TextTranslator, AutoCloseable {

	private val translator = Translation.getClient(
		TranslatorOptions.Builder()
			.setSourceLanguage(com.google.mlkit.nl.translate.TranslateLanguage.ENGLISH)
			.setTargetLanguage(com.google.mlkit.nl.translate.TranslateLanguage.FRENCH)
			.build(),
	)

	private val downloadConditions = DownloadConditions.Builder().build()

	override suspend fun translate(
		texts: List<String>,
		sourceLanguage: String,
		targetLanguage: String,
	): List<String> {
		require(sourceLanguage == "en" && targetLanguage == "fr") {
			"This translator supports English to French only"
		}
		if (texts.isEmpty()) return emptyList()

		translator.downloadModelIfNeeded(downloadConditions).awaitResult()
		return texts.map { text ->
			if (text.isBlank()) text else translator.translate(text).awaitResult()
		}
	}

	override fun close() {
		translator.close()
	}
}

private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { continuation ->
	addOnSuccessListener { result ->
		if (continuation.isActive) continuation.resume(result)
	}
	addOnFailureListener { error ->
		if (continuation.isActive) continuation.resumeWithException(error)
	}
	addOnCanceledListener {
		continuation.cancel()
	}
}
