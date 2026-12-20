package micropolisj.presentation.compose.map

import androidx.compose.ui.unit.IntOffset
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SCROLLED = 3 * TILE

/** The haze as the shader draws it; Skia runs it without a GPU too. */
class SmogShaderRenderingTest {
  private val layer = layerOf(builtCity())
  private val clean = smogView(layer, null)

  private fun places(): List<Pair<Int, Int>> =
    (0 until SMOG_VIEW).flatMap { x -> (0 until SMOG_VIEW).map { y -> x to y } }

  private fun changes(byShader: Boolean): List<Int> {
    val smogged = smogView(layer, 60, byShader)
    return places().map { (x, y) -> difference(smogged, clean, x, y) }
  }

  @Test
  fun `draws clouds, so pixels change by different amounts`() {
    assertThat(changes(true).distinct()).hasSizeGreaterThan(changes(false).distinct().size)
  }

  @Test
  fun `is never denser than the stretched picture`() {
    val excess = changes(true).zip(changes(false)) { shader, picture -> shader - picture }

    assertThat(excess.max()).isLessThanOrEqualTo(1)
  }

  @Test
  fun `leaves a pixel far from polluted cells as it is`() {
    assertThat(difference(smogView(layer, 4, true), clean, 300, 100)).isZero()
  }

  @Test
  fun `draws the same picture twice`() {
    val first = smogView(layer, 60, true)
    val second = smogView(layer, 60, true)

    assertThat(places().maxOf { (x, y) -> difference(first, second, x, y) }).isZero()
  }

  @Test
  fun `keeps the clouds over their tiles when the map scrolls`() {
    val before = smogView(layer, 60, true)
    val after = smogView(layer, 60, true, IntOffset(SCROLLED, SCROLLED))

    val moved =
      places()
        .filter { (x, y) -> x < SMOG_VIEW - SCROLLED && y < SMOG_VIEW - SCROLLED }
        .maxOf { (x, y) ->
          kotlin.math.abs(
            after.getRGB(x, y).and(0xff) - before.getRGB(x + SCROLLED, y + SCROLLED).and(0xff)
          )
        }

    assertThat(moved).isLessThanOrEqualTo(1)
  }
}
