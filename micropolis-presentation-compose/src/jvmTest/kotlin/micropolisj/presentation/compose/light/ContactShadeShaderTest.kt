package micropolisj.presentation.compose.light

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The shader reads the drawn tiles and the building shadows as pictures. */
class ContactShadeShaderTest {
  @Test
  fun `reads the tiles and the shadows through children`() {
    assertThat(CONTACT_SHADE_SHADER)
      .contains(
        "uniform shader numbers;",
        "uniform shader atlas;",
        "uniform shader shadow;",
      )
  }
}
