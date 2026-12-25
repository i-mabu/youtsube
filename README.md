# Youtsube

[English](README.md) | [日本語](README.ja.md)

| Item | Detail |
| --- | --- |
| Version | v1.0.0 |
| Status | First release complete (build verified; not yet tested on a real device) |
| Package | `jp.mabu.youtsube` |
| Runs on | Android devices (local app, minSdk 26 / targetSdk 34) |
| Implementation | Kotlin 2.0.21 + Android standard Views (manual build, no Gradle) |

An offline app for browsing YouTuber information, aimed at general YouTubers
(mainly yukkuri-commentary and horror-game streamers); it is separate from the VTuber-only app.
It makes no network requests: channel data is bundled in the app and favorites are stored on the device.
The app UI is in Japanese.

## Features

| Screen | Features |
| --- | --- |
| List | Bundled channel list, search by name/handle/note, genre filter (yukkuri commentary / VTuber / clips / gameplay), favorites-only view |
| Detail | Genre, group, feature notes, number of videos in the bundled playlist, external link to open the YouTube playlist (Intent), add/remove favorite |

## Bundled data

Contains the 16 channels specified for the app (6 main + 5 yukkuri-commentary finds + 5 VTuber finds).
It was originally described as 17 channels, but the enumerated list has 16, and nothing was invented to pad it.

- Main: ほらホラー (41), ホワイト (44), キヨ 切り抜き @kiyo_kirimoji (40), アスモ (43), あまみん / formerly 雨水 (42), ziggle / Ziggru (41) — counts are videos in each personal playlist
- Yukkuri-commentary finds: asdfgame, ゆっくりクウカイと言う名の生命体, ふつうのくま, カモロコ, あまポン (shared playlist `PLGgTnw4klxA0`)
- VTuber finds: chibidoki, 一ノ瀬うるは, 珠乃井ナナ, ズズちゃんねる, ローレン・イロアス (shared playlist `PLCejRPUcdxaI`)

Uncertain details are not written up; channels without a note show "no note" on the detail screen.

## Settings and storage

| Storage | Key | Contents |
| --- | --- | --- |
| SharedPreferences `favorites` | `favorite_ids` | Set of favorite channel IDs |

## Permissions

No permissions are requested, including no Internet permission (fully offline).
Playlists open in the external YouTube app/browser.

## Building

```bash
./build.sh              # unit tests -> APK build -> signing -> dist/youtsube.apk
./build.sh --skip-tests # skip tests
```

On Windows, use `build.bat` (runs `build.sh` via Git Bash / WSL).

- Toolchain: JDK 21, Kotlin compiler 2.0.21, Android SDK (platform android-34 / build-tools 34.0.0)
- No library dependencies (Android standard + Kotlin standard library only). Dexing uses standalone R8 8.7.18's D8 (`tools/r8-8.7.18.jar`, not included in the repository; fetched in CI)
- Signing: releases use the official release key (certificate SHA-256: `10:D1:EC:1A:2C:1A:F5:F9:E5:9E:E4:4D:97:FE:A4:73:41:D6:02:67:34:C6:6F:F4:6E:33:C7:73:F2:42:89:8F`). Local builds default to a locally generated debug key (not tracked in git). Specify your own key via environment variables (never write values into files). The old debug key remains in git history, so verify releases against the fingerprint above

| Environment variable | Meaning |
| --- | --- |
| `YOUTSUBE_KEYSTORE` / `RELEASE_KEYSTORE` | Keystore path |
| `YOUTSUBE_KEYSTORE_PASS` / `RELEASE_KEYSTORE_PASS` | Keystore password |
| `YOUTSUBE_KEY_ALIAS` / `RELEASE_KEY_ALIAS` | Key alias (default `androiddebugkey`) |
| `YOUTSUBE_KEY_PASS` / `RELEASE_KEY_PASS` | Key password (defaults to the store password) |

## Known limitations

- Not yet verified on a real device (display, favorite persistence, and external-link launching are device-dependent)
- Channel data is bundled only; it cannot be added, edited, or auto-updated in the app
- Local builds default to a debug key; specify the release key via environment variables for distribution (the Release workflow fails without it)

## License

[MIT License](LICENSE).
