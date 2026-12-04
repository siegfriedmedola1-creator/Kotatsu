package org.koitharu.kotatsu.reader.domain.translation

import android.graphics.Bitmap

/**
 * Coordinates OCR and translation for one decoded page.
 *
 * The caller owns the bitmap and must invoke this from a worker coroutine.
 * Original page pixels are never modified.
 */
class PageTranslationPipeline(
	private val textRecognizer: TextRecognizer,
	private val textTranslator: TextTranslator,
	private val minimumConfidence: Float = 0.25f,
	private val balloonFilter: SpeechBalloonCandidateFilter = SpeechBalloonCandidateFilter(),
) {

	suspend fun translateEnglishPage(bitmap: Bitmap): List<TranslatedText> {
		require(!bitmap.isRecycled) { "Cannot translate a recycled page bitmap" }
		val recognized = textRecognizer.recognize(bitmap)
		val candidates = recognized.filter {
			it.text.isNotBlank() &&
			it.confidence >= minimumConfidence &&
			it.bounds.width() > 0f &&
			it.bounds.height() > 0f &&
				balloonFilter.isLikelySpeechBalloon(bitmap, it.bounds)
		}
		if (candidates.isEmpty()) return emptyList()

		val translated = textTranslator.translate(
			texts = candidates.map(RecognizedText::text),
			sourceLanguage = "en",
			targetLanguage = "fr",
		)
		check(translated.size == candidates.size) {
			"Translator returned a different number of fragments"
		}
		return candidates.zip(translated).map { (source, target) ->
			TranslatedText(
				sourceText = source.text,
				targetText = target,
				bounds = android.graphics.RectF(source.bounds),
				confidence = source.confidence,
			)
		}
	}
}

/** A translated fragment in the original page bitmap coordinate space. */
data class TranslatedText(
	val sourceText: String,
	val targetText: String,
	val bounds: android.graphics.RectF,
	val confidence: Float,
)
