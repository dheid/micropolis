package micropolisj.presentation.compose.chronicle

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.City
import micropolisj.gameplay.setting.CityRule
import micropolisj.gameplay.setting.GameMode
import micropolisj.gameplay.statistics.ChronicleEvent
import micropolisj.presentation.client.text.HousingWording
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class HousingShortageChronicleScreenTest {
  private val city = City(Random(1)).also { it.settings.setMode(GameMode.MODERN) }

  @Test
  fun rewordsTheMomentWhenTheRuleIsSwitched() = runComposeUiTest {
    city.settings.switchRule(CityRule.HOUSING_FROM_DEMAND, false)
    city.history.chronicle.enter(ChronicleEvent.HOUSING_SOLVED, 0)
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        MicropolisTheme(InterfaceTheme.LIGHT) {
          ChronicleScreen(
            city.history.chronicle,
            city.cityEvents,
            HousingWording.forCity(city::getSettings),
          )
        }
      }
    }

    city.settings.switchRule(CityRule.HOUSING_FROM_DEMAND, true)

    onNodeWithText("Solved a major problem: the housing shortage.").assertExists()
  }
}
