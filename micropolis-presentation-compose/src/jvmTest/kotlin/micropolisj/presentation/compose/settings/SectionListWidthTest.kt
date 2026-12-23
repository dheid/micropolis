package micropolisj.presentation.compose.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.Themed
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The chosen section has bold text, which does not make the dialog wider. */
@OptIn(ExperimentalTestApi::class)
class SectionListWidthTest {
  @Test
  fun keepsItsWidthWhenTheLongestSectionIsChosen() = runComposeUiTest {
    val widths = mutableSetOf<Int>()
    var chosen by mutableStateOf<Int?>(null)
    setContent {
      Themed(InterfaceTheme.LIGHT, 1f) {
        Box(Modifier.onSizeChanged { widths.add(it.width) }) {
          // short enough for the list, which wraps longer names
          SectionList("Sections", listOf("Game", "Sound and Input"), chosen) {}
        }
      }
    }
    waitForIdle()

    chosen = 1
    waitForIdle()

    assertThat(widths).hasSize(1)
  }
}
