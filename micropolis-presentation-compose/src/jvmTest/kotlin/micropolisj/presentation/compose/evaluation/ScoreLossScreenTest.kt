package micropolisj.presentation.compose.evaluation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import micropolisj.gameplay.City
import micropolisj.gameplay.evaluation.EvaluationView
import micropolisj.gameplay.evaluation.ScoreLoss
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.evaluation.EvaluationModel
import micropolisj.presentation.compose.LocalGuiLocale
import org.junit.jupiter.api.Test

private const val LINE = "Also costs points: zones without power"
private const val START = "Also costs points"

/** The line below the problems with what else costs the city the most points (#1382). */
@OptIn(ExperimentalTestApi::class)
class ScoreLossScreenTest {
  private val city = City(Random(1))
  private var loss = ScoreLoss.UNPOWERED_ZONES
  private val view =
    object : EvaluationView by city.evaluation {
      override fun getGreatestLoss() = loss
    }
  private val model = EvaluationModel.create(view, city.settings, city.census)

  private fun ComposeUiTest.show(mode: GameMode) {
    city.settings.setMode(mode)
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        EvaluationScreen(model, city.cityEvents)
      }
    }
  }

  @Test
  fun namesTheGreatestLoss() = runComposeUiTest {
    show(GameMode.MODERN)

    onNodeWithText(LINE).assertExists()
  }

  @Test
  fun hasNoLineWithoutALoss() = runComposeUiTest {
    loss = ScoreLoss.NONE
    show(GameMode.MODERN)

    onNodeWithText(START, substring = true).assertDoesNotExist()
  }

  @Test
  fun hasNoLineInTheClassicMode() = runComposeUiTest {
    show(GameMode.CLASSIC)

    onNodeWithText(START, substring = true).assertDoesNotExist()
  }
}
