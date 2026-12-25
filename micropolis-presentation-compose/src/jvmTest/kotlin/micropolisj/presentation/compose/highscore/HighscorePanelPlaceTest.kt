package micropolisj.presentation.compose.highscore

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.toSize
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.dialog.DialogHost
import micropolisj.presentation.compose.dialog.LARGEST_INTERFACE_SIZE
import micropolisj.presentation.compose.dialog.showOnASmallScreen
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** Where the card of the marked result stands on a screen of 1280 x 800. */
@OptIn(ExperimentalTestApi::class)
class HighscorePanelPlaceTest {
  private fun ComposeUiTest.showAt(zoom: Float) {
    val host = DialogHost()
    val model = highscores(told(OWN_RUN, 700, listOf(10, 700)))
    showHighscores(host, InterfaceTheme.LIGHT, zoom, model, KEEPS)
    showOnASmallScreen(host)
  }

  private fun ComposeUiTest.row() = onNodeWithContentDescription("Place 1", substring = true)

  // the button at the foot of the card
  private fun ComposeUiTest.card() = onNodeWithText("Retirer de la liste…")

  // where a node lies, also while it is scrolled out of view
  private fun SemanticsNodeInteraction.place() =
    fetchSemanticsNode().let { Rect(it.positionInRoot, it.size.toSize()) }

  @Test
  fun standsBelowTheListSoThatTheWindowStaysNarrow() = runComposeUiTest {
    Locale.setDefault(Locale.US)
    showAt(1f)

    assertThat(card().place().top).isGreaterThanOrEqualTo(row().place().bottom)
  }

  @Test
  fun standsBelowTheListAtTheLargestInterfaceSize() = runComposeUiTest {
    Locale.setDefault(Locale.US)
    showAt(LARGEST_INTERFACE_SIZE)

    assertThat(card().place().top).isGreaterThanOrEqualTo(row().place().bottom)
  }
}
