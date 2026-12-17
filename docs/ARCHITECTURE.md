# Architecture

LOADERS is a single-module Android app in Kotlin, using Jetpack Compose for the interface and a plain manual dependency container instead of a DI framework. This document covers how the pieces fit together and why a few of them look unusual.

## Layers

```
ui/          Compose screens, shared components, theme
  home        paste a link, analyse it, start a download
  downloads   queue with progress, pause, resume, cancel, retry
  library     finished files: search, sort, open, share, save a copy
  settings    appearance, language, storage, network, updates, diagnostics
  components  engine components and their update state
  licenses    the in-app copy of NOTICE.md
domain/      models, format selection rules, contracts. No Android UI code
  format      FormatSelectionRules: which real formats to offer and how to pair them
  media       MediaMerger contract
  updates     component and update models
data/        Room database, DataStore settings, repositories
engine/      the yt-dlp engine and the per-platform providers
  routing     PlatformRouter, PlatformDownloadProvider, GenericYtDlpProvider
  youtube     YouTube provider and fragment policy
  pinterest   Pinterest extractor, resolver, format selector, audio validator
media/       FFmpeg merge and MediaStore saving
download/    queue manager, foreground service, boot receiver
updates/     official component update checks, verification and rollback
core/        error mapping, diagnostics log, locale, network monitor, formatters
```

Nothing in `ui/` calls the engine directly. Everything goes through `DownloadEngine` and the repositories, so the engine can be replaced without touching screens.

## The engine

Media extraction is yt-dlp, through the standard [youtubedl-android](https://github.com/yausername/youtubedl-android) library. It is a Gradle dependency, not vendored code: the library bundles the yt-dlp executable and the Python runtime that runs it, provides the Kotlin API the app calls, and merges the native binaries into the APK.

That shape is deliberate. The previous approach linked `youtubedl-android`, which is GPL-3.0 and pinned its own yt-dlp. Running yt-dlp as a process means the extractor can be updated on its own schedule, which matters because sites change and a stale extractor is a broken app.

### Why the executables are named `lib*.so`

Android 10 and later refuse to execute a file that lives in the app's data directory, and refuse to load a library from there too. The only directory an app may execute from is its native library directory, and the packager only puts files named `lib*.so` there. So the interpreter, the QuickJS CLI, `ffmpeg` and `ffprobe` all ship as `lib*.so` inside `jniLibs`, and two build settings are required to keep them executable:

- `android:extractNativeLibs="true"` in the manifest
- `packaging { jniLibs { useLegacyPackaging = true } }` in `app/build.gradle.kts`

Remove either and the engine cannot start.

### Format selection

`FormatSelectionRules` decides what to offer from what the source returned:

- a muxed video and audio stream is preferred when it is good enough
- otherwise the best video-only and best audio-only streams are paired and merged
- a silent video is accepted as a video without an audio track rather than reported as a failure, because some sources genuinely publish muted clips
- nothing is offered that the source did not return, so a quality that does not exist cannot be picked

After the merge, `FfmpegMediaMerger.inspect` checks the output for the tracks that should be there. A download is only marked complete once that check passes.

### Platform providers

`PlatformRouter` decides which provider handles a URL. YouTube and Pinterest have their own providers, because both need handling beyond the generic path: YouTube for fragment policy and JavaScript challenges, Pinterest for pins that resolve to an image, a muted video or a redirect. Everything else goes through `GenericYtDlpProvider`, which passes any valid `http` or `https` URL straight to yt-dlp with no domain allowlist. There is no list of permitted sites to keep in sync.

## Downloads

`DownloadQueueManager` owns the task list and the concurrency limit. `DownloadForegroundService` keeps work alive while the app is in the background and posts the progress notification with pause and cancel actions. `BootCompletedReceiver` restores the queue after a restart when there is unfinished work.

A task moves through queued, analysing, ready, downloading, merging, verifying, completed, with paused, failed, cancelled and waiting-to-retry as the side exits. Failures map to a small set of error codes in `core/AppError.kt` so the UI can explain what happened instead of showing a stack trace: private or restricted content, no suitable format, expired URL, rate limited, insufficient storage, network lost, merge failed, verification failed, resume unsupported.

## Engine updates

`OfficialComponentUpdateManager` checks the official release channels and `ComponentUpdateWorker` runs the check in the background. An update is downloaded to a temporary location, checked against the SHA-256 published with the release, installed only if that matches, health checked, and rolled back if it fails. `PlatformCatalog` holds the source for each component so the app can always say where an update came from.

Only the runtime pieces can be updated this way: the yt-dlp script and the JavaScript challenge components. CPython, FFmpeg and QuickJS are native libraries inside the APK and change only with a signed app release, because Android does not allow an app to swap its own executables.

## Data

Room holds download tasks, the library index and update history. DataStore holds settings. Nothing leaves the device, and there is no server component to leave it to.

## Tests

`app/src/test` runs on the JVM with Robolectric. The tests cover URL validation and routing, `FormatSelectionRules` including the muted single-stream and dual-track merge cases, error code mapping, FFmpeg track inspection, the SHA-256 enforcement and rollback path for updates, and the platform logo security rules. Live extraction against real sites is not covered by automated tests, because that depends on the sites; [PLATFORMS.md](PLATFORMS.md) records what has been verified on a device and what has not.
