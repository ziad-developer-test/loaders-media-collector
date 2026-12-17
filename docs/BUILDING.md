# Building

The app is two repositories. This one holds the app. The engine launcher, the interpreter, FFmpeg and the build scripts live in [ytdlp-android-kit](https://github.com/ziadyahyazakaria-ux/ytdlp-android-kit), and Gradle pulls it in as a composite build.

## What you need

- JDK 17 or newer
- Android SDK with platform 36 and build tools installed
- Android NDK r26 or newer, for the native builds
- About 4 GB of free disk for the native builds, plus the SDK
- Linux or macOS. The build scripts assume a POSIX shell and `nproc`.

Set `ANDROID_HOME` and `ANDROID_NDK_HOME` to your SDK and NDK paths.

## Checkouts side by side

```text
workspace/
  LOADERS/            this repository
  ytdlp-android-kit/  the launcher library
```

```bash
cd workspace
git clone https://github.com/ziadyahyazakaria-ux/LOADERS.git
git clone https://github.com/ziadyahyazakaria-ux/ytdlp-android-kit.git
```

`settings.gradle.kts` looks for the library at `../ytdlp-android-kit` by default. If you keep it somewhere else, either pass the property or set it in `gradle.properties`:

```bash
./gradlew :app:assembleDebug -PytdlpLauncherDir=/absolute/path/to/ytdlp-android-kit
```

## Build the native pieces

The binaries are not committed anywhere. The scripts download the pinned sources and write the results into the library's `launcher/src/main/jniLibs` and `launcher/src/main/assets`.

```bash
export ANDROID_NDK_HOME="$HOME/Android/Sdk/ndk/27.0.12077973"
cd ../ytdlp-android-kit

bash scripts/build-cpython-android.sh    # CPython 3.12, OpenSSL, standard library, yt-dlp release
bash scripts/build-quickjs-android.sh    # quickjs-ng
bash scripts/build-ffmpeg-lgpl.sh        # LGPL FFmpeg and ffprobe, plus LAME and libopus

cd ../LOADERS
./gradlew :app:assembleDebug
```

The scripts are invoked through `bash` on purpose: they were added through the web interface and do not carry the executable bit.

Each script builds `arm64-v8a` and `x86_64`, which are the two ABIs in `abiFilters`. Override with `ABIS="arm64-v8a"` to build one.

## Release build

The release build type uses a signing config that reads its keystore from `KEYSTORE_PATH`, `STORE_PASSWORD` and `KEY_PASSWORD`, and falls back to `my-upload-key.jks` in the repository root with the alias `upload`. Provide all three before `assembleRelease`:

```bash
export KEYSTORE_PATH=/absolute/path/to/upload-key.jks
export STORE_PASSWORD=...
export KEY_PASSWORD=...
./gradlew :app:assembleRelease
```

No keystore is in this repository, and none should ever be committed. The keystore is the app's identity: whoever holds it can publish updates to your installs.

## Things that will bite you

**16 KB page size.** Every native build passes `-Wl,-z,max-page-size=16384`. Android 15 devices with 16 KB pages refuse to load libraries built without it. If you change the scripts, keep that flag.

**OpenSSL is not optional.** CPython's `ssl` module is what lets yt-dlp make HTTPS requests. `build-cpython-android.sh` builds OpenSSL statically first for that reason.

**`extractNativeLibs` and `useLegacyPackaging`.** Both are required, and both are already set. Without them the executables stay compressed inside the APK and cannot be run.

**Binary size.** Expect roughly 25 to 40 MB per ABI for the interpreter and its standard library, and 15 to 25 MB per ABI for FFmpeg. A debug APK with both ABIs is large. Use `ABIS="arm64-v8a"` while developing.

**No sqlite3.** The CPython build leaves it out. yt-dlp only needs it for `--cookies-from-browser`, which the app does not use.

**YouTube extraction.** If extraction fails with a signature or `nsig` error, the JavaScript runtime is the first thing to check. The launcher passes `--js-runtimes quickjs:<path to libqjs.so>` and `--remote-components ejs:github`, and yt-dlp fetches the challenge components from its official channel.

**FFmpeg discovery.** yt-dlp looks for programs named `ffmpeg` and `ffprobe`, and Android only packages `lib*.so`. The launcher creates symlinks named `ffmpeg` and `ffprobe` in the app's files directory and passes `--ffmpeg-location`. If a merge fails with "ffmpeg not found", that is what to look at.

## Tests

```bash
./gradlew :app:testDebugUnitTest
```

Instrumented tests need a device or an emulator:

```bash
./gradlew :app:connectedDebugAndroidTest
```

## A quick check on a device

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell run-as <applicationId> /data/app/*/<applicationId>-*/lib/arm64/libpython3_exec.so --version
```

Then in the app: Settings, engine info should show a yt-dlp version and no initialisation error, and the diagnostics log should contain `Runtime ready`. Paste a link, wait for the format sheet, download one 720p item, and confirm the saved file plays with sound.
