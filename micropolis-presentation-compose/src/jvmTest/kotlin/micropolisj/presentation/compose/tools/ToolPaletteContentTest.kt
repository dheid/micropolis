package micropolisj.presentation.compose.tools

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class ToolPaletteContentTest {
  private val chosen = mutableListOf<String>()

  private fun choice(name: String, selected: Boolean) =
    ToolChoice(name, "Tip of $name", ImageBitmap(1, 1), ImageBitmap(1, 1), selected) {
      chosen.add(name)
    }

  private fun ComposeUiTest.show(selected: String = "Roads") = setContent {
    ToolPaletteContent(
      listOf(listOf("Bulldozer", "Wire"), listOf("Roads")).map { row ->
        row.map { choice(it, it == selected) }
      },
      selected,
      "$10",
    )
  }

  @Test
  fun choosingAToolCallsTheCallback() = runComposeUiTest {
    show()

    onNodeWithContentDescription("Wire").performClick()

    assertThat(chosen).containsExactly("Wire")
  }

  @Test
  fun marksTheChosenToolAsSelected() = runComposeUiTest {
    show()

    onNodeWithContentDescription("Roads").assertIsSelected()
  }

  @Test
  fun doesNotMarkTheOthersAsSelected() = runComposeUiTest {
    show()

    onNodeWithContentDescription("Bulldozer").assertIsNotSelected()
  }

  @Test
  fun showsTheNameAndThePriceOfTheChosenTool() = runComposeUiTest {
    show()

    onNodeWithText("$10").assertExists()
  }
}
