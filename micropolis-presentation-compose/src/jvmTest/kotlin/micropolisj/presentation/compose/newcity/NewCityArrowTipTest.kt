package micropolisj.presentation.compose.newcity

import androidx.compose.material3.Text
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import org.junit.jupiter.api.Test

/** The arrows over the map say what they do, or why they do nothing. */
@OptIn(ExperimentalTestApi::class)
class NewCityArrowTipTest {
  private fun ComposeUiTest.show(canGoPrevious: Boolean = true, busy: Boolean = false) =
    setContent {
      NewCityContent(
        NewCityView(0, canGoPrevious, busy, "", false, emptyList(), 0),
        TEXTS,
        NewCityHandlers({}, {}, {}, {}, {}, {}, {}, {}, {}, { true }, {}, {}, {}),
      ) {
        Text("the map")
      }
    }

  private fun ComposeUiTest.focus(arrow: String) =
    onNodeWithContentDescription(arrow).requestFocus()

  @Test
  fun namesTheWayBack() = runComposeUiTest {
    show()

    focus("Previous Map")

    onNodeWithText("Previous Map").assertExists()
  }

  @Test
  fun tellsThatThisIsTheFirstMap() = runComposeUiTest {
    show(canGoPrevious = false)

    focus("Previous Map")

    onNodeWithText("This Is the First Map").assertExists()
  }

  @Test
  fun namesTheWayForward() = runComposeUiTest {
    show()

    focus("Next Map")

    onNodeWithText("Next Map").assertExists()
  }

  @Test
  fun tellsThatTheNextMapIsGenerated() = runComposeUiTest {
    show(busy = true)

    focus("Next Map")

    onNodeWithText("Generating the Next Map…").assertExists()
  }

  @Test
  fun explainsItselfUnderThePointer() = runComposeUiTest {
    show(canGoPrevious = false)

    onNodeWithContentDescription("Previous Map").performMouseInput { moveTo(center) }

    onNodeWithText("This Is the First Map").assertExists()
  }
}
