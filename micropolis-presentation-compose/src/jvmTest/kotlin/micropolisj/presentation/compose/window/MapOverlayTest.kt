package micropolisj.presentation.compose.window

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** Where the notice and the card of the tutorial lie on the map. */
@OptIn(ExperimentalTestApi::class)
class MapOverlayTest {
  private var mapClicks = 0

  // the notice fills what it gets and puts its card at the top right, as NoticeCard does
  @Composable
  private fun Notice(height: Int) {
    Box(Modifier.fillMaxSize(), Alignment.TopEnd) { Box(Modifier.size(200.dp, height.dp)) }
  }

  private fun ComposeUiTest.show(tutorial: Int, notice: Int = 100) = setContent {
    Box(Modifier.requiredSize(600.dp, 400.dp).testTag("root")) {
      MapWithNotice(
        map = { Box(Modifier.fillMaxSize().clickable { mapClicks++ }.testTag("map")) },
        // like NoticeCard, which shows nothing at all without a notice
        notice = {
          if (notice > 0) {
            Box(Modifier.fillMaxSize().testTag("notice.room"), Alignment.TopEnd) { Notice(notice) }
          }
        },
        tutorial = {
          if (tutorial > 0) {
            Box(Modifier.size(200.dp, tutorial.dp).background(Color.Red).testTag("tutorial"))
          }
        },
      )
    }
  }

  private fun ComposeUiTest.bounds(tag: String) = onNodeWithTag(tag).getUnclippedBoundsInRoot()

  @Test
  fun putsTheCardAtTheBottomOfTheMap() = runComposeUiTest {
    show(tutorial = 120)

    assertThat(bounds("tutorial").bottom).isEqualTo(400.dp)
  }

  @Test
  fun putsTheCardAtTheLeftOfTheMap() = runComposeUiTest {
    show(tutorial = 120)

    assertThat(bounds("tutorial").left).isEqualTo(0.dp)
  }

  @Test
  fun leavesTheNoticeTheRoomAboveTheCard() = runComposeUiTest {
    show(tutorial = 120)

    assertThat(bounds("notice.room").bottom).isEqualTo(280.dp)
  }

  @Test
  fun givesTheNoticeTheWholeMapWithoutACard() = runComposeUiTest {
    show(tutorial = 0)

    assertThat(bounds("notice.room").bottom).isEqualTo(400.dp)
  }

  @Test
  fun leavesTheNoticeHalfOfTheMapUnderAHighCard() = runComposeUiTest {
    show(tutorial = 900)

    assertThat(bounds("tutorial").run { bottom - top }).isEqualTo(200.dp)
  }

  @Test
  fun givesTheCardAllTheHeightItAsksForWithoutANotice() = runComposeUiTest {
    show(tutorial = 1000, notice = 0)

    assertThat(bounds("tutorial").run { bottom - top }).isEqualTo(400.dp)
  }

  private fun ComposeUiTest.cardColorWhilePressed(press: Boolean): Color {
    show(tutorial = 120)
    if (press) {
      onNodeWithTag("map").performMouseInput {
        moveTo(Offset(width - 5f, 5f))
        press()
      }
    }
    return onNodeWithTag("root").captureToImage().toPixelMap()[10, 390]
  }

  @Test
  fun paintsTheCard() = runComposeUiTest {
    assertThat(cardColorWhilePressed(press = false)).isEqualTo(Color.Red)
  }

  @Test
  fun hidesTheCardWhileThePlayerDraws() = runComposeUiTest {
    assertThat(cardColorWhilePressed(press = true)).isNotEqualTo(Color.Red)
  }

  @Test
  fun letsAClickBesideTheCardReachTheMap() = runComposeUiTest {
    show(tutorial = 120)

    onNodeWithTag("map").performMouseInput { click(Offset(width - 5f, height - 5f)) }

    assertThat(mapClicks).isEqualTo(1)
  }
}
