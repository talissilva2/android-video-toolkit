# Test plan and actual status

| Check | Status |
|---|---|
| Generated synthetic input using FFmpeg | Passed during package preparation |
| Inspected input using FFprobe | Passed: H.264 640×360, AAC, 3.0 seconds |
| Archive integrity and project inventory | Checked during packaging |
| Android Gradle compilation / lint | Not run |
| 7 JVM test methods | Written, not run |
| 2 Android instrumentation tests | Written, not run |
| Demo APK on physical device | Not run |
| GitHub Actions | Workflow supplied; not executed |

The creation environment had a Java runtime but no JDK compiler, Gradle or Android SDK. A device/emulator was unavailable. Passing fixture checks is not evidence of Android video export correctness.

## Commands

```sh
gradle :toolkit:testDebugUnitTest
gradle :demo:assembleDebug :toolkit:assembleDebug
gradle :toolkit:lintDebug :demo:lintDebug
gradle :toolkit:connectedDebugAndroidTest
```

The instrumented export test uses a 3-second synthetic landscape clip, requests a 720×1280 portrait MP4, trims to approximately 1.5 seconds, and removes audio. It checks non-empty output, display dimensions including rotation metadata, duration within tolerance, and no audio. It intentionally fails if the tested device cannot produce that profile. The second test checks network URI rejection and idle cancellation.

## Manual device matrix (not yet executed)

- Android 6/8 low-end phone: try economy profile, cancel during processing.
- Android 11/13 midrange device: export portrait FIT and CROP with audio, preview saved results.
- Android 14+ recent Samsung: test full HD, portrait input, rotated metadata, short trims.
- Silent clip, corrupted input, denied URI, low storage: check clear errors and no original modification.
- Long input, high bitrate, HDR: record elapsed time, battery temperature, codec/fallback, actual output resolution and bytes.
- Save document and compare size/playback; cancel save and ensure the private output is still available.

Record device model, OS version, source codec/size/duration, requested settings, actual metadata, duration, output size and error messages. Never attach private media.

## Fixture

`toolkit/src/androidTest/assets/synthetic.mp4` is original synthetic color patterns and a generated tone. Regenerate with `bash scripts/generate-fixture.sh` (requires FFmpeg with libx264 and AAC). FFmpeg is a development-only tool, not bundled with the Android library.
