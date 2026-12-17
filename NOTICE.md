# Third-party notices

LOADERS, copyright (C) 2026 Ziad Yahya Zakaria, is licensed under the GNU General Public License, version 3. See [LICENSE](LICENSE).

This file records every third-party component the app uses, the licence it is under, the version that ships or that the build pins, and what the app uses it for. It is a factual record and a credit list. It does not add to or change any licence.

Two things are worth stating up front, because they are the questions a reviewer asks first:

- No GPL-3.0 component is linked into the app. The media engine runs yt-dlp as a separate process on a bundled CPython, and FFmpeg is built with `--disable-gpl --disable-nonfree`. The app is GPL-3.0 because that is the licence the author chose for it.
- FFmpeg is statically linked, which LGPL-2.1 section 6 allows only if relinking against a modified FFmpeg stays possible. The build scripts archive the object files for exactly that, and they are in [ytdlp-android-kit/scripts](https://github.com/ziadyahyazakaria-ux/ytdlp-android-kit/tree/main/scripts). See the compliance notes at the end.

## 1. Media engine, bundled in the APK

These are the components that do the extraction, downloading, merging and inspection. They reach the APK through the ytdlp-android-kit library, which merges its `jniLibs` and assets into the app.

| Component | Version | Licence | What it is used for | Source |
| --- | --- | --- | --- | --- |
| yt-dlp | Official release, bundled at build time and updatable at runtime | The Unlicense (public domain) | Extracts media information, lists the real available formats, downloads the chosen streams. Started as a child process with `--dump-single-json` and a progress stream. | https://github.com/yt-dlp/yt-dlp |
| CPython | 3.12.8 | PSF License Agreement 2.0 | The interpreter that runs the yt-dlp script on the device. Built for Android by `scripts/build-cpython-android.sh`. | https://www.python.org/ |
| OpenSSL | 3.0.15 | Apache License 2.0 | Linked statically into CPython so its `ssl` module works, which is what lets yt-dlp speak HTTPS. Without it there is no extraction at all. | https://www.openssl.org/ |
| QuickJS (quickjs-ng) | v0.10.1 | MIT | JavaScript runtime handed to yt-dlp as `--js-runtimes quickjs:<path>`. Some sites, YouTube above all, will not give up a stream URL until a JavaScript challenge is solved. | https://github.com/quickjs-ng/quickjs |
| FFmpeg and ffprobe | 7.1 | LGPL-2.1-or-later, built with GPL and nonfree parts disabled | Muxing and remuxing into MP4, WebM and Matroska, stream copying, and inspecting the finished file for its tracks, duration and dimensions. Built by `scripts/build-ffmpeg-lgpl.sh`. | https://ffmpeg.org/ |
| LAME (libmp3lame) | 3.100 | LGPL-2.1 | MP3 encoding, linked statically into the FFmpeg build. Used only when you pick MP3 as the audio output. | https://lame.sourceforge.io/ |
| libopus | 1.5.2 | BSD 3-Clause | Opus encoding, linked statically into the FFmpeg build, for WebM and Matroska audio. | https://opus-codec.org/ |
| yt-dlp-ejs | Current release, fetched at runtime | The Unlicense | The JavaScript challenge components yt-dlp asks for when it needs them. yt-dlp is started with `--remote-components ejs:github`, so these are downloaded from yt-dlp's official release channel on demand rather than stored in the APK. | https://github.com/yt-dlp/ejs |

## 2. Android and Kotlin libraries, linked into the APK

All Apache License 2.0, from the Android Open Source Project and JetBrains, unless noted.

| Library | Version | What it is used for |
| --- | --- | --- |
| Kotlin standard library | 2.4.21 | The language runtime |
| kotlinx.coroutines (core, android) | 1.10.2 | Concurrency for extraction, downloads and the queue |
| kotlinx.serialization-json | 1.8.0 | Parsing the JSON that yt-dlp returns |
| androidx.core:core-ktx | 1.18.0 | Core Kotlin extensions |
| androidx.core:core-splashscreen | 1.2.0 | The launch screen, per the current Android guidance |
| androidx.activity:activity-compose | 1.10.1 | Compose entry point |
| Compose BOM | 2024.09.00 | Version alignment for the Compose artifacts below |
| androidx.compose.ui, ui-graphics | BOM | The UI toolkit and drawing |
| androidx.compose.material3 | BOM | Material 3 components and theming |
| androidx.compose.material:material-icons-core, material-icons-extended | BOM | Icons |
| androidx.compose.ui:ui-tooling-preview | BOM | Compose previews |
| androidx.lifecycle:lifecycle-runtime-ktx, lifecycle-runtime-compose, lifecycle-viewmodel-compose | 2.8.7 | Lifecycle-aware state and ViewModels |
| androidx.navigation:navigation-compose | 2.8.9 | Screen navigation |
| androidx.room:room-runtime, room-ktx | 2.7.0 | Local database for download tasks, the library and update history |
| androidx.room:room-compiler | 2.7.0 | Room code generation at build time (KSP) |
| androidx.work:work-runtime-ktx | 2.10.0 | Deferrable work, including periodic engine update checks |
| androidx.datastore:datastore-preferences | 1.1.7 | Settings storage |
| OkHttp | 4.10.0 | HTTP client for release checks and verified update downloads |
| Coil (coil-compose) | 2.7.0 | Loading thumbnails and images in Compose |
| ytdlp-android-kit (`com.example:ytdlp-launcher`) | 1.0.0 | The launcher library that starts and talks to yt-dlp, and that carries the bundled engine above. Separate repository, MIT licensed, written by the same author. |

## 3. Fonts bundled in the APK

All three are under the SIL Open Font License 1.1, which allows bundling and redistribution inside an application. They ship unmodified, so the reserved font names are untouched.

| Font | Weights | What it is used for | Source |
| --- | --- | --- | --- |
| IBM Plex Sans Arabic | 400, 500, 600, 700 | The main UI typeface. Chosen because it covers Arabic and Latin in one family, so the interface looks the same in both languages and works offline. | https://github.com/IBM/plex |
| Space Grotesk | 400, 500, 700 | The LOADERS wordmark and brand headings only, never body text. | https://github.com/floriankarsten/space-grotesk |
| JetBrains Mono | 400, 500 | The optional diagnostics log, where fixed-width matters. | https://github.com/JetBrains/JetBrainsMono |

## 4. Build and test tooling, not shipped in the APK

None of this ends up in the app you install. It is listed so the toolchain is on the record.

| Tool | Version | Licence | What it is used for |
| --- | --- | --- | --- |
| Android Gradle Plugin | 9.1.1 | Apache-2.0 | Building the app |
| Gradle | 9.3.1 (wrapper) | Apache-2.0 | Build system |
| KSP | 2.3.14 | Apache-2.0 | Room code generation |
| foojay toolchain resolver | 1.0.0 | Apache-2.0 | Provisioning the right JDK for the build |
| JUnit | 4.13.2 | Eclipse Public License 1.0 | Unit tests |
| Robolectric | 4.16.1 | MIT | JVM tests that need Android resources |
| androidx.test (core, runner), Espresso | 1.6.1, 1.6.2, 3.7.0 | Apache-2.0 | Instrumented tests |
| Compose UI test (junit4, manifest) | BOM 2024.09.00 | Apache-2.0 | Compose UI tests |

## 5. Licence compliance notes

**GPL status.** `youtubedl-android` (GPL-3.0) was removed from the project. yt-dlp is now run as a child process of a bundled interpreter instead of being linked as a library, and the FFmpeg build disables every GPL and nonfree component. The build prints a check for this at the end of `build-ffmpeg-lgpl.sh`. Nothing GPL-3.0 is linked into the APK. The app's own GPL-3.0 licence is a choice, not an obligation.

**FFmpeg, LGPL-2.1, static linking.** Android only allows an app to execute files from its native library directory, and only files named `lib*.so`, so FFmpeg is shipped as a static executable named `libffmpeg.so`. LGPL-2.1 section 6 requires that a user can relink the application against a modified FFmpeg. Two things make that possible: the build script archives the object files it produced (`build/ffmpeg-<abi>-objects.tar.gz`), and it pins the exact FFmpeg, LAME and libopus source versions it used. Ship that archive next to the app, and the sources are public at the URLs above.

**yt-dlp is public domain.** The Unlicense requires no attribution. It is credited here because the app would not exist without it.

**Trademarks.** YouTube, TikTok, Instagram, Facebook, X, Reddit, Vimeo, Twitch, Snapchat, Telegram, Dailymotion, Pinterest and any other platform named in the app or its documentation are trademarks of their respective owners. The app is not affiliated with, endorsed by or sponsored by any of them. Their names appear only to describe where a link may come from, and no platform logo is redistributed with this project.

**If you fork this.** Changing the build, adding a GPL component, or replacing a library changes the obligations above. Check the licence of what you add before you publish.
