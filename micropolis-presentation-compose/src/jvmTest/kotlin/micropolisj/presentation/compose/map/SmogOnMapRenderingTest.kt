package micropolisj.presentation.compose.map

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The haze as one stretched picture, which a software renderer draws. */
class SmogOnMapRenderingTest {
  private val layer = layerOf(builtCity())
  private val clean = smogView(layer, null)

  @Test
  fun `darkens a pixel over a polluted cell`() {
    assertThat(difference(smogView(layer, 60), clean, 100, 100)).isPositive()
  }

  @Test
  fun `leaves a pixel far from polluted cells as it is`() {
    assertThat(difference(smogView(layer, 4), clean, 300, 100)).isZero()
  }

  @Test
  fun `changes all pixels of one tile color by the same amount`() {
    val smogged = smogView(layer, 60)

    val changes =
      (0 until SMOG_VIEW * SMOG_VIEW)
        .groupBy { clean.getRGB(it % SMOG_VIEW, it / SMOG_VIEW) }
        .values
        .map { places ->
          places.map { smogged.getRGB(it % SMOG_VIEW, it / SMOG_VIEW) }.distinct().size
        }

    assertThat(changes).containsOnly(1)
  }
}
