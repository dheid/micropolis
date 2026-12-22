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
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private val KIND = NotificationKind("Warning", Color(0xFF8A5A00), Color.White) { _, _ -> }

@OptIn(ExperimentalTestApi::class)
class NotificationContentTest {
  private var dismissals = 0
  private var opened = 0

  private fun ComposeUiTest.show(
    text: NotificationText = NotificationText("Crime is out of hand."),
    withExcerpt: Boolean = true,
    action: NotificationAction? = null,
  ) {
    setContent {
      NotificationContent(
        title = "Crime Alert!",
        text = text,
        kind = KIND,
        dismiss = "Close",
        onDismiss = { dismissals++ },
        excerpt =
          if (withExcerpt) {
            { Box(Modifier.size(20.dp).testTag("excerpt")) }
          } else {
            null
          },
        action = action,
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
  fun namesTheKindBesideTheBadge() = runComposeUiTest {
    show()

    onNodeWithText("Warning").assertIsDisplayed()
  }

  @Test
  fun showsTheDetail() = runComposeUiTest {
    show()

    onNodeWithText("Crime is out of hand.").assertIsDisplayed()
  }

  @Test
  fun showsTheLeadAboveTheDetail() = runComposeUiTest {
    show(NotificationText("Build a plant.", lead = "14 zones have no power."))

    assertThat(onNodeWithText("14 zones have no power.").getUnclippedBoundsInRoot().bottom)
      .isLessThanOrEqualTo(onNodeWithText("Build a plant.").getUnclippedBoundsInRoot().top)
  }

  @Test
  fun showsTheCauseUnderItsHeading() = runComposeUiTest {
    show(NotificationText("A fire.", causeHeading = "Why it happened", cause = "Fund the fire."))

    assertThat(onNodeWithText("Why it happened").getUnclippedBoundsInRoot().bottom)
      .isLessThanOrEqualTo(onNodeWithText("Fund the fire.").getUnclippedBoundsInRoot().top)
  }

  @Test
  fun showsNoCauseBoxWithoutACause() = runComposeUiTest {
    show(NotificationText("A fire.", causeHeading = "Why it happened"))

    onAllNodesWithTag("cause").assertCountEquals(0)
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
  fun dismissesWithTheCloseButton() = runComposeUiTest {
    show()

    onNodeWithText("Close").performClick()

    assertThat(dismissals).isEqualTo(1)
  }

  @Test
  fun offersTheActionOfTheNotice() = runComposeUiTest {
    show(action = NotificationAction("Open Release Page") { opened++ })

    onNodeWithText("Open Release Page").performClick()

    assertThat(opened).isEqualTo(1)
  }

  @Test
  fun putsTheActionAtTheRightOfTheCloseButton() = runComposeUiTest {
    show(action = NotificationAction("Show on Map") {})

    assertThat(onNodeWithText("Close").getUnclippedBoundsInRoot().right)
      .isLessThanOrEqualTo(onNodeWithText("Show on Map").getUnclippedBoundsInRoot().left)
  }

  @Test
  fun showsNoActionByDefault() = runComposeUiTest {
    show()

    onAllNodesWithText("Open Release Page").assertCountEquals(0)
  }
}
