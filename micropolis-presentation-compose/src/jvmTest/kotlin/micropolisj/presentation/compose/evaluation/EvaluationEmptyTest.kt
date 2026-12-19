package micropolisj.presentation.compose.evaluation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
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
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class EvaluationEmptyTest {
  private val city = City(Random(1))

  private fun androidx.compose.ui.test.ComposeUiTest.show(evaluation: EvaluationView) {
    val model = EvaluationModel(evaluation) { 0 }
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        EvaluationScreen(model, city.cityEvents)
      }
    }
  }

  @Test
  fun drawsANeutralBarWhileNobodyVoted() = runComposeUiTest {
    show(city.evaluation)

    onNodeWithTag("opinion.none").assertExists()
  }

  @Test
  fun saysThatNoProblemsAreNamedYet() = runComposeUiTest {
    show(city.evaluation)

    onNodeWithText(HINT).assertExists()
  }

  @Test
  fun dropsTheHintOnceAProblemIsNamed() = runComposeUiTest {
    val named =
      object : EvaluationView by city.evaluation {
        override fun getProblemOrder() = arrayOf(CityProblem.CRIME)

        override fun getProblemVotes() = mapOf(CityProblem.CRIME to 30)
      }

    show(named)

    onNodeWithText(HINT).assertDoesNotExist()
  }

  private companion object {
    const val HINT = "No problems named yet. Residents name them at the yearly evaluation."
  }
}
