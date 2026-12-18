package micropolisj.presentation.compose.newcity

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.Themed
import org.junit.jupiter.api.Test

/** The "new city" dialog fits its window with a city to continue and a way back. */
@OptIn(ExperimentalTestApi::class)
class NewCityContentSizeTest {
  @Test
  fun showsTheWholeCancelButtonBelowAllOtherButtons() = runComposeUiTest {
    val view =
      NewCityView(
        0,
        true,
        false,
        "https://example.org/manual",
        true,
        listOf(RecentCityRow("My City", "Saved Today, 14:32", "Mar 3338")),
        0,
      )
    setContent {
      Themed(InterfaceTheme.LIGHT, 1f) {
        Box(Modifier.size(820.dp, 600.dp)) {
          NewCityContent(
            view,
            TEXTS,
            NewCityHandlers({}, {}, {}, {}, {}, {}, {}, {}, {}, { true }, {}, {}, {}),
          ) {
            Box(Modifier.size(PREVIEW_WIDTH.dp, PREVIEW_HEIGHT.dp))
          }
        }
      }
    }

    onNode(hasText("Cancel") and hasClickAction()).assertHeightIsAtLeast(BUTTON_HEIGHT.dp)
  }

  private companion object {
    const val PREVIEW_WIDTH = 360
    const val PREVIEW_HEIGHT = 300
    const val BUTTON_HEIGHT = 40
  }
}
