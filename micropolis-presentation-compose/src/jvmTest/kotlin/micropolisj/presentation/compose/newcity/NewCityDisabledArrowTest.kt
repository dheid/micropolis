package micropolisj.presentation.compose.newcity

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** A disabled arrow does nothing, but the keyboard still reaches it. */
@OptIn(ExperimentalTestApi::class)
class NewCityDisabledArrowTest {
  private var canGoPrevious by mutableStateOf(false)
  private val calls = mutableListOf<String>()

  private fun ComposeUiTest.show() = setContent {
    NewCityContent(
      NewCityView(0, canGoPrevious, false, "", false, emptyList(), 0),
      TEXTS,
      NewCityHandlers(
        { calls.add("previous") },
        {},
        {},
        {},
        {},
        {},
        {},
        {},
        {},
        { true },
        {},
        {},
        {},
      ),
    ) {
      Text("the map")
    }
  }

  @Test
  fun takesTheFocus() = runComposeUiTest {
    show()

    onNodeWithContentDescription("Previous Map").requestFocus()

    onNodeWithContentDescription("Previous Map").assertIsFocused()
  }

  @Test
  fun keepsTheFocusWhenItTurnsDisabled() = runComposeUiTest {
    canGoPrevious = true
    show()
    onNodeWithContentDescription("Previous Map").requestFocus()

    canGoPrevious = false

    onNodeWithContentDescription("Previous Map").assertIsFocused()
  }

  @Test
  fun doesNothingWhenPressed() = runComposeUiTest {
    show()

    onNodeWithContentDescription("Previous Map").performClick()

    assertThat(calls).isEmpty()
  }

  @Test
  fun readsWhyItIsDisabled() = runComposeUiTest {
    show()

    onNodeWithContentDescription("Previous Map")
      .assert(
        SemanticsMatcher.expectValue(
          SemanticsProperties.StateDescription,
          "This Is the First Map",
        )
      )
  }
}
