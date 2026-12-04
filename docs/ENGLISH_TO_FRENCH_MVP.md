# English → French manga translation

## Product priority
The first supported direction is English to French. Japanese, Korean, and Chinese are later milestones.

The product must focus on written dialogue inside speech balloons. It must not translate artwork, backgrounds, or the page indiscriminately.

## Target behaviour
- User explicitly requests translation for the current page.
- A lightweight page pass locates candidate written-text regions.
- Speech-balloon detection/classification keeps only dialogue regions inside balloons.
- OCR reads the text in those regions; lines in one region are grouped before translation.
- A provider translates the extracted dialogue into French.
- French text is fitted back into the corresponding balloon, replacing the source lettering only in a reversible display layer.
- The original page remains unchanged and can always be restored.
- Work is cancellable when the reader changes page.
- Errors never prevent normal reading.
- Results are cached using page identity, language pair, OCR version, and provider/model version.

## Architecture
1. RegionDetector: page bitmap → candidate speech-balloon regions.
2. TextRecognizer: selected regions → written text and bounds.
3. TextTranslator: grouped dialogue and language pair → translated dialogue.
4. Renderer: original page + translated lettering layer → display.
5. Cache: stable page key → translation result.
6. Reader integration: user action, progress, cancellation, and error state.

## Milestones
- M1: text-only OCR, grouping lines into regions, English → French translation.
- M2: actual speech-balloon detection/classification; exclude narration boxes, sound effects, signs, and decorative text unless explicitly selected.
- M3: fit French text to balloon geometry, reversible source-text masking, and manual correction.
- M4: Japanese, Korean, Chinese source recognition.
- M5: bounded cache, optional next-page prefetch, offline reuse.

## Constraints
- Preserve minSdk 23.
- No OCR or network operation on the main thread.
- Avoid retaining multiple full-resolution page bitmaps; crop and process selected regions where possible.
- Never overwrite the original page.
- Do not commit API keys.
- Keep translation opt-in and cancellable.
- Comply with the upstream GPL-3.0 license when distributing modified builds.

## Implementation status and limitations
- The current OCR implementation uses ML Kit to locate text on the page, then groups lines belonging to each ML Kit text block.
- An experimental, lightweight candidate filter now checks for a bright area around the OCR text and a darker outline before translation. It is a conservative visual heuristic, not a trained or geometrically reliable speech-balloon detector; borderless, dark, colored, irregular, or stylized balloons may be missed, and panel borders may cause false positives.
- This first filter reduces translation of obvious non-balloon text, but M2 is not complete: proper balloon detection/classification and validation against real manga pages are still required.
- The current UI still shows translated text in a dialog. It does not yet replace lettering inside balloons.
- The next major implementation task is to validate and improve balloon detection against real manga pages, then crop selected regions before OCR and translation.
