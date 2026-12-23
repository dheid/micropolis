package micropolisj.presentation.compose.notification

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.foundation.view.MapSource
import micropolisj.gameplay.City
import micropolisj.gameplay.event.MicropolisMessage
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.client.notification.NotificationBoard
import micropolisj.presentation.client.notification.PlaceShower
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.minimap.FakeViewport
import micropolisj.testing.ReleaseProbe
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private val PLACE = CityLocation(30, 24)

private fun mapOf(seed: Long): MapSource = City(Random(seed)).mapSource

@OptIn(ExperimentalTestApi::class)
private val shower = PlaceShower(MiniMapModel(City(Random(1)).mapSource, FakeViewport()))

class NotificationScreenTest {
  private val board = NotificationBoard(mapOf(1), { false }) { GameMode.CLASSIC }

  private fun androidx.compose.ui.test.ComposeUiTest.show() {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        NotificationScreen(board, shower, GraphicsSet.classic()) { InterfaceTheme.LIGHT }
      }
    }
  }

  @Test
  fun showsNothingWhileNoNotificationIsOpen() = runComposeUiTest {
    show()

    onAllNodesWithText("Close").assertCountEquals(0)
  }

  @Test
  fun showsTheHeadingOfAMessage() = runComposeUiTest {
    show()

    board.cityMessage(MicropolisMessage.HIGH_CRIME, PLACE, 0)
    waitForIdle()

    onNodeWithText("Crime Alert!").assertIsDisplayed()
  }

  @Test
  fun showsTheDetailOfAMessage() = runComposeUiTest {
    show()

    board.cityMessage(MicropolisMessage.HIGH_CRIME, PLACE, 0)
    waitForIdle()

    onNodeWithText("Crime in your city is out of hand", substring = true).assertIsDisplayed()
  }

  @Test
  fun closesWithTheCloseButton() = runComposeUiTest {
    show()
    board.cityMessage(MicropolisMessage.HIGH_CRIME, PLACE, 0)
    waitForIdle()

    onNodeWithText("Close").performClick()

    assertThat(board.isShown).isFalse()
  }

  @Test
  fun showsNothingAfterANewCityReplacesTheOld() = runComposeUiTest {
    show()
    board.cityMessage(MicropolisMessage.HIGH_CRIME, PLACE, 0)
    waitForIdle()

    board.showCity(mapOf(2))
    waitForIdle()

    onAllNodesWithText("Crime Alert!").assertCountEquals(0)
  }

  @Test
  fun releasesTheReplacedCity() = runComposeUiTest {
    show()
    board.cityMessage(MicropolisMessage.HIGH_CRIME, PLACE, 0)
    waitForIdle()
    val probe = ReleaseProbe(checkNotNull(board.getView()).city())

    board.showCity(mapOf(2))
    waitForIdle()

    assertThat(probe.isReleased).isTrue()
  }

  @Test
  fun stopsListeningWhenTheComposableLeaves() = runComposeUiTest {
    val shown = androidx.compose.runtime.mutableStateOf(true)
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        if (shown.value)
          NotificationScreen(board, shower, GraphicsSet.classic()) { InterfaceTheme.LIGHT }
      }
    }
    shown.value = false
    waitForIdle()
    board.cityMessage(MicropolisMessage.HIGH_CRIME, PLACE, 0)

    onAllNodesWithText("Crime Alert!").assertCountEquals(0)
  }
}
