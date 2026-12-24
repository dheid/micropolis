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
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.foundation.timing.WindDirection
import micropolisj.presentation.client.status.LongestValues
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.guiText

internal const val AMPLE_WIDTH = 2000
internal val DEMAND_WIDTH = 42.dp
private val DEMAND_HEIGHT = 44.dp
internal val LANGUAGES = listOf("en", "bn", "de", "es", "fr", "hi", "ja", "pt-BR", "sv", "zh-CN")
// all three segments, because their width is what the bar has to spare
private val LIGHT =
  LightChoices("Light", LightIcon.entries.map { LightChoice(it.name, it, it == LightIcon.SUN) {} })
internal val PROGRESS = ProgressTexts("To Megalopolis", "394,921 more", "", 0.5f)

/** How wide the parts of a bar came out. */
internal data class Widths(
  /** The population with its label, the last of the values. */
  val population: Float,
  /** The button of the fastest speed. */
  val speed: Float,
  /** The demand gauge, the first part a narrow bar squeezes. */
  val demand: Float,
  /** Whether the segments for the light are there. */
  val light: Boolean,
  /** Whether the progress to the next class is there. */
  val progress: Boolean,
)

/** What a bar shows beside its values, for measuring it. */
internal data class Bar(
  val width: Int,
  val cityName: String = "New City",
  val progress: ProgressTexts? = null,
  val light: Boolean = false,
  val batterySaving: Boolean = false,
  val wind: Boolean = false,
)

// one bar that changes its language, because each scene loads all fonts of the system again
@OptIn(ExperimentalTestApi::class)
internal fun widths(languages: List<String>, bar: Bar): List<Widths> {
  val widths = mutableListOf<Widths>()
  runComposeUiTest {
    var language by mutableStateOf(languages.first())
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.forLanguageTag(language)) {
        MicropolisTheme(InterfaceTheme.LIGHT) {
          Box(Modifier.requiredWidth(bar.width.dp)) {
            StatusBarContent(
              StatusTexts(
                bar.cityName,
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
                statusSlots(LongestValues.ofDefaultLocale())
                  .copy(winds = WindDirection.entries.map { guiText("status.wind.${it.name}") }),
                batterySaving = if (bar.batterySaving) guiText("main.battery_saver") else "",
                progress = bar.progress,
                wind =
                  if (bar.wind) {
                    WindTexts(WindDirection.EAST, guiText("status.wind.EAST"))
                  } else {
                    null
                  },
              ),
              List(6) { SpeedChoice("speed $it", it, false) {} },
              demand = { Box(Modifier.size(DEMAND_WIDTH, DEMAND_HEIGHT).testTag("demand")) },
              light = if (bar.light) LIGHT else null,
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
          onAllNodesWithContentDescription("Light").fetchSemanticsNodes().isNotEmpty(),
          onAllNodesWithText("To Megalopolis").fetchSemanticsNodes().isNotEmpty(),
        )
    }
  }
  return widths
}

internal fun populations(languages: List<String>, bar: Bar): List<Float> =
  widths(languages, bar).map(Widths::population)
