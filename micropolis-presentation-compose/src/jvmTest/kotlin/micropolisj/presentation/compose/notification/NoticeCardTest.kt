package micropolisj.presentation.compose.notification

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.map.MapState
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.City
import micropolisj.gameplay.event.MicropolisMessage
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.client.notification.NotificationBoard
import micropolisj.presentation.client.notification.PlaceShower
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.minimap.FakeViewport
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class NoticeCardTest {
  private val city = City(Random(1))
  private val board = NotificationBoard(city.mapSource, { false }) { GameMode.CLASSIC }
  private val miniMap = MiniMapModel(city.mapSource, FakeViewport())
  private var closed = 0

  private fun ComposeUiTest.show() {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        NoticeCard(
          board,
          PlaceShower(miniMap),
          { InterfaceTheme.LIGHT },
          GraphicsSet.classic(),
          onClosed = { closed++ },
        )
      }
    }
  }

  private fun ComposeUiTest.report(message: MicropolisMessage, place: CityLocation?) {
    show()
    board.cityMessage(message, place, 0)
    waitForIdle()
  }

  @Test
  fun showsNothingWhileNoNoticeIsOpen() = runComposeUiTest {
    show()

    onAllNodesWithTag("notice.card").assertCountEquals(0)
  }

  @Test
  fun isAnnouncedToScreenReaders() = runComposeUiTest {
    report(MicropolisMessage.HIGH_CRIME, null)

    onNodeWithTag("notice.card")
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
  }

  @Test
  fun standsAtTheRightEdge() = runComposeUiTest {
    report(MicropolisMessage.HIGH_CRIME, null)
    val width = onRoot().getUnclippedBoundsInRoot().right
    val card = onNodeWithTag("notice.card").getUnclippedBoundsInRoot()

    assertThat((width - card.right).value).isLessThan(card.left.value)
  }

  @Test
  fun leavesTheInputBesideItToWhatLiesBelow() = runComposeUiTest {
    var clicks = 0
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        Box(Modifier.fillMaxSize()) {
          Box(Modifier.fillMaxSize().clickable { clicks++ }.testTag("below"))
          NoticeCard(board, PlaceShower(miniMap), { InterfaceTheme.LIGHT }, GraphicsSet.classic())
        }
      }
    }
    board.cityMessage(MicropolisMessage.HIGH_CRIME, null, 0)
    waitForIdle()

    onRoot().performMouseInput { click(bottomLeft + Offset(2f, -2f)) }

    assertThat(clicks).isEqualTo(1)
  }

  @Test
  fun showSwitchesTheSmallMapToWhatExplainsTheNotice() = runComposeUiTest {
    report(MicropolisMessage.HIGH_CRIME, null)

    onNodeWithText("Show on Map").performClick()

    assertThat(miniMap.state).isEqualTo(MapState.CRIME_OVERLAY)
  }

  @Test
  fun tellsWhenItIsClosed() = runComposeUiTest {
    report(MicropolisMessage.HIGH_CRIME, null)

    onNodeWithText("Close").performClick()
    waitForIdle()

    assertThat(closed).isEqualTo(1)
  }
}
