package micropolisj.presentation.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntSize
import java.util.Locale
import micropolisj.presentation.client.setting.GameOptions
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** The settings fit a small screen in the language with the longest texts. */
@OptIn(ExperimentalTestApi::class)
class SettingsContentSizeTest {
  private lateinit var previous: Locale

  @BeforeEach
  fun useFrench() {
    previous = Locale.getDefault()
    Locale.setDefault(Locale.FRENCH)
  }

  @AfterEach
  fun restoreLocale() {
    Locale.setDefault(previous)
  }

  @Test
  fun fitsASmallScreenInFrenchAtTheLargestInterfaceSize() = runComposeUiTest {
    var size = IntSize.Zero
    setContent {
      InterfaceScale(1.75f) {
        // unbounded, so that the content shows its own size and not that of the test window
        Box(
          Modifier.wrapContentSize(Alignment.TopStart, unbounded = true).onSizeChanged {
            size = it
          }
        ) {
          SettingsContent(GameOptions.defaults(), onSave = {}, onCancel = {})
        }
      }
    }
    waitForIdle()

    // 1280 x 800 less the title bar
    assertThat(size).matches({ it.width <= 1280 && it.height <= 760 }, "fits 1280 x 760")
  }
}
