package app.minlauncher.ui.theme

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.expressiveLightColorScheme
import androidx.compose.runtime.Composable

/**
 * Material Expressive theme for the launcher, built on Material3 1.5.0
 * (Compose BOM 2026.11.01).
 *
 * Deliberately plain: the light scheme is [expressiveLightColorScheme] and the
 * dark scheme stays the Material3 [darkColorScheme] default, because 1.5.0 ships
 * no dark expressive variant and the plan calls only for the light one. Motion
 * uses [MaterialExpressiveTheme]'s default expressive scheme (no override).
 *
 * Every screen reads its palette from the MaterialTheme colorScheme and
 * typography (the former black/white XML palette was dropped in the Material 3
 * migration); the only attrs.xml survivor is primaryColor (theme-drift
 * detection in MainActivity), and the solid wallpaper AppRoot paints is
 * colorScheme.surfaceContainer.
 *
 * [appTheme] uses the same `AppCompatDelegate.MODE_NIGHT_*` values that
 * `Prefs.appTheme` stores and `MainActivity` hands to
 * `AppCompatDelegate.setDefaultNightMode`: [AppCompatDelegate.MODE_NIGHT_NO]
 * forces the light scheme, [AppCompatDelegate.MODE_NIGHT_YES] the dark one,
 * and [AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM] (or `null`, i.e. no
 * stored preference yet) defers to the system night mode via
 * [isSystemInDarkTheme] — a [androidx.compose.ui.platform.LocalConfiguration]
 * state read, so the theme recomposes when the system uiMode flips. That
 * matters because the manifest handles `uiMode` config changes without
 * recreating the activity.
 */
@Composable
fun MinLauncherTheme(
    appTheme: Int?,
    content: @Composable () -> Unit,
) {
    val darkTheme =
        when (appTheme) {
            AppCompatDelegate.MODE_NIGHT_NO -> false
            AppCompatDelegate.MODE_NIGHT_YES -> true
            else -> isSystemInDarkTheme()
        }
    MaterialExpressiveTheme(
        colorScheme = if (darkTheme) darkColorScheme() else expressiveLightColorScheme(),
        typography = expressiveTypography(),
        content = content,
    )
}
