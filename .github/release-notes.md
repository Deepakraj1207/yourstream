## What's new in 0.15.1 (Windows)

- **The player stays when you press the Windows key.** Fullscreen is now a borderless window over
  the screen, like browsers and VLC use: the Windows key, Alt+Tab or a notification no longer
  minimise or close the movie.
- **The window keeps its size.** Closing a video or leaving fullscreen no longer shrinks a
  maximised window; its size and maximised state are also remembered between launches.
- **Add-ons show their real names** ("Cinemeta", "Torrentio") on streams, in search and in the
  player, instead of their web address.
- **Choose your navigation** in Settings → Appearance: Top bar (the new default), Floating
  sidebar, Sidebar with names, or Bottom dock.

## YourStream: first release

Your Telegram videos and the files on your device, as one private movie and series library, for
**Android** (phones, tablets, Android TV) and **Windows**. Videos stream straight from Telegram while
they download; nothing is uploaded, no analytics, no ads.

### Download
- **Android 8.0+:** `YourStream-…-arm64-v8a.apk` for almost every recent phone,
  `…-armeabi-v7a.apk` for older phones and many TV boxes, `…-universal.apk` if unsure.
- **Windows 10 / 11:** `YourStream-…-windows-x64.msi` (no administrator rights needed; VLC is inside).
  If SmartScreen warns, choose *More info → Run anyway*: the installer is not code-signed.
- Both apps update themselves from this page, checking every download against `SHA256SUMS.txt`
  / `SHA256SUMS-windows.txt`.

### What it does
- **Your Telegram library:** sign in with your own account (code or QR), pick the channels and
  groups that hold your videos, and they become movies and series with seasons, episodes and
  every version of a title (4K first). Fast indexing, even for channels with 100,000+ files.
- **Posters and title pages** from TMDB or Cinemeta: artwork, plot, ratings, cast, episodes.
- **Streaming while downloading:** play and seek anywhere at once; 4K, HEVC and HDR where the device
  can decode them; movies split into pieces (`.mkv.001`, `.002`…) play as one (Android).
- **Audio and subtitle tracks** by language, remembered; background play, picture-in-picture,
  next episode, offline downloads (Android).
- **Stremio / Nuvio add-ons** for catalogs and streams, with your Telegram files listed first.
- **Data saver:** plays the smallest version of a title, downloads only ~45 s ahead, fetches nothing
  in advance and keeps 500 MB of streamed video (Android: off / on mobile data / always).
- **Clear cache:** one button frees streamed videos, posters and other caches; your library,
  history, settings and sign-in are kept.
- **Windows app:** a desktop layout with a sidebar, a Home carousel and rows, Search across Telegram
  and add-ons, a full player with a keyboard shortcut for every option (Space, ←/→, F, A, S, ?…).
- **Manga** or **Classic** style, dark or light; Android TV layouts with remote control.

Plays files you already have access to; hosts no content.
