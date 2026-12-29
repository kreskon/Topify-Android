<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="assets/readme/header-dark.png">
  <img alt="Topify" src="assets/readme/header-light.png" width="440">
</picture>

### YouTube Music, made for your phone.

Native Kotlin and Jetpack Compose, no ads in your music.

**[Download](https://github.com/kreskon/Topify-Android/releases/latest)** &nbsp;·&nbsp; [Topify for desktop](https://github.com/kreskon/Topify) &nbsp;·&nbsp; [Website](https://topify.kreskon.com/) &nbsp;·&nbsp; [What's new](https://github.com/kreskon/Topify-Android/releases)

[![Release](https://img.shields.io/github/v/release/kreskon/Topify-Android?style=flat-square&label=release&color=ff54a5)](https://github.com/kreskon/Topify-Android/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/kreskon/Topify-Android/total?style=flat-square&color=2a2730)](https://github.com/kreskon/Topify-Android/releases)
[![Android 8.0+](https://img.shields.io/badge/Android%208.0%2B-2a2730?style=flat-square)](#download)
[![License](https://img.shields.io/github/license/kreskon/Topify-Android?style=flat-square&color=2a2730)](LICENSE)

<br>

<img alt="Home, with Shortcuts and mixes for the mood" src="assets/readme/screens/home.png" width="250">&nbsp;
<img alt="The player" src="assets/readme/screens/player.png" width="250">&nbsp;
<img alt="Lyrics synced line by line" src="assets/readme/screens/lyrics.png" width="250">

</div>

<br>

<table>
<tr>
<td width="33%" valign="top">

### Listening

Ad-free, straight from YouTube Music. Search, browse, and let radio and autoplay keep the queue going.
Music videos when you want them. Normalization, crossfade, a ten-band EQ, speed, pitch, sleep timer.

</td>
<td width="33%" valign="top">

### Lyrics

Synced lyrics from eight sources, word by word where they have it. Pick another source or nudge the
timing for one song, and read Japanese, Korean, Chinese or Cyrillic in Latin letters.

</td>
<td width="33%" valign="top">

### Your library

Sign in with one account or several. Likes, playlists, albums and artists sync with YouTube Music;
signed out, they stay on the phone and move over later with one tap.

</td>
</tr>
<tr>
<td valign="top">

### Offline & on the go

Download a playlist with one tap, or keep the whole library downloaded, Wi-Fi only if you like.
Home-screen widget, Android Auto, lock screen controls. Updates itself.

</td>
<td valign="top">

### Make it yours

Nine themes, light and dark, colors from the playing cover or your wallpaper, your own accent and
fonts. Three player styles, and a Home you arrange around your Shortcuts.

</td>
<td valign="top">

### Connected

Last.fm and ListenBrainz scrobbling with a live look at what each play sends, and Discord Rich Presence with a card
you change by tapping it.

</td>
</tr>
</table>

<div align="center">

<img alt="The library" src="assets/readme/screens/library.png" width="250">&nbsp;
<img alt="Themes in Settings" src="assets/readme/screens/themes.png" width="250">&nbsp;
<img alt="Search" src="assets/readme/screens/search.png" width="250">

<sub>Library &nbsp;·&nbsp; Nine themes &nbsp;·&nbsp; Search</sub>

</div>

## Download

| File | For |
|---|---|
| `topify-<version>-arm64-v8a.apk` | Nearly every phone from the last ten years. Pick this one if unsure |
| `topify-<version>-armeabi-v7a.apk` | Older 32-bit phones |
| `topify-<version>-x86_64.apk` | Emulators and Chromebooks |
| `topify-<version>-universal.apk` | Any of the above, at about twice the size |

All four are on the [releases page](https://github.com/kreskon/Topify-Android/releases/latest). Topify needs
Android 8.0 or newer. Android asks once for permission to install apps from your browser or file manager;
after that Topify updates itself. A banner, and a notification if you want one, says when a new version is
out, and **Update** downloads and installs it. Your library, downloads and sign-in stay. To get release
candidates a few days early, turn on **Beta versions** in **Settings ▸ About**. Releases are numbered by
[Semantic Versioning](docs/VERSIONING.md).

## Themes

Default, Lo-fi, Nocturne, City Pop, Vinyl, Ambient, Acoustic, AMOLED and Material You, each in light and
dark (AMOLED stays black). Material You takes its colors from your wallpaper. Pick one in
**Settings ▸ Appearance**, then change the accent, the corner roundness or the fonts on top of it; with
**Adapt colors to artwork** on, the playing cover tints the whole app. The interface fonts on offer all
cover Cyrillic: Onest (the default), Inter, Open Sans, Montserrat, Nunito, IBM Plex Sans, Roboto Condensed,
Exo 2 and JetBrains Mono.

The player comes in three styles, picked on the same page: Classic, Material 3 Expressive and Immersive
(Android 12+), the last two with animated album covers where a song has one.

## Lyrics

Eight sources are asked in order: Unison, LyricsPlus, [Lrc.Red](https://lrc.red), [LRCLIB](https://lrclib.net),
YouTube Music's own, then Netease, QQ Music and Kugou. Synced lyrics beat plain text, and matching goes by the
track's exact length, so the right cut of a song gets the right timing. Unison, LyricsPlus and Lrc.Red have
per-word timings, which is what lights a line up word by word as it's sung. Results are cached on the phone.
Reorder the sources or switch them off in **Settings ▸ Lyrics ▸ Lyrics sources**.

In the Classic player's lyrics page, the chip at the bottom names the source. Tap it to see every source's
answer for the song, pick one, search by title or nudge the timing; the pick sticks for that song.
**Settings ▸ Lyrics** also romanizes Japanese, Korean, Chinese, Hindi, Punjabi and the Cyrillic languages,
and shifts every line to make up for Bluetooth delay.

## Scrobbling & Discord

All three live in **Settings ▸ Integrations**.

- **Last.fm**: tap **Connect Last.fm** and approve Topify in your browser. Tracks scrobble at the halfway
  point or after four minutes, Last.fm's own rule, unless you move the sliders. A Now scrobbling card puts
  YouTube's title next to what Last.fm gets, and rules, ready-made or your own, clean titles up before
  they're sent.
- **ListenBrainz**: copy the user token from your [ListenBrainz settings](https://listenbrainz.org/settings/)
  and paste it in. The timing, the rules and the scrobble switch are the ones Last.fm uses.
- **Discord**: tap **Sign in with Discord** and approve in your browser. Topify only gets to set what you're
  listening to. The card at the top of the page is a live preview: tap any part of it to change what it
  shows. It goes away when you pause, unless you ask it to stay.

## Something not working?

If Device Link, Listen Together or anything else that goes through Topify's own servers stops working,
check [status.kreskon.com](https://status.kreskon.com/) first: it shows whether they are up. The same link
is in **Settings ▸ About ▸ Service status**. If everything there is green, open an issue.

## Build from source

Needs JDK 21 and the Android SDK with API level 37 (`compileSdk = 37`).

```bash
./gradlew :androidApp:assembleDebug
```

The APK lands in `androidApp/build/outputs/apk/debug/`. Last.fm needs your own API key from
[last.fm/api/account/create](https://www.last.fm/api/account/create) in `local.properties`
(`LASTFM_API_KEY=…` and `LASTFM_SECRET=…`); without it the rest builds and runs, with Last.fm hidden.
Release builds sign with your own key: point `topify.signing` in `local.properties` at a properties file
holding `storeFile`, `storePassword`, `keyAlias` and `keyPassword`. The version lives in
`gradle/libs.versions.toml`, see [docs/VERSIONING.md](docs/VERSIONING.md).

## Plans & community

[What is agreed on](https://github.com/kreskon/Topify-Android/issues?q=is%3Aopen+label%3Aaccepted) will be
built. Bugs and ideas go to [Issues](https://github.com/kreskon/Topify-Android/issues/new/choose); a thumbs
up on one that is already there counts. You get a comment when a release has what you reported.

Most strings are shared with Limusic: translate them on [its Weblate](https://hosted.weblate.org/projects/limusic/).

## How it works

- A Kotlin client, grown from SimpMusic's, speaks YouTube's InnerTube API. Streams resolve the way the
  desktop app does it: the web client with a PoToken first, then the VISIONOS and TVHTML5_SIMPLY clients
  when one fails.
- The PoToken comes from BotGuard, run in a hidden WebView. The signature cipher and the `n` parameter are
  solved on the phone in QuickJS, never on a third-party server.
- Audio plays through Media3 ExoPlayer with an on-disk cache, inside a foreground service whose media session
  drives the notification, the lock screen and Android Auto.
- The interface is Jetpack Compose. Your library, downloads and lyrics cache live in a Room database on the
  phone.

## License

[GPL-3.0](LICENSE). Topify for Android is based on [Limusic for Android](https://github.com/SimoHypers/limusic-android)
by SimoHypers and its contributors, itself a fork of [SimpMusic](https://github.com/maxrave-dev/SimpMusic) by
maxrave-dev and its contributors (both GPL-3.0). The PoToken minter is ported from
[NewPipe](https://github.com/TeamNewPipe/NewPipe). The fonts, the theme palettes and the other third-party
parts come from the projects listed in [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md).

Topify is not affiliated with, endorsed by, or associated with YouTube or Google. All trademarks belong to
their owners.
