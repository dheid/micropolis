package micropolisj.presentation.compose.notification

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private val COLORS = NotificationColors(heading = Color(0xFFFF6B6B), onHeading = Color.Black)
private val ROWS =
  listOf(NotificationRow("Zone:", "Residential"), NotificationRow("Density:", "Medium"))

@OptIn(ExperimentalTestApi::class)
class NotificationContentTest {
  private var dismissals = 0
  private var opened = 0

  private fun ComposeUiTest.show(
    detail: String = "Crime is out of hand.",
    rows: List<NotificationRow> = emptyList(),
    withExcerpt: Boolean = true,
  ) {
    setContent {
      NotificationContent(
        title = "Crime Alert!",
        detail = detail,
        rows = rows,
        dismiss = "Close",
        colors = COLORS,
        onDismiss = { dismissals++ },
        excerpt =
          if (withExcerpt) {
            { Box(Modifier.size(20.dp).testTag("excerpt")) }
          } else {
            null
          },
      )
    }
  }

  @Test
  fun showsTheHeading() = runComposeUiTest {
    show()

    onNodeWithText("Crime Alert!").assertIsDisplayed()
  }

  @Test
  fun marksTheHeadingForScreenReaders() = runComposeUiTest {
    show()

    onNodeWithText("Crime Alert!")
      .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
  }

  @Test
  fun showsTheDetail() = runComposeUiTest {
    show()

    onNodeWithText("Crime is out of hand.").assertIsDisplayed()
  }

  @Test
  fun showsTheExcerptOfTheMap() = runComposeUiTest {
    show()

    onAllNodesWithTag("excerpt", useUnmergedTree = true).assertCountEquals(1)
  }

  @Test
  fun showsNoExcerptWithoutAPlace() = runComposeUiTest {
    show(withExcerpt = false)

    onAllNodesWithTag("excerpt", useUnmergedTree = true).assertCountEquals(0)
  }

  @Test
  fun readsALineOfTheTableAsLabelAndValue() = runComposeUiTest {
    show(detail = "", rows = ROWS)

    onNodeWithContentDescription("Zone: Residential").assertIsDisplayed()
  }

  @Test
  fun showsTheValuesOfTheTable() = runComposeUiTest {
    show(detail = "", rows = ROWS)

    onNodeWithText("Medium").assertIsDisplayed()
  }

  @Test
  fun dismissesWithTheCloseButton() = runComposeUiTest {
    show()

    onNodeWithText("Close").performClick()

    assertThat(dismissals).isEqualTo(1)
  }

  @Test
  fun offersTheActionOfTheNotice() = runComposeUiTest {
    setContent {
      NotificationContent(
        title = "Update Available",
        detail = "Version 2.10.0 is available.",
        rows = emptyList(),
        dismiss = "Close",
        colors = COLORS,
        onDismiss = {},
        excerpt = null,
        action = NotificationAction("Open Release Page") { opened++ },
      )
    }

    onNodeWithText("Open Release Page").performClick()

    assertThat(opened).isEqualTo(1)
  }

  @Test
  fun showsNoActionByDefault() = runComposeUiTest {
    show()

    onAllNodesWithText("Open Release Page").assertCountEquals(0)
  }

  @Test
  fun leavesOutTheDetailOfAQuery() = runComposeUiTest {
    show(detail = "", rows = ROWS)

    onAllNodesWithTag("detail").assertCountEquals(0)
  }
}
