package micropolisj.presentation.compose.status

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.setting.MapLight
import micropolisj.presentation.client.status.StatusBarModel
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val BY_CLOCK_SEGMENT = "Light of the Time of Day"
private const val DAY_SEGMENT = "Day"
private const val NIGHT_SEGMENT = "Night"

/** The switch for the light of the map shows the model and reports what the player chooses. */
@OptIn(ExperimentalTestApi::class)
class StatusBarScreenLightTest {
  private val model = StatusBarModel()
  private val chosen = mutableListOf<MapLight>()

  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      MicropolisTheme(InterfaceTheme.LIGHT) {
        Box(Modifier.requiredWidth(STATUS_BAR_WIDTH.dp)) {
          StatusBarScreen(model, {}, {}, { chosen.add(it) })
        }
      }
    }
  }

  @Test
  fun showsTheLightOfTheModel() = runComposeUiTest {
    model.showLight(MapLight.NIGHT, true)

    show()

    onNodeWithContentDescription(NIGHT_SEGMENT).assertIsSelected()
  }

  @Test
  fun followsAChangedLight() = runComposeUiTest {
    model.showLight(MapLight.NIGHT, true)
    show()

    model.showLight(MapLight.DAY, true)
    mainClock.advanceTimeByFrame()

    onNodeWithContentDescription(DAY_SEGMENT).assertIsSelected()
  }

  @Test
  fun reportsTheChosenLight() = runComposeUiTest {
    model.showLight(MapLight.TIME_OF_DAY, true)
    show()

    onNodeWithContentDescription(NIGHT_SEGMENT).performClick()

    assertThat(chosen).containsExactly(MapLight.NIGHT)
  }

  @Test
  fun disablesTheSwitchWhileTheLightCannotChange() = runComposeUiTest {
    model.showLight(MapLight.TIME_OF_DAY, false)

    show()

    onNodeWithContentDescription(DAY_SEGMENT).assertIsNotEnabled()
  }

  @Test
  fun ordersTheTimeOfDayBeforeDayAndNight() = runComposeUiTest {
    show()

    val lefts =
      listOf(BY_CLOCK_SEGMENT, DAY_SEGMENT, NIGHT_SEGMENT).map {
        onNodeWithContentDescription(it).fetchSemanticsNode().positionInRoot.x
      }

    assertThat(lefts).isSorted()
  }
}
