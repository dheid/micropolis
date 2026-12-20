package micropolisj.presentation.compose.light

import micropolisj.presentation.client.maplook.light.BuildingShadow
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The shader needs a constant for its loop, so its text must name the same steps as the client. */
class BuildingShadowShaderTest {
  @Test
  fun `walks as many steps as the shadow numbers say`() {
    assertThat(BUILDING_SHADOW_SHADER).contains("const int STEPS = ${BuildingShadow.STEPS};")
  }
}
