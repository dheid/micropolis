package micropolisj.presentation.compose.light

import micropolisj.presentation.client.maplook.light.ShapedLight
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The shader walks as many steps as the client says. */
class ShapedLightShaderTest {
  @Test
  fun `walks as many steps as the client decided`() {
    assertThat(SHAPED_LIGHT_SHADER).contains("const int STEPS = ${ShapedLight.STEPS};")
  }
}
