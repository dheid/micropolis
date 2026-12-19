package micropolisj.presentation.compose.newcity

import androidx.compose.material3.Text
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.presentation.compose.showsFocusRing
import micropolisj.presentation.compose.showsFocusRingAround
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The controls of the "new city" dialog show where the focus is. */
@OptIn(ExperimentalTestApi::class)
class NewCityFocusTest {
  private fun ComposeUiTest.show() = setContent {
    val handlers = NewCityHandlers({}, {}, {}, {}, {}, {}, {}, {}, {}, { true }, {}, {}, {})
    val view = NewCityView(0, false, false, "https://example.org/manual", false, emptyList(), 0)
    NewCityContent(view, TEXTS, handlers) { Text("the map") }
  }

  @Test
  fun ringsAnArrowButton() = runComposeUiTest {
    show()

    assertThat(onNodeWithContentDescription("Next Map").showsFocusRing()).isTrue()
  }

  @Test
  fun ringsADifficulty() = runComposeUiTest {
    show()

    assertThat(onNodeWithText("Easy").showsFocusRing()).isTrue()
  }

  @Test
  fun ringsAnOpenButton() = runComposeUiTest {
    show()

    assertThat(showsFocusRingAround(onNodeWithText("Load City"))).isTrue()
  }
}
