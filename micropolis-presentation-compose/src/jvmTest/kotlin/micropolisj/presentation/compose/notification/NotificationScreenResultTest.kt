package micropolisj.presentation.compose.notification

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import java.util.concurrent.atomic.AtomicInteger
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.City
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.client.notification.Notice
import micropolisj.presentation.client.notification.NoticeKind
import micropolisj.presentation.client.notification.NotificationBoard
import micropolisj.presentation.client.notification.PlaceShower
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.minimap.FakeViewport
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The button of the notice about a result. */
@OptIn(ExperimentalTestApi::class)
class NotificationScreenResultTest {
  private val city = City(Random(1))

  private val board = NotificationBoard(city.mapSource, { false }) { GameMode.MODERN }

  private val shower = PlaceShower(MiniMapModel(city.mapSource, FakeViewport()))

  @Test
  fun showsTheHighscoresWithTheButtonOfAResult() = runComposeUiTest {
    val shown = AtomicInteger()
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        NotificationScreen(board, shower, GraphicsSet.classic()) { InterfaceTheme.LIGHT }
      }
    }
    board.announceResult(
      { Notice("First Result", "", "35 points.", "", NoticeKind.MILESTONE, null, "") },
      { shown.incrementAndGet() },
    )
    waitForIdle()

    onNodeWithText("Show Highscores").performClick()

    assertThat(shown.get()).isEqualTo(1)
  }
}
