package micropolisj.presentation.compose.evaluation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Optional
import java.util.Random
import micropolisj.gameplay.City
import micropolisj.presentation.client.bestcity.BestCityRow
import micropolisj.presentation.client.bestcity.Lead
import micropolisj.presentation.client.evaluation.EvaluationModel
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class BestCityLineTest {
  private val city = City(Random(1))
  private val row = BestCityRow()
  private lateinit var previous: Locale

  @BeforeEach
  fun useEnglish() {
    previous = Locale.getDefault()
    Locale.setDefault(Locale.ENGLISH)
  }

  @AfterEach
  fun restoreLocale() {
    Locale.setDefault(previous)
  }

  private fun ComposeUiTest.show() {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        EvaluationScreen(EvaluationModel(city.evaluation) { 0 }, city.cityEvents, bestCity = row)
      }
    }
  }

  private fun ComposeUiTest.spoken(): List<String> =
    onNodeWithTag("evaluation.bestCity")
      .fetchSemanticsNode()
      .config[SemanticsProperties.ContentDescription]

  @Test
  fun readsTheRowAsOneSentence() = runComposeUiTest {
    row.show(Optional.of(Lead(1200)))

    show()

    assertThat(spoken()).containsExactly("Compared with your best city: 1,200 points ahead")
  }

  @Test
  fun followsTheRowAsItChanges() = runComposeUiTest {
    row.show(Optional.of(Lead(1200)))
    show()

    runOnIdle { row.show(Optional.of(Lead(-300))) }
    waitForIdle()

    assertThat(spoken()).containsExactly("Compared with your best city: 300 points behind")
  }

  @Test
  fun showsNoRowWithoutALead() = runComposeUiTest {
    show()

    onNode(hasContentDescription("Compared with your best city", substring = true))
      .assertDoesNotExist()
  }

  @Test
  fun dropsTheRowWhenSwitchedOff() = runComposeUiTest {
    row.show(Optional.of(Lead(0)))
    show()

    runOnIdle { row.setOn(false) }
    waitForIdle()

    onNode(hasContentDescription("Compared with your best city", substring = true))
      .assertDoesNotExist()
  }
}
