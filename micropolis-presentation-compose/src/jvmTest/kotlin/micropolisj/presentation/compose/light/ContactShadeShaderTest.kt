package micropolisj.presentation.compose.light

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The shader reads the heights, the water and the building shadows as pictures. */
class ContactShadeShaderTest {
  @Test
  fun `reads the heights the water and the shadows through children`() {
    assertThat(CONTACT_SHADE_SHADER)
      .contains("uniform shader ground;", "uniform shader water;", "uniform shader shadow;")
  }
}
