package micropolisj.presentation.compose.dialog

import androidx.compose.material3.Text
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.MicropolisTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The buttons of a dialog have slightly rounded corners, as in the mockups, not round ends. */
@OptIn(ExperimentalTestApi::class)
class DialogButtonShapeTest {
  @Test
  fun roundsTheCornersOfThePrimaryButtonOnlySlightly() = runComposeUiTest {
    setContent {
      MicropolisTheme(InterfaceTheme.LIGHT) {
        DialogButtons(DialogAction("Save") {}) { Text("Text") }
      }
    }
    val pixels = onNodeWithText("Save").captureToImage().toPixelMap()
    // the most frequent color, because the focused button is tinted
    val all = (0 until pixels.width).flatMap { x -> (0 until pixels.height).map { pixels[x, it] } }
    val fill = all.filter { it != all.first() }.groupingBy { it }.eachCount().maxBy { it.value }.key
    val filled =
      (0 until pixels.height).map { y -> (0 until pixels.width).filter { pixels[it, y] == fill } }
    val rows = filled.filter { it.isNotEmpty() }
    // how far the top edge of the fill starts right of its left edge: the radius of the corner
    val indent = rows.first().first() - rows.minOf { it.first() }

    assertThat(indent).isLessThanOrEqualTo(8)
  }
}
