package micropolisj.presentation.compose.light

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The shader reads the heights, the drawn tiles and the building shadows as pictures. */
class ContactShadeShaderTest {
  @Test
  fun `reads the heights the tiles and the shadows through children`() {
    assertThat(CONTACT_SHADE_SHADER)
      .contains(
        "uniform shader ground;",
        "uniform shader numbers;",
        "uniform shader atlas;",
        "uniform shader shadow;",
      )
  }
}
