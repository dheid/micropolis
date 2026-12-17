package micropolisj.presentation.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

/**
 * Enlarges `dp` and `sp` of [content] by [zoom], the part of the interface size that the display
 * scale of the system does not already contain (`DisplayScaling`), so that composables grow with
 * the Swing parts next to them. The font scale stays at 1, as on every desktop system, because
 * reading it from the current density is a restricted API.
 */
@Composable
public fun InterfaceScale(zoom: Float, content: @Composable () -> Unit) {
  val density = LocalDensity.current
  val scaled = Density(density.density * zoom)
  CompositionLocalProvider(LocalDensity provides scaled, content = content)
}
