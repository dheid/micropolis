package micropolisj.presentation.compose.dialog

import androidx.compose.material3.Text
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.micropolisColorScheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The footer stands apart by its color, the color of the window chrome, without a line. */
@OptIn(ExperimentalTestApi::class)
class DialogFooterColorTest {
  @Test
  fun setsTheFooterApartByTheColorOfTheChrome() = runComposeUiTest {
    setContent {
      MicropolisTheme(InterfaceTheme.LIGHT) {
        DialogButtons(DialogAction("Save") {}, cancel = DialogAction("Cancel") {}) { Text("Text") }
      }
    }
    val cancel = onNodeWithText("Cancel").fetchSemanticsNode().boundsInRoot
    // just above the buttons, where a line or the color of the content would show
    val pixel =
      onRoot().captureToImage().toPixelMap()[cancel.center.x.toInt(), (cancel.top - 4).toInt()]

    assertThat(pixel).isEqualTo(micropolisColorScheme(InterfaceTheme.LIGHT).surfaceContainer)
  }
}
