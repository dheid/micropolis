package micropolisj.presentation.compose

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp

// gives the node the focus as the keyboard does, because the ring shows only for keyboard focus
@OptIn(ExperimentalTestApi::class)
private fun SemanticsNodeInteraction.focusByKeyboard() {
  requestFocus()
  performKeyInput { pressKey(Key.ShiftLeft) }
}

/** Whether the node shows a ring of the accent color on its edge once it has the focus. */
@OptIn(ExperimentalTestApi::class)
fun SemanticsNodeInteraction.showsFocusRing(): Boolean {
  focusByKeyboard()
  val pixels = captureToImage().toPixelMap()
  return pixels[0, pixels.height / 2] == lightColorScheme().primary
}

/**
 * Like [showsFocusRing] for a filled control, whose ring of the accent color stands apart from it.
 */
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.showsFocusRingAround(node: SemanticsNodeInteraction): Boolean {
  node.focusByKeyboard()
  return hasFocusRingAround(node)
}

/** Whether a filled control shows its ring now, without moving the focus. */
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.hasFocusRingAround(node: SemanticsNodeInteraction): Boolean {
  val bounds = node.fetchSemanticsNode().boundsInRoot
  val pixels = onAllNodes(SemanticsMatcher("root") { it.isRoot })[0].captureToImage().toPixelMap()
  // the middle of the ring, which keeps a gap of 2 dp to the control and is 2 dp wide
  val x = bounds.left - with(density) { 3.dp.toPx() }
  return pixels[x.toInt(), bounds.center.y.toInt()] == lightColorScheme().primary
}

/** Like [showsFocusRing] for a slider, whose ring lies just above the bounds of its semantics. */
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.showsFocusRingAbove(node: SemanticsNodeInteraction): Boolean {
  node.focusByKeyboard()
  val bounds = node.fetchSemanticsNode().boundsInRoot
  val pixels = onAllNodes(SemanticsMatcher("root") { it.isRoot })[0].captureToImage().toPixelMap()
  val x = bounds.left + bounds.width / 4
  return pixels[x.toInt(), bounds.top.toInt() - 1] == lightColorScheme().primary
}
