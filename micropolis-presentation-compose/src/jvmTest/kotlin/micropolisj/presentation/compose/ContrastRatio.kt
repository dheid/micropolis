package micropolisj.presentation.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/** The contrast of two opaque colors as WCAG 2.2 defines it, from 1 to 21. */
fun contrastRatio(first: Color, second: Color): Double {
  val a = first.luminance().toDouble()
  val b = second.luminance().toDouble()
  return (maxOf(a, b) + 0.05) / (minOf(a, b) + 0.05)
}
