# Removed and changed features (vs. Limusic for Android 1.1.0-rc.7)

- Lyrics provider "Limusic" (the original author's lyrics service, `lyrics.limusic.app`; the rebrand had renamed it "Topify" in the source list): lyrics, hints and the background rechecks of a cached lyric. The other eight providers stay. A saved source order that names it drops it, and lyrics cached from it are deleted when the database opens, a hand-picked one too, so those songs ask the others.
- A music video's own word-synced lyric: only that service had one, so a video shows its song's lyrics moved onto its timing.
- Duet layout and background vocals in lyrics: only the removed service sent singer (`agent`) and background data, so no lyric has them now.
- Votes and reports on a lyric, and the anonymous contributor account they were sent from; its session is deleted at startup.
- The "Synced by" credit under a lyric, with its links to contributor profiles on the original author's website.
- Device link ("Play anywhere", pairing with the original author's desktop app over their sync server): the Devices page in Settings; a saved pairing is deleted at startup.
- The phone as a remote for the computer: the mini player, the full player, the queue, the notification, the lock screen and headset buttons showing and controlling the computer's playback while it plays.
- Continue here, both ways: moving what plays from the computer to this phone, or from here to the computer.
- The linked devices in the audio output sheet.
- Listen Together: off until a Topify server exists (`Features.LISTEN_TOGETHER`). Its button on Home, in Library and in the Immersive player is hidden, a `topify://listen` link is not supported, and there is no default server.
- Donation and community links: `.github/FUNDING.yml` and the Discord invite in the issue chooser.
- Discord Rich Presence: Topify's own Discord application and badge, the ones desktop uses.
- About: the author is Kreskon, with links to the website and the source; Limusic for Android by SimoHypers and SimpMusic by maxrave-dev are credited under "Based on" with links to their repositories, and their copyright notices stay on the credits screen.

# Kept on purpose

- The four lyrics columns the removed service used (`revision`, `origin`, `authors`, `topifyId`) stay in the `lyrics` table, unused: dropping them would fork the Room schema from upstream's and its migrations would stop applying.
- `LinkAwareMediaPlayerHandler` keeps its name and file though the device link is gone: it still carries the rules for a Listen Together guest, and upstream's fixes to them land in that file.
- Listen Together's code, its strings and the camera permission its QR scanner asks for.

# Upstream fixes

A fix that touches only something removed above is not applicable. The removed files, by their path upstream:

- The lyrics service: `core/service/lyricsService/src/commonMain/kotlin/com/simohypers/limusic/lyrics/LimusicLyrics.kt`, `core/service/lyricsService/src/commonTest/kotlin/com/simohypers/limusic/lyrics/LimusicLyricsTest.kt`, `core/domain/src/commonMain/kotlin/com/simohypers/limusic/domain/data/model/lyrics/LimusicRating.kt`, `core/domain/src/commonMain/kotlin/com/simohypers/limusic/domain/data/model/lyrics/LyricsRecheck.kt`, `core/domain/src/commonTest/kotlin/com/simohypers/limusic/domain/data/model/lyrics/LyricsRecheckTest.kt`.
- Device link: `core/service/listenTogether/src/commonMain/kotlin/com/simohypers/limusic/listentogether/DeviceLinkSession.kt`, `core/service/listenTogether/src/commonTest/kotlin/com/simohypers/limusic/listentogether/DeviceLinkSessionTest.kt`, `core/data/src/commonMain/kotlin/com/simohypers/limusic/data/listentogether/DeviceLinkBridge.kt`, `core/data/src/commonMain/kotlin/com/simohypers/limusic/data/listentogether/DeviceLinkRepositoryImpl.kt`, `core/data/src/commonTest/kotlin/com/simohypers/limusic/data/listentogether/PlayableStartTest.kt`, `core/domain/src/commonMain/kotlin/com/simohypers/limusic/domain/data/model/listentogether/DeviceLink.kt`, `core/domain/src/commonMain/kotlin/com/simohypers/limusic/domain/repository/DeviceLinkRepository.kt`, `core/media/media3/src/main/java/com/simohypers/limusic/media3/service/LinkSessionPlayer.kt`, `composeApp/src/commonMain/kotlin/com/simohypers/limusic/viewModel/DeviceLinkViewModel.kt`, `composeApp/src/commonMain/kotlin/com/simohypers/limusic/ui/screen/home/DevicesSettingsScreen.kt`, `composeApp/src/commonMain/kotlin/com/simohypers/limusic/ui/navigation/destination/home/DevicesSettingsDestination.kt`, `composeApp/src/commonMain/kotlin/com/simohypers/limusic/ui/component/PlayingOn.kt`.
- `.github/FUNDING.yml`.

`DevicesSettingsScreen.kt` also held three small composables Listen Together's page uses (`SettingCard`, `HeaderIcon`, `SettingLabel`). Topify keeps them in `ui/screen/home/SettingCards.kt`, so an upstream fix to one of them has to be ported there by hand.

`scripts/rebrand.pl` runs over every file an upstream fix touches and turns "Limusic" into "Topify". What has to keep the original name sits in files upstream doesn't have: the credits in `utils/TopifyCredits.kt`, the removed features' original ids in `data/RemovedFeatures.kt`. Keep such text out of `strings.xml` and out of any file that came from upstream. The one exception the script knows: upstream's `SettingScreen.kt` and `CreditScreen.kt` refer to the credits as `TopifyCredits.LIMUSIC*`, and the script leaves those names alone.
