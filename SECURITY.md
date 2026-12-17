# Security

## Reporting a problem

If you find a security problem in LOADERS, please do not open a public issue. Use the Security tab on this repository to open a private advisory, with the version, the device and Android version, and the steps to reproduce.

This is a small project with one maintainer, so expect a first reply within a few days rather than within hours.

## What is in scope

- The app itself: extraction, download, merge, storage and update handling
- The update path: how engine updates are fetched, verified and rolled back
- Anything that could cause a file to be written outside the folder you chose, or a download to be reported as complete when it is not

## What is not in scope here

Problems in yt-dlp itself belong in the [yt-dlp issue tracker](https://github.com/yt-dlp/yt-dlp/issues). Problems in FFmpeg belong at [ffmpeg.org](https://ffmpeg.org/security.html). If a site changed how it serves media and extraction broke, that is a normal bug and belongs in this repository's issues.

## What the app does not do

It holds no account credentials, no API keys and no user data beyond what it needs locally. It does not execute code from the network: engine updates are the yt-dlp script and JavaScript challenge components, downloaded over HTTPS from official release channels and checked against a published SHA-256 before they are used, with rollback if the check or the health check fails.
