package micropolisj.presentation.compose.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf

/** The distances of the composables below; the theme provides [DEFAULT_SPACING]. */
public val LocalSpacing: ProvidableCompositionLocal<Spacing> = staticCompositionLocalOf {
  DEFAULT_SPACING
}

/** The sizes of the composables below; the theme provides [DEFAULT_SIZES]. */
public val LocalSizes: ProvidableCompositionLocal<Sizes> = staticCompositionLocalOf {
  DEFAULT_SIZES
}

/** The outlines of the composables below; the theme provides [DEFAULT_SHAPES]. */
public val LocalShapeRoles: ProvidableCompositionLocal<ShapeRoles> = staticCompositionLocalOf {
  DEFAULT_SHAPES
}

/**
 * The tokens of the interface, defined once so that a change of the design is made in one place:
 * `MicropolisTheme.spacing.m` instead of a private `dp` constant in each composable.
 */
public object MicropolisTheme {
  /** The distances between controls, groups and sections. */
  public val spacing: Spacing
    @Composable @ReadOnlyComposable get() = LocalSpacing.current

  /** The sizes of targets, controls and icons. */
  public val sizes: Sizes
    @Composable @ReadOnlyComposable get() = LocalSizes.current

  /** The outlines of controls and surfaces. */
  public val shapes: ShapeRoles
    @Composable @ReadOnlyComposable get() = LocalShapeRoles.current

  /** The text styles by role. */
  public val type: TypeRoles
    @Composable
    get() {
      val typography = MaterialTheme.typography
      val variant = MaterialTheme.colorScheme.onSurfaceVariant
      return remember(typography, variant) { TypeRoles(typography, variant) }
    }
}
