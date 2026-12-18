package micropolisj.presentation.compose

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
import micropolisj.presentation.client.setting.GameOptions
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

// larger than any screen
private val UNBOUNDED = 10_000.dp

/**
 * The settings fit the width of a small screen in the language with the longest texts; they scroll
 * where the screen is not high enough (DialogFitsTest).
 */
@OptIn(ExperimentalTestApi::class)
class SettingsContentSizeTest {
  @Test
  fun fitsTheWidthOfASmallScreenInFrenchAtTheLargestInterfaceSize() = runComposeUiTest {
    var size = IntSize.Zero
    setContent {
      InterfaceScale(1.75f) {
        // unbounded, so that the content shows its own size and not that of the test window, but
        // finite, as in a window, for the content scrolls
        Box(
          Modifier.wrapContentSize(Alignment.TopStart, unbounded = true)
            .sizeIn(maxWidth = UNBOUNDED, maxHeight = UNBOUNDED)
            .onSizeChanged { size = it }
        ) {
          // the locale of the texts only, as the default locale would change other tests
          CompositionLocalProvider(LocalGuiLocale provides Locale.FRENCH) {
            SettingsContent(GameOptions.defaults(), onSave = {}, onCancel = {})
          }
        }
      }
    }
    waitForIdle()

    assertThat(size.width).isLessThanOrEqualTo(1280)
  }
}
