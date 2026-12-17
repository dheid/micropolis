package micropolisj.presentation.compose

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class GameTitleTest {
  @Test
  fun showsTheTitleOnce() = runComposeUiTest {
    setContent { GameTitle("Micropolis") }

    assertThat(onAllNodesWithText("Micropolis").fetchSemanticsNodes()).hasSize(1)
  }
}
