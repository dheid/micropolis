package micropolisj.presentation.compose.evaluation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import micropolisj.gameplay.City
import micropolisj.gameplay.evaluation.CityProblem
import micropolisj.gameplay.evaluation.EvaluationView
import micropolisj.presentation.client.evaluation.EvaluationModel
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The evaluation shows its shares as bars and its score first, compactly. */
@OptIn(ExperimentalTestApi::class)
class EvaluationLayoutTest {
  private val city = City(Random(1))
  private val named =
    object : EvaluationView by city.evaluation {
      override fun getProblemOrder() = arrayOf(CityProblem.CRIME)

      override fun getProblemVotes() = mapOf(CityProblem.CRIME to 30)
    }

  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      EvaluationScreen(EvaluationModel(named) { 0 }, city.cityEvents)
    }
  }

  @Test
  fun showsThePublicOpinionAsABar() = runComposeUiTest {
    show()

    onNodeWithTag("opinion.bar").assertExists()
  }

  @Test
  fun showsEachProblemWithABar() = runComposeUiTest {
    show()

    onNodeWithTag("problem.bar", useUnmergedTree = true).assertExists()
  }

  @Test
  fun showsTheCityScoreFirst() = runComposeUiTest {
    show()

    assertThat(onNodeWithText("City Score (0–1000)").getUnclippedBoundsInRoot().top)
      .isLessThan(onNodeWithText("Public Opinion").getUnclippedBoundsInRoot().top)
  }
}
