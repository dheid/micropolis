package micropolisj.presentation.compose.status

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.status.LongestValues
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.guiText
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val AMPLE_WIDTH = 2000
private val DEMAND_WIDTH = 42.dp
private val DEMAND_HEIGHT = 44.dp
private const val NARROW_WIDTH = 800
private val LANGUAGES = listOf("en", "bn", "de", "es", "fr", "hi", "ja", "pt-BR", "sv", "zh-CN")

@OptIn(ExperimentalTestApi::class)
class StatusBarWidthTest {
  /** How wide the parts of a bar came out. */
  private class Widths(
    /** The population with its label, the last of the values. */
    val population: Float,
    /** The button of the fastest speed. */
    val speed: Float,
    /** The demand gauge, the first part a narrow bar squeezes. */
    val demand: Float,
  )

  // one bar that changes its language, because each scene loads all fonts of the system again
  private fun widths(
    languages: List<String>,
    barWidth: Int,
    cityName: String = "New City",
    progress: ProgressTexts? = null,
  ): List<Widths> {
    val widths = mutableListOf<Widths>()
    runComposeUiTest {
      var language by mutableStateOf(languages.first())
      setContent {
        CompositionLocalProvider(LocalGuiLocale provides Locale.forLanguageTag(language)) {
          MicropolisTheme(InterfaceTheme.LIGHT) {
            Box(Modifier.requiredWidth(barWidth.dp)) {
              StatusBarContent(
                StatusTexts(
                  cityName,
                  "Megalopolis · Medium",
                  guiText("main.date_label"),
                  "Sep 1900",
                  guiText("main.funds_label"),
                  "$20,000",
                  "",
                  guiText("main.cash_flow_label"),
                  "+$1,000/yr",
                  "",
                  guiText("main.population_label"),
                  "100,000",
                  "",
                  "",
                  statusSlots(LongestValues.ofDefaultLocale()),
                  progress = progress,
                ),
                List(6) { SpeedChoice("speed $it", it, false) {} },
                demand = {
                  Box(Modifier.size(DEMAND_WIDTH, DEMAND_HEIGHT).testTag("demand"))
                },
                onOpenBudget = {},
              )
            }
          }
        }
      }
      languages.forEach {
        language = it
        waitForIdle()
        widths +=
          Widths(
            onNodeWithText("100,000").getUnclippedBoundsInRoot().width.value,
            onNodeWithContentDescription("speed 5").getUnclippedBoundsInRoot().width.value,
            onNodeWithTag("demand").getUnclippedBoundsInRoot().width.value,
          )
      }
    }
    return widths
  }

  private fun populations(
    languages: List<String>,
    barWidth: Int,
    cityName: String = "New City",
    progress: ProgressTexts? = null,
  ): List<Float> = widths(languages, barWidth, cityName, progress).map(Widths::population)

  // a window of 1600 pixels at an interface size of 200 %
  @Test
  fun aNarrowBarShowsDateFundsPopulationAndDemandWholeInEveryLanguage() {
    val whole = populations(LANGUAGES, AMPLE_WIDTH, cityName = "")

    assertThat(widths(LANGUAGES, NARROW_WIDTH, cityName = "").map { it.population to it.demand })
      .isEqualTo(whole.map { it to DEMAND_WIDTH.value })
  }

  @Test
  fun everyLanguageLeavesRoomForAllValues() {
    assertThat(populations(LANGUAGES, STATUS_BAR_WIDTH))
      .isEqualTo(populations(LANGUAGES, AMPLE_WIDTH))
  }

  @Test
  fun theProgressToTheNextClassLeavesRoomForAllValues() {
    val progress = ProgressTexts("To Megalopolis", "394,921 more", "", 0.5f)

    assertThat(populations(LANGUAGES, STATUS_BAR_WIDTH, progress = progress))
      .isEqualTo(populations(LANGUAGES, AMPLE_WIDTH))
  }

  // as wider fonts do, a long name leaves less room than the bar has
  @Test
  fun aLongNameGivesWayToTheValues() {
    val german = listOf("de")

    assertThat(populations(german, STATUS_BAR_WIDTH, "Llanfairpwllgwyngyll upon Micropolis"))
      .isEqualTo(populations(german, AMPLE_WIDTH))
  }

  @Test
  fun aNarrowBarCutsValuesAndKeepsTheSpeeds() {
    assertThat(widths(listOf("en"), NARROW_WIDTH).single().speed).isEqualTo(38f)
  }
}
