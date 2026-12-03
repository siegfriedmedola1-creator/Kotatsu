package org.koitharu.kotatsu.reader.domain.translation

import android.graphics.Bitmap
import android.graphics.RectF
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * On-device English/Latin OCR powered by the bundled ML Kit Latin model.
 * Call from a worker coroutine. Bounds use the supplied bitmap coordinate space.
 */
class MlKitLatinTextRecognizer : TextRecognizer, AutoCloseable {

	private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

	override suspend fun recognize(bitmap: Bitmap): List<RecognizedText> {
		val image = InputImage.fromBitmap(bitmap, 0)
		val result = recognizer.process(image).awaitResult()
		return result.textBlocks.flatMap { block ->
			block.lines.mapNotNull { line ->
				val bounds = line.boundingBox ?: return@mapNotNull null
				RecognizedText(
					text = line.text,
					bounds = RectF(bounds),
					confidence = (line.confidence ?: 0.5f).coerceIn(0f, 1f),
				)
			}
		}
	}

	override fun close() {
		recognizer.close()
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
