package micropolisj.presentation.compose.newcity

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The layout of the dialog: the arrows over the preview, the parts shown without recent cities. */
@OptIn(ExperimentalTestApi::class)
class NewCityLayoutTest {
  private fun ComposeUiTest.show() = setContent {
    NewCityContent(
      NewCityView(0, canGoPrevious = false, busy = false, "", showCancel = false, emptyList(), 0),
      TEXTS,
      NewCityHandlers({}, {}, {}, {}, {}, {}, {}, {}, {}, { true }, {}, {}, {}),
    ) {
      Box(Modifier.size(360.dp, 300.dp))
    }
  }

  @Test
  fun offersNothingToContinueWithoutRecentCities() = runComposeUiTest {
    show()

    onNodeWithText("Continue Playing").assertDoesNotExist()
  }

  @Test
  fun thePreviousArrowLiesOnThePreview() = runComposeUiTest {
    show()

    val preview = onNodeWithContentDescription("Map Preview").getBoundsInRoot()
    val arrow = onNodeWithContentDescription("Previous Map").getBoundsInRoot()

    assertThat(arrow.left).isGreaterThan(preview.left)
  }

  @Test
  fun theNextArrowLiesOnThePreview() = runComposeUiTest {
    show()

    val preview = onNodeWithContentDescription("Map Preview").getBoundsInRoot()
    val arrow = onNodeWithContentDescription("Next Map").getBoundsInRoot()

    assertThat(arrow.right).isLessThan(preview.right)
  }
}
