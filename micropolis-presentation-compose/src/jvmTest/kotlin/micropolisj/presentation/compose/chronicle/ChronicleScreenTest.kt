package micropolisj.presentation.compose.chronicle

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import java.util.Locale
import java.util.Random
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.City
import micropolisj.gameplay.statistics.ChronicleEvent
import micropolisj.presentation.client.text.HousingWording
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class ChronicleScreenTest {
  private val city = City(Random(1))
  private val chronicle = city.history.chronicle
  private val copied = mutableListOf<String>()

  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      MicropolisTheme(InterfaceTheme.LIGHT) {
        ChronicleScreen(chronicle, city.cityEvents, HousingWording.costs()) { copied.add(it) }
      }
    }
  }

  private fun twoMoments() {
    chronicle.enter(ChronicleEvent.FOUNDED, 0)
    chronicle.enter(ChronicleEvent.TOWN, 100)
  }

  private fun ComposeUiTest.press(keys: List<Key>) {
    onNodeWithTag("chronicle").requestFocus()
    onNodeWithTag("chronicle").performKeyInput { keys.forEach { pressKey(it) } }
  }

  @Test
  fun saysWhatWillBeRecorded() = runComposeUiTest {
    show()

    onNodeWithText("Important moments of your city will be recorded here.").assertExists()
  }

  @Test
  fun showsAMomentWithTheSizeItTook() = runComposeUiTest {
    twoMoments()
    show()

    onNodeWithText("2,000 citizens").assertExists()
  }

  @Test
  fun showsAMomentThatHappensWhileItIsOpen() = runComposeUiTest {
    show()
    runOnIdle { city.disasters.tornado() }

    onNodeWithText("Survived a tornado.").assertExists()
  }

  @Test
  fun selectsTheNextOlderMomentWithTheDownArrow() = runComposeUiTest {
    twoMoments()
    show()
    press(listOf(Key.DirectionDown))

    onNodeWithText("The city was founded.").assertIsSelected()
  }

  @Test
  fun selectsTheNewestMomentAgainWithHome() = runComposeUiTest {
    twoMoments()
    show()
    press(listOf(Key.DirectionDown, Key.MoveHome))

    onNodeWithText("Became a town.").assertIsSelected()
  }

  @Test
  fun copiesTheSelectedMoment() = runComposeUiTest {
    twoMoments()
    show()
    onNodeWithTag("chronicle").requestFocus()
    onNodeWithTag("chronicle").performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.C) } }

    runOnIdle {
      assertThat(copied).singleElement().asString().endsWith("Became a town. (2,000 citizens)")
    }
  }
}
