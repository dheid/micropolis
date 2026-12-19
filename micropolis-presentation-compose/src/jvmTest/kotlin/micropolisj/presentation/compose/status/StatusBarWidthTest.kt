package micropolisj.presentation.compose.status

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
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
  // the width of the population with its label, the last of the values, and of the fastest speed
  private fun widths(
    language: String,
    barWidth: Int,
    cityName: String = "New City",
  ): Pair<Float, Float> {
    var widths = 0f to 0f
    runComposeUiTest {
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
                ),
                List(6) { SpeedChoice("speed $it", it, false) {} },
                demand = { Box(Modifier.size(DEMAND_WIDTH, DEMAND_HEIGHT)) },
                onOpenBudget = {},
              )
            }
          }
        }
      }
      widths =
        onNodeWithText("100,000").getUnclippedBoundsInRoot().width.value to
          onNodeWithContentDescription("speed 5").getUnclippedBoundsInRoot().width.value
    }
    return widths
  }

  @Test
  fun everyLanguageLeavesRoomForAllValues() {
    assertThat(LANGUAGES.map { widths(it, STATUS_BAR_WIDTH).first })
      .isEqualTo(LANGUAGES.map { widths(it, AMPLE_WIDTH).first })
  }

  // as wider fonts do, a long name leaves less room than the bar has
  @Test
  fun aLongNameGivesWayToTheValues() {
    assertThat(widths("de", STATUS_BAR_WIDTH, "Llanfairpwllgwyngyll upon Micropolis").first)
      .isEqualTo(widths("de", AMPLE_WIDTH).first)
  }

  @Test
  fun aNarrowBarCutsValuesAndKeepsTheSpeeds() {
    assertThat(widths("en", NARROW_WIDTH).second).isEqualTo(38f)
  }
}
