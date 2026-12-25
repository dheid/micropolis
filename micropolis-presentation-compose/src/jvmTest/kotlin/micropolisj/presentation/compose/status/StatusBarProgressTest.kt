package micropolisj.presentation.compose.status

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.simulation.SimulationTime
import micropolisj.presentation.client.status.StatusBarModel
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** The indicator for the next city class in the status bar. */
@OptIn(ExperimentalTestApi::class)
class StatusBarProgressTest {
  private val model = StatusBarModel()

  @BeforeEach
  fun countSomeResidents() {
    Locale.setDefault(Locale.ENGLISH)
    model.showCensus(
      object : SimulationTime {
        override fun getCityTime() = 0

        override fun getFrames() = 0L

        override fun getAcycle() = 0

        override fun isBudgetTime() = false
      },
      1500,
    )
  }

  private fun ComposeUiTest.showBar(width: Int = STATUS_BAR_WIDTH) = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      MicropolisTheme(InterfaceTheme.LIGHT) {
        Box(Modifier.requiredWidth(width.dp)) { StatusBarScreen(model, {}, {}) }
      }
    }
  }

  @Test
  fun showsTheMissingResidents() = runComposeUiTest {
    model.showCityClassProgress(true)
    showBar()

    onNodeWithText("501 more", useUnmergedTree = true).assertExists()
  }

  @Test
  fun saysTheWholeSentenceToScreenReaders() = runComposeUiTest {
    model.showCityClassProgress(true)
    showBar()

    onNodeWithContentDescription("501 more residents to Town.").assertExists()
  }

  @Test
  fun showsNothingWhileSwitchedOff() = runComposeUiTest {
    showBar()

    onNodeWithText("501 more", useUnmergedTree = true).assertDoesNotExist()
  }

  @Test
  fun leavesItOutInANarrowBar() = runComposeUiTest {
    model.showCityClassProgress(true)
    showBar(width = 800)

    onNodeWithText("501 more", useUnmergedTree = true).assertDoesNotExist()
  }
}
