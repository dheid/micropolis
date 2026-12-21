package micropolisj.presentation.compose.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import java.util.Locale
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.client.settingspanel.EffectListHeight
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

private const val LARGE_SCREEN_WIDTH = 1900
private const val LARGE_SCREEN_HEIGHT = 1040
private const val SMALL_SCREEN_WIDTH = 640

// wide enough that "Smooth Movement of Ships and Aircraft" fits one line, and the dialog is
// clearly wider than the 610 dp it had
private const val WIDE_DIALOG = 720

/** The size of the settings dialog on the section of the map effects. */
@OptIn(ExperimentalTestApi::class)
class SettingsEffectsLayoutTest {
  private lateinit var previous: Locale

  @BeforeEach
  fun useEnglish() {
    previous = Locale.getDefault()
    Locale.setDefault(Locale.ENGLISH)
  }

  @AfterEach
  fun restoreLocale() {
    Locale.setDefault(previous)
  }

  private fun ComposeUiTest.showOn(screen: DpSize) {
    setContent {
      Box(
        Modifier.wrapContentSize(Alignment.TopStart, unbounded = true)
          .sizeIn(maxWidth = screen.width, maxHeight = screen.height)
      ) {
        SettingsContent(GameOptions.defaults(), onSave = {}, onCancel = {})
      }
    }
    onNodeWithText("Modern Mode Effects").performClick()
  }

  private fun ComposeUiTest.showOnLargeScreen() =
    showOn(DpSize(LARGE_SCREEN_WIDTH.dp, LARGE_SCREEN_HEIGHT.dp))

  @Test
  fun isNotTallerThanTheGreatestHeightOnALargeScreen() = runComposeUiTest {
    showOnLargeScreen()

    assertThat(onRoot().getBoundsInRoot().height.value)
      .isLessThanOrEqualTo(EffectListHeight.MAX_DIALOG_HEIGHT.toFloat())
  }

  @Test
  fun isClearlyWiderOnALargeScreen() = runComposeUiTest {
    showOnLargeScreen()

    assertThat(onRoot().getBoundsInRoot().width.value).isGreaterThanOrEqualTo(WIDE_DIALOG.toFloat())
  }

  @Test
  fun stillFitsASmallScreenInWidth() = runComposeUiTest {
    showOn(DpSize(SMALL_SCREEN_WIDTH.dp, LARGE_SCREEN_HEIGHT.dp))

    // less than: a dialog wider than the screen would be cut off at the bound
    assertThat(onRoot().getBoundsInRoot().width.value).isLessThan(SMALL_SCREEN_WIDTH.toFloat())
  }

  @Test
  fun keepsALongEffectNameOnOneLine() = runComposeUiTest {
    showOnLargeScreen()

    assertThat(
        onNodeWithText("Smooth Movement of Ships and Aircraft", useUnmergedTree = true)
          .getBoundsInRoot()
          .height
          .value
      )
      .isLessThan(LINE_HEIGHT_LIMIT)
  }

  @Test
  fun givesTheQualityHintTheWholeRow() = runComposeUiTest {
    showOnLargeScreen()

    assertThat(
        onNodeWithText("Low Leaves Out the Moving Effects", useUnmergedTree = true)
          .getBoundsInRoot()
          .width
          .value
      )
      .isGreaterThan(HINT_WIDTH_MINIMUM)
  }

  @Test
  fun keepsTheQualityHintOnOneLine() = runComposeUiTest {
    showOnLargeScreen()

    assertThat(
        onNodeWithText("Low Leaves Out the Moving Effects", useUnmergedTree = true)
          .getBoundsInRoot()
          .height
          .value
      )
      .isLessThan(LINE_HEIGHT_LIMIT)
  }
}

// the height in dp below which a text has one line of the label or caption size
private const val LINE_HEIGHT_LIMIT = 24f

// the quality hint spans the row, not a narrow column beside the control
private const val HINT_WIDTH_MINIMUM = 300f
