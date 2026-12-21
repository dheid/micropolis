package micropolisj.presentation.compose.rules

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.setting.CityRule
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The dialog keeps exactly the same size, whatever group is chosen and whatever is searched. */
@OptIn(ExperimentalTestApi::class)
class RulesSizeTest {
  private var size = IntSize.Zero

  private fun ComposeUiTest.showMeasured(locale: Locale = Locale.ENGLISH) {
    setContent {
      MicropolisTheme(InterfaceTheme.LIGHT) {
        Box(
          Modifier.wrapContentSize(Alignment.TopStart, unbounded = true)
            .sizeIn(maxWidth = 10_000.dp, maxHeight = 10_000.dp)
            .onSizeChanged { size = it }
        ) {
          CompositionLocalProvider(LocalGuiLocale provides locale) {
            RulesContent(CityRule.entries.toSet(), onSave = {}, onCancel = {})
          }
        }
      }
    }
    waitForIdle()
  }

  private fun ComposeUiTest.sizeAfterSearching(text: String): IntSize {
    onNode(hasSetTextAction()).performTextInput(text)
    waitForIdle()
    return size
  }

  @Test
  fun hasTheSizeOfTheMockup() = runComposeUiTest {
    showMeasured()

    assertThat(size.width).isEqualTo(948)
  }

  @Test
  fun keepsItsSizeAcrossTheGroups() = runComposeUiTest {
    showMeasured()
    val sizes = mutableListOf(size)
    for (group in listOf("City Services", "Disasters", "Traffic and Power", "Growth")) {
      onNode(hasText(group) and isSelectable()).performClick()
      waitForIdle()
      sizes.add(size)
    }

    assertThat(sizes).containsOnly(sizes.first())
  }

  @Test
  fun keepsItsSizeWhileSearchingForManyHits() = runComposeUiTest {
    showMeasured()
    val before = size

    assertThat(sizeAfterSearching("e")).isEqualTo(before)
  }

  @Test
  fun keepsItsSizeWhileSearchingForOneHit() = runComposeUiTest {
    showMeasured()
    val before = size

    assertThat(sizeAfterSearching("woods")).isEqualTo(before)
  }

  @Test
  fun keepsItsSizeWhileSearchingForNothing() = runComposeUiTest {
    showMeasured()
    val before = size

    assertThat(sizeAfterSearching("xyzzy")).isEqualTo(before)
  }

  @Test
  fun keepsItsSizeWhileTheFieldHoldsOnlySpaces() = runComposeUiTest {
    showMeasured()
    val before = size

    assertThat(sizeAfterSearching("  ")).isEqualTo(before)
  }

  @Test
  fun keepsItsSizeInAnotherLanguageWhileSearching() = runComposeUiTest {
    showMeasured(Locale.GERMAN)
    val before = size

    assertThat(sizeAfterSearching("e")).isEqualTo(before)
  }
}
