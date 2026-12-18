package micropolisj.presentation.compose

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp

/** Whether the node shows a ring of the accent color on its edge once it has the focus. */
@OptIn(ExperimentalTestApi::class)
fun SemanticsNodeInteraction.showsFocusRing(): Boolean {
  requestFocus()
  val pixels = captureToImage().toPixelMap()
  return pixels[0, pixels.height / 2] == lightColorScheme().primary
}

/**
 * Like [showsFocusRing] for a filled control, whose ring of the accent color stands apart from it.
 */
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.showsFocusRingAround(node: SemanticsNodeInteraction): Boolean {
  node.requestFocus()
  val bounds = node.fetchSemanticsNode().boundsInRoot
  val pixels = onAllNodes(SemanticsMatcher("root") { it.isRoot })[0].captureToImage().toPixelMap()
  val x = bounds.left - with(density) { 2.dp.toPx() }
  return pixels[x.toInt(), bounds.center.y.toInt()] == lightColorScheme().primary
}

/** Like [showsFocusRing] for a slider, whose ring lies just above the bounds of its semantics. */
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.showsFocusRingAbove(node: SemanticsNodeInteraction): Boolean {
  node.requestFocus()
  val bounds = node.fetchSemanticsNode().boundsInRoot
  val pixels = onAllNodes(SemanticsMatcher("root") { it.isRoot })[0].captureToImage().toPixelMap()
  val x = bounds.left + bounds.width / 4
  return pixels[x.toInt(), bounds.top.toInt() - 1] == lightColorScheme().primary
}
