package app.minlauncher.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight

/**
 * The M3 Expressive type scale, on top of the material3 1.5.0 defaults.
 *
 * The library's [Typography] ships the 15 baseline styles plus 15
 * "emphasized" twins, but in 1.5.0 the twins are identical to their
 * baselines — the emphasized weights are not applied yet (the source
 * carries a TODO for the real Expressive defaults). This supplies the
 * emphasized weights from the M3 type-scale tokens: Display/Headline/
 * Body/titleLarge go 400 → 500 and Label/titleMedium/titleSmall
 * 500 → 700. Sizes, line heights and tracking stay untouched — Expressive
 * type is additive, not resized — and the baseline styles are unchanged,
 * so screens only differ where they opt into an emphasized role.
 *
 * Drop this override and let
 * [androidx.compose.material3.MaterialExpressiveTheme] default once
 * material3 ships real emphasized defaults.
 */
internal fun expressiveTypography(): Typography {
    val base = Typography()
    val medium = FontWeight.Medium
    val heavy = FontWeight.Bold
    return base.copy(
        displayLargeEmphasized = base.displayLargeEmphasized.copy(fontWeight = medium),
        displayMediumEmphasized = base.displayMediumEmphasized.copy(fontWeight = medium),
        displaySmallEmphasized = base.displaySmallEmphasized.copy(fontWeight = medium),
        headlineLargeEmphasized = base.headlineLargeEmphasized.copy(fontWeight = medium),
        headlineMediumEmphasized = base.headlineMediumEmphasized.copy(fontWeight = medium),
        headlineSmallEmphasized = base.headlineSmallEmphasized.copy(fontWeight = medium),
        titleLargeEmphasized = base.titleLargeEmphasized.copy(fontWeight = medium),
        titleMediumEmphasized = base.titleMediumEmphasized.copy(fontWeight = heavy),
        titleSmallEmphasized = base.titleSmallEmphasized.copy(fontWeight = heavy),
        bodyLargeEmphasized = base.bodyLargeEmphasized.copy(fontWeight = medium),
        bodyMediumEmphasized = base.bodyMediumEmphasized.copy(fontWeight = medium),
        bodySmallEmphasized = base.bodySmallEmphasized.copy(fontWeight = medium),
        labelLargeEmphasized = base.labelLargeEmphasized.copy(fontWeight = heavy),
        labelMediumEmphasized = base.labelMediumEmphasized.copy(fontWeight = heavy),
        labelSmallEmphasized = base.labelSmallEmphasized.copy(fontWeight = heavy),
    )
}
