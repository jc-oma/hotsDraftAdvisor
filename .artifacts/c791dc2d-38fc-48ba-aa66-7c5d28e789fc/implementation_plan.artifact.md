# Automatic Language Detection & DebugOcrOverlay Update

Implement automatic language detection for OCR text recognition in the video stream and display the currently detected language in the `DebugOcrOverlay` composable.

## User Review Required

> [!IMPORTANT]
> Automatic language detection will use a combination of system locale initialization and heuristic text matching against game language options (English, German, French, Italian, Spanish) during OCR processing.

## Proposed Changes

### Video Stream Component

#### [MODIFY] [VideoStreamViewModel.kt](file:///Users/janekczapowski/HotsDraftAdviser/app/src/main/java/com/jcdevelopment/hotsdraftadviser/composables/videostream/VideoStreamViewModel.kt)
- Add `_detectedLanguage` StateFlow (`GameSettingLanguageEnum`).
- Initialize detected language from system locale or saved settings repository.
- Implement heuristic evaluation during `processFrameWithMLKitTextRecognition` or text matching to auto-detect language based on recognized words/UI terms.
- Expose `detectedLanguage: StateFlow<GameSettingLanguageEnum>`.

#### [MODIFY] [VideoStreamComposable.kt](file:///Users/janekczapowski/HotsDraftAdviser/app/src/main/java/com/jcdevelopment/hotsdraftadviser/composables/videostream/VideoStreamComposable.kt)
- Collect `detectedLanguage` state from `VideoStreamViewModel`.
- Pass `detectedLanguage` to `DebugOcrOverlay`.
- Update `DebugOcrOverlay` to display a row/text indicating the currently detected language (e.g., "Detected Lang: Deutsch (de)").

## Verification Plan

### Automated Tests
- Build the project using `gradle_build("app:assembleDebug")` to ensure compilation and no syntax/type errors.

### Manual Verification
- Deploy and verify that `DebugOcrOverlay` shows the detected language in debug builds.
