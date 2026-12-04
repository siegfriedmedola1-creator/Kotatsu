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

## Visual validation case: monochrome manga page
A user-provided reader screenshot shows several white oval speech balloons on a black-and-white manga page, plus speed lines and decorative marks. Use the underlying manga page (not the reader chrome) as a validation fixture when an original page image is available.

Expected classification for this case:
- Include dialogue inside the visible oval balloons, including short fragments such as questions and split dialogue across adjacent balloons.
- Exclude speed lines, decorative marks, panel borders, and other non-dialogue artwork.
- Do not treat the reader title, chapter label, status bar, or navigation controls as manga content.
- Preserve the page and all artwork; only translated lettering may be drawn in a separate reversible overlay.

Acceptance checks before claiming M2 complete:
1. All clearly visible dialogue balloons on the fixture are detected.
2. Speed lines, panel borders, and decorative marks are not returned as dialogue regions.
3. Text from adjacent balloons remains assigned to the correct balloon and reading order.
4. A page with no dialogue returns no translation candidates.
5. Borderless, dark, colored, and irregular balloons are evaluated separately; failure cases are recorded rather than silently treated as supported.

The supplied screenshot is a visual reference, not a machine-readable ground-truth dataset. Automated accuracy claims require the original manga page and manually annotated balloon/text regions.

## Visual validation case: colored vertical webtoon with stylized lettering
A second user-provided reader screenshot shows a narrow, vertically scrolling, colored webtoon page. It contains highly stylized large lettering in an irregular, jagged speech area (example dialogue: “YOU... PREACHEROUS BASTARD!!”), alongside separate graphic sound-effect lettering and action marks.

Expected classification for this case:
- Do not assume speech balloons are oval, white, or bounded by a regular dark outline.
- Include the large stylized spoken dialogue even when its balloon/lettering region is irregular and integrated into the artwork.
- Exclude sound-effect lettering, impact marks, speed lines, decorative strokes, and the reader's chapter/page/zoom/status UI.
- Preserve colored artwork and vertical reading order; do not let narrow page width or tall aspect ratio distort region coordinates.
- Treat dialogue classification and OCR readability as separate checks: a dialogue region may be correctly located even when its decorative font is difficult for the OCR engine.

Additional acceptance checks:
1. A jagged/irregular dialogue balloon is not rejected merely because it lacks an oval outline.
2. Sound-effect lettering is not automatically translated as dialogue just because OCR recognizes characters.
3. Region coordinates remain correct on narrow, tall webtoon pages and at different reader zoom levels.
4. Low-confidence stylized lettering is surfaced for correction or left untranslated rather than replaced with guessed text.

This screenshot is a reader capture, not the original page bitmap or annotated training data. It establishes a required visual case but cannot by itself validate detection accuracy.
