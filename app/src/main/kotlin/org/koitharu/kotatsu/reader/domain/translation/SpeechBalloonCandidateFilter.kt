package org.koitharu.kotatsu.reader.domain.translation

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.RectF
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Conservative, lightweight speech-balloon candidate filter.
 *
 * It looks for a light area around OCR text and a darker enclosing outline.
 * This is deliberately a heuristic, not a trained balloon detector: unusual,
 * borderless, dark, or highly stylized balloons may be rejected.
 */
class SpeechBalloonCandidateFilter(
	private val minimumBrightSamples: Int = 5,
	private val minimumDarkOutlineSamples: Int = 3,
) {

	fun isLikelySpeechBalloon(bitmap: Bitmap, textBounds: RectF): Boolean {
		if (bitmap.isRecycled || textBounds.isEmpty) return false
		if (textBounds.width() < 8f || textBounds.height() < 6f) return false

		val paddingX = max(12f, textBounds.width() * 0.55f)
		val paddingY = max(10f, textBounds.height() * 0.75f)
		val left = (textBounds.left - paddingX).coerceAtLeast(0f)
		val top = (textBounds.top - paddingY).coerceAtLeast(0f)
		val right = (textBounds.right + paddingX).coerceAtMost(bitmap.width - 1f)
		val bottom = (textBounds.bottom + paddingY).coerceAtMost(bitmap.height - 1f)
		if (right <= left || bottom <= top) return false

		val inner = RectF(
			(textBounds.left - paddingX * 0.45f).coerceAtLeast(0f),
			(textBounds.top - paddingY * 0.45f).coerceAtLeast(0f),
			(textBounds.right + paddingX * 0.45f).coerceAtMost(bitmap.width - 1f),
			(textBounds.bottom + paddingY * 0.45f).coerceAtMost(bitmap.height - 1f),
		)

		val edgePoints = listOf(
			left + (right - left) * 0.25f to top,
			left + (right - left) * 0.50f to top,
			left + (right - left) * 0.75f to top,
			left + (right - left) * 0.25f to bottom,
			left + (right - left) * 0.50f to bottom,
			left + (right - left) * 0.75f to bottom,
			left to top + (bottom - top) * 0.50f,
			right to top + (bottom - top) * 0.50f,
		)
		val darkOutlineSamples = edgePoints.count { (x, y) ->
			luminance(bitmap.getPixel(x.roundToInt(), y.roundToInt())) < 145
		}

		val innerPoints = listOf(
			inner.left + inner.width() * 0.25f to inner.top,
			inner.left + inner.width() * 0.50f to inner.top,
			inner.left + inner.width() * 0.75f to inner.top,
			inner.left + inner.width() * 0.25f to inner.bottom,
			inner.left + inner.width() * 0.50f to inner.bottom,
			inner.left + inner.width() * 0.75f to inner.bottom,
			inner.left to inner.top + inner.height() * 0.50f,
			inner.right to inner.top + inner.height() * 0.50f,
		)
		val brightInteriorSamples = innerPoints.count { (x, y) ->
			luminance(bitmap.getPixel(x.roundToInt(), y.roundToInt())) > 175
		}

		return darkOutlineSamples >= minimumDarkOutlineSamples &&
			brightInteriorSamples >= minimumBrightSamples
	}

	private fun luminance(color: Int): Int =
		(0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)).toInt()
}
