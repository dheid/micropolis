package micropolisj.presentation.compose.dialog

import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/**
 * The content of a dialog has a margin of 24 dp, its buttons a footer bar, below a divider where
 * the footer has the color of the content, as in high contrast.
 */
@OptIn(ExperimentalTestApi::class)
class DialogFooterTest {
  private fun ComposeUiTest.show() = setContent {
    DialogButtons(
      primary = DialogAction("Save") {},
      modifier = Modifier.width(600.dp),
      cancel = DialogAction("Cancel") {},
    ) {
      Text("Content")
    }
  }

  private fun ComposeUiTest.left(label: String) =
    onNodeWithText(label).fetchSemanticsNode().boundsInRoot.left

  @Test
  fun setsTheContentInByTheDialogMargin() = runComposeUiTest {
    show()

    assertThat(left("Content")).isEqualTo(with(density) { 24.dp.toPx() })
  }

  @Test
  fun setsTheButtonsInByTheDialogMargin() = runComposeUiTest {
    show()

    assertThat(left("Cancel")).isEqualTo(with(density) { 24.dp.toPx() })
  }

  @Test
  fun drawsADividerWhereTheFooterHasTheColorOfTheContent() = runComposeUiTest {
    val plain = lightColorScheme()
    setContent {
      MaterialTheme(plain.copy(surfaceContainer = plain.surface)) {
        DialogButtons(DialogAction("Save") {}, Modifier.width(600.dp)) { Text("Content") }
      }
    }
    val top = onNodeWithText("Content").fetchSemanticsNode().boundsInRoot.bottom.toInt()
    val bottom = onNodeWithText("Save").fetchSemanticsNode().boundsInRoot.top.toInt()
    val pixels = onAllNodes(SemanticsMatcher("root") { it.isRoot })[0].captureToImage().toPixelMap()

    assertThat((top until bottom).map { pixels[1, it] }).contains(lightColorScheme().outlineVariant)
  }
}
