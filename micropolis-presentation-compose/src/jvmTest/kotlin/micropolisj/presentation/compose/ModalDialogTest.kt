package micropolisj.presentation.compose

import java.awt.Container
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class ModalDialogTest {
  @Test
  fun `a component outside any window has no window`() {
    val outer = Container()
    val inner = Container().also { outer.add(it) }
    assertThat(windowOf(inner)).isNull()
  }

  @Test
  fun `the size grows with the interface size`() {
    assertThat(scaledSize(100, 50, 1.5f)).isEqualTo(java.awt.Dimension(150, 75))
  }
}
