# LOADERS

[![Download LOADERS](https://img.shields.io/github/v/release/ziad-developer-test/loaders-media-collector?label=Download%20APK&style=for-the-badge)](https://github.com/ziad-developer-test/loaders-media-collector/releases/latest)  
[![VirusTotal](https://img.shields.io/badge/VirusTotal-0%2F57-brightgreen)](https://www.virustotal.com/gui/file/dc037fb8599dce564ebdb7e5be9389d882274fd2d68767bcb496221282223515)  

LOADERS is an Android app for saving video and audio from links. Paste a link, see the formats the source actually returns, pick one, and keep the file. All of it runs on the phone.

<p><img src="docs/screenshot-home-browser.png" width="300" alt="الشاشة الرئيسية مع البحث والمتصفح داخل التطبيق / Home screen with search and in-app browser"></p>

<p><img src="docs/screenshot-home-engine.png" width="300" alt="الشاشة الرئيسية مع حالة المحرك الجاهز وحقل رابط الوسائط / Home screen with engine-ready status and media URL field"></p>

The app is written in Kotlin with Jetpack Compose. Media extraction is done by [yt-dlp](https://github.com/yt-dlp/yt-dlp) running on a CPython interpreter bundled with the app, and muxing, merging and file inspection are done by a GPL build of FFmpeg that ships with the engine library. There is no account, no backend and no analytics.


## What it does

**Formats come from the source, not from a fixed list.** The format sheet shows the resolution, frame rate, codec, container and approximate size that the source returned for that link, and the manual list is the real one. There is no "1080p" button that quietly downloads 720p.

**Split tracks are merged.** When the best quality arrives as separate video and audio streams, FFmpeg muxes them into one file, and the output is inspected for a video and an audio track before the download is counted as complete.

**Downloads continue in the background.** A foreground service with a notification you can pause, resume or cancel from. Tasks survive leaving the app, and a failed task can be retried without starting over: partial downloads resume when the source supports it, and a failed merge keeps its temporary files.

**The engine updates without an app release.** The yt-dlp binary is downloaded from yt-dlp's official GitHub releases, checked against the SHA-256 published with that release, and rolled back if the new version fails a health check. The JavaScript challenge components are fetched by yt-dlp itself, when a site asks for them. The native parts, CPython, FFmpeg and QuickJS, only change with a signed app release, because Android does not let an app replace its own executables.

**A browser, so you can stay in the app.** Tabs, bookmarks and history, with a search engine you pick. From any page you can hand the address to the extractor and get the same format sheet the home screen gives you, and a direct link to a file is downloaded by the browser itself. JavaScript, cookies and Safe Browsing can each be turned off, a private tab keeps no history and no bookmarks, and external links can be set to ask first.

**Library and history.** The Downloads tab is also the library once a file is finished: search, sort by date, name or size, open, share, save a copy, and a clear warning when a file has been removed from storage outside the app.

**Arabic and English.** Full RTL layout, with the language following the system unless you pick one.

**Save where you want.** `Downloads/LOADERS`, the device gallery under `Movies/LOADERS`, or any folder you choose through the system file picker. Auto-save can be turned off so files wait in app storage until you save them yourself.

**Only on Wi-Fi if you want.** A Wi-Fi-only switch for downloads and for engine updates, a limit on concurrent downloads, and a setting to clean temporary files after a successful save.

## Supported sources

Any link yt-dlp can extract. On top of that, URL handling, format selection and error mapping are tuned and unit tested for twelve platforms: TikTok, Pinterest, Instagram, Facebook, YouTube, X, Reddit, Vimeo, Twitch, Snapchat, Telegram and Dailymotion. [docs/PLATFORMS.md](docs/PLATFORMS.md) lists the URL forms, the known limits and the current verification status of each.

[docs/platform-compatibility.md](docs/platform-compatibility.md) is the verification matrix for the build that ships: the exact engine versions, which behaviours are covered by automated tests, and which still need a real device.

Private, age-restricted and login-only content is reported as such. The app does not try to get around it.

## Requirements

Android 7.0 (API 24) or newer, on an `arm64-v8a` or `x86_64` device. The app needs an internet connection to read a link and to download, and around 100 MB of free space on top of the download itself for the working files.

## Build from source

```bash
./gradlew :app:assembleDebug
```

The engine comes from Maven Central as an ordinary Gradle dependency, so there is nothing to build by hand before the app. You need the Android SDK with platform 36, and JDK 17 or newer. [docs/BUILDING.md](docs/BUILDING.md) covers the release signing and the two manifest and packaging settings the engine needs.

## Project layout

```
app/src/main/java/com/example/
  core/        errors, diagnostics log, locale, network state, URL safety
  data/        Room database, DataStore settings, repositories
  domain/      models, format selection rules, update contracts
  engine/      yt-dlp engine and the per-platform providers
  media/       FFmpeg merge and MediaStore saving
  download/    queue, foreground service, boot receiver
  browser/     in-app browser: tabs, history, bookmarks, direct downloads
  updates/     official component update checks and verification
  ui/          Compose screens, components and theme
docs/          architecture, build steps, platform matrix, privacy, verification matrix
```

[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) explains how the pieces fit and why the engine is packaged the way it is.

## Privacy

The app works on the device. Links, filenames, download history and browser history stay in the app's own storage. The only network requests are to the source you paste or open, to the release endpoints used for engine updates, and to the search engine you pick in the browser. [docs/PRIVACY.md](docs/PRIVACY.md) has the detail, including every permission the app asks for and why.

## Download

Current version: 1.0.0. The button above serves the latest release.

APK SHA-256: `dc037fb8599dce564ebdb7e5be9389d882274fd2d68767bcb496221282223515`

Scanned on VirusTotal: 0 detections out of 57 engines. [View the report](https://www.virustotal.com/gui/file/dc037fb8599dce564ebdb7e5be9389d882274fd2d68767bcb496221282223515).

Signing certificate SHA-256 fingerprint (CN=Ziad Yahya): `75:11:6E:8E:98:F2:23:71:D0:36:BC:2B:84:F5:B0:11:79:3C:74:EF:27:2B:34:51:C1:EE:A4:54:1C:9B:BF:BB`

## Licence

LOADERS is free software under the GNU General Public License, version 3. See [LICENSE](LICENSE). An Arabic translation is in [LICENSE-ar.md](LICENSE-ar.md), provided for understanding only: the English text is the authoritative one.

Every third-party library the app uses, with its licence, version and purpose, is listed in [NOTICE.md](NOTICE.md).

## Responsible use

LOADERS is a general-purpose tool for saving media you have the right to access or obtain. It is not affiliated with, endorsed by or sponsored by any of the platforms it can read links from, and platform names are used only to say where a link may come from. It does not bypass DRM, paywalls or access controls. Whether a particular download is allowed depends on the law where you are and on the terms of the site you are using, and that is your call to make.

## Credits

Built by Ziad Yahya Zakaria.
