# Changelog

All notable changes to ZetaCard are documented in this file. The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and versions follow `version.properties`.

## [Unreleased]

## [1.7.1-next] - ZetaCardNext

Merges ZetaCard 1.7 by hxfuxyy into ZetaCardNext.

### Added

- Everything from ZetaCard 1.7 (see below): its Wallet 26.48 artwork fix replaces the one from 1.6.2-next, and cards removed from Google Wallet are hidden from the list.
- Japanese transit cards keep their custom artwork and **Tile color** from 1.6.2-next. Transit cards are registered again every time Wallet shows them, so they are never hidden as removed cards, and a hidden transit card keeps its tile color.

### Changed

- The card list Wallet shares with the app follows ZetaCard 1.7 (fourth column: when the card was last seen) and stores the transit tile color in a fifth column. Lists written by 1.6.2-next, which kept the color in the fourth column, are still read.
- The saved hook map format moved to `v5`, so Wallet is rescanned once after updating.

### Removed

- The **force big-card home** toggle. Since Google Wallet 26.48 the card carousel shows on every device, including Japanese FeliCa phones, so the toggle no longer did anything.

## [1.7]

### Fixed

- Designs are applied again after the Google Wallet updates of December 2026 (Wallet 26.48 and newer). Wallet now wraps the card artwork address in an extra model layer, so the card scan found no supported layout and only cached images were ever replaced. The scan now follows that layer, reads the artwork address from whichever field holds it and hooks every artwork variant of the card. The fix takes effect the first time Wallet starts after updating ZetaCard.

### Changed

- The card list shows only the cards that are in Google Wallet right now. Pull to refresh (and one automatic check after this update) briefly opens Wallet, and cards it no longer shows are hidden. Their designs, names and captions are kept, so a card that comes back appears with its design. Backups still include every design.
- Pull to refresh always rescans Wallet, so removed cards disappear and new ones appear in a single step.
- View logs shows how many known cards are no longer in Wallet and marks each of them.

## [1.6.2-next] - ZetaCardNext

### Added

- Japanese transit cards (Suica, PASMO) can now get custom artwork. In Google Wallet 26.48 their artwork is a drawable bundled with Wallet (`suica_card_art`, `pasmo_card_art`) instead of an image URL. The module now finds Wallet's resource artwork model, registers any `*_card_art` drawable as a card under a stable `android.resource://` source, saves its original artwork as the preview and replaces it when Wallet draws it.
- Transit cards get a **Tile color** button next to **Choose design**. It opens a color picker with the tile's original color, 16 preset colors and a hex field, and shows a preview of the tile. The chosen color replaces the background of the card's tile on the Wallet home screen, and the tile's bottom gradient follows it. The module finds Wallet's color model and the tile classes from the card state, records each transit tile's original color in the card list it shares with the app, and swaps the tile's background color when Wallet builds the tile. Tile colors are synced through LSPosed and included in backups (an optional fourth column; older backups still restore).

### Fixed

- Custom artwork did not appear in Google Wallet 26.48.1036750752. Wallet added an abstract class between the card image model and the URL image model, so the scan only accepted direct subclasses and reported `Compose card structure not resolved (NOT_FOUND)`. The scan now accepts URL models anywhere below the image model. The saved hook map format moved to `v4` (it now also stores the tile color classes), so Wallet is rescanned once after updating.

### Changed

- Google Wallet 26.48.1036750752 removed flag `45777533` and no longer switches the home screen on FeliCa devices, so the card carousel shows on every device. The **force big-card home** toggle installs no hook on this version and logs that the override is not needed, instead of reporting the version as unsupported.

## [1.6.1-next] - ZetaCardNext

Merges ZetaCard 1.6 by hxfuxyy into ZetaCardNext.

### Added

- Everything from ZetaCard 1.6 (see below): Zeta designs, card names, backups, 18 languages and the redesigned app.

### Changed

- The **force big-card home** menu item and its messages are translated into all 18 languages.
- The About screen states that ZetaCardNext is an unofficial modified version, and its release and issue links point to ZetaCardNext.

## [1.6]

### Added

- Six built-in Zeta designs (Violet, Midnight, Aurora, Ocean, Holo, Pearl) that fit the card exactly and apply with one tap.
- Backup and restore of all designs, card names and caption settings in a single ZIP file. Restoring validates every entry before anything changes.
- Optional card name on the design, drawn in the top corner so it never covers the Zeta wordmark. The module inside Wallet and the app preview draw it with the same code, and turning it off keeps the original image untouched.
- Brightness and shade controls in the photo editor, saved exactly as previewed.
- 18 languages: English, Ukrainian, Russian, Spanish, Portuguese (Brazil), French, German, Italian, Polish, Turkish, Vietnamese, Indonesian, Japanese, Korean, Chinese (Simplified and Traditional), Hindi and Arabic, with right-to-left layout for Arabic.
- In-app language picker under **⋮ → Language**. On Android 13 and newer the choice also appears in the system's per-app language settings.
- Automatic card scan: when no cards are known yet (at most every six hours) or when pull to refresh finds nothing new, ZetaCard opens Google Wallet for a moment, waits until the cards are rendered and returns on its own. The scan uses a single root call, so root managers that show a toast per request stay quiet.
- New About screen with the animated Zeta card, version, author and quick links to the source code, releases, issue reporting and the license.
- Version badge next to the app name.
- Haptic feedback for taps, the preview switch, caption toggles, pull to refresh and for successful or failed actions. It follows the system touch feedback setting.
- Detailed diagnostics in **View logs** and the exported file: device and firmware, root manager, LSPosed framework and API, whether Wallet is in the module scope, Wallet version, per-card status and the Wallet hook cache.
- Crashes are recorded in the log with a readable stack trace, and logs are kept across app restarts.
- Setup guidance for root managers that unmount modules for Google Wallet.
- Publishing to the Xposed Modules Repository: stable releases and the module page are kept in sync automatically.

### Changed

- Redesigned card editor: one large preview with an animated Original / Your design switch and a design picker sheet.
- Smoother animations throughout: staggered entrances, press feedback, animated status chips and counters, and a cross-fade from setup to the card list.
- Setup can no longer be skipped. Continue unlocks once root is granted, the LSPosed module is active and Google Wallet is in the module scope; the status updates live.
- Pull to refresh scans Google Wallet when no new cards are found and always reports the result.
- Messages appear as short Android toasts.
- The default card name and all messages follow the app language.
- New launcher icon based on the card-shaped Zeta logo, with a themed icon on Android 13 and newer.

### Fixed

- After the LSPosed service connected late, cards kept showing "waiting for LSPosed" until the app was reopened.
- Inside Wallet, a design that could not be read once stayed on the original artwork until Wallet restarted; it is now retried after a short pause.
- Ripple effects on rounded previews spilled outside the corners.

### Upgrade notes

- **From 1.5:** install 1.6 over the existing app. Your designs and settings are kept.
- **From 1.4 or older:** install 1.6 next to the old app and open it once with root; your designs are copied automatically. Then uninstall the old app and enable the new module in LSPosed.
- After installing, force stop Google Wallet and open it again.

## [1.5.2-next] - ZetaCardNext

### Fixed

- **強制大卡片首頁** stopped working after Google Wallet updated to 26.44.1009480308, because the override only applied to the Wallet version it was verified on. Wallet 26.44 removed flag `45805255` (now always on), so on this version the override forces only flag `45777533`.

## [1.5.1-next] - ZetaCardNext

Unofficial modified version based on ZetaCard 1.5 by hxfuxyy.

### Fixed

- Cards were never discovered on Google Wallet 26.43.1009867093, so the app kept showing *No cards found yet*. Discovery now hooks every constructor of the card state class and reads the artwork after construction.

### Added

- A **強制大卡片首頁** (force big-card home) toggle in the ⋮ menu. It shows the large card carousel home screen on Osaifu-Keitai / Japanese devices, where Wallet otherwise shows a compact list. It is off by default and applies after Wallet restarts.
- The About dialog states that this is a modified version based on ZetaCard by hxfuxyy.

### Removed

- The workflow that published releases to the Xposed Modules Repository under the original module name.

## [1.5]

### Fixed

- Google Wallet could hang on its splash screen and fail to open while the module searched for artwork hooks. The search now runs in the background with a time limit, uses indexed lookups instead of a nested brute-force match, and records unsupported Wallet versions instead of rescanning on every launch.
- Large photos (up to 6000 px) were decoded at full size and could run out of memory. Images are now down-sampled to at most 3000 px before editing.
- Photos taken with the camera could appear rotated. Images are now decoded with `ImageDecoder`, which applies EXIF orientation.
- Root commands could block indefinitely when a command wrote to standard error. Commands now have timeouts and discard standard error.
- The welcome screen could be drawn under the status and navigation bars on Android 15, and status bar icons could be unreadable in light mode. The app now enables edge-to-edge with a day/night window theme.
- After a Wallet update, custom artwork for already known cards could be missing until the second launch. The module now preloads known cards from its saved card list.
- The saved card list inside Wallet only kept cards seen in the current session; previously discovered cards are now preserved.
- The crop editor opened below the zoom needed to fill the frame, so **Apply crop** stayed disabled until the photo was zoomed, and pinching out could disable it again. The editor now starts filled and never zooms out past the card frame.
- Artwork sync could corrupt the shared file when the app synced on startup while a new design was being saved. Syncs are now serialized, and unchanged artwork is no longer copied again on every app start.
- Inside Wallet, a missing or unreadable artwork file was reopened and decoded on every frame. Failures are now remembered per artwork revision.
- Two Wallet threads could write the saved card list at the same time.
- Reopening ZetaCard while a slow card import was still running could freeze the app on start.
- Pull-to-refresh did nothing visible while an automatic import was already running.
- A malformed character reference in the old app's preferences could stop the migration from ever completing.
- Migration from the old app could be marked finished even when a design failed to copy or its data could not be read. Each design now has its own result, migration only completes when every design is present, and the app asks you to keep the old version until then.
- The saved hook map stored only the renderer name and parameter count, so a different overload could be hooked on the next launch. The cache now stores the full signature (format v2; older caches trigger one rescan).
- When several card state wrappers or renderer overloads scored equally, only the first was hooked. All equally scored layouts in the same renderer class are now hooked.
- Root command timeouts did not apply while a command kept its output open, so a stuck command could block for much longer than allowed.
- The 45-second Wallet scan budget did not include loading Wallet's classes. It now covers the whole scan, and an unfinished scan is never cached.
- Writing the card list, encoding original-artwork previews and the first artwork decode happened on Wallet's UI path. They now run on a background thread, and known artwork is preloaded at start.
- The card status said "Custom artwork active" even when the design had not reached the LSPosed module. Cards now show whether a change is applied or still waiting for LSPosed.
- Root access used the primary user's storage paths. Wallet and old-app data are now located for the current user, and only that user's Wallet is restarted.
- Missing artwork previews were downloaded again on every return to the app, which could stall refreshes when offline. Failed previews are retried only on pull-to-refresh or the next app start.

### Changed

- The package name is now `io.github.hxfuxyy.zetacard`, matching the requirements of the Xposed Modules Repository. On first launch with root, designs and card names are copied from the old `dev.zxcwsurx.zetacard` app, and a reminder is shown until the old app is uninstalled.
- The manager app was split into separate UI, view model, data, image, root, logging and Wallet layers, using coroutines instead of manual threads.
- The repeated "ZetaCard · version" footer was removed. The rounded overflow menu holds the logs and an About dialog with the version and source link.
- New app icon based on the card-shaped logo, with a matching monochrome layer for themed icons on Android 13 and newer.
- The welcome screen opens with a new card-shaped logo in your theme colors, and lists both setup steps in one aligned panel with a clear status for each.
- Cards show a status chip, Change and Restore actions side by side, and a confirmation before restoring the original artwork.
- Artwork previews are decoded at display size instead of full resolution.
- Diagnostic logs redact URLs, email addresses, private storage paths and long digit sequences.
- The version is defined once in `version.properties`; the duplicated `version` entry was removed from `module.prop`.
- Production releases are built from the release variant, signed with a permanent key and published with SHA-256 checksums. Preview builds are uploaded as CI artifacts instead of public releases.

### Added

- Unit tests for crop geometry, image sampling, card IDs, card registry parsing, artwork URL validation, log redaction, hook discovery and module metadata.
- CI, release and CodeQL workflows, Dependabot, ktlint, and project documentation.
- A separate, re-runnable workflow publishes an existing release to the Xposed Modules Repository.

### Upgrade notes

- 1.5 installs next to the old app because the package name changed. Open it once with root to copy your designs, uninstall the old app, then enable the new module in LSPosed for Google Wallet.

## [1.4]

Releases up to and including 1.4 were published as debug-signed APKs by the previous workflow. See [GitHub Releases](https://github.com/hxfuxyy/ZetaCard/releases) for their notes.

[Unreleased]: https://github.com/hxfuxyy/ZetaCard/compare/v1.6...HEAD
[1.6]: https://github.com/hxfuxyy/ZetaCard/compare/v1.5...v1.6
[1.5]: https://github.com/hxfuxyy/ZetaCard/compare/v1.4...v1.5
[1.4]: https://github.com/hxfuxyy/ZetaCard/releases/tag/v1.4
