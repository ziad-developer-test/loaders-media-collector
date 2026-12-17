# LOADERS

LOADERS is an Android app for saving video and audio from links. Paste a link, see the formats the source actually returns, pick one, and keep the file. All of it runs on the phone.

The app is written in Kotlin with Jetpack Compose. Media extraction is done by [yt-dlp](https://github.com/yt-dlp/yt-dlp) running on a CPython interpreter bundled with the app, and muxing, merging and file inspection are done by an LGPL build of FFmpeg. There is no account, no backend and no analytics.

![LOADERS home screen](docs/screenshots/screenshot_1_f442ae1b.png)

## What it does

**Formats come from the source, not from a fixed list.** The format sheet shows the resolution, frame rate, codec, container and approximate size that the source returned for that link, and the manual list is the real one. There is no "1080p" button that quietly downloads 720p.

**Split tracks are merged.** When the best quality arrives as separate video and audio streams, FFmpeg muxes them into one file, and the output is inspected for a video and an audio track before the download is counted as complete.

**Downloads continue in the background.** A foreground service with a notification you can pause, resume or cancel from. Tasks survive leaving the app, and a failed task can be retried without starting over: partial downloads resume when the source supports it, and a failed merge keeps its temporary files.

**The engine updates without an app release.** yt-dlp and the JavaScript challenge solver are fetched from yt-dlp's official release channel, checked against a SHA-256 published with the release, and rolled back if the new version fails a health check. The native parts, CPython, FFmpeg and QuickJS, only change with a signed app release, because Android does not let an app replace its own executables.

**Library and history.** Search, sort by date, name or size, open, share, save a copy, and a clear warning when a file has been removed from storage outside the app.

**Arabic and English.** Full RTL layout, with the language following the system unless you pick one.

**Save where you want.** `Downloads/LOADERS`, the device gallery under `Movies/LOADERS`, or any folder you choose through the system file picker. Auto-save can be turned off so files wait in app storage until you save them yourself.

**Only on Wi-Fi if you want.** A Wi-Fi-only switch for downloads and for engine updates, a limit on concurrent downloads, and a setting to clean temporary files after a successful save.

## Supported sources

Any link yt-dlp can extract. On top of that, URL handling, format selection and error mapping are tuned and unit tested for twelve platforms: TikTok, Pinterest, Instagram, Facebook, YouTube, X, Reddit, Vimeo, Twitch, Snapchat, Telegram and Dailymotion. [docs/PLATFORMS.md](docs/PLATFORMS.md) lists the URL forms, the known limits and the current verification status of each.

Private, age-restricted and login-only content is reported as such. The app does not try to get around it.

## Requirements

Android 7.0 (API 24) or newer, on an `arm64-v8a` or `x86_64` device. The app needs an internet connection to read a link and to download, and around 100 MB of free space on top of the download itself for the working files.

## Build from source

The app is one of two repositories. The engine launcher lives in [ytdlp-android-kit](https://github.com/ziadyahyazakaria-ux/ytdlp-android-kit) and is consumed as a Gradle composite build, so the two checkouts sit side by side. The native binaries are built from scripts in that repository and are not committed here.

```bash
git clone https://github.com/ziadyahyazakaria-ux/ytdlp-android-kit.git
git clone <this repository> LOADERS
cd ytdlp-android-kit
bash scripts/build-cpython-android.sh
bash scripts/build-quickjs-android.sh
bash scripts/build-ffmpeg-lgpl.sh
cd ../LOADERS
./gradlew :app:assembleDebug
```

You need the Android SDK, JDK 17 or newer and NDK r26 or newer. [docs/BUILDING.md](docs/BUILDING.md) has the full steps, the release signing notes and the parts that are easy to get wrong on a fresh machine.

## Project layout

```
app/src/main/java/com/example/
  core/        errors, diagnostics log, locale, network state
  data/        Room database, DataStore settings, repositories
  domain/      models, format selection rules, update contracts
  engine/      yt-dlp engine and the per-platform providers
  media/       FFmpeg merge and MediaStore saving
  download/    queue, foreground service, boot receiver
  updates/     official component update checks and verification
  ui/          Compose screens, components and theme
docs/          architecture, build steps, platform matrix, privacy
```

[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) explains how the pieces fit and why the engine is packaged the way it is.

## Privacy

The app works on the device. Links, filenames and download history stay in the app's own storage. The only network requests are to the source you paste and to official release endpoints for engine updates. [docs/PRIVACY.md](docs/PRIVACY.md) has the detail, including every permission the app asks for and why.

## Licence

LOADERS is free software under the GNU General Public License, version 3. See [LICENSE](LICENSE).

Every third-party library the app uses, with its licence, version and purpose, is listed in [NOTICE.md](NOTICE.md).

## Responsible use

LOADERS is a general-purpose tool for saving media you have the right to access or obtain. It is not affiliated with, endorsed by or sponsored by any of the platforms it can read links from, and platform names are used only to say where a link may come from. It does not bypass DRM, paywalls or access controls. Whether a particular download is allowed depends on the law where you are and on the terms of the site you are using, and that is your call to make.

## Credits

Built by Ziad Yahya Zakaria.
