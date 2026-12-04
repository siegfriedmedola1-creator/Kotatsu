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
 * On-device Latin OCR.
 *
 * ML Kit examines the page to locate text, but this recognizer returns only detected
 * written-text regions. Lines belonging to the same ML Kit text block are combined,
 * so the translation stage works on text groups instead of translating every line
 * independently. This is a text-focused first step; it does not yet prove that a
 * region is geometrically enclosed by a speech balloon.
 */
class MlKitLatinTextRecognizer : TextRecognizer, AutoCloseable {

	private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

	override suspend fun recognize(bitmap: Bitmap): List<RecognizedText> {
		val image = InputImage.fromBitmap(bitmap, 0)
		val result = recognizer.process(image).awaitResult()
		return result.textBlocks.mapNotNull { block ->
			val lines = block.lines
			if (lines.isEmpty()) return@mapNotNull null

			val bounds = RectF()
			var hasBounds = false
			lines.forEach { line ->
				val lineBounds = line.boundingBox ?: return@forEach
				if (!hasBounds) {
					bounds.set(
						lineBounds.left.toFloat(),
						lineBounds.top.toFloat(),
						lineBounds.right.toFloat(),
						lineBounds.bottom.toFloat(),
					)
					hasBounds = true
				} else {
					bounds.union(
						lineBounds.left.toFloat(),
						lineBounds.top.toFloat(),
						lineBounds.right.toFloat(),
						lineBounds.bottom.toFloat(),
					)
				}
			}
			if (!hasBounds) return@mapNotNull null

			val text = lines.joinToString(separator = "\n") { it.text.trim() }
			if (text.isBlank()) return@mapNotNull null

			val confidences = lines.mapNotNull { it.confidence }
			RecognizedText(
				text = text,
				bounds = bounds,
				confidence = if (confidences.isEmpty()) 0.5f
				else confidences.average().toFloat().coerceIn(0f, 1f),
			)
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
