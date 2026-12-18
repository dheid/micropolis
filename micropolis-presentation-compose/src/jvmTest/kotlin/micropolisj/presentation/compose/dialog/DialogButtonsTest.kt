package micropolisj.presentation.compose.dialog

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class DialogButtonsTest {
  private val pressed = mutableListOf<String>()

  private fun action(label: String) = DialogAction(label) { pressed.add(label) }

  private fun ComposeUiTest.show(cancel: DialogAction? = action("Cancel")) = setContent {
    DialogButtons(
      primary = action("Save"),
      modifier = Modifier.width(600.dp),
      cancel = cancel,
      secondary = listOf(action("Reset")),
    ) {
      Text("A field", Modifier.focusable())
    }
  }

  private fun ComposeUiTest.bounds(label: String) =
    onNodeWithText(label).fetchSemanticsNode().boundsInRoot

  private fun ComposeUiTest.pressOn(label: String, key: Key) {
    onNodeWithText(label).requestFocus()
    onNodeWithText(label).performKeyInput { pressKey(key) }
  }

  @Test
  fun placesCancelSecondaryAndPrimaryFromLeftToRight() = runComposeUiTest {
    show()

    val lefts = listOf("Cancel", "Reset", "Save").map { bounds(it).left }

    assertThat(lefts).isSorted()
  }

  @Test
  fun setsCancelApartFromTheOtherActions() = runComposeUiTest {
    show()

    val gap = bounds("Reset").left - bounds("Cancel").right

    assertThat(gap).isGreaterThan(100f)
  }

  @Test
  fun focusesThePrimaryButton() = runComposeUiTest {
    show()

    onNodeWithText("Save").assertIsFocused()
  }

  @Test
  fun enterPressesThePrimaryButtonFromTheContent() = runComposeUiTest {
    show()

    pressOn("A field", Key.Enter)

    assertThat(pressed).containsExactly("Save")
  }

  @Test
  fun enterOnAnotherButtonPressesThatOneOnly() = runComposeUiTest {
    show()

    pressOn("Reset", Key.Enter)

    assertThat(pressed).containsExactly("Reset")
  }

  @Test
  fun escapePressesCancel() = runComposeUiTest {
    show()

    pressOn("A field", Key.Escape)

    assertThat(pressed).containsExactly("Cancel")
  }

  @Test
  fun escapePressesThePrimaryButtonWithoutCancel() = runComposeUiTest {
    show(cancel = null)

    pressOn("A field", Key.Escape)

    assertThat(pressed).containsExactly("Save")
  }
}
