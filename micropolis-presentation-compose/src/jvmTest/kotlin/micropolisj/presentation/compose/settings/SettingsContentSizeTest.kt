package micropolisj.presentation.compose.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

// larger than any screen
private val UNBOUNDED = 10_000.dp

// the smallest screen the game supports, in pixels
private const val SCREEN_WIDTH = 1280
private const val SCREEN_HEIGHT = 760

/**
 * The settings fit a small screen in the language with the longest texts at the largest interface
 * sizes, without scrolling (DialogFitsTest covers screens smaller still).
 */
@OptIn(ExperimentalTestApi::class)
class SettingsContentSizeTest {
  private fun sizeAt(zoom: Float): IntSize {
    var size = IntSize.Zero
    runComposeUiTest {
      setContent {
        // the type roles of the game, whose texts are larger than those of Material
        MicropolisTheme(InterfaceTheme.LIGHT) {
          InterfaceScale(zoom) {
            // as wide as the screen, as in a dialog window, because the dialog takes the width the
            // screen leaves it (SectionWidth); the height is unbounded, so that the content shows
            // its own height and not that of the test window, but finite, for the content scrolls
            Box(
              Modifier.wrapContentSize(Alignment.TopStart, unbounded = true)
                .sizeIn(maxWidth = (SCREEN_WIDTH / zoom).dp, maxHeight = UNBOUNDED)
                .onSizeChanged { size = it }
            ) {
              // the locale of the texts only, as the default locale would change other tests
              CompositionLocalProvider(LocalGuiLocale provides Locale.FRENCH) {
                SettingsContent(GameOptions.defaults(), onSave = {}, onCancel = {})
              }
            }
          }
        }
      }
      waitForIdle()
    }
    return size
  }

  @Test
  fun fitsTheWidthOfASmallScreenInFrenchAt175Percent() {
    // less than, not at most: a content wider than the screen would be cut off at the bound
    assertThat(sizeAt(1.75f).width).isLessThan(SCREEN_WIDTH)
  }

  @Test
  fun fitsTheHeightOfASmallScreenInFrenchAt175Percent() {
    assertThat(sizeAt(1.75f).height).isLessThanOrEqualTo(SCREEN_HEIGHT)
  }

  @Test
  fun fitsTheWidthOfASmallScreenInFrenchAt200Percent() {
    assertThat(sizeAt(2f).width).isLessThan(SCREEN_WIDTH)
  }

  @Test
  fun fitsTheHeightOfASmallScreenInFrenchAt200Percent() {
    assertThat(sizeAt(2f).height).isLessThanOrEqualTo(SCREEN_HEIGHT)
  }
}
