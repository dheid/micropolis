package micropolisj.presentation.compose.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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

// the smallest screen the game supports, in pixels
private const val SCREEN_HEIGHT = 760

/** The long list of the effects scrolls inside its section, so that the dialog still fits. */
@OptIn(ExperimentalTestApi::class)
class SettingsEffectsSizeTest {
  private fun sizeAt(zoom: Float): IntSize {
    var size = IntSize.Zero
    runComposeUiTest {
      setContent {
        MicropolisTheme(InterfaceTheme.LIGHT) {
          InterfaceScale(zoom) {
            Box(
              Modifier.wrapContentSize(Alignment.TopStart, unbounded = true)
                .sizeIn(maxWidth = 10_000.dp, maxHeight = 10_000.dp)
                .onSizeChanged { size = it }
            ) {
              CompositionLocalProvider(LocalGuiLocale provides Locale.FRENCH) {
                SettingsContent(GameOptions.defaults(), onSave = {}, onCancel = {})
              }
            }
          }
        }
      }
      onNodeWithText("Effets du mode moderne").performClick()
      waitForIdle()
    }
    return size
  }

  @Test
  fun fitsTheHeightOfASmallScreenInFrenchAt200Percent() {
    assertThat(sizeAt(2f).height).isLessThanOrEqualTo(SCREEN_HEIGHT)
  }

  @Test
  fun fitsTheHeightOfASmallScreenInFrenchAt175Percent() {
    assertThat(sizeAt(1.75f).height).isLessThanOrEqualTo(SCREEN_HEIGHT)
  }
}
