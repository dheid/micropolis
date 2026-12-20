package micropolisj.presentation.compose.map

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class LocalGpuRenderingTest {
  @Test
  fun `no GPU draws until the window says so`() = runComposeUiTest {
    var gpu: Boolean? = null

    setContent { gpu = LocalGpuRendering.current }

    assertThat(gpu).isFalse()
  }
}
