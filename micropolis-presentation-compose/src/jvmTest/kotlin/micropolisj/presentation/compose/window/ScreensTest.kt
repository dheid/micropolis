package micropolisj.presentation.compose.window

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class ScreensTest {
  @Test
  fun `without a display there is no screen`() {
    assertThat(usableScreens()).isEmpty()
  }

  @Test
  fun `a report names no screen without a display`() {
    assertThat(describeScreens()).isEqualTo("none")
  }
}
