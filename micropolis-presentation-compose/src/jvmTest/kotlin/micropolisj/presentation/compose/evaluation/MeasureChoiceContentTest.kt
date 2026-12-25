package micropolisj.presentation.compose.evaluation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.presentation.client.evaluation.CityMeasure
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val LIMIT = "Choose up to three."

/** The dialog in which the player chooses their measures. */
@OptIn(ExperimentalTestApi::class)
class MeasureChoiceContentTest {
  private val harness = MeasuresHarness()
  private var closed = 0

  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      MeasureChoiceContent(harness.section) { closed++ }
    }
  }

  private fun chooseThree() {
    harness.chosen.choose(CityMeasure.CRIME)
    harness.chosen.choose(CityMeasure.TRAFFIC)
    harness.chosen.choose(CityMeasure.FUNDS)
  }

  @Test
  fun hasACheckBoxForEveryMeasure() = runComposeUiTest {
    show()

    assertThat(onAllNodes(isToggleable()).fetchSemanticsNodes()).hasSize(6)
  }

  @Test
  fun refusesAFourthWithANote() = runComposeUiTest {
    chooseThree()
    show()

    measureBox("Pollution").performClick()

    onNodeWithText(LIMIT).assertExists()
  }

  @Test
  fun leavesTheRefusedBoxUnchecked() = runComposeUiTest {
    chooseThree()
    show()

    measureBox("Pollution").performClick()

    measureBox("Pollution").assertIsOff()
  }

  @Test
  fun dropsTheNoteOnceAMeasureIsTakenBack() = runComposeUiTest {
    chooseThree()
    show()
    measureBox("Pollution").performClick()

    measureBox("Crime").performClick()

    onNodeWithText(LIMIT).assertDoesNotExist()
  }

  @Test
  fun theSpaceBarChecksAMeasure() = runComposeUiTest {
    show()
    measureBox("Land Value").requestFocus()

    measureBox("Land Value").performKeyInput { pressKey(Key.Spacebar) }

    assertThat(harness.chosen.get()).containsExactly(CityMeasure.LAND_VALUE)
  }

  @Test
  fun escapeCloses() = runComposeUiTest {
    show()

    onRoot().performKeyInput { pressKey(Key.Escape) }

    assertThat(closed).isEqualTo(1)
  }
}
