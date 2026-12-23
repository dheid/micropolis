package micropolisj.presentation.compose.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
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
private const val SCREEN_WIDTH = 1280
private const val SCREEN_HEIGHT = 760

/**
 * The settings fit a small screen in the language with the longest texts at the largest interface
 * sizes, and the section they open with shows all its rows without scrolling (DialogFitsTest covers
 * screens smaller still).
 */
@OptIn(ExperimentalTestApi::class)
class SettingsContentSizeTest {
  private var width = 0
  // the room between the lowest row of the first section and the buttons
  private var spare = 0.dp

  private fun showAt(zoom: Float) = runComposeUiTest {
    setContent {
      // the type roles of the game, whose texts are larger than those of Material
      MicropolisTheme(InterfaceTheme.LIGHT) {
        InterfaceScale(zoom) {
          // as large as the screen, as in a dialog window, because the dialog takes the room the
          // screen leaves it (SectionWidth, SectionPages), and not that of the test window
          Box(
            Modifier.wrapContentSize(Alignment.TopStart, unbounded = true)
              .sizeIn(maxWidth = (SCREEN_WIDTH / zoom).dp, maxHeight = (SCREEN_HEIGHT / zoom).dp)
              .onSizeChanged { width = it.width }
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
    val lowest = onNodeWithText(LOWEST_ROW).getUnclippedBoundsInRoot().bottom
    spare = onNodeWithText(SAVE).getUnclippedBoundsInRoot().top - lowest
  }

  @Test
  fun fitsTheWidthOfASmallScreenInFrenchAt175Percent() {
    showAt(1.75f)

    // less than, not at most: a content wider than the screen would be cut off at the bound
    assertThat(width).isLessThan(SCREEN_WIDTH)
  }

  @Test
  fun showsAllRowsOnASmallScreenInFrenchAt175Percent() {
    showAt(1.75f)

    assertThat(spare).isGreaterThan(0.dp)
  }

  @Test
  fun fitsTheWidthOfASmallScreenInFrenchAt200Percent() {
    showAt(2f)

    assertThat(width).isLessThan(SCREEN_WIDTH)
  }

  @Test
  fun showsAllRowsOnASmallScreenInFrenchAt200Percent() {
    showAt(2f)

    assertThat(spare).isGreaterThan(0.dp)
  }

  private companion object {
    const val LOWEST_ROW = "Mettre en pause en arrière-plan ou fenêtre réduite"
    const val SAVE = "Enregistrer"
  }
}
