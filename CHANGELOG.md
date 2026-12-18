# Changelog

All notable changes to this project are recorded here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and the project uses [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-12-17

First release.

### Added

- Paste a link or share one to the app, and see the formats the source actually returns: resolution, frame rate, codec, container and approximate size
- Format selection by best available, best MP4, audio only, or a manual pick from the real list
- Merge of separate video and audio tracks with FFmpeg, with a track check on the finished file before the download counts as complete
- Background downloads through a foreground service, with pause, resume, cancel and retry from the notification
- Resume of partial downloads where the source supports it, and kept temporary files when a merge fails so a retry does not start over
- Library with search, sort by date, name or size, open, share and save a copy, and a warning when a file has been removed from storage outside the app
- In-app browser with tabs, bookmarks and history, a choice of search engine, JavaScript and cookie switches, a private tab that keeps nothing, and a hand-off that sends the page you are on to the format sheet
- Engine updates from the official release channel, verified before use, with rollback if a new version fails
- Arabic and English interface with full RTL layout, and light, dark or system theme
- Save to Downloads, to the gallery, or to any folder chosen through the system picker
- Wi-Fi only downloads and updates, a concurrency limit, and optional cleanup of temporary files
- Diagnostics log that can be read and cleared
- In-app licences screen, and the complete list of components in [NOTICE.md](NOTICE.md) and [LIBRARIES.md](LIBRARIES.md)
