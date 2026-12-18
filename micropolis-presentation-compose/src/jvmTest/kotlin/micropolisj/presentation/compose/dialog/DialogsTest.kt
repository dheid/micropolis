package micropolisj.presentation.compose.dialog

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class DialogsTest {
  @Test
  fun `the window grows with the interface size and holds the title bar`() {
    assertThat(windowSize(DialogSize(100, 50), 1.5f, DpSize.Unspecified))
      .isEqualTo(DpSize(150.dp, 107.dp))
  }

  @Test
  fun `the window is no larger than the screen`() {
    assertThat(windowSize(DialogSize(1000, 1000), 2f, DpSize(1200.dp, 900.dp)))
      .isEqualTo(DpSize(1200.dp, 900.dp))
  }
}
