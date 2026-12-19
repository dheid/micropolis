package micropolisj.presentation.compose.dialog

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.presentation.compose.LocalGuiLocale

/** The largest interface size a player can choose. */
const val LARGEST_INTERFACE_SIZE = 2f

// a screen of 1280 x 800, at a density of 1 in the tests
private val SMALL_SCREEN = DpSize(1280.dp, 800.dp)

/**
 * Draws the dialog of [host] opened last in its window on a small screen, in French, whose texts
 * are among the longest; the window holds no more than the screen less the title bar.
 */
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.showOnASmallScreen(host: DialogHost) {
  setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.FRENCH) {
      DialogFrame(SMALL_SCREEN, onPreferredSize = {}) { host.dialogs().last().Content() }
    }
  }
  waitForIdle()
}

/**
 * Whether the button that has the focus when the dialog opens, its primary one, lies wholly in the
 * window on the small screen, so that the dialog can be answered.
 */
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.showsThePrimaryButton(): Boolean {
  val window = Rect(0f, 0f, SMALL_SCREEN.width.value, SMALL_SCREEN.height.value - 32f)
  val button = onNode(isFocused()).fetchSemanticsNode().boundsInRoot
  return window.intersect(button) == button && button.height > 0f
}
