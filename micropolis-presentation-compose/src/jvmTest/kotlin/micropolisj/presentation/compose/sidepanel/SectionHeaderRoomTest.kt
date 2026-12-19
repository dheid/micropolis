package micropolisj.presentation.compose.sidepanel

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/**
 * The fold button of a header is only as wide as its arrow and name, so that its hover tint keeps
 * room to the controls at the end of the header instead of running into them.
 */
@OptIn(ExperimentalTestApi::class)
class SectionHeaderRoomTest {
  @Test
  fun keepsRoomBetweenTheFoldButtonAndTheControls() = runComposeUiTest {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        Box(Modifier.width(340.dp)) {
          SectionHeader("side.mini_map", folded = false, onClick = {}) {
            Text("Zones", Modifier.testTag("controls"))
          }
        }
      }
    }
    val fold = onNodeWithTag("fold.side.mini_map").fetchSemanticsNode().boundsInRoot
    val controls = onNodeWithTag("controls").fetchSemanticsNode().boundsInRoot

    assertThat(controls.left - fold.right).isGreaterThanOrEqualTo(12 * density.density)
  }
}
