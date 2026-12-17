# Building

One checkout. The native pieces are built by the scripts in `scripts/`, and they are not committed: the interpreter, the JavaScript runtime, FFmpeg and the yt-dlp release are all produced locally.

## What you need

- JDK 17 or newer
- Android SDK with platform 36 and build tools installed
- Android NDK r26 or newer, for the native builds
- About 4 GB of free disk for the native builds, plus the SDK
- Linux or macOS. The build scripts assume a POSIX shell and `nproc`.

Set `ANDROID_HOME` and `ANDROID_NDK_HOME` to your SDK and NDK paths.

## Build the native pieces

The binaries are not committed anywhere. The scripts download the pinned sources and write the results into the module that packages them, under `jniLibs` and `assets`.

```bash
export ANDROID_NDK_HOME="$HOME/Android/Sdk/ndk/27.0.12077973"

bash scripts/build-cpython-android.sh    # CPython 3.12, OpenSSL, standard library, yt-dlp release
bash scripts/build-quickjs-android.sh    # quickjs-ng
bash scripts/build-ffmpeg-lgpl.sh        # LGPL FFmpeg and ffprobe, plus LAME and libopus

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

**YouTube extraction.** If extraction fails with a signature or `nsig` error, the JavaScript runtime is the first thing to check. The engine is started with `--js-runtimes quickjs:<path to libqjs.so>` and `--remote-components ejs:github`, and yt-dlp fetches the challenge components from its official channel.

**FFmpeg discovery.** yt-dlp looks for programs named `ffmpeg` and `ffprobe`, and Android only packages `lib*.so`. The app creates symlinks named `ffmpeg` and `ffprobe` in the app's files directory and passes `--ffmpeg-location`. If a merge fails with "ffmpeg not found", that is what to look at.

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
