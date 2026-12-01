# Changes from Olauncher

MinLauncher is an independent fork of
[Olauncher](https://github.com/tanujnotes/Olauncher), forked at upstream commit
[`1d438f8`](https://github.com/tanujnotes/Olauncher/commit/1d438f8)
(`v6.9.1`, version code 112). It is not affiliated with, endorsed by, or supported
by the original author. Report issues for this fork to this repository, not upstream.

## Identity and platform

- Uses the name **MinLauncher** and application ID `io.github.ouj4k2q5.minlauncher`.
- Restarts release versioning at `0.0.1` instead of continuing upstream version code 112.
- Requires Android 11 (API 30) or later, allowing obsolete version-specific code paths
  and legacy device-admin screen locking to be removed.

## Product and privacy changes

- Removes promotional UI, timed review/share/wallpaper prompts, seasonal dialogs, and
  outbound promotional or support links.
- Removes the remote daily-photo wallpaper, WorkManager dependency, and `INTERNET`
  permission. The local solid-colour wallpaper is now drawn as an in-app backdrop
  instead of overwriting the system wallpaper, so toggling it is fully reversible
  and the `SET_WALLPAPER` permission is gone. The lock screen wallpaper is never touched.
- Removes unused dependencies and resources, and explicitly declares the
  coroutine, lifecycle, and Compose dependencies used by the app.
- Rebuilds all three screens — home, app drawer, and settings — with Jetpack
  Compose (Material 3 Expressive via a shared `MinLauncherTheme`), replacing
  upstream's View-based UI. The old swipe-listener classes are gone; their
  gesture contracts live on inside the Compose home screen. Navigation runs on
  Navigation 3 (`ui/AppRoot.kt`), with each screen a `NavDisplay` entry; no
  fragments or ViewBinding remain.
- The Compose screens take their colors and typography from the Material 3
  color scheme and type scale (`surfaceContainer*` surfaces, Roboto
  `headlineMedium`/`bodyLarge`/`displayLarge` text) instead of upstream's
  translucent black/white XML palette with text shadows. The solid wallpaper
  paints `colorScheme.surfaceContainer`, so the home screen matches the
  drawer and settings instead of pure white/black; the one surviving XML attr
  (`primaryColor`) serves theme-drift detection, and everything else
  (styleables, translucent color variants, density-bucketed text dimens, the
  bold-font overlay) is gone.
- Removes the bold font setting. Material 3's Roboto at the standard weights
  replaces the old sans-serif-light + optional sans-serif bold toggle; the
  stored preference is left orphaned (ignored), and a stored `BOLD_FONT`
  value does not affect anything.
- Removes the ability to long-press the clock, date, or screen-time text and assign
  any installed app to it. Tapping them now always opens a fixed destination: the
  installed clock app (falling back to the system alarm intent), the calendar, or
  Digital Wellbeing, matching stock Android home-screen conventions.
- Removes the swipe-down action setting. Swiping down on the home screen now always
  expands the notification drawer, matching the stock Android home-screen convention;
  the setting was also effectively undiscoverable (it only appeared after tapping the
  "Gestures" header in Settings).
- The app drawer's auto-launch (launch the single remaining match while typing) no
  longer fires for a blank query. Upstream would launch the app immediately whenever
  the filtered list had exactly one entry, so on a device with only one launchable
  app (fresh emulator, kiosk) the drawer would launch it the moment it opened.

For current permissions and their purposes, see [Privacy and permissions](privacy.md).

## Storage

- Stores settings with Jetpack Preferences DataStore instead of the upstream
  SharedPreferences. A synchronous snapshot cache (`AppSettingsStore`) keeps
  `Prefs`' synchronous getters, so existing call sites are unchanged; writes
  update the cache immediately and persist asynchronously through a
  single-consumer FIFO queue.
- Migrates the legacy SharedPreferences file once on first launch.
  `LOCK_MODE` deliberately stays on SharedPreferences: the accessibility
  service runs in `:serviceProcess`, writes that key cross-process, and that
  process must never instantiate the DataStore (one instance per file per
  process).
