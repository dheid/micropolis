package micropolisj.presentation.compose.status

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.unit.dp
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.MicropolisTheme

internal const val LIGHT_GROUP = "Light of the map"
internal const val BY_CLOCK = "Follow the time of day"
internal const val ALWAYS_DAY = "Always day"
internal const val ALWAYS_NIGHT = "Always night"
internal const val CLASSIC_ONLY = "Only in the modern mode"

private val TEXTS =
  StatusTexts(
    "",
    "",
    "Date",
    "Jan 1900",
    "Funds",
    "$1",
    "Funds $1",
    "Last Year",
    "+$1",
    "+$1",
    "Population",
    "1",
    "Budget",
    "Speed",
    StatusSlots(emptyList(), emptyList(), emptyList(), emptyList()),
  )

/** A status bar with the light, whose first segment is chosen until another is. */
@OptIn(ExperimentalTestApi::class)
internal class LightBar(private val unavailable: String = "") {
  val chosen = mutableStateOf(BY_CLOCK)
  val theme = mutableStateOf(InterfaceTheme.LIGHT)

  private fun light(): LightChoices =
    LightChoices(
      LIGHT_GROUP,
      listOf(
          BY_CLOCK to LightIcon.CLOCK,
          ALWAYS_DAY to LightIcon.SUN,
          ALWAYS_NIGHT to LightIcon.MOON,
        )
        .map { (name, icon) ->
          LightChoice(name, icon, chosen.value == name) { chosen.value = name }
        },
      unavailable,
    )

  fun show(test: ComposeUiTest, width: Int = STATUS_BAR_WIDTH) = test.setContent {
    MicropolisTheme(theme.value) {
      Box(Modifier.requiredWidth(width.dp)) {
        StatusBarContent(
          TEXTS,
          listOf(SpeedChoice("Pause", 0, false) {}, SpeedChoice("Fast", 2, true) {}),
          light = light(),
        ) {}
      }
    }
  }
}
