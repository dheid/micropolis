package micropolisj.presentation.compose.status

import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.micropolisColorScheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The segments in the classic mode: shown, but not to be chosen. */
@OptIn(ExperimentalTestApi::class)
class StatusBarLightUnavailableTest {
  private val bar = LightBar(unavailable = CLASSIC_ONLY)

  @Test
  fun disablesTheSegments() = runComposeUiTest {
    bar.show(this)

    onNodeWithContentDescription(ALWAYS_DAY).assertIsNotEnabled()
  }

  @Test
  fun choosesNothingOnAClick() = runComposeUiTest {
    bar.show(this)

    onNodeWithContentDescription(ALWAYS_NIGHT).performClick()

    assertThat(bar.chosen.value).isEqualTo(BY_CLOCK)
  }

  @Test
  fun fillsNoSegmentWithTheAccentColor() = runComposeUiTest {
    bar.show(this)

    val pixels = onNodeWithContentDescription(BY_CLOCK).captureToImage().toPixelMap()

    assertThat(pixels[5, pixels.height / 2])
      .isEqualTo(segmentTrack(micropolisColorScheme(InterfaceTheme.LIGHT)))
  }

  @Test
  fun letsTheKeyboardReachASegment() = runComposeUiTest {
    bar.show(this)

    onNodeWithContentDescription(ALWAYS_DAY).requestFocus()

    onNodeWithContentDescription(ALWAYS_DAY).assertIsFocused()
  }

  @Test
  fun tellsWhyUnderTheFocus() = runComposeUiTest {
    bar.show(this)

    onNodeWithContentDescription(ALWAYS_DAY).requestFocus()
    waitForIdle()

    onNodeWithText(CLASSIC_ONLY).assertExists()
  }

  @Test
  fun tellsWhyUnderThePointer() = runComposeUiTest {
    bar.show(this)

    onNodeWithContentDescription(ALWAYS_DAY).performMouseInput { moveTo(center) }
    mainClock.advanceTimeBy(2_000)

    onNodeWithText(CLASSIC_ONLY).assertExists()
  }
}
