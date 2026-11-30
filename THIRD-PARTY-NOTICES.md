# Third-party notices

Topify for Android itself is GPL-3.0 ([LICENSE](LICENSE)). This file covers what the app bundles or
ports from other projects, apart from the libraries Gradle pulls in: the fonts, the theme palettes
and a few pieces of code.

# Third-party notices: fonts and colour themes

## Fonts

- The interface fonts bundled with the app: Onest, Inter, Open Sans, Montserrat, Nunito, IBM Plex
  Sans, Roboto Condensed, Exo 2, JetBrains Mono, Google Sans and Syne. Each is under the
  [SIL Open Font License 1.1](https://openfontlicense.org), © its authors as named below and in the
  font files. Every font's licence text ships inside the app with it, in
  `composeApp/src/commonMain/composeResources/files/fonts/`.
- Onest, Inter, Open Sans, Nunito, IBM Plex Sans, Roboto Condensed, Exo 2, JetBrains Mono and Syne
  are the variable fonts from the [Google Fonts repository](https://github.com/google/fonts)
  (`ofl/`, commit `3be84ecb`), unmodified; only the files are renamed. Montserrat and Google Sans are
  the files Limusic for Android bundles, cut down from the Google Fonts ones: fewer glyphs, and
  Google Sans keeps only its weight axis.
- Google Sans is the Material You theme's own face and Syne is the wordmark's; neither is offered
  as an interface font. "Google" and "Google Sans" are trademarks of Google LLC; the name only
  identifies the font here and implies no affiliation with or sponsorship by Google.

| Font | File | Copyright |
|---|---|---|
| Onest | `onest.ttf` | Copyright 2021 The Onest Project Authors (https://github.com/googlefonts/onest) |
| Inter | `inter.ttf` | Copyright 2020 The Inter Project Authors (https://github.com/rsms/inter) |
| Open Sans | `open_sans.ttf` | Copyright 2020 The Open Sans Project Authors (https://github.com/googlefonts/opensans) |
| Montserrat | `montserrat.ttf` | Copyright 2024 The Montserrat.Git Project Authors (https://github.com/JulietaUla/Montserrat.git) |
| Nunito | `nunito.ttf` | Copyright 2014 The Nunito Project Authors (https://github.com/googlefonts/nunito) |
| IBM Plex Sans | `ibm_plex_sans.ttf` | Copyright © 2017 IBM Corp. with Reserved Font Name "Plex" |
| Roboto Condensed | `roboto_condensed.ttf` | Copyright 2011 The Roboto Project Authors (https://github.com/googlefonts/roboto-classic) |
| Exo 2 | `exo_2.ttf` | Copyright 2013 The Exo 2 Project Authors (https://github.com/googlefonts/Exo-2.0) |
| JetBrains Mono | `jetbrains_mono.ttf` | Copyright 2020 The JetBrains Mono Project Authors (https://github.com/JetBrains/JetBrainsMono) |
| Google Sans | `google_sans.ttf` | Copyright 2025 The Google Sans Project Authors (https://github.com/googlefonts/googlesans) |
| Syne | `syne.ttf` | Copyright 2017 The Syne Project Authors (https://gitlab.com/bonjour-monde/fonderie/syne-typeface) |

- Roboto Condensed's font file still names the Apache License 2.0 in its own metadata, the licence
  Roboto was first published under. Google Fonts now distributes it under the OFL, with the
  copyright line above.

## Colour themes

- The Lo-fi, Nocturne, City Pop, Vinyl, Ambient and Acoustic themes take their colours from open
  palettes, the same ones as in desktop Topify. Some in-between shades are mixed from them, and some
  accent and text colours are darkened in light mode for contrast
  (`composeApp/src/commonMain/kotlin/com/kreskon/topify/ui/theme/Color.kt`).
  - Lo-fi: [Catppuccin](https://github.com/catppuccin/catppuccin) Latte and Mocha, MIT.
  - Nocturne: [Dracula](https://github.com/dracula/dracula-theme) and its light Alucard, MIT.
  - City Pop: [Tokyo Night](https://github.com/enkia/tokyo-night-vscode-theme), MIT; the light
    variant from the Day style of [tokyonight.nvim](https://github.com/folke/tokyonight.nvim), Apache-2.0.
  - Vinyl: [Gruvbox](https://github.com/morhetz/gruvbox), MIT/X11.
  - Ambient: [Nord](https://github.com/nordtheme/nord), MIT.
  - Acoustic: [Everforest](https://github.com/sainnhe/everforest), MIT.

# Third-party notices: code

Each of these is also credited in the header of the file it names.

## Capturable

- `composeApp/src/commonMain/kotlin/com/kreskon/topify/ui/component/capture/Capturable.kt` is ported
  from [Capturable](https://github.com/PatilShreyas/Capturable) 3.0.1, under the MIT License.
- Its LICENSE, verbatim:

```text
MIT License

Copyright (c) 2022 Shreyas Patil

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

## ytmusicapi

- `core/data/src/commonMain/kotlin/com/kreskon/topify/data/parser/SongRunParser.kt` is ported from
  parts of [ytmusicapi](https://github.com/sigma67/ytmusicapi) (`parsers/songs.py` and
  `parsers/playlists.py`), under the MIT License: the text above, with the copyright line
  "Copyright (c) 2026 sigma67".

## Auxio

- `core/media/media3/src/main/java/com/kreskon/topify/media3/utils/BetterShuffleOrder.kt` is part of
  [Auxio](https://github.com/OxygenCobalt/Auxio), Copyright (c) 2017 Auxio Project, under the GNU
  General Public License, version 3 or later.

## Metrolist

- Listen Together's message model and server clock
  (`core/service/listenTogether/src/commonMain/kotlin/com/kreskon/topify/listentogether/Protocol.kt`
  and `ServerClock.kt`) are ported from [Metrolist](https://github.com/MetrolistGroup/Metrolist),
  Metrolist Project (C) 2026, under GPL-3.0.

## NewPipe

- `core/service/kotlinYtmusicScraper/src/androidMain/kotlin/com/kreskon/topify/kotlinytmusicscraper/extractor/WebPoTokenMinter.kt`
  and the `po_token.html` it loads are a port of
  [NewPipe](https://github.com/TeamNewPipe/NewPipe)'s `PoTokenWebView` and `po_token.html`,
  TeamNewPipe, under GPL-3.0.

## Android Open Source Project

- `androidApp/src/main/res/xml/allowed_media_browser_callers.xml`: Copyright (C) 2018 The Android
  Open Source Project, under the Apache License 2.0.
- The edge scroll while dragging a row
  (`composeApp/src/commonMain/kotlin/com/kreskon/topify/ui/component/RememberDragDropState.kt`)
  follows `ItemTouchHelper` from androidx.recyclerview, under the Apache License 2.0.

# Third-party notices: icons

## Lucide (one icon)

- The Library tab's icon (`composeApp/src/commonMain/kotlin/com/kreskon/topify/ui/icon/LibraryBig.kt`) and the
  Library launcher shortcut's icon (`androidApp/src/main/res/drawable/library_big_24.xml`) are Lucide's
  `library-big` (https://lucide.dev/icons/library-big), path data from `@lucide/svelte` 1.83.0, under the ISC License:

```
ISC License

Copyright (c) 2026 Lucide Icons and Contributors

Permission to use, copy, modify, and/or distribute this software for any
purpose with or without fee is hereby granted, provided that the above
copyright notice and this permission notice appear in all copies.

THE SOFTWARE IS PROVIDED "AS IS" AND THE AUTHOR DISCLAIMS ALL WARRANTIES
WITH REGARD TO THIS SOFTWARE INCLUDING ALL IMPLIED WARRANTIES OF
MERCHANTABILITY AND FITNESS. IN NO EVENT SHALL THE AUTHOR BE LIABLE FOR
ANY SPECIAL, DIRECT, INDIRECT, OR CONSEQUENTIAL DAMAGES OR ANY DAMAGES
WHATSOEVER RESULTING FROM LOSS OF USE, DATA OR PROFITS, WHETHER IN AN
ACTION OF CONTRACT, NEGLIGENCE OR OTHER TORTIOUS ACTION, ARISING OUT OF
OR IN CONNECTION WITH THE USE OR PERFORMANCE OF THIS SOFTWARE.
```
