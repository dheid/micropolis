package micropolisj.presentation.compose.evaluation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import micropolisj.gameplay.City
import micropolisj.gameplay.evaluation.CityProblem
import micropolisj.gameplay.evaluation.EvaluationView
import micropolisj.presentation.client.evaluation.EvaluationModel
import micropolisj.presentation.client.evaluation.ProblemChanges
import micropolisj.presentation.client.evaluation.ScoreLossLine
import micropolisj.presentation.client.evaluation.TripShare
import micropolisj.presentation.client.text.HousingWording
import micropolisj.presentation.compose.LocalGuiLocale
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** How each problem changed since last year, in its row of the evaluation (#1295). */
@OptIn(ExperimentalTestApi::class)
class ProblemChangeScreenTest {
  private val city = City(Random(1))
  private val before = Locale.getDefault()

  @BeforeEach
  fun english() {
    Locale.setDefault(Locale.ENGLISH)
  }

  @AfterEach
  fun restore() {
    Locale.setDefault(before)
  }

  private fun ComposeUiTest.show(changes: Map<CityProblem, Int>) {
    val view =
      object : EvaluationView by city.evaluation {
        override fun getProblemOrder() = arrayOf(CityProblem.CRIME)

        override fun getProblemVotes() = mapOf(CityProblem.CRIME to 30)

        override fun getProblemVoteChanges() = changes
      }
    val model =
      EvaluationModel(
        view,
        { 0 },
        TripShare(FakeTrips(0, 0), { false }),
        HousingWording.costs(),
        ProblemChanges { true },
        ScoreLossLine.hidden(),
      )
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        EvaluationScreen(model, city.cityEvents)
      }
    }
  }

  @Test
  fun showsTheNumberOfPoints() = runComposeUiTest {
    show(mapOf(CityProblem.CRIME to -9))

    onNodeWithText("-9", useUnmergedTree = true, substring = true).assertExists()
  }

  @Test
  fun saysTheChangeToScreenReaders() = runComposeUiTest {
    show(mapOf(CityProblem.CRIME to -9))

    onNode(hasContentDescription("9 points fewer than last year.")).assertExists()
  }

  @Test
  fun pointsDownForFewerVotes() = runComposeUiTest {
    show(mapOf(CityProblem.CRIME to -9))

    onNodeWithTag("problem.change.down", useUnmergedTree = true).assertExists()
  }

  @Test
  fun pointsUpForMoreVotes() = runComposeUiTest {
    show(mapOf(CityProblem.CRIME to 5))

    onNodeWithTag("problem.change.up", useUnmergedTree = true).assertExists()
  }

  @Test
  fun showsNoArrowWhileNothingChanged() = runComposeUiTest {
    show(mapOf(CityProblem.CRIME to 0))

    onNodeWithTag("problem.change.same", useUnmergedTree = true).assertExists()
  }

  @Test
  fun leavesTheChangeOutWhileItIsUnknown() = runComposeUiTest {
    show(emptyMap())

    val anyChange =
      SemanticsMatcher("a change") {
        it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("problem.change") == true
      }
    onAllNodes(anyChange, useUnmergedTree = true).assertCountEquals(0)
  }
}
