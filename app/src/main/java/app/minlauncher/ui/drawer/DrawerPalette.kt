package app.minlauncher.ui.drawer

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle

/**
 * The drawer's text styles, mapped onto the Material 3 type roles and color
 * scheme: rows are headlineMedium (the home slots' role), the rename button
 * and menu labels labelLarge/bodyLarge, all in the scheme's onBackground;
 * the rename-field hint uses onSurfaceVariant. The former XML palette —
 * sans-serif-light, the text shadow, density-bucketed sizes and the
 * primaryColorTrans50 hint color — was dropped in the Material 3 migration.
 */
@Immutable
internal data class DrawerPalette(
    val large: TextStyle,
    val small: TextStyle,
    val menuLabel: TextStyle,
    /** The rename field's hint, in the scheme's onSurfaceVariant. */
    val hint: TextStyle,
)

@Composable
internal fun drawerPalette(): DrawerPalette {
    val typography = MaterialTheme.typography
    val colorScheme = MaterialTheme.colorScheme
    val large = typography.headlineMedium.copy(color = colorScheme.onBackground)
    return DrawerPalette(
        large = large,
        small = typography.bodyLarge.copy(color = colorScheme.onBackground),
        menuLabel = typography.labelLargeEmphasized.copy(color = colorScheme.onBackground),
        hint = large.copy(color = colorScheme.onSurfaceVariant),
    )
}
