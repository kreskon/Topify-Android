# Removed and changed features (vs. Limusic for Android 1.1.0-rc.7)

- Lyrics provider "Limusic" (the original author's lyrics service, `lyrics.limusic.app`; the rebrand had renamed it "Topify" in the source list): lyrics, hints and the background rechecks of a cached lyric. The other eight providers stay. A saved source order that names it drops it, and lyrics cached from it are deleted when the database opens, a hand-picked one too, so those songs ask the others.
- A music video's own word-synced lyric: only that service had one, so a video shows its song's lyrics moved onto its timing.
- Duet layout and background vocals in lyrics: only the removed service sent singer (`agent`) and background data, so no lyric has them now.
- Votes and reports on a lyric, and the anonymous contributor account they were sent from; its session is deleted at startup.
- The "Synced by" credit under a lyric, with its links to contributor profiles on the original author's website.
- Sync server: Topify runs its own relay at `wss://sync.topify.kreskon.com/ws` (the desktop repo's `crates/sync-server`) instead of the original author's `sync.limusic.app`. Listen Together and the device link both default to it; a custom server can still be set.
- Donation and community links: `.github/FUNDING.yml` and the Discord invite in the issue chooser.
- Discord Rich Presence: Topify's own Discord application and badge, the ones desktop uses.
- About: the author is Kreskon, with links to the website and the source; Limusic for Android by SimoHypers and SimpMusic by maxrave-dev are credited under "Based on" with links to their repositories, and their copyright notices stay on the credits screen.

# Kept on purpose

- The four lyrics columns the removed service used (`revision`, `origin`, `authors`, `topifyId`) stay in the `lyrics` table, unused: dropping them would fork the Room schema from upstream's and its migrations would stop applying.

# Upstream fixes

A fix that touches only something removed above is not applicable. The removed files, by their path upstream:

- The lyrics service: `core/service/lyricsService/src/commonMain/kotlin/com/simohypers/limusic/lyrics/LimusicLyrics.kt`, `core/service/lyricsService/src/commonTest/kotlin/com/simohypers/limusic/lyrics/LimusicLyricsTest.kt`, `core/domain/src/commonMain/kotlin/com/simohypers/limusic/domain/data/model/lyrics/LimusicRating.kt`, `core/domain/src/commonMain/kotlin/com/simohypers/limusic/domain/data/model/lyrics/LyricsRecheck.kt`, `core/domain/src/commonTest/kotlin/com/simohypers/limusic/domain/data/model/lyrics/LyricsRecheckTest.kt`.
- `.github/FUNDING.yml`.

`scripts/rebrand.pl` runs over every file an upstream fix touches and turns "Limusic" into "Topify". What has to keep the original name sits in files upstream doesn't have: the credits in `utils/TopifyCredits.kt`, the removed features' original ids in `data/RemovedFeatures.kt`. Keep such text out of `strings.xml` and out of any file that came from upstream. The one exception the script knows: upstream's `SettingScreen.kt` and `CreditScreen.kt` refer to the credits as `TopifyCredits.LIMUSIC*`, and the script leaves those names alone.
