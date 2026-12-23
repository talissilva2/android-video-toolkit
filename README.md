# Android Video Toolkit

An independent open-source Android video processing library and demo app. It uses AndroidX Media3 Transformer to request H.264/AAC MP4 exports directly on the device, without a backend or private source code.

**Status:** early prototype (v0.1.0). Source and test cases are provided; Android builds and device exports have not yet been verified. See [limitations](docs/LIMITATIONS.md) and [test status](docs/TESTING.md).

## Features implemented in the source

- Request H.264 MP4 output; retain source audio as AAC or remove it.
- Resize video to portrait or landscape; fit with padding or crop to fill.
- Set video target bitrate to trade size and quality; estimate video payload size.
- Trim a source by start/end timestamps.
- Asynchronous export, progress polling, cancellation and error callbacks.
- Local file and Android document-picker content URIs.
- A native Android demo with file selection, export, cancellation and saving a copy.

| Profile | Requested display size | Target video bitrate |
|---|---:|---:|
| Portrait economy | 480 × 854 (approx. 9:16) | 1 Mbps |
| Portrait HD | 720 × 1280 | 2.5 Mbps |
| Portrait Full HD | 1080 × 1920 | 5 Mbps |
| Landscape HD | 1280 × 720 | 2.5 Mbps |
| Landscape Full HD | 1920 × 1080 | 5 Mbps |

These are requests, not guaranteed output properties. Actual codec, file size, dimensions and speed depend on the input and device.

## Build

Requirements: Android Studio compatible with AGP 8.7.3, **JDK 17**, **Android SDK platform 35**, Gradle **8.9**, network access for initial dependency downloads. Minimum supported API is 23 (Android 6); real compatibility has not been tested. Media3 1.5.1 is pinned as a reproducible baseline, not the latest release.

1. Open this directory in Android Studio.
2. Set the project's Gradle JDK to 17. Install SDK platform 35 via SDK Manager.
3. Configure Android Studio to use an installed Gradle 8.9 distribution. This archive intentionally does not include the Gradle Wrapper binaries; with Gradle 8.9 available, generate them using `gradle wrapper --gradle-version 8.9`.
4. Sync, choose the **demo** run configuration and select an emulator or physical Android device.

From a terminal with Gradle 8.9, JDK 17 and Android SDK installed:

```sh
gradle :toolkit:testDebugUnitTest :demo:assembleDebug
adb install -r demo/build/outputs/apk/debug/demo-debug.apk
# With a suitable emulator or connected device:
gradle :toolkit:connectedDebugAndroidTest
```

To create an AAR: `gradle :toolkit:assembleRelease`. The resulting library is in `toolkit/build/outputs/aar/`; publishing it to a Maven repository is not configured. The demo APK is a debug build, not a release for distribution.

## Embed in another Android app

Copy the toolkit module into the host project, include it in settings.gradle, then add `implementation project(':toolkit')`. Select a source video via Android's Storage Access Framework or use a readable local file URI. Execute the following from the Android main thread:

```java
// Example in an Activity, where "sourceUri" is a readable local video Uri.
VideoExporter exporter = new VideoExporter(this);
ExportOptions options = ExportOptions.builder(VideoProfile.PORTRAIT_720)
    .layout(ExportOptions.Layout.FIT)
    .bitrate(2_000_000)
    .trim(500, 15000) // optional; select a range valid for the input
    .mute(false)
    .build();

exporter.start(sourceUri, options, new VideoExporter.Listener() {
    @Override public void onSuccess(java.io.File mp4) {
        android.util.Log.i("Video", "Output bytes: " + mp4.length());
        // Copy to a user-selected destination, then delete the private output
        // and its empty parent directory when no longer needed.
    }
    @Override public void onError(Exception error) {
        android.util.Log.e("Video", "Export failed", error);
    }
    @Override public void onCancelled() {
        android.util.Log.i("Video", "Cancelled");
    }
});
// exporter.progress() returns percent or -1; call on main thread.
// exporter.cancel() aborts the active export; call on main thread.
```

Imports: `org.openvideotoolkit.VideoExporter`, `ExportOptions`, `VideoProfile`. Media3's Transformer APIs are unstable; the public exporter is annotated accordingly.

Each successful export is stored in a new app-private directory. The library does not modify or overwrite the original file. The caller is responsible for removing successful output after use. Export errors/cancellation trigger best-effort cleanup. Do not expose file URIs to external apps; use SAF or FileProvider.

## Demo workflow

Select a local video → choose a profile → optionally crop or mute → export → save a copy using the system file picker → discard the private export to release space. There is no network permission or external storage permission requested. The demo is foreground-only; avoid leaving it while an export is running.

## Tests and contributions

See [TESTING.md](docs/TESTING.md) for test commands, fixture details, and validation status. GitHub Actions is configured to attempt the JVM tests and debug build on each push/PR. It does not automatically run the device tests.

Contributions, device success/failure reports and small reproducible samples (owned or licensed for sharing) are welcome. See [CONTRIBUTING.md](CONTRIBUTING.md).

## Português

Biblioteca aberta e independente para processamento de vídeos no Android. Os presets verticais pedem saída para vídeos em formato 9:16 (o perfil 480 é aproximado). A compressão utiliza a codificação disponível no aparelho. Não há promessa de tamanho final ou velocidade.

Veja [como publicar e testar no GitHub](docs/GITHUB-PTBR.md) e as [limitações](docs/LIMITATIONS.md).

## License and references

Original project source: MIT, see [LICENSE](LICENSE). AndroidX Media3 and other dependencies retain their own licenses; Media3 is Apache-2.0. No third-party dependency binaries are bundled. The test video is synthetic.

Official Android references:
- [Media3 release notes](https://developer.android.com/jetpack/androidx/releases/media3)
- [Transformer getting started](https://developer.android.com/media/media3/transformer/getting-started)
- [Presentation API](https://developer.android.com/reference/androidx/media3/effect/Presentation)
- [Encoder factory API](https://developer.android.com/reference/androidx/media3/transformer/DefaultEncoderFactory.Builder)

Not affiliated with Google, Android, or any commercial application. No private Shop Auto code, credentials, product content or server data is included.
