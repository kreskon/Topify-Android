# Versioning

Topify for Android follows [Semantic Versioning 2.0.0](https://semver.org): `MAJOR.MINOR.PATCH`, tagged `vMAJOR.MINOR.PATCH`. It started over at `0.1.0` when it was taken from Limusic for Android 1.1.0-rc.7; its numbers have nothing to do with upstream's.

## Which number goes up

Since `1.0.0` (December 2026), the usual rules:

| What the release brings | Bump | Example |
|---|---|---|
| Bug fixes only (`fix:`, `perf:`, ported upstream fixes) | PATCH | 1.0.0 → 1.0.1 |
| Anything new: a feature, a setting, a new look or theme (`feat:`) | MINOR | 1.0.1 → 1.1.0 |
| Something that breaks what users had (`feat!:`, a removed feature, settings that do not carry over) | MAJOR, said loudly in the notes | 1.1.0 → 2.0.0 |

Before `1.0.0`, in initial development, a breaking change bumped MINOR instead. `1.0.0` came once
Topify was in everyday use and every upgrade had to keep what users had: their library, settings
and linked devices.

Rules that always hold:

- A bump resets everything to its right: 1.2.3 → 1.3.0, never 1.3.3.
- A published version is never reused or moved. A broken release is fixed by the next one.
- The version only goes up: `scripts/release.sh` refuses one that is not above the newest published release, because installed apps are never offered a lower one, and Android refuses to install a lower `versionCode` over a higher one.
- The commit types decide the bump: the highest one since the last release wins (`feat` over `fix`).

## Release candidates

A version with a suffix is a pre-release: `0.3.0-rc.1`, `0.3.0-rc.2`, then `0.3.0`. Only the form `X.Y.Z-rc.N` is allowed, because the `versionCode` is built from it. An RC is published as a prerelease, never Latest, and the in-app updater offers it only with Settings > About > Beta versions turned on (on by default for an install that is itself an RC). An RC is cut from `dev` with a `chore: release X.Y.Z-rc.N` commit there; the release that follows is cut from `master` once `dev` is merged in. Ported upstream fixes reach the beta channel first.

## Where the version lives

One place: `version-name` in `gradle/libs.versions.toml`. The app's `versionName` and the version it reports (BuildKonfig) are read from it, and the `versionCode` is computed from it by `versionCodeOf` in `androidApp/build.gradle.kts`, so the two can never disagree:

```
versionCode = MAJOR * 1000000 + MINOR * 10000 + PATCH * 100 + (N for X.Y.Z-rc.N, 99 for a release)
```

| version-name | versionCode |
|---|---|
| 0.1.0-rc.1 | 10001 |
| 0.1.0-rc.2 | 10002 |
| 0.1.0 | 10099 |
| 0.1.1 | 10199 |
| 0.2.0 | 20099 |
| 1.0.0 | 1000099 |

Every RC ranks below its release and above the release before it, so Android takes each one as an update. MINOR and PATCH stay below 100 and N below 99; the build fails past that.

The release commit is `chore: release X.Y.Z` on `master`; `dev` gets it by merging `master` back. `scripts/release.sh` then publishes the tag from `origin/master` and dispatches `.github/workflows/android-release.yml`, which refuses to build a tag that is not `v` + `version-name`.
