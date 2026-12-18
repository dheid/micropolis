package micropolisj.presentation.compose.notification

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.foundation.view.MapSource
import micropolisj.gameplay.City
import micropolisj.gameplay.ZoneStatus
import micropolisj.gameplay.event.MicropolisMessage
import micropolisj.presentation.client.notification.NotificationBoard
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.testing.ReleaseProbe
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private val PLACE = CityLocation(30, 24)

private fun mapOf(seed: Long): MapSource = City(Random(seed)).mapSource

private fun residential(): ZoneStatus {
  val zone = ZoneStatus()
  zone.building = 10
  zone.popDensity = 2
  zone.landValue = 6
  zone.crimeLevel = 10
  zone.pollution = 15
  zone.growthRate = 18
  return zone
}

@OptIn(ExperimentalTestApi::class)
class NotificationScreenTest {
  private val board = NotificationBoard(mapOf(1))

  private fun androidx.compose.ui.test.ComposeUiTest.show() {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        NotificationScreen(board) { InterfaceTheme.LIGHT }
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

    board.cityMessage(MicropolisMessage.HIGH_CRIME, PLACE)
    waitForIdle()

    onNodeWithText("Crime Alert!").assertIsDisplayed()
  }

  @Test
  fun showsTheDetailOfAMessage() = runComposeUiTest {
    show()

    board.cityMessage(MicropolisMessage.HIGH_CRIME, PLACE)
    waitForIdle()

    onNodeWithText("Crime in your city is out of hand", substring = true).assertIsDisplayed()
  }

  @Test
  fun showsTheTableOfAQueriedZone() = runComposeUiTest {
    show()

    board.showZoneStatus(PLACE.x, PLACE.y, residential())
    waitForIdle()

    onNodeWithContentDescription("Zone: Residential").assertIsDisplayed()
  }

  @Test
  fun closesWithTheCloseButton() = runComposeUiTest {
    show()
    board.cityMessage(MicropolisMessage.HIGH_CRIME, PLACE)
    waitForIdle()

    onNodeWithText("Close").performClick()

    assertThat(board.isShown).isFalse()
  }

  @Test
  fun showsNothingAfterANewCityReplacesTheOld() = runComposeUiTest {
    show()
    board.cityMessage(MicropolisMessage.HIGH_CRIME, PLACE)
    waitForIdle()

    board.showCity(mapOf(2))
    waitForIdle()

    onAllNodesWithText("Crime Alert!").assertCountEquals(0)
  }

  @Test
  fun releasesTheReplacedCity() = runComposeUiTest {
    show()
    board.cityMessage(MicropolisMessage.HIGH_CRIME, PLACE)
    waitForIdle()
    val probe = ReleaseProbe(checkNotNull(board.getView()).tiles())

    board.showCity(mapOf(2))
    waitForIdle()

    assertThat(probe.isReleased).isTrue()
  }

  @Test
  fun stopsListeningWhenTheComposableLeaves() = runComposeUiTest {
    val shown = androidx.compose.runtime.mutableStateOf(true)
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        if (shown.value) NotificationScreen(board) { InterfaceTheme.LIGHT }
      }
    }
    shown.value = false
    waitForIdle()
    board.cityMessage(MicropolisMessage.HIGH_CRIME, PLACE)

    onAllNodesWithText("Crime Alert!").assertCountEquals(0)
  }
}
