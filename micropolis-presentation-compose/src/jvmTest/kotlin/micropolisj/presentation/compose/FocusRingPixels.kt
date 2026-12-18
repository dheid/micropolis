package micropolisj.presentation.compose

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.requestFocus

/** Whether the node shows a ring of the accent color on its edge once it has the focus. */
@OptIn(ExperimentalTestApi::class)
fun SemanticsNodeInteraction.showsFocusRing(): Boolean {
  requestFocus()
  val pixels = captureToImage().toPixelMap()
  return pixels[0, pixels.height / 2] == lightColorScheme().primary
}
