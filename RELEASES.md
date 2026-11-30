# Releases

How a version gets out, in short (the rules are in [docs/VERSIONING.md](docs/VERSIONING.md)):

1. Fixes and features land on `dev`. Upstream Limusic fixes arrive there too, through the upstream
   sync's pull requests.
2. A release candidate, `X.Y.Z-rc.N`, is cut from `dev` with `scripts/release.sh`. It is a GitHub
   prerelease, so only phones with **Settings ▸ About ▸ Beta versions** turned on are offered it.
3. Once the RCs hold up on real phones, `dev` is merged into `master` and `X.Y.Z` is released from
   there for everyone.

## Status

Updated 2026-11-30.

- [x] Repository created and pushed (`master` and `dev`), signing key, Last.fm keys and the
      certificate digest set as secrets and variables.
- [x] GitHub registered the workflows (it took about 40 minutes after the repository was created).
- [x] The upstream sync brought Limusic's newest fix into `dev` (#2): bf87c76 "place the next track
      again when crossfade turns on or off mid-song".
- [x] **0.1.0-rc.1**, the first beta for phones: APKs for arm64-v8a, armeabi-v7a, x86_64 and universal.
- [ ] On a phone: install, sign in, Discord sign-in, Last.fm, lyrics, downloads, the in-app updater.
- [ ] **0.1.0** for everyone.

## Published

| Version | Date | Channel | Notes |
|---|---|---|---|
| [0.1.0-rc.1](https://github.com/kreskon/Topify-Android/releases/tag/v0.1.0-rc.1) | 2026-11-30 | beta | The first build: Limusic for Android 1.1.0-rc.7 as Topify, plus Limusic's crossfade fix bf87c76 |
