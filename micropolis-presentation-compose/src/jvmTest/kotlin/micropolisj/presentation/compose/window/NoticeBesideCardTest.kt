package micropolisj.presentation.compose.window

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.util.Locale
import java.util.Random
import micropolisj.foundation.map.CityLocation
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
import micropolisj.presentation.compose.notification.NoticeCard
import micropolisj.presentation.compose.tutorial.LessonFixture
import micropolisj.presentation.compose.tutorial.TutorialCard
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

// the heading of a notice without its preview of the map begins above this
private val UNDER_A_PREVIEW = 120.dp

/** The preview of the map in a notice, with and without the card of the tutorial on the map. */
@OptIn(ExperimentalTestApi::class)
class NoticeBesideCardTest {
  private val city = City(Random(1))
  private val board = NotificationBoard(city.mapSource, { false }) { GameMode.MODERN }
  private val shower = PlaceShower(MiniMapModel(city.mapSource, FakeViewport()))
  private val lesson = LessonFixture()

  private fun ComposeUiTest.headingTop(height: Int): Dp {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        Box(Modifier.requiredSize(600.dp, height.dp)) {
          MapWithNotice(
            map = { Box(Modifier.fillMaxSize()) },
            notice = {
              NoticeCard(board, shower, { InterfaceTheme.LIGHT }, GraphicsSet.classic())
            },
            tutorial = {
              TutorialCard(lesson.tutorial, { InterfaceTheme.LIGHT }, lessonText = { it })
            },
          )
        }
      }
    }
    board.cityMessage(MicropolisMessage.MONSTER_REPORT, CityLocation(30, 24), 0)
    waitForIdle()
    return onNodeWithText("Monster Attack!", substring = true).getUnclippedBoundsInRoot().top
  }

  @Test
  fun keepsThePreviewOfALowNoticeWithoutACard() = runComposeUiTest {
    assertThat(headingTop(height = 360)).isGreaterThan(UNDER_A_PREVIEW)
  }

  @Test
  fun leavesThePreviewOfALowNoticeOutAboveTheCardOfAStep() = runComposeUiTest {
    lesson.start()

    assertThat(headingTop(height = 500)).isLessThan(UNDER_A_PREVIEW)
  }

  @Test
  fun leavesThePreviewOfALowNoticeOutAboveTheCardOfAnEndedLesson() = runComposeUiTest {
    lesson.start().tutorial.cityReplaced()

    assertThat(headingTop(height = 420)).isLessThan(UNDER_A_PREVIEW)
  }

  @Test
  fun keepsThePreviewAboveTheCardWhereThereIsRoom() = runComposeUiTest {
    lesson.start()

    assertThat(headingTop(height = 800)).isGreaterThan(UNDER_A_PREVIEW)
  }
}
