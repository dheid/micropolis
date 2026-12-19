package micropolisj.presentation.compose.dialog

import androidx.compose.material3.Text
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.contrastRatio
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** A secondary button keeps the full text color, so that it does not look disabled. */
@OptIn(ExperimentalTestApi::class)
class DialogSecondaryButtonTest {
  @Test
  fun drawsTheCancelButtonInTheFullTextColor() = runComposeUiTest {
    setContent {
      MicropolisTheme(InterfaceTheme.LIGHT) {
        DialogButtons(DialogAction("Save") {}, cancel = DialogAction("Cancel") {}) { Text("Text") }
      }
    }
    val pixels = onNodeWithText("Cancel").captureToImage().toPixelMap()
    val colors =
      (0 until pixels.width).flatMap { x -> (0 until pixels.height).map { pixels[x, it] } }
    val background = pixels[1, pixels.height / 2]

    assertThat(colors.maxOf { contrastRatio(it, background) }).isGreaterThanOrEqualTo(10.0)
  }
}
