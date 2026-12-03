package org.koitharu.kotatsu.reader.domain.translation

import android.graphics.Bitmap
import android.graphics.RectF

/**
 * A text fragment recognized on a manga page.
 *
 * Bounds are expressed in the coordinate space of the bitmap passed to the recognizer.
 * Confidence is expected to be in the inclusive range 0..1.
 */
data class RecognizedText(
	val text: String,
	val bounds: RectF,
	val confidence: Float,
)

/**
 * Extracts text and its position from a decoded page image.
 * Implementations must process images off the main thread and cooperate with cancellation.
 */
interface TextRecognizer {
	suspend fun recognize(bitmap: Bitmap): List<RecognizedText>
}

/**
 * Translates text fragments while preserving their order.
 * The first product milestone uses English (en) as source and French (fr) as target.
 * Implementations must not store credentials in source code or in the repository.
 */
interface TextTranslator {
	suspend fun translate(
		texts: List<String>,
		sourceLanguage: String = "en",
		targetLanguage: String = "fr",
	): List<String>
}
