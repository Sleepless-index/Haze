<p align="center"><img src="docs/icon.png" width="128" alt="Haze icon"></p>

<h1 align="center">Haze</h1>

<p align="center">
A fast, local-only gallery for Android. AMOLED-minimal, no tracking. The only network use is checking GitHub for new releases when you ask it to.
</p>

## Features

- Grid or masonry timeline with a fast scroller; search by name, album or month
- Albums with pin, rename, hide and delete, plus Favorites and Videos; an SD card badge on albums stored there
- Trash with days-left badges, delete-all and a choice of how long to keep items
- Viewer with zoom, a swipeable thumbnail strip, a details sheet and a blurred ambient background
- Clean up: find duplicates, similar photos, old screenshots and large videos, review them, and move them to Trash
- Vault with its own lock (PIN, pattern or password)
- Photo editor: crop, rotate, straighten, adjustments, filters, undo / redo (saves a copy)
- Video editor: trim, crop, rotate, adjustments, filters, mute, undo / redo (exports a copy)
- Edit the date taken, remove location, and share photos without their GPS position
- Video player on Media3: gestures, playback queue with loop / shuffle / autoplay, subtitles (including .srt / .vtt files), audio tracks, resume, background play, PiP
- AMOLED / Dark / Light themes with a custom accent color

## Install

Grab the latest APK from [Releases](../../releases). Requires Android 10+.

Haze asks for media access and, optionally, All files access (used for faster folder operations, EXIF from the real file and the 30-day trash purge).

## Build

```
./gradlew assembleRelease
```

Release builds use the debug key unless `KEYSTORE_FILE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD` are set. Tagging `v*` runs the release workflow, which signs with the repository secrets of the same names (plus `KEYSTORE_BASE64`).

## Stack

Kotlin, Jetpack Compose, Room, DataStore, Coil, Media3. Package `sleepless_index.haze`, min SDK 29.

## Notes

- Android 10 has no system trash, so deleting there is permanent after the system prompt.
- Rare audio codecs (DTS, some E-AC3) depend on the device's decoders.

## License

Haze is licensed under the GNU GPL v3 (see `LICENSE`). The floating navigation bar is adapted from [DropSauce](https://github.com/HuzaifaKhalid1311/DropSauce) (GPL-3.0).
