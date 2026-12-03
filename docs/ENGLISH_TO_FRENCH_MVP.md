# English → French translation MVP

## Product priority
The first supported direction is English to French. Japanese, Korean, and Chinese are later milestones.

## MVP behaviour
- User explicitly requests translation for the current page.
- OCR extracts English text and bounding boxes.
- A provider translates the extracted text into French.
- French text is displayed in aligned overlays.
- The source page remains unchanged and can always be restored.
- Work is cancellable when the reader changes page.
- Errors never prevent normal reading.
- Results are cached using page identity, language pair, OCR version, and provider/model version.

## Architecture
Keep the feature independent of page loading:
1. TextRecognizer: bitmap → recognized text blocks and bounds.
2. TextTranslator: source strings and language pair → translated strings.
3. Renderer: original image + translated blocks → overlay.
4. Cache: stable page key → translation result.
5. Reader integration: user action, progress, cancellation, and error state.

## Milestones
- M1: English OCR + French translation overlay.
- M2: bubble detection, text fitting, manual correction.
- M3: Japanese, Korean, Chinese source recognition.
- M4: bounded cache, optional next-page prefetch, offline reuse.

## Constraints
- Preserve minSdk 23.
- No OCR or network operation on the main thread.
- Never overwrite the original page.
- Do not commit API keys.
- Keep translation opt-in and cancellable.
- Comply with the upstream GPL-3.0 license when distributing modified builds.

## Current implementation note
This document defines the MVP. OCR engine, translation provider, UI entry point, rendering, and tests still need implementation and validation by an Android build.
