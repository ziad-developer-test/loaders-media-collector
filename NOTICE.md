# Third-party notices

LOADERS, copyright (C) 2026 Ziad Yahya Zakaria, is licensed under the GNU General Public License, version 3. See [LICENSE](LICENSE).

This file records every third-party component the app uses, the licence it is under, the version that ships or that the build pins, and what the app uses it for. It is a factual record and a credit list. It does not add to or change any licence. [LIBRARIES.md](LIBRARIES.md) is the same set of libraries as a plain index, without the notices.

Two things are worth stating up front, because they are the questions a reviewer asks first:

- The media engine is youtubedl-android, which is GPL-3.0. The app is GPL-3.0 as well, so the two agree, and the complete source of the app is published in this repository. Anyone who distributes a build of LOADERS takes on the same obligations the engine already carries.
- FFmpeg ships as an LGPL build with its GPL components disabled, so the FFmpeg part of the app carries LGPL-2.1 obligations rather than GPL ones. Distributing a build means keeping those notices and keeping relinking against a modified FFmpeg possible. See the compliance notes at the end.

## 1. Media engine, bundled in the APK

These are the components that do the extraction, downloading, merging and inspection.

| Component | Version | Licence | What it is used for | Source |
| --- | --- | --- | --- | --- |
| youtubedl-android | 0.18.1 | GPL-3.0 | The Android wrapper the app calls. It starts yt-dlp as a process on the device, carries the Python runtime and the FFmpeg build, and exposes the Kotlin API for extraction, progress reporting and cancellation. | https://github.com/yausername/youtubedl-android |
| yt-dlp | Official release, bundled and updatable at runtime | The Unlicense (public domain) | Extracts media information, lists the real available formats, and downloads the chosen streams. | https://github.com/yt-dlp/yt-dlp |
| CPython | Bundled with the engine | PSF License Agreement 2.0 | The interpreter that runs the yt-dlp script on the device. | https://www.python.org/ |
| FFmpeg and ffprobe | Bundled with the engine, LGPL build | LGPL-2.1-or-later | Muxing and remuxing into MP4, WebM and Matroska, stream copying, and inspecting the finished file for its tracks, duration and dimensions. | https://ffmpeg.org/ |
| QuickJS | Bundled with the engine | MIT | JavaScript runtime used for the challenge some sites put in front of a stream URL, YouTube above all. | https://github.com/quickjs-ng/quickjs |
| yt-dlp-ejs | Fetched at runtime by yt-dlp | The Unlicense | The JavaScript challenge components yt-dlp asks for when it needs them. yt-dlp is started with `--remote-components ejs:github`, so these come from yt-dlp's official release channel on demand rather than being stored in the APK. | https://github.com/yt-dlp/ejs |

## 2. Android and Kotlin libraries, linked into the APK

All Apache License 2.0, from the Android Open Source Project and JetBrains, unless noted.

| Library | Version | What it is used for |
| --- | --- | --- |
| Kotlin standard library | 2.4.21 | The language runtime |
| kotlinx.coroutines (core, android) | 1.10.2 | Concurrency for extraction, downloads and the queue |
| kotlinx.serialization-json | 1.8.0 | Parsing the JSON the engine returns |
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

## 3. Fonts bundled in the APK

All three are under the SIL Open Font License 1.1, which allows bundling and redistribution inside an application. They ship unmodified, so the reserved font names are untouched.

| Font | Weights | What it is used for | Source |
| --- | --- | --- | --- |
| IBM Plex Sans Arabic | 400, 500, 600, 700 | The main UI typeface. It covers Arabic and Latin in one family, so the interface looks the same in both languages and works offline. | https://github.com/IBM/plex |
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

**The app is GPL-3.0, and so is its engine.** youtubedl-android is GPL-3.0 and is linked into the app, so the app as a whole is GPL-3.0. That is consistent: the source is public, the licence text is in [LICENSE](LICENSE), and anyone redistributing a build passes on the same rights.

**FFmpeg, LGPL-2.1.** FFmpeg is used as an LGPL build with the GPL components disabled, so its obligations are the LGPL ones rather than the GPL ones. LGPL-2.1 section 6 asks that a user can relink the application against a modified FFmpeg. Keep the FFmpeg notices, say which build you shipped, and keep the means to relink available.

**yt-dlp is public domain.** The Unlicense requires no attribution. It is credited here because the app would not exist without it.

**Trademarks.** YouTube, TikTok, Instagram, Facebook, X, Reddit, Vimeo, Twitch, Snapchat, Telegram, Dailymotion, Pinterest and any other platform named in the app or its documentation are trademarks of their respective owners. The app is not affiliated with, endorsed by or sponsored by any of them. Their names appear only to describe where a link may come from, and no platform logo is redistributed with this project.

**If you fork this.** Changing the build, adding a GPL component, or replacing a library changes the obligations above. Check the licence of what you add before you publish.
