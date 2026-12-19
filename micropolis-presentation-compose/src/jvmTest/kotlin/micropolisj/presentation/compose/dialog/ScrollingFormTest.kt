package micropolisj.presentation.compose.dialog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class ScrollingFormTest {
  @Test
  fun bringsAPartBelowTheWindowIntoView() = runComposeUiTest {
    setContent {
      Column(Modifier.width(200.dp).height(100.dp)) {
        ScrollingForm {
          repeat(20) { Text("Row $it", Modifier.height(40.dp)) }
        }
      }
    }

    onNodeWithText("Row 19").performScrollTo()

    assertThat(onNodeWithText("Row 19").fetchSemanticsNode().boundsInRoot.bottom)
      .isLessThanOrEqualTo(
        onNodeWithText("Row 19").fetchSemanticsNode().parent!!.boundsInRoot.bottom
      )
  }
}
