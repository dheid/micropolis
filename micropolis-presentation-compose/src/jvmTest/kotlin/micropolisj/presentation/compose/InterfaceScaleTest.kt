package micropolisj.presentation.compose

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class InterfaceScaleTest {
  private fun titleHeight(zoom: Float): Float {
    var height = 0f
    runComposeUiTest {
      setContent { InterfaceScale(zoom) { GameTitle("Micropolis") } }
      val bounds = onNodeWithText("Micropolis").fetchSemanticsNode().boundsInRoot
      height = bounds.height
    }
    return height
  }

  @Test
  fun doublesTheTextAtTwiceTheInterfaceSize() {
    assertThat(titleHeight(2f))
      .isCloseTo(2 * titleHeight(1f), org.assertj.core.data.Offset.offset(2f))
  }

  @Test
  fun growsTheTextAtOneAndAHalfTimesTheInterfaceSize() {
    assertThat(titleHeight(1.5f)).isGreaterThan(titleHeight(1f))
  }
}
