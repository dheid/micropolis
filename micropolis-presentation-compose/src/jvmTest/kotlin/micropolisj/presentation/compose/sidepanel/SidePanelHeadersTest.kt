package micropolisj.presentation.compose.sidepanel

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.City
import micropolisj.presentation.client.evaluation.EvaluationModel
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.client.notification.MessageLog
import micropolisj.presentation.client.notification.NotificationBoard
import micropolisj.presentation.client.sidepanel.SidePanelState
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.minimap.FakeViewport
import micropolisj.presentation.compose.setContentInSidePanelSize
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The headers of the cards carry what the mockup puts there: the map groups and the score. */
@OptIn(ExperimentalTestApi::class)
class SidePanelHeadersTest {
  private val city = City(Random(1))
  private val model = EvaluationModel(city.evaluation) { 0 }

  private fun ComposeUiTest.show() = setContentInSidePanelSize {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      SidePanelScreen(
        SidePanelState(),
        MiniMapModel(city.mapSource, FakeViewport()),
        MessageLog(),
        ShownEvaluation(model, city.cityEvents),
        NotificationBoard(city.mapSource),
      ) {
        InterfaceTheme.LIGHT
      }
    }
  }

  @Test
  fun putsTheMapGroupsBesideTheMiniMapHeader() = runComposeUiTest {
    show()

    assertThat(onNodeWithText("Overlays").getUnclippedBoundsInRoot().top)
      .isLessThan(onNodeWithTag("fold.side.mini_map").getUnclippedBoundsInRoot().bottom)
  }

  @Test
  fun showsTheScoreInTheEvaluationHeader() = runComposeUiTest {
    show()

    assertThat(onNodeWithContentDescription(SCORE, substring = true).getUnclippedBoundsInRoot().top)
      .isLessThan(onNodeWithTag("fold.side.evaluation").getUnclippedBoundsInRoot().bottom)
  }

  @Test
  fun keepsTheScoreWhileTheEvaluationIsFolded() = runComposeUiTest {
    show()
    onNodeWithTag("fold.side.evaluation").performClick()

    onNodeWithContentDescription(SCORE, substring = true).assertExists()
  }

  private companion object {
    const val SCORE = "City Score (0–1000)"
  }
}
