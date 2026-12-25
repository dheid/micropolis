package micropolisj.presentation.compose.status

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import java.util.Random
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.City
import micropolisj.gameplay.setting.CityRule
import micropolisj.gameplay.setting.GameMode
import micropolisj.gameplay.simulation.SimulationTime
import micropolisj.presentation.client.status.StatusBarModel
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

private const val WIDE_WIDTH = 1600
private const val NARROW_BAR_WIDTH = 900
private const val TEXT = "Wind to the East"

/** The wind in the status bar. */
@OptIn(ExperimentalTestApi::class)
class StatusBarWindTest {
  private val model = StatusBarModel()

  @BeforeEach
  fun useEnglish() {
    Locale.setDefault(Locale.ENGLISH)
  }

  private fun showWindOfAModernCity() {
    val settings = City(Random(1)).settings
    settings.setMode(GameMode.MODERN)
    settings.switchRule(CityRule.WIND_DRIFTS_POLLUTION, true)
    model.showWind(settings.options)
  }

  private fun ComposeUiTest.showBar(width: Int) = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      MicropolisTheme(InterfaceTheme.LIGHT) {
        Box(Modifier.requiredWidth(width.dp)) { StatusBarScreen(model, {}, {}) }
      }
    }
  }

  @Test
  fun saysWhereTheWindBlows() = runComposeUiTest {
    showWindOfAModernCity()
    showBar(WIDE_WIDTH)

    onNodeWithText(TEXT, useUnmergedTree = true).assertExists()
  }

  @Test
  fun describesTheArrowOfANarrowBar() = runComposeUiTest {
    showWindOfAModernCity()
    showBar(NARROW_BAR_WIDTH)

    onNodeWithContentDescription(TEXT).assertExists()
  }

  @Test
  fun leavesTheWordsOutOfANarrowBar() = runComposeUiTest {
    showWindOfAModernCity()
    showBar(NARROW_BAR_WIDTH)

    onNodeWithText(TEXT, useUnmergedTree = true).assertDoesNotExist()
  }

  @Test
  fun showsNoWindWhileItHasNoEffect() = runComposeUiTest {
    showBar(WIDE_WIDTH)

    onNodeWithContentDescription(TEXT).assertDoesNotExist()
  }

  private fun ComposeUiTest.top(text: String) =
    onNodeWithText(text, useUnmergedTree = true).getUnclippedBoundsInRoot().top

  @Test
  fun keepsTheFundsInPlaceWhenTheWindTurns() = runComposeUiTest {
    showWindOfAModernCity()
    showBar(WIDE_WIDTH)

    // the first month of each of the four directions
    val lefts =
      listOf(0, 12, 20, 28).map { week ->
        model.showCensus(FixedTime(week), 0)
        waitForIdle()
        onNodeWithText("Funds", useUnmergedTree = true).getUnclippedBoundsInRoot().left
      }

    assertThat(lefts.distinct()).hasSize(1)
  }

  @Test
  fun writesTheWordsInTheLineOfTheCaptions() = runComposeUiTest {
    showWindOfAModernCity()
    showBar(WIDE_WIDTH)

    assertThat(top(TEXT)).isEqualTo(top("Date"))
  }

  @Test
  fun keepsTheValueOfTheDateInLineBelowTheArrow() = runComposeUiTest {
    showWindOfAModernCity()
    model.showCensus(FixedTime(0), 5)
    showBar(NARROW_BAR_WIDTH)

    assertThat(top("Jan 1900")).isEqualTo(top("5"))
  }
}

private class FixedTime(private val week: Int) : SimulationTime {
  override fun getCityTime() = week

  override fun getFrames() = 0L

  override fun getAcycle() = 0

  override fun isBudgetTime() = false
}
