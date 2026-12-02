package app.minlauncher.ui.settings

import android.view.Gravity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import app.minlauncher.R
import app.minlauncher.data.Constants

internal data class SettingsTextStyles(
    val large: TextStyle,
    val small: TextStyle,
    val smallEmphasized: TextStyle,
)

internal data class SettingsPalette(
    val text: SettingsTextStyles,
)

/**
 * The settings screen's text styles, mapped onto the Material 3 type roles
 * and color scheme: card/section titles headlineMediumEmphasized (the M3
 * Expressive emphasis role for headings), rows bodyLarge (the emphasized
 * variant for values), all in the scheme's onBackground. Surfaces are
 * read from [MaterialTheme.colorScheme] at their use sites: the screen root
 * is surfaceContainer, cards surfaceContainerHigh and inline pickers /
 * dialogs surfaceContainerHighest, with outlineVariant borders. The former
 * XML palette (text shadow, sans-serif-light, density-bucketed sizes and
 * the inverse gradient) was dropped in the Material 3 migration.
 */
@Composable
internal fun settingsPalette(): SettingsPalette {
    val typography = MaterialTheme.typography
    val colorScheme = MaterialTheme.colorScheme
    val small = typography.bodyLarge.copy(color = colorScheme.onBackground)
    return SettingsPalette(
        text =
            SettingsTextStyles(
                large = typography.headlineMediumEmphasized.copy(color = colorScheme.onBackground),
                small = small,
                smallEmphasized = typography.bodyLargeEmphasized.copy(color = colorScheme.onBackground),
            ),
    )
}

@Composable
internal fun dateTimeLabel(value: Int): String =
    when (value) {
        Constants.DateTime.DATE_ONLY -> stringResource(R.string.date)
        Constants.DateTime.ON -> stringResource(R.string.on)
        else -> stringResource(R.string.off)
    }

@Composable
internal fun alignmentLabel(value: Int): String =
    when (value) {
        Gravity.START -> stringResource(R.string.left)
        Gravity.CENTER -> stringResource(R.string.center)
        Gravity.END -> stringResource(R.string.right)
        else -> stringResource(R.string.left)
    }

@Composable
internal fun themeLabel(appTheme: Int): String =
    when (appTheme) {
        AppCompatDelegate.MODE_NIGHT_YES -> stringResource(R.string.dark)
        AppCompatDelegate.MODE_NIGHT_NO -> stringResource(R.string.light)
        else -> stringResource(R.string.system_default)
    }
