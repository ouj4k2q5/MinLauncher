package app.minlauncher.ui.home

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration

/**
 * The home screen's text styles, mapped onto the Material 3 type roles and
 * color scheme: slots are headlineMedium, the clock displayLarge, and the
 * date/screen-time/tips lines bodyLarge, all in the scheme's onBackground
 * (the unset-slot hint in onSurfaceVariant). The former XML palette — text
 * shadow, sans-serif-light, density-bucketed sizes — was dropped in the
 * Material 3 migration; slot press feedback is a ripple instead of the old
 * pressed color.
 */
@Immutable
internal data class HomePalette(
    val slot: TextStyle,
    val slotHint: TextStyle,
    val mediumUnderline: TextStyle,
    val small: TextStyle,
    val clock: TextStyle,
    val date: TextStyle,
)

@Composable
internal fun homePalette(): HomePalette {
    val typography = MaterialTheme.typography
    val colorScheme = MaterialTheme.colorScheme
    val slot = typography.headlineMedium.copy(color = colorScheme.onBackground)
    val body = typography.bodyLarge.copy(color = colorScheme.onBackground)
    return HomePalette(
        slot = slot,
        slotHint = slot.copy(color = colorScheme.onSurfaceVariant),
        mediumUnderline =
            typography.titleLarge.copy(
                color = colorScheme.onBackground,
                textDecoration = TextDecoration.Underline,
            ),
        small = body,
        clock = typography.displayLargeEmphasized.copy(color = colorScheme.onBackground),
        date = body,
    )
}
