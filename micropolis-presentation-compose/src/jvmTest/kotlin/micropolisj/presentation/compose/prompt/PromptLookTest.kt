package micropolisj.presentation.compose.prompt

import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.micropolisColorScheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** A prompt marks the button that destroys something and keeps long details in a small box. */
@OptIn(ExperimentalTestApi::class)
class PromptLookTest {
  private val error = micropolisColorScheme(InterfaceTheme.LIGHT).error

  private fun ComposeUiTest.show(details: String = "") = setContent {
    MicropolisTheme(InterfaceTheme.LIGHT) {
      PromptContent(
        "Bulldoze the airport?",
        details,
        "Show Details",
        "Expanded",
        "Collapsed",
        listOf("Bulldoze", "Cancel"),
        defaultButton = 1,
        cancelButton = 1,
        onAnswer = {},
        icon = PromptIcon.WARNING,
        destructiveButton = 0,
      )
    }
  }

  private fun ComposeUiTest.errorPixelsOf(label: String): Int {
    val pixels = onNodeWithText(label).captureToImage().toPixelMap()
    var count = 0
    for (x in 0 until pixels.width) {
      for (y in 0 until pixels.height) {
        if (pixels[x, y] == error) count++
      }
    }
    return count
  }

  @Test
  fun drawsTheDestructiveButtonInTheErrorColor() = runComposeUiTest {
    show()

    assertThat(errorPixelsOf("Bulldoze")).isPositive()
  }

  @Test
  fun drawsTheOtherButtonsWithoutTheErrorColor() = runComposeUiTest {
    show()

    assertThat(errorPixelsOf("Cancel")).isZero()
  }

  @Test
  fun keepsLongDetailsInABoundedBox() = runComposeUiTest {
    show(details = (1..200).joinToString("\n") { "at line $it" })

    onNodeWithText("Show Details").performClick()
    val box = onNodeWithText("at line 1", substring = true).getBoundsInRoot()

    assertThat(box.bottom - box.top).isLessThanOrEqualTo(160.dp)
  }
}
